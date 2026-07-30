/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubscriberGroupDetailsResponse.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonContactInfoList;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubscriberGroupDetailsResponse {

    @JsonProperty(value = "groupName")
    @Schema(description = "Name of the Corporate group")
    private String groupName;
    @JsonProperty(value = "groupMembers")
    @Schema(description = "Group Members")
    private KnJsonContactInfoList groupMembers;
    @JsonProperty(value = "groupMemberCount")
    @Schema(description = "Group Member Count")
    private String groupMemberCount;

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public KnJsonContactInfoList getGroupMembers() {
        return groupMembers;
    }

    public void setGroupMembers(KnJsonContactInfoList groupMembers) {
        this.groupMembers = groupMembers;
    }

    public String getGroupMemberCount() {
        return groupMemberCount;
    }

    public void setGroupMemberCount(String groupMemberCount) {
        this.groupMemberCount = groupMemberCount;
    }
}
