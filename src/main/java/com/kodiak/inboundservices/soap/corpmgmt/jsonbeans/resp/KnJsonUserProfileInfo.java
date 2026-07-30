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

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnEmergencyConfig;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMdnPerm;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSubsEmergencyAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnUserProfileFS;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupListInfo;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Arrays;
import java.util.List;
import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonUserProfileInfo {

    private String profileName;
    private String contactListId;
    private Set<KnCorpGroupListInfo> groupListInfo;
    @JsonProperty(value ="emergencyAttributes", required = true)
    @Schema(description = "Emergency Attributes of a MDN", required = true)
    private KnJsonSubsEmergencyAttributes emergencyAttributes;
    @JsonProperty(value ="emergencyConfig", required = true)
    @Schema(description = "Emergency Attributes of a MDN", required = true)
    private KnEmergencyConfig emergencyConfig;
    private String userProfileId;
    private String userProfileIndex;
    private KnUserProfileFS userProfileFS;
    private Integer subscribersCnt;
    private String isDefaultProfile;
    @JsonProperty(value = "targetMdnPerms")
    @Schema(description = "Target MDNs with permissions")
    private KnJsonMdnPerm[] targetMdnPerms;
    @JsonProperty(value = "userProfileStatus")
    @Schema(description = "userProfileStatus 1- ACTIVE "+ "\n"+"2-DELETE IN PROGRESS")
    private Integer userProfileStatus;
    @JsonProperty(value = "tgscMode")
    @Schema(description = "tgscMode 1- Enabled "+ "\n"+"2-Disabled")
    private String tgscMode;
    private List<String> ownerIdList;
    private String sharingEnabled;
    private String ownerCorpId;



    public String getProfileName() {
        return profileName;
    }

    public void setProfileName(String profileName) {
        this.profileName = profileName;
    }

    public String getContactListId() {
        return contactListId;
    }

    public void setContactListId(String contactListId) {
        this.contactListId = contactListId;
    }

    public Set<KnCorpGroupListInfo> getGroupListInfo() {
        return groupListInfo;
    }

    public void setGroupListInfo(Set<KnCorpGroupListInfo> groupListInfo) {
        this.groupListInfo = groupListInfo;
    }

    public KnJsonSubsEmergencyAttributes getEmergencyAttributes() {
        return emergencyAttributes;
    }

    public void setEmergencyAttributes(KnJsonSubsEmergencyAttributes emergencyAttributes) {
        this.emergencyAttributes = emergencyAttributes;
    }

    public String getUserProfileId() {
        return userProfileId;
    }

    public void setUserProfileId(String userProfileId) {
        this.userProfileId = userProfileId;
    }

    public String getUserProfileIndex() {
        return userProfileIndex;
    }

    public void setUserProfileIndex(String userProfileIndex) {
        this.userProfileIndex = userProfileIndex;
    }

    public KnEmergencyConfig getEmergencyConfig() {
        return emergencyConfig;
    }

    public void setEmergencyConfig(KnEmergencyConfig emergencyConfig) {
        this.emergencyConfig = emergencyConfig;
    }

    public KnUserProfileFS getUserProfileFS() {
        return userProfileFS;
    }

    public void setUserProfileFS(KnUserProfileFS userProfileFS) {
        this.userProfileFS = userProfileFS;
    }

    public Integer getSubscribersCnt() {
        return subscribersCnt;
    }

    public void setSubscribersCnt(Integer subscribersCnt) {
        this.subscribersCnt = subscribersCnt;
    }

    public String getIsDefaultProfile() {
		return isDefaultProfile;
	}

	public void setIsDefaultProfile(String isDefaultProfile) {
		this.isDefaultProfile = isDefaultProfile;
	}

    public KnJsonMdnPerm[] getTargetMdnPerms() { return targetMdnPerms; }

    public void setTargetMdnPerms(KnJsonMdnPerm[] targetMdnPerms) { this.targetMdnPerms = targetMdnPerms; }

    public Integer getUserProfileStatus() { return userProfileStatus; }

    public void setUserProfileStatus(Integer userProfileStatus) { this.userProfileStatus = userProfileStatus; }

    public String getTgscMode() {  return tgscMode; }

    public void setTgscMode(String tgscMode) { this.tgscMode = tgscMode; }

    public List<String> getOwnerIdList() { return ownerIdList; }

    public void setOwnerIdList(List<String> ownerIdList) { this.ownerIdList = ownerIdList; }

    public String getSharingEnabled() { return sharingEnabled; }

    public void setSharingEnabled(String sharingEnabled) { this.sharingEnabled = sharingEnabled; }

    public String getOwnerCorpId() { return ownerCorpId; }

    public void setOwnerCorpId(String ownerCorpId) { this.ownerCorpId = ownerCorpId; }

    @Override
    public String toString() {
        return "KnJsonUserProfileInfo{" +
                "profileName='" + profileName + '\'' +
                ", contactListId='" + contactListId + '\'' +
                ", groupListInfo=" + groupListInfo +
                ", emergencyAttributes=" + emergencyAttributes +
                ", emergencyConfig=" + emergencyConfig +
                ", userProfileId='" + userProfileId + '\'' +
                ", userProfileIndex='" + userProfileIndex + '\'' +
                ", userProfileFS=" + userProfileFS +
                ", subscribersCnt=" + subscribersCnt +
                ", isDefaultProfile='" + isDefaultProfile + '\'' +
                ", targetMdnPerms=" + Arrays.toString(targetMdnPerms) +
                ", userProfileStatus=" + userProfileStatus +
                ", tgscMode=" + tgscMode +
                ", ownerIdList=" + ownerIdList +
                ", sharingEnabled=" + sharingEnabled +
                ", ownerCorpId=" + ownerCorpId +
                '}';
    }
}
