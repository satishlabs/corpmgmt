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

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubscrCorpAdminFS", propOrder = {"mdn", "cAdminFS"})
public class KnSubscrCorpAdminFS {

    @XmlElement(name = "mdn", required = false, namespace = "")
    private String mdn;
    @XmlElement(name = "cAdminFS", required = false, namespace = "")
    private KnCorpAdminFS cAdminFS;

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public KnCorpAdminFS getcAdminFS() {
        return cAdminFS;
    }

    public void setcAdminFS(KnCorpAdminFS cAdminFS) {
        this.cAdminFS = cAdminFS;
    }

    @Override
    public String toString() {
        return "KnSubscrCorpAdminFS{" +
                "mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", cAdminFS=" + cAdminFS +
                '}';
    }
}

