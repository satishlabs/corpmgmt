/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSublistDetailsResponse.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonContactInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSublistInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSublistDetailsResponse extends KnStatusInfo {

    @JsonProperty(value = "sublist", required = true)
    @Schema(description = "sublist details", required = true)
    private KnJsonSublistInfo sublistInfo;
    @JsonProperty(value = "memberList")
    @Schema(description = "memberList")
    private KnJsonContactInfoList memberList;
    @JsonProperty(value = "assignedSubsList")
    @Schema(description = "List of MDNs where this sublist is assigned to")
    private List<String> assignedSubsList;

    public KnJsonSublistInfo getSublistInfo() {
        return sublistInfo;
    }

    public void setSublistInfo(KnJsonSublistInfo sublistInfo) {
        this.sublistInfo = sublistInfo;
    }

    public KnJsonContactInfoList getMemberList() {
        return memberList;
    }

    public void setMemberList(KnJsonContactInfoList memberList) {
        this.memberList = memberList;
    }

    public List<String> getAssignedSubsList() {
        return assignedSubsList;
    }

    public void setAssignedSubsList(List<String> assignedSubsList) {
        this.assignedSubsList = assignedSubsList;
    }

    @Override
    public String toString() {
        return "KnJsonSublistDetailsResponse{" +
                "sublistInfo=" + sublistInfo +
                ", memberList=" + memberList +
                ", assignedSubsList=" + assignedSubsList +
                '}';
    }
}
