/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.xdm;

import com.kodiak.common.commdto.common.KnIdDetailsDTO;
import com.kodiak.common.commdto.common.KnIdDetailsListDTO;
import com.kodiak.common.commdto.request.KnCreateHirarchyRequestDTO;
import com.kodiak.common.commdto.request.KnModifyHierarchyRequestDTO;
import com.kodiak.common.commdto.request.KnXDMAllocateSubscriberRequestDto;
import com.kodiak.common.commdto.request.KnXDMUnAllocateSubscriberRequestDto;
import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegatorUtil;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetails;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.exception.XdmPermanentException;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.exception.XdmTransientException;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CreateHierarchyXdmResponse;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.ErrorCodes;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import io.temporal.activity.Activity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.kodiak.common.resources.KnConstants.IDDETAILSLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

/**
 * Implementation of XDM Activity for corporate hierarchy operations.
 * Sends requests to XDM via RabbitMQ and processes responses.
 *
 */
@Component
public class XdmActivityImpl implements XdmActivity {

    private static final Logger logger = LoggerFactory.getLogger(XdmActivityImpl.class);
    private static final int XDM_PARTIAL_SUCCESS_STATUS = 2;

    private KnQueuInfo xdmCORPQueueInfo;
    private KnQueuInfo xdmCORPWriteQueueInfo;

    public XdmActivityImpl() {
        try {
            // Initialize XDM queue configurations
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

            if (xdmCORPQueueInfo != null) {
                KnGeneralUtil.init(xdmCORPQueueInfo.getBinding_key(), KnXDMConfigLoader.getBrokerDetails());
            }
            if (xdmCORPWriteQueueInfo != null) {
                KnGeneralUtil.init(xdmCORPWriteQueueInfo.getBinding_key(), KnXDMConfigLoader.getBrokerDetails());
            }

        } catch (Exception e) {
            logger.error("[XDM Activity] Failed to initialize XDM queues - Error: {}", e.getMessage(), e);
        }
    }

    @Override
    public KnXDMCorpRespDTO allocateSubscribers(KnXDMAllocateSubscriberRequestDto request) {
        String activityInfo = Activity.getExecutionContext().getInfo().getActivityType();

        int totalAllocateMdns = request.getMdnList() != null
                ? request.getMdnList().stream().mapToInt(d -> d.getMdn() != null ? d.getMdn().size() : 0).sum()
                : 0;
        logger.info("[XDM Activity] Allocate START - CorpId: {}, HierarchyId: {}, MDNs: {}, Activity: {}",
                request.getCorpId(),
                request.getHierarchyId(),
                totalAllocateMdns,
                activityInfo);

        try {
            // Send request to XDM via RabbitMQ
            logger.info("[XDM Activity] Calling sendToXdm for allocate...");
            KnMessage respMsg = sendToXdm(request, true);

            logger.info("[XDM Activity] Received XDM response - CorpId: {}, Status: {}",
                    request.getCorpId(), respMsg.getRespStatus());

            // Process XDM response
            KnXDMCorpRespDTO response = processXdmResponse(request, respMsg);

            logger.info("[XDM Activity] Allocate COMPLETE - CorpId: {}, ResponseStatus: {}, ResponseCode: {}",
                    request.getCorpId(),
                    response.getResponseStatus(),
                    response.getResponseCode());

            return response;

        } catch (XdmTransientException e) {
            logger.warn("[XDM Activity] Transient error (will retry) - CorpId: {}, Error: {}",
                    request.getCorpId(), e.getMessage());
            throw e;

        } catch (XdmPermanentException e) {
            logger.error("[XDM Activity] Permanent error (no retry) - CorpId: {}, Error: {}",
                    request.getCorpId(), e.getMessage(), e);
            throw e;

        } catch (Exception e) {
            logger.error("[XDM Activity] Unexpected error - CorpId: {}, Error: {}, Type: {}",
                    request.getCorpId(), e.getMessage(), e.getClass().getSimpleName(), e);
            throw new XdmTransientException("Unexpected XDM error: " + e.getMessage(),
                    ErrorCodes.XDM_TRANSIENT_ERROR, e);
        }
    }

    @Override
    public KnXDMCorpRespDTO unAllocateSubscribers(KnXDMUnAllocateSubscriberRequestDto request) {
        String activityInfo = Activity.getExecutionContext().getInfo().getActivityType();

        logger.info("[XDM Activity] UnAllocate START - CorpId: {}, HierarchyId: {}, MDNs: {}, Activity: {}",
                request.getCorpId(),
                request.getHierarchyId(),
                request.getMdnList() != null ? request.getMdnList().size() : 0,
                activityInfo);

        try {
            // Send request to XDM via RabbitMQ
            logger.info("[XDM Activity] Calling sendToXdm for unallocate...");
            KnMessage respMsg = sendToXdm(request, true);

            logger.info("[XDM Activity] Received XDM response - CorpId: {}, Status: {}",
                    request.getCorpId(), respMsg.getRespStatus());

            // Process XDM response
            KnXDMCorpRespDTO response = processXdmResponse(request, respMsg);

            logger.info("[XDM Activity] UnAllocate COMPLETE - CorpId: {}, ResponseStatus: {}, ResponseCode: {}",
                    request.getCorpId(),
                    response.getResponseStatus(),
                    response.getResponseCode());

            return response;

        } catch (XdmTransientException e) {
            logger.warn("[XDM Activity] Transient error (will retry) - CorpId: {}, Error: {}",
                    request.getCorpId(), e.getMessage());
            throw e;

        } catch (XdmPermanentException e) {
            logger.error("[XDM Activity] Permanent error (no retry) - CorpId: {}, Error: {}",
                    request.getCorpId(), e.getMessage(), e);
            throw e;

        } catch (Exception e) {
            logger.error("[XDM Activity] Unexpected error - CorpId: {}, Error: {}",
                    request.getCorpId(), e.getMessage(), e);
            throw new XdmTransientException("Unexpected XDM error: " + e.getMessage(),
                    ErrorCodes.XDM_TRANSIENT_ERROR, e);
        }
    }

    @Override
    public KnXDMCorpRespDTO deleteHierarchy(String corpId, List<String> removedHierarchy) {
        String activityInfo = Activity.getExecutionContext().getInfo().getActivityType();

        logger.info("[XDM Activity] DeleteHierarchy START - CorpId: {}, RemovedHierarchyCount: {}, Activity: {}",
                corpId,
                removedHierarchy != null ? removedHierarchy.size() : 0,
                activityInfo);

        try {
            KnCreateHirarchyRequestDTO xdmRequest = new KnCreateHirarchyRequestDTO();
            xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
            xdmRequest.setCorpId(corpId);
            List<String> ids = removedHierarchy != null ? removedHierarchy : List.of();
            xdmRequest.setRemovedHierarchy(ids);
            String operationType = String.valueOf(KnConstants.OPERATION_ID_DELETE_HIERARCHY);
            xdmRequest.setOperationType(operationType);
            xdmRequest.setVersion(CORP_SOAP_VERSION);

            logger.info("[XDM Activity] DeleteHierarchy payload - CorpId: {}, OperationType: {}, RemovedHierarchyCount: {}, FirstId: {}",
                    corpId, operationType, ids.size(), ids.isEmpty() ? "none" : ids.get(0));

            KnMessage respMsg = sendToXdm(xdmRequest, true);

            logger.info("[XDM Activity] Received XDM response - CorpId: {}, Status: {}",
                    corpId, respMsg.getRespStatus());

            KnXDMCorpRespDTO response = processXdmResponse(xdmRequest, respMsg);
            ensureTerminalSuccess(response, "DeleteHierarchy", corpId);

            logger.info("[XDM Activity] DeleteHierarchy COMPLETE - CorpId: {}, ResponseStatus: {}, ResponseCode: {}",
                    corpId,
                    response.getResponseStatus(),
                    response.getResponseCode());

            return response;

        } catch (XdmTransientException e) {
            logger.warn("[XDM Activity] Transient error (will retry) - CorpId: {}, Error: {}",
                    corpId, e.getMessage());
            throw e;

        } catch (XdmPermanentException e) {
            logger.error("[XDM Activity] Permanent error (no retry) - CorpId: {}, Error: {}",
                    corpId, e.getMessage(), e);
            throw e;

        } catch (Exception e) {
            logger.error("[XDM Activity] Unexpected error - CorpId: {}, Error: {}, Type: {}",
                    corpId, e.getMessage(), e.getClass().getSimpleName(), e);
            throw new XdmTransientException("Unexpected XDM error: " + e.getMessage(),
                    ErrorCodes.XDM_TRANSIENT_ERROR, e);
        }
    }

    /**
     * Sends request to XDM via RabbitMQ messaging framework.
     * Similar to delegator's getRespMsg() method.
     */
    private KnMessage sendToXdm(Object request, boolean isWriteQueue) {
        try {
            // Always use write queue for consistency (like delegator does post-upgrade)
            KnQueuInfo queueInfo = xdmCORPWriteQueueInfo;

            if (queueInfo == null) {
                logger.error("[XDM Activity] XDM write queue not configured - this is a critical error");
                throw new XdmPermanentException("XDM write queue not configured", ErrorCodes.XDM_CONFIG_ERROR);
            }

            logger.info("[XDM Activity] Sending to XDM - Queue: {}, Request: {}",
                    queueInfo.getQueuename(), request.getClass().getSimpleName());

            // Send request via messaging framework (like delegator's getRespMsg)
            // Parameters: request object, sync=true, queue info, response class
            KnMessage respMsg = KnGeneralUtil.constructRmqMessage(request, true, queueInfo, KnMessage.class);

            if (respMsg == null) {
                logger.error("[XDM Activity] XDM returned null response");
                throw new XdmTransientException("XDM returned null response", ErrorCodes.XDM_TRANSIENT_ERROR);
            }

            logger.info("[XDM Activity] Received response from XDM - Status: {}", respMsg.getRespStatus());
            return respMsg;

        } catch (XdmPermanentException | XdmTransientException e) {
            throw e;
        } catch (KnMessageException e) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(e.getErrorCode())) {
                throw new XdmTransientException("XDM request timeout - will retry", ErrorCodes.XDM_TIMEOUT, e);
            }
            throw new XdmTransientException("XDM messaging framework error: " + e.getMessage(),
                    ErrorCodes.MSG_FRAMEWORK_ERROR, e);
        } catch (Exception e) {
            logger.error("[XDM Activity] Failed to send to XDM - Error: {}, Type: {}",
                    e.getMessage(), e.getClass().getSimpleName(), e);
            throw new XdmTransientException("Failed to communicate with XDM: " + e.getMessage(),
                    ErrorCodes.XDM_TRANSIENT_ERROR, e);
        }
    }

    /**
     * Processes XDM response and converts to KnXDMCorpRespDTO.
     * Similar to delegator's response processing logic.
     */
    private KnXDMCorpRespDTO processXdmResponse(Object request, KnMessage respMsg) {
        int status = respMsg.getRespStatus().value();

        if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
            throw new XdmTransientException("XDM request timeout - will retry", ErrorCodes.XDM_TIMEOUT);
        }

        if (status != KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
            logger.error("[XDM Activity] XDM messaging failure - Status: {}", status);
            throw new XdmTransientException("XDM messaging failed with status: " + status,
                    ErrorCodes.UNKNOWN_MSG_STATUS);
        }

        Object payload = respMsg.getPayLoad();

        if (!(payload instanceof KnXDMCorpRespDTO)) {
            logger.error("[XDM Activity] Unexpected response type - Expected: KnXDMCorpRespDTO, Got: {}",
                    payload != null ? payload.getClass().getSimpleName() : "null");
            throw new XdmTransientException("Invalid response type from XDM", ErrorCodes.INVALID_PAYLOAD_TYPE);
        }

        KnXDMCorpRespDTO xdmResponse = (KnXDMCorpRespDTO) payload;

        logger.debug("[XDM Activity] XDM response - ResponseStatus: {}, ResponseCode: {}",
                xdmResponse.getResponseStatus(),
                xdmResponse.getResponseCode());

        // Check XDM-level response status
        int xdmStatus = xdmResponse.getResponseStatus();
        if (xdmStatus != KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
            logger.warn("[XDM Activity] XDM returned non-success status - Status: {}, Code: {}, Message: {}",
                    xdmStatus,
                    xdmResponse.getResponseCode(),
                    xdmResponse.getResponseMessage());
            // Note: We still return the response, let the workflow decide how to handle partial failures
        }

        return xdmResponse;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Sends a Create Hierarchy request to XDM for the given corpId and idDetailsList.</p>
     *
     * <p>TODO: Implement full XDM integration for Create Hierarchy.
     * Steps to follow (same pattern as allocateSubscribers):
     * 1. Build the XDM create-hierarchy request payload from
     * {@code request.getCorpId()} and {@code request.getIdDetailsList()}
     * 2. Send it to XDM via RabbitMQ using {@link #sendToXdm(Object, boolean)}
     * 3. Parse the XDM response and map it to {@link CreateHierarchyXdmResponse}
     * 4. Throw {@link XdmPermanentException} for permanent errors (e.g. invalid corpId) — no retry
     * 5. Throw {@link XdmTransientException} for transient errors — Temporal will retry automatically
     * </p>
     */
    @Override
    public CreateHierarchyXdmResponse createHierarchyInXdm(CorpHierarchyRequest request) {
        String activityInfo = Activity.getExecutionContext().getInfo().getActivityType();

        logger.info("[XDM Activity] CreateHierarchy START - CorpId: {}, TxnId: {}, Activity: {}",
                request.getCorpId(),
                request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A",
                activityInfo);

        try {
            CreateHierarchyXdmResponse response = new CreateHierarchyXdmResponse();

            KnCreateHirarchyRequestDTO payload = constructHierarchyPayload(request.getIdDetailsList(), request.getCorpId());

            KnMessage respMsg = sendToXdm(payload, true);

            logger.info("[XDM Activity] Received XDM response - CorpId: {}, Status: {}",
                    request.getCorpId(), respMsg.getRespStatus());

            // Process XDM response
            KnXDMCorpRespDTO xdmResponse = processXdmResponse(request, respMsg);
            ensureTerminalSuccess(xdmResponse, "CreateHierarchy", request.getCorpId());

            KnIdDetailsListDTO idDetailsListDTO = null;
            if (xdmResponse.getCustomParamMap() != null) {
                Object idDetails = xdmResponse.getCustomParamMap().get(IDDETAILSLIST);
                if (idDetails instanceof KnIdDetailsListDTO) {
                    idDetailsListDTO = (KnIdDetailsListDTO) idDetails;
                }
            }

            if (idDetailsListDTO == null) {
                throw new XdmTransientException("CreateHierarchy response missing idDetailsList",
                        ErrorCodes.INVALID_PAYLOAD_TYPE);
            }

            KnJsonIdDetailsList createHierResponse = createHierarchyResponsePopulation(idDetailsListDTO);

            // Merge admins from the original request into the XDM response
            // (XDM does not return admins — they are a user-input concept)
            mergeAdminsFromRequest(createHierResponse, request.getIdDetailsList());

            response.setCorpId(request.getCorpId());
            response.setIdDetailsList(createHierResponse);
            response.setCode(xdmResponse.getResponseCode());
            response.setMessage(xdmResponse.getResponseMessage());
            return response;

        } catch (XdmPermanentException e) {
            logger.error("[XDM Activity] CreateHierarchy PERMANENT FAILURE - CorpId: {}, TxnId: {}, Error: {}",
                    request.getCorpId(),
                    request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A",
                    e.getMessage());
            throw e; // Temporal will NOT retry

        } catch (Exception e) {
            logger.error("[XDM Activity] CreateHierarchy TRANSIENT FAILURE - CorpId: {}, TxnId: {}, Error: {}",
                    request.getCorpId(),
                    request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A",
                    e.getMessage(), e);
            throw new XdmTransientException("CreateHierarchy XDM call failed: " + e.getMessage(),
                    ErrorCodes.XDM_TRANSIENT_ERROR, e);
        }
    }

    @Override
    public KnXDMCorpRespDTO modifyHierarchyInXdm(CorpHierarchyRequest request) {
        String activityInfo = Activity.getExecutionContext().getInfo().getActivityType();

        logger.info("[XDM Activity] ModifyHierarchy START - CorpId: {}, TxnId: {}, Activity: {}",
                request.getCorpId(),
                request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A",
                activityInfo);

        try {
            KnModifyHierarchyRequestDTO payload = constructModifyHierarchyPayload(request);

            KnMessage respMsg = sendToXdm(payload, true);

            logger.info("[XDM Activity] Received XDM response - CorpId: {}, Status: {}",
                    request.getCorpId(), respMsg.getRespStatus());

            KnXDMCorpRespDTO xdmResponse = processXdmResponse(payload, respMsg);
            ensureTerminalSuccess(xdmResponse, "ModifyHierarchy", request.getCorpId());

            logger.info("[XDM Activity] ModifyHierarchy COMPLETE - CorpId: {}, ResponseStatus: {}, ResponseCode: {}",
                    request.getCorpId(),
                    xdmResponse.getResponseStatus(),
                    xdmResponse.getResponseCode());

            return xdmResponse;

        } catch (XdmPermanentException e) {
            logger.error("[XDM Activity] ModifyHierarchy PERMANENT FAILURE - CorpId: {}, TxnId: {}, Error: {}",
                    request.getCorpId(),
                    request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A",
                    e.getMessage());
            throw e;

        } catch (Exception e) {
            logger.error("[XDM Activity] ModifyHierarchy TRANSIENT FAILURE - CorpId: {}, TxnId: {}, Error: {}",
                    request.getCorpId(),
                    request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A",
                    e.getMessage(), e);
            throw new XdmTransientException("ModifyHierarchy XDM call failed: " + e.getMessage(),
                    ErrorCodes.XDM_TRANSIENT_ERROR, e);
        }
    }

    private void ensureTerminalSuccess(KnXDMCorpRespDTO xdmResponse, String operation, String corpId) {
        if (xdmResponse == null) {
            throw new XdmTransientException(operation + " XDM response was null", ErrorCodes.XDM_TRANSIENT_ERROR);
        }

        int responseStatus = xdmResponse.getResponseStatus();
        if (responseStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
            return;
        }

        classifyAndThrowFailure(xdmResponse, operation, corpId);
    }

    private void classifyAndThrowFailure(KnXDMCorpRespDTO xdmResponse, String operation, String corpId) {
        String responseCode = safeResponseCode(xdmResponse.getResponseCode());
        String responseMessage = safeResponseMessage(xdmResponse.getResponseMessage());

        if (isPermanentResponseCode(responseCode) || hasOnlyPermanentFailureDetails(xdmResponse.getFailureDetails())) {
            throw new XdmPermanentException(
                    operation + " failed - XDM Code: " + responseCode + ", Message: " + responseMessage,
                    responseCode
            );
        }

        if (isTransientResponseCode(responseCode) || isTransientMessage(responseMessage)) {
            throw new XdmTransientException(
                    operation + " failed - XDM Code: " + responseCode + ", Message: " + responseMessage,
                    responseCode
            );
        }

        logger.warn("[XDM Activity] Unclassified XDM failure - Operation: {}, CorpId: {}, ResponseStatus: {}, Code: {}, Message: {}",
                operation,
                corpId,
                xdmResponse.getResponseStatus(),
                responseCode,
                responseMessage);

        throw new XdmTransientException(
                operation + " failed - XDM Code: " + responseCode + ", Message: " + responseMessage,
                ErrorCodes.UNCLASSIFIED_ERROR
        );
    }

    private boolean isPermanentResponseCode(String responseCode) {
        return responseCode != null && ErrorCodes.PERMANENT_ERROR_CODES.contains(responseCode);
    }

    private boolean isTransientResponseCode(String responseCode) {
        return responseCode != null && ErrorCodes.TRANSIENT_ERROR_CODES.contains(responseCode);
    }

    private boolean isTransientMessage(String responseMessage) {
        if (responseMessage == null || responseMessage.trim().isEmpty()) {
            return false;
        }
        String lowerMessage = responseMessage.toLowerCase();
        return ErrorCodes.TRANSIENT_MESSAGE_KEYWORDS.stream().anyMatch(lowerMessage::contains);
    }

    private boolean hasOnlyPermanentFailureDetails(Collection<KnXDMFailureRespDTO> failureDetails) {
        if (failureDetails == null || failureDetails.isEmpty()) {
            return false;
        }

        for (KnXDMFailureRespDTO failureDetail : failureDetails) {
            if (failureDetail == null) {
                continue;
            }
            String failureCode = failureDetail.getFcode();
            if (failureCode == null || failureCode.trim().isEmpty()) {
                return false;
            }
            if (!ErrorCodes.PERMANENT_ERROR_CODES.contains(failureCode)) {
                return false;
            }
        }
        return true;
    }

    private String safeResponseCode(String responseCode) {
        return responseCode != null && !responseCode.trim().isEmpty()
                ? responseCode
                : ErrorCodes.UNCLASSIFIED_ERROR;
    }

    private String safeResponseMessage(String responseMessage) {
        return responseMessage != null && !responseMessage.trim().isEmpty()
                ? responseMessage
                : "No details available";
    }

    private KnCreateHirarchyRequestDTO constructHierarchyPayload(KnJsonIdDetailsListRequest idDetailsList, String corpId) {
        KnCreateHirarchyRequestDTO xdmRequest = new KnCreateHirarchyRequestDTO();
        xdmRequest.setClientType(com.kodiak.common.resources.KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_HIRARCHY));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        KnIdDetailsListDTO knIdDetailsListRequestDTO1 = convertToKnIdDetailsListRequestDTO(idDetailsList);
        xdmRequest.setIdDetailsListDTO(knIdDetailsListRequestDTO1);
        return xdmRequest;
    }

    private KnModifyHierarchyRequestDTO constructModifyHierarchyPayload(CorpHierarchyRequest request) {
        if (request == null || request.getModifyHierarchyRequest() == null) {
            throw new XdmPermanentException("ModifyHierarchy request payload is missing", ErrorCodes.INVALID_PAYLOAD_TYPE);
        }

        KnModifyHierarchyRequestDTO xdmRequest = KnCorpDelegatorUtil
                .convertHierarchyToKnIdDetailsListRequestDTO(request.getModifyHierarchyRequest());
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(request.getCorpId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_EDIT_HIERARCHY));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setModifiedIdDetails(KnCorpDelegatorUtil.convertToModifiedDetailsRequestDTO(request.getModifiedIdDetails()));
        return xdmRequest;
    }

    public static KnIdDetailsListDTO convertToKnIdDetailsListRequestDTO(KnJsonIdDetailsListRequest idDetailsList) {
        String methodName = "convertToKnIdDetailsListRequestDTO(idDetailsList)";

        if (idDetailsList == null || idDetailsList.getIdDetails() == null || idDetailsList.getIdDetails().length == 0) {
            return null;
        }

        KnIdDetailsListDTO dto = new KnIdDetailsListDTO();
        KnJsonIdDetailsRequest[] jsonDetailsArr = idDetailsList.getIdDetails();
        KnIdDetailsDTO[] dtoArr = new KnIdDetailsDTO[jsonDetailsArr.length];

        int outerIndex = 0;
        for (KnJsonIdDetailsRequest json : jsonDetailsArr) {
            if (json == null) {
                continue;
            }

            KnIdDetailsDTO idDto = new KnIdDetailsDTO();

            // idKey / idType are ints in DTO
            if (json.getIdKey() != null && !json.getIdKey().trim().isEmpty()) {
                idDto.setIdKey(Integer.parseInt(json.getIdKey().trim()));
            }
            if (json.getExtId() != null && !json.getExtId().trim().isEmpty()) {
                idDto.setExtId(json.getExtId());
            }
            if (json.getIdName() != null && !json.getIdName().trim().isEmpty()) {
                idDto.setIdName(json.getIdName());
            }
            if (json.getIdType() != null && !json.getIdType().trim().isEmpty()) {
                idDto.setIdType(Integer.parseInt(json.getIdType().trim()));
            }

            if (json.getAlias() != null && !json.getAlias().trim().isEmpty()) {
                idDto.setAlias(json.getAlias());
            }

            if (json.getStatus() != null && !json.getStatus().trim().isEmpty()) {
                idDto.setStatus(json.getStatus());
            }
            List<String> geoCodeList = json.getGeoCode();
            if (geoCodeList != null && !geoCodeList.isEmpty()) {
                idDto.setGeoCode(geoCodeList);
            }
            // nested children
            KnJsonIdDetailsListRequest inner = json.getIdDetailsList();
            KnIdDetailsListDTO innerDto = convertToKnIdDetailsListRequestDTO(inner);
            if (innerDto != null) {
                idDto.setIdDetailsListDto(innerDto);
            }

            dtoArr[outerIndex++] = idDto;
        }

        // Trim null slots if any were skipped
        if (outerIndex != dtoArr.length) {
            KnIdDetailsDTO[] trimmed = new KnIdDetailsDTO[outerIndex];
            System.arraycopy(dtoArr, 0, trimmed, 0, outerIndex);
            dtoArr = trimmed;
        }
        dto.setIdDetailsDto(dtoArr);
        return dto;
    }

    public KnJsonIdDetailsList createHierarchyResponsePopulation(KnIdDetailsListDTO idDetailsListDTO) {
        String methodName = "createHierarchyResponsePopulation(KnIdDetailsListDTO)";
        if (idDetailsListDTO == null) {
            return null;
        }

        KnIdDetailsDTO[] idDetailsListDTOArr = idDetailsListDTO.getIdDetailsDto();
        if (idDetailsListDTOArr == null || idDetailsListDTOArr.length == 0) {
            return null;
        }

        KnJsonIdDetailsList idDetailsList = new KnJsonIdDetailsList();
        KnJsonIdDetails[] idDetailsArr = new KnJsonIdDetails[idDetailsListDTOArr.length];
        int index = 0;

        for (KnIdDetailsDTO idDetailsDTO : idDetailsListDTOArr) {
            if (idDetailsDTO == null) continue;

            KnJsonIdDetails idDetails = new KnJsonIdDetails();
            idDetails.setExtId(idDetailsDTO.getExtId());
            idDetails.setIdKey(idDetailsDTO.getHierarchyId() != null ?
                    idDetailsDTO.getHierarchyId() : String.valueOf(idDetailsDTO.getIdKey()));
            idDetails.setIdName(idDetailsDTO.getIdName());
            idDetails.setIdType(String.valueOf(idDetailsDTO.getIdType()));

            if (idDetailsDTO.getIdType() == Integer.valueOf(ID_TYPE_CONSTANT_TYPE1)) {
                idDetails.setStandAlone(String.valueOf(idDetailsDTO.getStandAlone() == 0));
            }

            if (idDetailsDTO.getSegmentIndicator() != null) {
                idDetails.setSegmentIndicator(idDetailsDTO.getSegmentIndicator());
            }
            idDetails.setGeoCode(idDetailsDTO.getGeoCode());

            // Recursive call for children
            KnJsonIdDetailsList childList = createHierarchyResponsePopulation(
                    idDetailsDTO.getIdDetailsListDto());
            idDetails.setIdDetailsList(childList);

            idDetailsArr[index++] = idDetails;
        }

        idDetailsList.setIdDetails(idDetailsArr);
        return idDetailsList;
    }

    /**
     * Merges admin info from the original request into the XDM response.
     * XDM does not return admins — they are a user-input concept that must be carried through.
     * Matching is done by idName (hierarchy node name) between request and response nodes.
     */
    private void mergeAdminsFromRequest(KnJsonIdDetailsList response, KnJsonIdDetailsListRequest request) {
        if (response == null || response.getIdDetails() == null || request == null || request.getIdDetails() == null) {
            return;
        }
        // Build a map of idName -> admins from the request (recursive)
        Map<String, List<com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAdminDTO>> adminMap = new HashMap<>();
        collectAdminsFromRequest(request, adminMap);

        // Apply admins to the response nodes (recursive)
        applyAdminsToResponse(response, adminMap);
    }

    /**
     * Recursively collects admins from request nodes into a map keyed by idName.
     */
    private void collectAdminsFromRequest(KnJsonIdDetailsListRequest requestList,
                                          Map<String, List<com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAdminDTO>> adminMap) {
        if (requestList == null || requestList.getIdDetails() == null) {
            return;
        }
        for (KnJsonIdDetailsRequest reqDetail : requestList.getIdDetails()) {
            if (reqDetail == null) continue;
            if (reqDetail.getIdName() != null && reqDetail.getAdmins() != null && !reqDetail.getAdmins().isEmpty()) {
                List<com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAdminDTO> convertedAdmins = new ArrayList<>();
                for (com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonAdminDTO reqAdmin : reqDetail.getAdmins()) {
                    com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAdminDTO respAdmin = new com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAdminDTO();
                    respAdmin.setUserId(reqAdmin.getUserId());
                    respAdmin.setRole(reqAdmin.getRole());
                    convertedAdmins.add(respAdmin);
                }
                adminMap.put(reqDetail.getIdName(), convertedAdmins);
            }
            // Recurse into children
            collectAdminsFromRequest(reqDetail.getIdDetailsList(), adminMap);
        }
    }

    /**
     * Recursively applies admins from the map to matching response nodes by idName.
     */
    private void applyAdminsToResponse(KnJsonIdDetailsList responseList,
                                       Map<String, List<com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAdminDTO>> adminMap) {
        if (responseList == null || responseList.getIdDetails() == null) {
            return;
        }
        for (KnJsonIdDetails respDetail : responseList.getIdDetails()) {
            if (respDetail == null) continue;
            if (respDetail.getIdName() != null && adminMap.containsKey(respDetail.getIdName())) {
                respDetail.setAdmins(adminMap.get(respDetail.getIdName()));
            }
            // Recurse into children
            applyAdminsToResponse(respDetail.getIdDetailsList(), adminMap);
        }
    }


}

