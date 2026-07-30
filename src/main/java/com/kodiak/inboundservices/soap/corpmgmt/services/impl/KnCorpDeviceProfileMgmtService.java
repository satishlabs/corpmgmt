/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.TRANSACTION_ID;

import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.resources.*;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDeviceMgmtXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetDeviceListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpDeviceProfileMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnCorpActivationService;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnDeviceManagementService;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.common.exception.KnException;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
@Service
public class KnCorpDeviceProfileMgmtService implements ICorpDeviceProfileMgmtService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpDeviceProfileMgmtService.class);

    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnAuditWriter audit;
    private KnCorpDeviceMgmtXDMDelegator deviceMgmtXDMDelegator;
    @Autowired
    private KnDeviceManagementService deviceManagementService;

    public KnCorpDeviceProfileMgmtService() {
    }

    public KnCorpDeviceProfileMgmtService(String validationConfigFile, String errorMapperConfigFile, String subErrorMapperConfigFile,
                                          String custErrorConfigFile, String businessErrorConfigFile) {
        this.validator = KnCorpValidator.getInstance(validationConfigFile);
        this.errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        this.subErrorMapper = KnCorpServiceSubError.getInstance(subErrorMapperConfigFile, businessErrorConfigFile);
        deviceMgmtXDMDelegator = new KnCorpDeviceMgmtXDMDelegator(errorMapper);
        audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
        knLogger.debug("KnCorpDeviceProfileMgmtService()", "Audit initialized - ", audit);
    }

    @Override
    public KnJsonGetDeviceListResponse getDeviceList(KnTransactionInfo txnInfo,
                                                     KnAuthInfo authInfo, Map<String, String> headerMap,
                                                     String corpId, String filterType, String nextToken, String fetchSize) {
        final String methodName = "getDeviceListService()";
        knLogger.info(methodName, "Entry point :", txnInfo, authInfo, headerMap, corpId, filterType, nextToken, fetchSize);
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getDeviceList.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_DEVICE_LIST_REQ);
        KnJsonGetDeviceListResponse deveiceListResponse = new KnJsonGetDeviceListResponse();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        //KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_REMOVE_CONTS_FOR_SUBSCR_REQ);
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
            if (isObjectNull(filterType )) {
                filterType = FILTER_TYPE_ALL_DEVICES;
            }
            inputMap.put(FILTER_TYPE, filterType);

            if (isObjectNull(nextToken)) {
                nextToken = DEFAULT_NEXT_TOKEN;
            }
            inputMap.put(NEXT_TOKEN, nextToken);

            if (isObjectNull(fetchSize)) {
                fetchSize = DEFAULT_FETCH_SIZE;
            }
                inputMap.put(FETCH_SIZE1000, fetchSize);

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                Integer filterTypeI = Integer.parseInt(filterType);
                Integer nextTokenI = null;
                Integer fetchSizeI = null;
                Integer sortTypeI = null;
                if (filterTypeI != 0) {
                    nextTokenI = Integer.valueOf(nextToken);
                    fetchSizeI = Integer.valueOf(fetchSize);
                }
                deveiceListResponse = deviceMgmtXDMDelegator.getDeviceList(txnInfo, authInfo, headerMap
                        , corpId, filterTypeI, nextTokenI, fetchSizeI);

                knLogger.debug(methodName, "After call to the delegator to getMasterList.",
                        " Result Ontained i.e contactList - ", deveiceListResponse);

                setServiceError(subErrorMapper, deveiceListResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in removeSubscribersContacts :", e);
                setServiceError(e, errorMapper, subErrorMapper, deveiceListResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", deveiceListResponse);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in removeSubscribersContacts :", e);
                setServiceError(e.getErrorCode(), deveiceListResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while retrieving device list - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) deveiceListResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) deveiceListResponse).getCode().equals(SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_DEVICE_LIST_REQ_SUCCESS);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS,
                        "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE,
                        "", ((KnStatusInfo) deveiceListResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit");
        }

        return deveiceListResponse;
    }

    public KnJsonDeviceInfoResponse getDeviceDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String corpId, KnInContextIdInfo inContextIdInfo, String deviceId, KnConstants.INTERFACE_TYPE corpRest) {
        final String methodName = "getDeviceDetails(KnTransactionInfo, KnAuthInfo,headersMap, String, KnInContextIdInfo, String, String)";
        knLogger.info(methodName, "Corp Id :" + corpId + "deviceId :" + deviceId);
        final String operation = "getDeviceDetails";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setDeviceId(deviceId);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getDeviceInfoDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_DEVICE_DETAILS_REQ);
        KnJsonDeviceInfoResponse knGetDeviceInfoResponse = new KnJsonDeviceInfoResponse();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }

            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);

//            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
//            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);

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
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator to getSubClientSettings.");
                if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) && KnDbManager.isDbAccessible() && KnConstants.INTERFACE_TYPE.CORP_REST == corpRest) {
                    //TTRO path

                    knLogger.info(methodName, "Calling TTRO Service to get Subscriber Details");
                    try {
                        deviceManagementService = ApplicationContextProvider.getApplicationContext().getBean(KnDeviceManagementService.class);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to get KnCorpSubsMgmtTTROService bean", e);
                    }
                   knGetDeviceInfoResponse = deviceManagementService.getDeviceDetails(corpId, deviceId);
                }
                else {
                    knGetDeviceInfoResponse = deviceMgmtXDMDelegator.getDeviceDetails(transactionInfo, authInfo, corpId, inContextIdInfo,
                            deviceId, hierarchyInterfaceType, corpRest);
                    knLogger.info(methodName, "After call to the delegator to knGetDeviceInfoResponse.", " Result Obtained i.e statusInfo - ", knGetDeviceInfoResponse);
                    setServiceError(subErrorMapper, knGetDeviceInfoResponse);
                    latency = KnCorpServiceCommonUtil.getLatency(requestTime);
                }
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubClientSettings :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) knGetDeviceInfoResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", knGetDeviceInfoResponse);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubClientSettings :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) knGetDeviceInfoResponse, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubClientSettings - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) knGetDeviceInfoResponse, errorMapper);
        } finally {
            if (((KnStatusInfo) knGetDeviceInfoResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_GET_DEVICE_DETAILS_SUCCESS);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) knGetDeviceInfoResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return knGetDeviceInfoResponse;
    }
}
