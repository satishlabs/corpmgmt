/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.common.commdto.common.KnHierarchyGroupMappingInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonUpdateTrustMatrixRequest {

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

    @JsonProperty(value = "hierarchyMap")
    @Schema(description = "Optional list of grouped owner-to-shared hierarchy mappings; each entry maps one owner hierarchy to one or more shared hierarchies")
    private List<KnHierarchyGroupMappingInfo> hierarchyMap;

    @JsonProperty(value = "memFeaturesAllowed")
    @Schema(description = "Member features allowed bitmask")
    private Long memFeaturesAllowed;

    @JsonProperty(value = "sharingFeatureAllowed")
    @Schema(description = "Sharing feature allowed bitmask")
    private Long sharingFeatureAllowed;

    public KnJsonUpdateTrustMatrixRequest() {
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonUpdateTrustMatrixRequest(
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

    public List<KnHierarchyGroupMappingInfo> getHierarchyMap() {
        return hierarchyMap;
    }

    public void setHierarchyMap(List<KnHierarchyGroupMappingInfo> hierarchyMap) {
        this.hierarchyMap = hierarchyMap;
    }

    public Long getMemFeaturesAllowed() {
        return memFeaturesAllowed;
    }

    public void setMemFeaturesAllowed(Long memFeaturesAllowed) {
        this.memFeaturesAllowed = memFeaturesAllowed;
    }

    public Long getSharingFeatureAllowed() {
        return sharingFeatureAllowed;
    }

    public void setSharingFeatureAllowed(Long sharingFeatureAllowed) {
        this.sharingFeatureAllowed = sharingFeatureAllowed;
    }

    @Override
    public String toString() {
        return "KnJsonUpdateTrustMatrixRequest{" +
                "transactionInfo=" + transactionInfo +
                ", authInfo=" + authInfo +
                ", recId='" + recId + '\'' +
                ", sourceCorpId='" + sourceCorpId + '\'' +
                ", targetCorpId='" + targetCorpId + '\'' +
                ", hierarchyMap=" + hierarchyMap +
                ", memFeaturesAllowed=" + memFeaturesAllowed +
                ", sharingFeatureAllowed=" + sharingFeatureAllowed +
                '}';
    }
}
