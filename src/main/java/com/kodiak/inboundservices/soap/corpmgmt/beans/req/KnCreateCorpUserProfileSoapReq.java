/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnUserProfileInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "KnCreateCorpUserProfileSoapReq", propOrder = { "inContextIdInfo","corpId","userProfileInfo","ownerIdList","sharingEnabled","userProfileSharedCorpList"  })
public class KnCreateCorpUserProfileSoapReq {

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "userProfileInfo", required = true, namespace = "")
    private KnUserProfileInfo userProfileInfo;
    @XmlElement(name = "ownerIdList", required = true, namespace = "")
    private List<String> ownerIdList;
    @XmlElement(name = "sharingEnabled", required = false, namespace = "")
    private String sharingEnabled;
    @XmlElement(name = "userProfileSharedCorpList", required = false, namespace = "")
    private List<String> userProfileSharedCorpList;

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

    public KnUserProfileInfo getUserProfileInfo() {
        return userProfileInfo;
    }

    public void setUserProfileInfo(KnUserProfileInfo userProfileInfo) {
        this.userProfileInfo = userProfileInfo;
    }

    public List<String> getOwnerIdList() {
        return ownerIdList;
    }

    public void setOwnerIdList(List<String> ownerIdList) {
        this.ownerIdList = ownerIdList;
    }

    public String getSharingEnabled() {
		return sharingEnabled;
	}

	public void setSharingEnabled(String sharingEnabled) {
		this.sharingEnabled = sharingEnabled;
	}

	public List<String> getUserProfileSharedCorpList() {
		return userProfileSharedCorpList;
	}

	public void setUserProfileSharedCorpList(List<String> userProfileSharedCorpList) {
		this.userProfileSharedCorpList = userProfileSharedCorpList;
	}

	@Override
    public String toString() {
        return "KnCreateCorpUserProfileSoapReq{" +
                "inContextIdInfo=" + inContextIdInfo +
                ", corpId='" + corpId + '\'' +
                ", userProfileInfo=" + userProfileInfo +
                ", ownerIdList=" + ownerIdList +
                ", sharingEnabled=" + sharingEnabled +
                ", userProfileSharedCorpList=" + userProfileSharedCorpList +
                '}';
    }
}
