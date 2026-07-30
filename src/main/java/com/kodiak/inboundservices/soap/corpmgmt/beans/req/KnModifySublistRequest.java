/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnModifySublistRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 20, 2011      7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ModifySublistRequest", propOrder = {"corpId", "inContextIdInfo", "sublistId", "newSublistName",
        "addedMdnList", "removedMdnList", "distribution"})
public class KnModifySublistRequest {

    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "sublistId", required = true, namespace = "")
    private String sublistId;
    @XmlElement(name = "newSublistName", required = false, namespace = "")
    private String newSublistName;
    @XmlElement(name = "addedMdnList", required = false, namespace = "")
    private KnStringArray addedMdnList;
    @XmlElement(name = "removedMdnList", required = false, namespace = "")
    private KnStringArray removedMdnList;
    @XmlElement(name = "distribution", required = false, namespace = "")
    private String distribution;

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

    public String getSublistId() {
        return sublistId;
    }

    public void setSublistId(String sublistId) {
        this.sublistId = sublistId;
    }

    public String getNewSublistName() {
        return newSublistName;
    }

    public void setNewSublistName(String newSublistName) {
        this.newSublistName = newSublistName;
    }

    public KnStringArray getAddedMdnList() {
        return addedMdnList;
    }

    public void setAddedMdnList(KnStringArray addedMdnList) {
        this.addedMdnList = addedMdnList;
    }

    public KnStringArray getRemovedMdnList() {
        return removedMdnList;
    }

    public void setRemovedMdnList(KnStringArray removedMdnList) {
        this.removedMdnList = removedMdnList;
    }

    public String getDistribution() {
        return distribution;
    }

    public void setDistribution(String distribution) {
        this.distribution = distribution;
    }
}
