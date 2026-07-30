/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnAddBulkGroupsToSubscriberRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AddBulkGroupsToSubscriberRequest", propOrder = {"corpId", "inContextIdInfo", "toMdn", "fromMdn", "groupIds"})
public class KnAddBulkGroupsToSubscriberRequest {
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "toMdn", required = true, namespace = "")
    private String toMdn;
    @XmlElement(name = "fromMdn", required = false, namespace = "")
    private String fromMdn;
    @XmlElement(name = "groupIds", required = false, namespace = "")
    private KnStringArray groupIds;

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

    public String getToMdn() {
        return toMdn;
    }

    public void setToMdn(String toMdn) {
        this.toMdn = toMdn;
    }

    public String getFromMdn() {
        return fromMdn;
    }

    public void setFromMdn(String fromMdn) {
        this.fromMdn = fromMdn;
    }

    public KnStringArray getGroupIds() {
        return groupIds;
    }

    public void setGroupIds(KnStringArray groupIds) {
        this.groupIds = groupIds;
    }

    @Override
    public String toString() {
        return "KnAddBulkGroupsToSubscriberRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", toMdn='" + KnGDPRTemplate.mdn(toMdn) + '\'' +
                ", fromMdn='" + KnGDPRTemplate.mdn(fromMdn) + '\'' +
                ", groupIds=" + groupIds +
                '}';
    }
}
