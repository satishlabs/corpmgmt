/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnGroupDetailsResponse.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 4, 2011      7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.common.commdto.response.KnXDMCorpOSMInfoRespDTO;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnContactInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnContactList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSublistList;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GroupDetailsResponse", propOrder = {"groupName", "groupType", "groupMembers", "sublistList",
        "memberProperties", "groupMemberCount", "overrideDND", "avatar", "hangTimeOut", "emergOverrideDND",
        "emergHangTimeAddOn", "emergAutoFloorTimer", "isEmergGrp", "groupOwner", "groupCreatedBy", "isLargeGrp",
        "OSMListDetails", "groupUri","mcxGrpInd","grpProfileId","audioCutIn","grpServiceType","videoPermission",
        "ownerAgencyName","ownerOrganizationName"})
public class KnGroupDetailsResponse extends KnStatusInfo {
    @XmlElement(name = "groupName", required = false)
    private String groupName;
    @XmlElement(name = "groupType", required = false)
    private String groupType;
    @XmlElement(name = "groupMembers", required = false)
    private KnContactInfoList groupMembers;
    @XmlElement(name = "sublistList", required = false)
    private KnSublistList sublistList;
    @XmlElement(name = "memberProperties", required = false)
    private KnContactList memberProperties;
    @XmlElement(name = "groupMemberCount", required = false)
    private String groupMemberCount;
    @XmlElement(name = "overrideDND", required = false)
    private String overrideDND;
    @XmlElement(name = "avatar", required = false)
    private String avatar;
    @XmlElement(name = "hangTimeOut", required = false)
    private String hangTimeOut;
    @XmlElement(name = "emergOverrideDND", required = false)
    private String emergOverrideDND;
    @XmlElement(name = "emergHangTimeAddOn", required = false)
    private String emergHangTimeAddOn;
    @XmlElement(name = "emergAutoFloorTimer", required = false)
    private String emergAutoFloorTimer;
    @XmlElement(name = "isEmergGrp", required = false)
    private String isEmergGrp;
    @XmlElement(name = "groupOwner", required = false)
    private String groupOwner;
    @XmlElement(name = "groupCreatedBy", required = false)
    private String groupCreatedBy;
    @XmlElement(name = "isLargeGrp", required = false)
    private String isLargeGrp;
    @XmlElement(name = "OSMListDetails", required = false)
    private KnXDMCorpOSMInfoRespDTO OSMListDetails;
    @XmlElement(name = "groupUri", required = false)
    private String groupUri;
    @XmlElement(name = "mcxGrpInd", required = false)
    private String mcxGrpInd;
    @XmlElement(name = "grpProfileId", required = false)
    private String grpProfileId;
    @XmlElement(name = "audioCutIn", required = false)
    private String audioCutIn;
    @XmlElement(name = "grpServiceType", required = false)
    private String grpServiceType;
    @XmlElement(name = "videoPermission", required = false)
    private String videoPermission;
    @XmlElement(name = "ownerAgencyName", required = false)
    private String ownerAgencyName;
    @XmlElement(name = "ownerOrganizationName", required = false)
    private String ownerOrganizationName;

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

    public KnContactInfoList getGroupMembers() {
        return groupMembers;
    }

    public void setGroupMembers(KnContactInfoList groupMembers) {
        this.groupMembers = groupMembers;
    }

    public KnSublistList getSublistList() {
        return sublistList;
    }

    public void setSublistList(KnSublistList sublistList) {
        this.sublistList = sublistList;
    }

    public KnContactList getMemberProperties() {
        return memberProperties;
    }

    public void setMemberProperties(KnContactList memberProperties) {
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
        return isLargeGrp;
    }

    public void setIsLargeGrp(String isLargeGrp) {
        this.isLargeGrp = isLargeGrp;
    }

	public KnXDMCorpOSMInfoRespDTO getOSMListDetails() {
		return OSMListDetails;
	}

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

    public String getVideoPermission() {
        return videoPermission;
    }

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
        return "KnGroupDetailsResponse{" +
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
                ", isLargeGrp='" + isLargeGrp + '\'' +
                ", OSMListDetails=" + OSMListDetails +
                ", groupUri='" + groupUri + '\'' +
                ", grpProfileId='" + grpProfileId + '\'' +
                ", audioCutIn='" + audioCutIn + '\'' +
                ", grpServiceType='" + grpServiceType + '\'' +
                ", ownerAgencyName='" + ownerAgencyName + '\'' +
                ", ownerOrganizationName='" + ownerOrganizationName + '\'' +
                '}';
    }
}
