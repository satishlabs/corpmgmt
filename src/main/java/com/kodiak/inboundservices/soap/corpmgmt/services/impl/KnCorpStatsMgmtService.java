/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnClientInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpStatsMgmtXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorporateFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceStatsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSubsStatsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpStatsMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.resources.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsongetGroupStatsResponse;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;

import java.util.*;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setServiceError;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.VIDEORECORDING;

public class KnCorpStatsMgmtService implements ICorpStatsMgmtService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpStatsMgmtService.class);
    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnAuditWriter audit;
    private KnCorpStatsMgmtXDMDelegator statsMgmtXDMDelegator;

    public KnCorpStatsMgmtService() {
    }

    public KnCorpStatsMgmtService(String validationConfigFile, String errorMapperConfigFile, String subErrorMapperConfigFile,
                                  String custErrorConfigFile, String businessErrorConfigFile) {
        this.validator = KnCorpValidator.getInstance(validationConfigFile);
        this.errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        this.subErrorMapper = KnCorpServiceSubError.getInstance(subErrorMapperConfigFile, businessErrorConfigFile);
        statsMgmtXDMDelegator = new KnCorpStatsMgmtXDMDelegator(errorMapper);
        audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
        knLogger.debug("KnCorpStatsMgmtService()", "Audit initialized - ", audit);
    }

    @Override
    public KnJsonSubsStatsResponse getSubscriberStatsForCorp(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "getSubscriberStatsForCorp()";
        knLogger.info(methodName, "Entry point :", txnInfo, authInfo, headerMap, corpId);
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);

        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_SUBSCRIBER_STATS_REQ);

        KnJsonSubsStatsResponse subsStatsResponse = new KnJsonSubsStatsResponse();
        Map<String, Object> inputMap = new HashMap<String, Object>();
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
                    }
                }
            }
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                subsStatsResponse = statsMgmtXDMDelegator.getSubscriberStatsForCorp(txnInfo, authInfo, headerMap
                        , corpId, inContextIdInfo, hierarchyInterfaceType);

                knLogger.debug(methodName, "After call to the delegator to getSubscriberStatsForCorp.",
                        " Result Ontained i.e subsStatsResponse - ", subsStatsResponse);

                setServiceError(subErrorMapper, subsStatsResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscriberStatsForCorp :", e);
                setServiceError(e, errorMapper, subErrorMapper, subsStatsResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", subsStatsResponse);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscriberStatsForCorp :", e);
                setServiceError(e.getErrorCode(), subsStatsResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while retrieving device list - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) subsStatsResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) subsStatsResponse).getCode().equals(SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS,
                        "", "", latency);
            } else {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_SUBSCRIBER_STATS_REQ_SUCCESS);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE,
                        "", ((KnStatusInfo) subsStatsResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit");
        }

        return subsStatsResponse;
    }

    //Nikhil
    @Override
    public KnJsonDeviceStatsResponse getDeviceStatsForCorp(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId) {
        final String methodName = "getDeviceStatsForCorp()";
        knLogger.info(methodName, "Entry point :", txnInfo, authInfo, headerMap, corpId);
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        reqDTO.setEventId(KnAuditConstant.DYNAMIC_DEVICE_TYPE.GET_DYNAMIC_DEVICE_TYPE.getEventType());
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.getMasterList.value());
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_DEVICE_STATS_REQ);

        KnJsonDeviceStatsResponse devStatsResponse = new KnJsonDeviceStatsResponse();
        Map<String, Object> inputMap = new HashMap<String, Object>();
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

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                devStatsResponse = statsMgmtXDMDelegator.getDeviceStatsForCorp(txnInfo, authInfo, headerMap
                        , corpId);

                knLogger.debug(methodName, "After call to the delegator to getDeviceStatsForCorp.",
                        " Result Ontained i.e devStatsResponse - ", devStatsResponse);

                setServiceError(subErrorMapper, devStatsResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getDeviceStatsForCorp :", e);
                setServiceError(e, errorMapper, subErrorMapper, devStatsResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", devStatsResponse);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getDeviceStatsForCorp :", e);
                setServiceError(e.getErrorCode(), devStatsResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while retrieving device list - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) devStatsResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) devStatsResponse).getCode().equals(SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS,
                        "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_DEVICE_STATS_REQ_SUCCESS);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE,
                        "", ((KnStatusInfo) devStatsResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit");
        }

        return devStatsResponse;
    }

    //raghuveer
    @Override
    public KnJsongetGroupStatsResponse getGroupStats(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String CorpId, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE corpRest) throws KnDAOException {
        final String methodName = "getGroupStats(KnTransactionInfo, KnAuthInfo,headersMap, String, KnInContextIdInfo, String, String)";
        knLogger.info(methodName, "extCorp Id :" + CorpId);
        final String operation = "getGroupStats";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setExtCorpId(CorpId);
        reqDTO.setEventType(KnAuditConstant.DYNAMIC_SHARED_CORP_TRUST_MATRIX.GET_GROUP_STATS.getEventType());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_GROUP_STATS_REQ);
        KnJsongetGroupStatsResponse knJsongetGroupStatsResponse = new KnJsongetGroupStatsResponse();
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
        knLogger.debug(methodName, "Corp Id passed is  - ", CorpId);
        inputMap.put(CORPID, CorpId);

        //setting custom parameters for validation if it is not null
        String masterListVersionId = transactionInfo.getMasterListVersionId();
        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
        if (!isObjectNull(masterListVersionId)) {
            inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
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

        knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
        try {
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            knLogger.debug(methodName, "Before call to the delegator to Group Stats.");
            knJsongetGroupStatsResponse = statsMgmtXDMDelegator.getGroupStats(transactionInfo, authInfo, headersMap, CorpId,
                    inContextIdInfo, hierarchyInterfaceType, corpRest);
            knLogger.debug(methodName, "After call to the delegator to Group Stats.",
                    " Result Obtained i.e statusInfo - ", knJsongetGroupStatsResponse);
            setServiceError(subErrorMapper, knJsongetGroupStatsResponse);
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in Group Stats :", e);
            setServiceError(e, errorMapper, subErrorMapper, knJsongetGroupStatsResponse, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while Group Stats - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, knJsongetGroupStatsResponse, errorMapper);
        } finally {
            if ((knJsongetGroupStatsResponse).getCode().equals(SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_GROUP_STATS_REQ_SUCCESS);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", (knJsongetGroupStatsResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return knJsongetGroupStatsResponse;
    }

    @Override
    public KnJsonCorporateFSResponse getCorporateFS(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String CorpId, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE corpRest) {
        final String methodName = "getCorporateFS(KnTransactionInfo, KnAuthInfo,headersMap, String, KnInContextIdInfo, String)";
        knLogger.info(methodName, "extCorp Id :" + CorpId);
        final String operation = "getGroupStats";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(CorpId);
        reqDTO.setEventType(KnAuditConstant.DYNAMIC_GROUP_EVENT_TYPE.GET_CORPORATE_FS.getEventType());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_CORPORATE_FS_REQ);
        KnJsonCorporateFSResponse knJsongetGroupStatsResponse = new KnJsonCorporateFSResponse();
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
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
        knLogger.debug(methodName, "Corp Id passed is  - ", CorpId);
        inputMap.put(CORPID, CorpId);

        //setting custom parameters for validation if it is not null
        String masterListVersionId = transactionInfo.getMasterListVersionId();
        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
        if (!isObjectNull(masterListVersionId)) {
            inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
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

        knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
        try {
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            knLogger.debug(methodName, "Before call to the delegator to Group Stats.");
            knJsongetGroupStatsResponse = statsMgmtXDMDelegator.getCorporateFS(transactionInfo, authInfo, headersMap, CorpId,
                    inContextIdInfo, hierarchyInterfaceType, corpRest);
            knLogger.debug(methodName, "After call to the delegator to Group Stats.",
                    " Result Obtained i.e statusInfo - ", knJsongetGroupStatsResponse);
            setServiceError(subErrorMapper, knJsongetGroupStatsResponse);
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in Group Stats :", e);
            setServiceError(e, errorMapper, subErrorMapper, knJsongetGroupStatsResponse, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getCorporateFS - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, knJsongetGroupStatsResponse, errorMapper);
        } finally {
            if ((knJsongetGroupStatsResponse).getCode().equals(SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_CORPORATE_FS_REQ_SUCCESS);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", (knJsongetGroupStatsResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return knJsongetGroupStatsResponse;
    }

    @Override
    public KnStatusInfo updateCorporateFS(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String corpId, KnInContextIdInfo inContextIdInfo, KnJsonCorporateFS corporateFS, KnConstants.INTERFACE_TYPE corpRest) {
        final String methodName = "updateCorporateFS()";
        knLogger.info(methodName, "Entry point");
        final String operation = "updateCorporateFS";
        // Creating instance of req dto and setting inContextId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperation(operation);
        reqDTO.setEventType(KnAuditConstant.DYNAMIC_CORPORATE_FS_TYPE.UPDATE_DYNAMIC_CORPORATE_FS_TYPE.getEventType());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_UPDATE_CORPORATE_FS_REQ);
        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();

        try {

            //if the corporate SOAP services are installed then fetch the hierarchy flag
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
            knLogger.debug(methodName, "corporateFS  - ", corporateFS);
            String pttRecording = null;
            if (null != corporateFS.getPttRecording()) {
                pttRecording = corporateFS.getPttRecording();
                inputMap.put(PTTRECORDING, pttRecording);
            }
            String dataRecording = null;
            if (null != corporateFS.getDataRecording()) {
                dataRecording = corporateFS.getDataRecording();
                inputMap.put(DATARECORDING, dataRecording);
            }
            String videoRecording = null;
            if (null != corporateFS.getVideoRecording()) {
                videoRecording = corporateFS.getVideoRecording();
                inputMap.put(VIDEORECORDING, videoRecording);
            }
            if (null != corporateFS.getSelfDnDPrivilege()) {
                inputMap.put(SELF_DND_PRIVILEGE, corporateFS.getSelfDnDPrivilege());
            }
            if (null != corporateFS.getLargeAgencyDispatch()) {
                inputMap.put(LARGE_AGENCY_DISPATCH, corporateFS.getLargeAgencyDispatch());
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                if (failureList.isEmpty()) {
                    knLogger.debug(methodName, "Before call to the delegator.");
                    resp = statsMgmtXDMDelegator.updateCorporateFS(txnInfo, authInfo, corpId, corporateFS, inContextIdInfo, hierarchyInterfaceType);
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

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, errorMapper);

        } finally {
            if (resp.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_UPDATE_CORPORATE_FS_REQ_SUCCESS);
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

    @Override
    public KnStatusInfo setCATAccessPermission(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String extCorpId, KnInContextIdInfo knInContextIdInfo, String catAccessPermSet, String catAccessPermUpdateTS, KnConstants.INTERFACE_TYPE interfaceType) {

        final String methodName = "setCATAccessPermission()";
        knLogger.info(methodName, "Entry point setCATAccessPermission", extCorpId, catAccessPermSet, catAccessPermUpdateTS);
        final String operation = "setCATAccessPermission";
        // Creating instance of req dto and setting inContextId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setExtCorpId(extCorpId);
        reqDTO.setOperation(operation);
        reqDTO.setEventType(KnAuditConstant.DYNAMIC_UPDATE_CAT_PERMISSION_SET.DYNAMIC_UPDATE_CAT_PERMISSION_SET.getEventType());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = KnMicroServiceUtil.getCurrentTimeInMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_UPDATE_CAT_ACCESS_PERMISSION_REQ);
        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {

            //if the corporate SOAP services are installed then fetch the hierarchy flag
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
            knLogger.debug(methodName, "extCorpId  passed is  - ", extCorpId);
            inputMap.put(EXT_CORPID, extCorpId);

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", knInContextIdInfo);
            if (!isObjectNull(knInContextIdInfo)) {
                String idType = knInContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = knInContextIdInfo.getInContextIdList();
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
            if (!isNullOrEmpty(catAccessPermSet)) {
                inputMap.put(CAT_ACCESS_PERM_SET, catAccessPermSet);
            }

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator.");
                resp = statsMgmtXDMDelegator.setCATAccessPermission(txnInfo, authInfo, extCorpId, knInContextIdInfo, catAccessPermSet, catAccessPermUpdateTS, interfaceType);
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e groupList - ", resp);
                setServiceError(subErrorMapper, resp);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured :", e);
                setServiceError(e, errorMapper, subErrorMapper, resp, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, errorMapper);
        } finally {
            if (resp.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_UPDATE_CAT_ACCESS_PERMISSION_REQ_SUCCESS);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point" , resp);
        }
        return resp;
    }
}
