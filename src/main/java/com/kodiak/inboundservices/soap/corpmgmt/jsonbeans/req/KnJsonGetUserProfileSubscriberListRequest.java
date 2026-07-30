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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetUserProfileSubscriberListRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "CorpId of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value ="userProfileId", required = true)
    @Schema(description = "Format: AlphaNumeric; \n" +
            "userProfileId", required = true)
    private String userProfileId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value ="startIndex")
    @Schema(description = "Format: Numeric; \n" +
            "Start Index of the pagination")
    private String startIndex;

    @JsonProperty(value ="fetchSize")
    @Schema(description = "Format: Numeric; \n" +
            "No.of User Profiles that needs to be fetched per request")
    private String fetchSize;

    public KnJsonGetUserProfileSubscriberListRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnJsonGetUserProfileSubscriberListRequest(
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public String getUserProfileId() { return userProfileId; }

    public void setUserProfileId(String userProfileId) { this.userProfileId = userProfileId; }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public String getStartIndex() { return startIndex; }

    public void setStartIndex(String startIndex) { this.startIndex = startIndex; }

    public String getFetchSize() { return fetchSize; }

    public void setFetchSize(String fetchSize) { this.fetchSize = fetchSize; }
}
