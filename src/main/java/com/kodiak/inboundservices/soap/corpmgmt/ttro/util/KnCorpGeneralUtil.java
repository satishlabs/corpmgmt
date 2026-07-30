/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.common.KnXDMCorpUserDetailsRespDTO;
import com.kodiak.common.commdto.response.IXDMResponseDTO;
import com.kodiak.common.commdto.response.KnCorpSubsUserDetailsRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMSubsAliasDetailsRespDTO;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.ggdao.KnGridGainServiceInfoDao;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpServiceInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnServiceGroupInfoDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;


import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Map;


import org.springframework.stereotype.Component;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;


@Component
public class KnCorpGeneralUtil {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpGeneralUtil.class);

    @Autowired
    KnGridGainServiceInfoDao knGridGainServiceInfoDao;

    @Autowired
    KnTTROCorpInfoDAO knTTROCorpInfoDAO;

    public static final int CONTROLLED_UPGRADE_VERSION = 2;
    public static final String WEBDISPATCHER = "WDS";
    public static final String IDM_INTF_INT_FQDN = "IDM_WS_FQDN_INT";
    public static final String IDM_WS_FQDN_INT_PORT = "IDM_WS_FQDN_INT_PORT";
    public static final String COLON = ":";
    private static final String ENABLE_OIDC = "ENABLE_OIDC";
    public static final String CREATION_DATE_OIDC = "creationdate";

    //public static final String DISPATCH_TYPE_WEB = "WEB";

    public static enum APP_ID {
        DISPATCHER("2"),
        HANDSET_STANDARD("4");

        String appId;

        APP_ID(String appId) {
            this.appId = appId;
        }

        public String value() {
            return appId;
        }
    }

    public static enum OIDC_USER_TYPE {
        DISPATCHER(1),
        OTHERS(2);

        int userType;

        OIDC_USER_TYPE(int userType) {
            this.userType = userType;
        }

        public int value() {
            return userType;
        }
    }


    public static final int DISPATCH_TYPE_WEB = 1;

    public static final String CLIENT_TYPE_WIFI_CROSS_NORMAL_RADIO = "5|10|15|16";

    public boolean isOIDCApplicable(String corpId, String service) throws SQLException, KnConnectionException, KnCorpDelegationException {
        String methodName = "isOIDCApplicable(int, String)";
        boolean ctrlUpgrade = false;
        Map<String, KnCorpServiceInfoDTO> corpServiceMap = getCorpServiceType(Integer.parseInt(corpId));
        if(corpServiceMap.containsKey(service)){
            Map<String, KnServiceGroupInfoDTO> systemService = getSystemServiceMapByGrpId(corpServiceMap.get(service).getServiceGrpId());
            if(systemService.containsKey(service)){
                String versionId = systemService.get(service).getServiceVer();
                String[] pv = versionId.split("\\.");
                if(Integer.parseInt(pv[0]) >= CONTROLLED_UPGRADE_VERSION){
                    ctrlUpgrade = true;
                }
            }
        } else {
            Map<String, KnServiceGroupInfoDTO> systemService = getSystemServiceMapByType(service);
            if(systemService.containsKey(service)){
                String versionId = systemService.get(service).getServiceVer();
                String[] pv = versionId.split("\\.");
                if(Integer.parseInt(pv[0]) >= CONTROLLED_UPGRADE_VERSION){
                    ctrlUpgrade = true;
                }
            }
        }
        knLogger.info(methodName, "ctrlUpgrade -- ", ctrlUpgrade);
        return ctrlUpgrade;
    }

    /**
     * Retrieves the ExtCorpId for the given internal corpId from TTRO (DG.POCCORPINFO table).
     *
     * @param corpId              the internal numeric corporation ID (as String)
     * @param secondaryConnection an existing secondary DB connection, or {@code null} to let the DAO resolve one
     * @return the ExtCorpId string
     * @throws KnDAOException if the corporate profile is not found or a DB error occurs
     */
    public String getExtCorpId(String corpId, Connection secondaryConnection) throws KnDAOException {
        final String methodName = "getExtCorpId(String, Connection)";
        knLogger.debug(methodName, "Input corpId: " + corpId);
        knTTROCorpInfoDAO.setConnections(null, secondaryConnection);
        String extCorpId = knTTROCorpInfoDAO.getExtCorpId(Integer.parseInt(corpId));
        knLogger.debug(methodName, "Output extCorpId: " + extCorpId);
        return extCorpId;
    }

    public Map<String, String> retriveKeyListFromCommonConfig(Collection<String> keyList, int clusterId, Connection primaryConnection) throws KnCorpDelegationException, KnConnectionException, SQLException {
        knTTROCorpInfoDAO.setConnections(primaryConnection, null);
        return knTTROCorpInfoDAO.retriveKeyListFromCommonConfig(keyList, clusterId);
    }

    public Map<String, String> retriveRtxEnvVariableInfo(Collection<String> keyList, Connection primaryConnection) throws KnCorpDelegationException, KnConnectionException, SQLException {
        knTTROCorpInfoDAO.setConnections(primaryConnection, null);
        return knTTROCorpInfoDAO.retriveRtxEnvVariableInfo(keyList);
    }

    public String getIdmFqdn(int clusterId, Connection primaryConnection) throws KnCorpDelegationException, KnConnectionException, SQLException {
        String methodName = "getIdmFqdn(int, Connection)";
        StringBuilder idmUrl = new StringBuilder();
        Collection<String> keyList =  java.util.Arrays.asList(IDM_INTF_INT_FQDN, IDM_WS_FQDN_INT_PORT);
        Map<String, String> rtxConfigValues = retriveKeyListFromCommonConfig(keyList, clusterId, primaryConnection);
        String idmFqdn = rtxConfigValues.get(IDM_INTF_INT_FQDN);
        knLogger.debug(methodName, "idmFqdn - ", idmFqdn);
        String port = rtxConfigValues.get(IDM_WS_FQDN_INT_PORT);
        knLogger.debug(methodName, "port - ", port);
        idmUrl.append(idmFqdn).append(COLON).append(port);
        return idmUrl.toString();
    }


    private Map<String, KnServiceGroupInfoDTO> getSystemServiceMapByType(String service) throws SQLException {
        return knGridGainServiceInfoDao.getSystemServiceMapByType(service);
    }

    private Map<String, KnServiceGroupInfoDTO> getSystemServiceMapByGrpId(Integer serviceGrpId) throws SQLException {
        return knGridGainServiceInfoDao.getSystemServiceMapByGrpId(serviceGrpId);
    }

    public Map<String, KnCorpServiceInfoDTO> getCorpServiceType(int corpId) throws KnCorpDelegationException, KnConnectionException, SQLException {
        return knGridGainServiceInfoDao.getCorpServiceType(corpId);
    }

    public Map<String, String> retrieveDefProfileEnableOidc(Connection primaryConnection) throws KnDAOException, SQLException, KnCorpDelegationException {
        Collection<String> keyList = new ArrayList<String>();
        keyList.add(ENABLE_OIDC);
        return retriveRtxEnvVariableInfo(keyList, primaryConnection);
    }

    public KnCorpSubsUserDetailsRespDTO populateRespIDMProfile(KnCorpSubsUserDetailsRespDTO responseDTO, KnXDMSubsAliasDetailsRespDTO subsProfileInfoDTO) {
        String methodName = "populateRespIDMProfile(KnCorpSubsUserDetailsRespDTO, KnXDMSubsAliasDetailsRespDTO)";
        knLogger.debug(methodName, "populating the XDM Response DTO ");
        if (subsProfileInfoDTO.getUserid() != null) {
            KnXDMCorpUserDetailsRespDTO idmSubscriberDTO = new KnXDMCorpUserDetailsRespDTO();
            idmSubscriberDTO.setMdn(subsProfileInfoDTO.getUserid());
            idmSubscriberDTO.setUserId(subsProfileInfoDTO.getEmail());
            idmSubscriberDTO.setAccState(subsProfileInfoDTO.getAccstate());
            if (subsProfileInfoDTO.getAttributes() != null) {
                Map<String, String> oidcAttributes = subsProfileInfoDTO.getAttributes();
                if (oidcAttributes.get(CREATION_DATE_OIDC) != null)
                    idmSubscriberDTO.setCreationDate(oidcAttributes.get(CREATION_DATE_OIDC));
            }
            responseDTO.setIdmSubscriberDTO(idmSubscriberDTO);
        }
        responseDTO.setStatus(subsProfileInfoDTO.getStatus());
        responseDTO.setStatusCode(subsProfileInfoDTO.getStatusCode().value());
        return responseDTO;
    }

    public String decodeBase64(String encodedStr) {
        String methodName = "decodeBase64(String)";
        String decodedStr = "";
        try {
            if (encodedStr != null && !encodedStr.trim().equals("")) {
                String temp = encodedStr.trim();
                byte[] strInBytes = temp.getBytes();
                byte[] encodedBytes = Base64.getDecoder().decode(strInBytes);
                decodedStr = new String(encodedBytes);
                knLogger.debug(methodName, " base64 decoding userId - ", decodedStr);
            }
        } catch (Exception e) {
            decodedStr = "INVALID-" + encodedStr.toUpperCase();
            knLogger.debug(methodName, " base64 decoding failed for String - ", encodedStr, e);
        }
        return decodedStr.trim();
    }

    public KnXDMCorpRespDTO populate(KnXDMCorpRespDTO respDTO) {
        respDTO.setResponseStatus(KnConstants.SUCCESS);
        respDTO.setResponseMessage("Success");
        respDTO.setResponseCode("00000");
        return respDTO;
    }

    public IXDMResponseDTO getFailureResponse(IXDMResponseDTO respDTO, Exception e) {
        String methodName = "getFailureResponse(IXDMResponseDTO, Exception)";
        respDTO.setResponseStatus(1);
        if (e instanceof KnException) {
            respDTO.setResponseCode(((KnException) e).getErrorCode());
            respDTO.setResponseMessage(((KnException) e).getErrorMessage());
            respDTO.setResponseStatus(KnConstants.RESPONSE_STATUS.FAILURE.value());
        } else {
            respDTO.setResponseCode(ERROR_CODE_INTERNAL_SERVER_ERROR);
            respDTO.setResponseMessage(e.getMessage());
            respDTO.setResponseStatus(KnConstants.RESPONSE_STATUS.FAILURE.value());
        }
        knLogger.debug(methodName, "Response DTO  - ", respDTO);
        return respDTO;
    }


}