/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnPamSubsManagementService.java
 * Subsystem:  PoC
 * <p/>
 * Name                     Date         Release
 * -------------------- ------------ -------------------------------------
 * Shaik Mahaaboob Basha     Sep 30, 2014      7.10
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

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.CORPID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.DUPLICATES_ACCROSS_MDNS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.DUPLICATE_MARKLIST_MEMBERS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.DUPLICATE_UNMARKLIST_MEMBERS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.EMPTY_REQUEST_PARAMS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.EXT_ID_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.ID_LIST_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.ID_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.MARKLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.MASTERLIST_VERSIONID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.MISSING_INCONTEXT_IN_IDLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.UNMARKLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.checkDupilcateBetweenList;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.checkDuplicate;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.checkIncontextIdPresentInIdList;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.formInputValidationErrorStatusInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.formSubErrorForIds;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.isNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.normalisedMdnListForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.prepareIdDetailsList;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.setExternalIdListIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.setExternalInContextIdIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.setFailureListInStatus;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.setInContextIdListIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.setServiceError;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundUtility.trim;
import static com.kodiak.common.resources.KnConstants.ACTION_GET_BILLINGNUMBERS;
import static com.kodiak.common.resources.KnConstants.CLIENT_TYPE_PAM_SUBS_WCSR;

import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCustomData;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCustomInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnDetails;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnFailure;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnLicensePacksProfResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnFeatureBit;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnFeatureBitInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnLicenSubsProfile;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnLicensePackProfile;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnLicensePacksList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnLicenseSubsList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnListOfMdns;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnLicenseSubsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnServiceErrorCode;
import com.kodiak.common.commdto.common.KnIdDetailsListDTO;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.common.commdto.common.KnXDMLicensePackDTO;
import com.kodiak.common.commdto.common.KnXDMLicenseSubsDTO;
import com.kodiak.common.commdto.request.KnXDMCorpInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMLicenseSubsListReqDTO;
import com.kodiak.common.commdto.response.KnXDMCorpLicensePackListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpLicenseSubListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;

public class KnPamSubsManagementService implements Serializable, Cloneable {
    private static final long serialVersionUID = -4985148154918736615L;
    private static final KnLogger knLogger = KnLogger.getLogger(KnPamSubsManagementService.class);
    private KnCorpValidator validator;
    private KnNormalizeImpl normalizer;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private static final String PAM_SUBS_AUDIT_ID = "4041";
    private KnAuditWriter audit;
    //private KnAuditHelper audit = KnAuditHelper.getAuditLogger(PAM_SUBS_AUDIT_ID);
    private static final String AUDIT_FAILURE_MSG = "Operation Failed for -";
    private static final String AUDIT_REQUEST_MSG = "Request received for -";
    private static final String AUDIT_SUCCESS_MSG = "Operation Successful for -";
    private static final String INBOUND_VALIDATION_EXCEPTION = "KnCorpValidationException occurred :";
    private static final String INBOUND_EXCEPTION = "KnCorpDelegationException occurred :";
    private static final String INTERNAL_EXCEPTION = "Unexpected Exception occurred  :";
    private static final String XDM_RESP_FAILURE = "Processing Failure response from XDM Server";
    private static final String XDM_RESP_PROCESSING = "Processing response from XDM Server";
    private static final String INTERNAL_SERVER_ERROR = "Internal Server Error";
    private static final String IN_COMPATIBLE_OBJECT_FAILURE_MSG = "Incompatible Response object from XDM Server - ";
    private static final String PAYLOAD_FAILURE_MSG = "Resp Payload is null - ";
    private static final String XDM_RECEIVED_MSG = "Received XDM Server Success response";
    private static final String XDM_FAILURE_MSG = "Unexpected Response / Request Timeout while recieving response from XDM Server";
    private static final String REQ_TIMEOUT_MSG = "Request Timeout";
    private static final String INPUT_MAP_FOR_VALIDATION = "Input Map passed for validation is  -";
    private static final String FAILURE_LIST = "failureList  - ";
    private static final String MSG_FWK_RESPONSE = "failureList  - ";
    KnQueuInfo xdmCORPQueueInfo = null;

    public KnPamSubsManagementService(String validationConfigFile, String errorMapperConfigFile, String subErrorConfigFile,
                                      String custErrorConfigFile, String businessErrorConfigFile) {
        final String methodName = "construtor";
        knLogger.entry(methodName, validationConfigFile, errorMapperConfigFile, subErrorConfigFile,
                custErrorConfigFile, businessErrorConfigFile);
        xdmCORPQueueInfo = KnMicroServiceUtil.getRmqQDetails(KnXDMConfigLoader.getXDM_CORP_1_QUEUE_INFO()).getQueueInfo().get(0);
        KnGeneralUtil.init(xdmCORPQueueInfo.getBinding_key(), KnXDMConfigLoader.getBrokerDetails());
        validator = KnCorpValidator.getInstance(validationConfigFile);
        errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        subErrorMapper = KnCorpServiceSubError.getInstance(subErrorConfigFile, businessErrorConfigFile);
        knLogger.exit(methodName, "validator,Error mapper, and sub error mapper initialized");
        audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
        try {
            normalizer = KnNormalizeImpl.getInstance();
            knLogger.info(methodName, "Initializing normalizer");
        } catch (KnNormException e) {
            knLogger.fatal(methodName, "Normalisation Failure - ", e);
        } catch (Exception e) {
            knLogger.fatal(methodName, "Unexpected Exception while initializing Service - ",
                    new KnException("", e.getMessage(), e));
        }

    }


    public KnLicenseSubsResponse getLicenseSubs(KnTransactionInfo txnInfo, KnAuthInfo authHeader, Map<String, String> headerMap, String billingNumber,
                                                String corpId, KnJsonInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {
        final String methodName = "getLicenseSubs(KnTransactionInfo, KnAuhHeader, String, KnInContextIdInfo)";
        final String operation = "getLicenseSubs";
        // Creating instance of req dto and setting corpId, billingNumber
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setBillingNumber(billingNumber);
        reqDTO.setEventType(KnAuditConstant.PAMSUBS_MGMT_EVENT_TYPE.getLicenseSubs.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PAM_SUBS_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        KnLicenseSubsResponse response = new KnLicenseSubsResponse();
        Collection<KnFailure> failureList = new ArrayList<KnFailure>();

        Map<String, Object> inputMap = new HashMap<String, Object>();
        //pam account Id
        String txnId = null, appid = null, pamAccEtag = null, masterListVersionId = null, authType = null, protocolVersion = null;
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.PAM_SUBS_MGMT_WEB_SERVICE);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            billingNumber = trim(billingNumber);
            txnId = trim(txnInfo.getTxnId());
            appid = trim(txnInfo.getAppId());
            pamAccEtag = trim(txnInfo.getVersionId());
            masterListVersionId = txnInfo.getMasterListVersionId();
            if (!isNull(authHeader)) {
                authType = trim(authHeader.getClientInfo().getClientType());
                protocolVersion = trim(authHeader.getClientInfo().getProtocolVersion());
            }
            //updating request statistics
            KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_PSEUDO_NUMBS_OF_PAM_ACCT_REQ_RCVD);
            //auditing the request
            auditRequest(txnId, reqDTO, operation, corpId, billingNumber);
            //Mandatory Parameters to be validated
            inputMap.put(KnInboundConstants.APPLICATION_ID, appid);
            inputMap.put(KnInboundConstants.TRANSACTION_ID, txnId);
            inputMap.put(KnInboundConstants.CLIENT_TYPE, authType);
            inputMap.put(KnInboundConstants.PROTOCOL_VERSION, protocolVersion);
            inputMap.put(KnInboundConstants.BILLING_NUMBER, billingNumber);
            if (!isNull(pamAccEtag)) {
                inputMap.put(KnInboundConstants.VERSION_ID, pamAccEtag);
            }
            if (!isNull(corpId)) {
                inputMap.put(CORPID, trim(corpId));
            }
            //setting custom parameters for validation if it is not null
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnJsonStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isNull(inContextIdList)) && (!isNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }


            knLogger.debug(methodName, "Before validating data. inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
            validator.validate(inputMap);
            if (!failureList.isEmpty()) {
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            } else {
                //populating XDMRequest DTO
                KnXDMLicenseSubsListReqDTO xdmRequest = new KnXDMLicenseSubsListReqDTO();
                xdmRequest.setClientType(Integer.parseInt(authType));
                xdmRequest.setBillingNumber(billingNumber);
                xdmRequest.setHierarchyType(hierarchyInterfaceType);
                if (!isNull(pamAccEtag)) {
                    xdmRequest.setEtag(Long.valueOf(pamAccEtag));
                }


                if (CLIENT_TYPE_PAM_SUBS_WCSR != Integer.parseInt(authType)) {
                    xdmRequest.setCorpId(Integer.valueOf(trim(corpId)));
                }
                xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_LICENSE_SUBS));
                //setting custom parameters in the Map
                Map<String, Object> customParamMap = new HashMap<String, Object>();
                customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
                if (inContextIdInfo != null) {
                    customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
                    KnJsonStringArray idStrArrList = inContextIdInfo.getInContextIdList();
                    if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                        Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                        customParamMap.put(KnConstants.IDLIST, idListCollection);
                    }
                }
                xdmRequest.setCustomParamMap(customParamMap);
                KnMessage respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
                knLogger.debug(methodName, MSG_FWK_RESPONSE, respMsg);
                //processing for the response payload
                //1. check for status - failure / success - boolean
                //2. either process for success or failure based on status
                int status = respMsg.getRespStatus().value();
                if (KnMessageConstants.RESULT_STATUS.SUCCESS.value() != status) {
                    knLogger.error(methodName, XDM_FAILURE_MSG);
                    if (KnMessageConstants.RESULT_STATUS.INPROGRESS.value() == status) {
                        throw new KnCorpDelegationException(KnInboundConstants.ERROR_CODE_REQUEST_TIMED_OUT, REQ_TIMEOUT_MSG);
                    } else {
                        throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
                    }
                }

                knLogger.info(methodName, XDM_RECEIVED_MSG);
                Object obj = respMsg.getPayLoad();
                if (isNull(obj) || !(obj instanceof KnXDMCorpLicenseSubListRespDTO)) {
                    if (isNull(obj)) {
                        knLogger.error(methodName, PAYLOAD_FAILURE_MSG, obj);
                    } else {
                        knLogger.error(methodName, IN_COMPATIBLE_OBJECT_FAILURE_MSG, obj.getClass());
                    }
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
                }
                KnXDMCorpLicenseSubListRespDTO xdmResp = (KnXDMCorpLicenseSubListRespDTO) obj;
                knLogger.info(methodName, XDM_RESP_PROCESSING, xdmResp);

                int xdmStatus = xdmResp.getResponseStatus();
                populateFailureDetails(response, xdmResp);
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    //populateXdmResp(response, xdmResp);
                    Collection<KnXDMLicenseSubsDTO> xdmLicenseSubsDTOs = xdmResp.getLicenseSubsProfileList();
                    if (xdmLicenseSubsDTOs != null) {
                        KnLicenseSubsList licenseSubsList = new KnLicenseSubsList();
                        KnLicenSubsProfile[] licenseSubsProfilesArray = new KnLicenSubsProfile[xdmLicenseSubsDTOs.size()];
                        int i = 0;
                        for (KnXDMLicenseSubsDTO xdmLicenseSubsDTO : xdmLicenseSubsDTOs) {
                            KnLicenSubsProfile licenseSubsProfile = new KnLicenSubsProfile();
                            licenseSubsProfile.setMdn(xdmLicenseSubsDTO.getMdn());
                            licenseSubsProfile.setName(xdmLicenseSubsDTO.getName());
                            licenseSubsProfile.setServiceAuthStatus(String.valueOf(xdmLicenseSubsDTO.getServiceAuthStatus()));
                            licenseSubsProfile.setMarkStatus(String.valueOf(xdmLicenseSubsDTO.getMarkStatus()));
                            licenseSubsProfile.setUserID(xdmLicenseSubsDTO.getTpUser());
                            licenseSubsProfile.setVendorID(xdmLicenseSubsDTO.getTpAccount());
                            licenseSubsProfile.setSubscriptionType(convertToSubsTyppe(xdmLicenseSubsDTO.getPublicSubsType(), xdmLicenseSubsDTO.getCorpSubsType()));
                            licenseSubsProfilesArray[i++] = licenseSubsProfile;
                        }
                        licenseSubsList.setLicenSubsProfile(licenseSubsProfilesArray);
                        response.setSubsList(licenseSubsList);
                    }
                    latency = KnCorpServiceCommonUtil.getLatency(requestTime);
                    auditSuccess(txnId, reqDTO, operation, corpId, billingNumber, latency);
                    KnStatisticsManagerImpl.getInstance().increment(KnOMConstants
                            .WPT_POC_NUM_GET_PSEUDO_NUMBS_OF_PAM_ACCT_REQ_SUCC);
                }
                txnInfo.setVersionId(xdmResp.getEtag());
                setServiceError(subErrorMapper, response);
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnInboundConstants.ERROR_CODE_REQUEST_TIMED_OUT, REQ_TIMEOUT_MSG);
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
            }
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, INBOUND_VALIDATION_EXCEPTION, e);
            setServiceError(e, errorMapper, subErrorMapper, response, failureList);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, INBOUND_EXCEPTION, e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, INTERNAL_EXCEPTION,
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (!KnInboundConstants.SUCCESS.equals(response.getCode())) {
                knLogger.error(methodName, XDM_RESP_FAILURE);

                auditFailure(txnId, reqDTO, operation, corpId, response.getCode(), billingNumber, latency);
            }
        }
        knLogger.exit(methodName, response);
        return response;

    }

    public KnStatusInfo markUnmarkSubsDeletion(KnTransactionInfo txnInfo, KnAuthInfo authHeader, Map<String, String> headerMap, String corpId,
                                               String billingNumber,
                                               KnJsonInContextIdInfo inContextIdInfo, KnListOfMdns markList,
                                               KnListOfMdns unMarkList) throws KnCorpDelegationException {

        final String methodName = "markUnmarkSubsDeletion(KnTransactionInfo, KnAuhHeader, String, KnInContextIdInfo)";
        final String operation = "markUnmarkSubsDeletion";
        // Creating instance of req dto and setting corpId, billingNumber
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setBillingNumber(billingNumber);
        reqDTO.setEventType(KnAuditConstant.PAMSUBS_MGMT_EVENT_TYPE.markUnmarkSubsDeletion.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PAM_SUBS_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        Collection<KnFailure> failureList = new ArrayList<KnFailure>();
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        //pam account Id
        String txnId = null, appid = null, authType = null, protocolVersion = null, pamAccEtag = null;
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.PAM_SUBS_MGMT_WEB_SERVICE);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            boolean isEmptyMarkList = true;
            boolean isEmptyUnMarkList = true;
            billingNumber = trim(billingNumber);
            txnId = trim(txnInfo.getTxnId());
            appid = trim(txnInfo.getAppId());
            pamAccEtag = trim(txnInfo.getVersionId());

            //authType = trim(authHeader.getUserInfo().getAuthType());
            if (!isNull(authHeader)) {
                authType = trim(authHeader.getClientInfo().getClientType());
                protocolVersion = trim(authHeader.getClientInfo().getProtocolVersion());
            }

            //updating request statistics
            KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_PSEUDO_NUMBS_MARKED_FOR_DEL_REQ_RCVD);
            //auditing the request
            auditRequest(txnId, reqDTO, operation, corpId, billingNumber);
            //Mandatory Parameters to be validated
            inputMap.put(KnInboundConstants.APPLICATION_ID, appid);
            inputMap.put(KnInboundConstants.TRANSACTION_ID, txnId);
            inputMap.put(KnInboundConstants.CLIENT_TYPE, authType);
            inputMap.put(KnInboundConstants.PROTOCOL_VERSION, protocolVersion);
            inputMap.put(KnInboundConstants.BILLING_NUMBER, billingNumber);
            if (!isNull(pamAccEtag)) {
                inputMap.put(KnInboundConstants.VERSION_ID, pamAccEtag);
            }
            inputMap.put(KnInboundConstants.CORPID, trim(corpId));
            inputMap.put(KnInboundConstants.BILLING_NUMBER, billingNumber);

            //validate any marklist or unmark list tag is null or duplicates exists between list
            List<String[]> strMdnList = new ArrayList<String[]>();
            List<String> inputParameters = new ArrayList<String>();
            if (!isNull(markList) && !isNull(markList.getMdns())) {
                knLogger.debug(methodName, "Duplicate check for the contacts - ", KnGDPRTemplate.mdnArray(markList.getMdns()));
                checkDuplicate(markList.getMdns(), DUPLICATE_MARKLIST_MEMBERS, failureList, subErrorMapper);
                strMdnList.add(markList.getMdns());
                isEmptyMarkList = false;
                knLogger.debug(methodName, "The Pseudo MDNs in marklist for validation - ", KnGDPRTemplate.mdnArray(markList.getMdns()));
                normalisedMdnListForValidation(MARKLIST, markList.getMdns(), inputMap, normalizer);
            }
            if (!isNull(unMarkList) && !isNull(unMarkList.getMdns())) {
                knLogger.debug(methodName, "Duplicate check for the contacts - ",  KnGDPRTemplate.mdnArray(unMarkList.getMdns()));
                checkDuplicate(unMarkList.getMdns(), DUPLICATE_UNMARKLIST_MEMBERS, failureList, subErrorMapper);
                strMdnList.add(unMarkList.getMdns());
                isEmptyUnMarkList = false;
                knLogger.debug(methodName, "The Pseudo MDNs in marklist for validation - ",  KnGDPRTemplate.mdnArray(unMarkList.getMdns()));
                normalisedMdnListForValidation(UNMARKLIST, unMarkList.getMdns(), inputMap, normalizer);
            }
            if (!isNull(strMdnList)) {
                knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between any Mdn List passed.");
                checkDupilcateBetweenList(DUPLICATES_ACCROSS_MDNS, failureList, subErrorMapper, strMdnList);
                knLogger.debug(methodName, "After checkDupilcateBetweenList.");
            }

            if (isEmptyMarkList && isEmptyUnMarkList) {
                inputParameters.add(MARKLIST);
                inputParameters.add(UNMARKLIST);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }


            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnJsonStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isNull(inContextIdList)) && (!isNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            knLogger.debug(methodName, "Before validating data. inputMap - ", inputMap);
            validator.validate(inputMap);
            if (!failureList.isEmpty()) {
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            } else {
                //populating XDMRequest DTO
                KnXDMLicenseSubsListReqDTO xdmRequest = new KnXDMLicenseSubsListReqDTO();

                xdmRequest.setClientType(Integer.parseInt(authType));
                xdmRequest.setBillingNumber(billingNumber);
                if (!isNull(pamAccEtag)) {
                    xdmRequest.setEtag(Long.valueOf(pamAccEtag));
                }
                xdmRequest.setCorpId(Integer.valueOf(trim(corpId)));
                LinkedList<String> markedMDNlist = new LinkedList<String>();
                if (!isNull(markList)) {
                    String[] listMarkedList = markList.getMdns();
                    if (listMarkedList != null && listMarkedList.length > 0) {
                        markedMDNlist.addAll(Arrays.asList(listMarkedList));
                    }
                }
                xdmRequest.setMarkList(markedMDNlist);

                LinkedList<String> unMarkedMDNlist = new LinkedList<String>();
                if (!isNull(unMarkList)) {
                    String[] listUnMarkedList = unMarkList.getMdns();
                    if (listUnMarkedList != null && listUnMarkedList.length > 0) {
                        unMarkedMDNlist.addAll(Arrays.asList(listUnMarkedList));
                    }
                }
                xdmRequest.setUnmarkList(unMarkedMDNlist);

                //setting custom parameters in the Map
                Map<String, Object> customParamMap = new HashMap<String, Object>();
                customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
                if (inContextIdInfo != null) {
                    customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
                    KnJsonStringArray idStrArrList = inContextIdInfo.getInContextIdList();
                    if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                        Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                        customParamMap.put(KnConstants.IDLIST, idListCollection);
                    }
                }
                //customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
                xdmRequest.setCustomParamMap(customParamMap);
                xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MARK_SUBS_FOR_DELETION));
                xdmRequest.setHierarchyType(hierarchyInterfaceType);
                KnMessage respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
                knLogger.debug(methodName, MSG_FWK_RESPONSE, respMsg);
                //processing for the response payload
                //1. check for status - failure / success - boolean
                //2. either process for success or failure based on status
                int status = respMsg.getRespStatus().value();
                if (KnMessageConstants.RESULT_STATUS.SUCCESS.value() != status) {
                    knLogger.error(methodName, XDM_FAILURE_MSG);
                    if (KnMessageConstants.RESULT_STATUS.INPROGRESS.value() == status) {
                        throw new KnCorpDelegationException(KnInboundConstants.ERROR_CODE_REQUEST_TIMED_OUT, REQ_TIMEOUT_MSG);
                    } else {
                        throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
                    }
                }

                knLogger.info(methodName, XDM_RECEIVED_MSG);
                Object obj = respMsg.getPayLoad();
                if (isNull(obj) || !(obj instanceof KnXDMCorpRespDTO)) {
                    if (isNull(obj)) {
                        knLogger.error(methodName, PAYLOAD_FAILURE_MSG, obj);
                    } else {
                        knLogger.error(methodName, IN_COMPATIBLE_OBJECT_FAILURE_MSG, obj.getClass());
                    }
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
                }
                KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                knLogger.info(methodName, XDM_RESP_PROCESSING, xdmResp);

                int xdmStatus = xdmResp.getResponseStatus();
                populateFailureDetails(response, xdmResp);
                if (xdmStatus == 0) {
                    txnInfo.setVersionId(xdmResp.getEtag());
                    latency = KnCorpServiceCommonUtil.getLatency(requestTime);
                    auditSuccess(txnId, reqDTO, operation, corpId, billingNumber, latency);
                    KnStatisticsManagerImpl.getInstance().increment(KnOMConstants
                            .WPT_POC_NUM_PSEUDO_NUMBS_MARKED_FOR_DEL_REQ_SUCC);
                }
                setServiceError(subErrorMapper, response);
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnInboundConstants.ERROR_CODE_REQUEST_TIMED_OUT, REQ_TIMEOUT_MSG);
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
            }
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, INBOUND_VALIDATION_EXCEPTION, e);
            setServiceError(e, errorMapper, subErrorMapper, response, failureList);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, INBOUND_EXCEPTION, e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, INTERNAL_EXCEPTION,
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (!KnInboundConstants.SUCCESS.equals(response.getCode())) {
                knLogger.error(methodName, XDM_RESP_FAILURE);
                auditFailure(txnId, reqDTO, operation, corpId, response.getCode(), billingNumber,latency);
            }
        }
        knLogger.exit(methodName, response);
        return response;

    }

    public KnLicensePacksProfResponse getBillingNumbers(KnTransactionInfo txnInfo, KnAuthInfo authHeader, Map<String, String> headerMap, String corpId,
                                                        KnJsonStringArray idList, String inContextId, String idType) throws KnCorpDelegationException {
        final String methodName = "getBillingNumbers(KnTransactionInfo, KnAuhHeader, String, KnStringArray, String, " +
                "String)";
        final String operation = "getBillingNumbers";
        // Creating instance of req dto and setting corpId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.PAMSUBS_MGMT_EVENT_TYPE.getBillingNumbers.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PAM_SUBS_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        knLogger.entry(methodName, txnInfo, authHeader, corpId, idList, inContextId, idType);
        //updating request statistics
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_LIST_OF_PAM_ACCT_IDS_REQ_RCVD);
        KnLicensePacksProfResponse response = new KnLicensePacksProfResponse();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        //pam account Id
        String txnId = null;
        Collection<KnFailure> failureList = new ArrayList<KnFailure>();
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.PAM_SUBS_MGMT_WEB_SERVICE);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            corpId = trim(corpId);
            txnId = trim(txnInfo.getTxnId());
            auditRequest(txnId, reqDTO, operation, corpId, null);
            //auditing the request

            //Mandatory Parameters to be validated
            inputMap.put(KnInboundConstants.APPLICATION_ID, trim(txnInfo.getAppId()));
            inputMap.put(KnInboundConstants.TRANSACTION_ID, txnId);
            inputMap.put(KnInboundConstants.CLIENT_TYPE, trim(authHeader.getClientInfo().getClientType()));
            inputMap.put(KnInboundConstants.PROTOCOL_VERSION, trim(authHeader.getClientInfo().getProtocolVersion()));
            inputMap.put(KnInboundConstants.CORPID, corpId);

            //setting the custom parameters for validation.
            //If idType is passed in the request, then only validation the other custom parameters
            // Based on this (customApiCall) int value, Delegator will decide which API to call (custom or product)
            // 0 - Product API call, 1 - Custom API call
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(KnConstants.HIERARCHY_TYPE.HIERARCHY)) {
                customApiCall = 1;
            }
            if (!isNull(idType)) {
                idType = trim(idType);
                inputMap.put(ID_TYPE, idType);

                if (!isNull(inContextId)) {
                    inContextId = trim(inContextId);
                    setExternalInContextIdIntoMapForValidation(inContextId, inputMap, idType);
                }

                if (!isNull(idList) && !isNull(idList.getValue()) && (idList.getValue().length > 0)) {
                    setExternalIdListIntoMapForValidation(EXT_ID_LIST, idList.getValue(), inputMap, idType);
                    checkIncontextIdPresentInIdList(idList.getValue(), inContextId, MISSING_INCONTEXT_IN_IDLIST, failureList, subErrorMapper);
                }
                //customApiCall = 1;
            }

            //setting custom parameters for validation if it is not null
            String masterListVersionId = trim(txnInfo.getMasterListVersionId());
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }

            knLogger.debug(methodName, FAILURE_LIST, failureList, INPUT_MAP_FOR_VALIDATION, inputMap);
            validator.validate(inputMap);

            if (!failureList.isEmpty()) {
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            } else {

                //populating XDMRequest DTO
                KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
                //xdmRequest.setAuthDTO(authInfo);
                xdmRequest.setClientType(Integer.parseInt(trim(authHeader.getClientInfo().getClientType())));
                xdmRequest.setCorpId(corpId);
                xdmRequest.setHierarchyType(hierarchyInterfaceType);
                xdmRequest.setETag(masterListVersionId);
                if (customApiCall == 0) {
                    xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_BILLING_NUMBERS));
                } else if (customApiCall == 1) {
                    // set operation id for custom api
                    xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_PAM_SUBS_CORP_CUSTOM));
                    //setting custom parameters in map
                    Map<String, Object> customParamMap = new HashMap<String, Object>();
                    if (!isNull(idList) && idList.getValue() != null && idList.getValue().length > 0) {
                        Collection<String> idListCollection = Arrays.asList(idList.getValue());
                        customParamMap.put(KnConstants.IDLIST, idListCollection);
                    }
                    customParamMap.put(KnConstants.INCONTEXTID, inContextId);
                    customParamMap.put(KnConstants.IDTYPE, idType);
                    customParamMap.put(KnConstants.ACTION, ACTION_GET_BILLINGNUMBERS);
                    xdmRequest.setCustomParamMap(customParamMap);
                }

                KnMessage respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
                knLogger.debug(methodName, MSG_FWK_RESPONSE, respMsg);
                //processing for the response payload
                //1. check for status - failure / success - boolean
                //2. either process for success or failure based on status
                int status = respMsg.getRespStatus().value();
                if (KnMessageConstants.RESULT_STATUS.SUCCESS.value() != status) {
                    knLogger.error(methodName, XDM_FAILURE_MSG);
                    if (KnMessageConstants.RESULT_STATUS.INPROGRESS.value() == status) {
                        throw new KnCorpDelegationException(KnInboundConstants.ERROR_CODE_REQUEST_TIMED_OUT, REQ_TIMEOUT_MSG);
                    } else {
                        throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
                    }
                }

                knLogger.info(methodName, XDM_RECEIVED_MSG);
                Object obj = respMsg.getPayLoad();
                if (isNull(obj) || !(obj instanceof KnXDMCorpLicensePackListRespDTO)) {
                    if (isNull(obj)) {
                        knLogger.error(methodName, PAYLOAD_FAILURE_MSG, obj);
                    } else {
                        knLogger.error(methodName, IN_COMPATIBLE_OBJECT_FAILURE_MSG, obj.getClass());
                    }
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
                }
                KnXDMCorpLicensePackListRespDTO xdmResp = (KnXDMCorpLicensePackListRespDTO) obj;
                knLogger.info(methodName, XDM_RESP_PROCESSING, xdmResp);

                int xdmStatus = xdmResp.getResponseStatus();
                populateFailureDetails(response, xdmResp);
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    // populateXdmResp(response, xdmResp);
                    Collection<KnXDMLicensePackDTO> xdmLicensePkList = xdmResp.getLicensePackProfileList();
                    if (!isNull(xdmLicensePkList)) {
                        KnLicensePacksList licensePacksList = new KnLicensePacksList();
                        KnLicensePackProfile[] licensePackProfilesArray = new KnLicensePackProfile[xdmLicensePkList.size()];
                        int i = 0;
                        for (KnXDMLicensePackDTO xdmLicensePk : xdmLicensePkList) {
                            KnLicensePackProfile licensePackProfile = new KnLicensePackProfile();
                            licensePackProfile.setBillingNumber(xdmLicensePk.getBillingNumber());
                            licensePackProfile.setBillingName(xdmLicensePk.getBillingName());
                            licensePackProfile.setCorpId(String.valueOf(xdmLicensePk.getCorpId()));
                            licensePackProfile.setCorpName(xdmLicensePk.getCorpName());
                            licensePackProfile.setSubsClientType(String.valueOf(xdmLicensePk.getSubsClientType()));
                            licensePackProfile.setSubscriptionType(String.valueOf(xdmLicensePk.getSubscriptionType()));
                            licensePackProfile.setTotalNoOfLines(String.valueOf(xdmLicensePk.getTotalNoOfLines()));
                            licensePackProfile.setServiceAuthStatus(xdmLicensePk.getPamAccState());

                            if (customApiCall == 1) {
                                Map customMap = xdmLicensePk.getCustomParamMap();
                                KnCustomInfo customInfo = new KnCustomInfo();
                                KnCustomData[] customDatas = new KnCustomData[customMap.size()];
                                int j = 0;
                                for (Object key : customMap.keySet()) {
                                    KnCustomData customData = new KnCustomData();
                                    customData.setKey(String.valueOf(key));
                                    customData.setValue(String.valueOf(customMap.get(key)));
                                    customDatas[j++] = customData;
                                }
                                customInfo.setCustomData(customDatas);
                                licensePackProfile.setSubsProfile(customInfo);
                            }

                            KnFeatureBitInfoList featureBitInfoList = new KnFeatureBitInfoList();
                            String subscriberFs = xdmLicensePk.getSubscriberFs2();
                            Collection<Integer> bitNumber = new ArrayList<>();
                            bitNumber.add(KnConstants.FEATURE_SET.INTEROPFEATURE.value());
                            KnFeatureBit[] featureBits = new KnFeatureBit[bitNumber.size()];
                            int j = 0;
                            for (Integer key : bitNumber) {
                                KnFeatureBit featureBit = new KnFeatureBit();
                                featureBit.setFeatureId(String.valueOf(key));
                                featureBit.setEnable(String.valueOf(KnGeneralUtil.getFeatureBitValue(subscriberFs, key) ? KnConstants.ENABLED : KnConstants.DISABLED));
                                featureBits[j++] = featureBit;
                            }
                            featureBitInfoList.setFeatureBitInfo(featureBits);
                            licensePackProfile.setFeatureBitInfoList(featureBitInfoList);
                            licensePackProfilesArray[i++] = licensePackProfile;
                        }
                        licensePacksList.setLicensePackProfiles(licensePackProfilesArray);
                        response.setPacksList(licensePacksList);
                    }


                    txnInfo.setMasterListVersionId(xdmResp.getEtag());

                    if (customApiCall == 1) {
                        // set custom response parameters
                        Map<String, Object> customMap = xdmResp.getCustomParamMap();
                        if (customMap != null) {
                            KnIdDetailsList idDetailsList = new KnIdDetailsList();
                            KnIdDetailsListDTO idDetailsListDTO = null;
                            KnInContextIdInfo inContextIdInfo = new KnInContextIdInfo();
                            idDetailsListDTO = (KnIdDetailsListDTO) customMap.get(KnConstants.IDDETAILSLIST);
                            knLogger.debug(methodName, "idDetailsListDTO - ", idDetailsListDTO);
                            if (idDetailsListDTO != null) {
                                idDetailsList = prepareIdDetailsList(idDetailsListDTO, null);
                                knLogger.debug(methodName, "idDetailsList - ", idDetailsList);
                            }
                            String respIdType = (String) customMap.get(KnConstants.IDTYPE);
                            knLogger.debug(methodName, "respIdType - ", respIdType);
                            Collection<String> inContextIdList = (Collection<String>) customMap.get(KnConstants.INCONTEXTIDLIST);
                            knLogger.debug(methodName, "inContextIdList - ", inContextIdList);
                            KnStringArray inContextIdListArray = new KnStringArray();
                            // todo remove if
                            if (inContextIdList != null) {
                                String[] strArray = new String[inContextIdList.size()];
                                int index = 0;
                                for (String str : inContextIdList) {
                                    strArray[index] = str;
                                    index++;
                                }
                                inContextIdListArray.setValue(strArray);
                            }
                            inContextIdInfo.setInContextIdList(inContextIdListArray);
                            inContextIdInfo.setIdType(respIdType);
                            response.setIdDetailsList(idDetailsList);
                            response.setInContextIdInfo(inContextIdInfo);
                        }
                    }
                    latency = KnCorpServiceCommonUtil.getLatency(requestTime);
                    auditSuccess(txnId, reqDTO, operation, corpId, null, latency);
                    KnStatisticsManagerImpl.getInstance().increment(KnOMConstants
                            .WPT_POC_NUM_GET_LIST_OF_PAM_ACCT_IDS_REQ_SUCC);
                }
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnInboundConstants.ERROR_CODE_REQUEST_TIMED_OUT, REQ_TIMEOUT_MSG);
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
            }
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, INBOUND_VALIDATION_EXCEPTION, e);
            setServiceError(e, errorMapper, subErrorMapper, response, failureList);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, INBOUND_EXCEPTION, e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, INTERNAL_EXCEPTION,
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (!KnInboundConstants.SUCCESS.equals(response.getCode())) {
                knLogger.error(methodName, XDM_RESP_FAILURE);
                auditFailure(txnId, reqDTO, operation, corpId, response.getCode(), null, latency);
            }
        }
        knLogger.exit(methodName, response);
        return response;

    }

    public KnStatusInfo updateBillingName(KnTransactionInfo txnInfo, KnAuthInfo authHeader, Map<String, String> headerMap, String billingNumber,
                                          String corpId, String billingName, KnJsonInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {

        final String methodName = "updateBillingName(KnTransactionInfo, KnAuhHeader, String, String, String, KnInContextIdInfo)";
        final String operation = "updateBillingName";
        // Creating instance of req dto and setting corpId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setBillingNumber(billingNumber);
        reqDTO.setEventType(KnAuditConstant.PAMSUBS_MGMT_EVENT_TYPE.updateBillingName.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.PAM_SUBS_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        KnStatusInfo response = new KnStatusInfo();
        Collection<KnFailure> failureList = new ArrayList<KnFailure>();

        Map<String, Object> inputMap = new HashMap<String, Object>();
        //pam account Id
        String txnId = null, appid = null, pamAccEtag = null, masterListVersionId = null, authType = null, protocolVersion = null;
        try {

            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.PAM_SUBS_MGMT_WEB_SERVICE);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            billingNumber = trim(billingNumber);
            billingName = trim(billingName);
            txnId = trim(txnInfo.getTxnId());
            appid = trim(txnInfo.getAppId());
            pamAccEtag = trim(txnInfo.getVersionId());
            masterListVersionId = txnInfo.getMasterListVersionId();
            if (!isNull(authHeader)) {
                authType = trim(authHeader.getClientInfo().getClientType());
                protocolVersion = trim(authHeader.getClientInfo().getProtocolVersion());
            }
            //updating request statistics
            KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_CHG_PAM_BILLING_MDN_NAME_REQ_RCVD);
            //auditing the request
            auditRequest(txnId, reqDTO, operation, corpId, billingNumber);
            //Mandatory Parameters to be validated
            inputMap.put(KnInboundConstants.APPLICATION_ID, appid);
            inputMap.put(KnInboundConstants.TRANSACTION_ID, txnId);
            inputMap.put(KnInboundConstants.CLIENT_TYPE, authType);
            inputMap.put(KnInboundConstants.PROTOCOL_VERSION, protocolVersion);
            inputMap.put(KnInboundConstants.BILLING_NUMBER, billingNumber);
            inputMap.put(KnInboundConstants.BILLING_NAME, billingName);
            inputMap.put(CORPID, trim(corpId));
            if (!isNull(pamAccEtag)) {
                inputMap.put(KnInboundConstants.VERSION_ID, pamAccEtag);
            }

            //setting custom parameters for validation if it is not null
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnJsonStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isNull(inContextIdList)) && (!isNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }


            knLogger.debug(methodName, "Before validating data. inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
            validator.validate(inputMap);
            if (!failureList.isEmpty()) {
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            } else {
                //populating XDMRequest DTO
                KnXDMLicenseSubsListReqDTO xdmRequest = new KnXDMLicenseSubsListReqDTO();
                xdmRequest.setClientType(Integer.parseInt(authType));
                xdmRequest.setBillingNumber(billingNumber);
                xdmRequest.setBillingName(billingName);
                xdmRequest.setHierarchyType(hierarchyInterfaceType);
                if (!isNull(pamAccEtag)) {
                    xdmRequest.setEtag(Long.valueOf(pamAccEtag));
                }


                if (CLIENT_TYPE_PAM_SUBS_WCSR != Integer.parseInt(authType)) {
                    xdmRequest.setCorpId(Integer.valueOf(trim(corpId)));
                }
                xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPDATE_BILLING_NAME));
                //setting custom parameters in the Map
                Map<String, Object> customParamMap = new HashMap<String, Object>();
                customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
                if (inContextIdInfo != null) {
                    customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
                    KnJsonStringArray idStrArrList = inContextIdInfo.getInContextIdList();
                    if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                        Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                        customParamMap.put(KnConstants.IDLIST, idListCollection);
                    }
                }
                xdmRequest.setCustomParamMap(customParamMap);
                KnMessage respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
                knLogger.debug(methodName, MSG_FWK_RESPONSE, respMsg);
                //processing for the response payload
                //1. check for status - failure / success - boolean
                //2. either process for success or failure based on status
                int status = respMsg.getRespStatus().value();
                if (KnMessageConstants.RESULT_STATUS.SUCCESS.value() != status) {
                    knLogger.error(methodName, XDM_FAILURE_MSG);
                    if (KnMessageConstants.RESULT_STATUS.INPROGRESS.value() == status) {
                        throw new KnCorpDelegationException(KnInboundConstants.ERROR_CODE_REQUEST_TIMED_OUT, REQ_TIMEOUT_MSG);
                    } else {
                        throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
                    }
                }

                knLogger.info(methodName, XDM_RECEIVED_MSG);
                Object obj = respMsg.getPayLoad();
                if (isNull(obj) || !(obj instanceof KnXDMCorpRespDTO)) {
                    if (isNull(obj)) {
                        knLogger.error(methodName, PAYLOAD_FAILURE_MSG, obj);
                    } else {
                        knLogger.error(methodName, IN_COMPATIBLE_OBJECT_FAILURE_MSG, obj.getClass());
                    }
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
                }
                KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                knLogger.info(methodName, XDM_RESP_PROCESSING, xdmResp);

                int xdmStatus = xdmResp.getResponseStatus();
                populateFailureDetails(response, xdmResp);
                if (xdmStatus == 0) {
                    txnInfo.setVersionId(xdmResp.getEtag());
                    latency = KnCorpServiceCommonUtil.getLatency(requestTime);
                    auditSuccess(txnId, reqDTO, operation, corpId, billingNumber, latency);
                    KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_CHG_PAM_BILLING_MDN_NAME_REQ_SUCC);
                }
                setServiceError(subErrorMapper, response);
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnInboundConstants.ERROR_CODE_REQUEST_TIMED_OUT, REQ_TIMEOUT_MSG);
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, INTERNAL_SERVER_ERROR);
            }
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, INBOUND_VALIDATION_EXCEPTION, e);
            setServiceError(e, errorMapper, subErrorMapper, response, failureList);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, INBOUND_EXCEPTION, e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, INTERNAL_EXCEPTION,
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (!KnInboundConstants.SUCCESS.equals(response.getCode())) {
                knLogger.error(methodName, XDM_RESP_FAILURE);
                auditFailure(txnId, reqDTO, operation, corpId, response.getCode(), billingNumber, latency);
            }
        }
        knLogger.exit(methodName, response);
        return response;
    }


    /**
     * This method audits the failures logs
     *  @param txnId         String
     * @param operation     String
     * @param errorCode     String
     * @param billingNumber String
     * @param latency
     */


    private void auditFailure(String txnId, KnCorpReqAuditDTO reqDTO, String operation, String corpId, String errorCode, String billingNumber, long latency) {
        StringBuffer msg = new StringBuffer();
        //msg.append(AUDIT_FAILURE_MSG);
        if (billingNumber != null) {
            //msg.append(" billingNumber: ").append(billingNumber);
        }
        if (corpId != null) {
            //msg.append(" corp: ").append(corpId);
        }
        audit.writeAuditMessageLatency(txnId, KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE,
                msg.toString(), errorCode, latency);
    }

    /**
     * This method audits the request logs
     *
     * @param txnId         String
     * @param operation     String
     * @param billingNumber String
     */
    private void auditRequest(String txnId, KnCorpReqAuditDTO reqDTO, String operation, String corpId, String billingNumber) {
        StringBuffer msg = new StringBuffer();
        //msg.append(AUDIT_REQUEST_MSG);
        if (billingNumber != null) {
            //msg.append(" billingNumber: ").append(billingNumber);
        }
        if (corpId != null) {
            //msg.append(" corp: ").append(corpId);
        }
        audit.writeAuditMessage(txnId, KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.REQUEST,
                msg.toString(), "");
    }

    /**
     * This method audits the success logs
     *  @param txnId         String
     * @param operation     String
     * @param billingNumber String
     * @param latency
     */

    private void auditSuccess(String txnId, KnCorpReqAuditDTO reqDTO, String operation, String corpId, String billingNumber, long latency) {
        StringBuffer msg = new StringBuffer();
        //msg.append(AUDIT_SUCCESS_MSG);
        if (billingNumber != null) {
            // msg.append(" billingNumber: ").append(billingNumber);
        }
        if (corpId != null) {
            //msg.append(" corp: ").append(corpId);
        }
        audit.writeAuditMessageLatency(txnId, KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS,
                msg.toString(), KnInboundConstants.SUCCESS, latency);
    }

    public void populateXdmResp(KnStatusInfo resp, KnXDMCorpRespDTO xdmResp) {
        String methodName = "populateXdmResp(resp, xdmResp)";
        knLogger.debug(methodName, "Populating response. resp - ", resp, ", xdmResp - ", xdmResp);
        KnServiceErrorCode serviceError = errorMapper.getMappedServerError(xdmResp.getResponseCode());
        resp.setCode(serviceError.getServiceErrorCode());
        resp.setMessage(serviceError.getErrorMsg());
    }

    public void populateFailureDetails(KnStatusInfo resp, KnXDMCorpRespDTO xdmResp) {
        populateXdmResp(resp, xdmResp);
        KnDetails detaillist = new KnDetails();
        Collection<KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
        if (failureDetails != null && failureDetails.size() > 0) {
            KnFailure[] failureList = new KnFailure[failureDetails.size()];
            int i = 0;
            for (KnXDMFailureRespDTO xdmFailure : failureDetails) {
                KnFailure failure = new KnFailure();
                failure.setFcode(xdmFailure.getFcode());
                failure.setMsg(xdmFailure.getMsg());
                failure.setAttribute(xdmFailure.getAttribute());
                failure.setValue(xdmFailure.getValue());
                failureList[i++] = failure;
                detaillist.setDetail(failureList);
            }
        }
        resp.setDetails(detaillist);
    }

    private String convertToSubsTyppe(int publicSubsType, int corpSubsType) {
        if (publicSubsType == KnConstants.PUBLIC_SUBSCRIPTION_TYPE.PUBLIC.value() && corpSubsType == KnConstants.CORP_SUBSCRIPTION_TYPE.CORPORATE.value())
            return Integer.toString(KnConstants.SUBSCRIPTION_TYPES.CORPORATE_AND_PUBLIC.value());
        else if (corpSubsType == KnConstants.CORP_SUBSCRIPTION_TYPE.CORPORATE.value())
            return Integer.toString(KnConstants.SUBSCRIPTION_TYPES.CORPORATE.value());
        else if (publicSubsType == KnConstants.PUBLIC_SUBSCRIPTION_TYPE.PUBLIC.value())
            return Integer.toString(KnConstants.SUBSCRIPTION_TYPES.PUBLIC.value());
        return "";
    }

}
