/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by IntelliJ IDEA.
 * File name:   KnSubsStatusInfo.java
 * Subsystem:   PoC SOAP Wrapper Module
 * <p/>
 * Name                  Date         Release
 * -----------------    -----------   -------
 * Ravi Shanker .P       Nov 26, 2010       7.0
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
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "subStatusInfo")
public class KnSubsStatusInfo  {

//String to hold the PoC Status

    @XmlElement(required = true, name = "poCStatus")
    private String poCStatus;
    @XmlElement(required = true, name = "poCStatusAU")
    private String poCStatusAU;
    @XmlElement(required = true, name = "poCStatusOP")
    private String poCStatusOP;

    public String getPoCStatus() {
        return poCStatus;
    }

    public void setPoCStatus(String poCStatus) {
        this.poCStatus = poCStatus;
    }

    public String getPoCStatusAU() {
        return poCStatusAU;
    }

    public void setPoCStatusAU(String poCStatusAU) {
        this.poCStatusAU = poCStatusAU;
    }

    public String getPoCStatusOP() {
        return poCStatusOP;
    }

    public void setPoCStatusOP(String poCStatusOP) {
        this.poCStatusOP = poCStatusOP;
    }

    @Override
    public String toString() {
        return "KnSubsStatusInfo{" +
                "poCStatus='" + poCStatus + '\'' +
                ", poCStatusAU='" + poCStatusAU + '\'' +
                ", poCStatusOP='" + poCStatusOP + '\'' +
                '}';
    }
}