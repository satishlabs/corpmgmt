/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnDistributionListResponse.java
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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnDistributedContactList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnGroupInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DistributionListResponse", propOrder = {"contactList", "groupList"})
public class KnDistributionListResponse extends KnStatusInfo {

    @XmlElement(name = "contactList", required = false)
    private KnDistributedContactList contactList;
    @XmlElement(name = "groupList", required = false)
    private KnGroupInfoList groupList;

    public KnDistributedContactList getContactList() {
        return contactList;
    }

    public void setContactList(KnDistributedContactList contactList) {
        this.contactList = contactList;
    }

    public KnGroupInfoList getGroupList() {
        return groupList;
    }

    public void setGroupList(KnGroupInfoList groupList) {
        this.groupList = groupList;
    }
}
