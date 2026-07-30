/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.dao;

import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.ggcache.KnGGCacheConstants;
import com.kodiak.common.ggcache.KnGGConnection;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.KnAsyncTxnInfoDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * DAO for managing asynchronous transaction info in the DG.CAT_ASYNC_TXN_INFO GridGain cache.
 * Used by Temporal workflows to persist and update the progress of long-running jobs.
 */
@Component
public class KnGridGainJobProgressDao {

    private static final KnLogger knLogger = KnLogger.getLogger(KnGridGainJobProgressDao.class);

    public enum GG_CACHE_NAME {

        CAT_ASYNC_TXN_INFO("CAT_ASYNC_TXN_INFO");

        private final String cacheName;

        GG_CACHE_NAME(String cacheName) {
            this.cacheName = cacheName;
        }

        public String value() {
            return cacheName;
        }
    }

    private static final String ALL_COLUMNS =
            "TRANSACTIONID, USERID, OPERATIONNAME, OPERATIONSTATUS, CREATEDTS, UPDATEDTS, " +
                    "USERTOKEN, OPERATIONINFO, OPERATIONMSG, NOTIFYSTATUS, MSGREADSTATUS";

    /**
     * Retrieves the async transaction info for a given transaction ID.
     *
     * @param transactionId the unique transaction identifier (e.g., Temporal workflow ID)
     * @return a map containing transaction info keyed by transactionId, or empty map if not found
     * @throws SQLException if a database access error occurs
     */
    public Map<String, KnAsyncTxnInfoDTO> getAsyncTxnInfo(String transactionId) throws SQLException {
        final String methodName = "getAsyncTxnInfo()";
        knLogger.info(methodName, ": transactionId :", transactionId);
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Map<String, KnAsyncTxnInfoDTO> txnInfoMap = new HashMap<>();
        try {
            String sql = "SELECT " + ALL_COLUMNS + " FROM " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CAT_ASYNC_TXN_INFO.value() +
                    " WHERE TRANSACTIONID = ?;";
            conn = KnGGConnection.getDBConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, transactionId);
            rs = ps.executeQuery();
            while (rs.next()) {
                KnAsyncTxnInfoDTO dto = mapResultSetToDTO(rs);
                txnInfoMap.put(rs.getString("TRANSACTIONID"), dto);
            }
            knLogger.info(methodName, "DB values: ", txnInfoMap);
        } catch (Exception e) {
            knLogger.error(methodName, "Error retrieving async txn info for transactionId: ", transactionId, e);
            throw new RuntimeException("Failed to retrieve async txn info for transactionId: " + transactionId, e);
        } finally {
            KnDbUtil.closeResultSet(rs);
            KnDbUtil.closeStatement(ps);
            KnDbUtil.closeConnection(conn);
        }
        return txnInfoMap;
    }

    /**
     * Retrieves all async transaction info records for a given user ID.
     *
     * @param userId the user identifier
     * @return a map of transaction info records keyed by transactionId
     * @throws SQLException if a database access error occurs
     */
    public Map<String, KnAsyncTxnInfoDTO> getAsyncTxnInfoByUserId(String userId) throws SQLException {
        final String methodName = "getAsyncTxnInfoByUserId()";
        knLogger.info(methodName, ": userId :", userId);
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Map<String, KnAsyncTxnInfoDTO> txnInfoMap = new HashMap<>();
        try {
            String sql = "SELECT " + ALL_COLUMNS + " FROM " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CAT_ASYNC_TXN_INFO.value() +
                    " WHERE USERID = ?;";
            conn = KnGGConnection.getDBConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId);
            rs = ps.executeQuery();
            while (rs.next()) {
                KnAsyncTxnInfoDTO dto = mapResultSetToDTO(rs);
                txnInfoMap.put(rs.getString("TRANSACTIONID"), dto);
            }
            knLogger.info(methodName, "DB values: ", txnInfoMap);
        } catch (Exception e) {
            knLogger.error(methodName, "Error retrieving async txn info for userId: ", userId, e);
            throw new RuntimeException("Failed to retrieve async txn info for userId: " + userId, e);
        } finally {
            KnDbUtil.closeResultSet(rs);
            KnDbUtil.closeStatement(ps);
            KnDbUtil.closeConnection(conn);
        }
        return txnInfoMap;
    }

    /**
     * Inserts a new async transaction info record into the cache.
     * Sets the initial operation status to READY.
     *
     * @param dto the transaction info to insert
     * @throws SQLException if a database access error occurs
     */
    public void insertAsyncTxnInfo(KnAsyncTxnInfoDTO dto) throws SQLException {
        final String methodName = "insertAsyncTxnInfo()";
        knLogger.info(methodName, ": transactionId :", dto.getTransactionId());
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            String sql = "INSERT INTO " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CAT_ASYNC_TXN_INFO.value() +
                    " (" + ALL_COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
            conn = KnGGConnection.getDBConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, dto.getTransactionId());
            ps.setString(2, dto.getUserId());
            ps.setString(3, dto.getOperationName());
            ps.setInt(4, dto.getOperationStatus());
            String now = String.valueOf(System.currentTimeMillis());
            ps.setString(5, now);
            ps.setString(6, now);
            ps.setString(7, dto.getUserToken());
            ps.setString(8, dto.getOperationInfo());
            ps.setString(9, dto.getOperationMsg());
            ps.setInt(10, dto.getNotifyStatus());
            ps.setInt(11, dto.getMsgReadStatus());
            ps.executeUpdate();
            knLogger.info(methodName, "Inserted async txn info for transactionId: ", dto.getTransactionId());
        } catch (Exception e) {
            knLogger.error(methodName, "Error inserting async txn info for transactionId: ", dto.getTransactionId(), e);
            throw new RuntimeException("Failed to insert async txn info for transactionId: " + dto.getTransactionId(), e);
        } finally {
            KnDbUtil.closeStatement(ps);
            KnDbUtil.closeConnection(conn);
        }
    }

    /**
     * Updates only the operation status of an existing async transaction.
     *
     * @param transactionId   the unique transaction identifier
     * @param operationStatus the new status (READY, INPROGRESS, COMPLETED)
     * @throws RuntimeException if a database access error occurs
     */
    public void updateOperationStatus(String transactionId, int operationStatus) {
        final String methodName = "updateOperationStatus()";
        knLogger.info(methodName, ": transactionId :", transactionId + ", status: " + operationStatus);
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            String sql = "UPDATE " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CAT_ASYNC_TXN_INFO.value() +
                    " SET OPERATIONSTATUS = ?, UPDATEDTS = ? " +
                    "WHERE TRANSACTIONID = ?;";
            conn = KnGGConnection.getDBConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, operationStatus);
            ps.setString(2, String.valueOf(System.currentTimeMillis()));
            ps.setString(3, transactionId);
            ps.executeUpdate();
            knLogger.info(methodName, "Updated operation status for transactionId: ", transactionId);
        } catch (Exception e) {
            knLogger.error(methodName, "Error updating operation status for transactionId: ", transactionId, e);
            throw new RuntimeException("Failed to update operation status for transactionId: " + transactionId, e);
        } finally {
            KnDbUtil.closeStatement(ps);
            KnDbUtil.closeConnection(conn);
        }
    }

    /**
     * Updates the operation status and message of an existing async transaction.
     *
     * @param transactionId   the unique transaction identifier
     * @param operationStatus the new status (READY, INPROGRESS, COMPLETED)
     * @param operationMsg    operation result message or error details (can be null)
     * @param operationInfo   additional operation details/metadata (can be null)
     * @throws SQLException if a database access error occurs
     */
    public void updateAsyncTxnStatus(String transactionId, String operationStatus,
                                     String operationMsg, String operationInfo) throws SQLException {
        final String methodName = "updateAsyncTxnStatus()";
        knLogger.info(methodName, ": transactionId :", transactionId + ", status: " + operationStatus);
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            String sql = "UPDATE " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CAT_ASYNC_TXN_INFO.value() +
                    " SET OPERATIONSTATUS = ?, OPERATIONMSG = ?, OPERATIONINFO = ?, UPDATEDTS = ? " +
                    "WHERE TRANSACTIONID = ?;";
            conn = KnGGConnection.getDBConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, operationStatus);
            ps.setString(2, operationMsg);
            ps.setString(3, operationInfo);
            ps.setString(4, String.valueOf(System.currentTimeMillis()));
            ps.setString(5, transactionId);
            ps.executeUpdate();
            knLogger.info(methodName, "Updated async txn status for transactionId: ", transactionId);
        } catch (Exception e) {
            knLogger.error(methodName, "Error updating async txn status for transactionId: ", transactionId, e);
            throw new RuntimeException("Failed to update async txn status for transactionId: " + transactionId, e);
        } finally {
            KnDbUtil.closeStatement(ps);
            KnDbUtil.closeConnection(conn);
        }
    }

    /**
     * Updates only OPERATIONMSG of an existing async transaction.
     *
     * @param transactionId the unique transaction identifier
     * @param operationMsg  final operation result message or error details
     * @throws SQLException if a database access error occurs
     */
    public void updateOperationMsg(String transactionId, String operationMsg) throws SQLException {
        final String methodName = "updateOperationMsg()";
        knLogger.info(methodName, ": transactionId :", transactionId);
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            String sql = "UPDATE " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CAT_ASYNC_TXN_INFO.value() +
                    " SET OPERATIONMSG = ?, UPDATEDTS = ? " +
                    "WHERE TRANSACTIONID = ?;";
            conn = KnGGConnection.getDBConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, operationMsg);
            ps.setString(2, String.valueOf(System.currentTimeMillis()));
            ps.setString(3, transactionId);
            ps.executeUpdate();
            knLogger.info(methodName, "Updated operation message for transactionId: ", transactionId);
        } catch (Exception e) {
            knLogger.error(methodName, "Error updating operation message for transactionId: ", transactionId, e);
            throw new RuntimeException("Failed to update operation message for transactionId: " + transactionId, e);
        } finally {
            KnDbUtil.closeStatement(ps);
            KnDbUtil.closeConnection(conn);
        }
    }

    /**
     * Updates the notification and message read status of an async transaction.
     *
     * @param transactionId the unique transaction identifier
     * @param notifyStatus  the notification delivery status
     * @param msgReadStatus whether the message has been read
     * @throws SQLException if a database access error occurs
     */
    public void updateNotifyStatus(String transactionId, Integer notifyStatus,
                                   Integer msgReadStatus) throws SQLException {
        final String methodName = "updateNotifyStatus()";
        knLogger.info(methodName, ": transactionId :", transactionId);
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            String sql = "UPDATE " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CAT_ASYNC_TXN_INFO.value() +
                    " SET NOTIFYSTATUS = ?, MSGREADSTATUS = ?, UPDATEDTS = ? " +
                    "WHERE TRANSACTIONID = ?;";
            conn = KnGGConnection.getDBConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, notifyStatus);
            ps.setInt(2, msgReadStatus);
            ps.setString(3, String.valueOf(System.currentTimeMillis()));
            ps.setString(4, transactionId);
            ps.executeUpdate();
            knLogger.info(methodName, "Updated notify status for transactionId: ", transactionId);
        } catch (Exception e) {
            knLogger.error(methodName, "Error updating notify status for transactionId: ", transactionId, e);
            throw new RuntimeException("Failed to update notify status for transactionId: " + transactionId, e);
        } finally {
            KnDbUtil.closeStatement(ps);
            KnDbUtil.closeConnection(conn);
        }
    }

    /**
     * Deletes the async transaction info record for a given transaction ID.
     *
     * @param transactionId the unique transaction identifier
     * @throws SQLException if a database access error occurs
     */
    public void deleteAsyncTxnInfo(String transactionId) throws SQLException {
        final String methodName = "deleteAsyncTxnInfo()";
        knLogger.info(methodName, ": transactionId :", transactionId);
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            String sql = "DELETE FROM " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CAT_ASYNC_TXN_INFO.value() +
                    " WHERE TRANSACTIONID = ?;";
            conn = KnGGConnection.getDBConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, transactionId);
            ps.executeUpdate();
            knLogger.info(methodName, "Deleted async txn info for transactionId: ", transactionId);
        } catch (Exception e) {
            knLogger.error(methodName, "Error deleting async txn info for transactionId: ", transactionId, e);
            throw new RuntimeException("Failed to delete async txn info for transactionId: " + transactionId, e);
        } finally {
            KnDbUtil.closeStatement(ps);
            KnDbUtil.closeConnection(conn);
        }
    }

    /**
     * Maps a ResultSet row to a KnAsyncTxnInfoDTO.
     */
    private KnAsyncTxnInfoDTO mapResultSetToDTO(ResultSet rs) throws SQLException {
        KnAsyncTxnInfoDTO dto = new KnAsyncTxnInfoDTO();
        dto.setTransactionId(rs.getString("TRANSACTIONID"));
        dto.setUserId(rs.getString("USERID"));
        dto.setOperationName(rs.getString("OPERATIONNAME"));
        dto.setOperationStatus(rs.getInt("OPERATIONSTATUS"));
        dto.setCreatedTs(rs.getString("CREATEDTS"));
        dto.setUpdatedTs(rs.getString("UPDATEDTS"));
        dto.setUserToken(rs.getString("USERTOKEN"));
        dto.setOperationInfo(rs.getString("OPERATIONINFO"));
        dto.setOperationMsg(rs.getString("OPERATIONMSG"));
        dto.setNotifyStatus(rs.getInt("NOTIFYSTATUS"));
        dto.setMsgReadStatus(rs.getInt("MSGREADSTATUS"));
        return dto;
    }
}
