/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.*;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpPttSettingDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGetPttSettingDocMdnListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGetPttSettingDocRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonPttSettingHierarchyList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetPttSettingDocMdnListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetPttSettingDocResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonPttSettingDocIDResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpPttSettingMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formInputValidationErrorStatusInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setFailureListInStatus;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setServiceError;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

public class KnCorpPttSettingMgmtService implements ICorpPttSettingMgmtService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpPttSettingMgmtService.class);

    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnAuditWriter audit;
    private KnNormalizeImpl normalizer;
    private KnCorpPttSettingDelegator pttSettingDelegator;

    public KnCorpPttSettingMgmtService(String validationConfigFile, String errorMapperConfigFile, String subErrorConfigFile, String custErrorConfigFile, String businessErrorConfigFile) {
        validator = KnCorpValidator.getInstance(validationConfigFile);
        errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        subErrorMapper = KnCorpServiceSubError.getInstance(subErrorConfigFile, businessErrorConfigFile);
        pttSettingDelegator = new KnCorpPttSettingDelegator(errorMapper);
        try {
            //audit =  KnAuditHelper.getAuditLogger("4041");
            audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
            normalizer = KnNormalizeImpl.getInstance();
            knLogger.info("KnCorpGroupMgmtService()", "Audit initialized - ", audit);
        } catch (KnNormException e) {
            knLogger.error("KnCorpGroupMgmtService()", "Normalisation Failure - ", e);
            //todo
        } catch (Exception e) {
            knLogger.fatal("KnCorpGroupMgmtService()", "Unexpected Exception while initializing Service - ",
                    new KnException("", e.getMessage(), e));
        }
    }

    @Override
    public KnStatusInfo assignPttSettingDocToMdns(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String hierarchyId, List<String> assignMdnList, String pttSettingDocId, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "assignPttSettingDocToMdns()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setHierarchyId(hierarchyId);
        reqDTO.setMdnList(assignMdnList);
        reqDTO.setPttSettingDocId(pttSettingDocId);
        reqDTO.setEventType(KnAuditConstant.PTT_SETTING_MGMT_EVENT_TYPE.assignPttSettingDocToMdns.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PTT_SETTING_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.XDM_NUM_CORP_POC_PTT_SETTING_ASSIGN_REQ);
        long latency = 0;
        try {
            if (transactionInfo != null) {
                inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
                inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            }
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

            if (!StringUtils.isEmpty(corpId) && !isObjectNull(assignMdnList) && !assignMdnList.isEmpty() && !StringUtils.isEmpty(pttSettingDocId)) {
                inputMap.put(CORPID, corpId);
                //No validation defined for pttSettingDocId
               // inputMap.put(PTT_SETTING_DOC_ID, pttSettingDocId);

                String[] mdnArray = assignMdnList.toArray(assignMdnList.toArray(new String[0]));

                normalisedMdnListForValidation(MDN_LIST, mdnArray, inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));

                //Duplicate of mdn passed to be removed
                knLogger.debug(methodName, "Duplicate check for the assignMdnList - ", KnGDPRTemplate.mdnArray(mdnArray));
                checkDuplicate(mdnArray, DUPLICATE_MDN_LIST_IDS, failureList, subErrorMapper);

            } else {
                knLogger.error(methodName, "Mandatory field (assignMdnList or corpId or pttSettingDocId)  in the request is NUll or empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add("assignMdnList or corpId or pttSettingDocId");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            //no validation enabled for hierarchyId
//            if (hierarchyId != null || !hierarchyId.isEmpty()) {
//                inputMap.put(HIERARCHY_ID, hierarchyId);
//            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                response = pttSettingDelegator.assignPttSettingDocToMdns(transactionInfo, authInfo, inContextIdInfo, corpId, hierarchyId, assignMdnList, pttSettingDocId);
                knLogger.debug(methodName, "After call to the delegator to assignPttSettingDocToMdns.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.XDM_NUM_CORP_POC_PTT_SETTING_ASSIGN_SUCCESS);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in Assigning PTTSetting to mdns :", e);
            setServiceError(e, errorMapper, subErrorMapper, response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in Assigning PTTSetting to mdns :", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while in Assigning PTTSetting to mdns :",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public ICorpResponseDTO getAllPttSettingDocIDList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String hierarchyId, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "getAllPttSettingDocIDList()";
        knLogger.info(methodName, "Entry point :", txnInfo, authInfo, headerMap, corpId);
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setHierarchyId(hierarchyId);
        reqDTO.setEventType(KnAuditConstant.PTT_SETTING_MGMT_EVENT_TYPE.getAllPttSettingDocIDList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PTT_SETTING_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");

        ICorpResponseDTO response = new KnJsonPttSettingDocIDResponse();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        Collection<KnFailure> failureList = new ArrayList<KnFailure>();
        try {
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            String clientType = null;
            String protocolVersion = null;
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            String masterListVersionId = txnInfo.getMasterListVersionId();
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            inputMap.put(CORPID, corpId);
            //no validation defined for hierarchyId
//            if (!isObjectNull(hierarchyId)) {
//                inputMap.put(HIERARCHY_ID, hierarchyId);
//            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                if (failureList == null || failureList.isEmpty()) {
                    response = pttSettingDelegator.getAllPttSettingDocIDList(txnInfo, authInfo, headerMap, corpId, hierarchyId, inContextIdInfo);
                    knLogger.debug(methodName, "After call to the delegator to getAllPttSettingDocIDList.", " Result Ontained i.e subsStatsResponse - ", response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                    setFailureListInStatus((KnStatusInfo) response, failureList);
                }

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in authenticate :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in authenticate :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) response, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured authenticate - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) response, errorMapper);

        }

        return response;
    }

    @Override
    public KnStatusInfo assignPttSettingToHierarchy(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, List<KnJsonPttSettingHierarchyList> assignPttSettingDocList, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "assignPttSettingToHierarchy()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.PTT_SETTING_MGMT_EVENT_TYPE.assignPttSettingDocToHirerachy.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PTT_SETTING_MGMT.value());

        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.XDM_NUM_CORP_POC_PTT_SETTING_ASSIGN_TO_HIERARCHY_REQ);
        long latency = 0;
        try {
            if (transactionInfo != null) {
                inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
                inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            }
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

            inputMap.put(CORPID,corpId);
            if (assignPttSettingDocList!=null && !assignPttSettingDocList.isEmpty()) {
                inputMap.put(CORPID, corpId);
                // no validation defined for HIERARCHY_ID_LIST and PttSettingDocIdList
//                List<String> hierarchyIdList = assignPttSettingDocList.stream().map(KnJsonPttSettingHierarchyList ::getHierarchyId).collect(Collectors.toList());
//                List<String> PttSettingDocIdList = assignPttSettingDocList.stream().flatMap(a -> Arrays.stream(a.getPttSettingDocList())).collect(Collectors.toList());
//                inputMap.put(HIERARCHY_ID_LIST,hierarchyIdList);
//                inputMap.put(PTT_SETTING_ID_LIST,PttSettingDocIdList);
            } else {
                knLogger.error(methodName, "Mandatory field (assignPttSettingDocList)  in the request is NUll or empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add("assignPttSettingDocList");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }

            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                response = pttSettingDelegator.assignPttSettingDocToHierarchy(transactionInfo, authInfo, inContextIdInfo, corpId, assignPttSettingDocList);
                knLogger.debug(methodName, "After call to the delegator to assignPttSettingToHierarchy.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.XDM_NUM_CORP_POC_PTT_SETTING_ASSIGN_TO_HIERARCHY_SUCCESS);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in Assigning PTTSetting to Hirerachy :", e);
            setServiceError(e, errorMapper, subErrorMapper, response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in Assigning PTTSetting to Hirerachy :", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while in Assigning PTTSetting to Hirerachy :",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }


    @Override
    public KnStatusInfo unAssignPttSettingToHierarchy(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, List<KnJsonPttSettingHierarchyList> unAssignPttSettingDocList, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "unAssignPttSettingToHierarchy()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.PTT_SETTING_MGMT_EVENT_TYPE.unAssignPttSettingToHierarchy.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PTT_SETTING_MGMT.value());

        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        //needs to change id here
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.XDM_NUM_CORP_POC_PTT_SETTING_UNASSIGN_TO_HIERARCHY_REQ);
        long latency = 0;
        try {
            if (transactionInfo != null) {
                inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
                inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            }
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

            if (unAssignPttSettingDocList!=null && !unAssignPttSettingDocList.isEmpty() ) {
                inputMap.put(CORPID, corpId);
                // no validation defined for hierarchyIdList and PttSettingDocIdList
//                List<String> hierarchyIdList = unAssignPttSettingDocList.stream().map(KnJsonPttSettingHierarchyList ::getHierarchyId).collect(Collectors.toList());
//                List<String> PttSettingDocIdList = unAssignPttSettingDocList.stream().flatMap(a -> Arrays.stream(a.getPttSettingDocList())).collect(Collectors.toList());
//                inputMap.put(HIERARCHY_ID_LIST,hierarchyIdList);
//                inputMap.put(PTT_SETTING_ID_LIST,PttSettingDocIdList);
            } else {
                knLogger.error(methodName, "Mandatory field (unAssignPttSettingDocList)  in the request is NUll or empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add("unAssignPttSettingDocList");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                response = pttSettingDelegator.unAssignPttSettingToHierarchy(transactionInfo, authInfo, inContextIdInfo, corpId, unAssignPttSettingDocList);
                knLogger.debug(methodName, "After call to the delegator to unAssignPttSettingToHierarchy.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.XDM_NUM_CORP_POC_PTT_SETTING_UNASSIGN_TO_HIERARCHY_SUCCESS);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in unAssigning PTTSetting to Hirerachy :", e);
            setServiceError(e, errorMapper, subErrorMapper, response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in unAssigning PTTSetting to Hirerachy :", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while in unAssigning PTTSetting to Hirerachy :",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }


    @Override
    public ICorpResponseDTO getPttSettingDocMdnList(KnTransactionInfo txnInfo, KnJsonGetPttSettingDocMdnListRequest pttSettingDocMdnListRequest, Map<String, String> headersMap, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo) {

        String methodName="getPttSettingDocMdnList(txnInfo, pttSettingDocMdnListRequest, headers, authInfo, inContextIdInfo )";
        knLogger.info(methodName, "Entry point");
        final String operation = "getPttSettingDocMdnList";
        ICorpResponseDTO response =new KnJsonGetPttSettingDocMdnListResponse();
        //For audit
        try{
            KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
            String corpId=pttSettingDocMdnListRequest.getCorpId();
            String pttSettingDocId=pttSettingDocMdnListRequest.getPttSettingDocId();
            String hierarchyId=pttSettingDocMdnListRequest.getHierarchy_id();
            knLogger.debug(methodName, "corpId recieved is :", corpId);
            reqDTO.setExtCorpId(corpId);
            reqDTO.setOperation(operation);
            reqDTO.setEventType(KnAuditConstant.PTT_SETTING_MGMT_EVENT_TYPE.getPttSettingDocMdnList.value());
            reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PTT_SETTING_MGMT.value());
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
            if (!isObjectNull(corpId)) {
                corpId = corpId.trim();
                inputMap.put(CORPID, corpId);
            }
            // no Validation defined for hierarchyId  and pttSettingDocId
//            if (!isObjectNull(hierarchyId)) {
//                hierarchyId = hierarchyId.trim();
//                inputMap.put(HIERARCHY_ID, hierarchyId);
//            }
//            if (!isObjectNull(pttSettingDocId)) {
//                inputMap.put(PTT_SETTING_DOC_ID, pttSettingDocId);
//            }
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
                    }
                }
            }

            knLogger.debug(methodName, "failureList  - ", failureList);
            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data. inputMap - ", inputMap);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    knLogger.debug(methodName, "Calling the delegator for getPttSettingDocMdnList");
                    response = pttSettingDelegator.getPttSettingDocMdnList(txnInfo, authInfo, corpId,hierarchyId, pttSettingDocId, inContextIdInfo);
                    knLogger.info(methodName, "After call to the delegator fro getPttSettingDocMdnList",
                            " Result Obtained PttSettingDocMdnList - ", response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                    setFailureListInStatus((KnStatusInfo) response, failureList);
                }

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in authenticate :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in authenticate :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) response, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured authenticate - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) response, errorMapper);

        }
        return response;
    }

    @Override
    public ICorpResponseDTO getPttSettingDoc(KnTransactionInfo txnInfo, KnJsonGetPttSettingDocRequest pttSettingDocRequest, Map<String, String> headersMap, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo) {

        String methodName="getPttSettingDoc(txnInfo, pttSettingDocRequest, headers, authInfo, inContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getPttSettingDoc";
        ICorpResponseDTO response =new KnJsonGetPttSettingDocResponse();
        //For audit
        try{
            KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
            String corpId=pttSettingDocRequest.getCorpId();
            String pttSettingDocId=pttSettingDocRequest.getPttSettingDocId();
            knLogger.debug(methodName, "corpId recieved is :", corpId);
            reqDTO.setExtCorpId(corpId);
            reqDTO.setOperation(operation);
            reqDTO.setEventType(KnAuditConstant.PTT_SETTING_MGMT_EVENT_TYPE.getPttSettingDoc.value());
            reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PTT_SETTING_MGMT.value());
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
            if (!isObjectNull(corpId)) {
                corpId = corpId.trim();
                inputMap.put(CORPID, corpId);
            }
            //no validation defined for pttSettingDocId
//            if (!isObjectNull(pttSettingDocId)) {
//                inputMap.put(PTT_SETTING_DOC_ID, pttSettingDocId);
//            }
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
                    }
                }
            }

            knLogger.debug(methodName, "failureList  - ", failureList);
            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data. inputMap - ", inputMap);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    knLogger.debug(methodName, "Calling the delegator for getPttSettingDoc");
                    response = pttSettingDelegator.getPttSettingDocList(txnInfo, authInfo, corpId, pttSettingDocId, inContextIdInfo);
                    knLogger.info(methodName, "After call to the delegator fro getPttSettingDoc",
                            " Result Obtained getPttSettingDoc - ", response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                    setFailureListInStatus((KnStatusInfo) response, failureList);
                }

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in authenticate :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in authenticate :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) response, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured authenticate - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) response, errorMapper);

        }
        return response;
    }


    @Override
    public KnStatusInfo setDefaultPttSettingDoc(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String hierarchyId, String pttSettingDocId, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "setDefaultPttSettingDoc()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setHierarchyId(hierarchyId);
        reqDTO.setPttSettingDocId(pttSettingDocId);
        reqDTO.setEventType(KnAuditConstant.PTT_SETTING_MGMT_EVENT_TYPE.setDefaultPttSettingDoc.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PTT_SETTING_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.XDM_NUM_CORP_POC_SET_DEFAULT_PTT_SETTING_REQ);
        long latency = 0;
        try {
            if (transactionInfo != null) {
                inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
                inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            }
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

            if (!isObjectNull(corpId)) {
                corpId = corpId.trim();
                inputMap.put(CORPID, corpId);
            }
            // no validation defined for hierarchyId
//            if (hierarchyId != null || !hierarchyId.isEmpty()) {
//                inputMap.put(HIERARCHY_ID, hierarchyId);
//            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                response = pttSettingDelegator.setDefaultPttSettingDoc(transactionInfo, authInfo, inContextIdInfo, corpId, hierarchyId, pttSettingDocId);
                knLogger.debug(methodName, "After call to the delegator to setDefaultPttSettingDoc.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.XDM_NUM_CORP_POC_SET_DEFAULT_PTT_SETTING_SUCCESS);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in setting default PTTSettingDoc to corp :", e);
            setServiceError(e, errorMapper, subErrorMapper, response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in setting default PTTSettingDoc to corp :", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while in setting default PTTSettingDoc to corp :",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }


    @Override
    public KnStatusInfo unAssignPttSettingDocToMdns(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String hierarchyId, List<String> unAssignMdnList, String pttSettingDocId, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "unAssignPttSettingDocToMdns()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        // Creating instance of req dto and setting
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setHierarchyId(hierarchyId);
        reqDTO.setMdnList(unAssignMdnList);
        reqDTO.setPttSettingDocId(pttSettingDocId);
        reqDTO.setEventType(KnAuditConstant.PTT_SETTING_MGMT_EVENT_TYPE.unAssignPttSettingDocToMdns.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PTT_SETTING_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.XDM_NUM_CORP_POC_PTT_SETTING_UNASSIGN_REQ);
        long latency = 0;
        try {
            if (transactionInfo != null) {
                inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
                inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            }
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

            if (!StringUtils.isEmpty(corpId) && !isObjectNull(unAssignMdnList) &&!unAssignMdnList.isEmpty() && !StringUtils.isEmpty(pttSettingDocId)) {
                inputMap.put(CORPID, corpId);
                // no validation defined for pttSettingDocId
//                inputMap.put(PTT_SETTING_DOC_ID, pttSettingDocId);
                String[] mdnArray = unAssignMdnList.toArray(new String[0]);

                normalisedMdnListForValidation(MDN_LIST, mdnArray, inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));

                //Duplicate of mdn passed to be removed
                knLogger.debug(methodName, "Duplicate check for the unAssignMdnList - ", KnGDPRTemplate.mdnArray(mdnArray));
                checkDuplicate(mdnArray, DUPLICATE_MDN_LIST_IDS, failureList, subErrorMapper);

            } else {
                knLogger.error(methodName, "Mandatory field (unAssignMdnList or corpId or pttSettingDocId)  in the request is NUll or empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add("unAssignMdnList or corpId or pttSettingDocId");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            // no validation defined for hierarchyId
//            if (hierarchyId != null || !hierarchyId.isEmpty()) {
//                inputMap.put(HIERARCHY_ID, hierarchyId);
//            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                response = pttSettingDelegator.unAssignPttSettingDocToMdns(transactionInfo, authInfo, inContextIdInfo, corpId, hierarchyId, unAssignMdnList, pttSettingDocId);
                knLogger.debug(methodName, "After call to the delegator to unAssignPttSettingDocToMdns.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.XDM_NUM_CORP_POC_PTT_SETTING_UNASSIGN_SUCCESS);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in unAssigning PTTSetting to mdns :", e);
            setServiceError(e, errorMapper, subErrorMapper, response, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in unAssigning PTTSetting to mdns :", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while in unAssigning PTTSetting to mdns :",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }
}
