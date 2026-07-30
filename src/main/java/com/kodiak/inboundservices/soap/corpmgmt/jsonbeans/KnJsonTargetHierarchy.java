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
 * Represents a single target hierarchy entry within a hierarchy map.
 * Used in getSharedCorpTrustMatrix response (UCSPROVCONFIG-3193).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonTargetHierarchy {

    @JsonProperty(value = "hierarchyId")
    @Schema(description = "The shared/target hierarchy ID")
    private String hierarchyId;

    @JsonProperty(value = "hierarchyName")
    @Schema(description = "The shared/target hierarchy name")
    private String hierarchyName;

    public String getHierarchyId() { return hierarchyId; }
    public void setHierarchyId(String hierarchyId) { this.hierarchyId = hierarchyId; }

    public String getHierarchyName() { return hierarchyName; }
    public void setHierarchyName(String hierarchyName) { this.hierarchyName = hierarchyName; }

    @Override
    public String toString() {
        return "KnJsonTargetHierarchy{" +
                "hierarchyId='" + hierarchyId + '\'' +
                ", hierarchyName='" + hierarchyName + '\'' +
                '}';
    }
}

