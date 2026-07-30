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

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "KnAssignCorpUserProfileSoapReq", propOrder = { "inContextIdInfo","corpId","mdn","userProfileId","isDefaultProfile","callBackUri" })
public class KnAssignCorpUserProfileSoapReq {

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;

    @XmlElement(name = "mdn", required = true, namespace = "")
    private String mdn;

    @XmlElement(name = "userProfileId", required = true, namespace = "")
    private String userProfileId;

    @XmlElement(name = "isDefaultProfile", required = false, namespace = "")
    private String isDefaultProfile;

    @XmlElement(name = "callBackUri", required = true, namespace = "")
    private String callBackUri;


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

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getUserProfileId() {
        return userProfileId;
    }

    public void setUserProfileId(String userProfileId) {
        this.userProfileId = userProfileId;
    }

    public String getIsDefaultProfile() {
        return isDefaultProfile;
    }

    public void setIsDefaultProfile(String isDefaultProfile) {
        this.isDefaultProfile = isDefaultProfile;
    }

    public String getCallBackUri() {
        return callBackUri;
    }

    public void setCallBackUri(String callBackUri) {
        this.callBackUri = callBackUri;
    }

    @Override
    public String toString() {
        return "KnCreateCorpUserProfileSoapReq{" +
                "inContextIdInfo=" + inContextIdInfo +
                ", corpId='" + corpId + '\'' +
                '}';
    }
}
