/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonDeleteHierarchyEntry;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonDeleteCorpTrustMatrixRequest {

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "recId")
    @Schema(description = "Optional record identifier")
    private String recId;

    @JsonProperty(value = "sourceExtCorpID")
    @Schema(description = "Source/owner external corporate ID")
    private String sourceCorpId;

    @JsonProperty(value = "targetExtCorpID")
    @Schema(description = "Target external corporate ID")
    private String targetCorpId;

    @JsonProperty(value = "deleteHierarchy")
    @Schema(description = "Optional list of hierarchy-scoped delete entries (CASE 2). Omit for full delete (CASE 1).")
    private List<KnJsonDeleteHierarchyEntry> deleteHierarchy;

    public KnJsonDeleteCorpTrustMatrixRequest() {
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonDeleteCorpTrustMatrixRequest(
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public String getRecId() {
        return recId;
    }

    public void setRecId(String recId) {
        this.recId = recId;
    }

    public String getSourceCorpId() {
        return sourceCorpId;
    }

    public void setSourceCorpId(String sourceCorpId) {
        this.sourceCorpId = sourceCorpId;
    }

    public String getTargetCorpId() {
        return targetCorpId;
    }

    public void setTargetCorpId(String targetCorpId) {
        this.targetCorpId = targetCorpId;
    }

    public List<KnJsonDeleteHierarchyEntry> getDeleteHierarchy() {
        return deleteHierarchy;
    }

    public void setDeleteHierarchy(List<KnJsonDeleteHierarchyEntry> deleteHierarchy) {
        this.deleteHierarchy = deleteHierarchy;
    }

    @Override
    public String toString() {
        return "KnJsonDeleteCorpTrustMatrixRequest{" +
                "transactionInfo=" + transactionInfo +
                ", authInfo=" + authInfo +
                ", recId='" + recId + '\'' +
                ", sourceCorpId='" + sourceCorpId + '\'' +
                ", targetCorpId='" + targetCorpId + '\'' +
                ", deleteHierarchy=" + deleteHierarchy +
                '}';
    }
}
