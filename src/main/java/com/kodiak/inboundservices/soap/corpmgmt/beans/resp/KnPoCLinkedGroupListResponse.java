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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnLinkedGroupInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PoCLinkedGroupListResponse", propOrder = {"linkedGroupInfoList"})
public class KnPoCLinkedGroupListResponse  extends KnStatusInfo{


    @XmlElement(name = "linkedGroupInfoList", required = false)
    private KnLinkedGroupInfoList linkedGroupInfoList;

    public KnLinkedGroupInfoList getLinkedGroupInfoList() {
        return linkedGroupInfoList;
    }

    public void setLinkedGroupInfoList(KnLinkedGroupInfoList linkedGroupInfoList) {
        this.linkedGroupInfoList = linkedGroupInfoList;
    }
}
