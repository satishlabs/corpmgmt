/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.Arrays;

/**
 * ************************************************************************
 * <p>
 * File name:  KnAuthorizedMdnPermList.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Feb 23, 2018                9.0+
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
@XmlType(name = "AuthorizedMdnPermList", propOrder = {"authMdnPerms"})
public class KnAuthorizedMdnPermList {
    @XmlElement(name = "authMdnPerms", required = true)
    private KnMdnPerm[] authMdnPerms;

    public KnMdnPerm[] getAuthMdnPerms() {
        return authMdnPerms;
    }

    public void setAuthMdnPerms(KnMdnPerm[] authMdnPerms) {
        if (authMdnPerms != null) {
            this.authMdnPerms = Arrays.copyOf(authMdnPerms, authMdnPerms.length);
        }
    }
}
