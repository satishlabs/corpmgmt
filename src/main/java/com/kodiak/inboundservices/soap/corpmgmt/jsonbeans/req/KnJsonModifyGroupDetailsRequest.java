/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonModifyGroupDetailsRequest.java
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

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSharedHierarchyInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonModifyGroupDetailsRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "groupId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "groupId of the group", required = true)
    private String groupId;

    @JsonProperty(value = "newGroupName")
    @Schema(description = "New group name for the Corporate group")
    private String newGroupName;

    @JsonProperty(value = "addedGroupMembers")
    @Schema(description = "ContactList for details. Placeholder for individual Group member list")
    private final KnJsonContactList addedGroupMembers;

    @JsonProperty(value = "removedMemberMdns")
    @Schema(description = "List of member mdns to be removed")
    private final KnJsonStringArray removedMemberMdns;

    @JsonProperty(value = "modifiedMembers")
    @Schema(description = "This placeholder is for assigning and modifying Supervisory role of " +
            "existing Group members as well as new members via Sublists")
    private final KnJsonContactList modifiedMembers;

    @JsonProperty(value = "addedSublistIds")
    @Schema(description = "List of Sublist Ids to be added")
    private final KnJsonStringArray addedSublistIds;

    @JsonProperty(value = "removedSublistIds")
    @Schema(description = "List of Sublist Ids to be removed")
    private final KnJsonStringArray removedSublistIds;

    @JsonProperty(value = "contactPairing", defaultValue = "false")
    @Schema(description = "Format: Boolean; \n" +
            "The flag indicating whether dispatcher and the members get each other as contacts " +
            "if Group type changes from Standard to Dispatch or new members gets added." +
            "The reverse in case of removed members or Group type changes from Dispatch to Standard")
    private String contactPairing;

    @JsonProperty(value = "overrideDND", defaultValue = "1")
    @Schema(description = "Format: Numeric; \n" +
            "The flag indicating whether to override DND presence state. This is applicable " +
            "if group type is Broadcast group (3). Allowed values are 0 and 1")
    private String overrideDND;

    @JsonProperty(value = "avatar")
    @Schema(description = "Format: Numeric; \n" +
            "The flag indicating the avatar id of the group\n" +
            "Allowed values are 0 to 9999\n")
    private String avatar;
    @JsonProperty(value = "videoPermission")
    @Schema(description = "\"Format: Numeric; \n" +
            "\n" +
            "Below are enum values for associated video permission:\n" +
            "\n" +
            "Video Call permission.\n" +
            "0  – Allow \n" +
            "1  - Don’t allow.\n" +
            "\n" +
            "Note: This is applicable for group.If this tag is not passed then default <0> will be applied\n")
    private String  videoPermission;


    @JsonProperty(value ="hangTimeOut")
    @Schema(description = "Format: Numeric; \n" +
            "Hang Timer:- \n" +
            "Allowed Range: 1 - 180")
    private String hangTimeOut;

    @JsonProperty(value ="emergOverrideDND")
    @Schema(description = "Format: Numeric; \n" +
            "Emergency DND Override Flag:- \n" +
            "Allowed Values: 0 - disabled, 1 - enabled")
    private String emergOverrideDND;

    @JsonProperty(value ="emergHangTimeAddOn")
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Hang Timer Add-On:- \n" +
            "Allowed Range: 1 - 999")
    private String emergHangTimeAddOn;

    @JsonProperty(value ="emergAutoFloorTimer")
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Auto Floor Timer:- \n" +
            "Allowed Range: 5 - 30")
    private String emergAutoFloorTimer;

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "OSMListId")
    @Schema(description = "OSM list id")
    private String OSMListId;

    @JsonProperty(value = "grpShared", required = false)
    @Schema(description = "Format: Numeric; \n" + "created groups with this profile are shared with other corporate or not", required = false)
    private String grpShared;

    @JsonProperty(value = "grpSharedCorpList", required = false)
    @Schema(description = "Format: Complex Type; \n" + "shared corporate information", required = false)
    private final List<KnJsonGrpSharedCorpInfo> grpSharedCopList;

    @JsonProperty(value = "addedGroupShareList", required = false)
    @Schema(description = "Format: Complex Type; \n" +
            "Explicit list of corp sharing entries to add — avoids full-list delta computation", required = false)
    private final List<KnJsonGrpSharedCorpInfo> addedGroupShareList;

    @JsonProperty(value = "removedGroupShareList", required = false)
    @Schema(description = "Format: Complex Type; \n" +
            "Explicit list of corp sharing entries to remove — avoids full-list delta computation", required = false)
    private final List<KnJsonGrpSharedCorpInfo> removedGroupShareList;

    @JsonProperty(value = "addedOwnerIdList", required = false)
    @Schema(description = "Format: List of Strings; \n" + "added owner Id List information", required = false)
    private List<String> addedOwnerIdList;

    @JsonProperty(value = "removedOwnerIdList", required = false)
    @Schema(description = "Format: List of Strings; \n" + "removed owner Id List information", required = false)
    private List<String> removedOwnerIdList;

    @JsonProperty(value = "isPreConfiguredGroup", required = false)
    @Schema(description = "Format: Numeric; \n" + "isPreConfiguredGroup information", required = false)
    private String isPreConfiguredGroup;

    @JsonProperty(value = "ugwInterop", required = false)
    @Schema(description = "Format: String; \n" + "ugwInterop information", required = false)
    private String ugwInterop;

    @JsonProperty(value = "recordingFS", required = false)
    @Schema(description = "Format: String; \n" + "recordingFS information", required = false)
    private String recordingFS;
    @JsonProperty(value = "authorizedLargeTG", required = false)
    @Schema(description = "Format: String; \n" + "authorizedLargeTG information", required = false)
    private String authorizedLargeTG;

    @JsonProperty(value = "sharedHierarchyList", required = false)
    @Schema(description = "Format: Complex Type; \n" + "Hierarchy-scoped sharing entries — Phase 6", required = false)
    private List<KnJsonSharedHierarchyInfo> sharedHierarchyList;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like corpId, inContextIdInfo, groupId, newGroupName, addedGroupMembers,
     * removedMemberMdns, modifiedMembers, addedSublistIds, removedSublistIds,
     * contactPairing, overrideDND, avatar, hangTimeOut, emergOverrideDND,
     * emergHangTimeAddOn, emergAutoFloorTimer, authInfo, transactionInfo,
     * OSMListId, grpShared, grpSharedCopList, addedOwnerIdList,
     * removedOwnerIdList, isPreConfiguredGroup, ugwInterop and recordingFS
     * are set using their respective setters.
     */
    public KnJsonModifyGroupDetailsRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.addedGroupMembers = null;
        this.removedMemberMdns = null;
        this.modifiedMembers = null;
        this.addedSublistIds = null;
        this.removedSublistIds = null;
        this.authInfo = null;
        this.transactionInfo = null;
        this.grpSharedCopList = null;
        this.addedGroupShareList = null;
        this.removedGroupShareList = null;
    }

    /**
     * Constructor used specifically for securely deserializing the {@code inContextIdInfo} field.
     *
     * <p>By setting {@code inContextIdInfo} via constructor injection instead of a setter,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param inContextIdInfo the in-context ID information to be injected during deserialization
     */
    @JsonCreator
    public KnJsonModifyGroupDetailsRequest(
            @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
            @JsonProperty(value = "grpSharedCorpList") List<KnJsonGrpSharedCorpInfo> grpSharedCopList,
            @JsonProperty(value = "addedGroupMembers") KnJsonContactList addedGroupMembers,
            @JsonProperty(value = "removedMemberMdns") KnJsonStringArray removedMemberMdns,
            @JsonProperty(value = "modifiedMembers") KnJsonContactList modifiedMembers,
            @JsonProperty(value = "addedSublistIds") KnJsonStringArray addedSublistIds,
            @JsonProperty(value = "removedSublistIds") KnJsonStringArray removedSublistIds,
            @JsonProperty(value = "addedGroupShareList") List<KnJsonGrpSharedCorpInfo> addedGroupShareList,
            @JsonProperty(value = "removedGroupShareList") List<KnJsonGrpSharedCorpInfo> removedGroupShareList) {
        this.inContextIdInfo = inContextIdInfo;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.grpSharedCopList = grpSharedCopList;
        this.addedGroupMembers = addedGroupMembers;
        this.removedMemberMdns = removedMemberMdns;
        this.modifiedMembers = modifiedMembers;
        this.addedSublistIds = addedSublistIds;
        this.removedSublistIds = removedSublistIds;
        this.addedGroupShareList = addedGroupShareList;
        this.removedGroupShareList = removedGroupShareList;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getNewGroupName() {
        return newGroupName;
    }

    public void setNewGroupName(String newGroupName) {
        this.newGroupName = newGroupName;
    }

    public KnJsonContactList getAddedGroupMembers() {
        return addedGroupMembers;
    }

    public KnJsonStringArray getRemovedMemberMdns() {
        return removedMemberMdns;
    }

    public KnJsonContactList getModifiedMembers() {
        return modifiedMembers;
    }

    public KnJsonStringArray getAddedSublistIds() {
        return addedSublistIds;
    }

    public KnJsonStringArray getRemovedSublistIds() {
        return removedSublistIds;
    }

    public String getContactPairing() {
        return contactPairing;
    }

    public void setContactPairing(String contactPairing) {
        this.contactPairing = contactPairing;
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
    public String getVideoPermission() {
        return videoPermission;
    }

    public void setVideoPermission(String videoPermission) {
        this.videoPermission = videoPermission;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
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

	public String getOSMListId() {
		return OSMListId;
	}
    @JsonProperty(value = "OSMListId")
	public void setOSMListId(String oSMListId) {
		OSMListId = oSMListId;
	}

    public String getGrpShared() {  return grpShared;  }

    public void setGrpShared(String grpShared) { this.grpShared = grpShared; }

    public List<KnJsonGrpSharedCorpInfo> getGrpSharedCopList() { return grpSharedCopList; }

    public List<String> getAddedOwnerIdList() { return addedOwnerIdList; }

    public void setAddedOwnerIdList(List<String> addedOwnerIdList) { this.addedOwnerIdList = addedOwnerIdList; }

    public List<String> getRemovedOwnerIdList() { return removedOwnerIdList;  }

    public void setRemovedOwnerIdList(List<String> removedOwnerIdList) { this.removedOwnerIdList = removedOwnerIdList; }

    public String getIsPreConfiguredGroup() { return isPreConfiguredGroup; }

    public void setIsPreConfiguredGroup(String isPreConfiguredGroup) { this.isPreConfiguredGroup = isPreConfiguredGroup; }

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
    public String getAuthorizedLargeTG() { return authorizedLargeTG; }

    public void setAuthorizedLargeTG(String authorizedLargeTG) {this.authorizedLargeTG = authorizedLargeTG; }

    public List<KnJsonSharedHierarchyInfo> getSharedHierarchyList() { return sharedHierarchyList; }
    public void setSharedHierarchyList(List<KnJsonSharedHierarchyInfo> sharedHierarchyList) { this.sharedHierarchyList = sharedHierarchyList; }

    public List<KnJsonGrpSharedCorpInfo> getAddedGroupShareList() { return addedGroupShareList; }

    public List<KnJsonGrpSharedCorpInfo> getRemovedGroupShareList() { return removedGroupShareList; }

    @Override
    public String toString() {
        return "KnJsonModifyGroupDetailsRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", groupId='" + groupId + '\'' +
                ", newGroupName='" + newGroupName + '\'' +
                ", addedGroupMembers=" + addedGroupMembers +
                ", removedMemberMdns=" + removedMemberMdns +
                ", modifiedMembers=" + modifiedMembers +
                ", addedSublistIds=" + addedSublistIds +
                ", removedSublistIds=" + removedSublistIds +
                ", contactPairing='" + contactPairing + '\'' +
                ", overrideDND='" + overrideDND + '\'' +
                ", avatar='" + avatar + '\'' +
                ", hangTimeOut='" + hangTimeOut + '\'' +
                ", emergOverrideDND='" + emergOverrideDND + '\'' +
                ", emergHangTimeAddOn='" + emergHangTimeAddOn + '\'' +
                ", emergAutoFloorTimer='" + emergAutoFloorTimer + '\'' +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", OSMListId='" + OSMListId + '\'' +
                ", grpShared='" + grpShared + '\'' +
                ", grpSharedCopList=" + grpSharedCopList +
                ", addedGroupShareList=" + addedGroupShareList +
                ", removedGroupShareList=" + removedGroupShareList +
                ", addedOwnerIdList=" + addedOwnerIdList +
                ", removedOwnerIdList=" + removedOwnerIdList +
                ", isPreConfiguredGroup='" + isPreConfiguredGroup + '\'' +
                ", ugwInterop='" + ugwInterop + '\'' +
                ", recordingFS='" + recordingFS + '\'' +
                ", authorizedLargeTG='" + authorizedLargeTG + '\'' +
                ", videoPermission='" + videoPermission + '\'' +
                '}';
    }
}
