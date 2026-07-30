/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonModifyHierarchyRequest {

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", requiredMode = Schema.RequiredMode.REQUIRED)
    private KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction Information", requiredMode = Schema.RequiredMode.REQUIRED)
    private KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "inContextIdInfo", required = true)
    @Schema(description = "In-Context ID Information", requiredMode = Schema.RequiredMode.REQUIRED)
    private KnInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Corporate ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String corpId;

    @JsonProperty(value = "modifiedIdDetails")
    @Schema(description = "List of modified ID details for the hierarchy", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private List<KnJsonModifyIDDetailsRequest> modifiedIdDetails;

    public KnJsonModifyHierarchyRequest() {
    }

    public KnJsonModifyHierarchyRequest(KnJsonAuthInfo authInfo, KnJsonTransactionInfo transactionInfo,
                                        String corpId, List<KnJsonModifyIDDetailsRequest> modifiedIdDetails) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.corpId = corpId;
        this.modifiedIdDetails = modifiedIdDetails;
    }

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

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public List<KnJsonModifyIDDetailsRequest> getModifiedIdDetails() {
        return modifiedIdDetails;
    }

    public void setModifiedIdDetails(List<KnJsonModifyIDDetailsRequest> modifiedIdDetails) {
        this.modifiedIdDetails = modifiedIdDetails;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    @Override
    public String toString() {
        return "KnJsonModifyHierarchyRequest{" +
                "authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", corpId='" + corpId + '\'' +
                ", modifiedIdDetails=" + modifiedIdDetails +
                '}';
    }
}
