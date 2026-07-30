/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSublistInfo.java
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


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSublistInfo {

    @JsonProperty(value = "sublistId")
    @Schema(description = "Format: Numeric; \n" +
            "The Sublist Id")
    private String sublistId;
    @JsonProperty(value = "sublistName")
    @Schema(description = "Name of the Sublist")
    private String sublistName;
    @JsonProperty(value = "sublistType")
    @Schema(description = "Format: Numeric; \n" +
            "0 – private list\n" +
            "1 – shared list\n")
    private String sublistType;
    @JsonProperty(value = "memberCount")
    @Schema(description = "The current member count of the Sublist")
    private String memberCount;

    @JsonProperty(value = "listType")
    @Schema(description = "The current userProfileListType of the Sublist")
    private Integer userProfileListType;

    @JsonProperty(value = "listDistribution")
    @Schema(description = "The current listDistribution of the Sublist")
    private Integer listDistribution;

    public String getSublistId() {
        return sublistId;
    }

    public void setSublistId(String sublistId) {
        this.sublistId = sublistId;
    }

    public String getSublistName() {
        return sublistName;
    }

    public void setSublistName(String sublistName) {
        this.sublistName = sublistName;
    }

    public String getSublistType() {
        return sublistType;
    }

    public void setSublistType(String sublistType) {
        this.sublistType = sublistType;
    }

    public String getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(String memberCount) {
        this.memberCount = memberCount;
    }

    public Integer getUserProfileListType() {
        return userProfileListType;
    }

    public void setUserProfileListType(Integer userProfileListType) {
        this.userProfileListType = userProfileListType;
    }

    public Integer getListDistribution() {
        return listDistribution;
    }

    public void setListDistribution(Integer listDistribution) {
        this.listDistribution = listDistribution;
    }
}
