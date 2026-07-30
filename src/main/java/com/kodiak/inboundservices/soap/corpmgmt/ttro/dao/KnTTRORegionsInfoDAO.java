/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.stereotype.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


@Component
public class KnTTRORegionsInfoDAO {

    private static final KnLogger knLogger = KnLogger.getLogger(KnTTRORegionsInfoDAO.class);

    private static final String GET_REGION_INFO_BY_HIERARCHY =
            "SELECT CHGM.GEOCODE FROM DG.CORP_HIERARCHY_GEOCODE_MAP CHGM WHERE CHGM.CORPID = ? and CHGM.HIERARCHY_ID = ?;";

    private static final String GET_ALL_REGION_INFO = "SELECT DISTINCT DSI.GEOCODE AS GEOCODE FROM DG.DEPLOY_SITE_INFO DSI INNER JOIN DG.SIGNALINGCARD_SITE_MAP SSM ON DSI.CLUSTERID = SSM.CLUSTERID INNER JOIN DG.PTTSERVERIPINFO PSI ON SSM.SIGNALINGCARDID = PSI.SIGNALINGCARDID WHERE PSI.SIGNALINGCARDTYPE = 32;";

    private Connection primaryConnection;
    private Connection secondaryConnection;

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
        knLogger.info("KnTTRORegionsInfoDAO", "setConnections: Connections have been set.", this.secondaryConnection);
    }

    public List<String> getRegionsByHierarchyId(String corpId, String hierarchyId) throws SQLException, KnConnectionException {
        String methodName = "getRegionsByHierarchyId()";
        String query = GET_REGION_INFO_BY_HIERARCHY;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<String> geoCodeList = null;
        knLogger.debug(methodName, "ENTRY : getRegionsByHierarchyId");
        knLogger.debug(methodName, "ENTRY : CorpId", corpId, " hierarchyId ", hierarchyId);
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, corpId);
            pstmt.setString(2, hierarchyId);
            geoCodeList = new ArrayList<>();
            knLogger.debug(methodName, "QUERY: Executing the Query ", query);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                geoCodeList.add(rs.getString(1));
            }
            knLogger.debug(methodName, "QUERY: Executed the Query");
            knLogger.info(methodName,"GEOCODE list",geoCodeList);
            return geoCodeList;
        }  catch (SQLException e) {
            knLogger.error(methodName, ", SQL Exception occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, ", Unexpected Exception occurred - ", e);
            throw e;
    } finally {
            KnDbUtil.closeQueryResources(rs, pstmt, conn);
        }
    }

    public List<String> getAllRegions(String corpId) throws SQLException, KnConnectionException {
        String methodName = "getAllRegions()";
        String query = GET_ALL_REGION_INFO;
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<String> geoCodeList = null;
        knLogger.debug(methodName, "ENTRY : getAllRegions");
        knLogger.debug(methodName, "ENTRY : CorpId", corpId);
        try {
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            pstmt = conn.prepareStatement(query);
            geoCodeList = new ArrayList<>();
            knLogger.debug(methodName, "QUERY: Executing the Query ", query);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                geoCodeList.add(rs.getString(1));
            }
            knLogger.debug(methodName, "QUERY: Executed the Query");
            knLogger.info(methodName,"GEOCODE list",geoCodeList);
            return geoCodeList;
        } catch (SQLException e) {
            knLogger.error(methodName, ", SQL Exception occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, ", Unexpected Exception occurred - ", e);
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pstmt, conn);
        }
    }
}