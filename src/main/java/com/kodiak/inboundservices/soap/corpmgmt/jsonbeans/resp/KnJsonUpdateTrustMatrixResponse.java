/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonUpdateTrustMatrixResponse extends KnStatusInfo {

    @JsonProperty(value = "authInfo")
    @Schema(description = "Authorization Header")
    private KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo")
    @Schema(description = "Transaction info for API")
    private KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "recId")
    @Schema(description = "Record ID of the created or updated trust matrix entry")
    private String recId;

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public void setAuthInfo(KnJsonAuthInfo authInfo) {
        this.authInfo = authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public void setTransactionInfo(KnJsonTransactionInfo transactionInfo) {
        this.transactionInfo = transactionInfo;
    }

    public String getRecId() {
        return recId;
    }

    public void setRecId(String recId) {
        this.recId = recId;
    }

    @Override
    public String toString() {
        return "KnJsonUpdateTrustMatrixResponse{" +
                "authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", recId=" + recId +
                '}';
    }
}
