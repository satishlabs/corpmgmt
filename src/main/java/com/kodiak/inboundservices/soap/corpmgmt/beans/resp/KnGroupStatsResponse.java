/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnGroupStatsResponse {

    @JsonProperty(value = "groupType")
    @Schema(description = "Gives Group types")
    private String groupType;

    @JsonProperty(value = "groupStats")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private KnGroupStats groupStats;

    public String getGroupType() {
        return groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }

    public KnGroupStats getGroupStats() {
        return groupStats;
    }

    public void setGroupStats(KnGroupStats groupStats) {
        this.groupStats = groupStats;
    }

    @Override
    public String toString() {
        return "KnGroupStatsResponse{" +
                "groupType='" + groupType + '\'' +
                ", GroupTypes=" + groupStats +
                '}';
    }
}








