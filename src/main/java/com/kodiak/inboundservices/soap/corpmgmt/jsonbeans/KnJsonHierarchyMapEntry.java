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

/**
 * Represents a single source hierarchy entry with its list of target hierarchies.
 * Used in getSharedCorpTrustMatrix response (UCSPROVCONFIG-3193).
 *
 * Groups hierarchy mappings by sourceHieracy (ownerHierarchyId) and lists
 * all target hierarchies (sharedHierarchyId/Name) under it.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonHierarchyMapEntry {

    @JsonProperty(value = "sourceHierarchy")
    @Schema(description = "The owner/source hierarchy ID")
    private String sourceHieracy;

    @JsonProperty(value = "targetHierarchyList")
    @Schema(description = "List of target hierarchies shared under this source hierarchy")
    private List<KnJsonTargetHierarchy> targetHierachylist;

    public String getSourceHieracy() { return sourceHieracy; }
    public void setSourceHieracy(String sourceHieracy) { this.sourceHieracy = sourceHieracy; }

    public List<KnJsonTargetHierarchy> getTargetHierachylist() { return targetHierachylist; }
    public void setTargetHierachylist(List<KnJsonTargetHierarchy> targetHierachylist) { this.targetHierachylist = targetHierachylist; }

    @Override
    public String toString() {
        return "KnJsonHierarchyMapEntry{" +
                "sourceHieracy='" + sourceHieracy + '\'' +
                ", targetHierachylist=" + targetHierachylist +
                '}';
    }
}

