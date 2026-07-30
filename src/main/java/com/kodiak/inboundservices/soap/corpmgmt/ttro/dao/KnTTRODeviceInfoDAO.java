/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.commdto.response.KnXDMDeviceDetailsRespDTO;
import com.kodiak.common.commdto.common.KnXDMDeviceAddlInfoDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;


import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import org.springframework.stereotype.Component;


import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


@Component
public class KnTTRODeviceInfoDAO {

    private static final KnLogger knLogger = KnLogger.getLogger(KnTTRODeviceInfoDAO.class);
    private static final String DEVICE_NAME = "DEVICE_NAME";
    private static final String DEVICE_SUBSCR_MDN = "DEVICE_SUBSCR_MDN";

    private static final String GET_DEVICE_INFO = "SELECT DI.DEVICEID, DI.DEVICESTATUS,DI.DEVICEACTTS,DI.DEVICELASTUSED,DI.DEVICE_CLIENTID,DI.DEVICE_SHARED,DI.DEVICE_IMPI,DI.DEVICE_TYPE,DI.DEVICE_NAME,DI.REQ_DEVICEID,DI.CORPID,DI.DEVICE_SUBSCR_MDN,DI.DEVICEDIGESTPASSWD,DI.DEVICE_CREATED_AS,DI.DEVICE_CLIENTID,PSI.SUBSCRIBERFS2 FROM DG.DEVICE_INFO DI LEFT JOIN DG.POCSUBSCRINFO PSI ON DI.DEVICE_SUBSCR_MDN = PSI.MDN WHERE DI.CORPID=? AND DI.REQ_DEVICEID = ?";

    private static final String GET_DEVICEADDL_INFO = "SELECT DEVICEID,DEVICE_SERIAL_NO,IMEI1,IMEI2,DEVICE_VERSION,DEVICEADDLINFO FROM DG.DEVICE_ADDLINFO WHERE DEVICEID=?";
    private static final String DEVICEID = "DEVICEID";

    private Connection primaryConnection;
    private Connection secondaryConnection;

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
        knLogger.info("KnTTRODeviceInfoDAO", "setConnections: Connections have been set.", this.secondaryConnection);
    }

    public KnXDMDeviceDetailsRespDTO getDeviceInfo(String corpId, String deviceID) throws KnDAOException {
        String methodName = "getDeviceInfo()";
        String query = GET_DEVICE_INFO;
        Connection conn;
        PreparedStatement pstmt = null;
        PreparedStatement pStmtAddl = null;
        ResultSet rs = null;
        ResultSet rsAdd = null;
        String deviceId = null;
        KnXDMDeviceDetailsRespDTO knXDMDeviceList = new KnXDMDeviceDetailsRespDTO();
        com.kodiak.common.commdto.response.KnDeviceDetailsDTO knXDMDeviceProvDTO = null;
        KnXDMDeviceAddlInfoDTO knXDMDeviceAddlInfoDTO = null;
        knLogger.debug(methodName, "ENTRY : Device last used ");
        knLogger.debug(methodName, "ENTRY : CorpId", corpId, " DeviceId ", deviceID);
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, corpId);
            pstmt.setString(2, deviceID);
            knLogger.debug(methodName, "QUERY: Executing the Query ", query);
            rs = pstmt.executeQuery();
            while (rs.next()) {

                com.kodiak.common.commdto.response.KnDeviceDetailsDTO deviceDetailsDTO = new com.kodiak.common.commdto.response.KnDeviceDetailsDTO();
                deviceDetailsDTO.setDeviceId(rs.getString(1));

                deviceDetailsDTO.setDeviceType(rs.getInt(8));
                if (null != rs.getString(DEVICE_NAME)) {
                    deviceDetailsDTO.setDeviceName(new String(rs.getBytes(DEVICE_NAME), StandardCharsets.UTF_8));
                }
                if (null != rs.getString(DEVICE_SUBSCR_MDN)) {
                    deviceDetailsDTO.setDeviceSubscrMdn(rs.getString(DEVICE_SUBSCR_MDN).trim());
                }
                if (null != rs.getString(DEVICEID)) {
                    deviceDetailsDTO.setDeviceId(rs.getString(DEVICEID));
                }
                deviceDetailsDTO.setSubscriberFs2(rs.getString(16));
                knLogger.info(methodName, "Retrieved DeviceDetailsDTO: ", deviceDetailsDTO);
                deviceId = deviceDetailsDTO.getDeviceId();
                knLogger.info(methodName, "Device ID set to: ", deviceId);
                knXDMDeviceProvDTO = deviceDetailsDTO;
            }
            knLogger.debug(methodName, "QUERY: Executed the Query");

            if (deviceId != null) {
                String queryAddlnInfo = GET_DEVICEADDL_INFO;
                pStmtAddl = conn.prepareStatement(queryAddlnInfo);
                pStmtAddl.setString(1, deviceId);
                knLogger.debug(methodName, "QUERY: Executing the Query ", queryAddlnInfo);
                rsAdd = pStmtAddl.executeQuery();
                if (rsAdd.next()) {
                    knLogger.info(methodName, "came to IF for this info");
                    knXDMDeviceAddlInfoDTO = new KnXDMDeviceAddlInfoDTO();
                    knXDMDeviceAddlInfoDTO.setDeviceSerialNo(rsAdd.getString(2));
                    knXDMDeviceAddlInfoDTO.setDeviceIMEI1(rsAdd.getString(3));
                    knXDMDeviceAddlInfoDTO.setDeviceIMEI2(rsAdd.getString(4));
                    knXDMDeviceAddlInfoDTO.setDeviceVersion(rsAdd.getString(5));
                    if (null != rsAdd.getString(6)) {

                        knXDMDeviceAddlInfoDTO.setDeviceInfo(new String(rsAdd.getBytes(6), StandardCharsets.UTF_8));
                    }
                    knLogger.info(methodName, "Retrieved DeviceAddlInfoDTO: ", knXDMDeviceAddlInfoDTO);
                }

            }
            knXDMDeviceList.setDeviceAddlInfo(knXDMDeviceAddlInfoDTO);
            knXDMDeviceList.setDeviceInfo(knXDMDeviceProvDTO);
            knLogger.info(methodName,"knXDMDeviceList",knXDMDeviceList);
            return knXDMDeviceList;
        } catch (Exception e) {
            knLogger.info(methodName, "SQLException occurred while retrieving the device details for DeviceId: " + deviceId, e);
            throw KnDbUtil.processException(e, "Failed while retrieving the device details", deviceId, "", query);
        } finally {
            KnDbUtil.closeResultSet(rs);
            KnDbUtil.closeResultSet(rsAdd);
            KnDbUtil.closePreparedStatement(pstmt);
            KnDbUtil.closePreparedStatement(pStmtAddl);
        }
    }

}
