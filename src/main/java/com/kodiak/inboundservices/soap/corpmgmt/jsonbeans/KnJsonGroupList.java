/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Arrays;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupList {

    @JsonProperty(value = "group")
    @Schema(description = "group")
    private KnJsonGroup[] group;

    public KnJsonGroup[] getGroup() {
        return group;
    }

    public void setGroup(KnJsonGroup[] group) {
        if (group != null) {
            this.group = Arrays.copyOf(group, group.length);
        }
    }
}
