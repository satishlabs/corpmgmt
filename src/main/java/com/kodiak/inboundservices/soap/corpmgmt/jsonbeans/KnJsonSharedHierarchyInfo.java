/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * JSON bean carrying a single shared-hierarchy entry used in group create/modify/getDetails APIs.
 * targetCorpId identifies the external corp; targetHierarchyId is the hierarchy within that corp.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSharedHierarchyInfo {

    @JsonProperty(value = "targetCorpId", required = true)
    @Schema(description = "External corporate ID of the target (shared) agency", required = true)
    private String targetCorpId;

    @JsonProperty(value = "targetHierarchyId", required = true)
    @Schema(description = "Hierarchy ID within the target agency", required = true)
    private String targetHierarchyId;

    public String getTargetCorpId() { return targetCorpId; }
    public void setTargetCorpId(String targetCorpId) { this.targetCorpId = targetCorpId; }

    public String getTargetHierarchyId() { return targetHierarchyId; }
    public void setTargetHierarchyId(String targetHierarchyId) { this.targetHierarchyId = targetHierarchyId; }

    @Override
    public String toString() {
        return "KnJsonSharedHierarchyInfo{" +
                "targetCorpId='" + targetCorpId + '\'' +
                ", targetHierarchyId='" + targetHierarchyId + '\'' +
                '}';
    }
}
