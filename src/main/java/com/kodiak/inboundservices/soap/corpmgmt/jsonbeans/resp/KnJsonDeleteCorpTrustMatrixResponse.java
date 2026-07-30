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
public class KnJsonDeleteCorpTrustMatrixResponse extends KnStatusInfo {

    @JsonProperty(value = "authInfo")
    @Schema(description = "Authorization Header")
    private KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo")
    @Schema(description = "Transaction info for API")
    private KnJsonTransactionInfo transactionInfo;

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

    @Override
    public String toString() {
        return "KnJsonDeleteCorpTrustMatrixResponse{" +
                "authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}
