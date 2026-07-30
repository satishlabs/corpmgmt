/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonCreateGroupRequest.java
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
public class KnJsonCreateGroupRequest {
    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "CorpId of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextId. e.g. BAN in context or FAN in context")
    private final KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value ="groupName", required = true)
    @Schema(description = "Name of the Corporate group being created", required = true)
    private String groupName;
    @JsonProperty(value ="groupType")
    @Schema(description = "The type of the Group. \n" +
            "1 – Standard Group\n" +
            "2 – Dispatch Group\n" +
            "3 – Broadcast Group\n" +
            "Default is 1 (Standard Group)\n")
    private String groupType;
    @JsonProperty(value ="groupMembers")
    @Schema(description = "Group Member details")
    private final KnJsonContactList groupMembers;
    @JsonProperty(value ="sublistMemberProperties")
    @Schema(description = "Sublist Members details")
    private final KnJsonContactList sublistMemberProperties;
    @JsonProperty(value ="sublistIds")
    @Schema(description = "The list of Sublist Ids")
    private final KnJsonStringArray sublistIds;
    @JsonProperty(value ="contactPairing")
    @Schema(description = "Format: Boolean; \n" +
            "The flag indicating whether dispatcher and members get each other as contacts. " +
            "This is applicable if Group type is Dispatch Group (2)")
    private String contactPairing;
    @JsonProperty(value ="overrideDND")
    @Schema(description = "Format: Numeric; \n" +
            "The flag indicating whether to override DND presence state. " +
            "This is applicable if group type is Broadcast group (3)\n" +
            "Allowed values are 0 and 1\n")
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
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;
    @JsonProperty(value = "OSMListId")
    @Schema(description = "OSM list id")
    private String OSMListId;
    @JsonProperty(value = "mcxGrpInd")
    @Schema(description = "Indicator to mark a group as MCX Group.\n" +
            "0 – Non-MCX Group\n" +
            "1 - MCX Group")
    private String mcxGrpInd;
    @JsonProperty(value = "grpShared", required = false)
    @Schema(description = "Format: Numeric; \n" + "created groups with this profile are shared with other corporate or not", required = false)
    private String grpShared;

    @JsonProperty(value = "grpSharedCorpList", required = false)
    @Schema(description = "Format: Complex Type; \n" + "shared corporate information", required = false)
    private final List<KnJsonGrpSharedCorpInfo> grpSharedCopList;

    @JsonProperty(value = "ownerIdList", required = false)
    @Schema(description = "Format: List of Strings; \n" + "owner Id information", required = false)
    private List<String> ownerIdList;

    @JsonProperty(value = "isPreConfiguredGroup", required = false)
    @Schema(description = "Format: Numeric; \n" + "isPreConfiguredGroup information", required = false)
    private String isPreConfiguredGroup;

    @JsonProperty(value = "ugwInterop", required = false)
    @Schema(description = "Format: String; \n" + "ugwInterop information", required = false)
    private String ugwInterop;
    @JsonProperty(value = "authorizedLargeTG", required = false)
    @Schema(description = "Format: String; \n" + "authorizedLargeTG information", required = false)
    private String authorizedLargeTG;

    @JsonProperty(value = "sharedHierarchyList", required = false)
    @Schema(description = "Format: Complex Type; \n" + "Hierarchy-scoped sharing entries — Phase 6", required = false)
    private List<KnJsonSharedHierarchyInfo> sharedHierarchyList;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like corpId, inContextIdInfo, groupName, groupType, groupMembers,
     * sublistMemberProperties, sublistIds, contactPairing, overrideDND, avatar,
     * hangTimeOut, emergOverrideDND, emergHangTimeAddOn, emergAutoFloorTimer,
     * authInfo, and transactionInfo are set using their respective setters.
     */
    public KnJsonCreateGroupRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.groupMembers = null;
        this.sublistMemberProperties = null;
        this.sublistIds = null;
        this.authInfo = null;
        this.transactionInfo = null;
        this.grpSharedCopList = null;
    }

    /**
     * Constructor used specifically for securely deserializing the specified fields.
     *
     * <p>By setting fields via constructor injection instead of setters,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param grpSharedCopList       shared corporate information
     * @param transactionInfo        transaction info for API
     * @param authInfo               authorization header
     * @param sublistIds             list of sublist IDs
     * @param sublistMemberProperties sublist member details
     * @param groupMembers           group member details
     * @param inContextIdInfo        in-context ID information
     */
    @JsonCreator
    public KnJsonCreateGroupRequest(
            @JsonProperty(value = "grpSharedCorpList", required = false) List<KnJsonGrpSharedCorpInfo> grpSharedCopList,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "sublistIds") KnJsonStringArray sublistIds,
            @JsonProperty(value = "sublistMemberProperties") KnJsonContactList sublistMemberProperties,
            @JsonProperty(value = "groupMembers") KnJsonContactList groupMembers,
            @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo) {
        this.grpSharedCopList = grpSharedCopList;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.sublistIds = sublistIds;
        this.sublistMemberProperties = sublistMemberProperties;
        this.groupMembers = groupMembers;
        this.inContextIdInfo = inContextIdInfo;
    }
    public String getVideoPermission() { return videoPermission; }

    public void setVideoPermission(String videoPermission) { this.videoPermission = videoPermission; }

    public String getMcxGrpInd() {
		return mcxGrpInd;
	}

	public void setMcxGrpInd(String mcxGrpInd) {
		this.mcxGrpInd = mcxGrpInd;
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

    public KnJsonContactList getGroupMembers() {
        return groupMembers;
    }

    public KnJsonContactList getSublistMemberProperties() {
        return sublistMemberProperties;
    }

    public KnJsonStringArray getSublistIds() {
        return sublistIds;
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

    public String getGrpShared() { return grpShared; }

    public void setGrpShared(String grpShared) { this.grpShared = grpShared; }

    public List<KnJsonGrpSharedCorpInfo> getGrpSharedCopList() { return grpSharedCopList; }

    public List<String> getOwnerIdList() {
        return ownerIdList;
    }

    public void setOwnerIdList(List<String> ownerIdList) {
        this.ownerIdList = ownerIdList;
    }

    public String getIsPreConfiguredGroup() { return isPreConfiguredGroup; }

    public void setIsPreConfiguredGroup(String isPreConfiguredGroup) { this.isPreConfiguredGroup = isPreConfiguredGroup; }

    public String getUgwInterop() { return ugwInterop; }

    public void setUgwInterop(String ugwInterop) { this.ugwInterop = ugwInterop; }

    public String getAuthorizedLargeTG() { return authorizedLargeTG; }

    public void setAuthorizedLargeTG(String authorizedLargeTG) {this.authorizedLargeTG = authorizedLargeTG; }

    public List<KnJsonSharedHierarchyInfo> getSharedHierarchyList() { return sharedHierarchyList; }
    public void setSharedHierarchyList(List<KnJsonSharedHierarchyInfo> sharedHierarchyList) { this.sharedHierarchyList = sharedHierarchyList; }

    @Override
    public String toString() {
        return "KnJsonCreateGroupRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", groupName='" + groupName + '\'' +
                ", groupType='" + groupType + '\'' +
                ", groupMembers=" + groupMembers +
                ", sublistMemberProperties=" + sublistMemberProperties +
                ", sublistIds=" + sublistIds +
                ", contactPairing='" + contactPairing + '\'' +
                ", overrideDND='" + overrideDND + '\'' +
                ", avatar='" + avatar + '\'' +
                ", hangTimeOut='" + hangTimeOut + '\'' +
                ", emergOverrideDND='" + emergOverrideDND + '\'' +
                ", emergHangTimeAddOn='" + emergHangTimeAddOn + '\'' +
                ", emergAutoFloorTimer='" + emergAutoFloorTimer + '\'' +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", OSMListId=" + OSMListId +
                ", mcxGrpInd=" + mcxGrpInd +
                ", grpShared=" + grpShared +
                ", grpSharedCopList=" + grpSharedCopList +
                ", ownerIdList =" + ownerIdList +
                ", isPreConfiguredGroup =" + isPreConfiguredGroup +
                ", ugwInterop =" + ugwInterop +
                ", authorizedLargeTG =" + authorizedLargeTG +
                ", videoPermission =" + videoPermission +
                '}';
    }
}
