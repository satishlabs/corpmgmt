/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCreateSubsATGScanListRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Saurabh Kumar      Jan 10, 2019      9.03
 * <p/>
 * <p/>
 * 9th Floor, MFar Manyata Tech Park
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAddlTalkGroups;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CreateSubsATGScanListRequest", propOrder = {"corpId", "inContextIdInfo", "subscriberMdn", "addlTalkGroups", "mode"})
public class KnCreateSubsATGScanListRequest {
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;

    @XmlElement(name = "subscriberMdn", required = true, namespace = "")
    private String subscriberMdn;

    @XmlElement(name = "addlTalkGroups", required = true, namespace = "")
    private KnAddlTalkGroups addlTalkGroups;

    @XmlElement(name = "mode", required = false)
    private String mode;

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

    public KnAddlTalkGroups getAddlTalkGroups() {
        return addlTalkGroups;
    }

    public void setAddlTalkGroups(KnAddlTalkGroups addlTalkGroups) {
        this.addlTalkGroups = addlTalkGroups;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    @Override
    public String toString() {
        return "KnAddlTGCopyPasteRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", subscriberMdn='" + KnGDPRTemplate.mdn(subscriberMdn) + '\'' +
                ", addlTalkGroups=" + addlTalkGroups +
                ", mode='" + mode + '\'' +
                '}';
    }
}
