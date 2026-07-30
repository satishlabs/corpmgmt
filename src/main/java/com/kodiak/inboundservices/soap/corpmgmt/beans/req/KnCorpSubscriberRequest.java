/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.common.resources.KnGDPRTemplate;

@XmlType(name = "KnCorpSubscriberRequest", propOrder = {"aliasMdn", "userId"})
public class KnCorpSubscriberRequest extends KnSubscribersRequest {

    @XmlElement(name = "aliasMdn", required = false, namespace = "")
    private String aliasMdn;
    @XmlElement(name = "userId", required = false, namespace = "")
    private String userId;

    public String getAliasMdn() {
        return aliasMdn;
    }

    public void setAliasMdn(String aliasMdn) {
        this.aliasMdn = aliasMdn;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "KnCorpSubscriberRequest{" +
                "aliasMdn='" + KnGDPRTemplate.mdn(aliasMdn) + '\'' +
                ", userId='" + KnGDPRTemplate.userId(userId) + '\'' +
                '}';
    }
}
