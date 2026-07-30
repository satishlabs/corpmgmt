/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnAuthInfo.java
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
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AuthInfo", propOrder = {"clientInfo", "credentialInfo"})
public class KnAuthInfo {

    @XmlElement(name = "clientInfo", required = false,namespace ="")
    private KnClientInfo clientInfo;
    @XmlElement(name = "credentialInfo", required = false,namespace ="")
    private KnCredentialInfo credentialInfo;

    public KnClientInfo getClientInfo() {
        return clientInfo;
    }

    public void setClientInfo(KnClientInfo clientInfo) {
        this.clientInfo = clientInfo;
    }

    public KnCredentialInfo getCredentialInfo() {
        return credentialInfo;
    }

    public void setCredentialInfo(KnCredentialInfo credentialInfo) {
        this.credentialInfo = credentialInfo;
    }
}
