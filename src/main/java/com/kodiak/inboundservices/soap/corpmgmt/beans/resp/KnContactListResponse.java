/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnContactListResponse.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Dec 28, 2010      7.0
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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnContactInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ContactListResponse")
public class KnContactListResponse extends KnStatusInfo {

    @XmlElement(name = "contactList", required = true)
    private KnContactInfoList contactList;
//    @XmlElement(name = "nextToken")
//    private String nextToken;

    public KnContactInfoList getContactList() {
        return contactList;
    }

    public void setContactList(KnContactInfoList contactList) {
        this.contactList = contactList;
    }

//    public String getNextToken() {
//        return nextToken;
//    }
//
//    public void setNextToken(String nextToken) {
//        this.nextToken = nextToken;
//    }

    public String toString() {
        StringBuffer sb = new StringBuffer(50);
        sb.append("contactList - ").append(contactList);
//                .append(", nextToken - ").append(nextToken);
        return sb.toString();
    }

}
