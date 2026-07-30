/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.common.KnXDMCorpUserDetailsRespDTO;
import com.kodiak.common.commdto.common.KnUserEmergencyAttributes;
import com.kodiak.common.commdto.request.KnCorpSubsEmergencyRequestDTO;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.request.KnXDMSubsAliasDetailsReqDTO;
import com.kodiak.common.commdto.response.KnCorpSubsInfoRespDTO;
import com.kodiak.common.commdto.response.KnCorpSubsUserDetailsRespDTO;
import com.kodiak.common.commdto.response.KnCorpSubscrFeatureSetRespDto;
import com.kodiak.common.commdto.response.KnXDMSubsAliasDetailsRespDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubsDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegatorUtil;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetSubscFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROSubscriberInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.*;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnErrorCodes;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.*;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnEmergUserDestRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPEmergencyInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPSubscriberInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnMDNInfoDto;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnOPSubsProfileInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpEmergDestUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvRespUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnCorpSubsMgmtBusinessValidation;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import static com.kodiak.common.resources.KnConstants.*;
import static com.kodiak.common.resources.KnConstants.SERVICE_AUTH_STATUS.ACTIVATED;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpGeneralUtil.DISPATCH_TYPE_WEB;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpGeneralUtil.WEBDISPATCHER;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CORP_SOAP_VERSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

@Service
public class KnCorpSubsMgmtTTROService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubsMgmtTTROService.class);

    @Autowired
    private KnCorpSubsMgmtBusinessValidation businessValidation;

    @Autowired
    private KnCorpSubsProvInfoUtil corpSubsProvInfoUtil;

    @Autowired
    private KnCorpEmergDestUtil corpEmergDestUtil;

    @Autowired
    private KnCorpSubsProvRespUtil corpSubsProvRespUtil;

    @Autowired
    private final com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil knCorpActivationUtil;

    KnReqResPopulationUtil resPopulationUtil;

    public KnCorpSubsMgmtTTROService(com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil knCorpActivationUtil) {
        this.knCorpActivationUtil = knCorpActivationUtil;
        resPopulationUtil = KnReqResPopulationUtil.getInstance();
    }

    @Autowired
    private KnCorpSubsProvInfoUtil corpSubsResquestDTO;

    @Autowired
    KnTTROSubscriberInfoDAO knTTROSubscriberInfoDAO;

    @Autowired
    KnCorpGeneralUtil knCorpGeneralUtil;

    @Autowired
    KnManageSyncUserProfileUtil knManageSyncUserProfileUtil;

    public ICorpResponseDTO getSubscriberDetail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                                String userId, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

        final String methodName = "getSubscriberDetails(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";

        Connection primaryConnection = null;
        Connection secondaryConnection = null;
        try {
            knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(subscriberMdn));
            ICorpResponseDTO resp = new KnSubsDetailsResponse();
            KnCorpSubsInfoRespDTO respDto = new KnCorpSubsInfoRespDTO();
            KnCorpSubsResquestDTO xdmRequest = corpSubsResquestDTO.getKnCorpSubsResquestDTO(transactionInfo, corpId, inContextIdInfo, subscriberMdn, aliasMdn, userId);
            KnMessage respMsg = null;

            // TODO 1. create connection
            if(KnDbManager.shouldUseSingleConnectionPerApi()) {
                primaryConnection = KnDbManager.getPrimaryConnection();
                secondaryConnection = KnDbManager.getSecondaryConnection();
            }

            // TODO 2. Business validation
            businessValidation.validateSubscriberInput(xdmRequest, primaryConnection, secondaryConnection);
            businessValidation.getSubscriberDetailsBusinessValidation(xdmRequest);

            // TODO 3. DAO call via util
            KnIPSubscriberInfoDTO subscriberInfoDTO = new KnIPSubscriberInfoDTO();
            // populating the prov library DTO
            String mdn = xdmRequest.getSubscriberMdn();
            subscriberInfoDTO.setMdn(mdn);
            subscriberInfoDTO.setAliasMdn(xdmRequest.getAliasMdn());
            subscriberInfoDTO.setUserId(xdmRequest.getUserId());
            KnOPSubsProfileInfoDTO respDTO = corpSubsProvInfoUtil.getSubscriberDetail(subscriberInfoDTO,primaryConnection,secondaryConnection);

            //TODO 4. prepare response

            respDto = corpSubsProvRespUtil.populateRespSubscriberProfile(respDto,respDTO);
            corpSubsProvRespUtil.populateSuccess(respDto);

            // TODO 5. Process response
            resp = resPopulationUtil.getSubscriberDetailsResponsePopulation(respDto, null);

            return resp;
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Response status while receiving response from XDM Server");
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
        } finally {
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                KnDbUtil.closeConnection(primaryConnection);
                KnDbUtil.closeConnection(secondaryConnection);
            }
        }
    }

    /**
     * Fetches all corporate subscriber feature sets for the given corporate ID.
     * Logs the process, retrieves data, sets success response details, and populates the response.
     * Handles exceptions by logging and rethrowing them as {@link KnCorpDelegationException}.
     * Returns the populated response DTO.
     */
    public ICorpResponseDTO getAllCorpSubscrFeatureSet(String corpId, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        String methodName = "getAllCorpSubscrFeatureSets()";
        knLogger.info(methodName, "ENTRY : Input corpId Passed - ", corpId, ", util--->", util);
        ICorpResponseDTO resp = new KnJsonGetSubscFSResponse();
        Connection secondaryConnection = null;
        try {
            if (com.kodiak.microservices.platform.timesten.KnDbManager.shouldUseSingleConnectionPerApi()) {
                secondaryConnection = com.kodiak.microservices.platform.timesten.KnDbManager.getSecondaryConnection();
            }
            knTTROSubscriberInfoDAO.setConnections(null, secondaryConnection);
            KnCorpSubscrFeatureSetRespDto subscriberFeatureSets = corpSubsProvInfoUtil.getSubscriberFeatureSets(corpId);
            subscriberFeatureSets.setResponseStatus(KnConstants.SUCCESS);
            subscriberFeatureSets.setResponseCode(KnConstants.SUCCESS_CODE);
            subscriberFeatureSets.setResponseMessage("Success");
            resp = resPopulationUtil.getAllCorpSubscrFeatureSetsResponsePopulation(subscriberFeatureSets, util);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException while fetching subscriber feature sets", e.getErrorCode());
            throw new KnCorpDelegationException(e.getErrorCode(), "Exception occurred while fetching subscriber feature sets");
        } catch (Exception e) {
            knLogger.error(methodName, "Error while fetching subscriber feature sets", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception occurred while fetching subscriber feature sets");
        }
        knLogger.info(methodName, "EXIT : Returning Response - ");
        return resp;
    }

    public ICorpResponseDTO getCorpSubsUserProfile(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, KnInContextIdInfo inContextIdInfo, String mdn, String userId, String aliasMdn, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        String methodName = "getCorpSubsUserProfile()";
        knLogger.info(methodName, "ENTRY : Input corpId Passed - ", corpId);
        KnCorpSubsUserDetailsRespDTO respDto = new KnCorpSubsUserDetailsRespDTO();
        Connection primaryConnection = null;
        Connection secondaryConnection = null;
        try {
            //Getting DB Connections
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                primaryConnection = KnDbManager.getPrimaryConnection();
                secondaryConnection = KnDbManager.getSecondaryConnection();
            }
            KnCorpProfileDTO corpProfile = corpSubsProvInfoUtil.getProfileDetails(Integer.parseInt(corpId), secondaryConnection);
            //String xdmsHome = corpProfile.getXdmsHome();
            KnContactDetailsPersistDTO persistDTO = new KnContactDetailsPersistDTO();
            persistDTO.setReqCorpId(Integer.parseInt(corpId));
            if (aliasMdn != null && !aliasMdn.isEmpty()) {
                List<String> aliasMdnList = new ArrayList<>();
                aliasMdnList.add(aliasMdn);
                Map<String, String> aliasMdnMap = corpSubsProvInfoUtil.retrieveSubscriberInfoByAliasMdn(aliasMdnList, secondaryConnection);
                knLogger.debug(methodName, "aliasMdnList: - ", KnGDPRTemplate.mdnList(aliasMdnList), "aliasMdnMap: ", KnGDPRTemplate.mdnMap(aliasMdnMap));
                if (!aliasMdnMap.isEmpty()) {
                    mdn = aliasMdnMap.get(aliasMdn);
                }
                persistDTO.setAliasMdnList(aliasMdnList);
                persistDTO.setAliasMdnMap(aliasMdnMap);
            } else if (userId != null) {
                List<String> userIds = new ArrayList<>();
                userIds.add(userId);
                Map<String, String> userIdMap = corpSubsProvInfoUtil.getMdnByUsingUserId(userIds, secondaryConnection);
                knLogger.debug(methodName, "userIds: - ", userIds, "userIdMap: ", userIdMap);
                if (!userIdMap.isEmpty()) {
                    mdn = userIdMap.get(userId);
                }
                persistDTO.setUserIdList(userIds);
                persistDTO.setUserIdMap(userIdMap);
            }

            KnOPSubsProfileInfoDTO subscProfile = null;
            knLogger.debug(methodName, "Fetch the subscriber profile ");
            if (mdn != null) {
                try {
                    subscProfile = corpSubsProvInfoUtil.selectSubscriberProfile(mdn, secondaryConnection);
                }catch (KnDAOException e) {
                    knLogger.error(methodName, "Subscriber profile not found ");
                    throw new KnCorpDelegationException(KnErrorCodes.Validator.INVALID_POC_SUBSCRIBERS, " Invalid subscriber profile");
                }
                persistDTO.setAllowedClientTypes(String.valueOf(subscProfile.getClientType()));
                if (subscProfile.getClientType() == KnCorpActivationUtil.SUBSCR_CLIENT_TYPE.DISPATCH_CLIENT.value()) {
                    persistDTO.setWebDispatcherFlag(true);
                }
                persistDTO.setSubsCorpId(subscProfile.getCorpId());
                persistDTO.setLicenseType(subscProfile.getLicenseType());
            } else {
                persistDTO.setSubsCorpId(Integer.parseInt(corpId));
            }
            //persistDTO.setInputDTO(ipSubscriberInfoDTO);
            persistDTO.setWebDispatcherEnabled(corpProfile.getWebDispatchEnabled());
            persistDTO.setAliasMdn(aliasMdn);
            knLogger.debug(methodName, "Validating input for business validation ", persistDTO);
            businessValidation.getCorpSubsUserProfileBusinessValidation(persistDTO, mdn, respDto);
            knLogger.debug(methodName, "Validation completed Successfully.");

            //If the validation is successful , proceed to fetch the profile from IDM/OIDC
            //if (KnConstants.RESPONSE_STATUS.SUCCESS.value() ==  corpResponseDTO.getStatus()) {
                /*KnIPSubscriberInfoDTO subscrInfoDTO = new KnIPSubscriberInfoDTO();
                KnCorpSubsResquestDTO reqDto = (KnCorpSubsResquestDTO) requestDTO;
                subscrInfoDTO.setMdn(reqDto.getSubscriberMdn());
                subscrInfoDTO.setUserId(reqDto.getUserId());
                subscrInfoDTO.setAliasMdn(reqDto.getAliasMdn());*/
            //TODO we have the subscriber profile

                /*
                Is the subsProfile fetching all the data
                 */
            //KnOPSubsProfileInfoDTO subsProfileInfoDTO = provClientIntf.getSubscriberDetails(subscrInfoDTO, persisterTxn);
            int clusterId = Integer.parseInt(System.getenv(CLUSTERID_ENV_NAME));
            knLogger.debug(methodName, " clusterId - ", clusterId);
            String idmFqdn = knCorpGeneralUtil.getIdmFqdn(clusterId, primaryConnection);
            knLogger.debug(methodName, "idmFqdn - ", idmFqdn);
            KnXDMSubsAliasDetailsRespDTO oidcResponse = null;
            boolean isOIDCApplicable = knCorpGeneralUtil.isOIDCApplicable(corpId, WEBDISPATCHER);
            String appId = subscProfile.getDispatchType() == DISPATCH_TYPE_WEB ? KnCorpGeneralUtil.APP_ID.DISPATCHER.value() : KnCorpGeneralUtil.APP_ID.HANDSET_STANDARD.value();
            if ((subscProfile.getClientPVmajorVer() >= PROTOCOL_VERSION_13)
                    || (subscProfile.getServiceAuthStatus() != ACTIVATED.value() && subscProfile.getClientPVmajorVer() == 0 && isOIDCApplicable)
                    || (subscProfile.getClientPVmajorVer() == 0 && (subscProfile.getLicenseType() == ENABLED || String.valueOf(subscProfile.getSubsClientType()).matches(KnCorpGeneralUtil.CLIENT_TYPE_WIFI_CROSS_NORMAL_RADIO)))
                    || (isOIDCApplicable && appId.equals(KnCorpGeneralUtil.APP_ID.DISPATCHER.value())) || (appId.equals(KnCorpGeneralUtil.APP_ID.HANDSET_STANDARD.value()))) {
                KnXDMSubsAliasDetailsReqDTO oidcSubsDto = new KnXDMSubsAliasDetailsReqDTO();
                if (mdn != null) {
                    oidcSubsDto.setUserid(mdn);
                } else if (aliasMdn != null) {
                    oidcSubsDto.setUserid(aliasMdn);
                } else {
                    oidcSubsDto.setUserid(subscProfile.getMdn());
                }
                if (subscProfile.getSubsClientType() == KnCorpActivationUtil.SUBSCR_CLIENT_TYPE.DISPATCH_CLIENT.value()) {
                    oidcSubsDto.setUserid(subscProfile.getUserId());
                }
                oidcResponse = knManageSyncUserProfileUtil.notifyIDMIntfForOIDCMgmt(oidcSubsDto, appId, idmFqdn, null, HttpMethod.GET, primaryConnection);
                if (HttpStatus.NOT_FOUND.equals(oidcResponse.getStatusCode())
                        && (subscProfile.getServiceAuthStatus() != ACTIVATED.value() && subscProfile.getClientPVmajorVer() == 0
                        && isOIDCApplicable && KnCorpGeneralUtil.APP_ID.DISPATCHER.value().equals(appId))) {
                    KnXDMCorpUserDetailsRespDTO idmSubscriberDTO = new KnXDMCorpUserDetailsRespDTO();
                    idmSubscriberDTO.setUserId(subscProfile.getUserId());
                    knLogger.debug(methodName, "idmSubscriberDTO - ", idmSubscriberDTO, "idmFqdn - ", idmFqdn);
                    respDto = knManageSyncUserProfileUtil.notifyIDMIntf(idmSubscriberDTO, idmFqdn, null, HttpMethod.GET);
                }
            } else if ((subscProfile.getClientPVmajorVer() != 0 && subscProfile.getClientPVmajorVer() < PROTOCOL_VERSION_13)
                    || (subscProfile.getClientPVmajorVer() == 0 && !isOIDCApplicable)) {
                KnXDMCorpUserDetailsRespDTO idmSubscriberDTO = new KnXDMCorpUserDetailsRespDTO();
                idmSubscriberDTO.setUserId(subscProfile.getUserId());
                if (subscProfile.getSubsClientType() == KnCorpActivationUtil.SUBSCR_CLIENT_TYPE.DISPATCH_CLIENT.value()) {
                    idmSubscriberDTO.setUserId(subscProfile.getUserId());
                }
                knLogger.debug(methodName, "idmSubscriberDTO - ", idmSubscriberDTO, "idmFqdn - ", idmFqdn);
                respDto = knManageSyncUserProfileUtil.notifyIDMIntf(idmSubscriberDTO, idmFqdn, null, HttpMethod.GET);
            }
            if (HttpStatus.OK.equals(respDto.getStatusCode()) && respDto.getIdmSubscriberDTO() != null) {
                String decodedUserId = knCorpGeneralUtil.decodeBase64(respDto.getIdmSubscriberDTO().getUserId());
                KnXDMCorpUserDetailsRespDTO userDetails = respDto.getIdmSubscriberDTO();
                userDetails.setUserId(decodedUserId);
            } else {
                respDto.setIdmSubscriberDTO(new KnXDMCorpUserDetailsRespDTO()); // for 8.3 Load.
            }
            knLogger.debug(methodName, "userDetails", respDto);
            if (oidcResponse != null) knCorpGeneralUtil.populateRespIDMProfile(respDto, oidcResponse);
            if (respDto.getIdmSubscriberDTO() != null) {
                if (subscProfile.getDispatchType() == DISPATCH_TYPE_WEB) {
                    respDto.getIdmSubscriberDTO().setUserType(String.valueOf(KnCorpGeneralUtil.OIDC_USER_TYPE.DISPATCHER.value()));
                } else {
                    respDto.getIdmSubscriberDTO().setUserType(String.valueOf(KnCorpGeneralUtil.OIDC_USER_TYPE.OTHERS.value()));
                }

                if (aliasMdn != null) {
                    respDto.getIdmSubscriberDTO().setMdn(subscProfile.getMdn());
                    respDto.getIdmSubscriberDTO().setAliasMdn(subscProfile.getAliasMdn());
                } else if (respDto.getIdmSubscriberDTO().getMdn() == null) {
                    respDto.getIdmSubscriberDTO().setMdn(subscProfile.getMdn());
                }
            }

            if (KnConstants.RESPONSE_STATUS.FAILURE.value() == respDto.getStatus()) {
                knLogger.error(methodName, "Error for Fetching profile from IDM - ", respDto.getStatus());
                respDto.setResponseCode(KnErrorCodes.Validator.INTERNAL_ERROR);
                respDto.setResponseStatus(KnConstants.RESPONSE_STATUS.FAILURE.value());
                throw new KnCorpDelegationException(respDto.getResponseCode(), "Unable to Fetch records from IDM-OIDC Intf");
            }
            //}
            knCorpGeneralUtil.populate(respDto);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occured while getting userProfile - ", e);
            knCorpGeneralUtil.getFailureResponse(respDto, e);
        } catch (Exception e) {
            knLogger.error(methodName, "Error while fetching subscriber profile", e);
            throw new KnCorpDelegationException("ERROR_CODE_INTERNAL_SERVER_ERROR", "Exception occurred while fetching subscriber profile");
        } finally {
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                KnDbUtil.closeConnection(primaryConnection);
                KnDbUtil.closeConnection(secondaryConnection);
            }
        }
        return resPopulationUtil.getCorpSubsUserProfileResponsePopulation(respDto, null);
    }

    public ICorpResponseDTO getUserEmergDest(
            String corpId,
            String emergDestType,
            String emergDest
    ) throws KnCorpDelegationException {

        final String methodName = "getUserEmergDest(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, String, KnConstants.HIERARCHY_TYPE, KnConstants.INTERFACE_TYPE)";
        Connection secondaryConnection = null;

        try {
            knLogger.info(methodName, "Entry point emergDest - ", KnGDPRTemplate.mdn(emergDest));
            ICorpResponseDTO resp;
            KnEmergUserDestRespDTO respDto = new KnEmergUserDestRespDTO();

            // Create connection
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                secondaryConnection = KnDbManager.getSecondaryConnection();
            }

            // Prepare request DTO
            KnCorpSubsEmergencyRequestDTO xdmRequest = new KnCorpSubsEmergencyRequestDTO();
            KnUserEmergencyAttributes emergencyAttributes = new KnUserEmergencyAttributes();
            emergencyAttributes.setEmergDestType(Integer.parseInt(emergDestType));
            emergencyAttributes.setPriDestination(emergDest);
            xdmRequest.setCorpId(corpId);
            xdmRequest.setEmergencyAttributes(emergencyAttributes);
            xdmRequest.setVersion(CORP_SOAP_VERSION);

            // Prepare input for util/DAO
            KnIPEmergencyInfoDTO ipEmergencyInfoDTO = new KnIPEmergencyInfoDTO();
            if (xdmRequest.getCorpId() != null) {
                ipEmergencyInfoDTO.setCorpId(Integer.parseInt(xdmRequest.getCorpId()));
            }
            ipEmergencyInfoDTO.setCustomParamMap(xdmRequest.getCustomParamMap());
            KnUserEmergencyAttributes userEmergencyAttributes = xdmRequest.getEmergencyAttributes();
            ipEmergencyInfoDTO.setEmergDestType(userEmergencyAttributes.getEmergDestType());
            ipEmergencyInfoDTO.setPriDestination(userEmergencyAttributes.getPriDestination());
            ipEmergencyInfoDTO.setHierarchyType(xdmRequest.getHierarchyType());

            // DAO/util call and response population
            try {
                KnCorpProfileDTO corpProfile = knCorpActivationUtil.getProfileDetails(Integer.parseInt(corpId), secondaryConnection);
                String xdmsHome = corpProfile != null ? corpProfile.getXdmsHome() : null;
                int destType = ipEmergencyInfoDTO.getEmergDestType();
                String destination = ipEmergencyInfoDTO.getPriDestination();

                // Group validation
                if (destType == com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.DESTINATION_TYPE_MGMT.GROUP.value()) {
                    corpEmergDestUtil.validateCorpAndGroupParams(Collections.singletonList(destination), corpId, xdmsHome, secondaryConnection);
                }

                //DAO call
                Collection<KnSubsDestEmergencyAttributes> mdnEmergAttributesForDestination =
                        corpEmergDestUtil.getEmergDestAttributesForDestination(destination, xdmsHome, secondaryConnection);

                List<KnMDNInfoDto> filteredEmergUser = new ArrayList<>();
                if (mdnEmergAttributesForDestination != null && !mdnEmergAttributesForDestination.isEmpty()) {
                    Collection<String> emergUsers = mdnEmergAttributesForDestination.stream()
                            .filter(emergDto -> emergDto.getEmergDestTypeMgmt() == destType)
                            .map(KnSubsDestEmergencyAttributes::getMdn)
                            .collect(Collectors.toList());
                    Set<String> emergencyBaseMdn = corpEmergDestUtil.getBaseMdnByProfileMdns(
                            new ArrayList<>(emergUsers), xdmsHome, secondaryConnection);
                    for (String emergMdn : emergencyBaseMdn) {
                        KnMDNInfoDto mdnInfoDto = new KnMDNInfoDto();
                        mdnInfoDto.setMdn(emergMdn);
                        filteredEmergUser.add(mdnInfoDto);
                    }
                }
                respDto.setMdnInfoDtoList(filteredEmergUser);
                KnCorpEmergDestUtil.populate(respDto);

            } catch (KnException e) {
                KnCorpEmergDestUtil.populate(respDto, e);
                knLogger.error(methodName, "KnException occurred in getUserEmergDest", e);
            } catch (Exception e) {
                KnCorpEmergDestUtil.populate(respDto, e);
                knLogger.error(methodName, "Exception occurred in getUserEmergDest", new KnException(KnErrorCodes.BOEntity.INTERNAL_ERROR, e.getMessage(), e));
            }

            // Prepare and return response
            resp = resPopulationUtil.getUserEmergencyDestResponsePopulation(respDto, null);
            return resp;

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException while fetching emergency user destinations", e.getErrorCode());
            throw new KnCorpDelegationException(e.getErrorCode(), e.getErrorMessage());
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Response status while receiving response from XDM Server", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
        } finally {
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                KnDbUtil.closeConnection(secondaryConnection);
            }
        }
    }
}