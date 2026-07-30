/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.checkDuplicate;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formInputValidationErrorStatusInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formSubErrorForIds;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.getIdsForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setFailureListInStatus;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setInContextIdListIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setServiceError;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.APPLICATION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CLIENT_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CORPID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DUPLICATE_GROUP_IDS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_REQUEST_PARAMS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GROUP_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GROUP_IDS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_LIST_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.OSMDEFAULT;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.OSMLISTID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.OSMLISTNAME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.PROTOCOL_VERSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.TRANSACTION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.HIERARCHYID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_TYPE_CONSTANT_TYPE3;
import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil.transactionInfo;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.exception.ApiException;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnClientInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCredentialInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnFailure;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCorpAuthValidationResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnAuthZClientUtil;

import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkResp;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnResouceInfo;
import org.springframework.http.HttpHeaders;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import org.springframework.util.StringUtils;

import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants.HIERARCHY_TYPE;
import com.kodiak.common.resources.KnConstants.SOFTWARE_PKG;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpOSMXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnOSMGroupMap;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnOSMInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMInfoListDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpOsmService;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;

public class KnCorpOsmService implements ICorpOsmService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpOsmService.class);

    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnAuditWriter audit;
    //private KnAuditHelper audit;
    private KnCorpOSMXDMDelegator osmDelgator;
    private KnAuthZClientUtil authZClientUtil;
    private KnAuthZPopulateReqUtil authZPopulateReqUtil;
    private KnCorpValidateRequestAuthHeader validateRequestAuthHeader;

    public KnCorpOsmService() {
    }

    public KnCorpOsmService(String validationConfigFile, String errorMapperConfigFile, String subErrorMapperConfigFile,
                            String custErrorConfigFile, String businessErrorConfigFile) {
        this.validator = KnCorpValidator.getInstance(validationConfigFile);
        this.errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        this.subErrorMapper = KnCorpServiceSubError.getInstance(subErrorMapperConfigFile, businessErrorConfigFile);
        this.osmDelgator = new KnCorpOSMXDMDelegator(errorMapper);
        authZClientUtil = ApplicationContextProvider.getApplicationContext().getBean(KnAuthZClientUtil.class);
        authZPopulateReqUtil = new KnAuthZPopulateReqUtil();
        validateRequestAuthHeader = new KnCorpValidateRequestAuthHeader();
        //audit = KnAuditHelper.getAuditLogger("4041");
        audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
        knLogger.debug("KnCorpOsmService()", "Audit initialized - ", audit);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public KnStatusInfo createOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                      KnInContextIdInfo inContextIdInfo, String corpId, String OSMListName, Set<KnOSMInfoDTO> addedOSMMsgList,
                                      String isDefault) {
        final String methodName = "createOSMList()";
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting default value,corpid,osmlistname
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setIsDefault(isDefault);
        reqDTO.setOSMListName(OSMListName);
        reqDTO.setEventType(KnAuditConstant.OSM_MGMT_EVENT_TYPE.createOSMList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.OSM_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_OSM_LIST_REQ);
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
            if (!StringUtils.isEmpty(isDefault)) {
                inputMap.put(OSMDEFAULT, isDefault);
            }

            if (!StringUtils.isEmpty(OSMListName)) {
                inputMap.put(OSMLISTNAME, OSMListName);
            }
            if (!StringUtils.isEmpty(addedOSMMsgList)) {
                validator.validateCollectionValue(addedOSMMsgList, "osm",null);
            } else {
                knLogger.error(methodName, "OSMMsgInfo field in the request is NUll or empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add("OSMMsgInfo");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            // Track hierarchyId if idType=3 so the delegator can pass it to XDM
            String hierarchyId = null;
            boolean isHierarchyIdPassed = false;
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        // idType=3: inContextIdList[0] is hierarchyId
                        // Validate hierarchyId, skip ID_TYPE and inContextIdList validation
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            hierarchyId = inContextIdList.getValue()[0];
                            isHierarchyIdPassed = true;
                            knLogger.debug(methodName, "idType=3: hierarchyId extracted for validation - ", hierarchyId);
                            inputMap.put(HIERARCHYID, hierarchyId);
                            // No ID_TYPE or inContextIdList validation for idType=3
                        } else {
                            knLogger.debug(methodName, "idType=3 but inContextIdList is empty, no hierarchyId to validate");
                        }
                    }else {
                        inputMap.put(ID_TYPE, idType);
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            String[] inContextlist = inContextIdList.getValue();
                            setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        }
                    }
                }
            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for creatOSM - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.info(methodName," user id fecthed from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId, KnAuthServiceConstants.Entity_Type.OSM.value(), null, KnAuthServiceConstants.Operation_Type.CREATE.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to create OSM.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                response = osmDelgator.createOSMList(txnInfo, authInfo, inContextIdInfo,
                        corpId, OSMListName, addedOSMMsgList, isDefault, hierarchyInterfaceType, hierarchyId);
                knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_OSM_LIST_SUCC_RESP);

                    try {
                        if (response.getOsmListId() != null && !response.getOsmListId().isEmpty()) {
                            String osmlistId = response.getOsmListId();
                            knLogger.debug(methodName, "AuthZ: Registering created OSM with ID: ", osmlistId);
                            String formattedResourceId = "O_"+corpId+"."+osmlistId;
                            // Use utility method to create setEntityList request
                            List<String> adminList = new ArrayList<>();
                            adminList.add(userId);
                            KnAuthSdkReq setEntityListReq = null;
                            if(isHierarchyIdPassed){
                                knLogger.debug(methodName, "Hierarchy ID is passed in request. Using ORGANIZATION as parent entity type and hierarchyId as parent entity id for AuthZ registration.");
                                setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.OSM.value(),
                                        formattedResourceId,KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),hierarchyId,null,adminList);
                            }else{
                                setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.OSM.value(),
                                        formattedResourceId,KnAuthServiceConstants.Entity_Type.AGENCY.value(),corpId,null,adminList);
                            }
                            authZClientUtil.setEntityList(setEntityListReq, txnInfo);
                        } else {
                            knLogger.warn(methodName, "OSM List ID is null or empty in the response. Skipping AuthZ registration.");
                        }
                    } catch (Exception e) {
                        knLogger.error(methodName, "AuthZ: Failed to register OSM with AuthZ (non-blocking): ", e);
                    }
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyCorpSubscription - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public KnStatusInfo updateOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
                                      Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo, String corpId,
                                      String OSMListId, String OSMListName, String isDefault,
                                      Set<KnOSMInfoDTO> addedOSMMsgList, Set<KnOSMInfoDTO> modifiedOSMMsgList,
                                      Set<KnOSMInfoDTO> removedOSMMsgList) {
        final String methodName = "updateOSMList()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting default value,corpid,osmlistname
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setIsDefault(isDefault);
        reqDTO.setOSMListName(OSMListName);
        reqDTO.setOSMListId(OSMListId);
        reqDTO.setEventType(KnAuditConstant.OSM_MGMT_EVENT_TYPE.updateOSMList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.OSM_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_OSM_LIST_REQ);
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
            if (!StringUtils.isEmpty(isDefault)) {
                inputMap.put(OSMDEFAULT, isDefault);
            }
            if (!StringUtils.isEmpty(OSMListName)) {
                inputMap.put(OSMLISTNAME, OSMListName);
            }
            if (!StringUtils.isEmpty(addedOSMMsgList)) {
                validator.validateCollectionValue(addedOSMMsgList, "osm",null);
            }
            if (!StringUtils.isEmpty(modifiedOSMMsgList)) {
                validator.validateCollectionValue(modifiedOSMMsgList, "osm",null);
            }
            if (!StringUtils.isEmpty(removedOSMMsgList)) {
                validator.validateCollectionValue(removedOSMMsgList, "osm",null);
            }

            String hierarchyId = null;
            boolean isHierarchyIdPassed = false;
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (!isObjectNull(idType)) {
                        if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                            // idType=3: inContextIdList[0] is hierarchyId
                            // Validate hierarchyId, skip ID_TYPE and inContextIdList validation
                            KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                            if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                    && (inContextIdList.getValue().length) > 0) {
                                hierarchyId = inContextIdList.getValue()[0];
                                isHierarchyIdPassed = true;
                                knLogger.debug(methodName, "idType=3: hierarchyId extracted for validation - ", hierarchyId);
                                inputMap.put(HIERARCHYID, hierarchyId);
                                // No ID_TYPE or inContextIdList validation for idType=3
                            } else {
                                knLogger.debug(methodName, "idType=3 but inContextIdList is empty, no hierarchyId to validate");
                            }
                        }else{
                            inputMap.put(ID_TYPE, idType);
                            KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                            if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                    && (inContextIdList.getValue().length) > 0) {
                                String[] inContextlist = inContextIdList.getValue();
                                setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                            }
                        }
                    }

                }
            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for modifyOSMDetails - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();

                knLogger.debug(methodName, "AuthZ Check: Validating MODIFY permission for OSMListId: ", OSMListId);
                String resourceId = "O_" + corpId + "." + OSMListId;
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.OSM.value(), resourceId,
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to modify OSM details for OSMListId: ", OSMListId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName, "AuthZ Check: User authorized to modify OSM details");
                response = osmDelgator.updateOSMList(txnInfo, authInfo, inContextIdInfo, corpId, OSMListId, OSMListName,
                        isDefault, addedOSMMsgList, modifiedOSMMsgList, removedOSMMsgList, hierarchyInterfaceType,hierarchyId);
                knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_OSM_LIST_REQ_SUCC_RESP);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyCorpSubscription - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public KnStatusInfo deleteOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                      KnInContextIdInfo inContextIdInfo, String corpId, String OSMListId) {
        final String methodName = "deleteOSMList()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting default value,corpid.osmlistname
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOSMListId(OSMListId);
        reqDTO.setEventType(KnAuditConstant.OSM_MGMT_EVENT_TYPE.deleteOSMList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.OSM_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_DELETE_OSM_LIST_REQ);
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

            if (!StringUtils.isEmpty(corpId) && !StringUtils.isEmpty(OSMListId)) {
                inputMap.put(CORPID, corpId);
                inputMap.put(OSMLISTID, OSMListId);
            } else {
                knLogger.error(methodName, "corpId or osmListId field in the request is NUll or empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add("corpId or osmListId");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for deleteOSMList - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.info(methodName," user id fecthed from header for authZ - ", userId);

                knLogger.debug(methodName, "AuthZ Check: Validating DELETE permission for OSMList: ", OSMListId);
                String formattedResourceId = "O_" + corpId + "." + OSMListId;
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.OSM.value(), formattedResourceId,
                        KnAuthServiceConstants.Operation_Type.DELETE.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to delete OSMListId: ", OSMListId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName, "AuthZ Check: User authorized to delete OSMListId: ", OSMListId);

                response = osmDelgator.deleteOSMList(txnInfo, authInfo, inContextIdInfo, corpId, OSMListId, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                        " Result Ontained i.e statusInfo - " + response);

                /* AuthZ interface call to delete the entity list in authZ for the deleted OSM list.
                This is required to make sure that the deleted OSM list and its associated permissions are removed from authZ and not used for any future permission checks.
                */
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_DELETE_OSM_LIST_REQ_SUCC_RESP);
                    try {
                        // Use utility method to create deleteEntityList request
                        List<KnResouceInfo> knResouceInfoList = new ArrayList<>();
                        KnResouceInfo resouceInfo = new KnResouceInfo();
                        resouceInfo.setResourceType(KnAuthServiceConstants.Entity_Type.OSM.value());
                        resouceInfo.setResourceId(formattedResourceId);
                        knResouceInfoList.add(resouceInfo);
                        KnAuthSdkReq authSdkReq = new KnAuthSdkReq();
                        authSdkReq.setCorpId(corpId);
                        authSdkReq.setResouceList(knResouceInfoList);
                        authZClientUtil.deleteEntityList(authSdkReq, txnInfo,headers);
                    } catch (Exception e) {
                        knLogger.error(methodName, "AuthZ: Failed to delete OSM with AuthZ (non-blocking): ", e);
                    }
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e, errorMapper, subErrorMapper, response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyCorpSubscription - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ICorpResponseDTO getOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                       KnInContextIdInfo inContextIdInfo, String corpId) {
        final String methodName = "getOSMList()";

        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        ICorpResponseDTO response = new KnCorpOSMInfoListResponse();
        // Creating instance of req dto and setting default value,corpid,osmlistname
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.OSM_MGMT_EVENT_TYPE.getOSMList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.OSM_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_GET_OSM_LISTS_REQ);
        try {
             HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                        .getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
                inputMap.put(APPLICATION_ID, txnInfo.getAppId());
                inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
                KnClientInfo clientInfo = authInfo.getClientInfo();
                if (clientInfo != null) {
                    inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                    inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
                }
                KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
                knLogger.debug(methodName,
                        "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

            if (!StringUtils.isEmpty(corpId)) {
                inputMap.put(CORPID, corpId);
            } else {
                knLogger.error(methodName, "corpId field in the request is NUll or empty");
                Collection<String> inputParameters = new ArrayList<>();
                inputParameters.add("corpId");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            // Track hierarchyId if idType=3 so the delegator can pass it to XDM
            String hierarchyId = null;
            boolean isHierarchyIdPassed = false;
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        // idType=3: inContextIdList[0] is hierarchyId
                        // Validate hierarchyId, skip ID_TYPE and inContextIdList validation
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            hierarchyId = inContextIdList.getValue()[0];
                            isHierarchyIdPassed = true;
                            knLogger.debug(methodName, "idType=3: hierarchyId extracted for validation - ", hierarchyId);
                            inputMap.put(HIERARCHYID, hierarchyId);
                            // No ID_TYPE or inContextIdList validation for idType=3
                        } else {
                            knLogger.debug(methodName, "idType=3 but inContextIdList is empty, no hierarchyId to validate");
                        }
                    }else {
                        inputMap.put(ID_TYPE, idType);
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            String[] inContextlist = inContextIdList.getValue();
                            setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        }
                    }
                }
            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList.isEmpty()) {

                    response = osmDelgator.getOSMList(txnInfo, authInfo, inContextIdInfo, corpId, hierarchyInterfaceType,hierarchyId);
                    knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                                " Result Ontained i.e statusInfo - " + response);
                        if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) response).getCode())) {
                            KnStatisticsManagerImpl.getInstance()
                                    .increment(KnOMConstants.WPT_POCCORP_NUM_GET_OSM_LISTS_REQ_SUCC_RESP);
                        }
                        setServiceError(subErrorMapper, (KnStatusInfo) response);
                    } else {
                        knLogger.error(methodName, "failureList - ", failureList);
                        formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                        setFailureListInStatus((KnStatusInfo) response, failureList);
                    }
                    latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e.getErrorCode(), (KnStatusInfo) response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyCorpSubscription - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) response, errorMapper);

        } finally {
            if (((KnStatusInfo) response).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) response).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ICorpResponseDTO getOSMGroupList(KnTransactionInfo txnInfo,
                                            KnAuthInfo authInfo, Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                            String corpId, KnStringArray OSMListIds) {
        final String methodName = "getOSMGroupList()";

        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        ICorpResponseDTO response = new KnCorpOSMGroupListResponse();
        // Creating instance of req dto and setting default value,corpid,osmlistname
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.OSM_MGMT_EVENT_TYPE.getOSMGroupList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.OSM_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        try {

                HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                        .getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
                inputMap.put(APPLICATION_ID, txnInfo.getAppId());
                inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
                KnClientInfo clientInfo = authInfo.getClientInfo();
                if (clientInfo != null) {
                    inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                    inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
                }
                KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
                knLogger.debug(methodName,
                        "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

                if (!StringUtils.isEmpty(corpId)) {
                    inputMap.put(CORPID, corpId);
                } else {
                    knLogger.error(methodName, "corpId field in the request is NUll or empty");
                    Collection<String> inputParameters = new ArrayList<>();
                    inputParameters.add("corpId");
                    KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                    failureList.add(failure);
                }
                if (!isObjectNull(OSMListIds)) {
                    getIdsForValidation(GROUP_IDS, GROUP_ID, OSMListIds.getValue(), inputMap);
                    knLogger.debug(methodName, "Duplicate check for the groupIds - ", OSMListIds);
                    checkDuplicate(OSMListIds, DUPLICATE_GROUP_IDS, failureList, subErrorMapper);
                }

                if (!isObjectNull(inContextIdInfo)) {
                    String idType = inContextIdInfo.getIdType();
                    knLogger.debug(methodName, "idType passed is  - ", idType);
                    if (!isObjectNull(idType)) {
                        inputMap.put(ID_TYPE, idType);
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            String[] inContextlist = inContextIdList.getValue();
                            setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        }
                    }
                }
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList.isEmpty()) {
                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for getOSMGroupList - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                        return response;
                    }
                    String userId = authValidationResponse.getUserId();

                    List<KnResouceInfo> resourceList = new ArrayList<>();
                    int resourceType = KnAuthServiceConstants.Entity_Type.OSM.value();
                    int operationType = KnAuthServiceConstants.Operation_Type.READ.value();
                    if (!isObjectNull(OSMListIds)) {
                        for (String osmListId : OSMListIds.getValue()) {
                            knLogger.debug(methodName, "OSMListId in the list - ", osmListId);
                            KnResouceInfo resourceInfo = new KnResouceInfo();
                            resourceInfo.setResourceType(resourceType);
                            resourceInfo.setOperationType(operationType);
                            String formattedResourceId = "O_" + corpId + "." + osmListId;
                            resourceInfo.setResourceId(formattedResourceId);
                            resourceList.add(resourceInfo);
                        }
                    }
                    KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                    KnAuthSdkReq authSdkReq = populateUtil.populateCheckBulkPermissionReq(userId,corpId, resourceList);
                    if (!authZClientUtil.checkBulkPermission(authSdkReq, txnInfo, headers)) {
                        knLogger.error(methodName, "Permission failed in AuthZ for corpId :" + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) response, errorMapper);
                        return response;
                    }
                    knLogger.debug(methodName, "AuthZ Check: User authorized to view OSM group list");

                    response = osmDelgator.getOSMGroupList(txnInfo, authInfo, inContextIdInfo, corpId, OSMListIds, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                            " Result Ontained i.e statusInfo - " + response);
                    if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) response).getCode())) {
                        knLogger.debug(methodName, "get osm group list success ");
                    }
                    setServiceError(subErrorMapper, (KnStatusInfo) response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                    setFailureListInStatus((KnStatusInfo) response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            }
        catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e.getErrorCode(), (KnStatusInfo) response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyCorpSubscription - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) response, errorMapper);

        } finally {
            if (((KnStatusInfo) response).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) response).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public KnCorpOSMInfoListDetailsResponse getOSMListDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                              KnInContextIdInfo inContextIdInfo, String corpId, String OSMListId) {
        final String methodName = "getOSMListDetails()";

        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpOSMInfoListDetailsResponse response = new KnCorpOSMInfoListDetailsResponse();
        // Creating instance of req dto and setting default value,corpid,osmlistname
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOSMListId(OSMListId);
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.OSM_MGMT.value());
        reqDTO.setEventType(KnAuditConstant.OSM_MGMT_EVENT_TYPE.getOSMListDetails.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_GET_OSM_LIST_DETAILS_REQ);
        try {

                    HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                            .getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);

                    inputMap.put(APPLICATION_ID, txnInfo.getAppId());
                    inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());

                    KnClientInfo clientInfo = authInfo.getClientInfo();
                    if (clientInfo != null) {
                        inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                        inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
                    }


                    if (!StringUtils.isEmpty(corpId) && !StringUtils.isEmpty(corpId)) {
                        inputMap.put(CORPID, corpId);
                    } else {
                        knLogger.error(methodName, "corpId or OSMListId field in the request is NUll or empty");
                        Collection<String> inputParameters = new ArrayList<>();
                        inputParameters.add("corpId or OSMListId");
                        KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                        failureList.add(failure);
                    }
                    knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
                    if (!isObjectNull(inContextIdInfo)) {
                        String idType = inContextIdInfo.getIdType();
                        knLogger.debug(methodName, "idType passed is  - ", idType);
                        if (!isObjectNull(idType)) {
                            inputMap.put(ID_TYPE, idType);
                            KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                            if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                    && (inContextIdList.getValue().length) > 0) {
                                String[] inContextlist = inContextIdList.getValue();
                                setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                            }
                        }
                    }
                    knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                    validator.validate(inputMap);
                    knLogger.debug(methodName, "After validating data.Data provided is valid");

                    if (failureList.isEmpty()) {
                        HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                        KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                        if (!authValidationResponse.isSuccess()) {
                            knLogger.error("Authentication failed for getOSMListDetails - OSMListId: " + OSMListId);
                            setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                            return response;
                        }
                        String userId = authValidationResponse.getUserId();

                        knLogger.debug(methodName, "AuthZ Check: Validating READ permission for OSMListId: ", OSMListId);
                        String resourceId = "O_" + corpId + "." + OSMListId;
                        KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                                userId, corpId, KnAuthServiceConstants.Entity_Type.OSM.value(), resourceId,
                                KnAuthServiceConstants.Operation_Type.READ.value(), null);

                        if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                            knLogger.error(methodName, "User is not authorized to view OSM details for OSMListId: ", OSMListId);
                            setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                            return response;
                        }
                        knLogger.debug(methodName, "AuthZ Check: User authorized to view OSM details");

                        response = osmDelgator.getOSMListDetails(txnInfo, authInfo, inContextIdInfo, corpId, OSMListId, hierarchyInterfaceType);
                        knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                                " Result Ontained i.e statusInfo - " + response);
                        if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) response).getCode())) {
                            KnStatisticsManagerImpl.getInstance()
                                    .increment(KnOMConstants.WPT_POCCORP_NUM_GET_OSM_LIST_DETAILS_REQ_SUCC_RESP);
                        }
                        setServiceError(subErrorMapper, (KnStatusInfo) response);
                    } else {
                        knLogger.error(methodName, "failureList - ", failureList);
                        formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                        setFailureListInStatus((KnStatusInfo) response, failureList);
                    }
                    latency = KnCorpServiceCommonUtil.getLatency(requestTime);
                } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyCorpSubscription :", e);
            setServiceError(e.getErrorCode(), (KnStatusInfo) response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyCorpSubscription - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) response, errorMapper);

        } finally {
            if (((KnStatusInfo) response).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) response).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;

    }

    @Override
    public KnStatusInfo assignOSMIdToGroup(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                           KnInContextIdInfo inContextIdInfo, String corpId, KnOSMGroupMap OSMIdMap) {
        final String methodName = "assigningBulkOSMIdToGroup()";
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting default value,corpid,osmlistname
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.OSM_MGMT_EVENT_TYPE.assignOSMIdToGroup.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.OSM_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        knLogger.debug(methodName, "corpId", corpId, "OSMIdMap", OSMIdMap);
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);

            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            inputMap.put(CORPID, corpId);
            inputMap.put(OSMLISTID, OSMIdMap.getOSMListId());
            KnStringArray addedGroupIds = OSMIdMap.getAddedGroupIds();
            KnStringArray removedGroupIds = OSMIdMap.getRemovedGroupIds();

            if (!isObjectNull(addedGroupIds)) {
                getIdsForValidation(GROUP_IDS, GROUP_ID, addedGroupIds.getValue(), inputMap);
                knLogger.debug(methodName, "Duplicate check for the groupIds - ", addedGroupIds);
                checkDuplicate(addedGroupIds, DUPLICATE_GROUP_IDS, failureList, subErrorMapper);
            }
            if (!isObjectNull(removedGroupIds)) {
                getIdsForValidation(GROUP_IDS, GROUP_ID, removedGroupIds.getValue(), inputMap);
                knLogger.debug(methodName, "Duplicate check for the groupIds - ", removedGroupIds);
                checkDuplicate(addedGroupIds, DUPLICATE_GROUP_IDS, failureList, subErrorMapper);
            }

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for assignUserProfile - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                List<KnResouceInfo> resouceInfoList = new ArrayList<>();
                String rawOSMListId = OSMIdMap.getOSMListId();
                String formattedResourceId = "O_" + corpId + "." + rawOSMListId;
                resouceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.OSM.value(),
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(),formattedResourceId,null));

                KnStringArray addedGroupIdsToOSMListID = OSMIdMap.getAddedGroupIds();
                if (!isObjectNull(addedGroupIdsToOSMListID)) {
                    for (String groupId : addedGroupIdsToOSMListID.getValue()) {
                        knLogger.debug(methodName, "groupId in the add to OSMListId list - ", groupId);
                        String resourceId = "G_" + corpId + "." + groupId;
                        resouceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                                KnAuthServiceConstants.Operation_Type.MODIFY.value(),resourceId,null));
                    }
                } else {
                    knLogger.debug(methodName, "No groupIds added to OSMListId as the addedGroupIds list is null");
                }

                KnStringArray removedGroupIdsToOSMListId = OSMIdMap.getRemovedGroupIds();
                if (!isObjectNull(removedGroupIdsToOSMListId)) {
                    for (String groupId : removedGroupIdsToOSMListId.getValue()) {
                        knLogger.debug(methodName, "groupId in the removed OSMListId list - ", groupId);
                        String resourceId = "G_" + corpId + "." + groupId;
                        resouceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                                KnAuthServiceConstants.Operation_Type.MODIFY.value(),resourceId,null));
                    }
                } else {
                    knLogger.debug(methodName, "No groupIds removed from OSMListId as the removedGroupIds list is null");
                }

                KnAuthSdkReq checkBulkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId,
                        corpId,resouceInfoList);
                if (!authZClientUtil.checkBulkPermission(checkBulkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized for assignUserProfile.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName," User is authorized for assignOSMIdToGroup with userId: ",userId);

                response = osmDelgator.assigningBulkOSMIdToGroup(txnInfo, authInfo, inContextIdInfo, corpId, OSMIdMap, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    knLogger.debug(methodName, "SUCCESS : assigned osm to group" + response);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in :", methodName, e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in  :", methodName, e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while - " + methodName,
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }
}
