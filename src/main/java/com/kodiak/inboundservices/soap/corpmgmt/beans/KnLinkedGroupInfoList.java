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
 * Created by nnamita on 4/28/15.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PoCLinkedGroupInfo", propOrder = {"linkedGroupInfo"})
public class KnLinkedGroupInfoList {

    @XmlElement(name = "linkedGroupInfo", required = false)
    private KnLinkedGroupInfo[] linkedGroupInfo;


    public KnLinkedGroupInfo[] getLinkedGroupInfo() {
        return linkedGroupInfo;
    }

    public void setLinkedGroupInfo(KnLinkedGroupInfo[] linkedGroupInfo) {
        this.linkedGroupInfo = linkedGroupInfo;
    }
}
