/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSubsAliasEntities;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * ************************************************************************
 * <p>
 * File name:  KnUpdateSubsAliasEntitiesRequest.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             March 08, 2017                9.0+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UpdateSubsAliasEntitiesRequest", propOrder = {"corpId", "inContextIdInfo", "subscriberMdn", "subsAliasEntities"})
public class KnUpdateSubsAliasEntitiesRequest {
    @XmlElement(name = "corpId", required = true)
    private String corpId;
    @XmlElement(name = "inContextIdInfo", required = false)
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "subscriberMdn", required = true)
    private String subscriberMdn;
    @XmlElement(name = "subsAliasEntities", required = true)
    private KnSubsAliasEntities subsAliasEntities;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getSubscriberMdn() {
        return subscriberMdn;
    }

    public void setSubscriberMdn(String subscriberMdn) {
        this.subscriberMdn = subscriberMdn;
    }

    public KnSubsAliasEntities getSubsAliasEntities() {
        return subsAliasEntities;
    }

    public void setSubsAliasEntities(KnSubsAliasEntities subsAliasEntities) {
        this.subsAliasEntities = subsAliasEntities;
    }
}
