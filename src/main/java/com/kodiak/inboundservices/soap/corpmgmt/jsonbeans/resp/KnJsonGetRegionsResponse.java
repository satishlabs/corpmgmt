/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonGetRegionsResponse extends KnStatusInfo{

    @JsonProperty(value = "corpid", required = true)
    @Schema(description = "Corporation ID", required = true)
    private String corpId;

    @JsonProperty(value = "hierarchy_id")
    private String hierarchyId;

    public String getHierarchyId() {
        return hierarchyId;
    }

    public void setHierarchyId(String hierarchyId) {
        this.hierarchyId = hierarchyId;
    }

    @JsonProperty(value = "geoCodeList", required = true)
    @Schema(description = "List of geocodes/regions", required = true)
    private List<String> geoCodeList;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public List<String> getGeoCodeList() {
        return geoCodeList;
    }

    public void setGeoCodeList(List<String> geoCodeList) {
        this.geoCodeList = geoCodeList;
    }

    @Override
    public String toString() {
        return "KnJsonCorpGetRegionsResponse{" +
                "corpid='" + corpId + '\'' +
                ", geoCodeList=" + geoCodeList +
                '}';
    }
}

