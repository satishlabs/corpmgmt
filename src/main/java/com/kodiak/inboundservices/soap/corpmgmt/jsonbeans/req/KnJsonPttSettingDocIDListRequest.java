/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonPttSettingDocIDListRequest {
    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "The Corporate Id of the Corporation")
    private String corpId;

    @JsonProperty(value ="hierarchyId")
    @Schema(description = "hierarchy Id")
    private String hierarchyId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    public KnJsonPttSettingDocIDListRequest() {
        // Default constructor for deserialization
        this.authInfo = null;
        this.transactionInfo = null;
        this.inContextIdInfo = null;
    }

    @JsonCreator
    public KnJsonPttSettingDocIDListRequest(
            @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
            @JsonProperty(value = "hierarchyId") String hierarchyId,
            @JsonProperty(value = "corpId", required = true) String corpId) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.corpId = corpId;
        this.inContextIdInfo = inContextIdInfo;
        this.hierarchyId = hierarchyId;
    }

    public String getCorpId() {
        return corpId;
    }

    public String getHierarchyId() {
        return hierarchyId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public String toString() {
        return "KnJsonPttSettingDocIDListRequest{" +
                "corpId='" + corpId + '\'' +
                ", hierarchyId='" + hierarchyId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}
