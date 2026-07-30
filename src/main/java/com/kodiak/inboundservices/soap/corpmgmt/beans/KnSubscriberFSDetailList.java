/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;


import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubscriberFSDetailList", propOrder = {"subsFeatureInfo"})
public class KnSubscriberFSDetailList {

    @XmlElement(name = "subsFeatureInfo", required = false)
    private List<KnSubscriberFSDetails> subsFeatureInfo;

    public List<KnSubscriberFSDetails> getSubsFeatureInfo() {
        return subsFeatureInfo;
    }

    public void setSubsFeatureInfo(List<KnSubscriberFSDetails> subsFeatureInfo) {
        this.subsFeatureInfo = subsFeatureInfo;
    }

    @Override
    public String toString() {
        return "KnSubscriberFSDetailList{" +
                "subsFeatureInfo=" + subsFeatureInfo +
                '}';
    }
}
