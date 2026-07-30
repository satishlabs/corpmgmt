/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnMDNInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UserProfileSubscriberListResponse", propOrder = {"mdnInfoList"})
public class KnUserProfileSubscriberListResponse extends KnStatusInfo {

    @XmlElement(name = "mdnInfoList", required = true)
    private KnMDNInfoList mdnInfoList;

    public KnMDNInfoList getMdnInfoList() {
        return mdnInfoList;
    }

    public void setMdnInfoList(KnMDNInfoList mdnInfoList) {
        this.mdnInfoList = mdnInfoList;
    }
}
