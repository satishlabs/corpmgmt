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
public class KnJsonGetPttSettingDocMdnListRequest {
    @JsonProperty(value = "corpId")
    @Schema(description = "Corporate Id of the Corporation")
    private String corpId;
    @JsonProperty(value = "hierarchy_id")
    @Schema(description = "hierarchy Id")
    private String hierarchy_id;
    @JsonProperty(value = "pttSettingDocId")
    @Schema(description = "pttSettingDocId (PTT Template Id")
    private String pttSettingDocId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    public KnJsonGetPttSettingDocMdnListRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonGetPttSettingDocMdnListRequest(@JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
                                                @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                                @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public String getHierarchy_id() {
        return hierarchy_id;
    }

    public String getPttSettingDocId() {
        return pttSettingDocId;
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

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public void setHierarchy_id(String hierarchy_id) {
        this.hierarchy_id = hierarchy_id;
    }

    public void setPttSettingDocId(String pttSettingDocId) {
        this.pttSettingDocId = pttSettingDocId;
    }

    @Override
    public String toString() {
        return "KnJsonGetPttSettingDocMdnListRequest{" +
                "corpId='" + corpId + '\'' +
                ", hierarchy_id='" + hierarchy_id + '\'' +
                ", pttSettingDocId='" + pttSettingDocId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}
