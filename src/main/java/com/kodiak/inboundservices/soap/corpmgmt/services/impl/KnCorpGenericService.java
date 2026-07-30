/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpGenericService.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Feb 25, 2011      7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.checkIncontextIdPresentInIdList;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formInputValidationErrorStatusInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formSubErrorForIds;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isNullOrEmpty;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setExternalIdListIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setExternalInContextIdIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setFailureListInStatus;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setInContextIdListIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setServiceError;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnAuthResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGetSubscFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpCommonXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegatorUtil;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonDeleteCorpTrustMatrixRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonTrustMatrixRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonUpdateTrustMatrixRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonAuthResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetSubscFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeleteCorpTrustMatrixResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonUpdateTrustMatrixResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnSharedMatrixResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpGenericService;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnCorpSubsMgmtTTROService;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnCorpSubsMgmtBusinessValidation;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnConstants.HIERARCHY_TYPE;
import com.kodiak.common.resources.KnConstants.SOFTWARE_PKG;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import org.springframework.http.HttpHeaders;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;

public class KnCorpGenericService extends KnCorpBaseService implements ICorpGenericService {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpGenericService.class);

    private static final String CLASS = KnCorpGenericService.class.getName();
    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnCorpCommonXDMDelegator commonXDMDelegator;
    private KnAuditWriter audit;
    private static String REQUEST_TIME_OUT = "-24003";
    private KnNormalizeImpl normalizer;
    private KnCorpSubsMgmtTTROService corpSubsMgmtTTROService;
    private KnAuthZPopulateReqUtil authZPopulateReqUtil;
    private KnCorpValidateRequestAuthHeader validateRequestAuthHeader;
    private KnAuthZClientUtil authZClientUtil;

    public KnCorpGenericService(String validationConfigFile, String errorMapperConfigFile, String subErrorMapperConfigFile,
                                String custErrorConfigFile, String businessErrorConfigFile) {
        validator = KnCorpValidator.getInstance(validationConfigFile);
        errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);

        subErrorMapper = KnCorpServiceSubError.getInstance(subErrorMapperConfigFile, businessErrorConfigFile);
        commonXDMDelegator = new KnCorpCommonXDMDelegator(errorMapper);
        //audit =  KnAuditHelper.getAuditLogger("4041");
        audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
        corpSubsMgmtTTROService = ApplicationContextProvider.getApplicationContext().getBean(KnCorpSubsMgmtTTROService.class);
        this.authZPopulateReqUtil = new KnAuthZPopulateReqUtil();
        this.validateRequestAuthHeader = new KnCorpValidateRequestAuthHeader();
        try {
            normalizer = KnNormalizeImpl.getInstance();
            this.authZClientUtil= ApplicationContextProvider.getApplicationContext().getBean(KnAuthZClientUtil.class);
        } catch (KnNormException e) {
            knLogger.fatal("KnCorpGenericService()", "Normalisation Failure - ", e);
        }
        knLogger.debug("KnCorpGenericService()", "Audit initialized - ", audit);
    }

    public ICorpResponseDTO authenticate(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                         String extCorpId, String inContextId, String idType, KnStringArray idList,
                                         KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "authenticate(KnTransactionInfo, KnAuthInfo, String, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "authenticate";
        // Creating instance of req dto and setting inContextId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setExtCorpId(extCorpId);
        reqDTO.setInContextId(inContextId);
        reqDTO.setOperation(operation);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.authenticate.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_SOAP_NUM_REQ_RCVD);
        ICorpResponseDTO profileInfo;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            profileInfo = new KnJsonAuthResponse();
        } else {
            profileInfo = new KnAuthResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            String clusterId = System.getenv(KnConstants.CLUSTERID_ENV_NAME);
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();

            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    + credentialInfo);

            knLogger.debug(methodName, "ExtCorp Id passed is  - ", extCorpId);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (!isObjectNull(extCorpId)) {
                extCorpId = extCorpId.trim();
                inputMap.put(EXT_CORPID, extCorpId);
            }
            //setting the custom parameters for validation.
            knLogger.debug(methodName, "idType Id passed is  - ", idType);
            knLogger.debug(methodName, "inContextId Id passed is  - ", inContextId);
            if (!isObjectNull(idType)) {
                idType = idType.trim();
                inputMap.put(ID_TYPE, idType);

                if (!isObjectNull(inContextId)) {
                    inContextId = inContextId.trim();
                    setExternalInContextIdIntoMapForValidation(inContextId, inputMap, idType);
                }

                if (!isObjectNull(idList) && !isObjectNull(idList.getValue()) && (idList.getValue().length > 0)) {
                    String[] idStrList = idList.getValue();
                    setExternalIdListIntoMapForValidation(EXT_ID_LIST, idStrList, inputMap, idType);
                    checkIncontextIdPresentInIdList(idStrList, inContextId, MISSING_INCONTEXT_IN_IDLIST, failureList, subErrorMapper);
                }
            }

            knLogger.debug(methodName, "failureList  - ", failureList);
            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);

            try {
                knLogger.debug(methodName, "Before validating data. inputMap - ", inputMap);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    knLogger.debug(methodName, "Calling the delegator to authenticate");
                    profileInfo = commonXDMDelegator.authenticate(txnInfo, authInfo, extCorpId, inContextId, idType, idList,
                            hierarchyInterfaceType, intfType);
                    knLogger.info(methodName, "After call to the delegator to authenticate",
                            " Result Obtained CorpProfile - ", profileInfo);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) profileInfo);
                    setFailureListInStatus((KnStatusInfo) profileInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in authenticate :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) profileInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", profileInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in authenticate :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) profileInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured authenticate - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) profileInfo, errorMapper);

        } finally {
            if (((KnStatusInfo) profileInfo).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_SOAP_NUM_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) profileInfo).getCode(), latency);
                if (((KnStatusInfo) profileInfo).getCode().equals(REQUEST_TIME_OUT)) {
                    KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_SOAP_NUM_REQ_TIMEOUT);
                }
            }
            knLogger.info(methodName, "Exit point");
        }
        return profileInfo;
    }

    public ICorpResponseDTO getCorpHierarchy(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                             String extCorpId, String corpId, String idKey, KnConstants.INTERFACE_TYPE intfType,
                                             KnInContextIdInfo inContextIdInfo) {
        final String methodName = "getCorpHierarchy(KnTransactionInfo, KnAuthInfo, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getCorpHierarchy";
        // Creating instance of req dto and setting inContextId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setExtCorpId(extCorpId);
        reqDTO.setIdKey(idKey);
        reqDTO.setOperation(operation);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.getCorpHierarchy.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        String loginHierarchyId;
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO corpHierarchyResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            corpHierarchyResponse = new KnJsonCorpHierarchyResponse();
        } else {
            corpHierarchyResponse = new KnCorpHierarchyResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);


            KnClientInfo clientInfo = authInfo.getClientInfo();

            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);

            knLogger.debug(methodName, "CorpId passed is  - ", extCorpId);

            knLogger.debug(methodName, "idKey passed is  - ", idKey);

            if (!isObjectNull(extCorpId)) {
                extCorpId = extCorpId.trim();
                inputMap.put(EXT_CORPID, extCorpId);
            }

            if (!isObjectNull(idKey)) {
                idKey = idKey.trim();
                inputMap.put(ID_KEY, idKey);
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);

            try {
                loginHierarchyId = KnCorpServiceCommonUtil.getLoginHierarchyId(inContextIdInfo, idKey);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                // ---- Authentication and Authorization check for getCorpHierarchy API ------
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(KnConstants.CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.warn(methodName, "Authentication failed for getCorpHierarchy - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) corpHierarchyResponse, errorMapper);
                    return corpHierarchyResponse;
                }
                String userId = authValidationResponse.getUserId();

                // ---- Authorization permission check for getCorpHierarchy API ------
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId, KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),
                        loginHierarchyId, KnAuthServiceConstants.Operation_Type.READ.value(), null);
                knLogger.debug(methodName, "Check Permission Request for modifyHierarchy - CorpId: " + corpId + ", ResourceId::" + loginHierarchyId + ", Request: " + checkPermissionReq);
                if (!authZClientUtil.checkPermission(checkPermissionReq, transactionInfo, headers)) {
                    knLogger.warn(methodName, "Authorization failed for getCorpHierarchy - corpId: " + corpId, " UserId: " + userId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) corpHierarchyResponse, errorMapper);
                    return corpHierarchyResponse;
                }

                // ---- Call to delegator to get the corporate hierarchy ------
                corpHierarchyResponse = commonXDMDelegator.getCorpHierarchy(transactionInfo, authInfo, extCorpId, idKey, hierarchyInterfaceType, intfType);
                knLogger.info(methodName, "After call to the delegator to getCorpHierarchy",
                        " Result Obtained CorpProfile - ", corpHierarchyResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in corpHierarchyResponse :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) corpHierarchyResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", corpHierarchyResponse);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in corpHierarchyResponse :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) corpHierarchyResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured corpHierarchyResponse - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) corpHierarchyResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) corpHierarchyResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) corpHierarchyResponse).getCode(), latency);
            }
            knLogger.info(methodName, "Exit point");
        }

        return corpHierarchyResponse;
    }

    public KnStatusInfo modifySubscFeature(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                           String subscriberMdn, KnSubsFeatureInfo subsFeatureInfo, KnConstants.INTERFACE_TYPE intfType,  KnInContextIdInfo inContextIdInfo) {
        final String methodName = "modifySubscFeature(KnTransactionInfo, KnAuthInfo, String, String, KnSubsFeatureInfo)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(subscriberMdn), "subsFeatureInfo", subsFeatureInfo);
        final String operation = "modifySubscFeature";
        // Creating instance of req dto and setting inContextId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setOperation(operation);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.modifySubscFeature.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = null;

        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);


            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();

            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", authInfo.getCredentialInfo());
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            inputMap.put(CORPID, corpId);
            inputMap.put(TGSC_CLIENT_FEATURE_BIT, subsFeatureInfo.getTgScanningClientFeaturebit());
            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
            }
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");
            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
            }
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            knLogger.debug(methodName, "Before call to the delegator to modifySubscFeature.");
            statusInfo = commonXDMDelegator.modifySubscFeature(transactionInfo, authInfo, corpId, subscriberMdn, subsFeatureInfo, hierarchyInterfaceType, inContextIdInfo);
            knLogger.debug(methodName, "After call to the delegator to modifySubscFeature.", " Result Obtained i.e statusInfo - ", statusInfo);
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in modifySubscFeature :", e);
            statusInfo = new KnStatusInfo();
            setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in modifySubscFeature :", e);
            statusInfo = new KnStatusInfo();
            setServiceError(e.getErrorCode(), statusInfo, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifySubscFeature - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            statusInfo = new KnStatusInfo();
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);

        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.info(methodName, "Exit point");
        }
        return statusInfo;
    }


    @Override
    public ICorpResponseDTO getAllCorpSubscrFeatureSets(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                        String corpId, KnInContextIdInfo inContextIdInfo,
                                                        KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getAllCorpSubscrFeatureSets()";
        knLogger.info(methodName, "Entry point");
        final String operation = "getAllCorpSubscrFeatureSets";
        // Creating instance of req dto and setting inContextId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation(operation);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.getAllCorpSubscrFeatureSets.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnCorpServiceConstants.WPT_POCCORP_GET_ALL_SUBS_FEATURE_SET_NUM_REQ_RCVD);
        ICorpResponseDTO resp;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            resp = new KnJsonGetSubscFSResponse();
        } else {
            resp = new KnGetSubscFSResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        String masterListVersionId = txnInfo.getMasterListVersionId();
                        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                        inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                knLogger.debug(methodName, "Before call to the delegator.");
                if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) && com.kodiak.microservices.platform.timesten.KnDbManager.isDbAccessible() &&
                        KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                    resp = corpSubsMgmtTTROService.getAllCorpSubscrFeatureSet(corpId, null);
                } else {
                    resp = commonXDMDelegator.getAllCorpSubscrFeatureSets(txnInfo, authInfo, corpId, inContextIdInfo, hierarchyInterfaceType, intfType);
                }
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e groupList - ", resp);
                setServiceError(subErrorMapper, (KnStatusInfo) resp);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) resp, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) resp, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) resp, errorMapper);

        } finally {
            if (((KnStatusInfo) resp).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnCorpServiceConstants.WPT_POCCORP_GET_ALL_SUBS_FEATURE_SET_NUM_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) resp).getCode(), latency);
                KnStatisticsManagerImpl.getInstance().increment(KnCorpServiceConstants.WPT_POCCORP_GET_ALL_SUBS_FEATURE_SET_NUM_REQ_TIMEOUT);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return resp;
    }

    @Override
    public KnStatusInfo updateCorpAdminFS(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                          KnSubscrCorpAdminFSList subscrCorpAdminFSDetails, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "updateCorpAdminFS()";
        knLogger.info(methodName, "Entry point");
        final String operation = "updateCorpAdminFS";
        // Creating instance of req dto and setting inContextId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation(operation);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.updateCorpAdminFS.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        String masterListVersionId = txnInfo.getMasterListVersionId();
                        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                        inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
                    }
                }
            }
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "subscrCorpAdminFSDetails  - ", subscrCorpAdminFSDetails);
            if (!isObjectNull(subscrCorpAdminFSDetails)) {
                List<KnSubscrCorpAdminFS> subscrCorpAdminFSList = subscrCorpAdminFSDetails.getSubsFeatureInfo();
                knLogger.debug(methodName, "subscrCorpAdminFSList  - ", subscrCorpAdminFSList);
                if (null != subscrCorpAdminFSList) {
                    List<Map<String, String>> normaliseMdnList = new ArrayList<Map<String, String>>();
                    List<Map<String, String>> ptxMapList = new ArrayList<>();
                    List<Map<String, String>> ptmdMapList = new ArrayList<>();
                    List<Map<String, String>> ptlocMapList = new ArrayList<>();
                    List<Map<String, String>> tgscMapList = new ArrayList<>();
                    List<Map<String, String>> brdcrmbMapList = new ArrayList<>();
                    List<Map<String, String>> geofncMapList = new ArrayList<>();
                    List<Map<String, String>> ambientListeningMapList = new ArrayList<>();
                    List<Map<String, String>> discreteListeningMapList = new ArrayList<>();
                    List<Map<String, String>> userCheckMapList = new ArrayList<>();
                    List<Map<String, String>> userEnableMapList = new ArrayList<>();
                    List<Map<String, String>> locPublishMapList = new ArrayList<>();
                    List<Map<String, String>> mcVideoTxMapList = new ArrayList<>();
                    List<Map<String, String>> mcVideoRxMapList = new ArrayList<>();
                    List<Map<String, String>> mcVideoGroupRxMapList = new ArrayList<>();
                    List<Map<String, String>> mcVideoConfirmedPullMapList = new ArrayList<>();
                    List<Map<String, String>> mcDeviceList = new ArrayList<>();
                    List<Map<String, String>> wdsPatchingList = new ArrayList<>();
                    List<Map<String, String>> wdsRecordingList = new ArrayList<>();
                    List<Map<String, String>> selfDndPrivilegeList = new ArrayList<>();
                    List<Map<String, String>> largeAgencyDispatchList = new ArrayList<>();

                    for (KnSubscrCorpAdminFS subsCorpAdminFS : subscrCorpAdminFSList) {
                        knLogger.debug(methodName, "subsCorpAdminFS  - ", subsCorpAdminFS);
                        Map<String, String> mdnMap = new HashMap<>();
                        String mdn = subsCorpAdminFS.getMdn();
                        mdn = normalizer.normalizeMdn(mdn);
                        subsCorpAdminFS.setMdn(mdn);
                        mdnMap.put(MDN, mdn);
                        normaliseMdnList.add(mdnMap);
                        KnCorpAdminFS corpAdminFS = subsCorpAdminFS.getcAdminFS();
                        if (corpAdminFS != null) {
                            if (null != corpAdminFS.getPtx()) {
                                Map<String, String> ptxMap = new HashMap<>();
                                ptxMap.put(PUSH_TEXT, corpAdminFS.getPtx());
                                ptxMapList.add(ptxMap);
                            }
                            if (null != corpAdminFS.getPtmd()) {
                                Map<String, String> ptmdMap = new HashMap<>();
                                ptmdMap.put(PUSH_MULTIMEDIA, corpAdminFS.getPtmd());
                                ptmdMapList.add(ptmdMap);
                            }
                            if (null != corpAdminFS.getPtloc()) {
                                Map<String, String> ptlocMap = new HashMap<>();
                                ptlocMap.put(PUSH_LOCATION, corpAdminFS.getPtloc());
                                ptlocMapList.add(ptlocMap);
                            }
                            if (null != corpAdminFS.getTgsclnt()) {
                                Map<String, String> tgscMap = new HashMap<>();
                                tgscMap.put(TGSC_CLIENT, corpAdminFS.getTgsclnt());
                                tgscMapList.add(tgscMap);
                            }
                            if (null != corpAdminFS.getBrdcrmb()) {
                                Map<String, String> brdcrmbMap = new HashMap<>();
                                brdcrmbMap.put(BRDCRMB_CLIENT, corpAdminFS.getBrdcrmb());
                                brdcrmbMapList.add(brdcrmbMap);
                            }
                            if (null != corpAdminFS.getGeofnc()) {
                                Map<String, String> geofncMap = new HashMap<>();
                                geofncMap.put(GEOFNC_CLIENT, corpAdminFS.getGeofnc());
                                geofncMapList.add(geofncMap);
                            }
                            if (null != corpAdminFS.getAmbientListening()) {
                                Map<String, String> ambientListeningMap = new HashMap<>();
                                ambientListeningMap.put(AMBIENT_LISTENING, corpAdminFS.getAmbientListening());
                                ambientListeningMapList.add(ambientListeningMap);
                            }
                            if (null != corpAdminFS.getDiscreteListening()) {
                                Map<String, String> discreteListeningMap = new HashMap<>();
                                discreteListeningMap.put(DISCRETE_LISTENING, corpAdminFS.getDiscreteListening());
                                discreteListeningMapList.add(discreteListeningMap);
                            }
                            if (null != corpAdminFS.getUserCheck()) {
                                Map<String, String> userCheckMap = new HashMap<>();
                                userCheckMap.put(USER_CHECK, corpAdminFS.getUserCheck());
                                userCheckMapList.add(userCheckMap);
                            }
                            if (null != corpAdminFS.getUserEnable()) {
                                Map<String, String> userEnableMap = new HashMap<>();
                                userEnableMap.put(USER_ENABLE, corpAdminFS.getUserEnable());
                                userEnableMapList.add(userEnableMap);
                            }
                            if (null != corpAdminFS.getLocPublish()) {
                                Map<String, String> locPublishMap = new HashMap<>();
                                locPublishMap.put(LOC_PUBLISH, corpAdminFS.getLocPublish());
                                locPublishMapList.add(locPublishMap);
                            }
                            if (null != corpAdminFS.getMcVideoTx()) {
                                Map<String, String> mcVideoTxMap = new HashMap<>();
                                mcVideoTxMap.put(MC_VIDEO_TX, corpAdminFS.getMcVideoTx());
                                mcVideoTxMapList.add(mcVideoTxMap);
                            }
                            if (null != corpAdminFS.getMcVideoRx()) {
                                Map<String, String> mcVideoRxMap = new HashMap<>();
                                mcVideoRxMap.put(MC_VIDEO_RX, corpAdminFS.getMcVideoRx());
                                mcVideoRxMapList.add(mcVideoRxMap);
                            }
                            if (null != corpAdminFS.getMcVideoGroupRx()) {
                                Map<String, String> mcVideoGroupRxMap = new HashMap<>();
                                mcVideoGroupRxMap.put(MC_VIDEO_GROUP_RX, corpAdminFS.getMcVideoGroupRx());
                                mcVideoGroupRxMapList.add(mcVideoGroupRxMap);
                            }
                            if (null != corpAdminFS.getMcVideoConfirmedPull()) {
                                Map<String, String> mcVideoConfirmedPullMap = new HashMap<>();
                                mcVideoConfirmedPullMap.put(MC_VIDEO_CONFIRMED_PULL, corpAdminFS.getMcVideoConfirmedPull());
                                mcVideoConfirmedPullMapList.add(mcVideoConfirmedPullMap);
                            }
                            if (null != corpAdminFS.getMcDevice()) {
                                Map<String, String> mcDeviceMap = new HashMap<>();
                                mcDeviceMap.put(MC_DEVICE, corpAdminFS.getMcDevice());
                                mcDeviceList.add(mcDeviceMap);
                            }
                            if (null != corpAdminFS.getWdsPatching()) {
                                Map<String, String> wdsPatchMap = new HashMap<>();
                                wdsPatchMap.put(WDS_PATCHING, corpAdminFS.getWdsPatching());
                                wdsPatchingList.add(wdsPatchMap);
                            }
                            if (null != corpAdminFS.getWdsRecording()) {
                                Map<String, String> wdsRecordMap = new HashMap<>();
                                wdsRecordMap.put(WDS_RECORDING, corpAdminFS.getWdsRecording());
                                wdsRecordingList.add(wdsRecordMap);
                            }
                            if (null != corpAdminFS.getSelfDnDPrivilege()) {
                                Map<String, String> selfDndPrivilegeMap = new HashMap<>();
                                selfDndPrivilegeMap.put(SELF_DND_PRIVILEGE, corpAdminFS.getSelfDnDPrivilege());
                                selfDndPrivilegeList.add(selfDndPrivilegeMap);
                            }
                            if (null != corpAdminFS.getLargeAgencyDispatch()) {
                                Map<String, String> largeAgencyDispatchMap = new HashMap<>();
                                largeAgencyDispatchMap.put(LARGE_AGENCY_DISPATCH, corpAdminFS.getLargeAgencyDispatch());
                                largeAgencyDispatchList.add(largeAgencyDispatchMap);
                            }
                        }
                    }
                    inputMap.put(MDN_LIST, normaliseMdnList);
                    inputMap.put(PUSH_TEXT_LIST, ptxMapList);
                    inputMap.put(PUSH_MULTIMEDIA_LIST, ptmdMapList);
                    inputMap.put(PUSH_LOCATION_LIST, ptlocMapList);
                    inputMap.put(TGSC_CLIENT_LIST, tgscMapList);
                    inputMap.put(BRDCRMB_CLIENT_LIST, brdcrmbMapList);
                    inputMap.put(GEOFNC_CLIENT_LIST, geofncMapList);
                    inputMap.put(AMBIENT_LISTENING_CLIENT_LIST, ambientListeningMapList);
                    inputMap.put(DISCRETE_LISTENING_CLIENT_LIST, discreteListeningMapList);
                    inputMap.put(USER_CHECK_CLIENT_LIST, userCheckMapList);
                    inputMap.put(USER_ENABLE_CLIENT_LIST, userEnableMapList);
                    inputMap.put(LOC_PUBLISH_LIST, locPublishMapList);
                    inputMap.put(MC_VIDEO_TX_LIST, mcVideoTxMapList);
                    inputMap.put(MC_VIDEO_RX_LIST, mcVideoRxMapList);
                    inputMap.put(MC_VIDEO_GROUP_RX_LIST, mcVideoGroupRxMapList);
                    inputMap.put(MC_VIDEO_CONFIRMED_PULL_LIST, mcVideoConfirmedPullMapList);
                    inputMap.put(MC_DEVICE_LIST, mcDeviceList);
                    inputMap.put(WDS_PATCHING_LIST, wdsPatchingList);
                    inputMap.put(WDS_RECORDING_LIST, wdsRecordingList);
                    inputMap.put(SELF_DND_PRIVILEGE_LIST, selfDndPrivilegeList);
                    inputMap.put(LARGE_AGENCY_DISPATCH_LIST, largeAgencyDispatchList);
                }
            } else {
                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(SUBSCRIBER_FEATUREINFI_LIST);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                if (failureList.isEmpty()) {
                    knLogger.debug(methodName, "Before call to the delegator.");
                    resp = commonXDMDelegator.updateCorpAdminFS(txnInfo, authInfo, corpId, subscrCorpAdminFSDetails, inContextIdInfo, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator.",
                            " Result Ontained i.e groupList - ", resp);
                    setServiceError(subErrorMapper, resp);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, resp);
                    setFailureListInStatus(resp, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured :", e);
                setServiceError(e, errorMapper, subErrorMapper, resp, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured :", e);
                setServiceError(e.getErrorCode(), resp, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, errorMapper);

        } finally {
            if (resp.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return resp;
    }

    public ICorpResponseDTO getCorpSharedTrustMatrix(KnTransactionInfo txnInfo, KnJsonTrustMatrixRequest trustMatrixRequest, Map<String, String> headersMap, KnAuthInfo authInfo) {

        String methodName="getCorpSharedTrustMatrix(txnInfo, TrustMatrixInfo, headers )";
        knLogger.info(methodName, "Entry point");
        final String operation = "getCorpSharedTrustMatrix";
        ICorpResponseDTO profileInfo=new KnSharedMatrixResponse();
        //For audit
        try{
            KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
            String extCorpId=trustMatrixRequest.getExtCorpId();
            knLogger.debug(methodName, "extCorpId recieved is :", extCorpId);
            reqDTO.setExtCorpId(extCorpId);
            reqDTO.setOperation(operation);
            reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.getCorpSharedTrustMatrix.value());
            reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
            KnGeneralUtil.headerPopulate(reqDTO, headersMap);
            audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                    KnAuditHelper.STATUS.REQUEST, "", "");
            //For input data validation
            Map<String, Object> inputMap = new HashMap<String, Object>();
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    + credentialInfo);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (!isObjectNull(extCorpId)) {
                extCorpId = extCorpId.trim();
                inputMap.put(EXT_CORPID, extCorpId);
            }
            knLogger.debug(methodName, "failureList  - ", failureList);
            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data. inputMap - ", inputMap);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    knLogger.debug(methodName, "Calling the delegator for getSharedTrustMatrix");
                    profileInfo = commonXDMDelegator.getSharedTrustMatrix(txnInfo, authInfo, extCorpId, trustMatrixRequest.getSourceHierarchy());
                    knLogger.info(methodName, "After call to the delegator fro getSharedTrustMatrix",
                            " Result code - ", ((KnStatusInfo)profileInfo).getCode());
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) profileInfo);
                    setFailureListInStatus((KnStatusInfo) profileInfo, failureList);
                }

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in authenticate :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) profileInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", profileInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in authenticate :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) profileInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured authenticate - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo)profileInfo, errorMapper);

        }
        return profileInfo;
    }

    public ICorpResponseDTO updateCorpTrustMatrix(KnTransactionInfo txnInfo, KnJsonUpdateTrustMatrixRequest request, Map<String, String> headersMap, KnAuthInfo authInfo) {
        final String methodName = "updateCorpTrustMatrix(txnInfo, request, headers)";
        knLogger.info(methodName, "Entry point");
        ICorpResponseDTO profileInfo = new KnJsonUpdateTrustMatrixResponse();
        try {
            KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
            reqDTO.setExtCorpId(request.getSourceCorpId());
            reqDTO.setOperation("updateCorpTrustMatrix");
            reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.updateCorpTrustMatrix.value());
            reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
            KnGeneralUtil.headerPopulate(reqDTO, headersMap);
            audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                    KnAuditHelper.STATUS.REQUEST, "", "");

        if (isObjectNull(request.getSourceCorpId()) || request.getSourceCorpId().trim().isEmpty()) {
            knLogger.error(methodName, "sourceCorpId is null or blank");
                formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) profileInfo);
                return profileInfo;
            }
            if (isObjectNull(request.getTargetCorpId()) || request.getTargetCorpId().trim().isEmpty()) {
                knLogger.error(methodName, "targetCorpId is null or blank");
                formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) profileInfo);
                return profileInfo;
            }
            if (request.getMemFeaturesAllowed() == null) {
                knLogger.error(methodName, "memFeaturesAllowed is null");
                formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) profileInfo);
                return profileInfo;
            }
            if (request.getSharingFeatureAllowed() == null) {
                knLogger.error(methodName, "sharingFeatureAllowed is null");
                formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) profileInfo);
                return profileInfo;
            }
            profileInfo = commonXDMDelegator.updateTrustMatrix(txnInfo, authInfo, request);
            knLogger.info(methodName, "After delegator call - profileInfo - ", profileInfo);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured :", e);
            setServiceError(e.getErrorCode(), (KnStatusInfo) profileInfo, errorMapper);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) profileInfo, errorMapper);
        }
        return profileInfo;
    }

    public ICorpResponseDTO deleteCorpTrustMatrix(KnTransactionInfo txnInfo, KnJsonDeleteCorpTrustMatrixRequest request, Map<String, String> headersMap, KnAuthInfo authInfo) {
        final String methodName = "deleteCorpTrustMatrix(txnInfo, request, headers)";
        knLogger.info(methodName, "Entry point");
        ICorpResponseDTO profileInfo = new KnJsonDeleteCorpTrustMatrixResponse();
        try {
            KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
            reqDTO.setExtCorpId(request.getSourceCorpId());
            reqDTO.setOperation("deleteCorpTrustMatrix");
            reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.deleteCorpTrustMatrix.value());
            reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
            KnGeneralUtil.headerPopulate(reqDTO, headersMap);
            audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                    KnAuditHelper.STATUS.REQUEST, "", "");

            if (isObjectNull(request.getSourceCorpId()) || request.getSourceCorpId().trim().isEmpty()) {
                knLogger.error(methodName, "sourceCorpId is null or blank");
                formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) profileInfo);
                return profileInfo;
            }
            if (isObjectNull(request.getTargetCorpId()) || request.getTargetCorpId().trim().isEmpty()) {
                knLogger.error(methodName, "targetCorpId is null or blank");
                formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) profileInfo);
                return profileInfo;
            }
            profileInfo = commonXDMDelegator.deleteCorpTrustMatrix(txnInfo, authInfo, request);
            knLogger.info(methodName, "After delegator call - profileInfo - ", profileInfo);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured :", e);
            setServiceError(e.getErrorCode(), (KnStatusInfo) profileInfo, errorMapper);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) profileInfo, errorMapper);
        }
        return profileInfo;
    }
}
