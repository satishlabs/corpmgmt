/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnGetActCodesList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetActCodeListResponse")
public class KnGetActCodeListResponse extends KnStatusInfo {

    @XmlElement(name = "actCodesList", required = false)
    private KnGetActCodesList actCodeList;

    public KnGetActCodesList getActCodeList() {
        return actCodeList;
    }

    public void setActCodeList(KnGetActCodesList actCodeList) {
        this.actCodeList = actCodeList;
    }
}
