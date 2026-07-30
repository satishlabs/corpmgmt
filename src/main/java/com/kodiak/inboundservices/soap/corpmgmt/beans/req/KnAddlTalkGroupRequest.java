/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAddlTalkGroupList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * ************************************************************************
 * <p>
 * File name:  KnAddlTalkGroupRequest.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             April 26, 2018                9.0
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
@XmlType(name = "AddlTalkGroupRequest", propOrder = { "corpId", "inContextIdInfo", "subscriberMdn", "addedAddlTGList",
        "modifiedAddlTGList", "removedAddlTGList"})
public class KnAddlTalkGroupRequest {

    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;

    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;

    @XmlElement(name = "subscriberMdn", required = true, namespace = "")
    private String subscriberMdn;

    @XmlElement(name = "addedAddlTGList", required = false, namespace = "")
    private KnAddlTalkGroupList addedAddlTGList;

    @XmlElement(name = "modifiedAddlTGList", required = false, namespace = "")
    private KnAddlTalkGroupList modifiedAddlTGList;

    @XmlElement(name = "removedAddlTGList", required = false, namespace = "")
    private KnStringArray removedAddlTGList;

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

    public KnAddlTalkGroupList getAddedAddlTGList() {
        return addedAddlTGList;
    }

    public void setAddedAddlTGList(KnAddlTalkGroupList addedAddlTGList) {
        this.addedAddlTGList = addedAddlTGList;
    }

    public KnAddlTalkGroupList getModifiedAddlTGList() {
        return modifiedAddlTGList;
    }

    public void setModifiedAddlTGList(KnAddlTalkGroupList modifiedAddlTGList) {
        this.modifiedAddlTGList = modifiedAddlTGList;
    }

    public KnStringArray getRemovedAddlTGList() {
        return removedAddlTGList;
    }

    public void setRemovedAddlTGList(KnStringArray removedAddlTGList) {
        this.removedAddlTGList = removedAddlTGList;
    }
}
