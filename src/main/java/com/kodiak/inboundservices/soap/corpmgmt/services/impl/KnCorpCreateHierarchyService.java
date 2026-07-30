/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.
 * All Rights Reserved
 * Motorola Solutions Confidential Restricted
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpCreateHierarchyDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnAllocationDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnUnAllocatedDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyIDDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetRegionsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpCreateHierarchyService;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.config.TemporalLifecycleManager;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.dao.KnGridGainJobProgressDao;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.KnAsyncTxnInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.workflow.entity.CorpHierarchyWorkflow;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnCorpSubscriberMgmtTTROService;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnCorpCreateHierarchyUtil;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import io.temporal.api.enums.v1.WorkflowExecutionStatus;
import io.temporal.api.enums.v1.WorkflowIdReusePolicy;
import io.temporal.api.workflow.v1.WorkflowExecutionInfo;
import io.temporal.api.workflowservice.v1.ListWorkflowExecutionsRequest;
import io.temporal.api.workflowservice.v1.ListWorkflowExecutionsResponse;
import io.temporal.client.BatchRequest;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowExecutionAlreadyStarted;
import io.temporal.client.WorkflowNotFoundException;
import io.temporal.client.WorkflowOptions;
import io.temporal.client.WorkflowQueryException;
import io.temporal.serviceclient.WorkflowServiceStubs;

import java.sql.SQLException;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;

import static com.kodiak.authZService.util.KnAuthServiceConstants.Entity_Type.*;
import static com.kodiak.authZService.util.KnAuthServiceConstants.Operation_Type.*;
import static com.kodiak.common.resources.KnAuditConstant.CREATE_HIERARCHY.CREATE_HIERARCHY;
import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formInputValidationErrorStatusInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formSubErrorForIds;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isNullOrEmpty;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.listValuesForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.normalisedMdnListForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setFailureListInStatus;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setInContextIdListIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setServiceError;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.APPLICATION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CLIENT_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CORPID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_REQUEST_PARAMS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GEO_CODE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GEO_CODE_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.HIERARCHYID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_KEY;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_LIST_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MASTERLIST_VERSIONID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MDN_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.PROTOCOL_VERSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.TRANSACTION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.VERSION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ONE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnCorpCreateHierarchyUtil.validateNoDuplicates;

@Component
public class KnCorpCreateHierarchyService implements ICorpCreateHierarchyService {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpCreateHierarchyService.class);
    private static final String ENTITY_WORKFLOW_ID_PREFIX = "corp-allocate-";
    private static final String ENTITY_WORKFLOW_ID_PREFIX_CREATE_HIERARCHY = "corp-create-";
    private static final String ENTITY_WORKFLOW_ID_PREFIX_DELETE_HIERARCHY = "corp-delete-";
    /** Unified workflow ID prefix for create & delete hierarchy — ensures FIFO ordering per corp. */
    private static final String ENTITY_WORKFLOW_ID_PREFIX_HIERARCHY = "corp-hierarchy-";
    private KnAuditWriter audit;

    private KnCorpCreateHierarchyDelegator knCorpCreateHierarchyDelegator;
    private KnCorpCreateHierarchyUtil util;
    private KnNormalizeImpl normalizer;
    private KnCorpSubscriberMgmtTTROService corpSubscriberMgmtTTROService;

    @Autowired
    private KnAuthZClientUtil authZClientUtil;

    @Autowired
    private KnGridGainJobProgressDao knGridGainJobProgressDao;

    private KnCorpValidateRequestAuthHeader validateRequestAuthHeader;
    private KnAuthZPopulateReqUtil authZPopulateReqUtil;

    public KnCorpCreateHierarchyService() {
        try {
            audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
            this.util = com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnCorpCreateHierarchyUtil.class);
            this.normalizer = KnNormalizeImpl.getInstance();
            this.knCorpCreateHierarchyDelegator = com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnCorpCreateHierarchyDelegator.class);
            this.validateRequestAuthHeader = new KnCorpValidateRequestAuthHeader();
            this.authZPopulateReqUtil = new KnAuthZPopulateReqUtil();
            try {
                corpSubscriberMgmtTTROService = ApplicationContextProvider.getApplicationContext().getBean(KnCorpSubscriberMgmtTTROService.class);
            } catch (Exception e) {
                throw new RuntimeException("Failed to get KnCorpSubsMgmtTTROService bean", e);
            }
        } catch (Exception e) {
            knLogger.fatal("KnCorpCreateHierarchyService()", "Unexpected Exception while initializing Service - ",
                    new com.kodiak.common.exception.KnException("", e.getMessage(), e));
        }
    }

    @Override
    public ICorpResponseDTO createHirarchy(KnAuthInfo authInfo, KnTransactionInfo txnInfo, String corpId, KnJsonIdDetailsListRequest idDetailsList, Map<String, String> headersMap, KnConstants.INTERFACE_TYPE interfaceType) throws KnCorpDelegationException {
        final String methodName = "createHirarchy()";
        knLogger.info(methodName, "Entry point createHirarchy", corpId);
        final String operation = "createHirarchy";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation(operation);
        reqDTO.setEventType(CREATE_HIERARCHY.getEventType());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        com.kodiak.common.resources.KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = KnMicroServiceUtil.getCurrentTimeInMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(com.kodiak.common.resources.KnOMConstants.CREATE_HIRARCHY_REQUEST);
        ICorpResponseDTO resp = new KnJsonCorpHierarchyResponse();
        try {
            KnClientInfo clientInfo = authInfo.getClientInfo();
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            List<Map<String, Object>> inputMaps = new ArrayList<>();
            Map<String, Object> commonDetailsMap = new HashMap<>();
            commonDetailsMap.put(APPLICATION_ID, txnInfo.getAppId());
            commonDetailsMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            commonDetailsMap.put(CLIENT_TYPE, clientType);
            commonDetailsMap.put(PROTOCOL_VERSION, protocolVersion);
            commonDetailsMap.put(CORPID, corpId);
            inputMaps = KnCorpCreateHierarchyUtil.collectData(idDetailsList, commonDetailsMap);
            try {
                util.validate(inputMaps);
                validateNoDuplicates(inputMaps);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                resp = knCorpCreateHierarchyDelegator.createHirarchy(corpId, idDetailsList, txnInfo.getTxnId());
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured :", e);
                setServiceError(e, util.errorMapper, util.subErrorMapper, (KnStatusInfo) resp, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in createHirarchy :", e);
            setServiceError(e.getErrorCode(), (KnStatusInfo) resp, util.errorMapper);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ");
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) resp, util.errorMapper);
            KnStatisticsManagerImpl.getInstance().increment(com.kodiak.common.resources.KnOMConstants.CREATE_HIRARCHY_FAILURE);
        } finally {
            if (((KnStatusInfo) resp).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(com.kodiak.common.resources.KnOMConstants.CREATE_HIRARCHY_SUCCESS);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) resp).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point", resp);
        }
        return resp;
    }

    @Override
    public ICorpResponseDTO createHirarchyTemporal(KnAuthInfo authInfo, KnTransactionInfo txnInfo, String corpId,
                                            KnJsonIdDetailsListRequest idDetailsList, String extCorpId, String admin,
                                            Map<String, String> headersMap,
                                            KnConstants.INTERFACE_TYPE interfaceType) throws KnCorpDelegationException {
        final String methodName = "createHirarchyTemporal()";
        knLogger.info(methodName, "Entry point createHirarchy", corpId);
        KnWorkflowStatusInfo resp = new KnWorkflowStatusInfo();

        if (!isTemporalAvailable()) {
            knLogger.error(methodName, "Temporal platform is not available");
            setTemporalUnavailable(resp);
            knLogger.info(methodName, "EXIT: Create Hierarchy response with TxnId: ", txnInfo.getTxnId(), " is ", resp);
            return resp;
        }

        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation("createHirarchy");
        reqDTO.setEventType(CREATE_HIERARCHY.getEventType());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        com.kodiak.common.resources.KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = KnMicroServiceUtil.getCurrentTimeInMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(),
                reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(com.kodiak.common.resources.KnOMConstants.CREATE_HIRARCHY_REQUEST);

        try {
            KnClientInfo clientInfo = authInfo.getClientInfo();
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }

            Map<String, Object> commonDetailsMap = new HashMap<>();
            commonDetailsMap.put(APPLICATION_ID, txnInfo.getAppId());
            commonDetailsMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            commonDetailsMap.put(CLIENT_TYPE, clientType);
            commonDetailsMap.put(PROTOCOL_VERSION, protocolVersion);
            commonDetailsMap.put(CORPID, corpId);

            List<Map<String, Object>> inputMaps = KnCorpCreateHierarchyUtil.collectData(idDetailsList, commonDetailsMap);

            try {
                // ---- Input validation ----
                util.validate(inputMaps);
                validateNoDuplicates(inputMaps);
                KnJsonIdDetailsRequest[] idDetails = idDetailsList.getIdDetails();
                // -------- Validate Admin Details --------
                if (null != idDetails) {
                    KnStatusInfo knStatusInfo = authZClientUtil.validateAdminDetailsForCreateHierarchy(idDetails);
                    if (null != knStatusInfo) {
                        resp.setCode(knStatusInfo.getCode());
                        resp.setMessage(knStatusInfo.getMessage());
                        return resp;
                    }
                }
                // ------- Validate Authorization Header and Check Permission --------
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(KnConstants.CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.warn(methodName, "Authentication failed for CreateHierarchy - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                    return resp;
                }
                String userId = authValidationResponse.getUserId();
                // --- Check Permission for Create Hierarchy ---
                // Resource I'd null as it's called by superadmin
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId, KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),
                        null, KnAuthServiceConstants.Operation_Type.CREATE.value(), null);
                knLogger.debug(methodName, "Check Permission Request for modifyHierarchy - CorpId: " + corpId + ", Request: " + checkPermissionReq);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.warn(methodName, "User is not authorized to create Hierarchy for CorpId: ", corpId, " UserId: ", userId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                    return resp;
                }

                // ---- Generate unique internalProcessingId AFTER validation passes ----
                // This ID is carried through the Temporal workflow into the XDM and AuthZ
                // activities so both systems can correlate processing back to this request.
                String internalProcessingId = java.util.UUID.randomUUID().toString();
                knLogger.info(methodName, "Generated internalProcessingId: ", internalProcessingId,
                        " for CorpId: ", corpId, ", TxnId: ", txnInfo.getTxnId());

                WorkflowClient workflowClient = getTemporalWorkflowClient();
                if (workflowClient == null) {
                    knLogger.error(methodName, "Temporal workflow client is not available");
                    setTemporalUnavailable(resp);
                    return resp;
                }

                KnWorkflowStatusInfo temporalResp = createHirarchyTemporal(
                        authInfo, txnInfo, corpId, idDetailsList, extCorpId, admin,
                        headersMap, interfaceType, workflowClient, internalProcessingId);

                // Return immediately with 202 — the temporal workflow runs asynchronously
                latency = KnMicroServiceUtil.getCurrentTimeInMillis() - requestTime;
                return temporalResp;

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException occurred :", e);
                setServiceError(e, util.errorMapper, util.subErrorMapper, resp, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);
            }

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred in createHirarchy :", e);
            setServiceError(e.getErrorCode(), resp, util.errorMapper);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred - ", e.getMessage(), e);
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
            KnStatisticsManagerImpl.getInstance().increment(com.kodiak.common.resources.KnOMConstants.CREATE_HIRARCHY_FAILURE);
        } finally {
            if (resp.getCode() != null && resp.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(com.kodiak.common.resources.KnOMConstants.CREATE_HIRARCHY_SUCCESS);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(),
                        reqDTO, KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(),
                        reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point", resp);
        }
        return resp;
    }

    @Override
    public KnWorkflowStatusInfo deleteHierarchy(KnAuthInfo authInfo, KnTransactionInfo txnInfo, String corpId,
                                                List<String> removedHierarchy, String admin, Map<String, String> headersMap, KnConstants.INTERFACE_TYPE interfaceType,
                                                WorkflowClient workflowClient, KnInContextIdInfo inContextIdInfo) {

        final String methodName = "deleteHierarchy()";
        knLogger.info(methodName, "Entry point deleteHierarchy", corpId);

        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation("deleteHierarchy");
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        String loginHierarchyId;

        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");

        KnWorkflowStatusInfo resp = new KnWorkflowStatusInfo();
        try {
            if (!isTemporalAvailable() || workflowClient == null) {
                knLogger.error(methodName, "Temporal platform is not available");
                setTemporalUnavailable(resp);
                return resp;
            }
            if (removedHierarchy == null || removedHierarchy.isEmpty()) {
                knLogger.error(methodName, "removedHierarchy is null or empty");
                setServiceError(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT, resp, util.errorMapper);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
                return resp;
            }
            List<Map<String, Object>> inputMaps = new ArrayList<>();
            for (String ulid : removedHierarchy) {
                Map<String, Object> validationMap = new HashMap<>();
                validationMap.put(CORPID, corpId);
                validationMap.put(ID_KEY, ulid);
                inputMaps.add(validationMap);
            }

            util.validate(inputMaps);

            // Temporal workflow integration for deleteHierarchy
            try {
                loginHierarchyId = KnCorpServiceCommonUtil.getLoginHierarchyId(inContextIdInfo,removedHierarchy.getFirst());
                // Authorization: validate token and check permission
                HttpHeaders headers = new HttpHeaders();
                String accessToken = headersMap.get(CAT_ACCESS_TOKEN);
                if (accessToken == null || accessToken.isEmpty()
                        || "null".equalsIgnoreCase(accessToken.trim())
                        || "Bearer null".equalsIgnoreCase(accessToken.trim())) {
                    accessToken = headersMap.get("Authorization");
                }
                headers.set("Authorization", accessToken != null ? accessToken : headersMap.get("Authorization"));
                headers.set("x-request-id", headersMap.get("x-request-id"));
                headers.set("x-correlation-id", headersMap.get("x-correlation-id"));

               KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(accessToken);
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for delete hierarchy - CorpId: " + corpId + " (use Keycloak Bearer token, not CAT session token)");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                    audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
                    return resp;
                }
                String userId = authValidationResponse.getUserId();

                KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, ORGANIZATION.value(), loginHierarchyId, CREATE.value(), null);
                knLogger.debug(methodName, "Check Permission Request for modifyHierarchy - CorpId: (" + corpId + "), ResourceId::(" + loginHierarchyId + "), Request: " + authSdkReq);
                if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                    knLogger.warn("Permission failed in AuthZ for corpId :" + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                    audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
                    return resp;
                }
                // Build entity workflow ID — unified for create & delete so operations on
                // the same corp are serialised through a single FIFO queue.
                String entityWorkflowId = ENTITY_WORKFLOW_ID_PREFIX_HIERARCHY + corpId;
                String childWorkflowId = String.format("hierarchy-%s-delete_hierarchy-%s", corpId, txnInfo.getTxnId());

                if (isDuplicateTxnId(workflowClient, txnInfo.getTxnId())) {
                    knLogger.warn(methodName, "Duplicate transactionId detected - TxnId: {}, CorpId: {}, ChildWorkflowId: {}",
                            txnInfo.getTxnId(), corpId, childWorkflowId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_DUPLICATE_TRANSACTION_ID, resp, util.errorMapper);
                    audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
                    return resp;
                }

                CorpHierarchyRequest request = CorpHierarchyRequest.forDeleteHierarchy(txnInfo, authInfo, corpId, removedHierarchy, interfaceType);

                // Use signalWithStart — atomically starts the entity workflow if it is
                // not already running AND delivers the signal in a single server call.
                // This eliminates the race condition between isWorkflowRunning() and signal().
                signalWithStartHierarchyWorkflow(workflowClient, corpId, entityWorkflowId, request);

                knLogger.info(methodName, "Successfully submitted delete request via signalWithStart - WorkflowId: {}, TxnId: {}, RemovedHierarchyCount: {}",
                        entityWorkflowId, txnInfo.getTxnId(), removedHierarchy != null ? removedHierarchy.size() : 0);
                prepareAndInsertNotificationInDB(txnInfo, corpId, childWorkflowId, request, "deleteHierarchy", admin);

                resp = prepareWorkflowSuccessResponse(resp, entityWorkflowId, childWorkflowId, txnInfo.getTxnId(), "DELETE_HIERARCHY");
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS, "", resp.getCode(), 0);

            } catch (Exception e) {
                knLogger.error(methodName, "Failed to submit delete hierarchy request to workflow - ExceptionType: {}, Message: {}, Cause: {}",
                        e.getClass().getName(), e.getMessage(),
                        e.getCause() != null ? e.getCause().getMessage() : "null", e);
                setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
                return resp;
            }

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "Validation failed", e);
            setServiceError(e, util.errorMapper, util.subErrorMapper, resp, null);
            audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected error", e);
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
            audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
        }
        return resp;
    }


    /**
     * Synchronous delete hierarchy — sends RMQ message to XDM directly (no Temporal).
     * Follows the same pattern as the original sync createHirarchy().
     */
    @Override
    public KnStatusInfo deleteHierarchySync(KnAuthInfo authInfo, KnTransactionInfo txnInfo, String corpId,
                                            List<String> removedHierarchy, String admin, Map<String, String> headersMap,
                                            KnConstants.INTERFACE_TYPE interfaceType) {

        final String methodName = "deleteHierarchySync()";
        knLogger.info(methodName, "Entry point deleteHierarchySync", corpId);

        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation("deleteHierarchySync");
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);

        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo resp = new KnStatusInfo();
        try {
            if (removedHierarchy == null || removedHierarchy.isEmpty()) {
                knLogger.error(methodName, "removedHierarchy is null or empty");
                setServiceError(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT, resp, util.errorMapper);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
                return resp;
            }

            List<Map<String, Object>> inputMaps = new ArrayList<>();
            for (String ulid : removedHierarchy) {
                Map<String, Object> validationMap = new HashMap<>();
                validationMap.put(CORPID, corpId);
                validationMap.put(ID_KEY, ulid);
                inputMaps.add(validationMap);
            }

            try {
                util.validate(inputMaps);
                knLogger.debug(methodName, "After validating data. Data provided is valid");
                resp = knCorpCreateHierarchyDelegator.deleteHierarchy(corpId, removedHierarchy);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException occurred:", e);
                setServiceError(e, util.errorMapper, util.subErrorMapper, resp, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result: ", resp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred in deleteHierarchySync:", e);
            setServiceError(e.getErrorCode(), resp, util.errorMapper);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected error", e);
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
        } finally {
            if (resp.getCode() != null && resp.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS, "", "", 0);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), 0);
            }
            knLogger.debug(methodName, "Exit point", resp);
        }
        return resp;
    }


    /**
     * <b>Modifies the hierarchy details for a given corporate ID.</b>
     *
     * @param authInfo      The authentication information of the client making the request.
     * @param txnInfo       The transaction information associated with the request.
     * @param corpId        The corporate ID for which the hierarchy is being modified.
     * @param modifyRequest The request object containing the details of the hierarchy modifications.
     * @param headersMap    A map of headers passed with the request.
     * @param interfaceType The type of interface making the request.
     * @return A `KnStatusInfo` object containing the status of the operation.
     * <p/>
     * This method performs the following steps:
     * 1. Logs the entry point of the method.
     * 2. Initializes and populates an audit request DTO.
     * 3. Validates the input data and checks for duplicates.
     * 4. Delegates the modification request to the `KnCorpCreateHierarchyDelegator`.
     * 5. Handles exceptions such as validation and delegation errors.
     * 6. Writes audit messages and updates statistics based on the operation's success or failure.
     */
    @Override
    public KnStatusInfo modifyHierarchy(KnAuthInfo authInfo, KnTransactionInfo txnInfo, String corpId, KnJsonModifyHierarchyRequest modifyRequest,
                                        Map<String, String> headersMap, KnConstants.INTERFACE_TYPE interfaceType) {
        final String methodName = "modifyHierarchy()";
        knLogger.info(methodName, "Entry point modifyHierarchy", corpId);
        final String operation = "modifyHierarchy";
        long latency = 0;
        KnStatusInfo resp = new KnStatusInfo();
        String loginHierarchyId;
        String idKey = null;
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        try {
            reqDTO.setCorpId(corpId);
            reqDTO.setOperation(operation);
            reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
            KnGeneralUtil.headerPopulate(reqDTO, headersMap);
            long requestTime = KnMicroServiceUtil.getCurrentTimeInMillis();
            audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");
            KnClientInfo clientInfo = authInfo.getClientInfo();
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            Map<String, Object> commonDetailsMap = new HashMap<>();
            commonDetailsMap.put(APPLICATION_ID, txnInfo.getAppId());
            commonDetailsMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            commonDetailsMap.put(CLIENT_TYPE, clientType);
            commonDetailsMap.put(PROTOCOL_VERSION, protocolVersion);
            commonDetailsMap.put(CORPID, corpId);
            knLogger.info(methodName, "Common Details Map: ", commonDetailsMap.toString());
            List<Map<String, Object>> inputMaps = KnCorpCreateHierarchyUtil.collectModifiedData(modifyRequest.getModifiedIdDetails(), commonDetailsMap);
            knLogger.info(methodName, "Input Maps for validation: ", inputMaps.toString());

            // Extract the first modified ID detail to get the idKey for login hierarchy ID retrieval
            List<KnJsonModifyIDDetailsRequest> modifiedIdDetails = modifyRequest.getModifiedIdDetails();
            if (null != modifiedIdDetails && !modifiedIdDetails.isEmpty()) {
                KnJsonModifyIDDetailsRequest knJsonModifyIDDetailsRequest = modifiedIdDetails.getFirst();
                idKey = knJsonModifyIDDetailsRequest.getIdKey();
            }
            try {
                loginHierarchyId = KnCorpServiceCommonUtil.getLoginHierarchyId(modifyRequest.getInContextIdInfo(), idKey);
                util.validate(inputMaps);
                validateNoDuplicates(inputMaps);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                // ---- Authentication and Authorization check for getCorpHierarchy API ------
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(KnConstants.CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.warn(methodName, "Authentication failed for getCorpHierarchy - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                    return resp;
                }
                String userId = authValidationResponse.getUserId();
                // ---- Authorization permission check for getCorpHierarchy API ------
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId, KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),
                        loginHierarchyId, KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                knLogger.debug(methodName, "Check Permission Request for modifyHierarchy - CorpId: " + corpId + ", ResourceId::" + loginHierarchyId + ", Request: " + checkPermissionReq);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.warn(methodName, "Authorization failed for getCorpHierarchy - corpId: " + corpId, " UserId: " + userId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                    return resp;
                }
                // ---- Call the delegator to modify the hierarchy details ----
                resp = knCorpCreateHierarchyDelegator.modifiedHierarchyDetails(corpId, modifyRequest, commonDetailsMap);
                long requestCompleteTime = KnMicroServiceUtil.getCurrentTimeInMillis();
                latency = requestCompleteTime - requestTime;
                knLogger.info(methodName, "latency for modifyHierarchy: ", String.valueOf(latency));
                knLogger.info(methodName, "Response from delegator: ", resp.toString());
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured :", e);
                setServiceError(e, util.errorMapper, util.subErrorMapper, resp, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in createHirarchy :", e);
            setServiceError(e.getErrorCode(), resp, util.errorMapper);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ");
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
            KnStatisticsManagerImpl.getInstance().increment(com.kodiak.common.resources.KnOMConstants.CREATE_HIRARCHY_FAILURE);
        } finally {
            if (resp.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(com.kodiak.common.resources.KnOMConstants.CREATE_HIRARCHY_SUCCESS);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point", resp);
        }
        // Populate auth and transaction info in the response for better traceability
        KnJsonAuthInfo knJsonAuthInfo = KnReqResPopulationUtil.authInfo(authInfo);
        KnJsonTransactionInfo knJsonTransactionInfo1 = KnReqResPopulationUtil.transactionInfo(txnInfo);
        resp.setAuthInfo(knJsonAuthInfo);
        resp.setTransactionInfo(knJsonTransactionInfo1);
        return resp;
    }

    /**
     * Allocates subscribers based on the provided transaction, authentication, and allocation details.
     *
     * @param txnInfo         The transaction information containing details like transaction ID and application ID.
     * @param authInfo        The authentication information containing client and credential details.
     * @param headerMap       A map of headers passed in the request.
     * @param corpId          The corporate ID for which the subscribers are being allocated.
     * @param inContextIdInfo Information about the context ID, including its type and list of IDs.
     * @param allocateSubs    A list of subscriber allocation details.
     * @param intfType        The interface type for the operation.
     * @return A `KnStatusInfo` object containing the status of the operation.
     */
    @Override
    public KnWorkflowStatusInfo allocateSubs(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                     String corpId, KnInContextIdInfo inContextIdInfo, List<KnAllocationDTO> allocateSubs,
                                     String admin, KnConstants.INTERFACE_TYPE intfType, WorkflowClient workflowClient) {
        final String methodName = "allocateSubs(KnTransactionInfo, KnAuthInfo, Map<String, String>, KnInContextIdInfo, String, KnInContextIdInfo, List<KnAllocationDTO>, KnConstants.INTERFACE_TYPE, WorkflowClient)";
        knLogger.info(methodName);

        // Create and populate the request audit DTO
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        KnCorpServiceCommonUtil.auditRequest(reqDTO, null, null);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.allocateSubs.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);

        long latency = 0;
        long requestTime = System.currentTimeMillis();

        // Write the initial audit message
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        // Increment statistics for the request
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_REQ);

        KnWorkflowStatusInfo resp = new KnWorkflowStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();

        try {
            if (!isTemporalAvailable() || workflowClient == null) {
                knLogger.error(methodName, "Temporal platform is not available");
                setTemporalUnavailable(resp);
                return resp;
            }
            // Determine the hierarchy interface type
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            // Populate input map with client and transaction details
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

            // Add credential and corporate ID details to the input map
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            // Process in-context ID information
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
                        if (!isObjectNull(masterListVersionId)) {
                            inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
                        }
                    }
                }
            }

            // Initialize a collection to store validation failures
            Collection<KnFailure> failureList = new ArrayList<>();

            String hierarchyIdAuthz = "";
            // Process each subscriber allocation
            for (KnAllocationDTO allocateSubscriber : allocateSubs) {
                String hierarchyId = allocateSubscriber.getHierarchyId();
                knLogger.debug(methodName, "Hierarchy Id passed is  - ", hierarchyId);
                inputMap.put(HIERARCHYID, hierarchyId);
                hierarchyIdAuthz =  hierarchyId;

                List<KnAllocationDTO.KnMdnDetailsDTO> mdnDetailsList = allocateSubscriber.getMdnList();
                knLogger.debug(methodName, "mdnDetailsList passed is  - ", mdnDetailsList);

                if (!isObjectNull(mdnDetailsList) && !mdnDetailsList.isEmpty()) {
                    List<String> geoCodeList = new ArrayList<>();
                    List<String> mdnLists = new ArrayList<>();

                    // Process MDN details
                    for (KnAllocationDTO.KnMdnDetailsDTO mdnDetails : mdnDetailsList) {
                        String geoCode = mdnDetails.getGeoCode();
                        // Only add geocode to list if it's not null or empty
                        if (!isObjectNull(geoCode) && !geoCode.trim().isEmpty()) {
                            geoCodeList.add(geoCode);
                            knLogger.debug(methodName, "geoCode passed is  - ", geoCode);
                        } else {
                            knLogger.debug(methodName, "geoCode is null or empty, skipping validation for this entry");
                        }
                        List<String> mdnList = mdnDetails.getMdn();
                        mdnLists.addAll(mdnList);
                    }

                    // Validate geo codes and MDNs
                    if (!geoCodeList.isEmpty()) {
                        String[] geoCodeArray = geoCodeList.toArray(new String[0]);
                        listValuesForValidation(GEO_CODE_LIST, geoCodeArray, inputMap, GEO_CODE);
                    } else {
                        knLogger.debug(methodName, "No valid geocodes to validate");
                    }
                    knLogger.debug(methodName, "mdnList passed is  - ", KnGDPRTemplate.mdnList(mdnLists));
                    if (!isObjectNull(normalizer) && !mdnLists.isEmpty()) {
                        String[] mdnArray = mdnLists.toArray(new String[0]);
                        normalisedMdnListForValidation(MDN_LIST, mdnArray, inputMap, normalizer);
                    } else {
                        knLogger.debug(methodName, "MDN List in the request is empty");
                        Collection<String> inputParameters = new ArrayList<>();
                        inputParameters.add(MDN_LIST);
                        KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, util.subErrorMapper, inputParameters);
                        failureList.add(failure);
                    }
                } else {
                    knLogger.debug(methodName, "MDN Details List in the request is empty");
                    Collection<String> inputParameters = new ArrayList<>();
                    inputParameters.add(MDN_LIST);
                    KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, util.subErrorMapper, inputParameters);
                    failureList.add(failure);
                }
            }

            // Log the input map and validate the data
            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            knLogger.debug(methodName, "Before validating data.Validator Object - ", util.validator);
            util.validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            // Handle validation results
            if (failureList.isEmpty()) {
                knLogger.debug(methodName, "Before call to Temporal Framework.");

                // Temporal workflow integration for allocateSubs
                try {
                    // Check permission for the operation using KnAuthZClientUtil
                    HttpHeaders headers = new HttpHeaders();
                    headers.set("Authorization", headerMap.get("Authorization"));
                    headers.set("x-request-id", headerMap.get("x-request-id"));
                    headers.set("x-correlation-id", headerMap.get("x-correlation-id"));

                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for allocateSubs - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                        return resp;
                    }
                    String userId = authValidationResponse.getUserId();

                    KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                    KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, ORGANIZATION.value(), hierarchyIdAuthz, MODIFY.value(), null);

                    if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                        knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                        return resp;
                    }

                    // Build entity workflow ID
                    String entityWorkflowId = ENTITY_WORKFLOW_ID_PREFIX + corpId;

                    // Build child workflow ID (for reference)
                    String childWorkflowId = String.format("hierarchy-%s-%s",
                            corpId,
                            txnInfo.getTxnId());

                    // Check for duplicate transaction ID before processing (using TxnId search attribute)
                    if (isDuplicateTxnId(workflowClient, txnInfo.getTxnId())) {
                        knLogger.warn(methodName, "Duplicate transactionId detected - TxnId: {}, CorpId: {}, ChildWorkflowId: {}",
                                txnInfo.getTxnId(), corpId, childWorkflowId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_DUPLICATE_TRANSACTION_ID, resp, util.errorMapper);
                        knLogger.info(methodName, "EXIT: allocateSubs response with TxnId: ", txnInfo.getTxnId(), " is ", resp);
                        return resp;
                    }

                    // Ensure entity workflow is running (start if not exists)
                    ensureEntityWorkflowRunning(workflowClient, corpId, entityWorkflowId);

                    // === Queue depth guard — reject if entity workflow is overloaded ===
                    int maxQueueDepth = KnCorpSoapPropConf.getInstance().getTemporalAllocateMaxQueueDepth();
                    try {
                        CorpHierarchyWorkflow queryStub = workflowClient.newWorkflowStub(
                                CorpHierarchyWorkflow.class, entityWorkflowId);
                        int currentQueueSize = queryStub.getQueueSize();

                        if (currentQueueSize >= maxQueueDepth) {
                            knLogger.warn(methodName,
                                    "REJECT: Entity workflow queue full - QueueSize: {}, MaxDepth: {}, WorkflowId: {}, TxnId: {}, CorpId: {}",
                                    currentQueueSize, maxQueueDepth, entityWorkflowId,
                                    txnInfo.getTxnId(), corpId);
                            resp.setCode(String.valueOf(KnCorpServiceConstants.TOO_MANY_REQUESTS));
                            resp.setMessage("Service is processing maximum concurrent requests for this corporate account (queue depth: "
                                    + currentQueueSize + "/" + maxQueueDepth + "). Please retry after 30 seconds.");
                            return resp;
                        }
                        knLogger.debug(methodName, "Queue depth check passed - QueueSize: {}, MaxDepth: {}",
                                currentQueueSize, maxQueueDepth);
                    } catch (WorkflowNotFoundException e) {
                        // Workflow not yet started — queue is empty, safe to proceed
                        knLogger.debug(methodName, "Entity workflow not found (will be started) - WorkflowId: {}", entityWorkflowId);
                    } catch (WorkflowQueryException e) {
                        // Query type not registered — rolling deploy scenario (old worker serving this workflow)
                        // FAIL OPEN: safe because old code was running without this guard
                        knLogger.warn(methodName,
                                "Queue depth query not supported (rolling deploy?) - allowing request - WorkflowId: {}, Error: {}",
                                entityWorkflowId, e.getMessage());
                    } catch (Exception e) {
                        // Query timeout, Temporal unavailable, or unexpected error
                        // FAIL CLOSED: reject to prevent potential overflow when Temporal is unhealthy
                        knLogger.error(methodName,
                                "REJECT: Queue depth query failed (Temporal unhealthy?) - WorkflowId: {}, Error: {}",
                                entityWorkflowId, e.getMessage());
                        resp.setCode(String.valueOf(KnCorpServiceConstants.TOO_MANY_REQUESTS));
                        resp.setMessage("Unable to verify queue capacity for this corporate account. Please retry after 30 seconds.");
                        return resp;
                    }
                    // === END queue depth guard ===

                    // Get stub for signaling the entity workflow
                    CorpHierarchyWorkflow workflow = workflowClient.newWorkflowStub(
                            CorpHierarchyWorkflow.class,
                            entityWorkflowId
                    );

                    // Create the unified request object using factory method
                    CorpHierarchyRequest request = CorpHierarchyRequest.forAllocateSubs(
                            txnInfo, authInfo, corpId, inContextIdInfo, allocateSubs, intfType, userId
                    );

                    // Signal the entity workflow with the new request
                    knLogger.info(methodName, "Signaling entity workflow - WorkflowId: ", entityWorkflowId, ", TxnId: ", txnInfo.getTxnId());
                    workflow.submitHierarchyRequest(request);
                    knLogger.info(methodName, "Successfully submitted allocate request - TxnId: ", txnInfo.getTxnId());

                    // [NEW] Insert initial async tracking record into GridGain AFTER signaling Temporal
                    // — ensures record exists before scheduler broadcasts it to UI.
                    // Non-fatal: workflow already started; a GridGain failure must not affect the response.
                    try {
                        prepareAndInsertNotificationInDB(txnInfo, corpId, childWorkflowId, request, "assignSubscriberList", admin);
                    } catch (Exception e) {
                        knLogger.error(methodName, "Failed to insert GridGain tracking record (non-fatal) - TxnId: ",
                                txnInfo.getTxnId(), ", Error: ", e.getMessage(), e);
                    }

                    // Prepare and return the workflow success response
                    return prepareWorkflowSuccessResponse(resp, entityWorkflowId, childWorkflowId,
                            txnInfo.getTxnId(), "ALLOCATE");

                } catch (Exception e) {
                    knLogger.error(methodName, "Failed to submit allocate request to workflow - ExceptionType: {}, Message: {}, Cause: {}",
                            e.getClass().getName(), e.getMessage(),
                            e.getCause() != null ? e.getCause().getMessage() : "null", e);
                    setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
                    knLogger.info(methodName, "EXIT: allocateSubs response with TxnId: ", txnInfo.getTxnId(), " is ", resp);
                    return resp;
                }
            } else {
                formInputValidationErrorStatusInfo(util.errorMapper, resp);
                setFailureListInStatus(resp, failureList);
            }

            // Calculate latency
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            // Handle validation exceptions
            knLogger.error(methodName, "KnCorpValidationException occurred :", e);
            setServiceError(e, util.errorMapper, util.subErrorMapper, resp, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);
        } catch (Exception e) {
            // Handle unexpected exceptions
            knLogger.error(methodName, "Unexpected Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
        } finally {
            // Write audit messages based on the response status
            if (KnCorpServiceConstants.SUCCESS.equals(resp.getCode())) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_CLIENTTYPE_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }

        return resp;
    }

    private void prepareAndInsertNotificationInDB(KnTransactionInfo txnInfo, String corpId, String childWorkflowId, CorpHierarchyRequest request, String operationName, String admin) throws Exception {
        String methodName = "prepareAndInsertNotificationInDB";
        try {
            // Extract hierarchyId — dispatch by request type
            String hierarchyId = extractHierarchyId(request);

            String operationInfo = "{'corpId':'" + corpId
                    + "','hierarchyId':'" + hierarchyId
                    + "','completionStatus':'0','successCount':'0','failureCount':'0'"
                    + ",'filePath':'','exportType':'" + operationName + "'}";

            KnAsyncTxnInfoDTO asyncTxnInfo = new KnAsyncTxnInfoDTO();
            // Fall back to corpId if the TTRO lookup fails.
            String notificationUserId = corpId;
            try {
                String extCorpId = corpSubscriberMgmtTTROService.getExtCorpId(corpId);
                if (extCorpId != null && !extCorpId.trim().isEmpty()) {
                    notificationUserId = extCorpId.trim();
                    knLogger.info(methodName, "Using extCorpId from TTRO as notificationUserId: ", notificationUserId,
                            " for corpId: ", corpId);
                }
            } catch (Exception e) {
                knLogger.warn(methodName, "Failed to fetch extCorpId from TTRO for corpId: ", corpId,
                        ", falling back to corpId. Error: ", e.getMessage());
            }
            asyncTxnInfo.setUserId(notificationUserId);
            asyncTxnInfo.setTransactionId(txnInfo.getTxnId());
            asyncTxnInfo.setOperationName(operationName);
            asyncTxnInfo.setOperationStatus(KnAsyncTxnInfoDTO.OperationStatus.RUNNING.getValue());
            asyncTxnInfo.setUserToken(admin);
            asyncTxnInfo.setOperationInfo(operationInfo);
            asyncTxnInfo.setOperationMsg("");
            asyncTxnInfo.setNotifyStatus(0);
            asyncTxnInfo.setMsgReadStatus(0);

            knGridGainJobProgressDao.insertAsyncTxnInfo(asyncTxnInfo);
            knLogger.info(methodName, "Inserted GridGain tracking record - TxnId: ", txnInfo.getTxnId(),
                    ", CorpId: ", corpId, ", OperationName: ", operationName, ", HierarchyId: ", hierarchyId, "operationInfo ",operationInfo,
                    " admin ", admin);
        } catch (Exception e) {
            knLogger.error(methodName, "Failed to insert GridGain tracking record - TxnId: ", txnInfo.getTxnId(),
                    ", Error: ", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Extracts the first hierarchyId from the request based on operation type.
     * Returns empty string if not applicable or not present.
     */
    private String extractHierarchyId(CorpHierarchyRequest request) {
        if (request == null) return "";

        if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                && request.getAllocateSubs() != null && !request.getAllocateSubs().isEmpty()
                && request.getAllocateSubs().get(0) != null) {
            String hId = request.getAllocateSubs().get(0).getHierarchyId();
            return hId != null ? hId : "";
        }

        if (request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS
                && request.getUnAllocateSubs() != null && !request.getUnAllocateSubs().isEmpty()
                && request.getUnAllocateSubs().get(0) != null) {
            String hId = request.getUnAllocateSubs().get(0).getHierarchyId();
            return hId != null ? hId : "";
        }

        return "";
    }

    @Override
    public KnWorkflowStatusInfo unAllocateSubs(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                               String corpId, KnInContextIdInfo inContextIdInfo, List<KnUnAllocatedDTO> unAllocateSubs,
                                               String admin, KnConstants.INTERFACE_TYPE intfType, WorkflowClient workflowClient) {
        final String methodName = "unAllocateSubs(KnTransactionInfo, KnAuthInfo, Map<String, String>, KnInContextIdInfo, String, KnInContextIdInfo, List<KnUnAllocatedDTO>, KnConstants.INTERFACE_TYPE, WorkflowClient)";
        knLogger.info(methodName);

        // Create and populate the request audit DTO
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        KnCorpServiceCommonUtil.auditRequest(reqDTO, null, null);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.unAllocateSubs.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);

        long latency = 0;
        long requestTime = System.currentTimeMillis();

        // Write the initial audit message
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        // Increment statistics for the request
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_REQ);

        KnWorkflowStatusInfo resp = new KnWorkflowStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();

        try {
            if (!isTemporalAvailable() || workflowClient == null) {
                knLogger.error(methodName, "Temporal platform is not available");
                setTemporalUnavailable(resp);
                return resp;
            }
            // Determine the hierarchy interface type
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            // Populate input map with client and transaction details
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

            // Add credential and corporate ID details to the input map
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            // Process in-context ID information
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
                        if (!isObjectNull(masterListVersionId)) {
                            inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
                        }
                    }
                }
            }

            // Initialize a collection to store validation failures
            Collection<KnFailure> failureList = new ArrayList<>();

            String hierarchyIdAuthz = "";
            // Process each subscriber un-allocation
            for (KnUnAllocatedDTO unAllocateSubscriber : unAllocateSubs) {
                String hierarchyId = unAllocateSubscriber.getHierarchyId();
                knLogger.debug(methodName, "Hierarchy Id passed is  - ", hierarchyId);
                inputMap.put(HIERARCHYID, hierarchyId);
                hierarchyIdAuthz =  hierarchyId;

                List<String> mdnList = unAllocateSubscriber.getMdnList();
                knLogger.debug(methodName, "mdnList passed is  - ", KnGDPRTemplate.mdnList(mdnList));

                // Validate MDNs
                if (!isObjectNull(normalizer) && mdnList != null && !mdnList.isEmpty()) {
                    String[] mdnArray = mdnList.toArray(new String[0]);
                    normalisedMdnListForValidation(MDN_LIST, mdnArray, inputMap, normalizer);
                } else {
                    knLogger.debug(methodName, "MDN List in the request is empty");
                    Collection<String> inputParameters = new ArrayList<>();
                    inputParameters.add(MDN_LIST);
                    KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, util.subErrorMapper, inputParameters);
                    failureList.add(failure);
                }
            }

            // Log the input map and validate the data
            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            knLogger.debug(methodName, "Before validating data.Validator Object - ", util.validator);
            util.validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            // Handle validation results
            if (failureList.isEmpty()) {
                knLogger.debug(methodName, "Before call to Temporal Framework.");

                // Temporal workflow integration for unAllocateSubs
                try {
                    // Check permission for the operation using KnAuthZClientUtil
                    HttpHeaders headers = new HttpHeaders();
                    headers.set("Authorization", headerMap.get("Authorization"));
                    headers.set("x-request-id", headerMap.get("x-request-id"));
                    headers.set("x-correlation-id", headerMap.get("x-correlation-id"));

                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for unAllocateSubs - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                        return resp;
                    }
                    String userId = authValidationResponse.getUserId();

                    KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                    KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, ORGANIZATION.value(), hierarchyIdAuthz, MODIFY.value(), null);

                    KnAuthZClientUtil authZClientUtil = ApplicationContextProvider.getApplicationContext().getBean(KnAuthZClientUtil.class);
                    if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                        knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, util.errorMapper);
                        return resp;
                    }

                    // Build entity workflow ID
                    String entityWorkflowId = ENTITY_WORKFLOW_ID_PREFIX + corpId;

                    // Build child workflow ID (for reference)
                    String childWorkflowId = String.format("hierarchy-%s-%s",
                            corpId,
                            txnInfo.getTxnId());

                    // Check for duplicate transaction ID before processing (using TxnId search attribute)
                    if (isDuplicateTxnId(workflowClient, txnInfo.getTxnId())) {
                        knLogger.warn(methodName, "Duplicate transactionId detected - TxnId: {}, CorpId: {}, ChildWorkflowId: {}",
                                txnInfo.getTxnId(), corpId, childWorkflowId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_DUPLICATE_TRANSACTION_ID, resp, util.errorMapper);
                        knLogger.info(methodName, "EXIT: unAllocateSubs response with TxnId: ", txnInfo.getTxnId(), " is ", resp);
                        return resp;
                    }

                    // Ensure entity workflow is running (start if not exists)
                    ensureEntityWorkflowRunning(workflowClient, corpId, entityWorkflowId);

                    // === Queue depth guard — reject if entity workflow is overloaded ===
                    int maxQueueDepth = KnCorpSoapPropConf.getInstance().getTemporalAllocateMaxQueueDepth();
                    try {
                        CorpHierarchyWorkflow queryStub = workflowClient.newWorkflowStub(
                                CorpHierarchyWorkflow.class, entityWorkflowId);
                        int currentQueueSize = queryStub.getQueueSize();

                        if (currentQueueSize >= maxQueueDepth) {
                            knLogger.warn(methodName,
                                    "REJECT: Entity workflow queue full - QueueSize: {}, MaxDepth: {}, WorkflowId: {}, TxnId: {}, CorpId: {}",
                                    currentQueueSize, maxQueueDepth, entityWorkflowId,
                                    txnInfo.getTxnId(), corpId);
                            resp.setCode(String.valueOf(KnCorpServiceConstants.TOO_MANY_REQUESTS));
                            resp.setMessage("Service is processing maximum concurrent requests for this corporate account (queue depth: "
                                    + currentQueueSize + "/" + maxQueueDepth + "). Please retry after 30 seconds.");
                            return resp;
                        }
                        knLogger.debug(methodName, "Queue depth check passed - QueueSize: {}, MaxDepth: {}",
                                currentQueueSize, maxQueueDepth);
                    } catch (WorkflowNotFoundException e) {
                        // Workflow not yet started — queue is empty, safe to proceed
                        knLogger.debug(methodName, "Entity workflow not found (will be started) - WorkflowId: {}", entityWorkflowId);
                    } catch (WorkflowQueryException e) {
                        // Query type not registered — rolling deploy scenario (old worker serving this workflow)
                        // FAIL OPEN: safe because old code was running without this guard
                        knLogger.warn(methodName,
                                "Queue depth query not supported (rolling deploy?) - allowing request - WorkflowId: {}, Error: {}",
                                entityWorkflowId, e.getMessage());
                    } catch (Exception e) {
                        // Query timeout, Temporal unavailable, or unexpected error
                        // FAIL CLOSED: reject to prevent potential overflow when Temporal is unhealthy
                        knLogger.error(methodName,
                                "REJECT: Queue depth query failed (Temporal unhealthy?) - WorkflowId: {}, Error: {}",
                                entityWorkflowId, e.getMessage());
                        resp.setCode(String.valueOf(KnCorpServiceConstants.TOO_MANY_REQUESTS));
                        resp.setMessage("Unable to verify queue capacity for this corporate account. Please retry after 30 seconds.");
                        return resp;
                    }
                    // === END queue depth guard ===

                    // Get stub for signaling the entity workflow
                    CorpHierarchyWorkflow workflow = workflowClient.newWorkflowStub(
                            CorpHierarchyWorkflow.class,
                            entityWorkflowId
                    );

                    // Create the unified request object using factory method
                    CorpHierarchyRequest request = CorpHierarchyRequest.forUnAllocateSubs(
                            txnInfo, authInfo, corpId, inContextIdInfo, unAllocateSubs, intfType, userId
                    );

                    // Signal the entity workflow with the new request
                    knLogger.info(methodName, "Signaling entity workflow - WorkflowId: ", entityWorkflowId, ", TxnId: ", txnInfo.getTxnId());
                    workflow.submitHierarchyRequest(request);
                    knLogger.info(methodName, "Successfully submitted unallocate request - TxnId: ", txnInfo.getTxnId());

                    // Insert initial async tracking record into GridGain AFTER signaling Temporal
                    // Non-fatal: workflow already started; a GridGain failure must not affect the response.
                    try {
                        prepareAndInsertNotificationInDB(txnInfo, corpId, childWorkflowId, request, "unAssignSubscriberList", admin);
                    } catch (Exception e) {
                        knLogger.error(methodName, "Failed to insert GridGain tracking record (non-fatal) - TxnId: ",
                                txnInfo.getTxnId(), ", Error: ", e.getMessage(), e);
                    }

                    // Prepare and return the workflow success response
                    return prepareWorkflowSuccessResponse(resp, entityWorkflowId, childWorkflowId,
                            txnInfo.getTxnId(), "UNALLOCATE");

                } catch (Exception e) {
                    knLogger.error(methodName, "Failed to submit unallocate request to workflow - ExceptionType: {}, Message: {}, Cause: {}",
                            e.getClass().getName(), e.getMessage(),
                            e.getCause() != null ? e.getCause().getMessage() : "null", e);
                    setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
                    knLogger.info(methodName, "EXIT: unAllocateSubs response with TxnId: ", txnInfo.getTxnId(), " is ", resp);
                    return resp;
                }
            } else {
                formInputValidationErrorStatusInfo(util.errorMapper, resp);
                setFailureListInStatus(resp, failureList);
            }

            // Calculate latency
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            // Handle validation exceptions
            knLogger.error(methodName, "KnCorpValidationException occurred :", e);
            setServiceError(e, util.errorMapper, util.subErrorMapper, resp, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);
        } catch (Exception e) {
            // Handle unexpected exceptions
            knLogger.error(methodName, "Unexpected Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
        } finally {
            // Write audit messages based on the response status
            if (KnCorpServiceConstants.SUCCESS.equals(resp.getCode())) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_CLIENTTYPE_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }

        return resp;
    }

    /**
     * Retrieves the list of regions , optionally filtered by hierarchy ID.
     * <p>
     * This method handles the request processing flow which includes:
     * <ul>
     *     <li>Auditing the initial request.</li>
     *     <li>Populating and validating input parameters (transaction info, auth info, versions).</li>
     *     <li>Delegating the fetch operation to the TTRO service layer if validation succeeds.
     *         It supports fetching regions specifically for a {@code hierarchyId} or getting all regions.</li>
     *     <li>Handling specific exceptions (Validation, Delegation) and generic exceptions by mapping them to service errors.</li>
     *     <li>Auditing the final operation status (Success/Failure) and latency.</li>
     * </ul>
     *
     * @param txnInfo         Contains transaction-specific details such as transaction ID, application ID, and version IDs.
     * @param authInfo        Contains authentication details, including client information and credentials.
     * @param headerMap       A map of HTTP headers from the incoming request.
     * @param corpId          The unique identifier of the corporation for which regions are requested.
     * @param hierarchyId     The identifier for the hierarchy level. If provided, regions specific to this hierarchy are returned; otherwise, all corporate regions are returned.
     * @param inContextIdInfo Information regarding identifiers in the current context, used for validation scope.
     * @param intfType        The interface type (e.g., REST), used to determine the specific concrete response class (e.g., {@link KnJsonGetRegionsResponse}).
     * @return A DTO implementing {@link ICorpResponseDTO} containing the status info and the list of regions derived from the operation.
     */
    public ICorpResponseDTO getRegions(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                       String corpId, String hierarchyId, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getRegions(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo, KnCorpServiceConstants.INTERFACE_TYPE)";
        knLogger.info(methodName, "Entry point", txnInfo);
        final String operation = "getRegions";

        //Creating Instance of KnCorpReqAuditDTO class
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation(operation);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO regionsList = null;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            regionsList = new KnJsonGetRegionsResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();

        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, txnInfo.getVersionId());
            }
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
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

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);

            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            boolean isHierarchyIdProvided = !isObjectNull(hierarchyId);
            if (isHierarchyIdProvided) {
                inputMap.put(HIERARCHYID, hierarchyId);
            }
            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", util.validator);
                util.validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                // Flag-based routing: TTRO vs XDM path
                if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) &&
                        KnDbManager.isDbAccessible() &&
                        KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                    // TTRO path (direct DB access)
                    knLogger.info(methodName, "Calling TTRO Service to get Regions List");
                    if (isHierarchyIdProvided) {
                        //call ttro service method to get regions by hierarchy id
                        regionsList = corpSubscriberMgmtTTROService.getRegionsByHierarchyId(corpId, hierarchyId);
                    } else {
                        //call ttro service method to get all regions for agency
                        regionsList = corpSubscriberMgmtTTROService.getAllRegions(corpId);
                    }
                } else {
                    // Call to XDM path
                    knLogger.info(methodName, "Calling XDM to get Regions List");
                    // Call delegator with corpId, hierarchyId (can be null)
                    regionsList = knCorpCreateHierarchyDelegator.getRegions(txnInfo,corpId, hierarchyId,
                    hierarchyInterfaceType,intfType);
                }
                knLogger.debug(methodName, "After call to get Regions. Result: ", regionsList);
                setServiceError(util.subErrorMapper, (KnStatusInfo) regionsList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getRegions :", e);
                setServiceError(e, util.errorMapper, util.subErrorMapper, (KnStatusInfo) regionsList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ",
                        regionsList);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getRegions :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) regionsList, util.errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured in getRegions - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) regionsList, util.errorMapper);
        } finally {
            if (regionsList != null && ((KnStatusInfo) regionsList).getCode() != null &&
                    ((KnStatusInfo) regionsList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);

            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) regionsList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return regionsList;
    }

    /**
     * Ensures the entity workflow is running. Starts it if not already running.
     * Handles the Entity Workflow Pattern where a previous workflow may have timed out or completed.
     * <p>
     * Strategy:
     * 1. First, check if a workflow with this ID is currently running
     * 2. If running, do nothing (we'll signal it)
     * 3. If not running (doesn't exist or terminated), start a new one with ALLOW_DUPLICATE policy
     * which allows reuse if the previous execution failed/timed out/terminated
     */
    private void ensureEntityWorkflowRunning(WorkflowClient workflowClient, String corpId, String workflowId) {
        String methodName = "ensureEntityWorkflowRunning";

        // First check if the workflow is already running
        if (isWorkflowRunning(workflowClient, workflowId)) {
            knLogger.info(methodName, "[API] Entity workflow already running - WorkflowId: {}", workflowId);
            return;
        }

        // Workflow is not running (either never existed or terminated/timed out)
        // Use ALLOW_DUPLICATE policy to allow starting a new workflow with same ID
        // after the previous one has completed/failed/timed out
        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setWorkflowId(workflowId)
                .setTaskQueue(getTaskQueueName())
                .setWorkflowIdReusePolicy(WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE)
                .setWorkflowExecutionTimeout(Duration.ofDays(1)) // Long-running entity workflow
                .build();

        CorpHierarchyWorkflow workflow = workflowClient.newWorkflowStub(CorpHierarchyWorkflow.class, options);

        try {
            // Try to start the workflow
            WorkflowClient.start(workflow::start, corpId, Collections.emptyList());
            knLogger.info(methodName, "[API] Started new entity workflow - WorkflowId: {}", workflowId);
        } catch (WorkflowExecutionAlreadyStarted e) {
            // Race condition: workflow was started between our check and this start call
            // This is fine, we'll signal it
            knLogger.info(methodName, "[API] Entity workflow started by another request (race condition) - WorkflowId: {}", workflowId);
        } catch (Exception e) {
            knLogger.error(methodName, "[API] Failed to start entity workflow - WorkflowId: {}, Error: {}", workflowId, e.getMessage(), e);
        }
    }

    /**
     * Atomically signals an existing entity workflow OR starts a new one and delivers the signal
     * in a single Temporal server round-trip.
     * <p>
     * This replaces the old check-then-act pattern ({@code ensureEntityWorkflowRunning} +
     * separate {@code submitHierarchyRequest} signal) which suffered from a race condition:
     * the visibility API is eventually-consistent, so a workflow in the middle of
     * continue-as-new could appear as "running" while being unable to receive signals.
     * <p>
     * Used by both {@code createHirarchyTemporal} and {@code deleteHierarchy} so that
     * create and delete share the same entity workflow per corpId and are processed in
     * strict FIFO order.
     *
     * @param workflowClient The Temporal workflow client
     * @param corpId         The corporate ID this workflow manages
     * @param workflowId     The entity workflow ID (e.g. "corp-hierarchy-100")
     * @param request        The hierarchy request to signal into the workflow
     */
    private void signalWithStartHierarchyWorkflow(WorkflowClient workflowClient, String corpId,
                                                  String workflowId, CorpHierarchyRequest request) {
        String methodName = "signalWithStartHierarchyWorkflow";

        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setWorkflowId(workflowId)
                .setTaskQueue(getTaskQueueName())
                .setWorkflowIdReusePolicy(WorkflowIdReusePolicy.WORKFLOW_ID_REUSE_POLICY_ALLOW_DUPLICATE)
                .setWorkflowExecutionTimeout(Duration.ofDays(1))
                .build();

        CorpHierarchyWorkflow workflow = workflowClient.newWorkflowStub(CorpHierarchyWorkflow.class, options);

        // BatchRequest.signalWithStart is atomic:
        //  • If the workflow is already running → only the signal is delivered.
        //  • If the workflow is not running   → it is started first, then the signal is delivered.
        // No visibility-API check is needed, and there is no window where a signal can be lost.
        // NOTE: The @WorkflowMethod (start) must be added first, then the @SignalMethod.
        BatchRequest batchRequest = workflowClient.newSignalWithStartRequest();
        batchRequest.add(workflow::start, corpId, Collections.emptyList());
        batchRequest.add(workflow::submitHierarchyRequest, request);
        workflowClient.signalWithStart(batchRequest);

        knLogger.info(methodName, "[API] signalWithStart executed - WorkflowId: {}, CorpId: {}, RequestType: {}",
                workflowId, corpId, request.getRequestType());
    }

    /**
     * Checks if a workflow with the given ID is currently running.
     *
     * @param workflowClient The Temporal workflow client
     * @param workflowId     The workflow ID to check
     * @return true if the workflow is running, false if it doesn't exist or has terminated
     */
    private boolean isWorkflowRunning(WorkflowClient workflowClient, String workflowId) {
        String methodName = "isWorkflowRunning";
        try {
            WorkflowServiceStubs serviceStubs = workflowClient.getWorkflowServiceStubs();
            String namespace = workflowClient.getOptions().getNamespace();

            // Query for workflows with this specific ID that are currently running
            String query = String.format("WorkflowId = '%s' AND ExecutionStatus = 'Running'", workflowId);

            ListWorkflowExecutionsRequest request = ListWorkflowExecutionsRequest.newBuilder()
                    .setNamespace(namespace)
                    .setQuery(query)
                    .setPageSize(1)
                    .build();

            ListWorkflowExecutionsResponse response = serviceStubs.blockingStub()
                    .listWorkflowExecutions(request);

            boolean isRunning = response.getExecutionsCount() > 0;
            knLogger.debug(methodName, "[API] Workflow {} running status: {}", workflowId, isRunning);
            return isRunning;

        } catch (Exception e) {
            // If we can't determine the status, assume it's not running
            // and let the start call handle any conflicts
            knLogger.warn(methodName, "[API] Error checking workflow status for {}: {}. Assuming not running.",
                    workflowId, e.getMessage());
            return false;
        }
    }

    /**
     * Checks if a workflow with the given TxnId already exists (running or completed).
     * This uses the TxnId search attribute to detect duplicates regardless of operation type.
     * <p>
     * A transaction ID should be unique across ALL corporate operations.
     *
     * @param workflowClient The Temporal workflow client
     * @param txnId          The transaction ID to check for duplicates
     * @return true if a workflow with this TxnId exists (running or completed), false otherwise
     */
    private boolean isDuplicateTxnId(WorkflowClient workflowClient, String txnId) {
        String methodName = "isDuplicateTxnId";
        try {
            WorkflowServiceStubs serviceStubs = workflowClient.getWorkflowServiceStubs();
            String namespace = workflowClient.getOptions().getNamespace();

            // Query for workflow by TxnId search attribute (any operation type)
            String query = String.format("TxnId = '%s'", txnId);

            ListWorkflowExecutionsRequest request = ListWorkflowExecutionsRequest.newBuilder()
                    .setNamespace(namespace)
                    .setQuery(query)
                    .setPageSize(1)
                    .build();

            ListWorkflowExecutionsResponse response = serviceStubs.blockingStub()
                    .listWorkflowExecutions(request);

            if (response.getExecutionsCount() > 0) {
                WorkflowExecutionInfo execInfo = response.getExecutions(0);
                WorkflowExecutionStatus status = execInfo.getStatus();
                String existingWorkflowId = execInfo.getExecution().getWorkflowId();

                // Consider it duplicate if running or completed successfully
                if (status == WorkflowExecutionStatus.WORKFLOW_EXECUTION_STATUS_RUNNING ||
                        status == WorkflowExecutionStatus.WORKFLOW_EXECUTION_STATUS_COMPLETED) {
                    knLogger.info(methodName, "[API] Found existing workflow with TxnId: {} - WorkflowId: {}, Status: {}",
                            txnId, existingWorkflowId, status.name());
                    return true;
                }
                // If workflow failed/cancelled/terminated, allow retry with same txnId
                knLogger.info(methodName, "[API] Found workflow with TxnId: {} in terminal state - WorkflowId: {}, Status: {}. Allowing retry.",
                        txnId, existingWorkflowId, status.name());
            }
            return false;

        } catch (Exception e) {
            knLogger.error(methodName, "[API] Error checking for duplicate TxnId: {}, Error: {}",
                    txnId, e.getMessage());
            // On error, allow the request to proceed (let Temporal handle deduplication as fallback)
            return false;
        }
    }

    /**
     * Gets the active Temporal task queue name from TemporalLifecycleManager.
     *
     * @return The task queue name for Temporal workers
     */
    private String getTaskQueueName() {
        TemporalLifecycleManager temporalLifecycleManager = TemporalLifecycleManager.getInstance();
        return temporalLifecycleManager != null ? temporalLifecycleManager.getTaskQueue() : null;
    }

    /**
     * Submits a Create Hierarchy request to the Temporal workflow.
     *
     * <p>Called internally by {@link #createHirarchy} AFTER validation has passed.
     * The {@code internalProcessingId} is generated by {@link #createHirarchy} once
     * validation succeeds and is threaded through the workflow so that the XDM and
     * AuthZ activities can use it for correlation.</p>
     *
     * <p>The caller receives a <b>202 Accepted</b> response immediately — the actual
     * XDM + AuthZ work happens asynchronously inside the Temporal child workflow.</p>
     */
    @Override
    public KnWorkflowStatusInfo createHirarchyTemporal(KnAuthInfo authInfo, KnTransactionInfo txnInfo,
                                                       String corpId, KnJsonIdDetailsListRequest idDetailsList,
                                                       String extCorpId, String admin,
                                                       Map<String, String> headersMap,
                                                       KnConstants.INTERFACE_TYPE interfaceType,
                                                       WorkflowClient workflowClient,
                                                       String internalProcessingId) throws KnCorpDelegationException {
        final String methodName = "createHirarchyTemporal()";
        knLogger.info(methodName, "Entry - CorpId: ", corpId, ", TxnId: ", txnInfo.getTxnId(),
                ", InternalProcessingId: ", internalProcessingId);

        // ---- Audit ----
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation("createHirarchyTemporal");
        reqDTO.setEventType(CREATE_HIERARCHY.getEventType());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(),
                reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.CREATE_HIRARCHY_REQUEST);

        long latency = 0;
        long requestTime = System.currentTimeMillis();
        KnWorkflowStatusInfo resp = new KnWorkflowStatusInfo();

        try {
            if (!isTemporalAvailable() || workflowClient == null) {
                knLogger.error(methodName, "Temporal platform is not available");
                setTemporalUnavailable(resp);
                return resp;
            }

            // ---- Workflow IDs — unified for create & delete per corp ----
            String entityWorkflowId = ENTITY_WORKFLOW_ID_PREFIX_HIERARCHY + corpId;
            String childWorkflowId  = String.format("hierarchy-%s-create_hierarchy-%s",
                    corpId, txnInfo.getTxnId());

            // ---- Duplicate TxnId check ----
            if (isDuplicateTxnId(workflowClient, txnInfo.getTxnId())) {
                knLogger.warn(methodName, "Duplicate transactionId - TxnId: ", txnInfo.getTxnId(),
                        ", CorpId: ", corpId);
                setServiceError(KnCorpServiceConstants.ERROR_CODE_DUPLICATE_TRANSACTION_ID, resp, util.errorMapper);
                return resp;
            }

            // ---- Build request carrying internalProcessingId into the workflow ----
            CorpHierarchyRequest request = CorpHierarchyRequest.forCreateHierarchy(
                    txnInfo, authInfo, corpId, idDetailsList, interfaceType, internalProcessingId);
            request.setExtCorpId(extCorpId);

            // ---- signalWithStart — atomically starts the entity workflow if not running
            //      AND delivers the signal, eliminating the race condition ----
            signalWithStartHierarchyWorkflow(workflowClient, corpId, entityWorkflowId, request);

            knLogger.info(methodName, "Successfully submitted createHierarchy via signalWithStart - WorkflowId: ", entityWorkflowId,
                    ", TxnId: ", txnInfo.getTxnId(), ", InternalProcessingId: ", internalProcessingId);

            // ---- Return 202 immediately — workflow runs asynchronously ----
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            prepareAndInsertNotificationInDB(txnInfo, corpId, childWorkflowId, request, "createHierarchy", admin);
            return prepareWorkflowSuccessResponse(resp, entityWorkflowId, childWorkflowId,
                    txnInfo.getTxnId(), "CREATE_HIERARCHY", internalProcessingId);

        } catch (Exception e) {
            knLogger.error(methodName, "Failed to submit createHierarchy to workflow - Error: ", e.getMessage(), e);
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, util.errorMapper);
            return resp;
        } finally {
            if (KnCorpServiceConstants.SUCCESS.equals(resp.getCode())) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.CREATE_HIRARCHY_SUCCESS);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(),
                        reqDTO, KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(),
                        reqDTO, KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit");
        }
    }

    /**
     * Prepares a successful workflow response with all workflow metadata.
     * Similar to subsmgmt's KnProvisionMgmtServiceImpl.prepareWorkflowSuccessResponse()
     *
     * @param response         The response object to populate
     * @param entityWorkflowId The entity workflow ID (parent workflow)
     * @param childWorkflowId  The child workflow ID
     * @param txnId            The transaction ID
     * @param operationType    The operation type (e.g., "UNALLOCATE", "ALLOCATE")
     * @return The populated workflow status response
     */
    private KnWorkflowStatusInfo prepareWorkflowSuccessResponse(
            KnWorkflowStatusInfo response,
            String entityWorkflowId,
            String childWorkflowId,
            String txnId,
            String operationType) {
        return prepareWorkflowSuccessResponse(response, entityWorkflowId, childWorkflowId, txnId, operationType, null);
    }

    /**
     * Prepares a successful workflow response with all workflow metadata.
     *
     * @param internalProcessingId Optional unique ID for create-hierarchy correlation across XDM / AuthZ.
     *                             Pass {@code null} for allocate / unallocate operations.
     */
    private KnWorkflowStatusInfo prepareWorkflowSuccessResponse(
            KnWorkflowStatusInfo response,
            String entityWorkflowId,
            String childWorkflowId,
            String txnId,
            String operationType,
            String internalProcessingId) {

        String methodName = "prepareWorkflowSuccessResponse";

        KnWorkflowStatusInfo.KnWorkflowInfo workflowInfo = new KnWorkflowStatusInfo.KnWorkflowInfo();
        workflowInfo.setEntityWorkflowId(entityWorkflowId);
        workflowInfo.setChildWorkflowId(childWorkflowId);
        workflowInfo.setWorkflowStatus("SUBMITTED");
        workflowInfo.setTaskQueue(getTaskQueueName());
        workflowInfo.setOperationType(operationType);
        if (internalProcessingId != null) {
            workflowInfo.setInternalProcessingId(internalProcessingId);
        }

        response.setWorkflowInfo(workflowInfo);
        response.setCode(KnCorpServiceConstants.SUCCESS);
        response.setMessage(operationType + " request submitted successfully to workflow");

        knLogger.info(methodName, "EXIT: ", operationType, " response with TxnId: ", txnId, " is ", response);
        return response;
    }

    private boolean isTemporalAvailable() {
        TemporalLifecycleManager temporalLifecycleManager = TemporalLifecycleManager.getInstance();
        return temporalLifecycleManager != null
                && temporalLifecycleManager.isRunning()
                && temporalLifecycleManager.getWorkflowClient() != null;
    }

    private WorkflowClient getTemporalWorkflowClient() {
        TemporalLifecycleManager temporalLifecycleManager = TemporalLifecycleManager.getInstance();
        return temporalLifecycleManager != null ? temporalLifecycleManager.getWorkflowClient() : null;
    }

    private void setTemporalUnavailable(KnStatusInfo response) {
        setServiceError(KnCorpServiceConstants.ERROR_CODE_TEMPORAL_PLATFORM_UNAVAILABLE, response, util.errorMapper);
    }
}
