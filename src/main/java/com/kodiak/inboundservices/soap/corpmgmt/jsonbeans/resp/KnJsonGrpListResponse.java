/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGroupList;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGrpListResponse extends KnStatusInfo {

    @JsonProperty(value = "groupList")
    @Schema(description = "groupList")
    private KnJsonGroupList groupList;

    @JsonProperty(value = "totalGrpCount")
    @Schema(description = "totalGrpCount")
    private String totalGrpCount;

    public KnJsonGroupList getGroupList() {
        return groupList;
    }

    public void setGroupList(KnJsonGroupList groupList) {
        this.groupList = groupList;
    }

    public String getTotalGrpCount() { return totalGrpCount; }

    public void setTotalGrpCount(String totalGrpCount) { this.totalGrpCount = totalGrpCount; }

    @Override
    public String toString() {
        return "KnJsonGrpListResponse{" +
                "groupList=" + groupList +
                "totalGrpCount=" + totalGrpCount +
                '}';
    }
}
