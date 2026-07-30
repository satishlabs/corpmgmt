/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpActivationMgmtXDMDelegator.java
 * Subsystem:  common
 * <p/>
 * Name                 	Date         	Release
 * -------------------- ------------------ -------------------------------
 * Sanjiv Acharyya        Nov 28, 2011           7.2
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
package com.kodiak.inboundservices.soap.corpmgmt.delegator;


import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import static com.kodiak.microservices.platform.common.util.KnMicroServiceUtil.getLocalServiceIP;
import static com.kodiak.common.resources.KnConstants.SUBS_CLIENT_TYPE.MOBILEAPI;
import static com.kodiak.common.resources.KnConstants.SUBS_CLIENT_TYPE.THIRDPARTYDISPATCHERCLIENT;

import java.util.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kodiak.common.commdto.response.KnCorpSubsInfoRespDTO;
import com.kodiak.common.resources.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnActivationCodeInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnActivationCodeList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnUserTrkResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnActCodeResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnMailInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSaveActCodeRespDTO;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.common.commdto.common.KnXDMCorpActivationDTO;
import com.kodiak.common.commdto.request.KnXDMCorpClientActRequestDTO;
import com.kodiak.common.commdto.response.KnXDMCorpClientActResponseDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.fault.util.KnAlarmUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.mailclient.common.KnMailClientConstants;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;

public class KnCorpActivationMgmtXDMDelegator {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpActivationMgmtXDMDelegator.class);

    private KnCorpServiceError errorMapperUtil;
    private KnCorpDelegatorUtil util;
    private KnActivationUtil activationUtil;
    KnQueuInfo xdmCORPQueueInfo =null;
    KnQueuInfo xdmCORPWriteQueueInfo =null;
    private KnReqResPopulationUtil resPopulationUtil;
    private KnKmsUtil kmsUtil;

    public KnCorpActivationMgmtXDMDelegator(KnCorpServiceError errorMapper) {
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
            activationUtil = new KnActivationUtil();
            resPopulationUtil = KnReqResPopulationUtil.getInstance();
            kmsUtil = new KnKmsUtil();
            KnNormalizeImpl.getInstance();
        } catch (KnNormException e) {
            knLogger.fatal( methodName, "KnNormException occured - ", e);
        } catch (Exception e) {
            knLogger.fatal( methodName, new KnException("", e.getMessage(), e));
        }
    }

    public ICorpResponseDTO generateActCode(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                            String mdn, String lang, KnInContextIdInfo inContextIdInfo,
                                            KnConstants.HIERARCHY_TYPE hierarchy_type, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

        final String methodName = "generateActCode(KnTransactionInfo , KnAuthInfo , String, String, String, KnInContextIdInfo)";
        knLogger.info( methodName, "Entry point mdn - ", KnGDPRTemplate.mdn(mdn));
       // KnPersisterTxn persisterTxn = null;

        ICorpResponseDTO resp = new KnActCodeResponse();
        KnXDMCorpClientActRequestDTO xdmRequest = new KnXDMCorpClientActRequestDTO();

        xdmRequest.setCorpId(corpId);
        xdmRequest.setMdn(mdn);
        xdmRequest.setLang(lang);
        xdmRequest.setHierarchyType(hierarchy_type);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBS_EMAILID));
        xdmRequest.setVersion(CORP_SOAP_VERSION);

        //setting custom parameters in the Map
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
        //customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            //Opening a transaction
            //persisterTxn = KnPersisterTxn.getPersisterTxn();
            //persisterTxn.open();

            knLogger.debug( methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug( methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            //processing for the response payload
            //1. check for status - failure / success - boolean
            //2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info( methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && intfType == KnConstants.INTERFACE_TYPE.CORP_SOAP) {
                knLogger.info( methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error( methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                    knLogger.error( methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
                knLogger.debug( methodName, "Processing XDM Server response - ", xdmResp);
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    int clientType = xdmResp.getClientType();
                    String name = xdmResp.getSubscrName();
                    int pamAccId = xdmResp.getpAMEmailAccId();
                    knLogger.debug( methodName, "clientType received - ", clientType);
                    int messageId = 0;
                    if (pamAccId != 0) {
                        if (clientType == CLIENT_TYPE_WI_FI_ONLY) {
                            messageId = MESSAGE_ID_WI_FI_WITH_PSEUDOMDN;
                        } else if (clientType == CLIENT_TYPE_DISPATCH_CLIENT) {
                            messageId = MESSAGE_ID_DISPATCH_WITH_PSEUDOMDN;
                        } else if (clientType == CLIENT_TYPE_DESKTOP_CLIENT) {
                            messageId = MESSAGE_ID_DESKTOP_WITH_PSEUDOMDN;
                        } else if (clientType == CLIENT_TYPE_3RD_PARTY_POC) {
                            messageId = MESSAGE_ID_3RD_PARTY_POC_CLIENT_WITH_PSEUDOMDN;
                        }else if (clientType == CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT) {
                            messageId = MESSAGE_ID_CROSS_CARRIER_PTTCLIENT_WITH_PSEUDOMDN;
                        }else if (clientType == MOBILEAPI.value()) {
                            messageId = MESSAGE_ID_MOBILE_API_CLIENT_FOR_PSEUDOMDN;
                        }else if(clientType == THIRDPARTYDISPATCHERCLIENT.value()){
                            messageId = MESSAGE_ID_THIRD_PARTY_DISPATCHER_CLIENT_FOR_PSEUDOMDN;
                        }else if (clientType == CLIENT_TYPE_PTT_RADIO_HANDSET) {
                            messageId = MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT_WITH_PSEUDOMDN;
                        }else if (clientType == CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER) {
                            messageId = MMESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT_WITH_PSEUDOMDN;
                        }else if(clientType == CLIENT_TYPE_PTT_RADIO_WIFI_ONLY){
                            messageId = MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT_WITH_PSEUDOMDN;
                        }
                    } else {
                        if (clientType == CLIENT_TYPE_DESKTOP_CLIENT) {
                            messageId = MESSAGE_ID_DESKTOP_CLIENT;
                        } else if (clientType == CLIENT_TYPE_DISPATCH_CLIENT) {
                            messageId = MESSAGE_ID_DISPATCH_CLIENT;
                        } else if (clientType == CLIENT_TYPE_WI_FI_ONLY) {
                            messageId = MESSAGE_ID_WI_FI_ONLY;
                        } else if (clientType == CLIENT_TYPE_HANDSET_ONLY) {
                            messageId = MESSAGE_ID_HANDSET_ONLY;
                        } else if (clientType == CLIENT_TYPE_INTEROP_ONLY) {
                            messageId = MESSAGE_ID_INTER_OP_ONLY;
                        } else if (clientType == CLIENT_TYPE_3RD_PARTY_POC) {
                            messageId = MESSAGE_ID_3RD_PARTY_POC_CLIENT;
                        }else if (clientType == MOBILEAPI.value()) {
                            messageId = MESSAGE_ID_MOBILE_API_CLIENT_FOR_IDS;
                        }else if(clientType == THIRDPARTYDISPATCHERCLIENT.value()){
                            messageId = MESSAGE_ID_THIRD_PARTY_DISPATCHER;
                        }else if (clientType == CLIENT_TYPE_PTT_RADIO_HANDSET) {
                            messageId = MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT;
                        }else if (clientType == CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER) {
                            messageId = MESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT;
                        }else if(clientType == CLIENT_TYPE_PTT_RADIO_WIFI_ONLY){
                            messageId = MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT;
                        }else if (clientType == CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT) {
                            messageId = MESSAGE_ID_PTT_CROSS_CARRIER_PTTCLIENT;
                        }
                    }
                    Map<String, Object> customRespMap = xdmResp.getCustomParamMap();
                    knLogger.debug( methodName, "customRespMap - ", customRespMap);

                    if (customRespMap != null) {
                        String firstName = (String) customRespMap.get(KnConstants.SUBSCR_FIRST_NAME);
                        String lastName = (String) customRespMap.get(KnConstants.SUBSCR_LAST_NAME);
                            resp.setFirstName(firstName);
                            resp.setLastName(lastName);
                    }
                    knLogger.debug( methodName, "messageId - ", messageId);
                    String subscriberEmail = xdmResp.getMailInfoDTO().getTo();
                    knLogger.debug( methodName, "subscriberEmail - ", KnGDPRTemplate.email(subscriberEmail));
                    String activationCode = xdmResp.getActivationCode();
                    knLogger.debug( methodName, "activationCode - ", activationCode);

                    knLogger.debug( methodName, "name - ", KnGDPRTemplate.name(name));
                    KnMailInfo mailInfo = activationUtil.getMailInfo(messageId);
                    knLogger.debug( methodName, "mailInfo - ", mailInfo);

                    Collection<String> emailParamTagList = KnGeneralUtil.getParamTagForMsgId();
                    knLogger.debug( methodName, "emailParamTagList - ", emailParamTagList);
                    String expiryTimestamp = xdmResp.getExpiryTimestamp();
                    knLogger.debug( methodName, "expiryTimestamp  - ", expiryTimestamp);
                    Map<String, String> paramTagValueMap = activationUtil.populateParamTagValue(emailParamTagList, activationCode,
                            mdn, name, Long.parseLong(expiryTimestamp));
                    String properBody = activationUtil.prepareEmailBody(mailInfo.getBody(), paramTagValueMap);
                    String properSubject = activationUtil.prepareEmailSubject(mailInfo.getSubject(), paramTagValueMap);
                    knLogger.debug( methodName, "properBody - ", properBody);
                    knLogger.debug( methodName, "properSubject - ", properSubject);
                    mailInfo.setBody(properBody);
                    mailInfo.setSubject(properSubject);
                    mailInfo.setTo(subscriberEmail);
                    knLogger.debug( methodName, "mailInfo 11 - ", mailInfo);
                    String activationTimestamp = xdmResp.getActivationTimestamp();
                    knLogger.debug( methodName, "activationTimestamp - ", activationTimestamp);
                    resp.setActivationCode(activationCode);
                    resp.setMailInfo(mailInfo);
                    resp.setActivationTimestamp(activationTimestamp);
                    resp.setExpiryTimestamp(expiryTimestamp);

                    util.populateXdmResp((KnStatusInfo)resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
                } else {
                    knLogger.error( methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
                }
            } else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && intfType == KnConstants.INTERFACE_TYPE.CORP_REST){
                resp = resPopulationUtil.generateActivationCodeResponsePopulation(respMsg.getPayLoad(), util, activationUtil, mdn);
            } else {
                knLogger.error( methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

        } catch (KnMessageException msgEx){
            if(KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())){
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            }else{
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error( methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error( methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug( methodName, "Exit point - ", resp);
        }
        return resp;
    }


    public KnSaveActCodeRespDTO sendActivationMail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                   String mdn, KnMailInfo mailInfo, String activationCode,
                                                   KnInContextIdInfo inContextIdInfo, String firstName, String lastName,
                                                   String parentId, String subsClientType,
                                                   KnConstants.HIERARCHY_TYPE hierarchyInterfaceType)
            throws KnCorpDelegationException {

        final String methodName = "sendActivationMail(KnTransactionInfo , KnAuthInfo , String, String, KnMailInfo, KnInContextIdInfo)";
        knLogger.info( methodName, "Entry point mdn - ",    KnGDPRTemplate.mdn(mdn));
        KnSaveActCodeRespDTO resp = new KnSaveActCodeRespDTO();
        KnXDMCorpClientActRequestDTO xdmRequest = new KnXDMCorpClientActRequestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setMdn(mdn);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_SEND_ACTIVATION_MAIL));
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        KnMessage respMsg;
        try {
            knLogger.debug( methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug( methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            //processing for the response payload
            //1. check for status - failure / success - boolean
            //2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info( methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info( methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error( methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                    knLogger.error( methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
                knLogger.debug( methodName, "Processing XDM Server response - ", xdmResp);
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    int pamAccId = xdmResp.getpAMEmailAccId();
                    sendActivationMail(transactionInfo.getTxnId(), mdn, mailInfo, firstName, lastName, activationCode, parentId, subsClientType, pamAccId);
                    util.populateXdmResp(resp, xdmResp);
                    util.populateXDMFailureDetails(resp, xdmResp);
                } else {
                    knLogger.error( methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails(resp, xdmResp);
                }
            } else {
                knLogger.error( methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx){
            if(KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())){
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            }else{
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error( methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error( methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug( methodName, "Exit point - ", resp);
        }
        return resp;
    }

    public boolean sendActivationMail(String txnId, String mdn, KnMailInfo mailInfo, String firstName, String lastName, String
            activationCode, String parentId, String subsClientType, int pamAccId) throws KnCorpDelegationException {
        final String methodName = "sendActivationMail(String, String , KnMailInfo , String, String, int)";
        knLogger.info( methodName, "Entry point mdn - ", KnGDPRTemplate.mdn(mdn));
        boolean mailSendStatus = false;
        knLogger.debug( methodName, "Before call to Utill.");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_EMAIL_SENT);
		mailSendStatus = activationUtil.sendEmail(txnId, mailInfo, firstName, lastName, activationCode,
		        parentId, subsClientType, mdn, pamAccId);
		if (!mailSendStatus) {
		    knLogger.debug( methodName, "sending mail failed: ");
		    throw new KnCorpDelegationException(KnCorpServiceConstants.SENDING_MAIL_FAILURE,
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

    public ICorpResponseDTO getMailInfo(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                        KnStringArray mdnList, String countryCode, String lang, KnInContextIdInfo inContextIdInfo,
                                        KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "getMailInfo(KnTransactionInfo , KnAuthInfo , String, KnStringArray, KnInContextIdInfo)";
        knLogger.info( methodName, "Entry point mdnList - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()));

        ICorpResponseDTO resp = new KnMailInfoResponse();
        KnXDMCorpClientActRequestDTO xdmRequest = new KnXDMCorpClientActRequestDTO();

        xdmRequest.setCorpId(corpId);
        xdmRequest.setLang(lang);
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setCountryCode(countryCode);
        Collection<String> collMdnList = new ArrayList<String>();
        if (!isObjectNull(mdnList)) {
            String[] listOfMDNs = mdnList.getValue();
            if (listOfMDNs != null && listOfMDNs.length > 0) {
                collMdnList.addAll(Arrays.asList(listOfMDNs));
            }
        }
        xdmRequest.setMdnList(collMdnList);
        knLogger.info( methodName, "Entry point collMdnList - ", KnGDPRTemplate.mdnList(collMdnList));
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_MAIL_INFO));

        String mdn = null;
        for (String subs : collMdnList) {
            mdn = subs;
        }
        //setting custom parameters in the Map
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
        //customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {

            knLogger.debug( methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug( methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            //processing for the response payload
            //1. check for status - failure / success - boolean
            //2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info( methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info( methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error( methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                    knLogger.error( methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
                knLogger.debug( methodName, "Processing XDM Server response - ", xdmResp);
                //resp.set

                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    int clientType = xdmResp.getClientType();
                    String name = xdmResp.getSubscrName();
                    int pamAccId = xdmResp.getpAMEmailAccId();
                    knLogger.debug( methodName, "clientType received - ", clientType);
                    int messageId = 0;
                    if (pamAccId != 0) {
                        if (clientType == CLIENT_TYPE_WI_FI_ONLY) {
                            messageId = MESSAGE_ID_WI_FI_WITH_PSEUDOMDN;
                        } else if (clientType == CLIENT_TYPE_DISPATCH_CLIENT) {
                            messageId = MESSAGE_ID_DISPATCH_WITH_PSEUDOMDN;
                        } else if (clientType == CLIENT_TYPE_DESKTOP_CLIENT) {
                            messageId = MESSAGE_ID_DESKTOP_WITH_PSEUDOMDN;
                        } else if (clientType == CLIENT_TYPE_3RD_PARTY_POC) {
                            messageId = MESSAGE_ID_3RD_PARTY_POC_CLIENT_WITH_PSEUDOMDN;
                        } else if (clientType == CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT) {
                            messageId = MESSAGE_ID_CROSS_CARRIER_PTTCLIENT_WITH_PSEUDOMDN;
                        }else if (clientType == MOBILEAPI.value()) {
                            messageId = MESSAGE_ID_MOBILE_API_CLIENT_FOR_PSEUDOMDN;
                        }else if(clientType == THIRDPARTYDISPATCHERCLIENT.value()){
                            messageId = MESSAGE_ID_THIRD_PARTY_DISPATCHER_CLIENT_FOR_PSEUDOMDN;
                        }else if (clientType == CLIENT_TYPE_PTT_RADIO_HANDSET) {
                            messageId = MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT_WITH_PSEUDOMDN;
                        }else if (clientType == CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER) {
                            messageId = MMESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT_WITH_PSEUDOMDN;
                        }else if(clientType == CLIENT_TYPE_PTT_RADIO_WIFI_ONLY){
                            messageId = MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT_WITH_PSEUDOMDN;
                        }
                    } else {
                        if (clientType == CLIENT_TYPE_DESKTOP_CLIENT) {
                            messageId = MESSAGE_ID_DESKTOP_CLIENT;
                        } else if (clientType == CLIENT_TYPE_DISPATCH_CLIENT) {
                            messageId = MESSAGE_ID_DISPATCH_CLIENT;
                        } else if (clientType == CLIENT_TYPE_WI_FI_ONLY) {
                            messageId = MESSAGE_ID_WI_FI_ONLY;
                        } else if (clientType == CLIENT_TYPE_HANDSET_ONLY) {
                            messageId = MESSAGE_ID_HANDSET_ONLY;
                        } else if (clientType == CLIENT_TYPE_INTEROP_ONLY) {
                            messageId = MESSAGE_ID_INTER_OP_ONLY;
                        }else if (clientType == CLIENT_TYPE_3RD_PARTY_POC) {
                            messageId = MESSAGE_ID_3RD_PARTY_POC_CLIENT;
                        }else if (clientType == MOBILEAPI.value()) {
                            messageId = MESSAGE_ID_MOBILE_API_CLIENT_FOR_IDS;
                        }else if(clientType == THIRDPARTYDISPATCHERCLIENT.value()){
                            messageId = MESSAGE_ID_THIRD_PARTY_DISPATCHER;
                        }else if (clientType == CLIENT_TYPE_PTT_RADIO_HANDSET) {
                            messageId = MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT;
                        }else if (clientType == CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER) {
                            messageId = MESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT;
                        }else if(clientType == CLIENT_TYPE_PTT_RADIO_WIFI_ONLY){
                            messageId = MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT;
                        }else if (clientType == CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT) {
                            messageId = MESSAGE_ID_PTT_CROSS_CARRIER_PTTCLIENT;
                        }
                    }
                    Map<String, Object> customRespMap = xdmResp.getCustomParamMap();
                    knLogger.debug( methodName, "customRespMap - ", customRespMap);

                    if (customRespMap != null) {
                        String firstName = (String) customRespMap.get(KnConstants.SUBSCR_FIRST_NAME);
                        String lastName = (String) customRespMap.get(KnConstants.SUBSCR_LAST_NAME);
                        resp.setFirstName(firstName);
                        resp.setLastName(lastName);
                    }
                    knLogger.debug( methodName, "messageId - ", messageId);
                    String subscriberEmail = xdmResp.getMailInfoDTO().getTo();
                    knLogger.debug( methodName, "subscriberEmail - ", KnGDPRTemplate.email(subscriberEmail));
                    String activationCode = xdmResp.getActivationCode();
                    knLogger.debug( methodName, "activationCode - ", activationCode);
                    String expiryTime = xdmResp.getExpiryTimestamp();

                    KnMailInfo mailInfo = activationUtil.getMailInfo(messageId);
                    knLogger.debug( methodName, "mailInfo - ", mailInfo);

                    Collection<String> emailParamTagList = KnGeneralUtil.getParamTagForMsgId();
                    knLogger.debug( methodName, "emailParamTagList - ", emailParamTagList);
                    Map<String, String> paramTagValueMap = activationUtil.populateParamTagValue(emailParamTagList, activationCode,
                            mdn, name, Long.parseLong(expiryTime));
                    String properBody = activationUtil.prepareEmailBody(mailInfo.getBody(), paramTagValueMap);
                    String properSubject = activationUtil.prepareEmailSubject(mailInfo.getSubject(), paramTagValueMap);
                    knLogger.debug( methodName, "properBody - ", properBody);
                    knLogger.debug( methodName, "properSubject - ", properSubject);
                    mailInfo.setBody(properBody);
                    mailInfo.setSubject(properSubject);
                    mailInfo.setTo(subscriberEmail);
                    knLogger.debug( methodName, "mailInfo 11 - ", mailInfo);

                    resp.setMailInfo(mailInfo);
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
                } else {
                    knLogger.error( methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
                }
            } else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && intfType == KnConstants.INTERFACE_TYPE.CORP_REST) {
                resp = resPopulationUtil.getMailInfoResponsePopulation(respMsg.getPayLoad(), util, activationUtil, mdn, mdnList);
            } else {
                knLogger.error( methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

        }  catch (KnMessageException msgEx){
            if(KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())){
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            }else{
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        }catch (KnCorpDelegationException e) {
            knLogger.error( methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error( methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug( methodName, "Exit point - ", resp);
        }
        return resp;
    }

    public ICorpResponseDTO generateActivationCodes(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                    KnStringArray mdnList, String countryCode, String lang,
                                                    KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchy_type,
                                                    KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "generateActivationCodes(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info( methodName, "Entry point mdnList - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()));

        ICorpResponseDTO resp = new KnActCodeListResponse();
        KnXDMCorpClientActRequestDTO xdmRequest = new KnXDMCorpClientActRequestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setLang(lang);
        xdmRequest.setHierarchyType(hierarchy_type);
        xdmRequest.setCountryCode(countryCode);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        Collection<String> collMdnList = new ArrayList<String>();
        if (!isObjectNull(mdnList)) {
            String[] listOfMDNs = mdnList.getValue();
            if (listOfMDNs != null && listOfMDNs.length > 0) {
                collMdnList.addAll(Arrays.asList(listOfMDNs));
            }
        }
        knLogger.debug( methodName, "mdnList - ", KnGDPRTemplate.mdnList(collMdnList));
        xdmRequest.setMdnList(collMdnList);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GENERATE_ACTIVATION_CODES));

        //setting custom parameters in the Map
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
        //customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            //Opening a transaction

            knLogger.debug( methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug( methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            //processing for the response payload
            //1. check for status - failure / success - boolean
            //2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info( methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()  && intfType == KnConstants.INTERFACE_TYPE.CORP_SOAP) {
                knLogger.info( methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error( methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                    knLogger.error( methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
                knLogger.debug( methodName, "Processing XDM Server response - ", xdmResp);
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                knLogger.info( methodName, "xdmStatus - ", xdmStatus);
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success

                    Collection<KnXDMCorpActivationDTO> activationCodeDetails = xdmResp.getActCodeList();
                    knLogger.debug( methodName, "activationCodeDetails - ", activationCodeDetails);
                    if (activationCodeDetails != null && !activationCodeDetails.isEmpty()) {
                        KnActivationCodeInfo[] actCodeArr = new KnActivationCodeInfo[activationCodeDetails.size()];
                        int i = 0;
                        for (KnXDMCorpActivationDTO corpActDTO : activationCodeDetails) {
                            KnActivationCodeInfo actCode = new KnActivationCodeInfo();
                            actCode.setActivationCode(corpActDTO.getActivationCode());
                            actCode.setMdn(corpActDTO.getMdn());
                            actCode.setActivationTimestamp(corpActDTO.getActivationTimestamp());
                            actCode.setExpiryTimestamp(corpActDTO.getExpiryTimestamp());
                            actCodeArr[i++] = actCode;
                        }
                        KnActivationCodeList activationCodeList = new KnActivationCodeList();
                        activationCodeList.setActCodeList(actCodeArr);
                        resp.setActCodeList(activationCodeList);
                    }
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
                } else {
                    knLogger.error( methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
                }
            } else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()  && intfType == KnConstants.INTERFACE_TYPE.CORP_REST){
                resp = resPopulationUtil.generateActivationCodesResponsePopulation(respMsg.getPayLoad(), util, activationUtil);

            } else {
                knLogger.error( methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

        } catch (KnMessageException msgEx){
            if(KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())){
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            }else{
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error( methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error( methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug( methodName, "Exit point - ", resp);
        }
        return resp;
    }

    private KnMessage getRespMsg(Object object, Boolean sync) throws KnMessageException {
        knLogger.debug("getRespMsg", "Entered into getRespMsg", KnCorpSoapPropConf.getInstance().isUpgradeCompleted());
        if (KnCorpSoapPropConf .getInstance().isUpgradeCompleted()) {
            return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPWriteQueueInfo, KnMessage.class);
        } else {
            return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPQueueInfo, KnMessage.class);
        }
    }
}
