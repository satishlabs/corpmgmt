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

import com.kodiak.common.resources.KnGDPRTemplate;

/**
 * Created by asanjiv on 10/7/16.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubscriberFSDetails", propOrder = {"mdn", "clientFS", "cAdminFS"})
public class KnSubscriberFSDetails {

    @XmlElement(name = "mdn", required = false)
    private String mdn;

    @XmlElement(name = "clientFS", required = false)
    private KnClientFeatureSet clientFS;

    @XmlElement(name = "cAdminFS", required = false)
    private KnCorpAdminFS cAdminFS;

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public KnClientFeatureSet getClientFS() {
        return clientFS;
    }

    public void setClientFS(KnClientFeatureSet clientFS) {
        this.clientFS = clientFS;
    }

    public KnCorpAdminFS getcAdminFS() {
        return cAdminFS;
    }

    public void setcAdminFS(KnCorpAdminFS cAdminFS) {
        this.cAdminFS = cAdminFS;
    }

    @Override
    public String toString() {
        return "KnSubscriberFSDetails{" +
                "mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", clientFS=" + clientFS +
                ", cAdminFS=" + cAdminFS +
                '}';
    }
}
