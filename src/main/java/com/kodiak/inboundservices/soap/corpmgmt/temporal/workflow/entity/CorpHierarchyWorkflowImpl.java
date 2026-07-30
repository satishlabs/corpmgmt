/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.workflow.entity;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.workflow.child.CorpHierarchyChildWorkflow;
import io.temporal.api.enums.v1.ParentClosePolicy;
import io.temporal.workflow.ChildWorkflowOptions;
import io.temporal.workflow.Workflow;
import io.temporal.workflow.WorkflowInfo;
import io.temporal.workflow.WorkflowQueue;
import org.slf4j.Logger;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Implementation of the Entity Workflow for corporate hierarchy operations.
 * <p>
 * This workflow maintains a FIFO queue and processes requests sequentially.
 * It uses Continue-As-New after processing N commands to prevent history bloat.
 */
public class CorpHierarchyWorkflowImpl implements CorpHierarchyWorkflow {

    private static final Logger logger = Workflow.getLogger(CorpHierarchyWorkflowImpl.class);
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    // Configuration constants
    private static final int MAX_COMMANDS_BEFORE_CONTINUE_AS_NEW = 25;
    private static final String TASK_QUEUE = "CORP_HIERARCHY_QUEUE";
    private static final Duration MAX_WORKFLOW_DURATION = Duration.ofHours(24);

    // State - using WorkflowQueue for Temporal-safe signal handling
    private final WorkflowQueue<Object> requestQueue = Workflow.newWorkflowQueue(Integer.MAX_VALUE);
    private String corpId;
    private int queueSize = 0;  // Track size separately since WorkflowQueue doesn't have size()

    // State
    private int processedCommandCount = 0;

    @Override
    public void start(String corpId, List<Object> pendingRequests) {
        this.corpId = corpId;

        logger.info("started workflow");
        // Re-queue any pending requests from previous run (continue-as-new scenario)
        for (Object pending : pendingRequests) {
            logger.info("started workflow - Pending request type: {}, QueueSize: {}", pending.getClass().getSimpleName(), queueSize);
            requestQueue.offer(pending);
            queueSize++;
        }
        logger.info("started workflow - QueueSize: {}", queueSize);
        // Cache WorkflowInfo once - isContinueAsNewSuggested() checks current state dynamically
        WorkflowInfo info = Workflow.getInfo();

        logger.info("[Corp Entity Workflow] Started for corpId: {}, WorkflowId: {}, PendingRequests: {}",
                corpId, info.getWorkflowId(), pendingRequests.size());

        // Main processing loop - matches Temporal recommended pattern
        while (!info.isContinueAsNewSuggested()) {
            // Calculate remaining time in the 24-hour window
            long timeSinceStarted = Workflow.currentTimeMillis() - info.getRunStartedTimestampMillis();
            Duration elapsed = Duration.ofMillis(timeSinceStarted);
            Duration remainingTime = MAX_WORKFLOW_DURATION.minus(elapsed);

            // Wait for signals with dynamic timeout
            boolean hasWork = Workflow.await(remainingTime, () -> queueSize > 0);

            if (!hasWork) {
                // Timeout reached with no work - break to trigger continue-as-new
                break;
            }

            // Check if we should continue-as-new
            if (processedCommandCount >= MAX_COMMANDS_BEFORE_CONTINUE_AS_NEW) {
                logger.info("[Corp Entity Workflow] Processed {} commands, triggering Continue-As-New for corpId: {}",
                        processedCommandCount, corpId);
                break;
            }

            // Process the next request (FIFO - oldest first)
            Object command = requestQueue.poll();
            if (command != null) {
                queueSize--;
                processedCommandCount++;
                String requestTypeHint = (command instanceof Map) ? String.valueOf(((Map<?, ?>) command).get("requestType")) : "n/a";
                logger.info("[Corp Entity Workflow] Polled command - Type: {}, RequestTypeHint: {}, QueueRemaining: {}, ProcessedSoFar: {}",
                        command.getClass().getSimpleName(), requestTypeHint, queueSize, processedCommandCount);
                processCommand(command);
            }
        }

        // Always continue-as-new to keep entity alive
        continueAsNewWithPendingRequests();
    }

    @Override
    public void submitHierarchyRequest(Object request) {
        queueSize++;
        requestQueue.offer(request);
        logger.info("[Corp Entity Workflow] Received hierarchy request - Type: {}, QueueSize: {}",
                request.getClass().getSimpleName(),
                queueSize);
    }

    @Override
    public int getQueueSize() {
        return queueSize;
    }

    /**
     * Processes a single command by spawning a child workflow.
     * Uses the requestType field from CorpHierarchyRequest to determine the operation.
     *
     * Handles LinkedHashMap as a fallback for workflows that were running before code deployment.
     */
    private void processCommand(Object command) {
        CorpHierarchyRequest request;

        // Try to get CorpHierarchyRequest - handle both direct type and LinkedHashMap
        if (command instanceof CorpHierarchyRequest) {
            request = (CorpHierarchyRequest) command;
            logger.info("[Corp Entity Workflow] Processing request - Type: CorpHierarchyRequest, RequestType: {}",
                    request.getRequestType());
        } else if (command instanceof Map) {
            // Handle LinkedHashMap (Temporal often deserializes signal payload as Map when param is Object)
            logger.info("[Corp Entity Workflow] Converting Map to CorpHierarchyRequest (signal payload)");
            try {
                request = objectMapper.convertValue(command, CorpHierarchyRequest.class);
                logger.info("[Corp Entity Workflow] Converted Map to CorpHierarchyRequest - RequestType: {}, CorpId: {}, TxnId: {}, RemovedHierarchySize: {}",
                        request.getRequestType(),
                        request.getCorpId(),
                        request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "null",
                        request.getRemovedHierarchy() != null ? request.getRemovedHierarchy().size() : 0);
            } catch (Exception e) {
                logger.error("[Corp Entity Workflow] Failed to convert Map to CorpHierarchyRequest - Error: {}",
                        e.getMessage(), e);
                return;
            }
            if (request.getTxnInfo() == null) {
                logger.error("[Corp Entity Workflow] Converted request has null txnInfo - cannot start child workflow. RequestType: {}, CorpId: {}",
                        request.getRequestType(), request.getCorpId());
                return;
            }
        } else {
            logger.error("[Corp Entity Workflow] Unknown request class type: {}",
                    command != null ? command.getClass().getSimpleName() : "null");
            return;
        }

        // Validate request type and route to appropriate handler
        if (request.getTxnInfo() == null) {
            logger.error("[Corp Entity Workflow] Request has null txnInfo - skipping. RequestType: {}", request.getRequestType());
            return;
        }
        if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS ||
                request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS ||
                request.getRequestType() == CorpHierarchyRequest.RequestType.DELETE_HIERARCHY ||
                request.getRequestType() == CorpHierarchyRequest.RequestType.CREATE_HIERARCHY ||
                request.getRequestType() == CorpHierarchyRequest.RequestType.MODIFY_HIERARCHY) {
            processHierarchyOperation(request);
        } else {
            logger.error("[Corp Entity Workflow] Unsupported request type: {} - Only ALLOCATE_SUBS, UNALLOCATE_SUBS, DELETE_HIERARCHY, CREATE_HIERARCHY, and MODIFY_HIERARCHY are supported in Temporal integration",
                    request.getRequestType());
        }
    }

    /**
     * Processes a hierarchy operation (allocate or unallocate) by spawning a unified child workflow.
     */
    private void processHierarchyOperation(CorpHierarchyRequest request) {
        if (request.getTxnInfo() == null) {
            logger.error("[Corp Entity Workflow] processHierarchyOperation called with null txnInfo - aborting");
            return;
        }
        String operationType = request.getRequestType().name().toLowerCase();
        String txnId = request.getTxnInfo().getTxnId();
        String childWorkflowId = buildChildWorkflowId(request.getCorpId(), operationType, txnId);

        logger.info("[Corp Entity Workflow] Processing {} operation - CorpId: {}, TxnId: {}, ChildWorkflowId: {}",
                operationType, request.getCorpId(), txnId, childWorkflowId);

        ChildWorkflowOptions childOptions = ChildWorkflowOptions.newBuilder()
                .setWorkflowId(childWorkflowId)
                .setTaskQueue(TASK_QUEUE)
                .setParentClosePolicy(ParentClosePolicy.PARENT_CLOSE_POLICY_ABANDON)
                .setWorkflowExecutionTimeout(Duration.ofHours(2))
                .build();

        CorpHierarchyChildWorkflow childWorkflow = Workflow.newChildWorkflowStub(
                CorpHierarchyChildWorkflow.class, childOptions);

        if (request.getRequestType() == CorpHierarchyRequest.RequestType.DELETE_HIERARCHY) {
            logger.info("[Corp Entity Workflow] Starting child for DELETE_HIERARCHY - ChildWorkflowId: {}, RemovedHierarchySize: {}",
                    childWorkflowId, request.getRemovedHierarchy() != null ? request.getRemovedHierarchy().size() : 0);
        }

        try {
            childWorkflow.executeHierarchyOperation(request);
            logger.info("[Corp Entity Workflow] Child workflow completed successfully - ChildWorkflowId: {}", childWorkflowId);
        } catch (Exception e) {
            logger.error("[Corp Entity Workflow] Child workflow failed (exception) - ChildWorkflowId: {}, Error: {}",
                    childWorkflowId, e.getMessage());
        }
    }

    /**
     * Builds the child workflow ID following the pattern: hierarchy-{corpId}-{operation}-{txnId}
     */
    private String buildChildWorkflowId(String corpId, String operationType, String txnId) {
        return String.format("hierarchy-%s-%s-%s",
                corpId,
                operationType,
                txnId);
    }

    /**
     * Continues the workflow as new with any pending requests.
     * This prevents workflow history from growing unbounded.
     */
    private void continueAsNewWithPendingRequests() {
        List<Object> pendingRequests = new ArrayList<>();

        // Drain remaining requests from queue
        Object request;
        while ((request = requestQueue.poll()) != null) {
            pendingRequests.add(request);
        }
        queueSize = 0;

        logger.info("[Corp Entity Workflow] Continue-As-New - CorpId: {}, PendingRequests: {}, ProcessedCount: {}",
                corpId, pendingRequests.size(), processedCommandCount);

        // Continue as new with pending requests
        CorpHierarchyWorkflow continueAsNewStub = Workflow.newContinueAsNewStub(CorpHierarchyWorkflow.class);
        continueAsNewStub.start(corpId, pendingRequests);
    }
}
