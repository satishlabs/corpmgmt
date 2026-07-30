/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonUnAssignPttSettingDocList {

    @JsonProperty(value = "hierarchyId")
    @Schema(description = "The hierarchy Id")
    private String hierarchyId;

    @JsonProperty(value = "pttSettingDocList")
    @Schema(description = "The list of pttSettingDoc")
    private String[] pttSettingDocList;


    @JsonCreator
    public KnJsonUnAssignPttSettingDocList(
            @JsonProperty(value = "hierarchyId") String hierarchyId,
            @JsonProperty(value = "pttSettingDocList", required = true) String[] pttSettingDocList) {

        this.hierarchyId=hierarchyId;
        this.pttSettingDocList=pttSettingDocList;
    }

    public String getHierarchyId() { return hierarchyId; }

    public String[] pttSettingDocList() { return pttSettingDocList; }

}

