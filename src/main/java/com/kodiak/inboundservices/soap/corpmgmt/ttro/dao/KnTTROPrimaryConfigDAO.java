/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;


import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.dto.KnXDMSServiceConfigDTO;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class KnTTROPrimaryConfigDAO {


    Connection primaryConnection = null;
    public void setConnections(Connection primaryConnection) {
        this.primaryConnection = primaryConnection;
    }

    private static final KnLogger knLogger = KnLogger.getLogger(KnTTROSubscriberInfoDAO.class);

    public Map<String, String> retrieveRTXConfigValues() throws KnDAOException {
        String methodName = "retrieveRTXConfig()";
        knLogger.debug(methodName, "ENTRY: Retrieving RTX Config Values");
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        Map<String, String> configMap = new HashMap();
        List<String> keyList = new ArrayList();
        Connection conn = null;

        try {
            keyList.add("XDMS_ALLOW_SUMDN_AS_CONTACT");
            keyList.add("ENABLE_CORP_AUTO_PAIRING");
            keyList.add("CORP_AUTO_PAIR_SUBLIST");
            keyList.add("CORP_AUTO_PAIRING_GRP");
            keyList.add("CORP_AUTO_PAIRING_SIZE");
            keyList.add("ROAM_NA_CLIENT_TYPES");
            keyList.add("XDMS_NEXT_GEN_CAT_ACCESS");
            keyList.add("IP_VER_CELLULAR");
            keyList.add("IP_PREF_ON_CELL_INTF");
            keyList.add("IP_PREF_ON_WIFI_INTF");
            keyList.add("DEFAULT_WEBRTC_VOCODER_PROFILEID");
            keyList.add("XDMS_LMR_SUB_DEFAULT_NAME");
            keyList.add("MAX_LOC_WATCHERS_PER_GRP");
            keyList.add("SERVER_PREFERRED_VOCODER_PROFILEID");
            keyList.add("CONV_CLIENT_ENABLED");
            keyList.add("IDM_WS_FQDN_INT");
            keyList.add("SPECIFIC_CODEC_SUPPPORT_OLDER_BREW_CLIENTS");
            keyList.add("OLDER_CLIENTS_CODEC_SUPPORTED_BREW_UA");
            keyList.add("BASE_PKGCODE");
            keyList.add("NUM_OF_LG_SUPPORTED");
            keyList.add("FIRSTFLAG_CONFIG");
            keyList.add("MCPTT_CELLULAR_SIGNALING_TRANSPORT");
            keyList.add("POC_VOCODER_PRIORITY_LIST");
            keyList.add("BULK_PROV_BATCH_SIZE");
            keyList.add("ENABLE_OIDC");
            keyList.add("IDS_BLOCKED_CAT_CORP_LIST");
            keyList.add("ALLOW_MALFORMED_UA_ACTIVATION");
            keyList.add("ALLOWED_SIPMSG_SIZE_ON_TCP");
            keyList.add("ALLOWED_SIPMSG_SIZE_ON_UDP");
            keyList.add("ALLOWED_SIPMSG_HEADERS_SIZE");
            keyList.add("BACKWARD_COMPATIBILTY_REQ");
            StringBuffer keys = KnDbUtil.convertListToStringBuffer(keyList);
            String query = "SELECT PARAMNAME, PARAMVALUE FROM DG.RTXENVVARIABLEINFO WHERE PARAMNAME IN " + keys.toString();
            conn = KnDbManager.resolvePrimaryConnection(null);
            pStmt = conn.prepareStatement(query);
            rs = pStmt.executeQuery();

            while(rs.next()) {
                configMap.put(rs.getString("PARAMNAME"), rs.getString("PARAMVALUE"));
            }
        } catch (SQLException var12) {
            knLogger.error(methodName, "SQLException occurred - ", var12);
            throw KnDbUtil.processException(var12, "Exception occurred ", KnXDMConfigLoader.getPoCPTTServerId(), "RTXENVVARIABLEINFO", (String)null);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, this.primaryConnection == null ? conn : null);
            knLogger.debug(methodName, "EXIT: Returning configMap - ", configMap);
        }

        return configMap;
    }

    public KnXDMSServiceConfigDTO retrieveXDMSServiceConfig() throws KnDAOException {
        String methodName = "retrieveXDMSServiceConfig()";
        KnXDMSServiceConfigDTO xdmsServiceConfigDTO = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String query = null;
        String tableName = "DG.XDMS_SVC_CONFIG";
        knLogger.debug(methodName, "ENTRY: retrieve XDMS Service Config- ");
        Connection conn = null;

        try {
            query = "SELECT * FROM " + tableName;
            conn = KnDbManager.resolvePrimaryConnection(this.primaryConnection);
            pStmt = conn.prepareStatement(query);
            rs = pStmt.executeQuery();
            xdmsServiceConfigDTO = new KnXDMSServiceConfigDTO();
            if (!rs.next()) {
                knLogger.warn(methodName, "XDMS Svc Config is not available ");
                throw new KnDAOException("KNEC-CM1500", "XDMS Svc Config is not available");
            }

            xdmsServiceConfigDTO.setPttServerId(rs.getString("PTTSERVERID"));
            xdmsServiceConfigDTO.setXcapRootUri(rs.getString("XCAPROOTURI"));
            xdmsServiceConfigDTO.setXcapRootUri_Wifi(rs.getString("XCAPRootURI_WiFi"));
            xdmsServiceConfigDTO.setAuthRealm(rs.getString("AUTH_REALM"));
            xdmsServiceConfigDTO.setMaxPublicContactsPerSubs(rs.getInt("MaxPublicContactsPerSubscr"));
            xdmsServiceConfigDTO.setMaxPublicPOCGrpsPerSubs(rs.getInt("MaxPublicPOCGrpsPerSubscr"));
            xdmsServiceConfigDTO.setMaxMembersPerPublicPOCGrp(rs.getInt("MaxMembersPerPublicPOCGrp"));
            xdmsServiceConfigDTO.setPublicPocGrpConfURITemplate(rs.getString("PublicPocGrp_ConfURITemplate"));
            xdmsServiceConfigDTO.setMaxCorpContactsPerSubs(rs.getInt("MaxCorpContactsPerSubscr"));
            xdmsServiceConfigDTO.setMaxCorpGrpsPerSubs(rs.getInt("MaxCorpGrpsPerSubscr"));
            xdmsServiceConfigDTO.setCorpPocGrpConfURITemplate(rs.getString("CorpPocGrp_ConfURITemplate"));
            xdmsServiceConfigDTO.setMaxSubscrPerCorp(rs.getInt("Max_Corp_Subscrs"));
            xdmsServiceConfigDTO.setMaxSublistsPerCorp(rs.getInt("MaxSublistsPerCorp"));
            xdmsServiceConfigDTO.setMaxMembersPerCorpSublist(rs.getInt("MaxMembersPerCorpSublist"));
            xdmsServiceConfigDTO.setMaxExtContactsPerCorp(rs.getInt("MaxExtContactsPerCorp"));
            xdmsServiceConfigDTO.setMaxPOCGrpsPerCorp(rs.getInt("MaxPOCGrpsPerCorp"));
            xdmsServiceConfigDTO.setMaxMembersPerCorpPOCGrp(rs.getInt("MaxMembersPerCorpPOCGrp"));
            xdmsServiceConfigDTO.setMaxContactPerRequest(rs.getInt("MAXCONTACTSPERREQUEST"));
            xdmsServiceConfigDTO.setSupervisoryEnabled(rs.getInt("ENABLE_SUPERVISORY_OVERRIDE"));
            xdmsServiceConfigDTO.setDispatchEnabled(rs.getInt("DISPATCH_GRP_ENABLED"));
            xdmsServiceConfigDTO.setMaxDispatchGroup(rs.getInt("MAXDISPATCHGRPSPERCORP"));
            xdmsServiceConfigDTO.setMaxMembersPerDispatchGroup(rs.getInt("MAXMEMBERSPERDISPATCHGRP"));
            xdmsServiceConfigDTO.setMaxDispatchMembersPerDispatchGroup(rs.getInt("MAXNUMOFDISPATCHERINGROUP"));
            xdmsServiceConfigDTO.setBlockUnsupportedDevices(rs.getInt("BLOCK_UNSUPPORTED_DEVICES"));
            xdmsServiceConfigDTO.setEnablePocDonorRadioSupport(rs.getInt("ENABLE_POC_DONOR_RADIO_SUPPORT"));
            xdmsServiceConfigDTO.setEnableTGS(rs.getInt("ENABLE_TALKGROUP_SELECT"));
            xdmsServiceConfigDTO.setMaxCampedGroups(rs.getInt("MAXCAMPEDGROUPS"));
            xdmsServiceConfigDTO.setMaxPriority(rs.getInt("UPTO_PRIORITY"));
            xdmsServiceConfigDTO.setTgscanningClient(rs.getInt("ENABLE_TGSCANNING_CLIENT"));
            xdmsServiceConfigDTO.setMaxExtSubsPerCorp(rs.getInt("MAX_NNI_SUBSCRS_PER_CORP"));
            xdmsServiceConfigDTO.setEnableBCGrpFeature(rs.getInt("BROADCAST_GRP_ENABLED"));
            xdmsServiceConfigDTO.setMaxMemPerBCGrp(rs.getInt("MAX_MEMBERS_PER_BG"));
            xdmsServiceConfigDTO.setBlockBlackListDevices(rs.getInt("BLOCK_BLACKLIST_DEVICES"));
            xdmsServiceConfigDTO.setEnable3rdPartyPocClientSupport(rs.getInt("ENABLE_THIRD_PARTY_CLIENT"));
            xdmsServiceConfigDTO.setMaxSGMdnsPerGroup(rs.getInt("MAXSGMDNSPERGROUP"));
            xdmsServiceConfigDTO.setPttRadioScanListSize(rs.getInt("PTTRADIO_SCANLIST_SIZE"));
            xdmsServiceConfigDTO.setPttRadioChannelListSize(rs.getInt("PTTRADIO_CHANNELLIST_SIZE"));
            xdmsServiceConfigDTO.setPttRadioDefScanMode(rs.getInt("PTTRADIO_DEF_SCANMODE"));
            xdmsServiceConfigDTO.setWebDispatchEnabled(rs.getInt("WEB_DISPATCH_ENABLED"));
            xdmsServiceConfigDTO.setSubsDefPttRadio(rs.getInt("SUBSCR_DEF_PTTRADIO"));
            xdmsServiceConfigDTO.setInteropLicenceType(rs.getInt("INTEROP_LICENSE_TYPE"));
            xdmsServiceConfigDTO.setMaxSGPatchPerGrp(rs.getInt("MAX_SGMDNPATCH_PERGROUP"));
            xdmsServiceConfigDTO.setiDenInterOp(rs.getInt("iDEN_INTEROP"));
            xdmsServiceConfigDTO.setEmergFeature(rs.getInt("EMERGFEATACTIVATED"));
            xdmsServiceConfigDTO.setAmbientListening(rs.getInt("AMBIENT_ENABLED"));
            xdmsServiceConfigDTO.setDiscreteListening(rs.getInt("DISCREET_ENABLED"));
            xdmsServiceConfigDTO.setUserCheck(rs.getInt("USERCHECK_ENABLED"));
            xdmsServiceConfigDTO.setUserSvcCtrl(rs.getInt("USERSVCCTRLENABLED"));
            xdmsServiceConfigDTO.setMaxChannelsPerZone(rs.getInt("MAXCHANNELSPERZONE"));
            xdmsServiceConfigDTO.setMaxRadioChannels(rs.getInt("MAXRADIOCHANNELS"));
            xdmsServiceConfigDTO.setMaxZones(rs.getInt("MAXZONES"));
            xdmsServiceConfigDTO.setLargeGrpSupport(rs.getInt("LARGE_GROUP_SUPPORTED"));
            xdmsServiceConfigDTO.setMaxLrgGrpPerCorp(rs.getInt("NUMOF_LARGE_GROUP_PERCORP"));
            xdmsServiceConfigDTO.setMaxMemPerLrgGrp(rs.getInt("NUMOF_MBR_PER_LARGEGROUP"));
            xdmsServiceConfigDTO.setMaxLrgBGrpPerCorp(rs.getInt("NUMOF_LARGE_BGROUP_PERCORP"));
            xdmsServiceConfigDTO.setMaxMemPerLrgBGrp(rs.getInt("NUMOF_MBR_PER_LARGE_BGROUP"));
            xdmsServiceConfigDTO.setMcVideoEnabled(rs.getInt("MCVIDEOENABLED"));
            xdmsServiceConfigDTO.setMcVideoUnCfrmPullEnabled(rs.getInt("MCVIDEOUNCFRMPULLENABLED"));
            if (rs.getString("PRIVACY_AMB_DISC_LISTEN") != null) {
                xdmsServiceConfigDTO.setPrivacyAmbDiscListen(Integer.parseInt(rs.getString("PRIVACY_AMB_DISC_LISTEN")));
            } else {
                xdmsServiceConfigDTO.setPrivacyAmbDiscListen((Integer)null);
            }

            xdmsServiceConfigDTO.setMultiSimSession(rs.getInt("MULTI_SIM_SESSION"));
            xdmsServiceConfigDTO.setMcsXcapRootUriWifi(rs.getString("MCSXCAPROOTURI_WIFI"));
            xdmsServiceConfigDTO.setKmsUriWifi(rs.getString("KMSWSURI_WIFI"));
        } catch (KnDAOException var13) {
            knLogger.error(methodName, "DAO Exception - " + String.valueOf(var13));
            throw var13;
        } catch (Exception var14) {
            knLogger.error(methodName, "Unexpected exception - ", var14);
            throw KnDbUtil.processException(var14, "failed to retrieve XDMS Service Config ", KnXDMConfigLoader.getPoCPTTServerId(), "XDMS_SVC_CONFIG", query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, this.primaryConnection == null ? conn : null);
            knLogger.debug(methodName, "EXIT : XDMS Service Config -> ", xdmsServiceConfigDTO, " for tableName: ", tableName);
        }

        return xdmsServiceConfigDTO;
    }
}
