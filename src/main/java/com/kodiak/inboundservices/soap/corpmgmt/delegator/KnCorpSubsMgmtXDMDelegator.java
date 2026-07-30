/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isNullOrEmpty;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.common.resources.KnConstants.*;
import static com.kodiak.common.resources.KnGeneralUtil.getDetailsFromUserAgent;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CAT_SELECTED;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import static com.kodiak.microservices.platform.common.util.KnMicroServiceUtil.getLocalServiceIP;

import java.util.*;
import java.util.stream.Collectors;

import com.kodiak.common.resources.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonCameraInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnTrkInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnUserTrkInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetSubscrClientSettingsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnUserTrkResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.common.commdto.common.*;
import com.kodiak.common.commdto.request.*;
import com.kodiak.common.commdto.response.*;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.fault.util.KnAlarmUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.microservices.platform.mailclient.common.KnMailClientConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;

import java.util.Base64;

/**
 * Created by schandra on 08-11-2016.
 */
public class KnCorpSubsMgmtXDMDelegator {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubsMgmtXDMDelegator.class);
    KnQueuInfo xdmCORPQueueInfo =null;
    KnQueuInfo xdmCORPWriteQueueInfo =null;
    private KnCorpServiceError errorMapperUtil;
    private KnCorpDelegatorUtil util;
    private KnReqResPopulationUtil resPopulationUtil;
    private KnActivationUtil activationUtil;
    private KnKmsUtil kmsUtil;

    public KnCorpSubsMgmtXDMDelegator(KnCorpServiceError errorMapper) {
        String methodName = "KnCorpActivationMgmtXDMDelegator()";
        try {
            xdmCORPQueueInfo = KnMicroServiceUtil.getRmqQDetails(KnXDMConfigLoader.getXDM_CORP_1_QUEUE_INFO())
                    .getQueueInfo()
                    .stream()
                    .filter(e -> e.getQueuename().equalsIgnoreCase(XDMCORPQ))
                    .findFirst()
                    .orElse(null);
            xdmCORPWriteQueueInfo = KnMicroServiceUtil.getRmqQDetails(KnXDMConfigLoader.getXDM_CORP_1_QUEUE_INFO())
                    .getQueueInfo()
                    .stream()
                    .filter(e -> e.getQueuename().equalsIgnoreCase(XDMCORPWriteQ))
                    .findFirst()
                    .orElse(null);
            KnGeneralUtil.init(xdmCORPQueueInfo.getBinding_key(), KnXDMConfigLoader.getBrokerDetails());
            KnGeneralUtil.init(xdmCORPWriteQueueInfo.getBinding_key(), KnXDMConfigLoader.getBrokerDetails());
            this.errorMapperUtil = errorMapper;
            util = new KnCorpDelegatorUtil(errorMapperUtil);
            resPopulationUtil = KnReqResPopulationUtil.getInstance();
            activationUtil = new KnActivationUtil();
            kmsUtil = new KnKmsUtil();
        } catch (Exception e) {
            knLogger.fatal(methodName, new KnException("", e.getMessage(), e));
        }
    }

    public ICorpResponseDTO getActivationCode(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                              KnInContextIdInfo inContextIdInfo, KnStringArray mdnList, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getActivationCode(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point mdnList - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()));

        ICorpResponseDTO resp = new KnGetActCodeListResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        List<String> collMdnList = new ArrayList<String>();
        if (!isObjectNull(mdnList)) {
            String[] listOfMDNs = mdnList.getValue();
            if (listOfMDNs != null && listOfMDNs.length > 0) {
                collMdnList.addAll(Arrays.asList(listOfMDNs));
            }
        }
        knLogger.debug(methodName, "mdnList - ", KnGDPRTemplate.mdnList(collMdnList));
        xdmRequest.setMdnList(collMdnList);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_ACTIVATION_CODE));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = transactionInfo.getMasterListVersionId();
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        // customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            xdmRequest.setHierarchyType(hierarchyInterfaceType);
            // Opening a transaction

            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
                knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                knLogger.info(methodName, "xdmStatus - ", xdmStatus);
                if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success

                    Collection<KnXDMCorpActivationDTO> activationCodeDetails = xdmResp.getActCodeList();
                    knLogger.debug(methodName, "activationCodeDetails - ", activationCodeDetails);
                    if (activationCodeDetails != null && !activationCodeDetails.isEmpty()) {
                        KnActCodeInfo[] actCodeArr = new KnActCodeInfo[activationCodeDetails.size()];
                        int i = 0;
                        for (KnXDMCorpActivationDTO corpActDTO : activationCodeDetails) {
                            KnActCodeInfo actCode = new KnActCodeInfo();
                            actCode.setActivationCode(corpActDTO.getActivationCode());
                            actCode.setMdn(corpActDTO.getMdn());
                            actCode.setActivationTimestamp(corpActDTO.getActivationTimestamp());
                            actCode.setExpiryTimestamp(corpActDTO.getExpiryTimestamp());
                            actCodeArr[i++] = actCode;
                        }
                        KnGetActCodesList activationCodeList = new KnGetActCodesList();
                        activationCodeList.setActCodeList(actCodeArr);
                        resp.setActCodeList(activationCodeList);
                    }
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getActivationCodeResponsePopulation(respMsg.getPayLoad(), util);

            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ", resp);
        }
        return resp;
    }

    public ICorpResponseDTO getSubscriberDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                                 String userId, INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getSubscriberDetails(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(subscriberMdn));
        ICorpResponseDTO resp = new KnSubsDetailsResponse();
        KnCorpSubsResquestDTO xdmRequest = util.getKnCorpSubsResquestDTO(transactionInfo, corpId, inContextIdInfo, subscriberMdn, aliasMdn, userId);
        KnMessage respMsg;
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            xdmRequest.setHierarchyType(hierarchyInterfaceType);
            // Opening a transaction

            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnCorpSubsInfoRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnCorpSubsInfoRespDTO xDMResponse = (KnCorpSubsInfoRespDTO) obj;
                knLogger.debug(methodName, "P  rocessing XDM Server response - ", xDMResponse);
                // resp.set
                int xdmStatus = xDMResponse.getResponseStatus();
                knLogger.info(methodName, "xdmStatus - ", xdmStatus);
                if (xdmStatus == 0) {
                    // response code SUCCESS got from Request Response Framework
                    knLogger.debug(methodName, "Response OBJ : ", respMsg);
                    knLogger.debug(methodName, "RESPONSE - ", respMsg.getPayLoad());
                    resPopulationUtil.getSubscriberPopulatereponse(xDMResponse, resp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xDMResponse);
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getSubscriberDetailsResponsePopulation(respMsg.getPayLoad(), util);
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ", resp);
        }
        return resp;
    }

    public KnStatusInfo switchConvergedClient(KnTransactionInfo txnInfo, String corpId,
                                              KnInContextIdInfo inContextIdInfo, KnSwitchSubsDetails mdnDetails, KnConstants.HIERARCHY_TYPE hierarchyType)
            throws KnCorpDelegationException {
        final String methodName = "switchConvergedClient()";
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMSubsProvInfoDTO xdmRequest = new KnXDMSubsProvInfoDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setMdn(mdnDetails.getMdn());
        xdmRequest.setEnablePttRadio(Boolean.valueOf(mdnDetails.getEnablePttRadio()));
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_SWITCH_SUBSCRIBER_CLIENT_PROFILE));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        if (null != inContextIdInfo) {
            Map<String, Object> customParamMap = new HashMap<String, Object>();
            String masterListVersionId = txnInfo.getMasterListVersionId();
            customParamMap.put(MASTERLISTVERSIONID, masterListVersionId);
            customParamMap.put(IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(IDLIST, idListCollection);
            }
            xdmRequest.setCustomParamMap(customParamMap);
        }
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo updateCorpSubscriber(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                             KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnSubsProperty subsProperty,
                                             HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException {
        final String methodName = "updateCorpSubscriber(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, String, KnSubsProperty, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(subscriberMdn));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_UPDATE_CORP_SUBSCRIBER));
        xdmRequest.setSubscriptionType(subsProperty.getSubscriptionType());
        xdmRequest.setSubscriberName(subsProperty.getSubscriberName());
        xdmRequest.setEmail(subsProperty.getEmail());
        xdmRequest.setDispatchType(subsProperty.getDispatchType());
        if (subsProperty.getUserId() != null) xdmRequest.setUserId(subsProperty.getUserId().toLowerCase());
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setServiceAuthStatus(subsProperty.getServiceAuthStatus());
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setAliasMdn(subsProperty.getAliasMdn());
        if (subsProperty.getTmpPwdMode() != null)
            xdmRequest.setTmpPwdMode(Integer.parseInt(subsProperty.getTmpPwdMode()));
        if (subsProperty.getSendAccountMail() != null)
            xdmRequest.setSendAccountMail(Integer.parseInt(subsProperty.getSendAccountMail()));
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
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public ICorpResponseDTO getCorpSubsUserProfile(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                   KnInContextIdInfo inContextIdInfo, String subscriberMdn, String userId,
                                                   String aliasMdn, HIERARCHY_TYPE hierarchyType, INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "getCorpSubsUserProfile(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, String, " +
                "String, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point subscriberMdn, userId - ", KnGDPRTemplate.mdn(subscriberMdn), KnGDPRTemplate.userId(userId));
        ICorpResponseDTO resp = new KnCorpSubsUserProfileResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GET_CORP_SUBS_USER_PROFILE));
        if (subscriberMdn != null) {
            xdmRequest.setSubscriberMdn(subscriberMdn);
        } else if (aliasMdn != null) {
            xdmRequest.setAliasMdn(aliasMdn);
        } else if (userId != null) {
            xdmRequest.setUserId(userId.toLowerCase());
        }
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnCorpSubsUserDetailsRespDTO xdmResp = (KnCorpSubsUserDetailsRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        KnXDMCorpUserDetailsRespDTO userDetails = xdmResp.getIdmSubscriberDTO();
                        if (userDetails != null) {
                            KnUserProfile userProfile = new KnUserProfile();
                            userProfile.setUserId(userDetails.getUserId());
                            userProfile.setUserType(userDetails.getUserType());
                            userProfile.setMdn(userDetails.getMdn());
                            userProfile.setAliasMdn(userDetails.getAliasMdn());
                            userProfile.setAccState(userDetails.getAccState());
                            userProfile.setActCode(userDetails.getActCode());
                            userProfile.setCreationDate(userDetails.getCreationDate());
                            resp.setUserProfile(userProfile);
                        }
                        util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                        util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getCorpSubsUserProfileResponsePopulation(respMsg.getPayLoad(), util);
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo resetCorpSubsUserPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                  KnInContextIdInfo inContextIdInfo, String appId, String userId, HIERARCHY_TYPE hierarchyType)
            throws KnCorpDelegationException {
        final String methodName = "resetCorpSubsUserPassword(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, String, String, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point appId, userId - ", appId, KnGDPRTemplate.userId(userId));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_RESET_CORP_SUBS_USER_PASSOWRD));
        if (userId != null) xdmRequest.setUserId(userId.toLowerCase());
        xdmRequest.setAppId(appId);
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo resendCorpSubsVerificationEmail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                        String corpId, KnInContextIdInfo inContextIdInfo, String appId, String userId,
                                                        HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException {
        final String methodName = "resendCorpSubsVerificationEmail(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, String, String, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point appId, userId - ", appId, KnGDPRTemplate.userId(userId));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_RESEND_CORP_SUBS_VERIFICATION_EMAIL));
        if (userId != null) xdmRequest.setUserId(userId.toLowerCase());
        xdmRequest.setAppId(appId);
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo forceSync(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                  KnInContextIdInfo inContextIdInfo, String mdn, HIERARCHY_TYPE hierarchyType)
            throws KnCorpDelegationException {
        final String methodName = "forceSync(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, " +
                "String, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point corpId, mdn - ", corpId, KnGDPRTemplate.mdn(mdn));
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMSubsInfoDTO xdmRequest = new KnXDMSubsInfoDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setMdn(mdn);
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_FORCESYNC));
        xdmRequest.setClientType(CLIENT_TYPE_CAT_UI);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMRespDTO) {
                    KnXDMRespDTO xdmResp = (KnXDMRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo setTargetPermissions(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                             KnInContextIdInfo inContextIdInfo, String mdn,
                                             KnTargetMdnPermList targetMdnPermissionsList,
                                             HIERARCHY_TYPE hierarchyType)
            throws KnCorpDelegationException {
        final String methodName = "setTargetPermissions(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, " +
                "String, KnTargetMdnPermList, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point corpId, authorizedMdn - ", corpId, KnGDPRTemplate.mdn(mdn));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubMCPTTInfoRequestDTO xdmRequest = new KnCorpSubMCPTTInfoRequestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setAuthorizedMdn(mdn);
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_SET_TARGET_USER_PERMISSIONS));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        Collection<KnTargetMdnPermissionBitInfo> targetMdnPermissionBitInfos = new ArrayList<KnTargetMdnPermissionBitInfo>();
        KnMdnPerm[] targetMdnPerms = targetMdnPermissionsList.getTargetMdnPerms();
        if (targetMdnPerms != null) {
            for (KnMdnPerm targetMdn : targetMdnPerms) {
                KnTargetMdnPermissionBitInfo targetMdnPermissionBitInfo = new KnTargetMdnPermissionBitInfo();
                targetMdnPermissionBitInfo.setMdn(targetMdn.getMdn());
                if (targetMdn.getAmbientListening() != null && !targetMdn.getAmbientListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setAmbientListening(Integer.valueOf(targetMdn.getAmbientListening()));
                }
                if (targetMdn.getDiscreteListening() != null && !targetMdn.getDiscreteListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setDiscreteListening(Integer.valueOf(targetMdn.getDiscreteListening()));
                }
                if (targetMdn.getUserCheck() != null && !targetMdn.getUserCheck().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserCheck(Integer.valueOf(targetMdn.getUserCheck()));
                }
                if (targetMdn.getUserEnable() != null && !targetMdn.getUserEnable().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserEnable(Integer.valueOf(targetMdn.getUserEnable()));
                }
                if (targetMdn.getRemoteEmergencyPermission() != null && !targetMdn.getRemoteEmergencyPermission().isEmpty()) {
                    targetMdnPermissionBitInfo.setEmergPermission(Integer.valueOf(targetMdn.getRemoteEmergencyPermission()));
                }
                if (targetMdn.getMcVideoUnConfirmedPull() != null && !targetMdn.getMcVideoUnConfirmedPull().isEmpty()) {
                    targetMdnPermissionBitInfo.setMcVideoUnConfirmedPull(Integer.valueOf(targetMdn.getMcVideoUnConfirmedPull()));
                }

                if (targetMdn.getCommonContact() != null) {
                    if(targetMdn.getCommonContact().equals("")) {
                        targetMdnPermissionBitInfo.setCommonContact(0);
                    }else if(targetMdn.getCommonContact().equals("1")){
                        targetMdnPermissionBitInfo.setCommonContact(1);
                    }
                }

                targetMdnPermissionBitInfos.add(targetMdnPermissionBitInfo);
            }
        }
        xdmRequest.setTargetMdnPermissionBitInfoList(targetMdnPermissionBitInfos);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        transactionInfo.setVersionId(xdmResp.getEtag());
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public ICorpResponseDTO getTargetPermissions(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                 String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                 HIERARCHY_TYPE hierarchyType,
                                                 INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getTargetPermissions(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point subscriberMdn - ", KnGDPRTemplate.mdn(subscriberMdn));
        ICorpResponseDTO resp = new KnTargetPermissionsResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GET_TARGET_USER_PERMISSIONS));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setClientType(CLIENT_TYPE_SOAP);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            // Opening a transaction
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpAuthUserPermissionRespDTO xdmResp = (KnXDMCorpAuthUserPermissionRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        transactionInfo.setVersionId(xdmResp.getEtag());
                        List<KnTargetMdnPermissionBitInfo> targetMdnPermissionBitInfo = xdmResp.getTargetMdnPermissionBitInfo();
                        knLogger.debug(methodName, "targetMdnPermissionBitInfo - ", targetMdnPermissionBitInfo);
                        if (targetMdnPermissionBitInfo != null && !targetMdnPermissionBitInfo.isEmpty()) {
                            KnMdnPerm[] targetMdnPerms = new KnMdnPerm[targetMdnPermissionBitInfo.size()];
                            int i = 0;
                            for (KnTargetMdnPermissionBitInfo targetMdnPermList : targetMdnPermissionBitInfo) {
                                KnMdnPerm targetMdnPerm = new KnMdnPerm();
                                targetMdnPerm.setMdn(targetMdnPermList.getMdn());
                                targetMdnPerm.setAmbientListening(String.valueOf(targetMdnPermList.getAmbientListening()));
                                targetMdnPerm.setDiscreteListening(String.valueOf(targetMdnPermList.getDiscreteListening()));
                                targetMdnPerm.setUserCheck(String.valueOf(targetMdnPermList.getUserCheck()));
                                targetMdnPerm.setUserEnable(String.valueOf(targetMdnPermList.getUserEnable()));
                                targetMdnPerm.setRemoteEmergencyPermission(String.valueOf(targetMdnPermList.getEmergPermission()));
                                targetMdnPerm.setMcVideoUnConfirmedPull(String.valueOf(targetMdnPermList.getMcVideoUnConfirmedPull()));
                                if(targetMdnPermList.getCommonContact() != null) {
                                    targetMdnPerm.setCommonContact(String.valueOf(targetMdnPermList.getCommonContact()));
                                }
                                targetMdnPerms[i++] = targetMdnPerm;
                            }
                            KnTargetMdnPermList targetMdnPermList = new KnTargetMdnPermList();
                            targetMdnPermList.setTargetMdnPerms(targetMdnPerms);
                            resp.setTargetMdnPermList(targetMdnPermList);
                        }
                        util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                        util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getAuthUserPermissionResponsePopulation(respMsg.getPayLoad(), util);
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        }
        return resp;
    }

    public ICorpResponseDTO getAuthorizedMdnList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                 String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                 HIERARCHY_TYPE hierarchyType,
                                                 INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getAuthorizedMdnList(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point subscriberMdn - ", KnGDPRTemplate.mdn(subscriberMdn));
        ICorpResponseDTO resp = new KnAuthorizedMdnListResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GET_AUTHORIZED_MDN_LIST));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            // Opening a transaction
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpAuthUserPermissionRespDTO xdmResp = (KnXDMCorpAuthUserPermissionRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        transactionInfo.setVersionId(xdmResp.getEtag());
                        List<KnTargetMdnPermissionBitInfo> authMdnPermissionBitInfo = xdmResp.getTargetMdnPermissionBitInfo();
                        knLogger.debug(methodName, "authMdnPermissionBitInfo - ", authMdnPermissionBitInfo);
                        if (authMdnPermissionBitInfo != null && !authMdnPermissionBitInfo.isEmpty()) {
                            KnMdnPerm[] authMdnPerms = new KnMdnPerm[authMdnPermissionBitInfo.size()];
                            int i = 0;
                            for (KnTargetMdnPermissionBitInfo authMdnPermList : authMdnPermissionBitInfo) {
                                KnMdnPerm authMdnPerm = new KnMdnPerm();
                                authMdnPerm.setMdn(authMdnPermList.getMdn());
                                authMdnPerm.setSubsName(authMdnPermList.getSubsName());
                                authMdnPerm.setAmbientListening(String.valueOf(authMdnPermList.getAmbientListening()));
                                authMdnPerm.setDiscreteListening(String.valueOf(authMdnPermList.getDiscreteListening()));
                                authMdnPerm.setUserCheck(String.valueOf(authMdnPermList.getUserCheck()));
                                authMdnPerm.setUserEnable(String.valueOf(authMdnPermList.getUserEnable()));
                                authMdnPerm.setRemoteEmergencyPermission(String.valueOf(authMdnPermList.getEmergPermission()));
                                authMdnPerms[i++] = authMdnPerm;
                            }
                            KnAuthorizedMdnPermList authorizedMdnPermList = new KnAuthorizedMdnPermList();
                            authorizedMdnPermList.setAuthMdnPerms(authMdnPerms);
                            resp.setAuthorizedMdnList(authorizedMdnPermList);
                        }
                        util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                        util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getAuthUserResponsePopulation(respMsg.getPayLoad(), util);
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        }
        return resp;
    }

    public KnStatusInfo setEmergencyAttributes(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                               KnInContextIdInfo inContextIdInfo, String mdn,
                                               KnSubsEmergencyAttributes subsEmergencyAttributes,
                                               HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException {
        final String methodName = "setEmergencyAttributes(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, " +
                "String, KnSubsEmergencyAttributes, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point corpId, authorizedMdn - ", corpId, KnGDPRTemplate.mdn(mdn));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsEmergencyRequestDTO xdmRequest = new KnCorpSubsEmergencyRequestDTO();
        KnUserEmergencyAttributes emergencyAttributes = new KnUserEmergencyAttributes();
        xdmRequest.setCorpId(corpId);
        emergencyAttributes.setMdn(mdn);
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_SET_EMERGENCY_ATTRIBUTES));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnEmergencyDestinationAttributes destinationAttributes = subsEmergencyAttributes.getEmergDestAttributes();
        if (destinationAttributes != null) {
            if (destinationAttributes.getEmergDestType() != null) {
                emergencyAttributes.setEmergDestType(Integer.valueOf(destinationAttributes.getEmergDestType()));
            } else {
                emergencyAttributes.setEmergDestType(CAT_SELECTED);
            }
            KnEmergencyDestination emergencyDestination = destinationAttributes.getEmergDestination();
            if (emergencyDestination != null) {
                if (emergencyDestination.getPriDestination() != null) {
                    emergencyAttributes.setPriDestination(emergencyDestination.getPriDestination().trim());
                }
                if (emergencyDestination.getSecDestination() != null) {
                    emergencyAttributes.setSecDestination(emergencyDestination.getSecDestination().trim());
                }
            }
        }
        if (subsEmergencyAttributes.getEmergCallType() != null) {
            emergencyAttributes.setEmergCallType(Integer.valueOf(subsEmergencyAttributes.getEmergCallType()));
        } else {
            emergencyAttributes.setEmergCallType(ENABLED); //Dummy value
        }
        if (subsEmergencyAttributes.getEmergCancelPermission() != null) {
            emergencyAttributes.setEmergCancelPermission(Integer.valueOf(subsEmergencyAttributes.getEmergCancelPermission()));
        } else {
            emergencyAttributes.setEmergCancelPermission(ENABLED); //Dummy value
        }
        if (subsEmergencyAttributes.getEmergInitPermission() != null) {
            emergencyAttributes.setEmergInitPermission(Integer.valueOf(subsEmergencyAttributes.getEmergInitPermission()));
        } else {
            emergencyAttributes.setEmergInitPermission(EMERGENCY_INIT_NOT_MODIFIED);
        }
        if (subsEmergencyAttributes.getEmergOriginBitSet() != null) {
            emergencyAttributes.setEmergOriginBitSet(Integer.valueOf(subsEmergencyAttributes.getEmergOriginBitSet()));
        }
        if (subsEmergencyAttributes.getEmergTermBitSet() != null) {
            emergencyAttributes.setEmergTermBitSet(Integer.valueOf(subsEmergencyAttributes.getEmergTermBitSet()));
        }
        if (subsEmergencyAttributes.getEmergLMRBehavior() != null) {
            emergencyAttributes.setEmergLMRBehavior(Integer.valueOf(subsEmergencyAttributes.getEmergLMRBehavior()));
        }
        if (subsEmergencyAttributes.getEmergConfigTimer() != null) {
            emergencyAttributes.setEmergConfigTimer(subsEmergencyAttributes.getEmergConfigTimer());
        }
        xdmRequest.setEmergencyAttributes(emergencyAttributes);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        transactionInfo.setVersionId(xdmResp.getEtag());
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public ICorpResponseDTO getEmergencyAttributes(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                   String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                   HIERARCHY_TYPE hierarchyType,
                                                   INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getEmergencyAttributes(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point subscriberMdn - ", KnGDPRTemplate.mdn(subscriberMdn));
        ICorpResponseDTO resp = new KnEmergencyAttributesResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GET_EMERGENCY_ATTRIBUTES));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            // Opening a transaction
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpEmergencyRespDTO xdmResp = (KnXDMCorpEmergencyRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    boolean destExists = false;
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        KnUserEmergencyAttributes userEmergencyAttributes = xdmResp.getUserEmergencyAttributes();
                        transactionInfo.setVersionId(xdmResp.getEtag());
                        resp.setMdn(userEmergencyAttributes.getMdn());
                        KnSubsEmergencyAttributes subsEmergencyAttributes = new KnSubsEmergencyAttributes();
                        KnEmergencyDestinationAttributes emergencyDestinationAttributes = new KnEmergencyDestinationAttributes();
                        KnEmergencyDestination emergencyDestination = new KnEmergencyDestination();
                        if(userEmergencyAttributes.getPriDestination() != null){
                            emergencyDestination.setPriDestination(userEmergencyAttributes.getPriDestination());
                            destExists = true;
                        }
                        if(userEmergencyAttributes.getSecDestination() != null){
                            emergencyDestination.setSecDestination(userEmergencyAttributes.getSecDestination());
                            destExists = true;
                        }
                        if (userEmergencyAttributes.getEmergDestType() != null) {
                            emergencyDestinationAttributes.setEmergDestType(String.valueOf(userEmergencyAttributes.getEmergDestType()));
                        }
                        emergencyDestinationAttributes.setEmergDestination(destExists ? emergencyDestination : null);
                        subsEmergencyAttributes.setEmergDestAttributes(destExists ? emergencyDestinationAttributes : null);

                        if (userEmergencyAttributes.getEmergCallType() != null) {
                            subsEmergencyAttributes.setEmergCallType(String.valueOf(userEmergencyAttributes.getEmergCallType()));
                        }
                        if (userEmergencyAttributes.getEmergCancelPermission() != null) {
                            subsEmergencyAttributes.setEmergCancelPermission(String.valueOf(userEmergencyAttributes.getEmergCancelPermission()));
                        }
                        if(userEmergencyAttributes.getEmergOriginBitSet() != null){
                            subsEmergencyAttributes.setEmergOriginBitSet(String.valueOf(userEmergencyAttributes.getEmergOriginBitSet()));
                        }
                        if(userEmergencyAttributes.getEmergTermBitSet() != null){
                            subsEmergencyAttributes.setEmergTermBitSet(String.valueOf(userEmergencyAttributes.getEmergTermBitSet()));
                        }
                        if(userEmergencyAttributes.getEmergLMRBehavior() != null){
                            subsEmergencyAttributes.setEmergLMRBehavior(String.valueOf(userEmergencyAttributes.getEmergLMRBehavior()));
                        }
                        if(userEmergencyAttributes.getEmergInitPermission() != null){
                            subsEmergencyAttributes.setEmergInitPermission(String.valueOf(userEmergencyAttributes.getEmergInitPermission()));
                        }
                        if( null != userEmergencyAttributes.getEmergConfigTimer() ) {
                            subsEmergencyAttributes.setEmergConfigTimer(userEmergencyAttributes.getEmergConfigTimer());
                        }
                        resp.setSubsEmergencyAttributes(subsEmergencyAttributes);
                        util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                        util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getEmergencyAttributesResponsePopulation(respMsg.getPayLoad(), util);
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ", resp);
        }
        return resp;
    }

	/*public KnStatusInfo updateSubsAliasEntities(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
												KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnSubsAliasEntities subsAliasEntities,
												KnConstants.HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException {
		final String methodName = "updateSubsAliasEntities(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, " +
				"KnSubsAliasEntities, KnConstants.HIERARCHY_TYPE)";
		knLogger.info(methodName, "Entry point mdnList - ", subscriberMdn);
		KnStatusInfo resp = new KnStatusInfo();
		KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
		xdmRequest.setCorpId(corpId);
		xdmRequest.setSubscriberMdn(subscriberMdn);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPDATE_SUBS_ALIAS_ENTITIES));
		xdmRequest.setUserId(subsAliasEntities.getUserId());
		xdmRequest.setAliasMdn(subsAliasEntities.getAliasMdn());
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		// setting custom parameters in the Map
		Map<String, Object> customParamMap = new HashMap<String, Object>();
		String masterListVersionId = transactionInfo.getMasterListVersionId();
		customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
		if (inContextIdInfo != null) {
			customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
			KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
			if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
				Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
				customParamMap.put(KnConstants.IDLIST, idListCollection);
			}
		}
		xdmRequest.setCustomParamMap(customParamMap);
		knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
		// Message Formation//
		KnMessage message = new KnMessage();
		util.prepareRequestMessage(message);
		message.setPayLoad(xdmRequest);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = (KnMessage) messagingFwr.sendMessage(message, xdmRoutingKey, SYNC_REQUEST, null);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
				if (obj instanceof KnXDMCorpRespDTO) {
					KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
					knLogger.debug(methodName, "Processing XDM Server response - ");
					// resp.set
					int xdmStatus = xdmResp.getResponseStatus();
					if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
						util.populateXdmResp(resp, xdmResp);
						util.populateXDMFailureDetails(resp, xdmResp);
					} else {
						knLogger.error(methodName, "Propcessing Failure response from XDM Server");
						util.populateFailureDetails(resp, xdmResp);
					}
				} else {
					knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}
			} else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else {
				knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
				throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
			}
		} catch (KnMessageException msgEx) {
			if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
				knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else {
				knLogger.error(methodName, "Exception from Messaging framework", msgEx);
				throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
			}
		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
			throw e;
		} catch (Exception e) {
			knLogger.error(methodName, "Exception occurred - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
		}
		return resp;
	}*/

    public ICorpResponseDTO generateTempPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                 HIERARCHY_TYPE hierarchyType, INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "generateTempPassword(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, " +
                "KnSubsAliasEntities, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(subscriberMdn));
        ICorpResponseDTO resp = new KnTempPasswordResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GENERATE_TEMP_PASSWORD));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnCorpSubsInfoRespDTO) {
                    KnCorpSubsInfoRespDTO xdmResp = (KnCorpSubsInfoRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        resp.setSubscriberMdn(xdmResp.getMdn());
                        resp.setAliasMdn(xdmResp.getAliasMdn());
                        resp.setTmpPwd(xdmResp.getTmpPwd());
                        resp.setTmpPwdExpiry(xdmResp.getTmpPwdExpiry());
                        util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                        util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);

                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getTempPwdResponse(respMsg.getPayLoad(), util);
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo sendTempPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                         KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                         String tmpPwdMode, String tmpPwd, String tmpPwdExpiry, HIERARCHY_TYPE hierarchyType,
                                         INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "sendTempPassword(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, " +
                ", KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(subscriberMdn));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        if (subscriberMdn != null) {
            xdmRequest.setSubscriberMdn(subscriberMdn);
        } else if (aliasMdn != null) {
            xdmRequest.setAliasMdn(aliasMdn);
        }
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_SEND_TEMP_PASSWORD));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        if (tmpPwdMode != null) xdmRequest.setTmpPwdMode(Integer.parseInt(tmpPwdMode));
        xdmRequest.setTmpPwd(tmpPwd);
        xdmRequest.setTmpPwdExpiry(tmpPwdExpiry);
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
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public ICorpResponseDTO getUserEmergDest(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                             KnInContextIdInfo inContextIdInfo, String emergDestType, String emergDest,
                                             HIERARCHY_TYPE hierarchyType, INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "getUserEmergDest(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point emergDest - ", emergDest, "emergDestType-", emergDestType);
        ICorpResponseDTO resp = new KnUserEmergDestReponse();
        KnCorpSubsEmergencyRequestDTO xdmRequest = new KnCorpSubsEmergencyRequestDTO();
        KnUserEmergencyAttributes emergencyAttributes = new KnUserEmergencyAttributes();
        emergencyAttributes.setEmergDestType(Integer.parseInt(emergDestType));
        emergencyAttributes.setPriDestination(emergDest);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setEmergencyAttributes(emergencyAttributes);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GET_USER_EMERGENCY));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            // Opening a transaction
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnUserEmergDestResponseDTO xdmResp = (KnUserEmergDestResponseDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                        List<KnXDMMdnInfoDTO> emergencyUsers = xdmResp.getEmergencyUsers();
                        if (emergencyUsers != null) {
                            List<KnMDNInfo> mdnInfos = new ArrayList<>(emergencyUsers.size());
                            for (KnXDMMdnInfoDTO xdmContact : emergencyUsers) {
                                KnMDNInfo mdnInfo = new KnMDNInfo();
                                mdnInfo.setMdn(xdmContact.getMdn());
                                mdnInfos.add(mdnInfo);
                            }
                            KnMDNInfoList mdnInfoList = new KnMDNInfoList();
                            mdnInfoList.setMdnInfo(mdnInfos);
                            resp.setMdnInfoList(mdnInfoList);
                            util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                            util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                        }
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getUserEmergencyDestResponsePopulation(respMsg.getPayLoad(), util);
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ", resp);
        }
        return resp;
    }

    public KnStatusInfo addBulkGroupsToSubscriber(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                  KnInContextIdInfo inContextIdInfo, String toMdn, String fromMdn, KnStringArray groupIds,
                                                  HIERARCHY_TYPE hierarchyType, INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "addBulkGroupsToSubscriber(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, " +
                ", KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(toMdn));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setToMdn(toMdn);
        xdmRequest.setFromMdn(fromMdn);
        if(groupIds != null && groupIds.getValue() != null){
            xdmRequest.setGroupIds(Arrays.stream(groupIds.getValue()).map(Integer::parseInt).collect(Collectors.toList()));
        }
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_ADD_BULK_GROUPS));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo createSubsATGScanList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                              KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnAddlTalkGroups addlTalkGroups,
                                              Integer mode, HIERARCHY_TYPE hierarchyType, INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "createSubsATGScanList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, " +
                ", KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(subscriberMdn));
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMAddlTalkGroupRequestDTO xdmRequest = new KnXDMAddlTalkGroupRequestDTO();
        xdmRequest.setCorpId(corpId);
        if(addlTalkGroups != null && addlTalkGroups.getAddlTalkGroup() != null){
            xdmRequest.setAddedAddlTgList(Arrays.stream(addlTalkGroups.getAddlTalkGroup())
                    .map(util::getTalkGroupInfoDTO).collect(Collectors.toList()));
        }
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_CREATE_TALK_SCAN_LIST));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setMode(mode);
        xdmRequest.setMdn(subscriberMdn);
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
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo updateCorpSubscriberMCSIds(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                   KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                                   String userId, KnMcsIds mcsIds, HIERARCHY_TYPE hierarchyType)
            throws KnCorpDelegationException {
        final String methodName = "updateCorpSubscriberMCSIds(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, " +
                "String, String, String, KnMcsIds, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(subscriberMdn), KnGDPRTemplate.mdn(aliasMdn), KnGDPRTemplate.userId(userId));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        if (subscriberMdn != null) {
            xdmRequest.setSubscriberMdn(subscriberMdn);
        } else if (aliasMdn != null) {
            xdmRequest.setAliasMdn(aliasMdn);
        } else if (userId != null) {
            xdmRequest.setUserId(userId.toLowerCase());
        }
        xdmRequest.setMcId(mcsIds.getMcId());
        xdmRequest.setMcDataId(mcsIds.getMcDataId());
        xdmRequest.setMcPttId(mcsIds.getMcPttId());
        xdmRequest.setMcVideoId(mcsIds.getMcVideoId());
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_UPDATE_CORP_SUBSCRIBER_MCS_IDS));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param corpId
     * @param inContextIdInfo
     * @param subscriberMdn
     * @param aliasMdn
     * @param hierarchyType
     * @return
     * @throws KnCorpDelegationException
     */
    public KnStatusInfo sendTrkMaterialMail(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
                                            KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                            String aliasMdn, HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException{

        final String methodName = "sendTrkMaterialMail(KnTransactionInfo, KnAuthInfo,headersMap, String, KnInContextIdInfo, String, String)";

        knLogger.info(methodName, "corpId - ",corpId,"mdn -", KnGDPRTemplate.mdn(subscriberMdn), "aliasMdn - ", KnGDPRTemplate.mdn(aliasMdn));
        if (isNullOrEmpty(subscriberMdn)) {
            knLogger.error(methodName, "subscriberMdn is null or empty");
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error. Subscriber mdn is null or empty");
        }
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        if (subscriberMdn != null) {
            xdmRequest.setSubscriberMdn(subscriberMdn);
        }
        if (aliasMdn != null) {
            xdmRequest.setAliasMdn(aliasMdn);
        }
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_SEND_TRK_MATERIAL));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = txnInfo.getMasterListVersionId();
        customParamMap.put(MASTERLISTVERSIONID, masterListVersionId);
        if (inContextIdInfo != null) {
            customParamMap.put(IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg != null ? respMsg.getRespStatus().value() : -1;
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server Success response");

                Object obj = respMsg != null ? respMsg.getPayLoad() : null;
                //if XDM response is success then call KMSWS to get new TRK information
                //populate email and pull nessary information from GG and form mail
                //sendEmail to userId/email configured
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnCorpSubsInfoRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                knLogger.debug(methodName, "Processing XDM Server response - ");
                KnCorpSubsInfoRespDTO xdmResp = (KnCorpSubsInfoRespDTO)obj;

                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                    //getTrkInformation
                    String trkInfoResponse = kmsUtil.getUserTrk(subscriberMdn);
                    knLogger.debug(methodName,"trkInfoResponse - ",trkInfoResponse);
                    if (trkInfoResponse != null) {
                        knLogger.debug(methodName,"trkInfoResponse --> : ",trkInfoResponse);
                        KnMailInfo trkMailInfo = resPopulationUtil.sendTrkMaterialDataPopulation(xdmResp, util, activationUtil,Base64.getEncoder().encodeToString(trkInfoResponse.getBytes()));
                        //send Mail
                        kmsUtil.sendTrkMaterialMail(trkMailInfo, trkMailInfo.getMdn(), activationUtil);

                    }
                    util.populateXdmResp(resp, xdmResp);
                    util.populateXDMFailureDetails(resp, xdmResp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails(resp, xdmResp);
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public ICorpResponseDTO getSubscrClientSettings(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                 String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                 HIERARCHY_TYPE hierarchyType,
                                                 INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getSubscrClientSettings(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point subscriberMdn - ", KnGDPRTemplate.mdn(subscriberMdn));
        ICorpResponseDTO resp = new KnJsonGetSubscrClientSettingsResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        List<String> mdnList = new ArrayList<>();
        mdnList.add(subscriberMdn);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setMdnList(mdnList);
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GET_SUB_CLIENTSETTINGS));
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
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            // Opening a transaction
            knLogger.debug(methodName, "Before call to messaging framework processRequest. "  + xdmRequest);
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server Success response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMSubsProfileRespDTO) {
                    KnXDMCorpRespDTO xdmResp = new KnXDMCorpRespDTO() ;
                    knLogger.debug(methodName, "Processing XDM Server response - " + obj );
                    if(!Objects.isNull(((KnXDMSubsProfileRespDTO) obj).getRecordingStatus())) {
                        xdmResp.setRecordingStatus(((KnXDMSubsProfileRespDTO) obj).getRecordingStatus().toString());
                    }
                    xdmResp.setResponseStatus(((KnXDMSubsProfileRespDTO) obj).getResponseStatus());
                    xdmResp.setMdn(((KnXDMSubsProfileRespDTO) obj).getMdn());
                    xdmResp.setResponseMessage(((KnXDMSubsProfileRespDTO) obj).getResponseMessage());
                    xdmResp.setResponseCode(((KnXDMSubsProfileRespDTO) obj).getResponseCode());
                    knLogger.debug(methodName, "Processing XDM Server response - " + xdmResp );
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        KnJsonClientSettings clientSettings = new KnJsonClientSettings();
                        transactionInfo.setVersionId(xdmResp.getEtag());
                        if (xdmResp.getRecordingStatus() != null ) {
                            String recordingStatus =  xdmResp.getRecordingStatus();
                            knLogger.debug(methodName, "subscrClientSettings - ", clientSettings.toString());
                            clientSettings.setRecordingStatus(recordingStatus);
                            resp.setSubscrClientSettings(clientSettings);
                        }
                        resp.setMdn(xdmResp.getMdn());
                        /*if(recordingStatus == null){
                            knLogger.error(methodName,"Recording Status is null");
                            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Recoding Status is null");
                        }*/
                        util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                        util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            }else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        }
        return resp;

    }

    public KnStatusInfo setSubscrClientSettings(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                KnInContextIdInfo inContextIdInfo, List<String> mdnList, KnJsonClientSettings clientSettings,
                                                HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException {
        final String methodName = "setSubscrClientSettings(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, String, KnSubsProperty, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdnList(mdnList));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        if(null!=clientSettings.getRecordingStatus()) {
            xdmRequest.setRecordingStatus(Integer.parseInt(clientSettings.getRecordingStatus()));
        }
        xdmRequest.setMdnList(mdnList);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_SET_SUBSCR_CLIENT_SETTINGS));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO ) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    public KnStatusInfo sendMail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, String subscriberMdn,
                                 KnMailInfo mailInfo, KnInContextIdInfo inContextIdInfo, HIERARCHY_TYPE hierarchyInterfaceType) throws KnCorpDelegationException{

        final String methodName = "sendMail(KnTransactionInfo , KnAuthInfo , String, String, KnMailInfo, KnInContextIdInfo)";
        knLogger.info( methodName, "Entry point mdn - ",KnGDPRTemplate.mdn(subscriberMdn));
        KnStatusInfo response = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_SEND_MAIL));
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        if (inContextIdInfo != null) {
            customParamMap.put(IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            knLogger.debug( methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug( methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info( methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info( methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error( methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMCorpRespDTO)) {
                    knLogger.error( methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
                KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                knLogger.debug( methodName, "Processing XDM Server response - ", xdmResp);
                int xdmStatus = xdmResp.getResponseStatus();
                if(xdmStatus == 0) {
                    //setting success response
                    sendMail(transactionInfo.getTxnId(),subscriberMdn,mailInfo);
                    util.populateXdmResp(response, xdmResp);
                    util.populateXDMFailureDetails(response, xdmResp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails(response, xdmResp);
                }
        } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ", response);
        }
        return response;
    }

    public boolean sendMail(String txnId, String subscriberMdn, KnMailInfo mailInfo) throws KnCorpDelegationException {
        final String methodName = "sendMail(String, String , KnMailInfo)";
        knLogger.info( methodName, "Entry point mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
        boolean mailSendStatus = false;
        knLogger.debug( methodName, "Before call to Utill.");
        mailSendStatus = activationUtil.sendEmail(mailInfo,subscriberMdn);
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_EMAIL_SENT);
        if (!mailSendStatus) {
            knLogger.debug( methodName, "sending mail failed: ");
            throw new KnCorpDelegationException(SENDING_MAIL_FAILURE,
                    "sending mail failed.");
        } else {
            KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_SUCC_EMAIL_SENT);
            knLogger.info( methodName, "Clearing the alarm:", KnMailClientConstants.SMTP_SERVER_IS_NOT_REACHABLE_ALARMCODE
                    , "KnAlarmConstants.SEVERITY_CLEAR :", KnAlarmConstants.SEVERITY_CLEAR);
            String moInfo =  KnMailClientConstants.QUOTES + KnMailClientConstants.CORPORATE + getLocalServiceIP() + KnMailClientConstants.QUOTES;
            KnAlarmUtil.getInstance().generateAlarm(KnMailClientConstants.SMTP_SERVER_IS_NOT_REACHABLE_ALARMCODE, KnAlarmConstants.SEVERITY_CLEAR,
                    KnMailClientConstants.WEBMANAGEDOBJECT_CLASSTYPE, moInfo);
        }
        return mailSendStatus;
    }

    public KnStatusInfo cloneContactsGroupsAndFeatures(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                       KnInContextIdInfo inContextIdInfo, String toMdn, String fromMdn, String cloningBitset,
                                                       HIERARCHY_TYPE hierarchyType, INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "cloneContactsGroupsAndFeatures(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, " +
                ", KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", KnGDPRTemplate.mdn(toMdn));
        KnStatusInfo resp = new KnStatusInfo();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setToMdn(toMdn);
        xdmRequest.setFromMdn(fromMdn);
        xdmRequest.setCloningBitset(cloningBitset);

        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_CLONE_CONTACT_GROUPS_AND_FEATURES));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg != null ? respMsg.getRespStatus().value() : -1;
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg != null ? respMsg.getPayLoad() : null;
                if (obj == null) {
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Response payload is null");
                }
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp != null ? xdmResp.getResponseStatus() : -1;
                    if (xdmStatus == RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    private KnMessage getRespMsg(Object object, Boolean sync) throws KnMessageException {
        knLogger.debug("getRespMsg", "Entered into getRespMsg", KnCorpSoapPropConf.getInstance().isUpgradeCompleted());
        if (KnCorpSoapPropConf.getInstance().isUpgradeCompleted()) {
            return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPWriteQueueInfo, KnMessage.class);
        } else {
            return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPQueueInfo, KnMessage.class);
        }
    }
}
