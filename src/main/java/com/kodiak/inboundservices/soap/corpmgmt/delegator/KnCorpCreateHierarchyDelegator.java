/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import com.kodiak.common.commdto.common.KnIdDetailsListDTO;
import com.kodiak.common.commdto.request.KnCreateHirarchyRequestDTO;
import com.kodiak.common.commdto.request.KnModifyHierarchyRequestDTO;
import com.kodiak.common.commdto.request.KnXDMAllocateSubscriberRequestDto;
import com.kodiak.common.commdto.request.KnXDMCorpInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMUnAllocateSubscriberRequestDto;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMGetRegionsRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnAllocationDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnUnAllocatedDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetRegionsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnCorpCreateHierarchyUtil;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.kodiak.common.resources.KnConstants.IDDETAILSLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CORP_SOAP_VERSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.XDMCORPQ;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.XDMCORPWriteQ;

@Component
public class KnCorpCreateHierarchyDelegator {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpCreateHierarchyDelegator.class);
    com.kodiak.microservices.platform.common.dto.KnQueuInfo xdmCORPQueueInfo = null;
    com.kodiak.microservices.platform.common.dto.KnQueuInfo xdmCORPWriteQueueInfo = null;
    private KnCorpCreateHierarchyUtil util;

    public KnCorpCreateHierarchyDelegator(KnCorpServiceError errorMapper) {
        String methodName = "KnCorpCreateHierarchyDelegator()";
        try {
            xdmCORPQueueInfo = com.kodiak.microservices.platform.common.util.KnMicroServiceUtil.getRmqQDetails(com.kodiak.common.util.KnXDMConfigLoader.getXDM_CORP_1_QUEUE_INFO())
                    .getQueueInfo()
                    .stream()
                    .filter(e -> e.getQueuename().equalsIgnoreCase(XDMCORPQ))
                    .findFirst()
                    .orElse(null);
            xdmCORPWriteQueueInfo = com.kodiak.microservices.platform.common.util.KnMicroServiceUtil.getRmqQDetails(com.kodiak.common.util.KnXDMConfigLoader.getXDM_CORP_1_QUEUE_INFO())
                    .getQueueInfo()
                    .stream()
                    .filter(e -> e.getQueuename().equalsIgnoreCase(XDMCORPWriteQ))
                    .findFirst()
                    .orElse(null);
            KnGeneralUtil.init(xdmCORPQueueInfo.getBinding_key(), com.kodiak.common.util.KnXDMConfigLoader.getBrokerDetails());
            KnGeneralUtil.init(xdmCORPWriteQueueInfo.getBinding_key(), com.kodiak.common.util.KnXDMConfigLoader.getBrokerDetails());
            this.util = com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnCorpCreateHierarchyUtil.class);
        } catch (Exception e) {
            knLogger.fatal(methodName, new com.kodiak.common.exception.KnException("", e.getMessage(), e));
        }
    }


    public ICorpResponseDTO createHirarchy(String corpId, KnJsonIdDetailsListRequest idDetailsList, String txnId) throws KnCorpDelegationException {
        final String methodName = "createHirarchy()";
        knLogger.entry(methodName);
        KnJsonCorpHierarchyResponse resp = new KnJsonCorpHierarchyResponse();
        KnCreateHirarchyRequestDTO xdmRequest = new KnCreateHirarchyRequestDTO();
        xdmRequest.setClientType(com.kodiak.common.resources.KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_HIRARCHY));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setTransactionId(txnId);
        KnIdDetailsListDTO knIdDetailsListRequestDTO1 = KnCorpDelegatorUtil.convertToKnIdDetailsListRequestDTO(idDetailsList);
        xdmRequest.setIdDetailsListDTO(knIdDetailsListRequestDTO1);
        com.kodiak.frameworks.messaging.common.dto.KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest xdmRequest:", xdmRequest);
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO xdmResp) {
                    knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == com.kodiak.common.resources.KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        KnJsonIdDetailsList createHierResponse = util.createHierarchyResponsePopulation((KnIdDetailsListDTO)xdmResp.getCustomParamMap().get(IDDETAILSLIST));
                        resp.setIdDetailsList(createHierResponse);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (com.kodiak.microservices.platform.rabbitmq.common.KnMessageException msgEx) {
            if (com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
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
                    new com.kodiak.common.exception.KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    private com.kodiak.frameworks.messaging.common.dto.KnMessage getRespMsg(Object object, Boolean sync) throws com.kodiak.microservices.platform.rabbitmq.common.KnMessageException {
        knLogger.debug("getRespMsg", "Entered into getRespMsg", KnCorpSoapPropConf.getInstance().isUpgradeCompleted());
        if (KnCorpSoapPropConf.getInstance().isUpgradeCompleted()) {
            return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPWriteQueueInfo, com.kodiak.frameworks.messaging.common.dto.KnMessage.class);
        } else {
            return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPQueueInfo, com.kodiak.frameworks.messaging.common.dto.KnMessage.class);
        }
    }

    public KnStatusInfo deleteHierarchy(String corpId, List<String> removedHierarchy) throws KnCorpDelegationException {
        final String methodName = "deleteHierarchy()";
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();

        KnCreateHirarchyRequestDTO xdmRequest = new KnCreateHirarchyRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setRemovedHierarchy(removedHierarchy);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_HIERARCHY));
        xdmRequest.setVersion(CORP_SOAP_VERSION);

        try {
            KnMessage respMsg = getRespMsg(xdmRequest, true);
            int status = respMsg.getRespStatus().value();

            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO xdmResp) {
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Processing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT, "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while receiving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (com.kodiak.microservices.platform.rabbitmq.common.KnMessageException msgEx) {
            if (com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT, "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new com.kodiak.common.exception.KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    /**
     * <h6>Modifies the hierarchy details for a given corporate ID.</h6>
     *
     * @param corpId        The corporate ID for which the hierarchy details are being modified.
     * @param modifyRequest The request object containing the details of the hierarchy modifications.
     * @return              A `KnStatusInfo` object containing the status of the operation.
     * @throws KnCorpDelegationException If an error occurs during the modification process.
     *
     * This method performs the following steps:
     * 1. Logs the entry point of the method.
     * 2. Converts the modify request into a DTO object.
     * 3. Sends the request to the messaging framework and processes the response.
     * 4. Handles success and failure scenarios based on the response from the server.
     * 5. Throws appropriate exceptions in case of errors.
     */
    public KnStatusInfo modifiedHierarchyDetails(String corpId, KnJsonModifyHierarchyRequest modifyRequest, Map<String, Object> customParam) throws KnCorpDelegationException {
        final String methodName = "modifiedHierarchyDetails()";
        knLogger.info(methodName, "Modifying hierarchy details for corpId: ", corpId);
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();
        KnMessage respMsg;
        try {
            KnModifyHierarchyRequestDTO xdmRequest = KnCorpDelegatorUtil.convertHierarchyToKnIdDetailsListRequestDTO(modifyRequest);
            xdmRequest.setClientType(com.kodiak.common.resources.KnConstants.CLIENT_TYPE_SOAP);
            xdmRequest.setCorpId(corpId);
            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_EDIT_HIERARCHY));
            xdmRequest.setVersion(CORP_SOAP_VERSION);
            xdmRequest.setModifiedIdDetails(KnCorpDelegatorUtil.convertToModifiedDetailsRequestDTO(modifyRequest.getModifiedIdDetails()));
            xdmRequest.setCustomParamMap(customParam);
            knLogger.debug(methodName, "Before call to messaging framework processRequest xdmRequest:", xdmRequest);
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);

            int status = respMsg.getRespStatus().value();
            if (status == com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO xdmResp) {
                    knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == com.kodiak.common.resources.KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        Map<String, Object> additionalInfo = xdmResp.getAdditionalInfo();
                        knLogger.debug(methodName, "Additional Info from XDM Response: ", additionalInfo);
                        util.populateXdmResp(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server, xdmStatus: ", xdmStatus);
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
            return resp;
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new com.kodiak.common.exception.KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
    }

    public KnStatusInfo allocateSubs(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                     KnInContextIdInfo inContextIdInfo, List<KnAllocationDTO> allocateSubs,
                                     KnConstants.INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "allocateSubs(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, List<KnAllocationDTO>, " +
                ", KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point corpid- ", corpId);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMAllocateSubscriberRequestDto xdmRequest = new KnXDMAllocateSubscriberRequestDto();
        for (KnAllocationDTO allocateSubscriber : allocateSubs) {
            xdmRequest.setHierarchyId(allocateSubscriber.getHierarchyId());
            //xdmRequest.setMdnList(allocateSubscriber.getMdnList());
            List<KnXDMAllocateSubscriberRequestDto.KnMdnDetailsDTO> mdnDetailsList = allocateSubscriber.getMdnList().stream()
                    .map(mdn -> {
                        KnXDMAllocateSubscriberRequestDto.KnMdnDetailsDTO dto = new KnXDMAllocateSubscriberRequestDto.KnMdnDetailsDTO();
                        // Map fields from mdn to dto here
                        dto.setGeoCode(mdn.getGeoCode());
                        dto.setMdn(mdn.getMdn());
                        return dto;
                    })
                    .collect(Collectors.toList());
            xdmRequest.setMdnList(mdnDetailsList);
        }
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<>();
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
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_ALLOCATE_SUBSCRIBER));
        //xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);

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

    public KnStatusInfo unAllocateSubs(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                       KnInContextIdInfo inContextIdInfo, List<KnUnAllocatedDTO> unAllocateSubs,
                                       KnConstants.INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "unAllocateSubs(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, List<KnUnAllocatedDTO>, " +
                ", KnConstants.HIERARCHY_TYPE)";
        knLogger.info(methodName, "Entry point corpid- ", corpId);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMUnAllocateSubscriberRequestDto xdmRequest = new KnXDMUnAllocateSubscriberRequestDto();
        for (KnUnAllocatedDTO unAllocateSubscriber : unAllocateSubs) {
            xdmRequest.setHierarchyId(unAllocateSubscriber.getHierarchyId());
            xdmRequest.setMdnList(unAllocateSubscriber.getMdnList());
        }
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<>();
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
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UNALLOCATE_SUBSCRIBER));
        //xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);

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
     * Retrieves regions (geocodes) for a corporation.
     * Supports TWO modes based on whether hierarchyId is provided:
     * 1. If hierarchyId IS provided: Gets regions for specific hierarchy
     * 2. If hierarchyId is null/empty: Gets all regions for corporation
     *
     * @param corpId The corporate ID
     * @param hierarchyId The hierarchy ID (optional - can be null/empty for all regions)
     * @return Response containing geocode list
     */
    public ICorpResponseDTO getRegions(KnTransactionInfo transactionInfo, String corpId, String hierarchyId,
                                       KnConstants.HIERARCHY_TYPE hierarchy_type,
                                       KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getRegions()";
        knLogger.entry(methodName);
        KnJsonGetRegionsResponse resp = new KnJsonGetRegionsResponse();

        KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setHierarchyId(hierarchyId);
        xdmRequest.setHierarchyType(hierarchy_type);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_REGIONS));
        xdmRequest.setTransactionId(transactionInfo.getTxnId());

        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest,true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);

            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Received XDM Server success response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                if (!(obj instanceof KnXDMGetRegionsRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMGetRegionsRespDTO xdmResp = (KnXDMGetRegionsRespDTO) obj;
                knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                    util.populateXdmResp(resp, xdmResp);
                    List<String> geoCodeList = xdmResp.getGeoCodeList();
                    resp.setGeoCodeList(geoCodeList != null ? geoCodeList : new ArrayList<>());
                    resp.setCorpId(corpId);
                    if (hierarchyId != null) resp.setHierarchyId(hierarchyId);
                    util.populateXDMFailureDetails(resp, xdmResp);
                    knLogger.debug(methodName, "Retrieved ", (geoCodeList != null ? geoCodeList.size() : 0), " regions");
                } else {
                    knLogger.error(methodName, "Processing Failure response from XDM Server. ResponseCode: ",
                            xdmResp.getResponseCode());
                    util.populateFailureDetails(resp, xdmResp);
                }
            } else {
                knLogger.error(methodName, "Unexpected Response status while receiving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            return resp;

        } catch (KnMessageException msgEx) {
            knLogger.error(methodName, "KnMessageException occurred - ", msgEx);
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout", msgEx);
            }
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, msgEx.getMessage(), msgEx);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
    }

}
