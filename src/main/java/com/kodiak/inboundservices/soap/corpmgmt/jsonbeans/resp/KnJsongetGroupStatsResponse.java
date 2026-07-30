/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupStatsResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsongetGroupStatsResponse extends KnStatusInfo{
    @JsonProperty(value = "groupStats")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private KnCorpGroupStatsResponse groupStats;

    public KnCorpGroupStatsResponse getGroupStats() {
        return groupStats;
    }

    public void setGroupStats(KnCorpGroupStatsResponse groupStats) {
        this.groupStats = groupStats;
    }

    @Override
    public String toString() {
        return "KnJsongetGroupStatsResponse{" +
                "GroupTypes=" + groupStats +
                '}';
    }
    /*private List<KnCORPGroupStatsRespDTO> groupStats;*/
}
