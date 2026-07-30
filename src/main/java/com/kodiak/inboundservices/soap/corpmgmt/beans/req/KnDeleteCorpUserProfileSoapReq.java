/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;


import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "KnDeleteCorpUserProfileSoapReq", propOrder = { "inContextIdInfo","corpId","userProfileId"  })
public class KnDeleteCorpUserProfileSoapReq {

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "userProfileId", required = true, namespace = "")
    private String userProfileId;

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

    @Override
    public String toString() {
        return "KnDeleteCorpUserProfileSoapReq{" +
                "inContextIdInfo=" + inContextIdInfo +
                ", corpId='" + corpId + '\'' +
                ", userProfileId='" + userProfileId + '\'' +
                '}';
    }
}
