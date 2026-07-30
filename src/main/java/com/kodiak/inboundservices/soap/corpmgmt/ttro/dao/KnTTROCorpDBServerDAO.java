/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.resources.KnDAOSourceTypes;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsAliasInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

import static com.kodiak.common.resources.KnConstants.MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.*;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil.replaceContactWithValue;

@Component
public class KnTTROCorpDBServerDAO {

    private static final KnLogger knLogger = KnLogger.getLogger(KnTTROCorpDBServerDAO.class);
    private static final String TABLENAME = "DG.POCCORPINFO"; // Replace with the actual table name

    private Connection primaryConnection;
    private Connection secondaryConnection;

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
    }

    public Map<String, List<KnSubsAliasInfoDTO>> selectSubsAliasIdInfoByMdn(Collection<String> mdnList) throws KnDAOException{
        final String methodName = "selectSubsAliasIdInfoByMdn(Collection<String>)";
        knLogger.info(methodName, "ENTRY: mdnList - ", KnGDPRTemplate.mdnList(mdnList));
        Map<String,List<KnSubsAliasInfoDTO>> subsAliasInfoMap = new HashMap<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        int index = 1;
        try {
            String query = QRY_GET_SUBS_ALIASID_INFO_BY_MDN;
            query = KnDbUtil.formCommaSeperatedQuesMarks(mdnList,query,"MDNLIST");
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            stmt = conn.prepareStatement(query);

            for(String mdn : mdnList){
                stmt.setString(index++, mdn);
            }
            rs = stmt.executeQuery();
            while (rs.next()){
                String mdn = rs.getString(MDN).trim();
                KnSubsAliasInfoDTO aliasIdInfo = new KnSubsAliasInfoDTO();
                aliasIdInfo.setMdn(mdn);
                if(rs.getBytes(ALIASID)!=null) {
                    aliasIdInfo.setAliasId(new String(rs.getBytes(ALIASID), StandardCharsets.UTF_8));
                }
                aliasIdInfo.setAliasIdIssuer(rs.getString(ALIAS_ISSUER));
                aliasIdInfo.setAliasIdType(rs.getInt(ALIASID_TYPE));

                if(subsAliasInfoMap.get(mdn)!=null){
                    subsAliasInfoMap.get(mdn).add(aliasIdInfo);
                }else {
                    List<KnSubsAliasInfoDTO> aliasInfoDTOList = new ArrayList<KnSubsAliasInfoDTO>();
                    aliasInfoDTOList.add(aliasIdInfo);
                    subsAliasInfoMap.put(mdn,aliasInfoDTOList);
                }

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to get subs camera info - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCR_ALIASIDLIST, QRY_GET_SUBS_ALIASID_INFO_BY_MDN);
        }
        finally {
            KnDbUtil.closeQueryResources(rs, stmt, conn);
        }
        knLogger.info(methodName,"EXIT: Size of subsAliasInfoMap - ", subsAliasInfoMap.size(), " subsAliasInfoMap - ", subsAliasInfoMap);
        return subsAliasInfoMap;
    }
    public Map<String, List<KnSubsAliasInfoDTO>> selectSubsAliasIdInfo(Map<String, String> aliasIdIssuerMap)
            throws KnDAOException {
        final String methodName = "selectSubsAliasIdInfo(Map<String, String>)";
        knLogger.info(methodName, "ENTRY: aliasIdIssuerMap - ", aliasIdIssuerMap);
        Map<String, List<KnSubsAliasInfoDTO>> subsAliasInfoMap = new HashMap<>();
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            String query = QRY_GET_SUBS_ALIASID_INFO;
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            String aliasIdStr = KnGeneralUtil.formCommaSeperatedIdList(aliasIdIssuerMap.keySet());
            String aliasIdIsStr = KnGeneralUtil.formCommaSeperatedIdList(aliasIdIssuerMap.values());

            query = replaceContactWithValue(query, ALIASIDINFOLIST, aliasIdStr);
            query = replaceContactWithValue(query, ALIASISSUERLIST, aliasIdIsStr);

            stmt = conn.createStatement();

            rs = stmt.executeQuery(query);
            while (rs.next()){
                String mdn = rs.getString(MDN).trim();
                KnSubsAliasInfoDTO aliasIdInfo = new KnSubsAliasInfoDTO();
                aliasIdInfo.setMdn(mdn);
                if(rs.getBytes(ALIASID)!=null) {
                    aliasIdInfo.setAliasId(new String(rs.getBytes(ALIASID), StandardCharsets.UTF_8));
                }
                aliasIdInfo.setAliasIdIssuer(rs.getString(ALIAS_ISSUER));
                aliasIdInfo.setAliasIdType((Integer)rs.getObject(ALIASID_TYPE));

                if(subsAliasInfoMap.get(mdn)!=null){
                    subsAliasInfoMap.get(mdn).add(aliasIdInfo);
                }else {
                    List<KnSubsAliasInfoDTO> aliasInfoDTOList = new ArrayList<KnSubsAliasInfoDTO>();
                    aliasInfoDTOList.add(aliasIdInfo);
                    subsAliasInfoMap.put(mdn,aliasInfoDTOList);
                }
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to get subs camera info - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCR_ALIASIDLIST, QRY_GET_SUBS_ALIASID_INFO);
        } finally {
            KnDbUtil.closeQueryResources(rs, stmt, conn);
        }
        knLogger.info(methodName, "EXIT: subsAliasInfoMap - ", subsAliasInfoMap);
        return subsAliasInfoMap;
    }
    public Map<Integer, String> retrieveRoamingClusterId() throws KnDAOException {
        String methodName = "retrieveRoamingClusterId()";
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String query = null;
        Map<Integer, String> roamingClusterListMap = null;
        try {
            query = "SELECT CLUSTERID, CLUSTERNAME FROM DG.ROAMINGCLUSTERINFO";

            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            pStmt = conn.prepareStatement(query);
            rs = pStmt.executeQuery();
            roamingClusterListMap = new HashMap<Integer, String>();
            while (rs.next()) {
                roamingClusterListMap.put(rs.getInt("CLUSTERID"), rs.getString("CLUSTERNAME"));
            }

            if (roamingClusterListMap == null || roamingClusterListMap.isEmpty()) {
                knLogger.info(methodName, "EXIT: Roaming cluster Id are not configured");
            } else {
                knLogger.info(methodName, "EXIT: Retrieved Roaming Cluster Id - ", roamingClusterListMap.toString());
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected exception - ", e);
            throw KnDbUtil.processException(e, "failed to retrieve roaming cluster info",
                    KnXDMConfigLoader.getPoCPTTServerId(), "ROAMINGCLUSTERINFO", query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        return roamingClusterListMap;
    }
    public Integer retrieveRoamingTypeClusterIds(List<Integer> clusterIds) throws KnDAOException {
        String methodName = "getRoamingType(List<Integer>)";
        knLogger.info(methodName, "ENTRY: Cluster IDs -  ", clusterIds);
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String query = null;
        Map<Integer, List<Integer>> roamingTypeClusterIdMap = new HashMap<>();
        int maxRoamingType = 0;
        try {
            query = "SELECT DISTINCT ROAMINGTYPE,CLUSTERID FROM DG.ROAMINGMCCMNCINFO";
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            pStmt = conn.prepareStatement(query);
            rs = pStmt.executeQuery();

            while (rs.next()) {
                if (roamingTypeClusterIdMap.containsKey(rs.getInt("ROAMINGTYPE"))) {
                    ArrayList<Integer> al1 = (ArrayList<Integer>) roamingTypeClusterIdMap.get(rs.getInt("ROAMINGTYPE"));
                    al1.add(rs.getInt("CLUSTERID"));
                    roamingTypeClusterIdMap.put(rs.getInt("ROAMINGTYPE"), al1);
                } else {
                    ArrayList<Integer> al2 = new ArrayList<>();
                    al2.add(rs.getInt("CLUSTERID"));
                    roamingTypeClusterIdMap.put(rs.getInt("ROAMINGTYPE"), al2);
                }
            }
            knLogger.debug(methodName, "after reading from db/cache roamingTypeClusterIdMap is", roamingTypeClusterIdMap);

            for (Map.Entry<Integer, List<Integer>> roamingTypeClusterId : roamingTypeClusterIdMap.entrySet()) {
                List<Integer> clusterIdList = roamingTypeClusterId.getValue();
                Integer roamingType = roamingTypeClusterId.getKey();
                if (!Collections.disjoint(clusterIds, clusterIdList)) {
                    if (maxRoamingType < roamingType) {
                        maxRoamingType = roamingType;
                    }
                }
            }
        } catch (SQLException e) {
            knLogger.error(methodName, "Unexpected exception - ", e);
            throw KnDbUtil.processException(e, "Failed to retrieve Roaming Type Cluster IDs ",
                    KnXDMConfigLoader.getPoCPTTServerId(), "ROAMINGCLUSTERINFO", query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.info(methodName, "EXIT: Max Roaming Type - ", maxRoamingType);
        return maxRoamingType;
    }
    public ArrayList<Integer> selectRoamingTypes(String mdn) throws KnDAOException {
        String methodName = "selectRoamingTypes(String)";
        knLogger.debug( methodName, "ENTRY: MDN - ", KnGDPRTemplate.mdn(mdn));
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        ArrayList<Integer> roamingType = new ArrayList<Integer>();
        try {
            query = "SELECT ROAMINGCLUSTERID FROM DG.POCSUBSCRROAMINGPROFILE WHERE MDN = ?";
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);
            pStmt.setString(1, mdn);
            rs = pStmt.executeQuery();

            if (rs.next()) {
                int roamingClusterId = 0;
                do {
                    roamingClusterId = rs.getInt(1);
                    roamingType.add(roamingClusterId);
                } while (rs.next());
            } else {
                knLogger.warn( methodName, "No Roaming Profile found for Subscriber - ", KnGDPRTemplate.mdn(mdn));
            }
        } catch (SQLException sqlE) {
            knLogger.error( methodName, "SQLException occured - ", sqlE);
            throw KnDbUtil.processException(sqlE, "Failed to Select Subs Roaming profile - " + sqlE.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCRROAMINGPROFILE, query);
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to Select Subs Roaming profile - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCRROAMINGPROFILE, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info( methodName, "EXIT : Roaming Type - ", roamingType);
        }
        return roamingType;
    }
    public String retrieveSignalingCardName(String pttServerId) throws KnDAOException {
        String methodName = "retrieveSignalingCardName(String)";
        knLogger.info(methodName, "ENTRY: PTT Server ID - ", pttServerId);
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String query = null;
        String signalingCardName = null;
        try {
            query = "SELECT SIGNALINGCARD_NAME FROM DG.SIGNALINGCARDINFO WHERE PTTSERVERID = ?";
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            pStmt = conn.prepareStatement(query);
            pStmt.setString(1, pttServerId);
            rs = pStmt.executeQuery();

            while (rs.next()) {
                signalingCardName = rs.getString("SIGNALINGCARD_NAME");
            }

            if (signalingCardName == null || signalingCardName.isEmpty()) {
                knLogger.error(methodName, "Signaling card name not found for ptt server id [ ", pttServerId, "]");
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Un-expected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed while retrieving the signaling card info ",
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.SIGNALINGCARDINFO, null);

        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName, "EXIT: Signaling card name for ptt server id [ ", pttServerId, "] is "
                    , signalingCardName);
        }
        return signalingCardName;
    }
    public String getDeviceId(String deviceSubscriberMdn) throws KnDAOException {
        final String methodName = "getDeviceId(String)";
        Connection conn = null;
        PreparedStatement pStatement = null;
        ResultSet rs = null;
        String deviceId = null;
        knLogger.info(methodName, "ENTRY: deviceSubscriberMdn - ", deviceSubscriberMdn);
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStatement = conn.prepareStatement(QRY_SEL_DEVICE_ID_BY_MDN);
            pStatement.setString(1, deviceSubscriberMdn);
            rs = pStatement.executeQuery();
            while (rs.next()) {
                deviceId = rs.getString(1);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - " + e);
            throw KnDbUtil.processException(e, "Failed to get Device ID - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.DEVICE_ID, QRY_SEL_DEVICE_ID_BY_MDN);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStatement, conn);
        }
        knLogger.info(methodName, "EXIT: deviceId - ", deviceId);
        return deviceId;
    }

}
