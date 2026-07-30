/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.resources.KnDAOSourceTypes;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpGroupDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.kodiak.common.resources.KnConstants.BULK_UPDATE_SIZE;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.MDNLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil.formCommaSeperatedQuesMarks;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil.replaceContactWithValue;

@Component
public class KnTTROCorpDAO {
    private static final KnLogger knLogger = KnLogger.getLogger(KnTTROCorpDAO.class);

    private String pttServerId;

    private Connection primaryConnection;
    private Connection secondaryConnection;

    private static final String GET_BASE_MDN_BY_PROFILE_MDN_QUERY =
            "SELECT MDN FROM DG.POCSUBSCRINFO WHERE MC_ID IN (SELECT MC_ID FROM DG.POCSUBSCRINFO WHERE MDN IN (MDNLIST)) AND (USERPROFILEINDEX=0 OR USERPROFILEINDEX IS NULL)";


    public KnTTROCorpDAO() {
    }

    /**
     * @param pttServerId
     */
    public KnTTROCorpDAO(String pttServerId) {
        this.pttServerId = pttServerId;
    }

    // Adding setter for the dynamic pttServerId (xdmsHome)
    public void setPttServerId(String pttServerId) {
        this.pttServerId = pttServerId;
    }

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
    }

    public KnCorpGroupDTO ifGroupExistsForCorpId(String groupId, String corpId) throws java.sql.SQLException, com.kodiak.common.dao.KnConnectionException {
        String methodName = "ifGroupExistsForCorpId(String,String)";
        knLogger.debug(methodName, "Entry:", groupId, corpId);
        String queryForGroupId = "SELECT CORPGROUPID,CORPID,GROUP_SHARED FROM DG.CORPGROUPINFO WHERE CORPGROUPID = ?";
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnCorpGroupDTO groupDTO = new KnCorpGroupDTO();
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(queryForGroupId);
            pStmt.setInt(1, Integer.parseInt(groupId));
            knLogger.info(methodName, "Executing query - ", "'", queryForGroupId, "'");
            rs = pStmt.executeQuery();
            if (rs.next()) {
                groupDTO.setGroupId(rs.getInt(1));
                groupDTO.setCorpId(rs.getInt(2));
                groupDTO.setGrpShared(rs.getInt(3));
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Exception::", e);
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName, "Exit: ");
        }
        return groupDTO;
    }

    public boolean sharedCorpCheck(String groupId, String sharedCorpId, String ownerCorpId) throws java.sql.SQLException, com.kodiak.common.dao.KnConnectionException {
        String methodName = "sharedCorpCheck(String,String,String)";
        knLogger.debug(methodName, "Entry::", groupId, sharedCorpId, ownerCorpId);
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        boolean result = false;
        String queryForGroupId = "SELECT CORPGROUPID ,SHAREDCORPID,OWNEDCORPID FROM DG.CORPGRP_SHAREDLIST WHERE OWNEDCORPID = ? AND SHAREDCORPID = ? AND CORPGROUPID = ?";
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(queryForGroupId);
            pStmt.setInt(1, Integer.parseInt(ownerCorpId));
            pStmt.setInt(2, Integer.parseInt(sharedCorpId));
            pStmt.setInt(3, Integer.parseInt(groupId));
            knLogger.debug(methodName, "Executing query - ", "'", queryForGroupId, "'");
            rs = pStmt.executeQuery();
            result = rs.next();
        } catch (Exception e) {
            knLogger.error(methodName, "Exception::", e);
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName, "EXIT: ", "result-->", result);
        }
        return result;
    }

    public Set<String> getBaseMdnByProfileMdns(List<String> profileMdns)
            throws KnDAOException {
        String methodName = "getBaseMdnByProfileMdns(List<String>,boolean,KnPersisterTxn)";
        knLogger.debug(methodName, "profileMdns ", profileMdns == null ? profileMdns : KnGDPRTemplate.mdnList(profileMdns));
        Set<String> baseMdnList = new HashSet<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        String query = null;

        try {
            Collection<List<String>> collList = com.kodiak.common.resources.KnGeneralUtil.splitList(profileMdns, BULK_UPDATE_SIZE);
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            for (Collection<String> splitMdnList : collList) {
                int index = 1;
                query = GET_BASE_MDN_BY_PROFILE_MDN_QUERY;
                // Replace the MDNLIST token in the query with comma-separated question marks
                query = replaceContactWithValue(query, MDNLIST, formCommaSeperatedQuesMarks(splitMdnList));
                knLogger.debug(methodName, "query", query);
                pstmt = conn.prepareStatement(query);
                // Set the MDN parameters
                for (String mdn : splitMdnList) {
                    pstmt.setString(index++, mdn);
                }
                rs = pstmt.executeQuery();
                knLogger.debug(methodName, "Query executed successfully");
                while (rs.next()) {
                    baseMdnList.add(rs.getString("MDN").trim());
                }
                KnDbUtil.closeResultSet(rs);
                KnDbUtil.closeStatement(pstmt);
                rs = null;
                pstmt = null;
            }
            return baseMdnList;
        } catch (KnDAOException e) {
            knLogger.error(methodName, "KnDAOException occured", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured", e);
            throw KnDbUtil.processException(e, "Failed while fetching " + e, pttServerId,
                    KnDAOSourceTypes.XDM_CORP_EMERGENCY_ATTRIBUTES, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pstmt, conn);
            knLogger.debug(methodName, "baseMdnList :", KnGDPRTemplate.mdnList(baseMdnList));
        }
    }
}