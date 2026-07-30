/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGroup.java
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
public class KnJsonGroup {
    @JsonProperty(value ="groupId")
    private String groupId;
    @JsonProperty(value ="groupName")
    private String groupName;
    @JsonProperty(value ="groupType")
    private String groupType; //1 - Shared Group, 2 - Dispatch Group
    @JsonProperty(value ="avatar")
    private String avatar;
    @JsonProperty(value = "isLargeGrp")
    @Schema(description = "Format: Boolean; \n" +
            "This flag indicated whether group is Large")
    private String largeGrp;

    @JsonProperty(value ="groupUri")
    private String groupUri;

    @JsonProperty(value = "mcxGrpInd")
    @Schema(description = "Format: String; \n" +
            "This flag indicated whether group is mcxgroup")
    private String mcxGrpInd;

    @JsonProperty(value = "grpProfileId")
    private String grpProfileId;

    @JsonProperty(value = "grpShared", required = false)
    @Schema(description = "Format: Numeric; \n" + "created groups with this profile are shared with other corporate or not", required = false)
    private String grpShared;

    @JsonProperty(value = "grpSharedCorpList", required = false)
    @Schema(description = "Format: Complex Type; \n" + "shared corporate information", required = false)
    private List<KnJsonGrpSharedCorpInfo> grpSharedCopList;

    @JsonProperty(value = "grpOwnerCorpId", required = false)
    @Schema(description = "Format: Numeric; \n" + "This parameter shall provide the Group Owner’s Internal Corporate ID", required = false)
    private String grpOwnerCorpId;

    @JsonProperty(value = "grpOwnerExtCorpId", required = false)
    @Schema(description = "Format: AlphaNumeric; \n" + "This parameter shall provide the Group Owner’s External Corporate ID", required = false)
    private String grpOwnerExtCorpId;

    @JsonProperty(value ="isPreConfiguredGroup")
    @Schema(description = "Format: String; \n" +
            "This flag indicates whether group is PreConfigured Group for User or Group ReGroup")
    private String isPreConfiguredGroup;
    @JsonProperty(value = "ugwInterop", required = false)
    @Schema(description = "Format: String; \n" + "This flag indicated whether group is ugwInterop Group", required = false)
    private String ugwInterop;
    @JsonProperty(value = "recordingFS", required = false)
    @Schema(description = "Format: String; \n" + "This flag indicated whether group is recordingFS Group", required = false)
    private String recordingFS;

    @JsonProperty(value = "authorizedLargeTG", required = false)
    @Schema(description = "Format: String; \n" + "This flag indicates whether request should be accepted or not for large Group", required = false)
    private String authorizedLargeTG;
    @JsonProperty(value = "videoPermission", required = false)
    @Schema(description = "Format: String; \n" + "Video permission for group level", required = false)
    private String videoPermission;

    public String getIsPreConfiguredGroup() {
        return isPreConfiguredGroup;
    }

    public void setIsPreConfiguredGroup(String isPreConfiguredGroup) {
        this.isPreConfiguredGroup = isPreConfiguredGroup;
    }

    public String getMcxGrpInd() {
		return mcxGrpInd;
	}

	public void setMcxGrpInd(String mcxGrpInd) {
		this.mcxGrpInd = mcxGrpInd;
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

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getLargeGrp() {
        return largeGrp;
    }

    public void setLargeGrp(String largeGrp) {
        this.largeGrp = largeGrp;
    }

    public String getGroupUri() { return groupUri; }

    public void setGroupUri(String groupUri) { this.groupUri = groupUri; }

    public String getGrpProfileId() { return grpProfileId; }

    public void setGrpProfileId(String grpProfileId) { this.grpProfileId = grpProfileId; }


    public String getGrpShared() {return grpShared; }

    public void setGrpShared(String grpShared) {this.grpShared = grpShared; }

    public List<KnJsonGrpSharedCorpInfo> getGrpSharedCopList() {return grpSharedCopList; }

    public void setGrpSharedCopList(List<KnJsonGrpSharedCorpInfo> grpSharedCopList) {this.grpSharedCopList = grpSharedCopList; }

    public String getGrpOwnerCorpId() {return grpOwnerCorpId; }

    public void setGrpOwnerCorpId(String grpOwnerCorpId) {this.grpOwnerCorpId = grpOwnerCorpId; }

    public String getGrpOwnerExtCorpId() {return grpOwnerExtCorpId; }

    public void setGrpOwnerExtCorpId(String grpOwnerExtCorpId) {this.grpOwnerExtCorpId = grpOwnerExtCorpId; }

    public String getUgwInterop() {
        return ugwInterop;
    }

    public void setUgwInterop(String ugwInterop) {
        this.ugwInterop = ugwInterop;
    }

    public String getRecordingFS() {
        return recordingFS;
    }

    public void setRecordingFS(String recordingFS) {
        this.recordingFS = recordingFS;
    }
    public String getAuthorizedLargeTG() {return authorizedLargeTG;}

    public void setAuthorizedLargeTG(String authorizedLargeTG) {
        this.authorizedLargeTG = authorizedLargeTG;
    }
    public String getVideoPermission() {
        return videoPermission;
    }

    public void setVideoPermission(String videoPermission) {
        this.videoPermission = videoPermission;
    }
    @Override
    public String toString() {
        return "KnJsonGroup{" +
                "groupId='" + groupId + '\'' +
                ", groupName='" + groupName + '\'' +
                ", groupType='" + groupType + '\'' +
                ", avatar='" + avatar + '\'' +
                ", largeGrp='" + largeGrp + '\'' +
                ", groupUri='" + groupUri + '\'' +
                ", mcxGrpInd='" + mcxGrpInd + '\'' +
                ", grouppProfileId='" + grpProfileId + '\'' +
                ", grouppShared='" + grpShared + '\'' +
                ", groupSharedCopList=" + grpSharedCopList +
                ", groupOwnerCorpId='" + grpOwnerCorpId + '\'' +
                ", groupOwnerExtCorpId='" + grpOwnerExtCorpId + '\'' +
                ", isPreConfiguredGroup='" + isPreConfiguredGroup + '\'' +
                ", ugwInterop='" + ugwInterop + '\'' +
                ", recordingFS='" + recordingFS + '\'' +
                ", authorizedLargeTG='" + authorizedLargeTG + '\'' +
                ", videoPermission='" + videoPermission + '\'' +
                '}';
    }
}
