/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnPushSublistRequest.java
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
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PushSublistRequest", propOrder = {"corpId", "inContextIdInfo", "mdnList", "sublistId","sublistIds"})
public class KnPushSublistRequest {

    @XmlElement(name = "corpId", required = true)
    private String corpId;
    @XmlElement(name = "inContextIdInfo", required = false)
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "mdnList", required = true)
    private KnStringArray mdnList;
    @XmlElement(name = "sublistId", required = true)
    private String sublistId;
    @XmlElement(name = "sublistIds", required = false)
    private KnStringArray sublistIds;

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

    public KnStringArray getMdnList() {
        return mdnList;
    }

    public void setMdnList(KnStringArray mdnList) {
        this.mdnList = mdnList;
    }

    public String getSublistId() {
        return sublistId;
    }

    public void setSublistId(String sublistId) {
        this.sublistId = sublistId;
    }

    public KnStringArray getSublistIds() {
        return sublistIds;
    }

    public void setSublistIds(KnStringArray sublistIds) {
        this.sublistIds = sublistIds;
    }
}
