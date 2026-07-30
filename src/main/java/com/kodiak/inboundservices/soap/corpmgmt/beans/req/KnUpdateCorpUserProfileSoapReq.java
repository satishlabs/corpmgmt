/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnModifyUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnUserProfileInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "KnUpdateCorpUserProfileSoapReq", propOrder = { "inContextIdInfo","corpId","userProfileId","modifyUserProfileInfo"
        ,"addedOwnerIdList","removedOwnerIdList","sharingEnabled","addUserProfileSharedCorpList","removeUserProfileSharedCorpList"  })
public class KnUpdateCorpUserProfileSoapReq {

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "userProfileId", required = true, namespace = "")
    private String userProfileId;
    @XmlElement(name = "modifyUserProfileInfo", required = false, namespace = "")
    private KnModifyUserProfileInfo modifyUserProfileInfo;
    @XmlElement(name = "addedOwnerIdList", required = false, namespace = "")
    private ArrayList<String> addedOwnerIdList;
    @XmlElement(name = "removedOwnerIdList", required = false, namespace = "")
    private ArrayList<String> removedOwnerIdList;
    @XmlElement(name = "sharingEnabled", required = false, namespace = "")
    private String sharingEnabled;
    @XmlElement(name = "addUserProfileSharedCorpList", required = false, namespace = "")
    private ArrayList<String> addUserProfileSharedCorpList;
    @XmlElement(name = "removeUserProfileSharedCorpList", required = false, namespace = "")
    private ArrayList<String> removeUserProfileSharedCorpList;

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public String getUserProfileId() {
        return userProfileId;
    }

    public void setUserProfileId(String userProfileId) {
        this.userProfileId = userProfileId;
    }

    public KnModifyUserProfileInfo getModifyUserProfileInfo() {
        return modifyUserProfileInfo;
    }

    public void setModifyUserProfileInfo(KnModifyUserProfileInfo modifyUserProfileInfo) {
        this.modifyUserProfileInfo = modifyUserProfileInfo;
    }

    public ArrayList<String> getAddedOwnerIdList() {
        return addedOwnerIdList;
    }

    public void setAddedOwnerIdList(ArrayList<String> addedOwnerIdList) {
        this.addedOwnerIdList = addedOwnerIdList;
    }

    public ArrayList<String> getRemovedOwnerIdList() {
        return removedOwnerIdList;
    }

    public void setRemovedOwnerIdList(ArrayList<String> removedOwnerIdList) {
        this.removedOwnerIdList = removedOwnerIdList;
    }

    public String getSharingEnabled() { return sharingEnabled; }

    public void setSharingEnabled(String sharingEnabled) { this.sharingEnabled = sharingEnabled; }

    public ArrayList<String> getAddUserProfileSharedCorpList() { return addUserProfileSharedCorpList; }

    public void setAddUserProfileSharedCorpList(ArrayList<String> addUserProfileSharedCorpList) { this.addUserProfileSharedCorpList = addUserProfileSharedCorpList; }

    public ArrayList<String> getRemoveUserProfileSharedCorpList() { return removeUserProfileSharedCorpList; }

    public void setRemoveUserProfileSharedCorpList(ArrayList<String> removeUserProfileSharedCorpList) { this.removeUserProfileSharedCorpList = removeUserProfileSharedCorpList; }

    @Override
    public String toString() {
        return "KnCreateCorpUserProfileSoapReq{" +
                "inContextIdInfo=" + inContextIdInfo +
                ", corpId='" + corpId + '\'' +
                ", userProfileId='" + userProfileId + '\'' +
                ", modifyUserProfileInfo=" + modifyUserProfileInfo +
                ", addedOwnerIdList=" + addedOwnerIdList +
                ", removedOwnerIdList=" + removedOwnerIdList +
                ", sharingEnabled=" + sharingEnabled +
                ", addUserProfileSharedCorpList=" + addUserProfileSharedCorpList +
                ", removeUserProfileSharedCorpList=" + removeUserProfileSharedCorpList +
                '}';
    }
}
