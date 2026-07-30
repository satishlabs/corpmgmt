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

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ActivationCodeList")
public class KnActivationCodeList {

    @XmlElement(name = "activationCodeInfo", required = true)
    private KnActivationCodeInfo[] actCodeList;

    public KnActivationCodeInfo[] getActCodeList() {
        return actCodeList;
    }

    public void setActCodeList(KnActivationCodeInfo[] actCodeList) {
        this.actCodeList = actCodeList;
    }
}
