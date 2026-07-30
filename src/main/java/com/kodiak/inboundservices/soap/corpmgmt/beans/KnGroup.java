/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnGroup.java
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
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Group", propOrder = {"groupId", "groupName", "groupType", "avatar", "isLargeGrp","groupUri","mcxGrpInd","grpProfileId","recordingFS","videoPermission","ownerIdList"})
public class KnGroup {

    @XmlElement(name = "groupId", required = false)
    private String groupId;
    @XmlElement(name = "groupName", required = false)
    private String groupName;
    @XmlElement(name = "groupType", required = false)
    private String groupType; //1 - Shared Group, 2 - Dispatch Group
    @XmlElement(name = "avatar", required = false)
    private String avatar;
    @XmlElement(name = "isLargeGrp", required = false)
    private String isLargeGrp;
    @XmlElement(name = "groupUri",required = false)
    private String groupUri;
    @XmlElement(name = "mcxGrpInd", required = false)
    private String mcxGrpInd;//0 - non-mcx Group, 1 - mcx Group
    @XmlElement(name = "grpProfileId", required = false)
    private String grpProfileId;
    @XmlElement(name = "recordingFS", required = false)
    private String recordingFS;
    @XmlElement(name = "videoPermission", required = false)
    private String videoPermission;
    @XmlElement(name = "ownerIdList", required = false)
    private String[] ownerIdList;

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

    public String getIsLargeGrp() {
        return isLargeGrp;
    }

    public void setIsLargeGrp(String isLargeGrp) {
        this.isLargeGrp = isLargeGrp;
    }

    public String getGroupUri() { return groupUri; }

    public void setGroupUri(String groupUri) { this.groupUri = groupUri; }

    public String getMcxGrpInd() { return mcxGrpInd; }

    public void setMcxGrpInd(String mcxGrpInd) { this.mcxGrpInd = mcxGrpInd; }

    public String getGrpProfileId() { return grpProfileId; }

    public void setGrpProfileId(String grpProfileId) { this.grpProfileId = grpProfileId; }

    public String getRecordingFS() {
        return recordingFS;
    }

    public void setRecordingFS(String recordingFS) {
        this.recordingFS = recordingFS;
    }
    public String getVideoPermission() {
        return videoPermission;
    }

    public void setVideoPermission(String videoPermission) {
        this.videoPermission = videoPermission;
    }

    public String[] getOwnerIdList() {
        return ownerIdList;
    }

    public void setOwnerIdList(String[] ownerIdList) {
        this.ownerIdList = ownerIdList;
    }
}
