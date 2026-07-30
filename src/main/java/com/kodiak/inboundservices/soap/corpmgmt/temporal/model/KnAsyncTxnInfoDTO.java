/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.model;

/**
 * DTO representing a record in the DG.CAT_ASYNC_TXN_INFO table.
 * Used to track the progress of asynchronous Temporal workflow jobs.
 *
 * <pre>
 * Table: DG.CAT_ASYNC_TXN_INFO
 * Columns:
 *   TRANSACTIONID   - Unique transaction/workflow identifier
 *   USERID          - User who initiated the operation
 *   OPERATIONNAME   - Name of the operation being performed
 *   OPERATIONSTATUS - Current status (READY, INPROGRESS, COMPLETED)
 *   CREATEDTS       - Timestamp when the record was created
 *   UPDATEDTS       - Timestamp when the record was last updated
 *   USERTOKEN       - Authentication token of the user
 *   OPERATIONINFO   - Additional operation details/metadata
 *   OPERATIONMSG    - Operation result message or error details
 *   NOTIFYSTATUS    - Notification delivery status
 *   MSGREADSTATUS   - Whether the message has been read
 * </pre>
 */
public class KnAsyncTxnInfoDTO {

    /**
     * Status values for asynchronous transaction operations.
     */
    public enum OperationStatus {
        RUNNING(1),SUCCESS(2),FAILED(3),CRASHED(5);

        private final Integer value;

        OperationStatus(Integer value) {
            this.value = value;
        }

        public Integer getValue() {
            return value;
        }

        /**
         * Returns the OperationStatus enum for the given string value.
         *
         * @param value the status string
         * @return matching OperationStatus, or null if no match
         */
        public static OperationStatus fromValue(String value) {
            if (value == null) {
                return null;
            }
            for (OperationStatus status : values()) {
                if (String.valueOf(status.value).equalsIgnoreCase(value)) {
                    return status;
                }
            }
            return null;
        }
    }

    private String transactionId;
    private String userId;
    private String operationName;
    private Integer operationStatus;
    private String createdTs;
    private String updatedTs;
    private String userToken;
    private String operationInfo;
    private String operationMsg;
    private Integer notifyStatus;
    private Integer msgReadStatus;

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getOperationName() {
        return operationName;
    }

    public void setOperationName(String operationName) {
        this.operationName = operationName;
    }

    public Integer getOperationStatus() {
        return operationStatus;
    }

    public void setOperationStatus(Integer operationStatus) {
        this.operationStatus = operationStatus;
    }

    public String getCreatedTs() {
        return createdTs;
    }

    public void setCreatedTs(String createdTs) {
        this.createdTs = createdTs;
    }

    public String getUpdatedTs() {
        return updatedTs;
    }

    public void setUpdatedTs(String updatedTs) {
        this.updatedTs = updatedTs;
    }

    public String getUserToken() {
        return userToken;
    }

    public void setUserToken(String userToken) {
        this.userToken = userToken;
    }

    public String getOperationInfo() {
        return operationInfo;
    }

    public void setOperationInfo(String operationInfo) {
        this.operationInfo = operationInfo;
    }

    public String getOperationMsg() {
        return operationMsg;
    }

    public void setOperationMsg(String operationMsg) {
        this.operationMsg = operationMsg;
    }

    public Integer getNotifyStatus() {
        return notifyStatus;
    }

    public void setNotifyStatus(Integer notifyStatus) {
        this.notifyStatus = notifyStatus;
    }

    public Integer getMsgReadStatus() {
        return msgReadStatus;
    }

    public void setMsgReadStatus(Integer msgReadStatus) {
        this.msgReadStatus = msgReadStatus;
    }

    @Override
    public String toString() {
        return "KnAsyncTxnInfoDTO{" +
                "transactionId='" + transactionId + '\'' +
                ", userId='" + userId + '\'' +
                ", operationName='" + operationName + '\'' +
                ", operationStatus='" + operationStatus + '\'' +
                ", createdTs=" + createdTs +
                ", updatedTs=" + updatedTs +
                ", userToken='" + userToken + '\'' +
                ", operationInfo='" + operationInfo + '\'' +
                ", operationMsg='" + operationMsg + '\'' +
                ", notifyStatus='" + notifyStatus + '\'' +
                ", msgReadStatus='" + msgReadStatus + '\'' +
                '}';
    }
}

