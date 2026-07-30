/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Arrays;
import java.util.Set;

public class KnUserProfileInfo {
    private String profileName;
    private String contactListId;
    private Set<KnCorpGroupListInfo> groupListInfo;
    private KnUserProfileFS userProfileFS;
    @JsonProperty(value ="emergencyConfig", required = true)
    @Schema(description = "Emergency Attributes of a MDN", required = true)
    private KnEmergencyConfig emergencyConfig;
    private String userProfileId;
    private String userProfileIndex;
    private Integer subscribersCnt;
    private String isDefaultProfile;
    @JsonProperty(value = "targetMdnPerms")
    @Schema(description = "Target MDNs with permissions")
    private KnJsonMdnPerm[] targetMdnPerms;
    @JsonProperty(value = "userProfileStatus")
    @Schema(description = "userProfileStatus 1- ACTIVE "+ "\n"+"2-DELETE IN PROGRESS")
    private Integer userProfileStatus;
    @JsonProperty(value = "tgscMode")
    @Schema(description = "tgscMode mode 0- NOT ENABLED "+ "\n"+"1-ENABLED")
    private String tgscMode;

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

    public KnUserProfileFS getUserProfileFS() {
        return userProfileFS;
    }

    public void setUserProfileFS(KnUserProfileFS userProfileFS) {
        this.userProfileFS = userProfileFS;
    }

    public KnEmergencyConfig getEmergencyConfig() {
        return emergencyConfig;
    }

    public void setEmergencyConfig(KnEmergencyConfig emergencyConfig) {
        this.emergencyConfig = emergencyConfig;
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

    public KnJsonMdnPerm[] getTargetMdnPerms() {
        return targetMdnPerms;
    }

    public void setTargetMdnPerms(KnJsonMdnPerm[] targetMdnPerms) {
        if (targetMdnPerms != null) {
            this.targetMdnPerms = Arrays.copyOf(targetMdnPerms, targetMdnPerms.length);
        }
    }

    public Integer getUserProfileStatus() { return userProfileStatus; }

    public void setUserProfileStatus(Integer userProfileStatus) { this.userProfileStatus = userProfileStatus; }

    public String getTgscMode() {  return tgscMode;  }

    public void setTgscMode(String tgscMode) {  this.tgscMode = tgscMode;  }

    @Override
    public String toString() {
        return "KnUserProfileInfo{" +
                "profileName='" + profileName + '\'' +
                ", contactListId='" + contactListId + '\'' +
                ", groupListInfo=" + groupListInfo +
                ", userProfileFS=" + userProfileFS +
                ", emergencyConfig=" + emergencyConfig +
                ", userProfileId='" + userProfileId + '\'' +
                ", userProfileIndex='" + userProfileIndex + '\'' +
                ", subscribersCnt=" + subscribersCnt +
                ", isDefaultProfile='" + isDefaultProfile + '\'' +
                ", targetMdnPerms=" + Arrays.toString(targetMdnPerms) +
                ", userProfileStatus=" + userProfileStatus +
                ", tgscMode=" + tgscMode +
                '}';
    }
}
