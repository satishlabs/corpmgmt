/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by asanjiv on 13/3/15.
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AddlSubscrInfo", propOrder = {"customData"})
public class KnAddlSubscrInfo {
    @XmlElement(name = "customData", required = true)
    List<KnCustomData> customData;

    public List<KnCustomData> getCustomData() {
        return customData;
    }

    public void setCustomData(List<KnCustomData> customData) {
        this.customData = customData;
    }
}
