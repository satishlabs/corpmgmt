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
public class KnJsonGetProfileGroupListRequest{

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" + "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "startIndex", required = false)
    @Schema(description = "Format: Numeric; \n" + "The Start Index of the pagination", required = false)
    private String startIndex;

    @JsonProperty(value = "fetchSize", required = false)
    @Schema(description = "Format: Numeric; \n"
            + "No of group profiles that needs to be fetched per request", required = false)
    private String fetchSize;

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "grpProfileName")
    @Schema(description = "Format: Numeric; \n" + "Name of the profile")
    private String grpProfileName;

    @JsonProperty(value = "grpProfileId")
    @Schema(description = "Format: Numeric; \n" + "Id of the profile")
    private String grpProfileId;

    public KnJsonGetProfileGroupListRequest() {
        // Default constructor for deserialization
        this.transactionInfo = null;
        this.authInfo = null;
        this.inContextIdInfo = null;
    }

    @JsonCreator
    public KnJsonGetProfileGroupListRequest(
        @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo) {
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getGrpProfileName() {
        return grpProfileName;
    }

    public String getGrpProfileId() {
        return grpProfileId;
    }

    public void setGrpProfileId(String grpProfileId) { this.grpProfileId = grpProfileId; }

    public String getCorpId() { return corpId; }

    public void setCorpId(String corpId) { this.corpId = corpId; }

    public String getStartIndex() { return startIndex; }

    public void setStartIndex(String startIndex) { this.startIndex = startIndex; }

    public String getFetchSize() { return fetchSize; }

    public void setFetchSize(String fetchSize) { this.fetchSize = fetchSize; }

    public KnJsonTransactionInfo getTransactionInfo() { return transactionInfo; }

    public KnJsonAuthInfo getAuthInfo() { return authInfo; }

    public KnJsonInContextIdInfo getInContextIdInfo() { return inContextIdInfo; }

    @Override
    public String toString() {
        return "KnJsonGetProfileGroupListRequest{" +
                "corpId='" + corpId + '\'' +
                ", startIndex='" + startIndex + '\'' +
                ", fetchSize='" + fetchSize + '\'' +
                ", transactionInfo=" + transactionInfo +
                ", authInfo=" + authInfo +
                ", inContextIdInfo=" + inContextIdInfo +
                ", grpProfileName='" + grpProfileName + '\'' +
                ", grpProfileId='" + grpProfileId + '\'' +
                '}';
    }
}
