/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnOPSubsProfileInfoDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.QRY_SELECT_USER_PROFILE_NAME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.RECORDING_STATUS;

@Component
public class KnPOCSubscrAddlInfoDAO {

    private static final KnLogger knLogger = KnLogger.getLogger(KnPOCSubscrAddlInfoDAO.class);

    public String pttServerId;
    private Connection primaryConnection;
    private Connection secondaryConnection;

    private static final String QRY_SELECT_RECORDING_STATUS = "SELECT RECORDING_STATUS FROM DG.POCSUBSCR_ADDLINFO WHERE MDN = ? ";

    public KnPOCSubscrAddlInfoDAO(String pttServerId) {
        this.pttServerId = pttServerId;
    }

    public KnPOCSubscrAddlInfoDAO() {
    }

    // Adding setter for the dynamic pttServerId (xdmsHome)
    public void setPttServerId(String pttServerId) {
        this.pttServerId = pttServerId;
    }

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
    }

    public KnOPSubsProfileInfoDTO getSubscrClientSettings(String mdn) throws KnDAOException {
        final String methodName = "getSubClientSettings(String mdn, boolean readOnly, KnPersisterTxn persisterTxn)";
        knLogger.debug(methodName, "ENTRY:mdn", KnGDPRTemplate.mdn(mdn));
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnOPSubsProfileInfoDTO subsProfileInfoDTO = new KnOPSubsProfileInfoDTO();
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(QRY_SELECT_RECORDING_STATUS);
            pStmt.setString(1, mdn);
            knLogger.debug(methodName, "QUERY: Executing the Query - ", QRY_SELECT_RECORDING_STATUS);
            rs = pStmt.executeQuery();
            knLogger.debug(methodName, "Query: Executed ");
            if (rs.next()) {
                if (rs.getObject(RECORDING_STATUS) != null) {
                    subsProfileInfoDTO.setRecordingStatus(Integer.parseInt(rs.getString(RECORDING_STATUS)));
                } else {
                    knLogger.debug(methodName, "Recording Status is null");
                }
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred -> ", e);
            throw KnDbUtil.processException(e, "Unexpected Exception occurred ->" + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCCORPINFO", QRY_SELECT_USER_PROFILE_NAME);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        return subsProfileInfoDTO;
    }
}
