/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonSerialize
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetSubscrClientSettingsRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "CorpId of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "mdn")
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = true)
    private String mdn;

    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    public KnJsonGetSubscrClientSettingsRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnJsonGetSubscrClientSettingsRequest(
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
    }

    public String getCorpId() { return corpId; }

    public void setCorpId(String corpId) { this.corpId = corpId; }

    public KnJsonInContextIdInfo getInContextIdInfo() { return inContextIdInfo; }

    public String getMdn() { return mdn; }

    public void setMdn(String mdn) { this.mdn = mdn; }

    public KnJsonTransactionInfo getTransactionInfo() { return transactionInfo; }

    public KnJsonAuthInfo getAuthInfo() { return authInfo; }

    @Override
    public String toString() {
        return "KnJsonSetClientSettingsRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", mdn=" + KnGDPRTemplate.mdn(mdn) +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}
