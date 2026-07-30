/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthorizedMdnPermList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * ************************************************************************
 * <p>
 * File name:  KnAuthorizedMdnListResponse.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Dec 07, 2017                9.0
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
@XmlType(name = "AuthorizedMdnListResponse", propOrder = {"authorizedMdnList"})
public class KnAuthorizedMdnListResponse extends KnStatusInfo {
    @XmlElement(name = "authorizedMdnList", required = false)
    private KnAuthorizedMdnPermList authorizedMdnList;

    public KnAuthorizedMdnPermList getAuthorizedMdnList() {
        return authorizedMdnList;
    }

    public void setAuthorizedMdnList(KnAuthorizedMdnPermList authorizedMdnList) {
        this.authorizedMdnList = authorizedMdnList;
    }
}
