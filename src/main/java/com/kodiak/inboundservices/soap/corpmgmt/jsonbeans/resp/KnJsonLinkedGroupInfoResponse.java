/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonLinkedGroupInfoResponse.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonLinkedGroupInfoResponse extends KnStatusInfo {

    @JsonProperty(value = "groupMdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "MDN of the linked group. Mdn number can have a prefix '+'", required = true)
    private String groupMdn;
    @JsonProperty(value = "groupId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The groupId of the Group", required = true)
    private String groupId;
    @JsonProperty(value = "groupName", required = true)
    @Schema(description = "The name of the group", required = true)
    private String groupName;
    @JsonProperty(value = "groupType")
    @Schema(description = "Format: Numeric; \n" +
            "The type of the group – \n" +
            "1 – Standard Group\n" +
            "2 – Dispatch Group\n" +
            "3 – Broadcast Group\n")
    private String groupType;

    public String getGroupMdn() {
        return groupMdn;
    }

    public void setGroupMdn(String groupMdn) {
        this.groupMdn = groupMdn;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupType() {
        return groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }
}
