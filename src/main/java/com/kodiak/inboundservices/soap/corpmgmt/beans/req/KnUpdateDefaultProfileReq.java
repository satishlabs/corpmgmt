/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "KnUpdateDefaultProfileReq", propOrder = {"corpId", "inContextIdInfo", "mdn","userProfileId","isDefaultProfile"})
public class KnUpdateDefaultProfileReq {
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;

    @XmlElement(name = "mdn", required = true, namespace = "")
    private String mdn;

    @XmlElement(name = "isDefaultProfile", required = true, namespace = "")
    private String isDefaultProfile;

    @XmlElement(name = "userProfileId", required = true, namespace = "")
    private String userProfileId;

    public String getCorpId() { return corpId; }

    public void setCorpId(String corpId) { this.corpId = corpId; }

    public KnInContextIdInfo getInContextIdInfo() { return inContextIdInfo; }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) { this.inContextIdInfo = inContextIdInfo; }

    public String getMdn() { return mdn; }

    public void setMdn(String mdn) { this.mdn = mdn; }

    public String getIsDefaultProfile() { return isDefaultProfile; }

    public void setIsDefaultProfile(String isDefaultProfile) { this.isDefaultProfile = isDefaultProfile; }

    public String getUserProfileId() { return userProfileId; }

    public void setUserProfileId(String userProfileId) { this.userProfileId = userProfileId; }

    @Override
    public String toString() {
        return "KnUpdateDefaultProfileReq{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", isDefaultProfile='" + isDefaultProfile + '\'' +
                ", userProfileId='" + userProfileId + '\'' +
                '}';
    }
}
