/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnEmergencyConfig;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMdnPerm;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnUserProfileFS;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Arrays;
import java.util.Set;

public class KnModifyUserProfileInfo {

    private String profileName;
    private String contactListId;
    @JsonProperty(value ="addGroupListInfo")
    @Schema(description = "Group ids to be added")
    private Set<KnCorpGroupListInfo> addGroupListInfo;
    @JsonProperty(value ="modifyGroupListInfo")
    @Schema(description = "Group ids to be modified")
    private Set<KnCorpGroupListInfo> modifyGroupListInfo;
    @JsonProperty(value ="removeGroupListInfo")
    @Schema(description = "Group ids to be removed")
    private KnGroupIdArray removeGroupListInfo;
    @JsonProperty(value ="userProfileFS")
    @Schema(description = "User profile feature set")
    private KnUserProfileFS userProfileFS;
    @JsonProperty(value ="emergencyConfig")
    @Schema(description = "Emergency Attributes of a MDN")
    private KnEmergencyConfig emergencyConfig;
    @JsonProperty(value = "addTargetMdnPerms")
    @Schema(description = "Add target MDNs with permissions")
    private KnJsonMdnPerm[] addTargetMdnPerms;
    @JsonProperty(value = "modifyTargetMdnPerms")
    @Schema(description = "Modify target MDNs with permissions")
    private KnJsonMdnPerm[] modifyTargetMdnPerms;
    @JsonProperty(value = "removeTargetMdnPerms")
    @Schema(description = "Remove target MDNs with permissions")
    private KnJsonMdnPerm[] removeTargetMdnPerms;
    @JsonProperty(value = "tgscMode")
    @Schema(description = "tgscMode 1- Enabled "+ "\n"+"2-Disabled")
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

    public Set<KnCorpGroupListInfo> getAddGroupListInfo() {
        return addGroupListInfo;
    }

    public void setAddGroupListInfo(Set<KnCorpGroupListInfo> addGroupListInfo) {
        this.addGroupListInfo = addGroupListInfo;
    }

    public Set<KnCorpGroupListInfo> getModifyGroupListInfo() {
        return modifyGroupListInfo;
    }

    public void setModifyGroupListInfo(Set<KnCorpGroupListInfo> modifyGroupListInfo) {
        this.modifyGroupListInfo = modifyGroupListInfo;
    }

    public KnGroupIdArray getRemoveGroupListInfo() {
        return removeGroupListInfo;
    }

    public void setRemoveGroupListInfo(KnGroupIdArray removeGroupListInfo) {
        this.removeGroupListInfo = removeGroupListInfo;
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

    public KnJsonMdnPerm[] getAddTargetMdnPerms() {
        return addTargetMdnPerms;
    }

    public void setAddTargetMdnPerms(KnJsonMdnPerm[] addTargetMdnPerms) {
        this.addTargetMdnPerms = addTargetMdnPerms;
    }

    public KnJsonMdnPerm[] getModifyTargetMdnPerms() {
        return modifyTargetMdnPerms;
    }

    public void setModifyTargetMdnPerms(KnJsonMdnPerm[] modifyTargetMdnPerms) {
        this.modifyTargetMdnPerms = modifyTargetMdnPerms;
    }

    public KnJsonMdnPerm[] getRemoveTargetMdnPerms() {
        return removeTargetMdnPerms;
    }

    public void setRemoveTargetMdnPerms(KnJsonMdnPerm[] removeTargetMdnPerms) {
        this.removeTargetMdnPerms = removeTargetMdnPerms;
    }

    public String getTgscMode() {  return tgscMode;  }

    public void setTgscMode(String tgscMode) {   this.tgscMode = tgscMode;  }

    @Override
    public String toString() {
        return "KnModifyUserProfileInfo{" +
                "profileName='" + profileName + '\'' +
                ", contactListId='" + contactListId + '\'' +
                ", addGroupListInfo=" + addGroupListInfo +
                ", modifyGroupListInfo=" + modifyGroupListInfo +
                ", removeGroupListInfo=" + removeGroupListInfo +
                ", userProfileFS=" + userProfileFS +
                ", emergencyConfig=" + emergencyConfig +
                ", addTargetMdnPerms=" + Arrays.toString(addTargetMdnPerms) +
                ", modifyTargetMdnPerms=" + Arrays.toString(modifyTargetMdnPerms) +
                ", removeTargetMdnPerms=" + Arrays.toString(removeTargetMdnPerms) +
                ", tgscMode=" + tgscMode +
                '}';
    }
}

