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
public class KnJsonDeleteGroupProfileReq {
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "grpProfileName", required = true)
    @Schema(description = "Format: AlphaNumeric; \n" + "The grpProfileName of the group profile")
    private String grpProfileName;

    @JsonProperty(value ="grpProfileId")
    @Schema(description = "Format: Numeric; \n" +"Group profile ID used for group creation")
    private String grpProfileID;

    public KnJsonDeleteGroupProfileReq() {
        // Default constructor for deserialization
        this.transactionInfo = null;
        this.authInfo = null;
        this.inContextIdInfo = null;
    }

    @JsonCreator
    public KnJsonDeleteGroupProfileReq(
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo) {
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() { return transactionInfo; }

    public KnJsonAuthInfo getAuthInfo() { return authInfo; }

    public String getCorpId() { return corpId; }

    public void setCorpId(String corpId) { this.corpId = corpId; }

    public KnJsonInContextIdInfo getInContextIdInfo() { return inContextIdInfo; }

    public String getGrpProfileName() { return grpProfileName; }

    public void setGrpProfileName(String grpProfileName) { this.grpProfileName = grpProfileName; }

    public String getGrpProfileID() {  return grpProfileID; }

    public void setGrpProfileID(String grpProfileID) { this.grpProfileID = grpProfileID; }

    @Override
    public String toString() {
        return "KnJsonDeleteGroupProfileReq{" +
                "transactionInfo=" + transactionInfo +
                ", authInfo=" + authInfo +
                ", corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", grpProfileName='" + grpProfileName + '\'' +
                ", grpProfileID='" + grpProfileID + '\'' +
                '}';
    }
}
