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
import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonAssignPttSettingDocToMdnsRequest {
    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "The Corporate Id of the Corporation")
    private String corpId;

    @JsonProperty(value = "hierarchyId")
    @Schema(description = "The hierarchy Id")
    private String hierarchyId;

    @JsonProperty(value = "assignMdnList")
    @Schema(description = "The list of mdns for which pttSettingDoc need to be assigned")
    private List<String> assignMdnList;

    @JsonProperty(value = "pttSettingDocId")
    @Schema(description = "pttSettings document id which is assigned to mdns")
    private String pttSettingDocId;

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header")
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API")
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    public KnJsonAssignPttSettingDocToMdnsRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonAssignPttSettingDocToMdnsRequest(
            @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
            @JsonProperty(value = "assignMdnList", required = true) List<String> assignMdnList,
            @JsonProperty(value = "hierarchyId") String hierarchyId,
            @JsonProperty(value = "corpId", required = true) String corpId,
            @JsonProperty(value = "pttSettingDocId", required = true) String pttSettingDocId) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.assignMdnList = assignMdnList;
        this.hierarchyId=hierarchyId;
        this.corpId=corpId;
        this.pttSettingDocId=pttSettingDocId;
        this.inContextIdInfo=inContextIdInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public List<String> getAssignMdnList() { return assignMdnList; }

    public String getHierarchyId() { return hierarchyId; }

    public String getPttSettingDocId() { return pttSettingDocId; }

    public KnJsonInContextIdInfo getInContextIdInfo() { return inContextIdInfo; }
}
