/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnAuthResponse.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Dec 30, 2010      7.0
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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCorpProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AuthResponse", propOrder = {"idDetailsList", "profileInfo"})
public class KnAuthResponse extends KnStatusInfo {

    @XmlElement(name = "idDetailsList", required = false)
    private KnIdDetailsList idDetailsList;
    @XmlElement(name = "profileInfo", required = true)
    private KnCorpProfileInfo profileInfo;

    public KnIdDetailsList getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnIdDetailsList idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public KnCorpProfileInfo getProfileInfo() {
        return profileInfo;
    }

    public void setProfileInfo(KnCorpProfileInfo profileInfo) {
        this.profileInfo = profileInfo;
    }
}
