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
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonContactInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonContactList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSharedHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSublistList;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupDetailsResponse extends KnStatusInfo {

    @JsonProperty(value = "groupName")
    @Schema(description = "The group name")
    private String groupName;
    @JsonProperty(value = "groupType")
    @Schema(description = "Format: Numeric; \n" +
            "The type of the group – \n" +
            "1 – Standard Group\n" +
            "2 – Dispatch Group\n" +
            "3 – Broadcast Group\n")
    private String groupType;
    @JsonProperty(value = "groupMembers")
    private KnJsonContactInfoList groupMembers;
    @JsonProperty(value = "sublistList")
    private KnJsonSublistList sublistList;
    @JsonProperty(value = "memberProperties")
    @Schema(description = "Placeholder for supervisory, dispatcher and broadcaster member " +
            "properties for members via Sublist")
    private KnJsonContactList memberProperties;
    @JsonProperty(value = "groupMemberCount")
    @Schema(description = "Format: Numeric; \n" +
            "The total count of members in the group")
    private String groupMemberCount;
    @JsonProperty(value = "overrideDND")
    @Schema(description = "Format: Numeric; \n" +
            "The flag indicates override DND presence state. " +
            "This is applicable if group type is Broadcast group (3). Allowed values are 0 and 1 only")
    private String overrideDND;
    @JsonProperty(value = "avatar")
    @Schema(description = "Format: Numeric; \n" +
            "The flag indicating the avatar id of the group\n" +
            "Allowed values are 0 to 9999\n")
    private String avatar;
    @JsonProperty(value = "hangTimeOut")
    @Schema(description = "Format: Numeric; \n" +
            "Hang Timer:- \n" +
            "Allowed Range: 1 - 180")
    private String hangTimeOut;
    @JsonProperty(value = "emergOverrideDND")
    @Schema(description = "Format: Numeric; \n" +
            "Emergency DND Override Flag:- \n" +
            "Allowed Values: 0 - disabled, 1 - enabled")
    private String emergOverrideDND;
    @JsonProperty(value = "emergHangTimeAddOn")
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Hang Timer Add-On:- \n" +
            "Allowed Range: 1 - 999")
    private String emergHangTimeAddOn;
    @JsonProperty(value = "emergAutoFloorTimer")
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Auto Floor Timer:- \n" +
            "Allowed Range: 5 - 30")
    private String emergAutoFloorTimer;
    @JsonProperty(value = "isEmergGrp")
    @Schema(description = "Format: Boolean; \n" +
            "This flag indicated whether group is part of emergency destinations")
    private String isEmergGrp;
    @JsonProperty(value = "groupOwner")
    @Schema(description = "Format: Numeric; \n" +
            "This flag indicated whether group is having any GroupOwner; \n" +
            "GroupOwner is numeric and can have a prefix ‘+’")
    private String groupOwner;
    @JsonProperty(value = "groupCreatedBy")
    @Schema(description = "Format: Numeric; \n" +
            "This flag indicated group created through which interface; \n" +
            "0: CAT; 1: DCGM; 2: ABDG")
    private String groupCreatedBy;
    @JsonProperty(value = "isLargeGrp")
    @Schema(description = "Format: Boolean; \n" +
            "This flag indicated whether group is Large")
    private String largeGrp;
    @JsonProperty(value = "OSMListDetails")
    @Schema(description = "OSM List Details")
    private KnXDMCorpOSMInfoRespDTO OSMListDetails;
    @JsonProperty(value = "groupUri")
    @Schema(description = "Format: String; \n" +
            "This is Standard MCPTT Group URI")
    private String groupUri;

    @JsonProperty(value = "mcxGrpInd")
    @Schema(description = "Format: Numeric; \n" +
            "The MCX group Indicator – \n" +
            "0 – Non MCX Group\n" +
            "1 – MCX Group\n")
    private String mcxGrpInd;
    @JsonProperty(value = "grpProfileId")
    @Schema(description = "Format: Numeric; \n" +
            "group profile id – \n")
    private String grpProfileId;
    @JsonProperty(value = "audioCutIn")
    @Schema(description = "Format: Numeric; \n" +
            "The audioCutIn Indicator – \n" +
            "0 – Disabled\n" +
            "1 – Enabled\n")
    private String audioCutIn;
    @JsonProperty(value = "grpServiceType")
    @Schema(description = "Format: Numeric; \n" +
            "The group service type Indicator – \n" +
            "0 – MCPTT\n" +
            "1 – MCVIDEO\n" +
            "2 – MCDATA\n"+
            "7 – DEFAULT\n")
    private String grpServiceType;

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

    @JsonProperty(value = "ownerIdList", required = false)
    @Schema(description = "Format: Numeric; \n" + "This parameter shall provide the Group Owner’s FAN IDS", required = false)
    private List<String> ownerIdList;

    @JsonProperty(value = "isPreConfiguredGroup", required = false)
    @Schema(description = "Format: Numeric; \n" + "This flag indicated whether group is PreConfigured Group for User or Group ReGroup", required = false)
    private String isPreConfiguredGroup;

    @JsonProperty(value = "ugwInterop", required = false)
    @Schema(description = "Format: String; \n" + "This flag indicated whether group is ugwInterop Group", required = false)
    private String ugwInterop;

    @JsonProperty(value = "recordingFS", required = false)
    @Schema(description = "Format: String; \n" + "This flag indicated whether group is recordingFS Group", required = false)
    private String recordingFS;

    @JsonProperty(value = "sharedIdList", required = false)
    @Schema(description = "Format: Numeric; \n" + "This parameter shall provide the Group shared FAN IDS", required = false)
    private List<String> sharedIdList;

    @JsonProperty(value = "authorizedLargeTG", required = false)
    @Schema(description = "Format: String; \n" + "This flag indicates whether request should be accepted or not for large Group", required = false)
    private String authorizedLargeTG;
    @JsonProperty(value = "videoPermission", required = false)
    @Schema(description = "Format: String; \n" + "Video permission for group level", required = false)
    private String videoPermission;

    @JsonProperty(value = "sharedHierarchyList", required = false)
    @Schema(description = "Format: Complex Type; \n" + "List of hierarchy-scoped sharing entries (targetCorpId + targetHierarchyId) — Phase 6", required = false)
    private List<KnJsonSharedHierarchyInfo> sharedHierarchyList;
    @JsonProperty(value = "ownerAgencyName")
    @Schema(description = "Format: String; \n" + "This parameter shall provide the Group Owner’s Agency Name")
    private String ownerAgencyName;
    @JsonProperty(value = "ownerOrganizationName")
    @Schema(description = "Format: String; \n" + "This parameter shall provide the Group Owner’s Organization Name")
    private String ownerOrganizationName;

    public String getIsPreConfiguredGroup() {
        return isPreConfiguredGroup;
    }

    public void setIsPreConfiguredGroup(String isPreConfiguredGroup) {
        this.isPreConfiguredGroup = isPreConfiguredGroup;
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

    public KnJsonContactInfoList getGroupMembers() {
        return groupMembers;
    }

    public void setGroupMembers(KnJsonContactInfoList groupMembers) {
        this.groupMembers = groupMembers;
    }

    public KnJsonSublistList getSublistList() {
        return sublistList;
    }

    public void setSublistList(KnJsonSublistList sublistList) {
        this.sublistList = sublistList;
    }

    public KnJsonContactList getMemberProperties() {
        return memberProperties;
    }

    public void setMemberProperties(KnJsonContactList memberProperties) {
        this.memberProperties = memberProperties;
    }

    public String getGroupMemberCount() {
        return groupMemberCount;
    }

    public void setGroupMemberCount(String groupMemberCount) {
        this.groupMemberCount = groupMemberCount;
    }

    public String getOverrideDND() {
        return overrideDND;
    }

    public void setOverrideDND(String overrideDND) {
        this.overrideDND = overrideDND;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getHangTimeOut() {
        return hangTimeOut;
    }

    public void setHangTimeOut(String hangTimeOut) {
        this.hangTimeOut = hangTimeOut;
    }

    public String getEmergOverrideDND() {
        return emergOverrideDND;
    }

    public void setEmergOverrideDND(String emergOverrideDND) {
        this.emergOverrideDND = emergOverrideDND;
    }

    public String getEmergHangTimeAddOn() {
        return emergHangTimeAddOn;
    }

    public void setEmergHangTimeAddOn(String emergHangTimeAddOn) {
        this.emergHangTimeAddOn = emergHangTimeAddOn;
    }

    public String getEmergAutoFloorTimer() {
        return emergAutoFloorTimer;
    }

    public void setEmergAutoFloorTimer(String emergAutoFloorTimer) {
        this.emergAutoFloorTimer = emergAutoFloorTimer;
    }

    public String getIsEmergGrp() {
        return isEmergGrp;
    }

    public void setIsEmergGrp(String isEmergGrp) {
        this.isEmergGrp = isEmergGrp;
    }

    public String getGroupOwner() {
        return groupOwner;
    }

    public void setGroupOwner(String groupOwner) {
        this.groupOwner = groupOwner;
    }

    public String getGroupCreatedBy() {
        return groupCreatedBy;
    }

    public void setGroupCreatedBy(String groupCreatedBy) {
        this.groupCreatedBy = groupCreatedBy;
    }

    public String getIsLargeGrp() {
        return largeGrp;
    }

    public void setIsLargeGrp(String largeGrp) {
        this.largeGrp = largeGrp;
    }

	public KnXDMCorpOSMInfoRespDTO getOSMListDetails() {
		return OSMListDetails;
	}

    @JsonProperty(value = "OSMListDetails")
	public void setOSMListDetails(KnXDMCorpOSMInfoRespDTO oSMListDetails) {
		OSMListDetails = oSMListDetails;
	}

    public String getGroupUri() {
        return groupUri;
    }

    public String getMcxGrpInd() {
		return mcxGrpInd;
	}

	public void setMcxGrpInd(String mcxGrpInd) {
		if(mcxGrpInd!=null&&mcxGrpInd=="0") {
		   mcxGrpInd=null;
		}
		this.mcxGrpInd = mcxGrpInd;
	}

	public void setGroupUri(String groupUri) {
        this.groupUri = groupUri;
    }

    public String getAudioCutIn() {
        return audioCutIn;
    }

    public void setAudioCutIn(String audioCutIn) {
        this.audioCutIn = audioCutIn;
    }

    public String getGrpProfileId() {
        return grpProfileId;
    }

    public void setGrpProfileId(String grpProfileId) {
        this.grpProfileId = grpProfileId;
    }

    public String getGrpServiceType() {
        return grpServiceType;
    }

    public void setGrpServiceType(String grpServiceType) {
        this.grpServiceType = grpServiceType;
    }

    public String getGrpShared() { return grpShared; }

    public void setGrpShared(String grpShared) { this.grpShared = grpShared; }

    public List<KnJsonGrpSharedCorpInfo> getGrpSharedCopList() { return grpSharedCopList; }

    public void setGrpSharedCopList(List<KnJsonGrpSharedCorpInfo> grpSharedCopList) { this.grpSharedCopList = grpSharedCopList; }

    public String getGrpOwnerCorpId() {return grpOwnerCorpId; }

    public void setGrpOwnerCorpId(String grpOwnerCorpId) {this.grpOwnerCorpId = grpOwnerCorpId; }

    public String getGrpOwnerExtCorpId() {return grpOwnerExtCorpId; }

    public void setGrpOwnerExtCorpId(String grpOwnerExtCorpId) {this.grpOwnerExtCorpId = grpOwnerExtCorpId; }

    public List<String> getOwnerIdList() {
        return ownerIdList;
    }

    public void setOwnerIdList(List<String> ownerIdList) {
        this.ownerIdList = ownerIdList;
    }

    public String getUgwInterop() {
        return ugwInterop;
    }

    public void setUgwInterop(String ugwInterop) {
        this.ugwInterop = ugwInterop;
    }

    public String getRecordingFS() {
        return recordingFS;
    }

    @Override
    public void setRecordingFS(String recordingFS) {
        this.recordingFS = recordingFS;
    }

    public List<String> getSharedIdList() {
        return sharedIdList;
    }
    public void setSharedIdList(List<String> sharedIdList) {
        this.sharedIdList = sharedIdList;
    }

    public String getAuthorizedLargeTG() {return authorizedLargeTG;}

    @Override
    public void setAuthorizedLargeTG(String authorizedLargeTG) {
        this.authorizedLargeTG = authorizedLargeTG;
    }
    public String getVideoPermission() {
        return videoPermission;
    }

    public List<KnJsonSharedHierarchyInfo> getSharedHierarchyList() { return sharedHierarchyList; }
    public void setSharedHierarchyList(List<KnJsonSharedHierarchyInfo> sharedHierarchyList) { this.sharedHierarchyList = sharedHierarchyList; }

    public void setVideoPermission(String videoPermission) {
        this.videoPermission = videoPermission;
    }

    public String getOwnerAgencyName() {
        return ownerAgencyName;
    }

    public void setOwnerAgencyName(String ownerAgencyName) {
        this.ownerAgencyName = ownerAgencyName;
    }

    public String getOwnerOrganizationName() {
        return ownerOrganizationName;
    }

    public void setOwnerOrganizationName(String ownerOrganizationName) {
        this.ownerOrganizationName = ownerOrganizationName;
    }

    @Override
    public String toString() {
        return "KnJsonGroupDetailsResponse{" +
                "groupName='" + groupName + '\'' +
                ", groupType='" + groupType + '\'' +
                ", groupMembers=" + groupMembers +
                ", sublistList=" + sublistList +
                ", memberProperties=" + memberProperties +
                ", groupMemberCount='" + groupMemberCount + '\'' +
                ", overrideDND='" + overrideDND + '\'' +
                ", avatar='" + avatar + '\'' +
                ", hangTimeOut='" + hangTimeOut + '\'' +
                ", emergOverrideDND='" + emergOverrideDND + '\'' +
                ", emergHangTimeAddOn='" + emergHangTimeAddOn + '\'' +
                ", emergAutoFloorTimer='" + emergAutoFloorTimer + '\'' +
                ", isEmergGrp='" + isEmergGrp + '\'' +
                ", groupOwner='" + KnGDPRTemplate.mdn(groupOwner) + '\'' +
                ", groupCreatedBy='" + groupCreatedBy + '\'' +
                ", largeGrp='" + largeGrp + '\'' +
                ", OSMListDetails=" + OSMListDetails +
                ", groupUri='" + groupUri + '\'' +
                ", mcxGrpInd='" + mcxGrpInd + '\'' +
                ", audioCutIn='" + audioCutIn + '\'' +
                ", grpProfileId='" + grpProfileId + '\'' +
                ", grpServiceType='" + grpServiceType + '\'' +
                ", grpShared='" + grpShared + '\'' +
                ", grpSharedCopList=" + grpSharedCopList +
                ", grpOwnerCorpId='" + grpOwnerCorpId + '\'' +
                ", grpOwnerExtCorpId='" + grpOwnerExtCorpId + '\'' +
                ", ownerIdList='" + ownerIdList + '\'' +
                ", isPreConfiguredGroup='" + isPreConfiguredGroup + '\'' +
                ", ugwInterop='" + ugwInterop + '\'' +
                ", recordingFS='" + recordingFS + '\'' +
                ", sharedIdList='" + sharedIdList + '\'' +
                ", authorizedLargeTG='" + authorizedLargeTG + '\'' +
                ", videoPermission='" + videoPermission + '\'' +
                ", sharedHierarchyList=" + sharedHierarchyList + '\'' +
                ", ownerAgencyName='" + ownerAgencyName + '\'' +
                ", ownerOrganizationName='" + ownerOrganizationName + '\'' +
                '}';
    }
}
