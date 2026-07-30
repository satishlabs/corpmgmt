/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.commdto.common.KnHierarchyMappingInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupMemberProp;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGrpSharedCorpInfo {

    @JsonProperty(value = "extCorpID", required = true)
    @Schema(description = "Format: AlphaNumeric; \n" + "The externalCorpId", required = true)
    private String extCorpID;
    @JsonProperty(value = "intCorpID", required = true)
    @Schema(description = "Format: Numeric; \n" + "The internalCorpId", required = true)
    private String intCorpID;
    @JsonProperty(value = "sharingFeatureAllowed", required = true)
    @Schema(description = "Format: Numeric; \n" + "The sharingFeatureAllowed", required = true)
    private String sharingFeatureAllowed;
    @JsonProperty(value = "groupMemberProps", required = false)
    @Schema(description = "Format: Complex; \n" + "groupMemberProps", required = false)
    private KnCorpGroupMemberProp groupMemberProps;
    @JsonProperty(value = "recId")
    @Schema(description = "Format: AlphaNumeric; \n" + "The trust-matrix record ID (null for legacy rows)", required = false)
    private String recId;
    @JsonProperty(value = "hierarchyMappings")
    @Schema(description = "Format: Complex; \n" + "Per-hierarchy sharing scopes for this trust matrix entry", required = false)
    private List<KnHierarchyMappingInfo> hierarchyMappings;
    @JsonProperty(value = "hierarchyList")
    @Schema(description = "Format: Complex; \n" + "List of hierarchy info for this shared corp entry", required = false)
    private List<KnJsonGrpHierarchyInfo> hierarchyList;
    @JsonProperty(value = "hierarchyMap")
    @Schema(description = "Format: Complex; \n" + "Hierarchy mappings grouped by source hierarchy for trust matrix response", required = false)
    private List<KnJsonHierarchyMapEntry> hierarchyMap;

    public String getExtCorpID() { return extCorpID; }

    public void setExtCorpID(String extCorpID) { this.extCorpID = extCorpID; }

    public String getIntCorpID() { return intCorpID; }

    public void setIntCorpID(String intCorpID) { this.intCorpID = intCorpID; }

    public KnCorpGroupMemberProp getGroupMemberProps() { return groupMemberProps; }

    public void setGroupMemberProps(KnCorpGroupMemberProp groupMemberProps) { this.groupMemberProps = groupMemberProps; }

    public String getSharingFeatureAllowed() {
        return sharingFeatureAllowed;
    }

    public void setSharingFeatureAllowed(String sharingFeatureAllowed) {
        this.sharingFeatureAllowed = sharingFeatureAllowed;
    }

    public String getRecId() { return recId; }

    public void setRecId(String recId) { this.recId = recId; }

    public List<KnHierarchyMappingInfo> getHierarchyMappings() { return hierarchyMappings; }

    public void setHierarchyMappings(List<KnHierarchyMappingInfo> hierarchyMappings) { this.hierarchyMappings = hierarchyMappings; }

    public List<KnJsonGrpHierarchyInfo> getHierarchyList() { return hierarchyList; }

    public void setHierarchyList(List<KnJsonGrpHierarchyInfo> hierarchyList) { this.hierarchyList = hierarchyList; }

    public List<KnJsonHierarchyMapEntry> getHierarchyMap() { return hierarchyMap; }

    public void setHierarchyMap(List<KnJsonHierarchyMapEntry> hierarchyMap) { this.hierarchyMap = hierarchyMap; }

    @Override
    public String toString() {
        return "KnJsonGrpSharedCorpInfo{" +
                "extCorpID='" + extCorpID + '\'' +
                ", intCorpID='" + intCorpID + '\'' +
                ", groupMemberProps=" + groupMemberProps +
                ", sharingFeatureAllowed=" + sharingFeatureAllowed +
                ", recId='" + recId + '\'' +
                ", hierarchyMappings=" + hierarchyMappings +
                ", hierarchyList=" + hierarchyList +
                ", hierarchyMap=" + hierarchyMap +
                '}';
    }
}
