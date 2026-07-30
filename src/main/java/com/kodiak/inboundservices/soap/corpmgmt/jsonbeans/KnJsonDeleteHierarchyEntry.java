/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonDeleteHierarchyEntry {

    @JsonProperty(value = "ownerHierarchyName", required = true)
    @Schema(description = "Owner hierarchy ID to delete from the trust matrix", required = true)
    private String sourceHierarchyId;

    @JsonProperty(value = "sharedHierarchyName")
    @Schema(description = "Optional list of target hierarchy IDs to restrict deletion scope")
    private List<String> targetHierarchyIdList;

    public String getSourceHierarchyId() {
        return sourceHierarchyId;
    }

    public void setSourceHierarchyId(String sourceHierarchyId) {
        this.sourceHierarchyId = sourceHierarchyId;
    }

    public List<String> getTargetHierarchyIdList() {
        return targetHierarchyIdList;
    }

    public void setTargetHierarchyIdList(List<String> targetHierarchyIdList) {
        this.targetHierarchyIdList = targetHierarchyIdList;
    }

    @Override
    public String toString() {
        return "KnJsonDeleteHierarchyEntry{" +
                "sourceHierarchyId='" + sourceHierarchyId + '\'' +
                ", targetHierarchyIdList=" + targetHierarchyIdList +
                '}';
    }
}
