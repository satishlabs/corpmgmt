/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGrpHierarchyInfo {

    @JsonProperty(value = "ownerHierarchyId")
    @Schema(description = "Format: AlphaNumeric; \n" + "The owner hierarchy ID. Optional - used on create/delete trust matrix, not used in create/modify group operations.", required = false)
    private String ownerHierarchyId;

    @JsonProperty(value = "sharedHierarchyId")
    @Schema(description = "Format: AlphaNumeric; \n" + "The shared hierarchy ID", required = false)
    private String sharedHierarchyId;

    @JsonProperty(value = "sharedHierarchyName")
    @Schema(description = "Format: AlphaNumeric; \n" + "The shared hierarchy name", required = false)
    private String sharedHierarchyName;

    public String getOwnerHierarchyId() { return ownerHierarchyId; }

    public void setOwnerHierarchyId(String ownerHierarchyId) { this.ownerHierarchyId = ownerHierarchyId; }

    public String getSharedHierarchyId() { return sharedHierarchyId; }

    public void setSharedHierarchyId(String sharedHierarchyId) { this.sharedHierarchyId = sharedHierarchyId; }

    public String getSharedHierarchyName() { return sharedHierarchyName; }

    public void setSharedHierarchyName(String sharedHierarchyName) { this.sharedHierarchyName = sharedHierarchyName; }

    @Override
    public String toString() {
        return "KnJsonGrpHierarchyInfo{" +
                "ownerHierarchyId='" + ownerHierarchyId + '\'' +
                ", sharedHierarchyId='" + sharedHierarchyId + '\'' +
                ", sharedHierarchyName='" + sharedHierarchyName + '\'' +
                '}';
    }
}

