/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSubscrCorpAdminFSList;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UpdateCorpAdminFSReq", propOrder = {"corpId", "inContextIdInfo", "subscrInfoList"})
public class KnUpdateCorpAdminFSReq {

    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;

    @XmlElement(name = "subscrInfoList", required = false, namespace = "")
    private KnSubscrCorpAdminFSList subscrInfoList;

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

    public KnSubscrCorpAdminFSList getSubscrInfoList() {
        return subscrInfoList;
    }

    public void setSubscrInfoList(KnSubscrCorpAdminFSList subscrInfoList) {
        this.subscrInfoList = subscrInfoList;
    }

    @Override
    public String toString() {
        return "KnUpdateCorpAdminFSReq{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", subscrInfoList=" + subscrInfoList +
                '}';
    }
}
