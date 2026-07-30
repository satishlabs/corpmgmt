/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.workflow.entity;

import io.temporal.workflow.QueryMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

import java.util.List;

/**
 * Entity Workflow for managing corporate hierarchy operations per corp.
 *
 * This workflow acts as a router/coordinator that:
 * - Maintains a FIFO queue of hierarchy management requests
 * - Processes requests strictly sequentially for the corporate
 * - Spawns child workflows for actual processing
 * - Uses Continue-As-New to manage workflow history
 *
 * Workflow ID Pattern: corp-allocate-{corpId}
 *
 * Supported operations:
 * - ALLOCATE_SUBS: Allocate subscribers to hierarchy
 * - UNALLOCATE_SUBS: Unallocate subscribers from hierarchy
 * - CREATE_HIERARCHY: Create new hierarchy structure
 * - MODIFY_HIERARCHY: Update existing hierarchy
 * - DELETE_HIERARCHY: Remove hierarchy structure
 *
 * Key characteristics:
 * - Long-running entity workflow (one per corpId)
 * - Signal-driven request submission
 * - Sequential request processing (no parallelism)
 * - Deterministic execution
 */
@WorkflowInterface
public interface CorpHierarchyWorkflow {

    /**
     * Main workflow method that starts the entity workflow.
     * This method runs until timeout or Temporal suggests continue-as-new.
     * It processes signals from the queue and continues-as-new to preserve pending requests.
     *
     * For new workflows, pass an empty list for pendingRequests.
     * For continue-as-new, pass the remaining requests from the previous run.
     *
     * @param corpId The corporate identifier this workflow manages
     * @param pendingRequests List of pending requests (empty for new workflows, populated for continue-as-new).
     *                        Contains CorpHierarchyRequest objects from the queue.
     */
    @WorkflowMethod
    void start(String corpId, List<Object> pendingRequests);

    /**
     * Signal method to submit a new hierarchy management request.
     * The request is added to the FIFO queue and will be processed
     * in order after any pending requests complete.
     *
     * This unified method handles all types of hierarchy operations using existing REST DTOs:
     * - ALLOCATE_SUBS: KnJsonAllocateSubsRequest
     * - UNALLOCATE_SUBS: KnUnAllocateSubsRequest
     * - CREATE_HIERARCHY: KnJsonCreateHirarchyRequest
     * - MODIFY_HIERARCHY: KnJsonModifyHierarchyRequest
     *
     * @param request The hierarchy request (any of the above REST DTO types)
     */
    @SignalMethod
    void submitHierarchyRequest(Object request);

    /**
     * Query method to check the current queue depth of pending requests.
     * Used by the service layer to implement backpressure — if the queue is at capacity,
     * new requests are rejected with HTTP 429 to prevent ContinueAsNew payload overflow.
     *
     * @return The number of requests currently queued (waiting + being processed)
     */
    @QueryMethod
    int getQueueSize();
}

