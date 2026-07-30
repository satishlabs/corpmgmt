/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.common.KnSubsCameraInfo;
import com.kodiak.common.commdto.common.KnXDMSubsAliasInfoDTO;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.KnCorpSubscrFeatureSetRespDto;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnMicroserviceConfigDAO;
import com.kodiak.common.dto.KnXDMSServiceConfigDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnErrorCodes;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpDBServerDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROPrimaryConfigDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROSubscriberInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.*;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.kodiak.common.resources.KnConstants.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CORP_SOAP_VERSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

@Component
public class KnCorpSubsProvInfoUtil {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubsProvInfoUtil.class);
    private final KnMicroserviceConfigDAO microserviceConfigDAO;


    @Autowired
    private KnTTROPrimaryConfigDAO knTTROPrimaryConfigDAO;
    private Connection primaryConnection = null;

    public KnCorpSubsProvInfoUtil(Connection primaryConnection) {
        this.primaryConnection = primaryConnection;
        microserviceConfigDAO = new KnMicroserviceConfigDAO(primaryConnection);
    }

    @Autowired
    KnTTROSubscriberInfoDAO knTTROSubscriberInfoDAO;

    @Autowired
    KnTTROCorpDBServerDAO knTTROCorpDBServerDAO;

    @Autowired
    KnTTROCorpInfoDAO KnTTROCorpInfoDAO;

    public KnOPSubsProfileInfoDTO getSubscriberDetail(KnIPSubscriberInfoDTO subscriberDTO,Connection primaryConnection,Connection secondaryConnection) throws KnCorpDelegationException {
        String methodName = "getSubscriberDetails(KnIPSubscriberInfoDTO)";
        try {
            knLogger.info(methodName, "ENTRY: Input DTO - ", subscriberDTO);
            KnOPSubsProfileInfoDTO subsProfileRespDTO = new KnOPSubsProfileInfoDTO();
            Map<String, List<KnSubsAliasInfoDTO>> subsAliasIdInfoMap = null;
            boolean performPrivacyOperation = false;
            Integer privacyFlagToExecute = 0;
            try {
                String mdn = null;

                //retrieving the Subscriber Info
                if (subscriberDTO != null && subscriberDTO.getAliasInfoDTOList() != null &&
                        subscriberDTO.getAliasInfoDTOList().get(0).getAliasId() != null &&
                        subscriberDTO.getAliasInfoDTOList().get(0).getAliasIdIssuer() != null) {
                    String userId = null;
                    String aliasMdn = null;
                    Map<String, String> aliasIdIPMap = subscriberDTO.getAliasInfoDTOList().stream().collect(Collectors.toMap(
                            KnXDMSubsAliasInfoDTO::getAliasId, KnXDMSubsAliasInfoDTO::getAliasIdIssuer));
                    //selectSubsAliasIdInfo from DAO
                    subsAliasIdInfoMap = selectSubsAliasIdInfo(aliasIdIPMap,secondaryConnection);
                    knLogger.info(methodName, "subsAliasIdInfoMap: ", subsAliasIdInfoMap);
                    if (subsAliasIdInfoMap != null && !subsAliasIdInfoMap.isEmpty()) {
                        mdn = new ArrayList<>(subsAliasIdInfoMap.keySet()).get(0);
                        subscriberDTO.setMdn(mdn);
                    } else {
                        subsAliasIdInfoMap = null;
                        KnXDMSubsAliasInfoDTO aliasInfo = subscriberDTO.getAliasInfoDTOList().get(0);
                        try {
                            //retrieveSubscriberInfoByAliasMdn from DAO
                            aliasMdn = retrieveSubscriberInfoByAliasMdn(aliasInfo.getAliasId(),secondaryConnection).getMdn();
                        } catch (Exception e) {
                            knLogger.info(methodName, "No record found for requested aliasid", aliasInfo.getAliasId());
                            try {
                                //retrieveSubscriberInfoByUserId from DAO
                                userId = retrieveSubscriberInfoByUserId(aliasInfo.getAliasId(),secondaryConnection).getMdn();
                            } catch (Exception ex) {
                                knLogger.info(methodName, "No record found for requested userId", aliasInfo.getAliasId());
                            }
                        }

                        if (aliasMdn != null) {
                            knLogger.info(methodName, "The aliasMdn is ", aliasMdn, " MDN: ", mdn);
                            mdn = aliasMdn;
                            subscriberDTO.setMdn(mdn);
                        } else if (userId != null) {
                            knLogger.info(methodName, "The userID is ", userId, " MDN: ", mdn);
                            mdn = userId;
                            subscriberDTO.setMdn(mdn);
                        } else {
                            knLogger.error(methodName, "Subscriber Profile info not found");
                        }
                    }
                }
                if (subscriberDTO.getMdn() != null) {
                    mdn = subscriberDTO.getMdn();
                    if (!mdn.startsWith(TELURI)) {
                        //selectSubscriberProfile from DAO
                        subsProfileRespDTO = selectSubscriberProfile(mdn,secondaryConnection);
                    } else {
                        //retrieveSubscriberInfoByMcpttId from DAO
                        subsProfileRespDTO = retrieveSubscriberInfoByMcpttId(mdn,secondaryConnection);
                        mdn = subsProfileRespDTO.getMdn();
                    }
                }
                if (subscriberDTO.getAliasMdn() != null) {
                    //retrieveSubscriberInfoByAliasMdn from DAO
                    subsProfileRespDTO = retrieveSubscriberInfoByAliasMdn(subscriberDTO.getAliasMdn(),secondaryConnection);
                    mdn = subsProfileRespDTO.getMdn();
                }

                if (subscriberDTO.getUserId() != null) {
                    //retrieveSubscriberInfoByUserId from DAO
                    subsProfileRespDTO = retrieveSubscriberInfoByUserId(subscriberDTO.getUserId(),secondaryConnection);
                    mdn = subsProfileRespDTO.getMdn();
                }

                List<String> mcsId = new ArrayList<String>();
                if (subscriberDTO.getMcId() != null) {
                    mcsId.add(subscriberDTO.getMcId());
                } else if (subscriberDTO.getMcPttId() != null) {
                    mcsId.add(subscriberDTO.getMcPttId());
                } else if (subscriberDTO.getMcVideoId() != null) {
                    mcsId.add(subscriberDTO.getMcVideoId());
                } else if (subscriberDTO.getMcDataId() != null) {
                    mcsId.add(subscriberDTO.getMcDataId());
                }
                if (!mcsId.isEmpty()) {
                    //selectSubscriberProfileByMCSIds from DAO
                    List<KnOPSubsProfileInfoDTO> selectSubscriberProfileByMCSIds = selectSubscriberProfileByMCSIds(mcsId,secondaryConnection);
                    if (selectSubscriberProfileByMCSIds.isEmpty()) {
                        knLogger.error(methodName, "Subscriber Profile info not found");
                        throw new KnException(KnErrorCodes.BO.SUBSCRIBER_INFO_NOT_FOUND, "Subscriber Profile info not found");
                    } else {
                        subsProfileRespDTO = selectSubscriberProfileByMCSIds.get(0);
                        mdn = subsProfileRespDTO.getMdn();
                    }
                }
                String pocPttServerId = subsProfileRespDTO.getPoCHome();
                subsProfileRespDTO.setPocPttServerId(pocPttServerId);
                //retrieveSignalingCardName from DAO
                String pocServerName = retrieveSignalingCardName(pocPttServerId,primaryConnection);
                subsProfileRespDTO.setPoCHome(pocServerName);

                String presencePttServerId = subsProfileRespDTO.getPresenceHome();
                subsProfileRespDTO.setPresPttServerId(presencePttServerId);
                //retrieveSignalingCardName from DAO
                String presenceServerName = retrieveSignalingCardName(presencePttServerId,primaryConnection);
                subsProfileRespDTO.setPresenceHome(presenceServerName);
                //retrieveSignalingCardName from DAO
                String xdmServerName = retrieveSignalingCardName(KnXDMConfigLoader.getPoCPTTServerId(),primaryConnection);
                subsProfileRespDTO.setXDMSHome(xdmServerName);


                long etag = subscriberDTO.getIfNoneMatch();
                // Get current etag
                long currentEtag = subsProfileRespDTO.getLastProfileUpdateTime();
                if (etag > 0 && currentEtag == etag) {
                    knLogger.debug(methodName, "Etag matches while get subscriber: ", etag);
                }

                ArrayList<Integer> roamingTypes = new ArrayList<Integer>();
                //retrieve subscriber client type
                String subClientType = String.valueOf(subsProfileRespDTO.getSubsClientType());
                int clientType = subsProfileRespDTO.getSubsClientType();
                knLogger.debug(methodName, "Client type - ", clientType);

                //retrieve TP userMdnMap
                if ((KnConstants.SUBS_CLIENT_TYPE.THIRDPARTYPOCCLIENT.value() == clientType) ||
                        (KnConstants.SUBS_CLIENT_TYPE.MOBILE_CLIENT.value() == clientType) ||
                        (KnConstants.SUBS_CLIENT_TYPE.THIRDPARTYDISPATCHERCLIENT.value() == clientType)) {
                    List<String> tpMdnList = new ArrayList<>();
                    tpMdnList.add(mdn);
                    Map<String, KnTPUserAccountDTO> tpMdnMap = retrieveTPUserAccountForMDNs(tpMdnList,secondaryConnection);
                    knLogger.debug(methodName, "MDN List - ", KnGDPRTemplate.mdnList(tpMdnMap.keySet()));

                    KnTPUserAccountDTO tpUserAccountDTO = tpMdnMap.get(mdn);
                    if (tpUserAccountDTO != null) {
                        subsProfileRespDTO.setTpUser(tpUserAccountDTO.getTpUser());
                        subsProfileRespDTO.setTpAccount(tpUserAccountDTO.getTpAccount());
                    }
                }

                if (KnConstants.SUBS_CLIENT_TYPE.STANDALONECAMERA.value() == clientType) {
                    knLogger.debug(methodName, " ClientType - ", clientType, " CameraInfo - ", subsProfileRespDTO.getCameraType());

                    KnOPSubsProfileInfoDTO subsProfileInfDTO = getSubscriberCameraInfo(subsProfileRespDTO.getMdn(),secondaryConnection);
                    if (subsProfileInfDTO != null && subsProfileInfDTO.getCameraInfo() != null) {
                        KnSubsCameraInfo cameraInfo = new KnSubsCameraInfo();
                        cameraInfo.setCameraSerialId(subsProfileInfDTO.getCameraInfo().getCameraSerialId());
                        cameraInfo.setIpIdentifier(subsProfileInfDTO.getCameraInfo().getIpIdentifier());
                        knLogger.debug(methodName, " CameraSerialId - ", cameraInfo.getCameraSerialId(), " IpIdentifier - ", cameraInfo.getIpIdentifier());
                        subsProfileRespDTO.setCameraInfo(cameraInfo);
                    }
                }

                //retrieve raoming NA client type from cache/DB
                Map<String, String> paramNameValueMap = retrieveRTXConfigValues(primaryConnection);
                if (null == paramNameValueMap.get(KnConstants.ROAM_NA_CLIENT_TYPES)) {
                    throw new KnException(KnErrorCodes.BO.SERVER_CONFIGURATION_FAILURE, "ROAM_NA_CLIENT_TYPE parameter not found");
                }
                String paramValue = (String) paramNameValueMap.get(KnConstants.ROAM_NA_CLIENT_TYPES);
                List<String> roamNAClientTypes = new ArrayList<>();
                if (null != paramValue) {
                    roamNAClientTypes = Arrays.asList(paramValue.split(","));
                }

                Integer roamingAllowed = null;
                if (roamNAClientTypes.contains(subClientType)) {
                    knLogger.debug(methodName, "MDN client type present in ROAMING NOT APPLICABLE CLIENT TYPE ", subClientType);
                    roamingAllowed = -1;
                    roamingTypes.add(roamingAllowed);
                } else {
                    //retrieving the Subscriber Roaming Profile
                    List<Integer> roamingTypeIds = selectRoamingTypes(mdn,secondaryConnection);
                    Map<Integer, String> supportedRoamingInfo = retrieveRoamingClusterId(primaryConnection);

                    for (int roamingId : roamingTypeIds) {
                        if (supportedRoamingInfo.get(roamingId) != null) {
                            roamingTypes.add(Integer.parseInt(supportedRoamingInfo.get(roamingId)));
                        }
                    }
                    roamingAllowed = retrieveRoamingTypeClusterIds(roamingTypeIds,primaryConnection);
                }

                subsProfileRespDTO.setRoamingTypes(roamingTypes);
                subsProfileRespDTO.setRoamingAllowed(roamingAllowed);

                //retrieving the Ext CorpId.
                String extCorpId = null;
                if (subsProfileRespDTO.getCorporateSubscriptionType() == KnConstants.CORP_SUBSCRIPTION_TYPE.CORPORATE.value()) {
                    extCorpId = getExtCorpId(subsProfileRespDTO.getCorpId(),secondaryConnection);
                    KnOPCorpProfileInfoDTO corpProfileInfoDTO = getCorpProfileInfo(extCorpId,secondaryConnection);
                    subsProfileRespDTO.setCorporateName(corpProfileInfoDTO.getCorporateName());
                    subsProfileRespDTO.setExtCorpId(extCorpId);
                    subsProfileRespDTO.setAccountId(extCorpId);
                    if (corpProfileInfoDTO.getPairedContactListId() == 0) {
                        subsProfileRespDTO.setPairingInd(false);
                    } else {
                        subsProfileRespDTO.setPairingInd(true);
                    }

                }

                //retrive Tier pkg and addon pkg details
                Map<String, Map<String, Integer>> pkgIdMap = new HashMap<>();
                Map<String, Integer> pkgId = new HashMap<>();
                KnOPSubsAddlInfoProfileDTO subsAddlInfoProfile = selectSubscriberAddlProfile(mdn,secondaryConnection);
                if (subsAddlInfoProfile != null && subsAddlInfoProfile.getTierPkgCode() != null) {
                    pkgId.put(subsAddlInfoProfile.getTierPkgCode(), KnConstants.TIER_PKG_TYPE);
                }

                List<String> subsAddonPkgs = selectSubAddOnPkgs(mdn,secondaryConnection);
                if (subsAddonPkgs != null) {
                    for (String pkgCode : subsAddonPkgs) {
                        pkgId.put(pkgCode, KnConstants.ADDON_PKG_TYPE);
                    }
                }
                pkgIdMap.put(KnConstants.ADD_ACTION, pkgId);

                //Privacy Opt Status starts
                KnOPSubsProfileInfoDTO existingProfileInfoDTO = null;
                Integer privacyAmbDiscListenFromXDMS_SVC_CONFIG = null;

                mdn = subsProfileRespDTO.getMdn();
                knLogger.debug(methodName, "mdn:: " + KnGDPRTemplate.mdn(mdn));

                existingProfileInfoDTO = selectSubscriberProfile(mdn,secondaryConnection);
                knLogger.info(methodName, "existingProfileInfoDTO: ", existingProfileInfoDTO);

                // boolean privacyAmbDiscListenFlag = false;
                Integer privacyAmbDiscListen;
                //if the subscriber is a corp or corp-public type then we will retirve the extcorpid of the corp
                int corpIdFromSubscr = existingProfileInfoDTO.getCorpId();
                knLogger.debug(methodName, "corpIdFromSubscr: " + corpIdFromSubscr);
                if (corpIdFromSubscr != 0) {
                    privacyAmbDiscListen = getPrivacyAmbDiscListenFlag(corpIdFromSubscr,secondaryConnection);
                    knLogger.debug(methodName, "privacyAmbDiscListen::" + privacyAmbDiscListen);
                    if (privacyAmbDiscListen == null) {
                        KnXDMSServiceConfigDTO xdmsServiceConfigsDTO = retrieveXDMSServiceConfig(primaryConnection);
                        knLogger.debug(methodName, "xdmsServiceConfigsDTO::" + xdmsServiceConfigsDTO);

                        privacyAmbDiscListenFromXDMS_SVC_CONFIG = xdmsServiceConfigsDTO.getPrivacyAmbDiscListen();
                        knLogger.debug(methodName, "privacyAmbDiscListenFromXDMS_SVC_CONFIG::" + privacyAmbDiscListenFromXDMS_SVC_CONFIG);
                        privacyFlagToExecute = privacyAmbDiscListenFromXDMS_SVC_CONFIG;
                    } else {
                        //PERFORM THE REQUIRED OPERATION
                        //performPrivacyOperation=true;
                        privacyFlagToExecute = privacyAmbDiscListen;
                        knLogger.debug(methodName, "privacyFlagToExecute - ", privacyFlagToExecute +
                                "performPrivacyOperation:" + performPrivacyOperation);
                    }
                }
                knLogger.debug(methodName, "performPrivacyOperation:" + performPrivacyOperation);

                subsProfileRespDTO.setPerformPrivacyOperation(performPrivacyOperation);
                subsProfileRespDTO.setPrivacyValueToExecute(privacyFlagToExecute);

                if (subsProfileRespDTO.getUserProfileIndex() != 0) {
                    String profileName = null;
                    profileName = selectUserProfileName(mdn,secondaryConnection);
                    if (profileName != null) {
                        subsProfileRespDTO.setUserProfileName(profileName);
                    }
                }

                String deviceId = getDeviceId(mdn,secondaryConnection);
                if (deviceId != null) {
                    subsProfileRespDTO.setDeviceId(deviceId);
                }

                if (subsAliasIdInfoMap == null) {
                    subsAliasIdInfoMap = selectSubsAliasIdInfoByMdn(Arrays.asList(mdn),secondaryConnection);
                }

                if (subsAliasIdInfoMap.get(mdn) != null) {
                    List<KnSubsAliasInfoDTO> alaisInfo = subsAliasIdInfoMap.get(mdn);
                    List<KnXDMSubsAliasInfoDTO> listaliasInfoDTO = new ArrayList<KnXDMSubsAliasInfoDTO>();
                    for (KnSubsAliasInfoDTO alias : alaisInfo) {
                        KnXDMSubsAliasInfoDTO aliasInfoDTO = new KnXDMSubsAliasInfoDTO(alias.getAliasId(), alias.getAliasIdIssuer(), alias.getAliasIdType());
                        listaliasInfoDTO.add(aliasInfoDTO);
                    }
                    subsProfileRespDTO.setAliasInfoDTOList(listaliasInfoDTO);
                }

            } catch (KnException e) {
                knLogger.error(methodName, "Exception occurred while get Subscriber Details", e);
            }
            knLogger.info(methodName, "EXIT:  getSubscriberDetails - ", subsProfileRespDTO);
            return subsProfileRespDTO;
        } catch (Exception e) {
            knLogger.error(methodName, "Error while fetching subscriber info from DAO", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error", e);
        }
    }

    public KnCorpSubsResquestDTO getKnCorpSubsResquestDTO(KnTransactionInfo transactionInfo, String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn, String userId) {
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        if (subscriberMdn != null) {
            xdmRequest.setSubscriberMdn(subscriberMdn);
        } else if (aliasMdn != null) {
            xdmRequest.setAliasMdn(aliasMdn);
        } else if (userId != null) {
            xdmRequest.setUserId(userId.toLowerCase());
        }
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GET_CORP_SUBSCRIBER_DETAILS));
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = transactionInfo.getMasterListVersionId();
        customParamMap.put(MASTERLISTVERSIONID, masterListVersionId);
        if (inContextIdInfo != null) {
            customParamMap.put(IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(IDLIST, idListCollection);
            }
        }
        // customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        return xdmRequest;
    }

    public void validateSubAuthStatus(List<String> mdns, Connection primaryConnection, Connection secondaryConnection) throws KnDAOException {
        final String methodName = "validateSubAuthStatus";

        if (mdns != null && !mdns.isEmpty() && mdns.stream().anyMatch(Objects::nonNull)) {
            knLogger.info(methodName, "Validating MDNs service auth status - ", mdns);

            knTTROSubscriberInfoDAO.setConnections(primaryConnection, secondaryConnection);
            // Fetch the map containing MDN and service auth status
            Map<String, Integer> subscriberServiceAuthStatusMap = knTTROSubscriberInfoDAO.getSubscriberServiceAuthStatus(mdns);

            for (Map.Entry<String, Integer> entry : subscriberServiceAuthStatusMap.entrySet()) {
                String currentMdn = entry.getKey();
                Integer subscriberServiceAuthStatus = entry.getValue();

                // Validate the service auth status for each MDN
                if (subscriberServiceAuthStatus != null
                        && KnConstants.SERVICE_AUTH_STATUS.MARKED_FOR_ASYNC_DELETION.value() == subscriberServiceAuthStatus) {
                    knLogger.error(methodName, "Inactive subscriber deletion in-progress for MDN=", currentMdn, " ServiceAuthStatus: ", subscriberServiceAuthStatus);
                    //throw new KnProvBOException(com.kodiak.xdms.server.subsmgmt.resources.KnErrorCodes.Validator.INACTIVE_SUBSCRIBER_DELETE_IN_PROGRESS, "Inactive subscriber deletion in-progress for MDN: " + currentMdn);
                }
            }
        }
    }

    public KnCorpSubscrFeatureSetRespDto getSubscriberFeatureSets(String corpId) throws KnCorpDelegationException {
        return knTTROSubscriberInfoDAO.getSubscriberFeatureSets(corpId);
    }

    public Collection<KnCorpSubscriberDTO> getSubscriberProfileInfo(Collection<String> mdnList, int corpId, Connection secondaryConnection) throws KnCorpDelegationException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.getSubscriberProfileInfo(mdnList, corpId);
    }
    public KnOPSubsProfileInfoDTO retrieveSubscriberInfoByAliasMdn(String aliasMdn,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.retrieveSubscriberInfoByAliasMdn(aliasMdn);
    }
    public KnOPSubsProfileInfoDTO retrieveSubscriberInfoByUserId(String userId,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.retrieveSubscriberInfoByUserId(userId);
    }
    public KnOPSubsProfileInfoDTO selectSubscriberProfile(String mdn,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.selectSubscriberProfile(mdn);
    }
    public KnOPSubsProfileInfoDTO retrieveSubscriberInfoByMcpttId(String mcpttId,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.retrieveSubscriberInfoByMcpttId(mcpttId);
    }
    public List<KnOPSubsProfileInfoDTO> selectSubscriberProfileByMCSIds(List<String> mcsIds,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.selectSubscriberProfileByMCSIds(mcsIds);
    }
    public String retrieveSignalingCardName(String pttServerId,Connection primaryConnection) throws KnDAOException {
        knTTROCorpDBServerDAO.setConnections(primaryConnection, null);
        return knTTROCorpDBServerDAO.retrieveSignalingCardName(pttServerId);
    }
    public Map<String, KnTPUserAccountDTO> retrieveTPUserAccountForMDNs(List<String> mdns,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.retrieveTPUserAccountForMDNs(mdns);
    }
    public KnOPSubsProfileInfoDTO getSubscriberCameraInfo(String mdn,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.getSubscriberCameraInfo(mdn);
    }
    public Map<String, String> retrieveRTXConfigValues(Connection primaryConnection) throws KnDAOException {
        knTTROPrimaryConfigDAO.setConnections(primaryConnection);
        return knTTROPrimaryConfigDAO.retrieveRTXConfigValues();
    }
    public ArrayList<Integer> selectRoamingTypes(String mdn, Connection secondaryConnection) throws KnDAOException {
        knTTROCorpDBServerDAO.setConnections(secondaryConnection, null);
        return knTTROCorpDBServerDAO.selectRoamingTypes(mdn);
    }
    public Map<Integer, String> retrieveRoamingClusterId(Connection primaryConnection) throws KnDAOException {
        knTTROCorpDBServerDAO.setConnections(primaryConnection, null);
        return knTTROCorpDBServerDAO.retrieveRoamingClusterId();
    }
    public Integer retrieveRoamingTypeClusterIds(List<Integer> clusterIds,Connection primaryConnection) throws KnDAOException {
        knTTROCorpDBServerDAO.setConnections(primaryConnection, null);
        return knTTROCorpDBServerDAO.retrieveRoamingTypeClusterIds(clusterIds);
    }
    public String getExtCorpId(int corpId,Connection secondaryConnection) throws KnDAOException {
        KnTTROCorpInfoDAO.setConnections(secondaryConnection, null);
        return KnTTROCorpInfoDAO.getExtCorpId(corpId);
    }
    public KnOPCorpProfileInfoDTO getCorpProfileInfo(String extCorpId,Connection secondaryConnection) throws KnDAOException {
        KnTTROCorpInfoDAO.setConnections(secondaryConnection, null);
        return KnTTROCorpInfoDAO.getCorpProfileInfo(extCorpId);
    }
    public KnOPSubsAddlInfoProfileDTO selectSubscriberAddlProfile(String mdn,Connection secondaryConnection) throws KnDAOException {
        KnTTROCorpInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.selectSubscriberAddlProfile(mdn);
    }
    public List<String> selectSubAddOnPkgs(String mdn,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.selectSubAddOnPkgs(mdn);
    }
    public Integer getPrivacyAmbDiscListenFlag(int corpId,Connection secondaryConnection) throws KnDAOException {
        KnTTROCorpInfoDAO.setConnections(secondaryConnection, null);
        return KnTTROCorpInfoDAO.getPrivacyAmbDiscListenFlag(corpId);
    }
    public KnXDMSServiceConfigDTO retrieveXDMSServiceConfig(Connection primaryConnection) throws KnDAOException {
        knTTROPrimaryConfigDAO.setConnections(primaryConnection);
        return knTTROPrimaryConfigDAO.retrieveXDMSServiceConfig();
    }
    public String selectUserProfileName(String mdn,Connection secondaryConnection) throws KnDAOException {
        knTTROSubscriberInfoDAO.setConnections(secondaryConnection, null);
        return knTTROSubscriberInfoDAO.selectUserProfileName(mdn);
    }
    public String getDeviceId(String deviceSubscriberMdn,Connection secondaryConnection) throws KnDAOException {
        knTTROCorpDBServerDAO.setConnections(secondaryConnection, null);
        return knTTROCorpDBServerDAO.getDeviceId(deviceSubscriberMdn);
    }
    public Map<String, List<KnSubsAliasInfoDTO>> selectSubsAliasIdInfoByMdn(Collection<String> mdnList, Connection secondaryConnection) throws KnDAOException {
        knTTROCorpDBServerDAO.setConnections(secondaryConnection, null);
        return knTTROCorpDBServerDAO.selectSubsAliasIdInfoByMdn(mdnList);
    }
    public Map<String, List<KnSubsAliasInfoDTO>> selectSubsAliasIdInfo(Map<String, String> aliasIdIPMap,Connection secondaryConnection) throws KnDAOException {
        knTTROCorpDBServerDAO.setConnections(secondaryConnection, null);
        return knTTROCorpDBServerDAO.selectSubsAliasIdInfo(aliasIdIPMap);
    }
    public KnCorpProfileDTO getProfileDetails(int corpId,Connection secondaryConnection) throws KnDAOException, SQLException, KnCorpDelegationException {
        KnTTROCorpInfoDAO.setConnections(null, secondaryConnection);
        return KnTTROCorpInfoDAO.getProfileDetails(corpId);
    }
    public Map<String, String> retrieveSubscriberInfoByAliasMdn(Collection<String> aliasMdnList,Connection secondaryConnection) throws KnDAOException, KnCorpDelegationException {
        knTTROSubscriberInfoDAO.setConnections(null, secondaryConnection);
        return knTTROSubscriberInfoDAO.retrieveSubscriberInfoByAliasMdn(aliasMdnList);
    }
    public Map<String, String> getMdnByUsingUserId(Collection<String> userIds,Connection secondaryConnection) throws KnDAOException, KnCorpDelegationException {
        knTTROSubscriberInfoDAO.setConnections(null, secondaryConnection);
        return knTTROSubscriberInfoDAO.getMdnByUsingUserId(userIds);
    }


    public List<KnSubsDestEmergencyAttributesDTO> getEmergAttributes(String mdn, Connection secondaryConnection) throws KnCorpDelegationException, KnDAOException, SQLException {
        knTTROSubscriberInfoDAO.setConnections(null,secondaryConnection);
        return knTTROSubscriberInfoDAO.getSubsDestEmergencyAttributes(mdn);
    }

    public KnSubsEmergencyAttributesDTO getSubsEmergencyAttributes(String mdn, int corpId, Connection secondaryConnection) throws KnCorpDelegationException, KnDAOException, SQLException {
        knTTROSubscriberInfoDAO.setConnections(null,secondaryConnection);
        return knTTROSubscriberInfoDAO.getSubsEmergencyAttributes(mdn, corpId);
    }
}