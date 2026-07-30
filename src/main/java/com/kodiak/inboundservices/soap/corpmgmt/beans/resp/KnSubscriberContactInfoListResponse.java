/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnSubscriberContactListResponse.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 12, 2011      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSublistList;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubscContactListResponse", propOrder = {"sublistList", "totalContacts", "maxContactsLimitFlag", "totalGroups", "totalUpms"})
public class KnSubscriberContactInfoListResponse extends KnContactInfoListResponse {

    @XmlElement(name = "sublistList", required = false)
    private KnSublistList sublistList;
    @XmlElement(name = "totalContacts", required = true)
    private String totalContacts;
    @XmlElement(name = "maxContactsLimitFlag", required = false)
    private String maxContactsLimitFlag;
    @XmlElement(name = "totalGroups", required = false)
    private String totalGroups;
    @XmlElement(name = "totalUpms", required = false)
    private String totalUpms;

    public KnSublistList getSublistList() {
        return sublistList;
    }

    public void setSublistList(KnSublistList sublistList) {
        this.sublistList = sublistList;
    }

    public String getTotalContacts() {
        return totalContacts;
    }

    public void setTotalContacts(String totalContacts) {
        this.totalContacts = totalContacts;
    }

    public String getMaxContactsLimitFlag() {
        return maxContactsLimitFlag;
    }

    public void setMaxContactsLimitFlag(String maxContactsLimitFlag) {
        this.maxContactsLimitFlag = maxContactsLimitFlag;
    }

    public String getTotalGroups() {
        return totalGroups;
    }

    public void setTotalGroups(String totalGroups) {
        this.totalGroups = totalGroups;
    }

    public String getTotalUpms() {
        return totalUpms;
    }

    public void setTotalUpms(String totalUpms) {
        this.totalUpms = totalUpms;
    }
}
