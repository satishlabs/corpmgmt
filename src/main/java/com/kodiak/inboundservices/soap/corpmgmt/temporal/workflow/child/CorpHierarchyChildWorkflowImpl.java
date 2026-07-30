/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.workflow.child;

import com.kodiak.common.commdto.request.KnXDMAllocateSubscriberRequestDto;
import com.kodiak.common.commdto.request.KnXDMUnAllocateSubscriberRequestDto;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnAllocationDTO;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.authz.AuthzActivity;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.catServer.CatServerCallActivity;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.xdm.XdmActivity;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.config.ProgressConfig;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.dao.KnGridGainJobProgressDao;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.exception.XdmPermanentException;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CatServerRequestDTO;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CatServerResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CatServerWFState;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CreateHierarchyXdmResponse;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.KnAsyncTxnInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkResp;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntityRespObj;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.common.SearchAttributeKey;
import io.temporal.failure.ActivityFailure;
import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.Async;
import io.temporal.workflow.Promise;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;


/**
 * Child workflow implementation for corporate hierarchy operations.
 * <p>
 * Uses separate activities for different services:
 * - XdmActivity: Handles XDM calls for allocate/unallocate
 * - AuthzActivity: Handles authorization checks
 * <p>
 */
public class CorpHierarchyChildWorkflowImpl implements CorpHierarchyChildWorkflow {

    private static final Logger logger = Workflow.getLogger(CorpHierarchyChildWorkflowImpl.class);
    private static final String CORP_SOAP_VERSION = "1.0";
    private static final DateTimeFormatter CAT_TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // Batch processing configuration
    private static final int MAX_PARALLEL_ACTIVITIES = 1;  // Max concurrent XDM activities
    private static final int BATCH_SIZE = 100;  // MDNs per batch
    private static final int DEFAULT_CAT_BATCH_SIZE = 200;

    /**
     * Result holder for XDM processing containing both successful and failed MDNs.
     * Used for downstream processing (AuthZ, CATServer notifications).
     */
    private static class XdmProcessingResult {
        private final List<String> successfulMdns;
        private final List<String> failedMdns;

        public XdmProcessingResult(List<String> successfulMdns, List<String> failedMdns) {
            this.successfulMdns = successfulMdns != null ? successfulMdns : new ArrayList<>();
            this.failedMdns = failedMdns != null ? failedMdns : new ArrayList<>();
        }

        public List<String> getSuccessfulMdns() {
            return successfulMdns;
        }

        public List<String> getFailedMdns() {
            return failedMdns;
        }
    }

    // Search Attribute Keys - typed for safety 
    private static final SearchAttributeKey<String> TXN_ID_KEY = SearchAttributeKey.forKeyword("TxnId");
    private static final SearchAttributeKey<String> CORP_ID_KEY = SearchAttributeKey.forKeyword("AccountId");
    private static final SearchAttributeKey<Long> PROGRESS_KEY = SearchAttributeKey.forLong("Progress");
    private static final SearchAttributeKey<Long> FAILED_COUNT_KEY = SearchAttributeKey.forLong("FailedCount");

    // Status constants 
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_FAILED = "FAILED";

    // Progress configuration instance 
    private final ProgressConfig progressConfig = new ProgressConfig();

    // Track last reported progress to ensure monotonic progress (never goes backward)
    private int lastReportedProgress = 0;

    // Activity stubs - initialized in initializeActivities() 
    private XdmActivity xdmActivity;
    private AuthzActivity authzActivity;
    private CatServerCallActivity catServerCallActivity;

    // Holds the XDM response for CREATE_HIERARCHY, passed to AuthZ downstream
    private CreateHierarchyXdmResponse createHierarchyXdmResponse;

    @Override
    public void executeHierarchyOperation(CorpHierarchyRequest request) {
        String workflowId = Workflow.getInfo().getWorkflowId();
        // log what we received so we can see if requestType/removedHierarchy are missing
        CorpHierarchyRequest.RequestType reqType = request != null ? request.getRequestType() : null;
        int removedCount = (request != null && request.getRemovedHierarchy() != null) ? request.getRemovedHierarchy().size() : -1;
        logger.info("[Hierarchy Child Workflow] Starting - WorkflowId: {}, CorpId: {}, TxnId: {}, Operation: {}, RemovedHierarchySize: {}",
                workflowId,
                request != null ? request.getCorpId() : "null",
                (request != null && request.getTxnInfo() != null) ? request.getTxnInfo().getTxnId() : "null",
                reqType,
                removedCount);

        if (request == null || request.getTxnInfo() == null) {
            logger.error("[Hierarchy Child Workflow] Invalid request: request or txnInfo is null - cannot proceed");
            throw new IllegalArgumentException("CorpHierarchyRequest or txnInfo must not be null");
        }
        if (reqType == null) {
            logger.error("[Hierarchy Child Workflow] request.getRequestType() is null - cannot proceed");
            throw new IllegalArgumentException("CorpHierarchyRequest.requestType must not be null");
        }

        // Initialize activity stubs
        initializeActivities();

        // Set initial Search Attributes with starting progress
        upsertSearchAttributes(
                request.getTxnInfo().getTxnId(),
                request.getCorpId(),
                progressConfig.getStartProgress(ProgressConfig.ProcessingStage.INITIALIZATION),
                0L
        );

        try {
            // Validate operation type - fail fast if invalid
            if (!isValidOperation(request.getRequestType())) {
                logger.error("[Hierarchy Child Workflow] Invalid operation type: {} - Only ALLOCATE_SUBS, UNALLOCATE_SUBS, CREATE_HIERARCHY, MODIFY_HIERARCHY, and DELETE_HIERARCHY supported",
                        request.getRequestType());

                // Update progress to 100% for failed workflow
                updateProgress(String.valueOf(progressConfig.getEndProgress(ProgressConfig.ProcessingStage.FINALIZATION)));

                logFinalSummary(request, STATUS_FAILED);

                throw new IllegalArgumentException("Unsupported operation type: " + request.getRequestType());
            }

            // Update progress after initialization
            updateProgress(String.valueOf(progressConfig.getEndProgress(ProgressConfig.ProcessingStage.INITIALIZATION)));

            // Process XDM operation and get both successful and failed MDNs
            XdmProcessingResult xdmResult = processXdmOperation(request);

            // Update progress after XDM completion
            updateProgress(String.valueOf(progressConfig.getEndProgress(ProgressConfig.ProcessingStage.XDM_PROCESSING)));

            // ALLOCATE_SUBS / UNALLOCATE_SUBS: record 50% checkpoint in GridGain after XDM
            if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                    || request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS) {
                updateSubsGridGainStatus(request, "50",
                        xdmResult.getSuccessfulMdns().size(), xdmResult.getFailedMdns().size(), "",
                        KnAsyncTxnInfoDTO.OperationStatus.RUNNING, "", "after XDM");
            }

            // Update progress after AuthZ completion
            int[] authProgressRange = progressConfig.getProgressRange(ProgressConfig.ProcessingStage.AUTHZ_PROCESSING);

            // Lists to capture per-entity AuthZ results
            List<String> authzSuccessMdns = new ArrayList<>();
            List<String> authzFailedMdns = new ArrayList<>();

            if (isAuthServiceRequired(request)) {
                // Process AuthZ with successful MDNs from XDM (or for DELETE_HIERARCHY, removedHierarchy)
                boolean authzSuccess = processAuthz(request, xdmResult.getSuccessfulMdns(), authzSuccessMdns, authzFailedMdns);
                if (!authzSuccess) {
                    logger.warn("[Hierarchy Child Workflow] AuthZ processing reported failure - CorpId: {}, TxnId: {}, " +
                                    "AuthzSuccessMDNs: {}, AuthzFailedMDNs: {}",
                            request.getCorpId(), request.getTxnInfo().getTxnId(),
                            authzSuccessMdns.size(), authzFailedMdns.size());
                } else {
                    logger.info("[Hierarchy Child Workflow] AuthZ processing succeeded - CorpId: {}, TxnId: {}, " +
                                    "AuthzSuccessMDNs: {}, AuthzFailedMDNs: {}",
                            request.getCorpId(), request.getTxnInfo().getTxnId(),
                            authzSuccessMdns.size(), authzFailedMdns.size());
                }
                updateProgress(String.valueOf(authProgressRange[1]));
            } else {
                // No Auth Service processing needed for this operation type, update progress
                logger.info("[Bulk Workflow] Auth Service processing not required for operation: {}", request.getRequestType());
                updateProgress(String.valueOf(authProgressRange[1]));
            }

            // ALLOCATE_SUBS / UNALLOCATE_SUBS: record 75% checkpoint in GridGain after AuthZ
            if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                    || request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS) {
                int currentSuccess = isAuthServiceRequired(request) ? authzSuccessMdns.size() : xdmResult.getSuccessfulMdns().size();
                int currentFailed = xdmResult.getFailedMdns().size() + (isAuthServiceRequired(request) ? authzFailedMdns.size() : 0);
                updateSubsGridGainStatus(request, "75", currentSuccess, currentFailed, "",
                        KnAsyncTxnInfoDTO.OperationStatus.RUNNING, "", "after AuthZ");
            }

            int[] catServerProgressRange = progressConfig.getProgressRange(ProgressConfig.ProcessingStage.CAT_SERVER_PROCESSING);
            CatServerWFState catServerWFState = null;
            if (isCatServiceRequired(request)) {
                List<String> catInputMdns = isAuthServiceRequired(request) ? authzSuccessMdns : xdmResult.getSuccessfulMdns();
                catServerWFState = processCatServerCall(request, catInputMdns);
                if ("NO_MDNS_TO_PROCESS".equals(catServerWFState.getWfStatus())) {
                    logger.info("[Hierarchy Child Workflow] CAT Server call skipped - CorpId: {}, TxnId: {}, MDNs: 0",
                            request.getCorpId(), request.getTxnInfo().getTxnId());
                } else if (catServerWFState.getFailedCatUploadReqList().isEmpty()) {
                    logger.info("[Hierarchy Child Workflow] CAT Server call succeeded - CorpId: {}, TxnId: {}, SuccessMDNs: {}",
                            request.getCorpId(), request.getTxnInfo().getTxnId(),
                            catServerWFState.getSuccessMdnsUploadList().size());
                } else {
                    logger.warn("[Hierarchy Child Workflow] CAT Server call completed with failures - CorpId: {}, TxnId: {}, SuccessMDNs: {}, FailedMDNs: {}",
                            request.getCorpId(), request.getTxnInfo().getTxnId(),
                            catServerWFState.getSuccessMdnsUploadList().size(),
                            getFailedCatMdns(catServerWFState).size());
                }
                updateProgress(String.valueOf(catServerProgressRange[1]));
            } else {
                // No CAT Service Call needed for this operation type, update progress
                logger.info("[Bulk Workflow] CAT Service processing not required for operation: {}", request.getRequestType());
                updateProgress(String.valueOf(catServerProgressRange[1]));
            }

            List<String> finalSuccessMdns = Collections.emptyList();
            List<String> finalFailedMdns = Collections.emptyList();
            if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                    || request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS) {
                List<String> terminalSuccessMdns = isCatServiceRequired(request)
                        ? (catServerWFState != null ? catServerWFState.getSuccessMdnsUploadList() : Collections.emptyList())
                        : (isAuthServiceRequired(request) ? authzSuccessMdns : xdmResult.getSuccessfulMdns());

                LinkedHashSet<String> failedMdnSet = new LinkedHashSet<>(xdmResult.getFailedMdns());
                if (isAuthServiceRequired(request)) {
                    failedMdnSet.addAll(authzFailedMdns);
                }
                if (isCatServiceRequired(request) && catServerWFState != null) {
                    failedMdnSet.addAll(getFailedCatMdns(catServerWFState));
                }

                LinkedHashSet<String> successMdnSet = new LinkedHashSet<>(terminalSuccessMdns);
                successMdnSet.removeAll(failedMdnSet);

                finalSuccessMdns = new ArrayList<>(successMdnSet);
                finalFailedMdns = new ArrayList<>(failedMdnSet);
            }

            logger.info("[Hierarchy Child Workflow] Processing complete - FinalSuccessfulMDNs: {}, FinalFailedMDNs: {}",
                    request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                            || request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS
                            ? finalSuccessMdns.size() : xdmResult.getSuccessfulMdns().size(),
                    request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                            || request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS
                            ? finalFailedMdns.size() : xdmResult.getFailedMdns().size());


            // Update search attributes with completion status and final progress
            updateProgress(String.valueOf(progressConfig.getEndProgress(ProgressConfig.ProcessingStage.FINALIZATION)));
            try {
                upsertSearchAttributes(
                        request.getTxnInfo().getTxnId(),
                        request.getCorpId(),
                        progressConfig.getEndProgress(ProgressConfig.ProcessingStage.FINALIZATION),
                        request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                                || request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS
                                ? (long) finalFailedMdns.size() : 0L
                );
            } catch (Exception e) {
                logger.warn("[Hierarchy Child Workflow] Failed to upsert search attributes - Error: {}", e.getMessage());
            }

            // Log success summary
            logFinalSummary(request, STATUS_COMPLETED);

            // ALLOCATE_SUBS / UNALLOCATE_SUBS: serialize MDN lists as JSON into filePath,
            // then do final GridGain update at 100%. No CBS required.
            if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                    || request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS) {
                String filePath = buildMdnJsonFilePath(finalSuccessMdns, finalFailedMdns);

                KnAsyncTxnInfoDTO.OperationStatus finalStatus = finalSuccessMdns.isEmpty()
                        ? KnAsyncTxnInfoDTO.OperationStatus.FAILED
                        : KnAsyncTxnInfoDTO.OperationStatus.SUCCESS;

                updateSubsGridGainStatus(request, "100",
                        finalSuccessMdns.size(), finalFailedMdns.size(), filePath,
                        finalStatus, "", "final 100%");

                logger.info("[Hierarchy Child Workflow] Final GridGain update complete - TxnId: {}, " +
                                "Status: {}, SuccessMDNs: {}, FailedMDNs: {}",
                        request.getTxnInfo().getTxnId(), finalStatus,
                        finalSuccessMdns.size(), finalFailedMdns.size());
            }

            markJobSuccessInDb(request);

            logger.info("[Hierarchy Child Workflow] Workflow completed successfully - WorkflowId: {}, TxnId: {}",
                    workflowId, request.getTxnInfo().getTxnId());

        } catch (Exception e) {
            logger.error("[Hierarchy Child Workflow] Workflow failed - WorkflowId: {}, TxnId: {}, Error: {}",
                    workflowId, request.getTxnInfo().getTxnId(), e.getMessage(), e);

            // Persist final failure details only for CREATE_HIERARCHY after Temporal retries are exhausted.
            persistHierarchyFailureInGG(request, e);

            // Update progress to 100% for failed workflow
            updateProgress(String.valueOf(progressConfig.getEndProgress(ProgressConfig.ProcessingStage.FINALIZATION)));


            // Mark the job as FAILED in the database (CREATE_HIERARCHY and ALLOCATE_SUBS both have GG entries)
            /*if (request.getRequestType() == CorpHierarchyRequest.RequestType.CREATE_HIERARCHY) { //This is not required
                //TODO: duplicate code
                //updateAsyncTxnStatusIfTracked(request, KnAsyncTxnInfoDTO.OperationStatus.FAILED);
                try {
                    KnGridGainJobProgressDao progressDao = ApplicationContextProvider
                            .getApplicationContext().getBean(KnGridGainJobProgressDao.class);
                    progressDao.updateOperationStatus(request.getTxnId(),
                            KnAsyncTxnInfoDTO.OperationStatus.FAILED.getValue());
                } catch (Exception dbEx) {
                    logger.error("[Hierarchy Child Workflow] Failed to update operation status to FAILED in DB - TxnId: {}, Error: {}",
                            request.getTxnInfo().getTxnId(), dbEx.getMessage(), dbEx);
                }
            } else */
            if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS
                    || request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS) {
                updateSubsGridGainStatus(request, "100", 0, 0, "",
                        KnAsyncTxnInfoDTO.OperationStatus.FAILED,
                        e.getMessage() != null ? e.getMessage() : "Workflow failed unexpectedly",
                        "FAILED final");
            }

            // Update search attributes with failure status
            upsertSearchAttributes(
                    request.getTxnInfo().getTxnId(),
                    request.getCorpId(),
                    progressConfig.getEndProgress(ProgressConfig.ProcessingStage.FINALIZATION),
                    1L     // Failure count
            );

            logFinalSummary(request, STATUS_FAILED);

            throw e;
        }
    }

    /**
     * Calls XDM activity for delete hierarchy and validates response (same pattern as processCreateHierarchyXDM).
     */
    private void processDeleteHierarchyXDM(CorpHierarchyRequest request, int progressStart, int progressEnd) {
        if (request.getRemovedHierarchy() == null || request.getRemovedHierarchy().isEmpty()) {
            logger.warn("[Hierarchy Child Workflow] Skipping XDM delete - removedHierarchy is null or empty. Ensure REST sends idKeyList/removedHierarchy and entity workflow conversion preserves it.");
            updateProgress(String.valueOf(progressEnd));
            return;
        }
        logger.info("[Hierarchy Child Workflow] Invoking XDM deleteHierarchy - CorpId: {}, TxnId: {}, Count: {}",
                request.getCorpId(), request.getTxnInfo().getTxnId(), request.getRemovedHierarchy().size());

        Promise<KnXDMCorpRespDTO> promise = Async.function(xdmActivity::deleteHierarchy,
                request.getCorpId(), request.getRemovedHierarchy());
        KnXDMCorpRespDTO response = promise.get();

        if (response.getResponseStatus() != KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
            String code = response.getResponseCode();
            String message = response.getResponseMessage();
            logger.error("[Hierarchy Child Workflow] Delete hierarchy failed - CorpId: {}, Code: {}, Message: {}",
                    request.getCorpId(), code, message);
            throw new XdmPermanentException("Delete hierarchy failed - XDM Code: " + code + ", Message: " + (message != null ? message : ""));
        }
        updateProgress(String.valueOf(progressEnd));
    }

    /**
     * Initializes activity stubs with retry options for allocate/unallocate.
     */
    private void initializeActivities() {
        // XDM Activity Options - with retry for transient failures
        ActivityOptions xdmOptions = ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofMinutes(10))
                .setRetryOptions(RetryOptions.newBuilder()
                        .setInitialInterval(Duration.ofSeconds(2))
                        .setMaximumInterval(Duration.ofSeconds(30))
                        .setBackoffCoefficient(2.0)
                        .setMaximumAttempts(5)
                        .setDoNotRetry(XdmPermanentException.class.getName())
                        .build())
                .build();

        xdmActivity = Workflow.newActivityStub(XdmActivity.class, xdmOptions);

        // AuthZ Activity Options - shorter timeout, fewer retries
        ActivityOptions authzOptions = ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofSeconds(30))
                .setRetryOptions(RetryOptions.newBuilder()
                        .setInitialInterval(Duration.ofSeconds(1))
                        .setMaximumInterval(Duration.ofSeconds(10))
                        .setBackoffCoefficient(2.0)
                        .setMaximumAttempts(3)
                        .build())
                .build();

        authzActivity = Workflow.newActivityStub(AuthzActivity.class, authzOptions);

        ActivityOptions catServerOptions = ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofMinutes(4))
                .setScheduleToStartTimeout(Duration.ofMinutes(2))
                .setRetryOptions(RetryOptions.newBuilder()
                        .setInitialInterval(Duration.ofSeconds(10))
                        .setMaximumInterval(Duration.ofMinutes(2))
                        .setBackoffCoefficient(2.0)
                        .setMaximumAttempts(4)
                        .build())
                .build();

        catServerCallActivity = Workflow.newActivityStub(CatServerCallActivity.class, catServerOptions);

        // Export Activity Options removed — CBS no longer used for corpmgmt exports.
        // MDN lists are serialized directly into OPERATIONINFO.filePath as JSON.
    }

    private KnGridGainJobProgressDao getProgressDao() {
        return ApplicationContextProvider.getApplicationContext().getBean(KnGridGainJobProgressDao.class);
    }

    /**
     * Unified GridGain progress update for ALLOCATE_SUBS and UNALLOCATE_SUBS operations.
     *
     * <p>Picks the appropriate info-string builder based on the request type, then calls
     * {@code updateAsyncTxnStatus}. This is a non-fatal operation — exceptions are logged
     * and swallowed so that the workflow can continue.</p>
     *
     * @param request          source request (determines allocate vs unallocate info builder)
     * @param completionStatus percentage checkpoint ("50", "75", "100")
     * @param successCount     MDNs processed successfully at this point
     * @param failedCount      MDNs that failed at this point
     * @param filePath         export file path, or empty string if not yet generated
     * @param operationStatus  status to persist (RUNNING, FAILED, SUCCESS, etc.)
     * @param errorMessage     error detail; pass empty string for non-error checkpoints
     * @param logContext       short label used in the failure warning (e.g. "after XDM")
     */
    private void updateSubsGridGainStatus(CorpHierarchyRequest request,
                                          String completionStatus,
                                          int successCount,
                                          int failedCount,
                                          String filePath,
                                          KnAsyncTxnInfoDTO.OperationStatus operationStatus,
                                          String errorMessage,
                                          String logContext) {
        try {
            String info = (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS)
                    ? buildAllocateSubsOperationInfo(request, completionStatus, successCount, failedCount, filePath)
                    : buildUnAllocateSubsOperationInfo(request, completionStatus, successCount, failedCount, filePath);
            getProgressDao().updateAsyncTxnStatus(
                    request.getTxnInfo().getTxnId(),
                    String.valueOf(operationStatus.getValue()),
                    errorMessage,
                    info);
        } catch (Exception dbEx) {
            logger.warn("[Hierarchy Child Workflow] GridGain update {} failed (non-fatal) - TxnId: {}, Error: {}",
                    logContext, request.getTxnInfo().getTxnId(), dbEx.getMessage());
        }
    }

    private String buildAllocateSubsOperationInfo(CorpHierarchyRequest request,
                                                  String completionStatus, int successCount, int failedCount, String filePath) {
        String hierarchyId = "";
        if (request.getAllocateSubs() != null && !request.getAllocateSubs().isEmpty()
                && request.getAllocateSubs().get(0) != null) {
            String hId = request.getAllocateSubs().get(0).getHierarchyId();
            hierarchyId = (hId != null) ? hId : "";
        }
        return "{'corpId':'" + request.getCorpId()
                + "','hierarchyId':'" + hierarchyId
                + "','completionStatus':'" + completionStatus
                + "','successCount':'" + successCount
                + "','failureCount':'" + failedCount
                + "','filePath':'" + filePath
                + "','exportType':'assignSubscriberList'}";
    }

    private String buildUnAllocateSubsOperationInfo(CorpHierarchyRequest request,
                                                    String completionStatus, int successCount, int failedCount, String filePath) {
        String hierarchyId = "";
        if (request.getUnAllocateSubs() != null && !request.getUnAllocateSubs().isEmpty()
                && request.getUnAllocateSubs().get(0) != null) {
            String hId = request.getUnAllocateSubs().get(0).getHierarchyId();
            hierarchyId = (hId != null) ? hId : "";
        }
        return "{'corpId':'" + request.getCorpId()
                + "','hierarchyId':'" + hierarchyId
                + "','completionStatus':'" + completionStatus
                + "','successCount':'" + successCount
                + "','failureCount':'" + failedCount
                + "','filePath':'" + filePath
                + "','exportType':'unAssignSubscriberList'}";
    }

    /**
     * Serializes success and failed MDN lists as compact JSON for storage in OPERATIONINFO.filePath.
     * Format: {"s":["mdn1","mdn2"],"f":["mdn3"]}
     * MDNs are numeric — no single quotes, safe for CAT's parseOperationInfoValue() parser.
     * CAT detects this format by filePath.startsWith("{") and generates the CSV on-the-fly.
     */
    private String buildMdnJsonFilePath(List<String> successMdns, List<String> failedMdns) {
        // Format: {s:[mdn1,mdn2],f:[mdn3]} — no quoted keys or values.
        // MDNs are purely numeric so quoting is unnecessary.
        // Quoted keys/values would embed double-quotes inside the OPERATIONINFO filePath
        // string value, which breaks the frontend's single→double-quote replace + JSON.parse parser.
        StringBuilder sb = new StringBuilder("{s:[");
        if (successMdns != null) {
            for (int i = 0; i < successMdns.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(successMdns.get(i));
            }
        }
        sb.append("],f:[");
        if (failedMdns != null) {
            for (int i = 0; i < failedMdns.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append(failedMdns.get(i));
            }
        }
        sb.append("]}");
        return sb.toString();
    }

    /**
     * Validates if the operation type is supported.
     */
    private boolean isValidOperation(CorpHierarchyRequest.RequestType requestType) {
        return requestType == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS ||
                requestType == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS ||
                requestType == CorpHierarchyRequest.RequestType.CREATE_HIERARCHY ||
                requestType == CorpHierarchyRequest.RequestType.MODIFY_HIERARCHY ||
                requestType == CorpHierarchyRequest.RequestType.DELETE_HIERARCHY;
    }

    /**
     * Processes XDM operation (allocate, unallocate, create hierarchy, or modify hierarchy).
     *
     * <p>For ALLOCATE_SUBS and UNALLOCATE_SUBS, uses parallel batch processing
     * with a sliding window of MAX_PARALLEL_ACTIVITIES.</p>
     *
     * <p>For CREATE_HIERARCHY and MODIFY_HIERARCHY, invokes a single XDM activity call (no chunking)
     * and stores the response in {@link #createHierarchyXdmResponse} so that
     * downstream AuthZ processing can use it.</p>
     *
     * <p><b>Retry Behavior:</b></p>
     * <ul>
     *   <li>Each activity has its own retry configuration (see {@link #initializeActivities()})</li>
     *   <li>XDM activities retry up to 5 times with exponential backoff (2s, 4s, 8s, 16s, 30s max)</li>
     *   <li>Retries are handled transparently by Temporal - workflow code sees only final result</li>
     *   <li>If an activity exhausts all retries, it's marked as failed and progress continues</li>
     * </ul>
     *
     * @param request The hierarchy request
     * @return XdmProcessingResult containing both successful and failed MDNs (for AuthZ and CATServer notifications).
     * For CREATE_HIERARCHY the lists are empty since there are no MDNs to track.
     */
    private XdmProcessingResult processXdmOperation(CorpHierarchyRequest request) {
        CorpHierarchyRequest.RequestType requestType = request.getRequestType();
        if (requestType == null) {
            logger.error("[Hierarchy Child Workflow] processXdmOperation: requestType is null - cannot route to XDM");
            throw new IllegalArgumentException("requestType must not be null");
        }
        String operation = requestType.name();

        logger.info("[Hierarchy Child Workflow] Processing XDM - Operation: {}, CorpId: {}, TxnId: {}, IsReplaying: {}, RemovedHierarchySize: {}",
                operation,
                request.getCorpId(),
                request.getTxnInfo().getTxnId(),
                Workflow.isReplaying(),
                request.getRemovedHierarchy() != null ? request.getRemovedHierarchy().size() : 0);

        try {
            // Lists to collect results from all batches
            List<KnXDMCorpRespDTO> allSuccessfulResponses = new ArrayList<>();
            List<String> allFailedMdns = new ArrayList<>();
            List<String> allSuccessfulMdns = new ArrayList<>();  // Track successful MDNs for AuthZ

            // Get progress range for XDM processing stage
            int[] xdmProgressRange = progressConfig.getProgressRange(ProgressConfig.ProcessingStage.XDM_PROCESSING);

            if (requestType == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS) {
                // Process allocate with parallel batches
                processAllocateBatchesParallel(request, allSuccessfulResponses, allFailedMdns, allSuccessfulMdns,
                        xdmProgressRange[0], xdmProgressRange[1]);

            } else if (requestType == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS) {
                // Process unallocate with parallel batches
                processUnAllocateBatchesParallel(request, allSuccessfulResponses, allFailedMdns, allSuccessfulMdns,
                        xdmProgressRange[0], xdmProgressRange[1]);

            } else if (requestType == CorpHierarchyRequest.RequestType.CREATE_HIERARCHY) {
                // Single XDM call — no chunking needed for create hierarchy
                logger.info("[Hierarchy Child Workflow] Invoking createHierarchyInXdm - CorpId: {}, TxnId: {}, InternalProcessingId: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId(), request.getInternalProcessingId());

                createHierarchyXdmResponse = xdmActivity.createHierarchyInXdm(request);

                logger.info("[Hierarchy Child Workflow] createHierarchyInXdm completed - CorpId: {}, TxnId: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId());

                updateProgress(String.valueOf(xdmProgressRange[1]));
            } else if (requestType == CorpHierarchyRequest.RequestType.MODIFY_HIERARCHY) {
                logger.info("[Hierarchy Child Workflow] Invoking modifyHierarchyInXdm - CorpId: {}, TxnId: {}, InternalProcessingId: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId(), request.getInternalProcessingId());

                xdmActivity.modifyHierarchyInXdm(request);

                logger.info("[Hierarchy Child Workflow] modifyHierarchyInXdm completed - CorpId: {}, TxnId: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId());

                updateProgress(String.valueOf(xdmProgressRange[1]));
            } else if (requestType == CorpHierarchyRequest.RequestType.DELETE_HIERARCHY) {
                logger.info("[Hierarchy Child Workflow] Routing to processDeleteHierarchyXDM - CorpId: {}, RemovedHierarchySize: {}",
                        request.getCorpId(), request.getRemovedHierarchy() != null ? request.getRemovedHierarchy().size() : 0);
                processDeleteHierarchyXDM(request, xdmProgressRange[0], xdmProgressRange[1]);
            } else {
                logger.warn("[Hierarchy Child Workflow] No XDM branch for requestType: {} - skipping XDM", requestType);
            }

            // Log summary
            logger.info("[Hierarchy Child Workflow] XDM processing complete - Operation: {}, TxnId: {}, SuccessResponses: {}, SuccessfulMDNs: {}, FailedMDNs: {}",
                    operation,
                    request.getTxnInfo().getTxnId(),
                    allSuccessfulResponses.size(),
                    allSuccessfulMdns.size(),
                    allFailedMdns.size());

            // Return both successful and failed MDNs for downstream processing
            return new XdmProcessingResult(allSuccessfulMdns, allFailedMdns);

        } catch (XdmPermanentException e) {
            logger.error("[Hierarchy Child Workflow] Permanent XDM failure - Operation: {}, TxnId: {}, Error: {}",
                    operation, request.getTxnInfo().getTxnId(), e.getMessage());
            throw e;

        } catch (Exception e) {
            logger.error("[Hierarchy Child Workflow] XDM operation failed - Operation: {}, TxnId: {}, Error: {}",
                    operation, request.getTxnInfo().getTxnId(), e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Processes allocate subscribers in PARALLEL batches with max concurrency limit.
     *
     * @param successfulResponses List to collect successful XDM responses
     * @param failedMdns          List to collect failed MDNs
     * @param successfulMdns      List to collect successful MDNs (for AuthZ)
     * @param progressStart       Starting progress percentage (inclusive)
     * @param progressEnd         Ending progress percentage (inclusive)
     */
    private void processAllocateBatchesParallel(CorpHierarchyRequest request,
                                                List<KnXDMCorpRespDTO> successfulResponses,
                                                List<String> failedMdns,
                                                List<String> successfulMdns,
                                                int progressStart, int progressEnd) {
        // Get all allocate DTOs
        if (request.getAllocateSubs() == null || request.getAllocateSubs().isEmpty()) {
            logger.warn("[Hierarchy Child Workflow] No allocate subscribers to process");
            return;
        }

        // For each hierarchy, process in batches
        request.getAllocateSubs().forEach(allocateDto -> {
            if (allocateDto.getMdnList() == null || allocateDto.getMdnList().isEmpty()) {
                return;
            }

            // Batch at KnMdnDetailsDTO level to preserve geoCode association per entry
            List<KnAllocationDTO.KnMdnDetailsDTO> allMdnDetails = allocateDto.getMdnList();

            // Count total MDNs for logging
            int totalMdnCount = allMdnDetails.stream()
                    .mapToInt(d -> d.getMdn() != null ? d.getMdn().size() : 0)
                    .sum();

            // Create batches by individual MDN count (not by KnMdnDetailsDTO entry count)
            // so that a single entry with many MDNs is properly split into chunks of BATCH_SIZE
            List<List<KnAllocationDTO.KnMdnDetailsDTO>> mdnBatches = createMdnBatches(allMdnDetails, BATCH_SIZE);
            int totalBatches = mdnBatches.size();

            logger.info("[Hierarchy Child Workflow] Processing allocate - HierarchyId: {}, TotalMDNs: {}, Batches: {}, MaxParallel: {}",
                    allocateDto.getHierarchyId(),
                    totalMdnCount,
                    totalBatches,
                    MAX_PARALLEL_ACTIVITIES);

            // Calculate progress per chunk (a chunk = MAX_PARALLEL_ACTIVITIES batches processed in parallel)
            int totalChunks = (int) Math.ceil((double) totalBatches / MAX_PARALLEL_ACTIVITIES);
            double progressRange = progressEnd - progressStart;
            double progressPerChunk = totalChunks > 0 ? progressRange / totalChunks : progressRange;
            int chunkIndex = 0;

            // Process in chunks of MAX_PARALLEL_ACTIVITIES
            for (int chunkStart = 0; chunkStart < totalBatches; chunkStart += MAX_PARALLEL_ACTIVITIES) {
                int chunkEnd = Math.min(chunkStart + MAX_PARALLEL_ACTIVITIES, totalBatches);
                int chunkSize = chunkEnd - chunkStart;

                logger.info("[Hierarchy Child Workflow] Processing allocate chunk: batches {}-{} of {} (parallel: {})",
                        chunkStart + 1, chunkEnd, totalBatches, chunkSize);

                // Start all activities in this chunk in parallel
                List<Promise<KnXDMCorpRespDTO>> promises = new ArrayList<>();
                List<List<KnAllocationDTO.KnMdnDetailsDTO>> chunkBatches = new ArrayList<>();

                for (int i = chunkStart; i < chunkEnd; i++) {
                    int batchNumber = i + 1;
                    List<KnAllocationDTO.KnMdnDetailsDTO> mdnBatch = mdnBatches.get(i);
                    chunkBatches.add(mdnBatch);

                    // Build XDM request for this batch (preserves geoCode and mdn list per entry)
                    KnXDMAllocateSubscriberRequestDto batchRequest = buildAllocateRequestForBatch(
                            request, allocateDto.getHierarchyId(), mdnBatch);

                    int batchMdnCount = mdnBatch.stream()
                            .mapToInt(d -> d.getMdn() != null ? d.getMdn().size() : 0)
                            .sum();
                    logger.info("[Hierarchy Child Workflow] Launching ASYNC allocate batch {}/{} with {} MDNs",
                            batchNumber, totalBatches, batchMdnCount);

                    // Start activity asynchronously 
                    Promise<KnXDMCorpRespDTO> promise = Async.function(xdmActivity::allocateSubscribers, batchRequest);
                    promises.add(promise);
                }

                // Wait for ALL activities in this chunk to complete
                logger.info("[Hierarchy Child Workflow] Waiting for {} parallel allocate activities to complete...", promises.size());
                try {
                    Promise.allOf(promises).get();
                } catch (Exception e) {
                    logger.warn("[Hierarchy Child Workflow] One or more allocate activities failed in chunk - will collect individual results. Error: {}", e.getMessage());
                }

                // Collect results from all completed activities
                for (int j = 0; j < promises.size(); j++) {
                    int batchNumber = chunkStart + j + 1;
                    List<KnAllocationDTO.KnMdnDetailsDTO> mdnBatch = chunkBatches.get(j);
                    // Flatten MDNs from this batch for tracking
                    List<String> batchMdns = mdnBatch.stream()
                            .flatMap(d -> d.getMdn() != null ? d.getMdn().stream() : Stream.empty())
                            .collect(Collectors.toList());

                    try {
                        KnXDMCorpRespDTO response = promises.get(j).get();

                        logger.info("[Hierarchy Child Workflow] Allocate batch {}/{} completed - Status: {}, Code: {}",
                                batchNumber, totalBatches,
                                response.getResponseStatus(),
                                response.getResponseCode());

                        // Extract per-MDN failures first. PoCXDM may return PARTIAL_SUCCESS with non-zero status.
                        Set<String> partiallyFailedMdns = extractFailedMdnsFromResponse(response);
                        boolean isSuccessResponse = (response.getResponseStatus() == KnConstants.RESPONSE_STATUS.SUCCESS.value());
                        boolean isPartialSuccessResponse = "PARTIAL_SUCCESS".equalsIgnoreCase(response.getResponseCode());
                        boolean canSegregateMdns = isSuccessResponse || (isPartialSuccessResponse && !partiallyFailedMdns.isEmpty());

                        if (canSegregateMdns) {
                            successfulResponses.add(response);

                            if (!partiallyFailedMdns.isEmpty()) {
                                logger.warn("[Hierarchy Child Workflow] Allocate batch {}/{} - XDM reported {} partial failures out of {} MDNs",
                                        batchNumber, totalBatches, partiallyFailedMdns.size(), batchMdns.size());
                            }

                            // Segregate batch MDNs into successful and failed
                            // MDNs NOT in failureDetails are considered successful
                            for (String mdn : batchMdns) {
                                if (partiallyFailedMdns.contains(mdn)) {
                                    failedMdns.add(mdn);
                                } else {
                                    successfulMdns.add(mdn);
                                }
                            }

                            logger.info("[Hierarchy Child Workflow] Allocate batch {}/{} - Segregated: {} successful, {} failed MDNs (status={}, code={})",
                                    batchNumber, totalBatches,
                                    batchMdns.size() - partiallyFailedMdns.size(),
                                    partiallyFailedMdns.size(),
                                    response.getResponseStatus(), response.getResponseCode());
                        } else if (isPartialSuccessResponse) {
                            // Partial code without MDN-level failures cannot be safely segregated
                            failedMdns.addAll(batchMdns);
                            logger.warn("[Hierarchy Child Workflow] Allocate batch {}/{} - PARTIAL_SUCCESS without failed MDN details. Marking all {} MDNs as failed",
                                    batchNumber, totalBatches, batchMdns.size());
                        } else {
                            // Non-success response - mark all MDNs as failed
                            failedMdns.addAll(batchMdns);
                            logger.warn("[Hierarchy Child Workflow] Allocate batch {}/{} - Failed response (status={}, code={}, message={})",
                                    batchNumber, totalBatches, response.getResponseStatus(), response.getResponseCode(), response.getResponseMessage());
                        }

                    } catch (Exception e) {
                        logger.error("[Hierarchy Child Workflow] Allocate batch {}/{} failed with exception - Error: {}",
                                batchNumber, totalBatches, e.getMessage());
                        // Activity failed entirely - add all MDNs to failed list
                        failedMdns.addAll(batchMdns);
                    }
                }

                logger.info("[Hierarchy Child Workflow] Allocate chunk complete. Progress: {}/{} batches",
                        chunkEnd, totalBatches);

                // Update progress after each chunk completes
                chunkIndex++;
                int currentProgress = (int) Math.round(progressStart + (chunkIndex * progressPerChunk));
                updateProgress(String.valueOf(Math.min(currentProgress, progressEnd)));
            }

            // Ensure we reach the end progress
            updateProgress(String.valueOf(progressEnd));
        });
    }

    /**
     * Processes unallocate subscribers in PARALLEL batches with max concurrency limit.
     *
     * @param successfulResponses List to collect successful XDM responses
     * @param failedMdns          List to collect failed MDNs
     * @param successfulMdns      List to collect successful MDNs (for AuthZ)
     * @param progressStart       Starting progress percentage (inclusive)
     * @param progressEnd         Ending progress percentage (inclusive)
     */
    private void processUnAllocateBatchesParallel(CorpHierarchyRequest request,
                                                  List<KnXDMCorpRespDTO> successfulResponses,
                                                  List<String> failedMdns,
                                                  List<String> successfulMdns,
                                                  int progressStart, int progressEnd) {
        // Get all unallocate DTOs
        if (request.getUnAllocateSubs() == null || request.getUnAllocateSubs().isEmpty()) {
            logger.warn("[Hierarchy Child Workflow] No unallocate subscribers to process");
            return;
        }

        // For each hierarchy, process in batches
        request.getUnAllocateSubs().forEach(unallocateDto -> {
            if (unallocateDto.getMdnList() == null || unallocateDto.getMdnList().isEmpty()) {
                return;
            }

            List<String> allMdns = new ArrayList<>(unallocateDto.getMdnList());

            // Create batches of BATCH_SIZE MDNs each
            List<List<String>> mdnBatches = createBatches(allMdns, BATCH_SIZE);
            int totalBatches = mdnBatches.size();

            logger.info("[Hierarchy Child Workflow] Processing unallocate - HierarchyId: {}, TotalMDNs: {}, Batches: {}, MaxParallel: {}",
                    unallocateDto.getHierarchyId(),
                    allMdns.size(),
                    totalBatches,
                    MAX_PARALLEL_ACTIVITIES);

            // Calculate progress per chunk 
            int totalChunks = (int) Math.ceil((double) totalBatches / MAX_PARALLEL_ACTIVITIES);
            double progressRange = progressEnd - progressStart;
            double progressPerChunk = totalChunks > 0 ? progressRange / totalChunks : progressRange;
            int chunkIndex = 0;

            // Process in chunks of MAX_PARALLEL_ACTIVITIES
            for (int chunkStart = 0; chunkStart < totalBatches; chunkStart += MAX_PARALLEL_ACTIVITIES) {
                int chunkEnd = Math.min(chunkStart + MAX_PARALLEL_ACTIVITIES, totalBatches);
                int chunkSize = chunkEnd - chunkStart;

                logger.info("[Hierarchy Child Workflow] Processing unallocate chunk: batches {}-{} of {} (parallel: {})",
                        chunkStart + 1, chunkEnd, totalBatches, chunkSize);

                // Start all activities in this chunk in parallel
                List<Promise<KnXDMCorpRespDTO>> promises = new ArrayList<>();
                List<List<String>> chunkBatches = new ArrayList<>();

                for (int i = chunkStart; i < chunkEnd; i++) {
                    int batchNumber = i + 1;
                    List<String> mdnBatch = mdnBatches.get(i);
                    chunkBatches.add(mdnBatch);

                    // Build XDM request for this batch
                    KnXDMUnAllocateSubscriberRequestDto batchRequest = buildUnAllocateRequestForBatch(
                            request, unallocateDto.getHierarchyId(), mdnBatch);

                    logger.info("[Hierarchy Child Workflow] Launching ASYNC unallocate batch {}/{} with {} MDNs",
                            batchNumber, totalBatches, mdnBatch.size());

                    // Start activity asynchronously 
                    Promise<KnXDMCorpRespDTO> promise = Async.function(xdmActivity::unAllocateSubscribers, batchRequest);
                    promises.add(promise);
                }

                // Wait for ALL activities in this chunk to complete
                logger.info("[Hierarchy Child Workflow] Waiting for {} parallel unallocate activities to complete...", promises.size());
                try {
                    Promise.allOf(promises).get();
                } catch (Exception e) {
                    logger.warn("[Hierarchy Child Workflow] One or more unallocate activities failed in chunk - will collect individual results. Error: {}", e.getMessage());
                }

                // Collect results from all completed activities
                for (int j = 0; j < promises.size(); j++) {
                    int batchNumber = chunkStart + j + 1;
                    List<String> mdnBatch = chunkBatches.get(j);

                    try {
                        KnXDMCorpRespDTO response = promises.get(j).get();

                        logger.info("[Hierarchy Child Workflow] UnAllocate batch {}/{} completed - Status: {}, Code: {}",
                                batchNumber, totalBatches,
                                response.getResponseStatus(),
                                response.getResponseCode());

                        // Extract per-MDN failures first. PoCXDM may return PARTIAL_SUCCESS with non-zero status.
                        Set<String> partiallyFailedMdns = extractFailedMdnsFromResponse(response);
                        boolean isSuccessResponse = (response.getResponseStatus() == KnConstants.RESPONSE_STATUS.SUCCESS.value());
                        boolean isPartialSuccessResponse = "PARTIAL_SUCCESS".equalsIgnoreCase(response.getResponseCode());
                        boolean canSegregateMdns = isSuccessResponse || (isPartialSuccessResponse && !partiallyFailedMdns.isEmpty());

                        if (canSegregateMdns) {
                            successfulResponses.add(response);

                            if (!partiallyFailedMdns.isEmpty()) {
                                logger.warn("[Hierarchy Child Workflow] UnAllocate batch {}/{} - XDM reported {} partial failures out of {} MDNs",
                                        batchNumber, totalBatches, partiallyFailedMdns.size(), mdnBatch.size());
                            }

                            // Segregate batch MDNs into successful and failed based on partial failures
                            for (String mdn : mdnBatch) {
                                if (partiallyFailedMdns.contains(mdn)) {
                                    failedMdns.add(mdn);
                                } else {
                                    successfulMdns.add(mdn);
                                }
                            }

                            logger.info("[Hierarchy Child Workflow] UnAllocate batch {}/{} - Stored response: {} successful, {} failed MDNs (status={}, code={})",
                                    batchNumber, totalBatches,
                                    mdnBatch.size() - partiallyFailedMdns.size(),
                                    partiallyFailedMdns.size(),
                                    response.getResponseStatus(), response.getResponseCode());
                        } else if (isPartialSuccessResponse) {
                            // Partial code without MDN-level failures cannot be safely segregated
                            failedMdns.addAll(mdnBatch);
                            logger.warn("[Hierarchy Child Workflow] UnAllocate batch {}/{} - PARTIAL_SUCCESS without failed MDN details. Marking all {} MDNs as failed",
                                    batchNumber, totalBatches, mdnBatch.size());
                        } else {
                            // Failed response - add all MDNs to failed list
                            failedMdns.addAll(mdnBatch);
                            logger.warn("[Hierarchy Child Workflow] UnAllocate batch {}/{} - Failed with status: {}, message: {}",
                                    batchNumber, totalBatches, response.getResponseCode(), response.getResponseMessage());
                        }

                    } catch (Exception e) {
                        logger.error("[Hierarchy Child Workflow] UnAllocate batch {}/{} failed with exception - Error: {}",
                                batchNumber, totalBatches, e.getMessage());
                        // Activity failed entirely - add all MDNs to failed list
                        failedMdns.addAll(mdnBatch);
                    }
                }

                logger.info("[Hierarchy Child Workflow] UnAllocate chunk complete. Progress: {}/{} batches",
                        chunkEnd, totalBatches);

                // Update progress after each chunk completes
                chunkIndex++;
                int currentProgress = (int) Math.round(progressStart + (chunkIndex * progressPerChunk));
                updateProgress(String.valueOf(Math.min(currentProgress, progressEnd)));
            }

            // Ensure we reach the end progress
            updateProgress(String.valueOf(progressEnd));
        });
    }

    /**
     * Creates batches from a list
     */
    private <T> List<List<T>> createBatches(List<T> items, int batchSize) {
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < items.size(); i += batchSize) {
            int end = Math.min(i + batchSize, items.size());
            batches.add(new ArrayList<>(items.subList(i, end)));
        }
        return batches;
    }

    /**
     * Creates batches of KnMdnDetailsDTO entries where each batch contains at most {@code batchSize}
     * <em>individual MDNs</em> (not entries). A single KnMdnDetailsDTO whose mdn list exceeds
     * {@code batchSize} will be split across multiple batches, preserving geoCode association.
     */
    private List<List<KnAllocationDTO.KnMdnDetailsDTO>> createMdnBatches(
            List<KnAllocationDTO.KnMdnDetailsDTO> allMdnDetails, int batchSize) {

        // Flatten to (geoCode, mdn) pairs
        List<String[]> flat = new ArrayList<>();
        for (KnAllocationDTO.KnMdnDetailsDTO dto : allMdnDetails) {
            if (dto.getMdn() != null) {
                for (String mdn : dto.getMdn()) {
                    flat.add(new String[]{dto.getGeoCode(), mdn});
                }
            }
        }

        // Partition by batchSize MDNs, then re-group each chunk by geoCode
        List<List<KnAllocationDTO.KnMdnDetailsDTO>> result = new ArrayList<>();
        for (int i = 0; i < flat.size(); i += batchSize) {
            int end = Math.min(i + batchSize, flat.size());
            List<String[]> chunk = flat.subList(i, end);

            // Preserve insertion order so geoCode groups stay stable
            Map<String, List<String>> byGeoCode = new LinkedHashMap<>();
            for (String[] pair : chunk) {
                byGeoCode.computeIfAbsent(pair[0], k -> new ArrayList<>()).add(pair[1]);
            }

            List<KnAllocationDTO.KnMdnDetailsDTO> batchDtos = new ArrayList<>();
            byGeoCode.forEach((geoCode, mdns) ->
                    batchDtos.add(new KnAllocationDTO.KnMdnDetailsDTO(geoCode, new ArrayList<>(mdns))));

            result.add(batchDtos);
        }
        return result;
    }

    /**
     * Builds XDM allocate request for a specific batch of KnMdnDetailsDTO entries.
     * Maps geoCode and mdn list directly from each source entry, matching the logic
     * in {@link com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpCreateHierarchyDelegator#allocateSubs}.
     */
    private KnXDMAllocateSubscriberRequestDto buildAllocateRequestForBatch(
            CorpHierarchyRequest request, String hierarchyId,
            List<com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnAllocationDTO.KnMdnDetailsDTO> mdnBatch) {

        KnXDMAllocateSubscriberRequestDto xdmRequest = new KnXDMAllocateSubscriberRequestDto();
        xdmRequest.setHierarchyId(hierarchyId);

        // Map each KnMdnDetailsDTO preserving both geoCode and mdn list (mirrors delegator logic)
        List<KnXDMAllocateSubscriberRequestDto.KnMdnDetailsDTO> mdnDetailsList = mdnBatch.stream()
                .map(mdn -> {
                    KnXDMAllocateSubscriberRequestDto.KnMdnDetailsDTO dto =
                            new KnXDMAllocateSubscriberRequestDto.KnMdnDetailsDTO();
                    dto.setGeoCode(mdn.getGeoCode());
                    dto.setMdn(mdn.getMdn());
                    return dto;
                })
                .collect(Collectors.toList());
        xdmRequest.setMdnList(mdnDetailsList);

        // Set common parameters
        setCommonXdmParameters(xdmRequest, request);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_ALLOCATE_SUBSCRIBER));

        return xdmRequest;
    }

    /**
     * Builds XDM unallocate request for a specific batch of MDNs.
     */
    private KnXDMUnAllocateSubscriberRequestDto buildUnAllocateRequestForBatch(
            CorpHierarchyRequest request, String hierarchyId, List<String> mdnBatch) {

        KnXDMUnAllocateSubscriberRequestDto xdmRequest = new KnXDMUnAllocateSubscriberRequestDto();
        xdmRequest.setHierarchyId(hierarchyId);
        xdmRequest.setMdnList(mdnBatch);

        // Set common parameters
        setCommonXdmParameters(xdmRequest, request);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UNALLOCATE_SUBSCRIBER));

        return xdmRequest;
    }

    /**
     * Processes authorization via AuthZ activity.
     *
     * <p>For ALLOCATE_SUBS and UNALLOCATE_SUBS: calls {@code processAuthorization} with
     * the list of successful MDNs, then segregates the returned {@code entityRespObjList}
     * into {@code authzSuccessMdns} (reqStatus == 1) and {@code authzFailedMdns} (reqStatus != 1).</p>
     *
     * <p>For CREATE_HIERARCHY: calls {@code processAuthorizationForCreateHierarchy} with the
     * stored {@link #createHierarchyXdmResponse}. No MDN segregation is needed.</p>
     *
     * @param request          The hierarchy request
     * @param successfulMdns   List of MDNs that successfully completed XDM processing (empty for CREATE_HIERARCHY)
     * @param authzSuccessMdns Output list populated with MDNs that passed AuthZ
     * @param authzFailedMdns  Output list populated with MDNs that failed AuthZ
     * @return {@code true} if AuthZ succeeded overall (or there was nothing to process), {@code false} otherwise
     */
    private boolean processAuthz(CorpHierarchyRequest request, List<String> successfulMdns,
                                 List<String> authzSuccessMdns, List<String> authzFailedMdns) {
        logger.info("[Hierarchy Child Workflow] Processing AuthZ - CorpId: {}, TxnId: {}, Operation: {}, SuccessfulMDNs: {}",
                request.getCorpId(),
                request.getTxnInfo().getTxnId(),
                request.getRequestType(),
                successfulMdns != null ? successfulMdns.size() : 0);

        try {
            // CREATE_HIERARCHY uses a different AuthZ call — no MDN list, uses XDM response instead
            if (request.getRequestType() == CorpHierarchyRequest.RequestType.CREATE_HIERARCHY) {
                return processAuthzForCreateHierarchy(request);
            }
            // DELETE_HIERARCHY: remove entity list in AuthZ; treat "nothing to delete" as success
            if (request.getRequestType() == CorpHierarchyRequest.RequestType.DELETE_HIERARCHY) {
                if (request.getRemovedHierarchy() == null || request.getRemovedHierarchy().isEmpty()) {
                    logger.info("[Hierarchy Child Workflow] No hierarchies to delete in AuthZ - CorpId: {}, TxnId: {}",
                            request.getCorpId(), request.getTxnInfo().getTxnId());
                    return true;
                }
                logger.info("[Hierarchy Child Workflow] Calling AuthZ deleteEntityListForHierarchy - CorpId: {}, TxnId: {}, AppId: {}, RemovedHierarchySize: {}, RemovedHierarchy: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId(),
                        request.getTxnInfo().getAppId(),
                        request.getRemovedHierarchy().size(), request.getRemovedHierarchy());
                boolean deleteSuccess = authzActivity.deleteEntityListForHierarchy(
                        request.getCorpId(),
                        request.getRemovedHierarchy(),
                        request.getTxnInfo().getAppId(),
                        request.getTxnInfo().getTxnId());
                if (!deleteSuccess) {
                    logger.warn("[Hierarchy Child Workflow] AuthZ deleteEntityListForHierarchy returned false - CorpId: {}, TxnId: {}",
                            request.getCorpId(), request.getTxnInfo().getTxnId());
                }
                return deleteSuccess;
            }

            // Only process AuthZ if there are successful MDNs
            if (successfulMdns == null || successfulMdns.isEmpty()) {
                logger.warn("[Hierarchy Child Workflow] No successful MDNs for AuthZ - CorpId: {}, TxnId: {}",
                        request.getCorpId(),
                        request.getTxnInfo().getTxnId());
                return true;  // Nothing to process is not a failure
            }

            KnAuthSdkResp authzResp = authzActivity.processAuthorization(request, successfulMdns);

            // Segregate per-entity results into authzSuccessMdns / authzFailedMdns
            if (authzResp != null && authzResp.getEntityRespObjList() != null) {
                for (KnEntityRespObj entityRespObj : authzResp.getEntityRespObjList()) {
                    if (entityRespObj.getReqStatus() == 1) {
                        authzSuccessMdns.add(entityRespObj.getEntityId());
                    } else {
                        authzFailedMdns.add(entityRespObj.getEntityId());
                    }
                }
            }

            boolean overallSuccess = authzResp != null && "0000".equals(authzResp.getCode());

            if (!overallSuccess) {
                logger.warn("[Hierarchy Child Workflow] AuthZ returned failure - CorpId: {}, TxnId: {}, " +
                                "Code: {}, AuthzSuccessMDNs: {}, AuthzFailedMDNs: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId(),
                        authzResp != null ? authzResp.getCode() : "null",
                        authzSuccessMdns.size(), authzFailedMdns.size());
            } else {
                logger.info("[Hierarchy Child Workflow] AuthZ completed successfully - CorpId: {}, TxnId: {}, " +
                                "AuthzSuccessMDNs: {}, AuthzFailedMDNs: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId(),
                        authzSuccessMdns.size(), authzFailedMdns.size());
            }
            return overallSuccess;

        } catch (Exception e) {
            logger.error("[Hierarchy Child Workflow] AuthZ failed - CorpId: {}, TxnId: {}, MDNs: {}, Error: {}",
                    request.getCorpId(),
                    request.getTxnInfo().getTxnId(),
                    successfulMdns != null ? successfulMdns.size() : 0,
                    e.getMessage(), e);
            // On exception, mark all input MDNs as failed
            if (successfulMdns != null) {
                authzFailedMdns.addAll(successfulMdns);
            }
            return false;
        }
    }

    /**
     * Processes AuthZ specifically for CREATE_HIERARCHY operations.
     *
     * <p>Uses {@code processAuthorizationForCreateHierarchy} which registers the new
     * hierarchy nodes in the AuthZ server using the XDM response data.</p>
     *
     * @param request The hierarchy request
     * @return {@code true} if AuthZ succeeded, {@code false} otherwise
     */
    private boolean processAuthzForCreateHierarchy(CorpHierarchyRequest request) {
        logger.info("[Hierarchy Child Workflow] Processing AuthZ for CREATE_HIERARCHY - CorpId: {}, TxnId: {}, InternalProcessingId: {}",
                request.getCorpId(), request.getTxnInfo().getTxnId(), request.getInternalProcessingId());

        try {
            if (createHierarchyXdmResponse == null) {
                logger.warn("[Hierarchy Child Workflow] No XDM response available for CREATE_HIERARCHY AuthZ - CorpId: {}, TxnId: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId());
                return false;
            }

            boolean authzSuccess = authzActivity.processAuthorizationForCreateHierarchy(request, createHierarchyXdmResponse);
            if (authzSuccess) {
                logger.info("[Hierarchy Child Workflow] CREATE_HIERARCHY AuthZ succeeded - CorpId: {}, TxnId: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId());
            } else {
                logger.warn("[Hierarchy Child Workflow] CREATE_HIERARCHY AuthZ returned failure - CorpId: {}, TxnId: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId());
            }
            return authzSuccess;

        } catch (Exception e) {
            logger.error("[Hierarchy Child Workflow] CREATE_HIERARCHY AuthZ failed - CorpId: {}, TxnId: {}, Error: {}",
                    request.getCorpId(), request.getTxnInfo().getTxnId(), e.getMessage(), e);
            return false;
        }
    }

    private void updateAsyncTxnStatusIfTracked(CorpHierarchyRequest request, KnAsyncTxnInfoDTO.OperationStatus status) {
        if (request == null || request.getTxnInfo() == null || request.getRequestType() == null || status == null) {
            return;
        }

        if (request.getRequestType() != CorpHierarchyRequest.RequestType.CREATE_HIERARCHY &&
                request.getRequestType() != CorpHierarchyRequest.RequestType.DELETE_HIERARCHY) {
            return;
        }

        try {
            KnGridGainJobProgressDao progressDao = ApplicationContextProvider
                    .getApplicationContext().getBean(KnGridGainJobProgressDao.class);
            progressDao.updateOperationStatus(request.getTxnId(), status.getValue());
        } catch (Exception dbEx) {
            logger.error("[Hierarchy Child Workflow] Failed to update operation status to {} in DB - TxnId: {}, Error: {}",
                    status.name(), request.getTxnInfo().getTxnId(), dbEx.getMessage(), dbEx);
        }
    }

    private void markJobSuccessInDb(CorpHierarchyRequest request) {
        updateAsyncTxnStatusIfTracked(request, KnAsyncTxnInfoDTO.OperationStatus.SUCCESS);
    }

    private void persistHierarchyFailureInGG(CorpHierarchyRequest request, Exception workflowFailure) {
        if (request == null || request.getTxnInfo() == null ||
                (request.getRequestType() != CorpHierarchyRequest.RequestType.CREATE_HIERARCHY &&
                        request.getRequestType() != CorpHierarchyRequest.RequestType.DELETE_HIERARCHY)) {
            return;
        }

        String txnId = request.getTxnInfo().getTxnId();
        String finalFailureMessage = extractMostRelevantFailureMessage(workflowFailure);
        try {
            KnGridGainJobProgressDao progressDao = ApplicationContextProvider
                    .getApplicationContext().getBean(KnGridGainJobProgressDao.class);
            progressDao.updateAsyncTxnStatus(txnId,
                    String.valueOf(KnAsyncTxnInfoDTO.OperationStatus.FAILED.getValue()),
                    finalFailureMessage, null);
        } catch (Exception dbEx) {
            logger.error("[Hierarchy Child Workflow] Failed to persist final CREATE_HIERARCHY failure message - TxnId: {}, Error: {}",
                    txnId, dbEx.getMessage(), dbEx);
        }
    }

    private String extractMostRelevantFailureMessage(Throwable throwable) {
        if (throwable == null) {
            return null;
        }

        String fallbackMessage = throwable.getMessage();
        Throwable current = throwable;
        while (current != null) {
            String msg = current.getMessage();
            if (msg != null && !msg.trim().isEmpty()) {
                fallbackMessage = msg;
                if (msg.contains("Message:")) {
                    return extractExternalMessage(msg);
                }
            }
            current = current.getCause();
        }
        return extractExternalMessage(fallbackMessage);
    }

    private String extractExternalMessage(String rawMessage) {
        logger.info("[Hierarchy Child Workflow] extractExternalMessage - before conversion: {}", rawMessage);

        if (rawMessage == null) {
            logger.info("[Hierarchy Child Workflow] extractExternalMessage - after conversion: null");
            return null;
        }

        String normalized = rawMessage.trim();

        // Common wrapped Temporal/ApplicationFailure form:
        // message='Hierarchy already exists...', type='...'
        int quotedMessageIndex = normalized.indexOf("message='");
        if (quotedMessageIndex >= 0) {
            int start = quotedMessageIndex + "message='".length();
            int end = normalized.indexOf("', type='", start);
            if (end > start) {
                String converted = extractMessageAfterMarker(normalized.substring(start, end).trim());
                logger.info("[Hierarchy Child Workflow] extractExternalMessage - after conversion: {}", converted);
                return converted;
            }
            int closingQuote = normalized.indexOf('\'', start);
            if (closingQuote > start) {
                String converted = extractMessageAfterMarker(normalized.substring(start, closingQuote).trim());
                logger.info("[Hierarchy Child Workflow] extractExternalMessage - after conversion: {}", converted);
                return converted;
            }
        }

        String converted = extractMessageAfterMarker(normalized);
        logger.info("[Hierarchy Child Workflow] extractExternalMessage - after conversion: {}", converted);
        return converted;
    }

    private String extractMessageAfterMarker(String message) {
        if (message == null) {
            return null;
        }

        String normalized = message.trim();
        int markerIndex = normalized.lastIndexOf("Message:");
        if (markerIndex >= 0) {
            String externalMessage = normalized.substring(markerIndex + "Message:".length()).trim();
            if (!externalMessage.isEmpty()) {
                return externalMessage;
            }
        }
        return normalized;
    }

    /**
     * Sets common XDM parameters for both allocate and unallocate requests.
     */
    private void setCommonXdmParameters(Object xdmRequest, CorpHierarchyRequest request) {
        Map<String, Object> customParamMap = new HashMap<>();

        if (request.getTxnInfo() != null) {
            String masterListVersionId = request.getTxnInfo().getMasterListVersionId();
            customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
        }

        if (request.getInContextIdInfo() != null) {
            customParamMap.put(KnConstants.IDTYPE, request.getInContextIdInfo().getIdType());
            if (request.getInContextIdInfo().getInContextIdList() != null &&
                    request.getInContextIdInfo().getInContextIdList().getValue() != null) {
                Collection<String> idListCollection =
                        Arrays.asList(request.getInContextIdInfo().getInContextIdList().getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }

        if (xdmRequest instanceof KnXDMAllocateSubscriberRequestDto) {
            KnXDMAllocateSubscriberRequestDto allocateReq = (KnXDMAllocateSubscriberRequestDto) xdmRequest;
            allocateReq.setCustomParamMap(customParamMap);
            allocateReq.setCorpId(request.getCorpId());
            allocateReq.setVersion(CORP_SOAP_VERSION);
        } else if (xdmRequest instanceof KnXDMUnAllocateSubscriberRequestDto) {
            KnXDMUnAllocateSubscriberRequestDto unallocateReq = (KnXDMUnAllocateSubscriberRequestDto) xdmRequest;
            unallocateReq.setCustomParamMap(customParamMap);
            unallocateReq.setCorpId(request.getCorpId());
            unallocateReq.setVersion(CORP_SOAP_VERSION);
        }
    }

    /**
     * Extracts MDNs that failed from an XDM response.
     *
     * <p>Supports both:
     * <ul>
     *   <li>KnXDMCorpRespDTO.failureDetails (from old XDM and PoCXDM responses)</li>
     *   <li>Reflective access to failedDataList (if new format is backported)</li>
     * </ul>
     *
     * <p>This method enables partial success handling where a response marked SUCCESS (0) can still
     * contain individual MDN failures via failureDetails. Any MDN not in failureDetails is considered successful.</p>
     *
     * @param response The XDM response to inspect for failures
     * @return Set of MDNs that failed (empty set if no failures detected)
     */
    private Set<String> extractFailedMdnsFromResponse(KnXDMCorpRespDTO response) {
        Set<String> failedMdns = new HashSet<>();
        if (response == null) {
            return failedMdns;
        }

        // Method 1: Try to extract from new PoCXDM failedDataList format (via reflection if available)
        // This is populated when PoCXDM returns PARTIAL_SUCCESS (status=1) with failed MDNs
        try {
            java.lang.reflect.Method getFailedDataListMethod = response.getClass().getMethod("getFailedDataList");
            if (getFailedDataListMethod != null) {
                Object failedDataListObj = getFailedDataListMethod.invoke(response);
                if (failedDataListObj instanceof Collection) {
                    Collection<?> failedDataList = (Collection<?>) failedDataListObj;
                    for (Object failedDataObj : failedDataList) {
                        // Try to get values from failedDataObj
                        try {
                            java.lang.reflect.Method getValuesMethod = failedDataObj.getClass().getMethod("getValues");
                            Object valuesObj = getValuesMethod.invoke(failedDataObj);
                            if (valuesObj instanceof Collection) {
                                failedMdns.addAll((Collection<String>) valuesObj);
                                logger.info("[Hierarchy Child Workflow] Extracted {} failed MDNs from failedDataList format",
                                        ((Collection<?>) valuesObj).size());
                            }
                        } catch (Exception e) {
                            logger.debug("[Hierarchy Child Workflow] Failed to extract values from failedDataObj - Error: {}", e.getMessage());
                        }
                    }
                    if (!failedMdns.isEmpty()) {
                        return failedMdns;  // Found failures in new format
                    }
                }
            }
        } catch (NoSuchMethodException | SecurityException e) {
            logger.debug("[Hierarchy Child Workflow] No getFailedDataList method on response - using legacy failureDetails extraction");
        } catch (Exception e) {
            logger.warn("[Hierarchy Child Workflow] Error extracting failedDataList - falling back to failureDetails - Error: {}", e.getMessage());
        }

        // Method 2: Extract from standard XDM failureDetails format
        // This is the primary method for both old XDM and PoCXDM responses
        Collection<KnXDMFailureRespDTO> failureDetails = response.getFailureDetails();
        if (failureDetails != null && !failureDetails.isEmpty()) {
            for (KnXDMFailureRespDTO xdmFailure : failureDetails) {
                String failedAttribute = xdmFailure.getAttribute();
                String failedValue = xdmFailure.getValue();
                if (failedValue != null && !failedValue.isEmpty()) {
                    failedMdns.add(failedValue);
                    logger.warn("[Hierarchy Child Workflow] Extracted failed MDN from failureDetails.value - MDN: {}, Fcode: {}, Msg: {}",
                            failedValue, xdmFailure.getFcode(), xdmFailure.getMsg());
                } else if (failedAttribute != null && !failedAttribute.isEmpty()) {
                    failedMdns.add(failedAttribute);
                    logger.warn("[Hierarchy Child Workflow] Extracted failed MDN from failureDetails.attribute - MDN: {}, Fcode: {}, Msg: {}",
                            failedAttribute, xdmFailure.getFcode(), xdmFailure.getMsg());
                }
            }
            logger.info("[Hierarchy Child Workflow] Extracted {} failed MDNs from standard failureDetails format", failedMdns.size());
        }

        return failedMdns;
    }

    /**
     * Updates search attributes for workflow visibility.
     */
    private void upsertSearchAttributes(String txnId, String corpId, long progress, long failedCount) {
        try {
            logger.debug("[Hierarchy Child Workflow] Upserting search attributes - TxnId: {}, CorpId: {}, Progress: {}",
                    txnId, corpId, progress);
            Workflow.upsertTypedSearchAttributes(
                    TXN_ID_KEY.valueSet(txnId != null ? txnId : ""),
                    CORP_ID_KEY.valueSet(corpId != null ? corpId : ""),
                    PROGRESS_KEY.valueSet(progress),
                    FAILED_COUNT_KEY.valueSet(failedCount)
            );
        } catch (Exception e) {
            logger.warn("[Hierarchy Child Workflow] Failed to update search attributes - Error: {}", e.getMessage());
        }
    }

    /**
     * Logs final summary of workflow execution.
     */
    private void logFinalSummary(CorpHierarchyRequest request, String status) {
        try {
            int mdnCount = 0;
            String hierarchyId = "N/A";

            if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS) {
                if (request.getAllocateSubs() != null && !request.getAllocateSubs().isEmpty()) {
                    hierarchyId = request.getAllocateSubs().get(0).getHierarchyId();
                    mdnCount = request.getAllocateSubs().stream()
                            .mapToInt(alloc -> alloc.getMdnList() != null ? alloc.getMdnList().size() : 0)
                            .sum();
                }
            } else if (request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS) {
                if (request.getUnAllocateSubs() != null && !request.getUnAllocateSubs().isEmpty()) {
                    hierarchyId = request.getUnAllocateSubs().get(0).getHierarchyId();
                    mdnCount = request.getUnAllocateSubs().stream()
                            .mapToInt(unalloc -> unalloc.getMdnList() != null ? unalloc.getMdnList().size() : 0)
                            .sum();
                }
            } else if (request.getRequestType() == CorpHierarchyRequest.RequestType.CREATE_HIERARCHY) {
                hierarchyId = request.getInternalProcessingId() != null ? request.getInternalProcessingId() : "N/A";
            } else if (request.getRequestType() == CorpHierarchyRequest.RequestType.MODIFY_HIERARCHY) {
                mdnCount = request.getModifiedIdDetails() != null ? request.getModifiedIdDetails().size() : 0;
            }

            logger.info("================================================================");
            logger.info("[Hierarchy Child Workflow] FINAL SUMMARY");
            logger.info("================================================================");
            logger.info("TxnId            : {}", request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A");
            logger.info("CorpId           : {}", request.getCorpId());
            logger.info("Operation        : {}", request.getRequestType());
            logger.info("HierarchyId      : {}", hierarchyId);
            logger.info("MDN Count        : {}", mdnCount);
            logger.info("Final Status     : {}", status);
            logger.info("================================================================");
        } catch (Exception e) {
            logger.warn("[Hierarchy Child Workflow] Failed to log final summary - Error: {}", e.getMessage());
        }
    }

    /**
     * Updates progress search attribute during workflow execution.
     *
     * <p><b>Monotonic Guarantee:</b></p>
     * Progress can never decrease. If a lower value is passed, it will be silently ignored.
     *
     * @param progress Progress percentage (0-100 as string)
     */
    private void updateProgress(String progress) {
        int newProgress = 0;
        try {
            newProgress = Integer.parseInt(progress != null ? progress : "0");
        } catch (NumberFormatException e) {
            logger.warn("[Hierarchy Child Workflow] Invalid progress value: {}, defaulting to 0", progress);
            newProgress = 0;
        }

        // Ensure monotonic progress - only update if new progress is greater
        if (newProgress > lastReportedProgress) {
            lastReportedProgress = newProgress;
            logger.debug("[Hierarchy Child Workflow] Updating progress to: {}%", newProgress);
            Workflow.upsertTypedSearchAttributes(PROGRESS_KEY.valueSet((long) newProgress));
        } else if (newProgress < lastReportedProgress) {
            logger.debug("[Hierarchy Child Workflow] Skipping progress update - current: {}%, attempted: {}% (monotonic enforcement)",
                    lastReportedProgress, newProgress);
        }
        // If equal, no update needed
    }

    /**
     * Determines if the Auth Service is required for the given request.
     *
     * <p>This method checks the request type to determine if the operation
     * requires authorization service processing. The Auth Service is required
     * for the following request types:
     * <ul>
     *   <li>ALLOCATE_SUBS</li>
     *   <li>UNALLOCATE_SUBS</li>
     *   <li>CREATE_HIERARCHY</li>
     * </ul>
     *
     * @param request The `CorpHierarchyRequest` object containing the request details.
     * @return `true` if the request type requires AuthZ processing, otherwise `false`.
     */
    private static boolean isAuthServiceRequired(CorpHierarchyRequest request) {
        return request.getRequestType().equals(CorpHierarchyRequest.RequestType.ALLOCATE_SUBS)
                || request.getRequestType().equals(CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS)
                || request.getRequestType().equals(CorpHierarchyRequest.RequestType.CREATE_HIERARCHY)
                || request.getRequestType().equals(CorpHierarchyRequest.RequestType.DELETE_HIERARCHY);
    }

    private static boolean isCatServiceRequired(CorpHierarchyRequest request) {
        return request.getRequestType().equals(CorpHierarchyRequest.RequestType.ALLOCATE_SUBS)
                || request.getRequestType().equals(CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS);
    }

    private CatServerWFState processCatServerCall(CorpHierarchyRequest request, List<String> successfulMdns) {
        logger.info("[Hierarchy Child Workflow] Processing CAT Server call - CorpId: {}, TxnId: {}, SuccessfulMDNs: {}",
                request.getCorpId(),
                request.getTxnInfo().getTxnId(),
                successfulMdns != null ? successfulMdns.size() : 0);

        String workflowTimestamp = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(Workflow.currentTimeMillis()), ZoneId.systemDefault()
        ).format(CAT_TIMESTAMP_FORMATTER);

        if (successfulMdns == null || successfulMdns.isEmpty()) {
            CatServerWFState wfState = new CatServerWFState(
                    request.getTxnInfo().getTxnId(),
                    request.getCorpId(),
                    buildCatServerRequestDTO(request.getCorpId(), Collections.emptyList(), workflowTimestamp)
            );
            wfState.setWfStatus("NO_MDNS_TO_PROCESS");
            logger.info("[Hierarchy Child Workflow] Skipping CAT Server call - no MDNs survived previous stages - CorpId: {}, TxnId: {}",
                    request.getCorpId(), request.getTxnInfo().getTxnId());
            return wfState;
        }

        int catBatchSize = Workflow.sideEffect(int.class, () -> {
            try {
                int size = KnXDMConfigLoader.getCatMdnUploadSize();
                return size > 0 ? size : DEFAULT_CAT_BATCH_SIZE;
            } catch (Exception e) {
                return DEFAULT_CAT_BATCH_SIZE;
            }
        });

        CatServerWFState wfState = new CatServerWFState(
                request.getTxnInfo().getTxnId(),
                request.getCorpId(),
                buildCatServerRequestDTO(request.getCorpId(), successfulMdns, workflowTimestamp)
        );
        wfState.setCatUploadSize(catBatchSize);

        int totalMdns = successfulMdns.size();
        int totalBatches = (int) Math.ceil((double) totalMdns / catBatchSize);

        logger.info("[Hierarchy Child Workflow] CAT Server call - CorpId: {}, TxnId: {}, TotalMDNs: {}, BatchSize: {}, TotalBatches: {}",
                request.getCorpId(), request.getTxnInfo().getTxnId(), totalMdns, catBatchSize, totalBatches);

        for (int i = 0; i < totalMdns; i += catBatchSize) {
            int end = Math.min(i + catBatchSize, totalMdns);
            List<String> batch = successfulMdns.subList(i, end);
            int batchNum = (i / catBatchSize) + 1;
            CatServerRequestDTO batchReqDTO = buildCatServerRequestDTO(request.getCorpId(), batch, workflowTimestamp);

            logger.info("[Hierarchy Child Workflow] CAT batch {}/{} - MDNs {}-{} of {} - CorpId: {}, TxnId: {}",
                    batchNum, totalBatches, i + 1, end, totalMdns,
                    request.getCorpId(), request.getTxnInfo().getTxnId());
            try {
                CatServerResponseDTO batchResponse = catServerCallActivity.processCatServerCallForAllocateSubs(request, batch);
                if (batchResponse == null) {
                    logger.warn("[Hierarchy Child Workflow] CAT batch {}/{} returned null response", batchNum, totalBatches);
                    wfState.getFailedCatUploadReqList().add(batchReqDTO);
                } else if ("00000".equals(batchResponse.getErrorCode())) {
                    logger.info("[Hierarchy Child Workflow] CAT batch {}/{} succeeded - errorCode: {}",
                            batchNum, totalBatches, batchResponse.getErrorCode());
                    wfState.getSuccessMdnsUploadList().addAll(batch);
                } else {
                    logger.warn("[Hierarchy Child Workflow] CAT batch {}/{} failed - errorCode: {}, errorMessage: {}",
                            batchNum, totalBatches, batchResponse.getErrorCode(), batchResponse.getErrorMessage());
                    wfState.getFailedCatUploadReqList().add(batchReqDTO);
                }
            } catch (Exception e) {
                String errorMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                String statusCode = "UNKNOWN";
                if (e instanceof ActivityFailure activityFailure && activityFailure.getCause() instanceof ApplicationFailure appFailure) {
                    errorMsg = appFailure.getOriginalMessage();
                    statusCode = appFailure.getType();
                }
                logger.error("[Hierarchy Child Workflow] CAT batch {}/{} failed [statusCode={}] - CorpId: {}, TxnId: {}, Error: {}",
                        batchNum, totalBatches, statusCode, request.getCorpId(), request.getTxnInfo().getTxnId(), errorMsg, e);
                wfState.getFailedCatUploadReqList().add(batchReqDTO);
                logger.warn("[Hierarchy Child Workflow] CAT batch {}/{} marked as FAILED. Continuing with next batch.",
                        batchNum, totalBatches);
            }
        }

        logger.info("[Hierarchy Child Workflow] CAT Server workflow completed - CorpId: {}, TxnId: {}, TotalRequested: {}, Successful: {}, FailedBatches: {}",
                request.getCorpId(),
                request.getTxnInfo().getTxnId(),
                wfState.getOrgDataUploadReqDTO().getSubscriberMdnSet().size(),
                wfState.getSuccessMdnsUploadList().size(),
                wfState.getFailedCatUploadReqList().size());

        if (!wfState.getFailedCatUploadReqList().isEmpty()) {
            wfState.setWfStatus("PARTIAL_SUCCESS");
            logger.warn("[Hierarchy Child Workflow] CAT failed batch details count - CorpId: {}, TxnId: {}, FailedBatches: {}",
                    request.getCorpId(), request.getTxnInfo().getTxnId(), wfState.getFailedCatUploadReqList().size());
        } else {
            wfState.setWfStatus("SUCCESS");
            logger.info("[Hierarchy Child Workflow] CAT Server call completed successfully - CorpId: {}, TxnId: {}, Batches: {}, SuccessMDNs: {}",
                    request.getCorpId(), request.getTxnInfo().getTxnId(), totalBatches, wfState.getSuccessMdnsUploadList().size());
        }

        return wfState;
    }

    private static CatServerRequestDTO buildCatServerRequestDTO(String corpId, List<String> mdns, String workflowTimestamp) {
        CatServerRequestDTO reqDTO = new CatServerRequestDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setOperationType("2");
        reqDTO.setSource("CorpService");
        reqDTO.setSubscriberMdnSet(new ArrayList<>(mdns));
        reqDTO.setTimeStamp(workflowTimestamp);
        return reqDTO;
    }

    private static List<String> getFailedCatMdns(CatServerWFState wfState) {
        List<String> failedMdns = new ArrayList<>();
        if (wfState == null || wfState.getFailedCatUploadReqList() == null) {
            return failedMdns;
        }

        for (CatServerRequestDTO failedReq : wfState.getFailedCatUploadReqList()) {
            if (failedReq != null && failedReq.getSubscriberMdnSet() != null) {
                failedMdns.addAll(failedReq.getSubscriberMdnSet());
            }
        }
        return failedMdns;
    }

}
