/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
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
public class KnJsonAssignPttSettingDocHierarchyRequest {

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "The Corporate Id of the Corporation")
    private String corpId;

    @JsonProperty(value = "assignPttSettingDocList")
    @Schema(description = "The list of mdns for which pttSettingDoc need to be assigned")
    private List<KnJsonPttSettingHierarchyList> assignPttSettingDocList;

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header")
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API")
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    public KnJsonAssignPttSettingDocHierarchyRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;

    }

    @JsonCreator
    public KnJsonAssignPttSettingDocHierarchyRequest(
            @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
            @JsonProperty(value = "assignPttSettingDocList", required = true) List<KnJsonPttSettingHierarchyList> assignPttSettingDocList,
            @JsonProperty(value = "corpId", required = true) String corpId)
          {
                this.authInfo = authInfo;
                this.transactionInfo = transactionInfo;
                this.corpId=corpId;
                this.inContextIdInfo=inContextIdInfo;
                this.assignPttSettingDocList = assignPttSettingDocList;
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

    public KnJsonInContextIdInfo getInContextIdInfo() { return inContextIdInfo; }

    public List<KnJsonPttSettingHierarchyList> getAssignPttSettingDocList() {
        return assignPttSettingDocList;
    }
}

