/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import com.kodiak.common.commdto.common.KnXDMDeviceAddlInfoDTO;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.request.KnXDMCorpInfoRequestDTO;
import com.kodiak.common.commdto.response.KnXDMDeviceDetailsRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnDeviceInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import com.kodiak.common.commdto.response.KnDeviceDetailsDTO;
import com.kodiak.common.commdto.response.KnXDMDeviceListRespDTO;

import java.util.*;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

public class KnCorpDeviceMgmtXDMDelegator {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpDeviceMgmtXDMDelegator.class);
    KnQueuInfo xdmCORPQueueInfo = null;
    KnQueuInfo xdmCORPWriteQueueInfo = null;
    private KnCorpServiceError errorMapperUtil;
    private KnCorpDelegatorUtil util;

    public KnCorpDeviceMgmtXDMDelegator() {
    }

    public KnCorpDeviceMgmtXDMDelegator(KnCorpServiceError errorMapper) {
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

    public KnJsonGetDeviceListResponse getDeviceList(KnTransactionInfo txnInfo,
                                                     KnAuthInfo authInfo, Map<String, String> headerMap,
                                                     String corpId, Integer filterType, Integer nextToken, Integer fetchSize) throws KnCorpDelegationException {
        final String methodName = "getDeviceListDelegator()";
        KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_DEVICELIST));
        xdmRequest.setCorpId(corpId);
        xdmRequest.setFilterType(filterType);
        xdmRequest.setNextToken(nextToken);
        xdmRequest.setFetchSize(fetchSize);
        KnMessage respMsg;
        KnJsonGetDeviceListResponse deviceListResponse = new KnJsonGetDeviceListResponse();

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
                if (!(obj instanceof KnXDMDeviceListRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMDeviceListRespDTO xdmDeviceListResponse = (KnXDMDeviceListRespDTO) obj;

                int xdmStatus = xdmDeviceListResponse.getResponseStatus();
                if (xdmStatus == 0) {
                    util.populateXdmResp(deviceListResponse, xdmDeviceListResponse);
                    List<KnDeviceDetailsDTO> deviceInfoList = xdmDeviceListResponse.getDeviceInfoList();
                    if (deviceInfoList != null) {
                        KnDeviceInfoList jsonDeviceInfoList = new KnDeviceInfoList();
                        List<KnDeviceInfo> deviceInfo = new ArrayList<>();
                        for (KnDeviceDetailsDTO deviceList : deviceInfoList) {
                            KnDeviceInfo jsonDeviceInfo = new KnDeviceInfo();
                            jsonDeviceInfo.setDeviceId(deviceList.getDeviceId());
                            jsonDeviceInfo.setDeviceName(deviceList.getDeviceName());
                            jsonDeviceInfo.setDeviceSubscrMdn(deviceList.getDeviceSubscrMdn());
                            jsonDeviceInfo.setDeviceType(deviceList.getDeviceType());
                            jsonDeviceInfo.setUgwInterop(deviceList.getUgwInterop());
                            jsonDeviceInfo.setDeviceAddlInfo(deviceList.getDeviceAddlInfo());
                            deviceInfo.add(jsonDeviceInfo);
                        }
                        jsonDeviceInfoList.setDeviceInfo(deviceInfo);
                        deviceListResponse.setDeviceInfoList(jsonDeviceInfoList);
                    }
                    deviceListResponse.setCount(String.valueOf((xdmDeviceListResponse.getCount())));
                } else {
                    knLogger.error(methodName, "Processing Failure response from XDM Server");
                    util.populateFailureDetails(deviceListResponse, xdmDeviceListResponse);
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
            knLogger.debug(methodName, "Exit deviceListResponse", deviceListResponse);
        }

        return deviceListResponse;
    }

    public KnJsonDeviceInfoResponse getDeviceDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, KnInContextIdInfo inContextIdInfo, String deviceId, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE corpRest) throws KnCorpDelegationException {
        final String methodName = "getDeviceDetails(KnTransactionInfo , KnAuthInfo , String, KnInContextIdInfo, String, KnSubsProperty, KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, " Entry point mdnList - ", deviceId);
        KnDeviceInfoResponse resp = new KnDeviceInfoResponse();
        KnJsonDeviceInfoResponse response = new KnJsonDeviceInfoResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        if(null!=deviceId) {
            xdmRequest.setDeviceId(deviceId);
        }
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_DEVICEINFO));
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
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMDeviceDetailsRespDTO) {
                    KnXDMDeviceDetailsRespDTO xdmResp = (KnXDMDeviceDetailsRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp((KnStatusInfo) response, xdmResp);
                        KnDeviceDetailsDTO deviceInfo = xdmResp.getDeviceInfo();
                        if(deviceInfo != null && deviceInfo.getDeviceId() != null) {
                            knLogger.debug(methodName, "Processing XDM Server response deviceInfo- ", deviceInfo.toString());
                            resp.setDeviceId(deviceInfo.getDeviceId());
                            resp.setDeviceType(deviceInfo.getDeviceType());
                            if(deviceInfo.getDeviceName() != null)
                            resp.setDeviceName(deviceInfo.getDeviceName());
                            if(deviceInfo.getDeviceSubscrMdn() != null)
                            resp.setDeviceSubscrMdn(deviceInfo.getDeviceSubscrMdn());
                            resp.setUgwInterop(deviceInfo.getUgwInterop());
                        }
                        KnXDMDeviceAddlInfoDTO deviceAddlnInfo = xdmResp.getDeviceAddlInfo();
                        KnJsonDeviceAddlInfoResponse deviceAddlInfoResponse = new KnJsonDeviceAddlInfoResponse();
                        if (deviceAddlnInfo != null) {
                            knLogger.debug(methodName, "Processing XDM Server response deviceAddlnInfo- ", deviceAddlnInfo.toString());
                            if (deviceAddlnInfo.getDeviceIMEI1() != null)
                                deviceAddlInfoResponse.setDeviceIMEI1(deviceAddlnInfo.getDeviceIMEI1());
                            if (deviceAddlnInfo.getDeviceIMEI2() != null)
                                deviceAddlInfoResponse.setDeviceIMEI2(deviceAddlnInfo.getDeviceIMEI2());
                            if (deviceAddlnInfo.getDeviceInfo() != null)
                                deviceAddlInfoResponse.setDeviceInfo(deviceAddlnInfo.getDeviceInfo());
                            if (deviceAddlnInfo.getDeviceSerialNo() != null)
                                deviceAddlInfoResponse.setDeviceSerialNo(deviceAddlnInfo.getDeviceSerialNo());
                            if (deviceAddlnInfo.getDeviceVersion() != null)
                                deviceAddlInfoResponse.setDeviceVersion(deviceAddlnInfo.getDeviceVersion());
                        }
                        resp.setDeviceAddlInfo(deviceAddlInfoResponse);
                        response.setDeviceInfo(resp);
                        if(deviceInfo == null){
                            response.setMessage("Requested DeviceId Information not found");
                        }
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnJsonDeviceInfoResponse) response, xdmResp);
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
        knLogger.debug(methodName, "Sending resp ", resp);
        return response;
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
