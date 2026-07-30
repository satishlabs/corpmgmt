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

/**
 * ************************************************************************
 * <p>
 * File name:  KnEmergencyDestinationAttributes.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Jan 19, 2017                9.0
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
@XmlType(name = "EmergencyDestination", propOrder = {"priDestination", "secDestination"})
public class KnEmergencyDestination {
    @XmlElement(name = "priDestination", required = false, namespace = "")
    private String priDestination;
    @XmlElement(name = "secDestination", required = false, namespace = "")
    private String secDestination;

    public String getPriDestination() {
        return priDestination;
    }

    public void setPriDestination(String priDestination) {
        this.priDestination = priDestination;
    }

    public String getSecDestination() {
        return secDestination;
    }

    public void setSecDestination(String secDestination) {
        this.secDestination = secDestination;
    }
}
