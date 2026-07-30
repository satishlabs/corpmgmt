/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGrpPropertyList.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Sunil Biradar             July 20, 2022                12.3+
 * <p>
 * <p>
 * Copyright (c) 2022 Kodiak Networks, Inc., a Motorola Solutions, Inc. company
 * Motorola Solutions, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Motorola Solutions
 * Inc.(MSI) company. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with MSI.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.couchbase.client.core.deps.com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGrpPropertyList {

    @JsonProperty(value = "groupProperty", required = false)
    @Schema(description = "Format: Complex Type; \n" + "Group Property Details", required = false)
    private List<KnJsonGrpPropertyInfo> groupProperty;

    public List<KnJsonGrpPropertyInfo> getGroupProperty() {
        return groupProperty;
    }

    public void setGroupProperty(List<KnJsonGrpPropertyInfo> groupProperty) {
        this.groupProperty = groupProperty;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(KnJsonGrpPropertyList.class.getName()).append('@').append(Integer.toHexString(System.identityHashCode(this))).append('[');
        sb.append("groupProperty");
        sb.append('=');
        sb.append(((this.groupProperty == null)?"<null>":this.groupProperty));
        sb.append(',');
        if (sb.charAt((sb.length()- 1)) == ',') {
            sb.setCharAt((sb.length()- 1), ']');
        } else {
            sb.append(']');
        }
        return sb.toString();
    }
}
