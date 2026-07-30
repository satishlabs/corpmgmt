/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupStatsResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnCorpGroupStatsResponse {

    @JsonProperty(value = "groupTypes")
    @Schema(description = "Gives Group types")
    private List<KnGroupStatsResponse> groupTypes;

    public List<KnGroupStatsResponse> getGroupTypes() {
        return groupTypes;
    }
    public void setGroupTypes(List<KnGroupStatsResponse> groupTypes) {
        this.groupTypes = groupTypes;
    }
    @Override
    public String toString() {
        return "KnCorpGroupStatsResponse{" +
                "groupTypes=" + groupTypes +
                '}';
    }
}