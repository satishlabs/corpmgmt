/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Arrays;

public class KnGroupIdArray {

    @JsonProperty(value = "groupId")
    @Schema(description = "Array of String")
    private String[] groupId;

    public String[] getGroupId() {
        return groupId;
    }

    public void setGroupId(String[] groupId) {
        this.groupId = groupId;
    }

    @Override
    public String toString() {
        return "KnGroupIdArray{" +
                "groupId=" + Arrays.toString(groupId) +
                '}';
    }
}
