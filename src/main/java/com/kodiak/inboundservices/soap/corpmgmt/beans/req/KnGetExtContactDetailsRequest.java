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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnGetExtContactDetailsRequest.java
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
@XmlType(name = "GetExtContactDetailsRequest", propOrder = {"corpId", "mdnList", "aliasMdnList", "userIdList"})
public class KnGetExtContactDetailsRequest {

    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "mdnList", namespace = "")
    private KnStringArray mdnList;
    @XmlElement(name = "aliasMdnList", namespace = "")
    private KnStringArray aliasMdnList;
    @XmlElement(name = "userIdList", namespace = "")
    private KnStringArray userIdList;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnStringArray getMdnList() {
        return mdnList;
    }

    public void setMdnList(KnStringArray mdnList) {
        this.mdnList = mdnList;
    }

    public KnStringArray getAliasMdnList() {
        return aliasMdnList;
    }

    public void setAliasMdnList(KnStringArray aliasMdnList) {
        this.aliasMdnList = aliasMdnList;
    }

    public KnStringArray getUserIdList() {
        return userIdList;
    }

    public void setUserIdList(KnStringArray userIdList) {
        this.userIdList = userIdList;
    }
}
