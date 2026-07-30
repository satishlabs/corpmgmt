/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.beans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Extended response class for corporate allocation/unallocation operations that includes workflow details.
 * This class extends the standard KnStatusInfo with Temporal workflow identifiers.
 */
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnWorkflowStatusInfo extends KnStatusInfo {

    @JsonProperty(value = "workflowInfo")
    @Schema(description = "Temporal workflow execution details")
    private KnWorkflowInfo workflowInfo;

    public KnWorkflowStatusInfo() {
        super();
    }

    public KnWorkflowStatusInfo(String code, String message) {
        this.setCode(code);
        this.setMessage(message);
    }

    public KnWorkflowInfo getWorkflowInfo() {
        return workflowInfo;
    }

    public void setWorkflowInfo(KnWorkflowInfo workflowInfo) {
        this.workflowInfo = workflowInfo;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("code=").append(getCode())
                .append(", message=").append(getMessage())
                .append(", details=").append(getDetails())
                .append(", workflowInfo=").append(workflowInfo)
                .append(", authInfo=").append(getAuthInfo())
                .append(", transactionInfo=").append(getTransactionInfo());
        return sb.toString();
    }

    /**
     * Inner class to hold workflow-specific details
     */
    @JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
    public static class KnWorkflowInfo {

        @JsonProperty(value = "entityWorkflowId")
        @Schema(description = "The entity workflow ID (one per corpId)", example = "corp-allocate-CORP001")
        private String entityWorkflowId;

        @JsonProperty(value = "childWorkflowId")
        @Schema(description = "The child workflow ID (one per request)", example = "unallocate-CORP001-TXN12345")
        private String childWorkflowId;

        @JsonProperty(value = "workflowStatus")
        @Schema(description = "Current workflow status", example = "SUBMITTED")
        private String workflowStatus;

        @JsonProperty(value = "taskQueue")
        @Schema(description = "Temporal task queue name", example = "CORP_ALLOCATE_QUEUE")
        private String taskQueue;

        @JsonProperty(value = "operationType")
        @Schema(description = "Type of operation", example = "UNALLOCATE")
        private String operationType;

        @JsonProperty(value = "internalProcessingId")
        @Schema(description = "Unique ID generated per request, used internally for XDM and AuthZ processing tracking",
                example = "a3f2c1d4-8b7e-4f9a-bc12-3456789abcde")
        private String internalProcessingId;

        public KnWorkflowInfo() {
        }

        public KnWorkflowInfo(String entityWorkflowId, String childWorkflowId) {
            this.entityWorkflowId = entityWorkflowId;
            this.childWorkflowId = childWorkflowId;
        }

        public String getEntityWorkflowId() {
            return entityWorkflowId;
        }

        public void setEntityWorkflowId(String entityWorkflowId) {
            this.entityWorkflowId = entityWorkflowId;
        }

        public String getChildWorkflowId() {
            return childWorkflowId;
        }

        public void setChildWorkflowId(String childWorkflowId) {
            this.childWorkflowId = childWorkflowId;
        }

        public String getWorkflowStatus() {
            return workflowStatus;
        }

        public void setWorkflowStatus(String workflowStatus) {
            this.workflowStatus = workflowStatus;
        }

        public String getTaskQueue() {
            return taskQueue;
        }

        public void setTaskQueue(String taskQueue) {
            this.taskQueue = taskQueue;
        }

        public String getOperationType() {
            return operationType;
        }

        public void setOperationType(String operationType) {
            this.operationType = operationType;
        }

        public String getInternalProcessingId() {
            return internalProcessingId;
        }

        public void setInternalProcessingId(String internalProcessingId) {
            this.internalProcessingId = internalProcessingId;
        }

        @Override
        public String toString() {
            return "KnWorkflowInfo{" +
                    "entityWorkflowId='" + entityWorkflowId + '\'' +
                    ", childWorkflowId='" + childWorkflowId + '\'' +
                    ", workflowStatus='" + workflowStatus + '\'' +
                    ", taskQueue='" + taskQueue + '\'' +
                    ", operationType='" + operationType + '\'' +
                    ", internalProcessingId='" + internalProcessingId + '\'' +
                    '}';
        }
    }
}

