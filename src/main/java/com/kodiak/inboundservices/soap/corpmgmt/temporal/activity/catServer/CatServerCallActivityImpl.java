/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.catServer;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CatServerRequestDTO;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CatServerResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.util.CatServerActivityUtils;
import io.temporal.activity.Activity;
import io.temporal.failure.ApplicationFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * CAT server activity implementation.
 *
 * Sends a single MDN batch (≤200 MDNs) to the CAT setSubscriberMasterData API.
 * The batch loop lives in the workflow (processCatServerCall); this activity is
 * one atomic HTTP call per invocation.
 *
 * Uses the centralized corpmgmt HTTP client configuration (KnCorpmgmtHttpClientConfiguration)
 * for consistent timeout behavior across all downstream service calls.
 *
 * Failure classification (Temporal retry integration):
 * - TRANSIENT (retryable): HTTP 5xx, network/timeout, transient CAT codes (26501, 24001)
 * - PERMANENT (non-retryable): HTTP 4xx, null/empty input, permanent CAT code (26502)
 */
@Component
public class CatServerCallActivityImpl implements CatServerCallActivity {

    private static final Logger logger = LoggerFactory.getLogger(CatServerCallActivityImpl.class);
    private static final DateTimeFormatter CAT_TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Value("${CAT_SERVER_URL:}")
    private String catServerUrl;

    public CatServerCallActivityImpl(@Qualifier("corpmgmtRestTemplate") RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public CatServerResponseDTO processCatServerCallForAllocateSubs(CorpHierarchyRequest request,
                                                                     List<String> successfulMdns) {
        String activityId = Activity.getExecutionContext().getInfo().getActivityId();
        int attempt = Activity.getExecutionContext().getInfo().getAttempt();

        // PERMANENT: null or empty MDN list — nothing to process, no point retrying
        if (successfulMdns == null || successfulMdns.isEmpty()) {
            logger.error("[CAT Server Activity] Empty/null MDN list - PERMANENT, ActivityId: {}, CorpId: {}",
                    activityId, request.getCorpId());
            throw ApplicationFailure.newNonRetryableFailure(
                    "CAT activity received null or empty MDN list",
                    "CAT_PERMANENT_ERROR"
            );
        }

        logger.info("[CAT Server Activity] Starting - CorpId: {}, TxnId: {}, MDNs: {}, ActivityId: {}, Attempt: {}",
                request.getCorpId(),
                request.getTxnInfo().getTxnId(),
                successfulMdns.size(),
                activityId,
                attempt);

        CatServerRequestDTO requestDTO = new CatServerRequestDTO();
        requestDTO.setCorpId(request.getCorpId());
        if (request.getRequestType() != null && request.getRequestType().equals(CorpHierarchyRequest.RequestType.ALLOCATE_SUBS)) {
            requestDTO.setOperationType("5");
        } else if (request.getRequestType() != null && request.getRequestType().equals(CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS)) {
            requestDTO.setOperationType("6");
        } else {
            logger.error("[CAT Server Activity] Invalid request type - PERMANENT, ActivityId: {}, CorpId: {}, RequestType: {}",
                    activityId, request.getCorpId(), request.getRequestType());
            throw ApplicationFailure.newNonRetryableFailure(
                    "CAT activity received invalid request type: " + request.getRequestType(),
                    "CAT_PERMANENT_ERROR"
            );
        }
        logger.info("[CAT Server Activity] OperationType: {}", requestDTO.getOperationType());
        requestDTO.setSubscriberMdnSet(successfulMdns);
        requestDTO.setSource("CorpService");
        requestDTO.setTimeStamp(LocalDateTime.now().format(CAT_TIMESTAMP_FORMAT));

        CatServerResponseDTO response = callCatApi(catServerUrl, requestDTO, activityId, attempt);
        validateCatResponse(response, activityId, attempt);

        logger.info("[CAT Server Activity] SUCCESS - CorpId: {}, TxnId: {}, ActivityId: {}, Attempt: {}, ErrorCode: {}",
                request.getCorpId(), request.getTxnInfo().getTxnId(),
                activityId, attempt, response.getErrorCode());
        return response;
    }

    /**
     * Calls the CAT REST API via HTTP POST with explicit headers.
     * Errors are translated to typed Temporal ApplicationFailure for correct retry behaviour.
     */
    private CatServerResponseDTO callCatApi(String url, CatServerRequestDTO requestDTO,
                                            String activityId, int attempt) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", MediaType.APPLICATION_JSON_VALUE);
            headers.set("X-Activity-ID", activityId);

            String requestBody = objectMapper.writeValueAsString(requestDTO);
            logger.debug("[CAT Server Activity] POST {} - CorpId: {}, BatchSize: {}, ActivityId: {}, Attempt: {}",
                    url,
                    requestDTO.getCorpId(),
                    requestDTO.getSubscriberMdnSet() != null ? requestDTO.getSubscriberMdnSet().size() : 0,
                    activityId,
                    attempt);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            logger.debug("[CAT Server Activity] Response status: {}, body: {}",
                    response.getStatusCode(), response.getBody());

            if (response.getBody() == null || response.getBody().isBlank()) {
                logger.error("[CAT Server Activity] Empty response body - TRANSIENT, ActivityId: {}, Attempt: {}",
                        activityId, attempt);
                throw ApplicationFailure.newFailure(
                        "CAT API returned empty response body (attempt %d)".formatted(attempt),
                        "CAT_TRANSIENT_FAILURE"
                );
            }

            return objectMapper.readValue(response.getBody(), CatServerResponseDTO.class);

        } catch (ApplicationFailure af) {
            throw af;

        } catch (HttpClientErrorException e) {
            // 4xx — client error, permanent (bad request, auth failure, etc.)
            logger.error("[CAT Server Activity] PERMANENT 4xx - ActivityId: {}, Attempt: {}, Status: {}, Response: {}",
                    activityId, attempt, e.getStatusCode(), e.getResponseBodyAsString());
            throw ApplicationFailure.newNonRetryableFailure(
                    "CAT API client error: HTTP %d - %s".formatted(
                            e.getStatusCode().value(), e.getResponseBodyAsString()),
                    "CAT_PERMANENT_ERROR"
            );

        } catch (HttpServerErrorException e) {
            // 5xx — server error, transient, Temporal will retry
            logger.error("[CAT Server Activity] TRANSIENT 5xx - ActivityId: {}, Attempt: {}, Status: {}, Response: {}",
                    activityId, attempt, e.getStatusCode(), e.getResponseBodyAsString());
            throw ApplicationFailure.newFailure(
                    "CAT API server error: HTTP %d - %s (attempt %d)".formatted(
                            e.getStatusCode().value(), e.getResponseBodyAsString(), attempt),
                    "CAT_TRANSIENT_FAILURE"
            );

        } catch (ResourceAccessException e) {
            // Network/timeout errors — transient, Temporal will retry
            logger.error("[CAT Server Activity] TRANSIENT network/timeout - ActivityId: {}, Attempt: {}, Error: {}",
                    activityId, attempt, e.getMessage());
            throw ApplicationFailure.newFailure(
                    "CAT API network/timeout: %s (attempt %d)".formatted(e.getMessage(), attempt),
                    "CAT_TRANSIENT_FAILURE"
            );

        } catch (Exception e) {
            // Unexpected — treat as transient so Temporal retries
            logger.error("[CAT Server Activity] TRANSIENT unexpected error - ActivityId: {}, Attempt: {}, Error: {}",
                    activityId, attempt, e.getMessage(), e);
            throw ApplicationFailure.newFailure(
                    "CAT API unexpected error: %s (attempt %d)".formatted(e.getMessage(), attempt),
                    "CAT_TRANSIENT_FAILURE"
            );
        }
    }

    /**
     * Validates CAT-specific response error codes.
     * - Null response             → PERMANENT (non-retryable)
     * - Transient codes (26501, 24001) → TRANSIENT (retryable)
     * - Permanent codes (26502)   → PERMANENT (non-retryable)
     * - "00000" / unknown codes   → pass through (caller checks errorCode)
     */
    private void validateCatResponse(CatServerResponseDTO response, String activityId, int attempt) {
        if (response == null) {
            logger.error("[CAT Server Activity] Null response - PERMANENT, ActivityId: {}", activityId);
            throw ApplicationFailure.newNonRetryableFailure(
                    "CAT API returned null response",
                    "CAT_PERMANENT_ERROR"
            );
        }

        String errorCode = response.getErrorCode();
        String errorMessage = response.getErrorMessage();

        if (CatServerActivityUtils.ErrorCodes.getTransientErrorCodes().contains(errorCode)) {
            logger.error("[CAT Server Activity] TRANSIENT CAT error - ActivityId: {}, Attempt: {}, Code: {}, Message: {} - will retry",
                    activityId, attempt, errorCode, errorMessage);
            throw ApplicationFailure.newFailure(
                    "CAT transient error: code=%s, message=%s (attempt %d)".formatted(
                            errorCode, errorMessage, attempt),
                    "CAT_TRANSIENT_FAILURE"
            );
        }

        if (CatServerActivityUtils.ErrorCodes.getPermanentErrorCodes().contains(errorCode)) {
            logger.error("[CAT Server Activity] PERMANENT CAT error - ActivityId: {}, Code: {}, Message: {}",
                    activityId, errorCode, errorMessage);
            throw ApplicationFailure.newNonRetryableFailure(
                    "CAT permanent error: code=%s, message=%s".formatted(errorCode, errorMessage),
                    "CAT_PERMANENT_ERROR"
            );
        }

        logger.debug("[CAT Server Activity] Response validated - ActivityId: {}, ErrorCode: {}", activityId, errorCode);
    }
}

