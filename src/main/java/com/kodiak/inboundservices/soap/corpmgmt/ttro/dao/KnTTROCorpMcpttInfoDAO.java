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
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributes;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;

@Component
public class KnTTROCorpMcpttInfoDAO {
    private static final KnLogger knLogger = KnLogger.getLogger(KnTTROCorpMcpttInfoDAO.class);

    public String pttServerId;
    private Connection primaryConnection;
    private Connection secondaryConnection;

    private static final String GET_EMERGENCY_DESTINATIONS_QUERY =
            "SELECT MDN, EMERGDESTPRIORITY, EMERGDESTTYPE, EMERGDEST FROM DG.EMERGENCY_SUBSCR_DESTINFO WHERE EMERGDEST = ?";

    public KnTTROCorpMcpttInfoDAO(String pttServerId) {
        this.pttServerId = pttServerId;
    }

    public KnTTROCorpMcpttInfoDAO() {
    }

    // Adding setter for the dynamic pttServerId (xdmsHome)
    public void setPttServerId(String pttServerId) {
        this.pttServerId = pttServerId;
    }

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
    }

    public Collection<KnSubsDestEmergencyAttributes> getEmergDestAttributesForDestination(String emergDest) throws KnDAOException {
        String methodName = "getEmergDestAttributesForDestination(String,boolean,KnPersisterTxn)";
        knLogger.debug(methodName, "getEmergDestAttributesForDestination", KnGDPRTemplate.mdn(emergDest));
        Connection conn = null;
        PreparedStatement pstmt = null;
        String query = GET_EMERGENCY_DESTINATIONS_QUERY;
        ResultSet rs = null;
        Collection<KnSubsDestEmergencyAttributes> corpEmergencyAttributes = new ArrayList<>();

        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, emergDest);
            knLogger.debug(methodName, "Executing query - ", query);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                KnSubsDestEmergencyAttributes subsDestInfo = new KnSubsDestEmergencyAttributes();
                String subsMdn = rs.getString(1).trim();
                subsDestInfo.setMdn(subsMdn);
                subsDestInfo.setEmergDestPriority(rs.getInt(2));
                subsDestInfo.setEmergDestTypeMgmt(rs.getInt(3));
                subsDestInfo.setEmergDest(rs.getString(4));
                corpEmergencyAttributes.add(subsDestInfo);
            }
        } catch (SQLException e) {
            throw KnDbUtil.processException(e, "Failed while getEmergDestAttributesForDestination",
                    pttServerId, KnDAOSourceTypes.XDM_CORP_EMERGENCY_ATTRIBUTES, query);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected exception occurred while getEmergDestAttributesForDestination", e);
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pstmt, conn);
        }
        knLogger.debug(methodName, "cont-->", corpEmergencyAttributes.size());
        knLogger.exit(methodName);
        return corpEmergencyAttributes;
    }
}
