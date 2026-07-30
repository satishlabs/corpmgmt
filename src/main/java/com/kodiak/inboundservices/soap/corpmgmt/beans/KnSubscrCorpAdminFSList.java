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
@XmlType(name = "SubscrCorpAdminFSList", propOrder = {"subsFeatureInfo"})
public class KnSubscrCorpAdminFSList {

    @XmlElement(name = "subsFeatureInfo", required = false, namespace = "")
    List<KnSubscrCorpAdminFS> subsFeatureInfo;

    public List<KnSubscrCorpAdminFS> getSubsFeatureInfo() {
        return subsFeatureInfo;
    }

    public void setSubsFeatureInfo(List<KnSubscrCorpAdminFS> subsFeatureInfo) {
        this.subsFeatureInfo = subsFeatureInfo;
    }

    @Override
    public String toString() {
        return "KnSubscrCorpAdminFSList{" +
                "subsFeatureInfo=" + subsFeatureInfo +
                '}';
    }
}
