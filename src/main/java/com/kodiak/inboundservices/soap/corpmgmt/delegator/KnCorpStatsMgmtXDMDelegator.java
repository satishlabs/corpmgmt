/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import com.kodiak.common.commdto.request.KnXDMCatPermissionSetRequestDTO;
import com.kodiak.common.commdto.request.KnXDMCorpInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMCorporateFSRequestDTO;
import com.kodiak.common.commdto.response.KnXDMSubsStatsRespDTO;
import com.kodiak.common.commdto.response.*;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonCorporateFS;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupStats;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupStatsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpGetCorpFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsongetGroupStatsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import com.kodiak.common.commdto.response.KnXDMDevStatsRespDTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collection;
import java.util.Arrays;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

public class KnCorpStatsMgmtXDMDelegator {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpStatsMgmtXDMDelegator.class);
    KnQueuInfo xdmCORPQueueInfo = null;
    KnQueuInfo xdmCORPWriteQueueInfo = null;
    private KnCorpServiceError errorMapperUtil;
    private KnCorpDelegatorUtil util;

    public KnCorpStatsMgmtXDMDelegator() {
    }

    public KnCorpStatsMgmtXDMDelegator(KnCorpServiceError errorMapper) {
        String methodName = "KnCorpDeviceMgmtXDMDelegator()";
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
        } catch (Exception e) {
            knLogger.fatal(methodName, new KnException("", e.getMessage(), e));
        }
    }

    public KnJsonSubsStatsResponse getSubscriberStatsForCorp(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException {
        final String methodName = "getSubscriberStatsForCorp()";
        KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBSCRIBERS_STATS_OF_CORP));
        xdmRequest.setCorpId(corpId);
        KnMessage respMsg;
        KnJsonSubsStatsResponse subsStatsResponse = new KnJsonSubsStatsResponse();
        List<KnSubsStatsClient> subsStatsClientCount = new ArrayList<>();
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = txnInfo.getMasterListVersionId();
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
        if (null != inContextIdInfo) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (null != idStrArrList && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);

            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server Success response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null   - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMSubsStatsRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMSubsStatsRespDTO xdmSubsStatsResponse = (KnXDMSubsStatsRespDTO) obj;

                int xdmStatus = xdmSubsStatsResponse.getResponseStatus();
                if (xdmStatus == 0) {
                    util.populateXdmResp((KnJsonSubsStatsResponse) subsStatsResponse, xdmSubsStatsResponse);
                    if (null != xdmSubsStatsResponse) {
                        KnSubsStatsInfo subsStatsInfo = new KnSubsStatsInfo();

                        if (null != xdmSubsStatsResponse.getActivatedSubscribers())
                            subsStatsInfo.setActivatedSubscribers(String.valueOf(xdmSubsStatsResponse.getActivatedSubscribers()));
                        if (null != xdmSubsStatsResponse.getDeactivateSubscribers())
                            subsStatsInfo.setDeactivateSubscribers(String.valueOf(xdmSubsStatsResponse.getDeactivateSubscribers()));
                        if (null != xdmSubsStatsResponse.getProvisionedSubscribers())
                            subsStatsInfo.setProvisionedSubscribers(String.valueOf(xdmSubsStatsResponse.getProvisionedSubscribers()));

                        Map<Integer, Integer> clientInfoMap = xdmSubsStatsResponse.getClientTypeSubscribers();
                        if (null != clientInfoMap) {
                            for (Map.Entry<Integer, Integer> clientInfo : clientInfoMap.entrySet()) {
                                KnSubsStatsClient subsStatsClient = new KnSubsStatsClient();
                                subsStatsClient.setClientType(String.valueOf(clientInfo.getKey()));
                                subsStatsClient.setCount(String.valueOf(clientInfo.getValue()));
                                subsStatsClientCount.add(subsStatsClient);
                            }
                            subsStatsInfo.setClientTypeSubscribers(subsStatsClientCount);
                        }
                        subsStatsResponse.setSubsStats(subsStatsInfo);
                    }
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnJsonSubsStatsResponse) subsStatsResponse, xdmSubsStatsResponse);
                }

            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response  status while recieving response from XDM Server");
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
            knLogger.error(methodName, "Exception occurred - ", new KnException("", e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit subsStatsResponse", subsStatsResponse);
        }

        return subsStatsResponse;
    }

    //Nikhil
    public KnJsonDeviceStatsResponse getDeviceStatsForCorp(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId) throws KnCorpDelegationException, KnMessageException {
        final String methodName = "getDeviceStatsForCorp()";
        KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_DEVICE_STATS_OF_CORP));
        xdmRequest.setCorpId(corpId);
        KnMessage respMsg = null;
        KnJsonDeviceStatsResponse devStatsResponse = new KnJsonDeviceStatsResponse();
        //Map<Integer, Integer> deviceStatsMap = new HashMap<>(1);
        List<KnDeviceStatsClient> devStatsCount = new ArrayList<>();
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);

            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server Success response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null   - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMDevStatsRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMDevStatsRespDTO xdmDevStatsResponse = (KnXDMDevStatsRespDTO) obj;

                    int xdmStatus = xdmDevStatsResponse.getResponseStatus();
                    if (xdmStatus == 0) {
                        util.populateXdmResp((KnJsonDeviceStatsResponse)devStatsResponse, xdmDevStatsResponse);

                        if (null != xdmDevStatsResponse) {
                            KnDeviceStatsInfo devStatsInfo = new KnDeviceStatsInfo();

                            Map<Integer, Integer> devInfoMap = xdmDevStatsResponse.getDeviceCountByDeviceType();
                            if (null != devInfoMap) {
                                for (Map.Entry<Integer, Integer> devInfo : devInfoMap.entrySet()) {
                                    KnDeviceStatsClient devStatsClient = new KnDeviceStatsClient();
                                    devStatsClient.setDeviceType(String.valueOf(devInfo.getKey()));
                                    devStatsClient.setCount(String.valueOf(devInfo.getValue()));
                                    devStatsCount.add(devStatsClient);
                                }
                                devStatsInfo.setDeviceTypeCount(devStatsCount);
                            }
                            devStatsResponse.setDeviceStats(devStatsInfo);
                        }
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnJsonDeviceStatsResponse) devStatsResponse, xdmDevStatsResponse);
                    }

            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response  status while recieving response from XDM Server");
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
            knLogger.error(methodName, "Exception occurred - ", new KnException("", e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit devStatsResponse", devStatsResponse);
        }

        return devStatsResponse;
    }

    public KnJsongetGroupStatsResponse getGroupStats(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String CorpId, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE corpRest) throws KnCorpDelegationException {
        final String methodName = "getGroupStats(KnTransactionInfo , KnAuthInfo , String, String, KnInContextIdInfo,,KnConstants.HIERARCHY_TYPE,KnConstants.INTERFACE_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", CorpId);
        //KnXDMGroupStatsRequestDTO xdmRequest = new KnXDMGroupStatsRequestDTO(); //KnXDMCorpInfoRequestDTO
        KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
        KnJsongetGroupStatsResponse response = new KnJsongetGroupStatsResponse();
        KnCorpGroupStatsResponse response1= new KnCorpGroupStatsResponse();
        KnGroupStatsResponse resp = new KnGroupStatsResponse();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(CorpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_GROUP_STATS));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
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
            }
               else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value())
            {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMGroupStatsRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
                KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                KnXDMGroupStatsRespDTO xdmResp1 =(KnXDMGroupStatsRespDTO)obj;
                knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                List<KnGroupStatsResponse> DeviceTypes2 = new ArrayList<>();
                if (xdmStatus == 0) {
                    util.populateXdmResp(response, xdmResp);
                    List<KnCORPGroupStatsRespDTO> groupStats = xdmResp1.getGroupStats();
                    knLogger.debug("groupStats  ",groupStats);
                    for (KnCORPGroupStatsRespDTO groupStat : groupStats) {
                        KnCorpGroupStatsDTO gpStats = groupStat.getGroupStats();
                        KnGroupStats knGroupStats=new KnGroupStats();

                        KnGroupStatsResponse  knGroupStatsResponse = new KnGroupStatsResponse();
                        knLogger.debug("groupStat  ",groupStat);
                        knGroupStatsResponse.setGroupType(groupStat.getGroupType());
                        knLogger.debug("knGroupStatsResponse1  ",knGroupStatsResponse);
                        if(null != gpStats.getStdGroups())
                            knGroupStats.setStdGroups(gpStats.getStdGroups());
                        if(null != gpStats.getMcxGroups())
                            knGroupStats.setMcxGroups(gpStats.getMcxGroups());
                        if(null != gpStats.getInteropGroups())
                            knGroupStats.setInteropGroups(gpStats.getInteropGroups());
                        if(null != gpStats.getLargeGroups())
                            knGroupStats.setLargeGroups(gpStats.getLargeGroups());
                        if(null != gpStats.getGroupCount())
                            knGroupStats.setGroupCount(gpStats.getGroupCount());
                        knGroupStatsResponse.setGroupStats(knGroupStats);
                        knLogger.debug("test  ",knGroupStats);

                        knLogger.debug("knGroupStatsResponse  ",knGroupStatsResponse);
                        DeviceTypes2.add(knGroupStatsResponse);
                    }
                    response1.setGroupTypes(DeviceTypes2);
                    knLogger.debug("print response 1 ",response1);
                    response.setGroupStats(response1);
                    knLogger.debug("print response  ",response);
                }
                else {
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
            knLogger.debug(methodName, "Exit point - ");
        }
        return response;
    }

    public KnJsonCorporateFSResponse getCorporateFS(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String CorpId, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE corpRest) throws KnCorpDelegationException {
        final String methodName = "getGroupStats(KnTransactionInfo , KnAuthInfo , String, String, KnInContextIdInfo,,KnConstants.HIERARCHY_TYPE,KnConstants.INTERFACE_TYPE)";
        knLogger.info(methodName, "Entry point mdnList - ", CorpId);
        //KnXDMGroupStatsRequestDTO xdmRequest = new KnXDMGroupStatsRequestDTO(); //KnXDMCorpInfoRequestDTO
        KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
        KnJsonCorporateFSResponse response = new KnJsonCorporateFSResponse();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(CorpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_CORPORATE_FS));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        KnMessage respMsg;

        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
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
            }
            else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value())
            {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMGetCorpFSResponse)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
                KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                KnXDMGetCorpFSResponse xdmResp1 =(KnXDMGetCorpFSResponse)obj;
                knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();

                if (xdmStatus == 0) {
                    util.populateXdmResp(response, xdmResp1);

                    KnCorpGetCorpFSResponse corporateFSInfo= new KnCorpGetCorpFSResponse();
                    corporateFSInfo.setPttRecording(xdmResp1.getCorporateFS().getPttRecording());
                    corporateFSInfo.setDataRecording(xdmResp1.getCorporateFS().getDataRecording());
                    corporateFSInfo.setVideoRecording(xdmResp1.getCorporateFS().getVideoRecording());
                    corporateFSInfo.setSelfDnDPrivilege(xdmResp1.getCorporateFS().getSelfDnDPrivilege());
                    response.setCorporateFSInfo(corporateFSInfo);

                    knLogger.debug("print response  ",response);
                }
                else {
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
            knLogger.debug(methodName, "Exit point - ");
        }
        return response;
    }


    public KnStatusInfo updateCorporateFS(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId, KnJsonCorporateFS corporateFS, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType) throws KnCorpDelegationException {
        final String methodName = "updateCorporateFS(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId, KnJsonCorporateFS corporateFS, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType)";
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorporateFSRequestDTO xdmRequest = new KnXDMCorporateFSRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        knLogger.debug(methodName, "corpId xdmRequest", xdmRequest);

        if (null != corporateFS.getPttRecording()) {
            xdmRequest.setPttRecording(corporateFS.getPttRecording());
            knLogger.debug(methodName, "PttRecording xdmRequest", xdmRequest);

        }
        if (null != corporateFS.getDataRecording()) {
            xdmRequest.setDataRecording(corporateFS.getDataRecording());
            knLogger.debug(methodName, "dataRecording xdmRequest", xdmRequest);
        }
        if (null != corporateFS.getVideoRecording()) {
            xdmRequest.setVideoRecording(corporateFS.getVideoRecording());
            knLogger.debug(methodName, "videoRecording xdmRequest", xdmRequest);
        }
        if (null != corporateFS.getSelfDnDPrivilege()) {
            xdmRequest.setSelfDnDPrivilege(corporateFS.getSelfDnDPrivilege());
        }
        if (null != corporateFS.getLargeAgencyDispatch()) {
            xdmRequest.setLargeAgencyDispatch(corporateFS.getLargeAgencyDispatch());
        }
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPGATE_CORPORATE_FS));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = txnInfo.getMasterListVersionId();
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest xdmRequest:", xdmRequest);
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);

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
    }

    public KnStatusInfo setCATAccessPermission(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String extCorpId, KnInContextIdInfo knInContextIdInfo, String catAccessPermSet, String catAccessPermUpdateTS, KnConstants.INTERFACE_TYPE interfaceType)
            throws KnCorpDelegationException {
        final String methodName = "setCATAccessPermission(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String extCorpId, KnInContextIdInfo knInContextIdInfo, String catAccessPermSet, String catAccessPermUpdateTS)";
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCatPermissionSetRequestDTO xdmRequest = new KnXDMCatPermissionSetRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setExtCorpId(extCorpId);
        knLogger.debug(methodName, "extCorpId xdmRequest", xdmRequest);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPDATE_CAT_PERMISSION_SET));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setCatAccessPermSet(catAccessPermSet);
        xdmRequest.setCatAccessPermUpdateTS(catAccessPermUpdateTS);
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = txnInfo.getMasterListVersionId();
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
        if (knInContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, knInContextIdInfo.getIdType());
            KnStringArray idStrArrList = knInContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest xdmRequest:", xdmRequest);
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - " , xdmResp);
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        String catAccessPermUpdateTSResp = xdmResp.getCatAccessPermUpdateTS();
                        resp.setCatAccessPermUpdateTS(catAccessPermUpdateTSResp);
                        util.populateXdmResp(resp, xdmResp);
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
