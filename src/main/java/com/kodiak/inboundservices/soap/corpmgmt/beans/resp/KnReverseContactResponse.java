/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by asanjiv on 9/3/15.
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnMDNInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ReverseContactResponse", propOrder = {"mdnInfoList"})
public class KnReverseContactResponse extends KnStatusInfo {

    @XmlElement(name = "mdnInfoList", required = false)
    private KnMDNInfoList mdnInfoList;

    public KnMDNInfoList getMdnInfoList() {
        return mdnInfoList;
    }

    public void setMdnInfoList(KnMDNInfoList mdnInfoList) {
        this.mdnInfoList = mdnInfoList;
    }
}
