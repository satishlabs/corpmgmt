/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by asanjiv on 9/3/15.
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MdnInfoList", propOrder = {"mdnInfo"})
public class KnMDNInfoList {

    @XmlElement(name = "mdnInfo", required = false)
    private List<KnMDNInfo> mdnInfo;

    public List<KnMDNInfo> getMdnInfo() {
        return mdnInfo;
    }

    public void setMdnInfo(List<KnMDNInfo> mdnInfo) {
        this.mdnInfo = mdnInfo;
    }
}
