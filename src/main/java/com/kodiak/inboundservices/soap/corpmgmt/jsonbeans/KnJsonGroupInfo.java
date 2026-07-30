/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGroupInfo.java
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

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupInfo extends KnJsonGroup {

    @JsonProperty(value = "maxGroupMemberLimitFlag")
    @Schema(description = "Format: Numeric; \n" +
            "-1 – below max limit\n" +
            "0 – equal to max limit\n" +
            "1 – more than max limit\n")
    private String maxGroupMemberLimitFlag;

    @JsonProperty(value = "memberCount")
    @Schema(description = "The current member count of the group")
    private String memberCount;

    @JsonProperty(value = "privilegeMembers")
    @Schema(description = "privilegeMembers")
    private KnJsonContactList privilegeMembers;

    @JsonProperty(value = "ownerIdList")
    @Schema(description = "ownerIdList")
    private List<String> ownerIdList;

    @JsonProperty(value = "sharedIdList")
    @Schema(description = "sharedIdList")
    private List<String> sharedIdList;

    public String getMaxGroupMemberLimitFlag() {
        return maxGroupMemberLimitFlag;
    }

    public void setMaxGroupMemberLimitFlag(String maxGroupMemberLimitFlag) {
        this.maxGroupMemberLimitFlag = maxGroupMemberLimitFlag;
    }

    public String getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(String memberCount) {
        this.memberCount = memberCount;
    }

    public KnJsonContactList getPrivilegeMembers() {
        return privilegeMembers;
    }

    public void setPrivilegeMembers(KnJsonContactList privilegeMembers) {
        this.privilegeMembers = privilegeMembers;
    }

    public List<String> getOwnerIdList() { return ownerIdList; }

    public void setOwnerIdList(List<String> ownerIdList) { this.ownerIdList = ownerIdList; }

    public List<String> getSharedIdList() {
        return sharedIdList;
    }

    public void setSharedIdList(List<String> sharedIdList) {
        this.sharedIdList = sharedIdList;
    }

    @Override
    public String toString() {
        return "KnJsonGroupInfo{" +
                "maxGroupMemberLimitFlag='" + maxGroupMemberLimitFlag + '\'' +
                ", memberCount='" + memberCount + '\'' +
                ", privilegeMembers=" + privilegeMembers +
                ", ownerIdList=" + ownerIdList +
                ", sharedIdList=" + sharedIdList +
                '}';
    }
}
