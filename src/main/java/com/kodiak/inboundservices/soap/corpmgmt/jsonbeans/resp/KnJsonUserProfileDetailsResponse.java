/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGroupDetailsResponse.java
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
import com.kodiak.common.commdto.response.KnXDMCorpOSMInfoRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnUserProfileInfor;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonContactInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonContactList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSublistList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnUserProfileInfo;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Arrays;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonUserProfileDetailsResponse extends KnStatusInfo {

    @JsonProperty(value = "userProfileInfo", required = true)
    @Schema(description = "The userProfile Info")
    private KnJsonUserProfileInfo userProfileInfo;

    @JsonProperty(value = "ownerIdList", required = true)
    @Schema(description = "ownerIdList")
    private List<String> ownerIdList;

    /**
     * Indicator to indicate if the user profile is allowed to be shared with or not
     * 0 - Not Shared
     * 1 - Shared
     */
    @JsonProperty(value = "sharingEnabled", required = false)
    @Schema(description = "sharingEnabled")
    private String sharingEnabled;

    /**
     * List of Corporates where this user profile to be shared with.
     */
    @JsonProperty(value = "userProfileSharedCorpList", required = false)
    @Schema(description = "userProfileSharedCorpList")
    private List<String> userProfileSharedCorpList;
    /**
     * ownerCorpId.
     */
    @JsonProperty(value = "ownerCorpId", required = false)
    @Schema(description = "ownerCorpId")
    private String ownerCorpId;
    /**
     * extCorpId.
     */
    @JsonProperty(value = "ownerExtCorpId", required = false)
    @Schema(description = "ownerExtCorpId")
    private String ownerExtCorpId;


    public KnJsonUserProfileInfo getUserProfileInfo() {
        return userProfileInfo;
    }

    public void setUserProfileInfo(KnJsonUserProfileInfo userProfileInfo) {
        this.userProfileInfo = userProfileInfo;
    }

    public List<String> getOwnerIdList() { return ownerIdList; }

    public void setOwnerIdList(List<String> ownerIdList) { this.ownerIdList = ownerIdList; }

    public String getSharingEnabled() {
        return sharingEnabled;
    }

    public void setSharingEnabled(String sharingEnabled) {
        this.sharingEnabled = sharingEnabled;
    }

    public List<String> getUserProfileSharedCorpList() {
        return userProfileSharedCorpList;
    }

    public void setUserProfileSharedCorpList(List<String> userProfileSharedCorpList) {
        this.userProfileSharedCorpList = userProfileSharedCorpList;
    }

    public String getOwnerCorpId() {
        return ownerCorpId;
    }

    public void setOwnerCorpId(String ownerCorpId) {
        this.ownerCorpId = ownerCorpId;
    }

    public String getOwnerExtCorpId() {
        return ownerExtCorpId;
    }

    public void setOwnerExtCorpId(String ownerExtCorpId) {
        this.ownerExtCorpId = ownerExtCorpId;
    }

    @Override
    public String toString() {
        return "KnJsonUserProfileDetailsResponse{" +
                "userProfileInfo=" + userProfileInfo +
                ", ownerIdList=" + ownerIdList +
                ", sharingEnabled=" + sharingEnabled +
                ", userProfileSharedCorpList=" + userProfileSharedCorpList +
                ", ownerCorpId=" + ownerCorpId +
                ", ownerExtCorpId=" + ownerExtCorpId +
                '}';
    }
}
