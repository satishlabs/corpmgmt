/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by IntelliJ IDEA.
 * File name:   KnMobileInfo.java
 * Subsystem:   PoC SOAP Wrapper
 * <p/>
 * Name                  Date             Release
 * -----------------    -----------       -------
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

import com.kodiak.common.resources.KnGDPRTemplate;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "mobileInfo", propOrder = {"mdn", "imei"})
public class KnMobileInfo {
    @XmlElement(required = true,name = "mdn")
    private String mdn;

    @XmlElement(name = "imei")
    private String imei;

    public KnMobileInfo() {
    }

    public KnMobileInfo(String mdn, String min) {
        this.mdn = mdn;
        this.imei = min;
    }

    /**
     * getter method for the MDN
     *
     * @return String mdn
     */
    public String getMdn() {
        return mdn;
    }

    /**
     * setter method for the MDN
     *
     * @param mdn String
     */
    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    /**
     * getter method for IMEI
     *
     * @return String IMEI
     */
    public String getImei() {
        return imei;
    }

    /**
     * setter method for IMEI
     *
     * @param imei String
     */
    public void setImei(String imei) {
        this.imei = imei;
    }

    public String toString() {
        StringBuffer strBuffer = new StringBuffer();

        strBuffer.append(" MDN - ").append(KnGDPRTemplate.mdn(mdn));
        strBuffer.append(", IMEI - ").append(imei);

        return strBuffer.toString();
    }
}
