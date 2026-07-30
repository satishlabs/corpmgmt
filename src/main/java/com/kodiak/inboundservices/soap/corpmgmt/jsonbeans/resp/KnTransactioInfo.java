/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;


public class KnTransactioInfo {
    @JsonProperty(value = "txnId")
    @Schema(description = "txnId")
    private String txnId;

    @JsonProperty(value = "txnStatus")
    @Schema(description = "txnStatus")
    private String txnStatus;

    @JsonProperty(value = "createTS")
    @Schema(description = "createTS")
    private String createTS;

    @JsonProperty(value = "operationType")
    @Schema(description = "operationType")
    private String operationType;

    @JsonProperty(value = "updateTS")
    @Schema(description = "updateTS")
    private String updateTS;

    public String getTxnId() {
        return txnId;
    }

    public void setTxnId(String txnId) {
        this.txnId = txnId;
    }

    public String getTxnStatus() {
        return txnStatus;
    }

    public void setTxnStatus(String txnStatus) {
        this.txnStatus = txnStatus;
    }

    public String getCreateTS() {
        return createTS;
    }

    public void setCreateTS(String createTS) {
        this.createTS = createTS;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getUpdateTS() {
        return updateTS;
    }

    public void setUpdateTS(String updateTS) {
        this.updateTS = updateTS;
    }
}
