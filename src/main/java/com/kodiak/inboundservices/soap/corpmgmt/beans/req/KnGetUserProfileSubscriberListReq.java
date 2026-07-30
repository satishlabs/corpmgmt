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
@XmlType(name = "KnUserProfileSubscriberListReq", propOrder = {"corpId", "inContextIdInfo", "userProfileId","startIndex","fetchSize"})

public class KnGetUserProfileSubscriberListReq {
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;

    @XmlElement(name = "userProfileId", required = true, namespace = "")
    private String userProfileId;

    @XmlElement(name = "startIndex", required = false, namespace = "")
    private String startIndex;

    @XmlElement(name = "fetchSize", required = false, namespace = "")
    private String fetchSize;

    public String getCorpId() { return corpId; }

    public void setCorpId(String corpId) { this.corpId = corpId; }

    public KnInContextIdInfo getInContextIdInfo() { return inContextIdInfo; }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) { this.inContextIdInfo = inContextIdInfo; }

    public String getUserProfileId() { return userProfileId; }

    public void setUserProfileId(String userProfileId) { this.userProfileId = userProfileId; }

    public String getStartIndex() { return startIndex; }

    public void setStartIndex(String startIndex) { this.startIndex = startIndex; }

    public String getFetchSize() { return fetchSize; }

    public void setFetchSize(String fetchSize) { this.fetchSize = fetchSize; }

    @Override
    public String toString() {
        return "KnGetUserProfileSubscriberListReq{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", userProfileId='" + userProfileId + '\'' +
                '}';
    }
}
