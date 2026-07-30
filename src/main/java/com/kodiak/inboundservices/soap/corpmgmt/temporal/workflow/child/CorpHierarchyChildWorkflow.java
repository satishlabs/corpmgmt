/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.workflow.child;

import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 * Unified child workflow interface for corporate hierarchy operations.
 * Handles both allocate and unallocate operations in a single workflow.
 */
@WorkflowInterface
public interface CorpHierarchyChildWorkflow {

    /**
     * Executes a hierarchy operation (allocate or unallocate) based on the request type.
     *
     * @param request The hierarchy request containing operation type and details
     */
    @WorkflowMethod
    void executeHierarchyOperation(CorpHierarchyRequest request);
}

