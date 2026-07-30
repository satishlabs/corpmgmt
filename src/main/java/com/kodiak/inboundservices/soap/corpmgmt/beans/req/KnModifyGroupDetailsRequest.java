/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnModifyGroupDetailsRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 20, 2011      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnContactList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ModifyGroupDetailsRequest", propOrder = {"corpId", "inContextIdInfo", "groupId", "newGroupName",
        "addedGroupMembers", "removedMemberMdns", "modifiedMembers", "addedSublistIds", "removedSublistIds",
        "contactPairing", "overrideDND","avatar","videoPermission", "hangTimeOut", "emergOverrideDND", "emergHangTimeAddOn", "emergAutoFloorTimer","OSMListId"})
public class KnModifyGroupDetailsRequest {
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "inContextIdList", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "groupId", required = true, namespace = "")
    private String groupId;
    @XmlElement(name = "newGroupName", required = false, namespace = "")
    private String newGroupName;
    @XmlElement(name = "addedGroupMembers", required = false, namespace = "")
    private KnContactList addedGroupMembers;
    @XmlElement(name = "removedMemberMdns", required = false, namespace = "")
    private KnStringArray removedMemberMdns;
    @XmlElement(name = "modifiedMembers", required = false, namespace = "")
    private KnContactList modifiedMembers;
    @XmlElement(name = "addedSublistIds", required = false, namespace = "")
    private KnStringArray addedSublistIds;
    @XmlElement(name = "removedSublistIds", required = false, namespace = "")
    private KnStringArray removedSublistIds;
    @XmlElement(name = "contactPairing", required = false, namespace = "")
    private String contactPairing;
    @XmlElement(name = "overrideDND", required = false, namespace = "")
    private String overrideDND;
    @XmlElement(name = "avatar", required = false, namespace = "")
    private String avatar;
    @XmlElement(name = "videoPermission", required = false, namespace = "")
    private String videoPermission;
    @XmlElement(name = "hangTimeOut", required = false, namespace = "")
    private String hangTimeOut;
    @XmlElement(name = "emergOverrideDND", required = false, namespace = "")
    private String emergOverrideDND;
    @XmlElement(name = "emergHangTimeAddOn", required = false, namespace = "")
    private String emergHangTimeAddOn;
    @XmlElement(name = "emergAutoFloorTimer", required = false, namespace = "")
    private String emergAutoFloorTimer;
    @XmlElement(name = "OSMListId", required = false, namespace = "")
    private String OSMListId;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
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

    public KnContactList getAddedGroupMembers() {
        return addedGroupMembers;
    }

    public void setAddedGroupMembers(KnContactList addedGroupMembers) {
        this.addedGroupMembers = addedGroupMembers;
    }

    public KnStringArray getRemovedMemberMdns() {
        return removedMemberMdns;
    }

    public void setRemovedMemberMdns(KnStringArray removedMemberMdns) {
        this.removedMemberMdns = removedMemberMdns;
    }

    public KnContactList getModifiedMembers() {
        return modifiedMembers;
    }

    public void setModifiedMembers(KnContactList modifiedMembers) {
        this.modifiedMembers = modifiedMembers;
    }

    public KnStringArray getAddedSublistIds() {
        return addedSublistIds;
    }

    public void setAddedSublistIds(KnStringArray addedSublistIds) {
        this.addedSublistIds = addedSublistIds;
    }

    public KnStringArray getRemovedSublistIds() {
        return removedSublistIds;
    }

    public void setRemovedSublistIds(KnStringArray removedSublistIds) {
        this.removedSublistIds = removedSublistIds;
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

    public String getHangTimeOut() {
        return hangTimeOut;
    }
    public String getVideoPermission() {
        return videoPermission;
    }

    public void setVideoPermission(String videoPermission) {
        this.videoPermission = videoPermission;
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

	public void setOSMListId(String oSMListId) {
		OSMListId = oSMListId;
	}
    
    
}
