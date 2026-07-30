/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSublistList.java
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

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSublistInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Arrays;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonUserProfileList extends KnStatusInfo {

    @JsonProperty(value = "userProfileInfoList")
    @Schema(description = "userProfileInfoList")
    private KnJsonUserProfileInfo[] userProfile;

    @JsonProperty(value = "maxTotalCount")
    @Schema(description = "maxTotalCount")
    private Integer maxTotalCount;

    public KnJsonUserProfileInfo[] getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(KnJsonUserProfileInfo[] userProfile) {
        if (userProfile != null) {
            this.userProfile = Arrays.copyOf(userProfile, userProfile.length);
        }
    }

    public Integer getMaxTotalCount() {
        return maxTotalCount;
    }

    public void setMaxTotalCount(Integer maxTotalCount) {
        this.maxTotalCount = maxTotalCount;
    }
}
