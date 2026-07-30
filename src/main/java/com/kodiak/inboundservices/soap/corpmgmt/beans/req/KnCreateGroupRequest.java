/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCreateGroupRequest.java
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
@XmlType(name = "CreateGroupRequest", propOrder = {"corpId", "inContextIdInfo", "groupName", "groupType", "groupMembers",
        "sublistMemberProperties", "sublistIds", "contactPairing", "overrideDND", "avatar", "hangTimeOut", "emergOverrideDND",
        "emergHangTimeAddOn", "emergAutoFloorTimer","OSMListId","mcxGrpInd"})
public class KnCreateGroupRequest {
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "groupName", required = true, namespace = "")
    private String groupName;
    @XmlElement(name = "groupType", required = false, namespace = "")
    private String groupType;
    @XmlElement(name = "groupMembers", required = false, namespace = "")
    private KnContactList groupMembers;
    @XmlElement(name = "sublistMemberProperties", required = false, namespace = "")
    private KnContactList sublistMemberProperties;
    @XmlElement(name = "sublistIds", required = false, namespace = "")
    private KnStringArray sublistIds;
    @XmlElement(name = "contactPairing", required = false, namespace = "")
    private String contactPairing;
    @XmlElement(name = "overrideDND", required = false, namespace = "")
    private String overrideDND;
    @XmlElement(name = "avatar", required = false, namespace = "")
    private String avatar;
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
    @XmlElement(name = "mcxGrpInd", required = false, namespace = "")
    private String mcxGrpInd;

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

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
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

    public KnContactList getGroupMembers() {
        return groupMembers;
    }

    public void setGroupMembers(KnContactList groupMembers) {
        this.groupMembers = groupMembers;
    }

    public KnContactList getSublistMemberProperties() {
        return sublistMemberProperties;
    }

    public void setSublistMemberProperties(KnContactList sublistMemberProperties) {
        this.sublistMemberProperties = sublistMemberProperties;
    }

    public KnStringArray getSublistIds() {
        return sublistIds;
    }

    public void setSublistIds(KnStringArray sublistIds) {
        this.sublistIds = sublistIds;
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
