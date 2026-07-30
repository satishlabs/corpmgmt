/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonTrustMatrixRequest {
    @JsonProperty(value ="extCorpId")
    @Schema(description = "The external Corporate Id of the Corporation")
    private String extCorpId;

    @JsonProperty(value ="sourceHierarchy")
    @Schema(description = "Optional hierarchy ID to filter the response for a specific source hierarchy")
    private String sourceHierarchy;

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    public KnJsonTrustMatrixRequest() {
        // Default constructor for deserialization
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonTrustMatrixRequest(
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
    }

    @Override
    public String toString() {
        return "KnJsonTrustMatrixRequest{" +
                "extCorpId='" + extCorpId + '\'' +
                ", sourceHierarchy='" + sourceHierarchy + '\'' +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public String getSourceHierarchy() {
        return sourceHierarchy;
    }

    public void setSourceHierarchy(String sourceHierarchy) {
        this.sourceHierarchy = sourceHierarchy;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

}
