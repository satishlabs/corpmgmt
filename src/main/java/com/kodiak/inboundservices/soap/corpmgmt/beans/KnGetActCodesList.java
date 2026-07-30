/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Created by schandra on 08-11-2016.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ActCodesList")
public class KnGetActCodesList {

    @XmlElement(name = "actCodeInfo", required = true)
    private KnActCodeInfo[] actCodeList;

    public KnActCodeInfo[] getActCodeList() {
        return actCodeList;
    }

    public void setActCodeList(KnActCodeInfo[] actCodeList) {
        this.actCodeList = actCodeList;
    }
}

