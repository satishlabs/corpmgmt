/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGroupInfoResponse.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGroupInfo;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupInfoResponse extends KnStatusInfo {

    @JsonProperty(value ="groupInfo")
    private KnJsonGroupInfo groupInfo;

    @JsonProperty(value ="zonePositionAssignmentStatus")
    private String zonePositionAssignmentStatus;

    // Field for tracking unassigned MDNs during auto-assignment
    @JsonProperty(value ="unassignedMdns")
    private List<String> unassignedMdns;


    public KnJsonGroupInfo getGroupInfo() {
        return groupInfo;
    }

    public void setGroupInfo(KnJsonGroupInfo groupInfo) {
        this.groupInfo = groupInfo;
    }

    public String getZonePositionAssignmentStatus() {
        return zonePositionAssignmentStatus;
    }

    public void setZonePositionAssignmentStatus(String zonePositionAssignmentStatus) {
        this.zonePositionAssignmentStatus = zonePositionAssignmentStatus;
    }
    public List<String> getUnassignedMdns() {
        return unassignedMdns;
    }

    public void setUnassignedMdns(List<String> unassignedMdns) {
        this.unassignedMdns = unassignedMdns;
    }
    @Override
    public String toString() {
        return "KnJsonGroupInfoResponse{" +
                "groupInfo=" + groupInfo +
                ", zonePositionAssignmentStatus=" + zonePositionAssignmentStatus +
                ", unassignedMdns=" + unassignedMdns +
                '}';
    }
}
