/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnLicensePacksProfResponse.java
 * Subsystem:  PoC
 * <p/>
 * Name                     Date         Release
 * -------------------- ------------ -------------------------------------
 * Shaik Mahaaboob Basha     Sep 30, 2014      7.10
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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnLicensePacksList;

@XmlAccessorType(XmlAccessType.FIELD)

@XmlType(name = "LicensePacksProfResponse", propOrder = {"idDetailsList", "inContextIdInfo", "packsList"})
public class KnLicensePacksProfResponse extends KnStatusInfo {

    @XmlElement(name = "idDetailsList", required = false)
    private KnIdDetailsList idDetailsList;
    @XmlElement(name = "inContextIdInfo", required = false)
    private KnInContextIdInfo inContextIdInfo;

    @XmlElement(required = false,name = "licensePackProfilesList")
    private KnLicensePacksList packsList;

    public KnIdDetailsList getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnIdDetailsList idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public KnLicensePacksList getPacksList() {
        return packsList;
    }

    public void setPacksList(KnLicensePacksList packsList) {
        this.packsList = packsList;
    }
}


