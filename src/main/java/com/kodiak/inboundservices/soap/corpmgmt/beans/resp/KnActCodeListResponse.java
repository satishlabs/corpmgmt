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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnActivationCodeList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ActCodeListResponse")
public class KnActCodeListResponse extends KnStatusInfo {

    @XmlElement(name = "activationCodeList", required = false)
    private KnActivationCodeList actCodeList;

    public KnActivationCodeList getActCodeList() {
        return actCodeList;
    }

    public void setActCodeList(KnActivationCodeList actCodeList) {
        this.actCodeList = actCodeList;
    }
}
