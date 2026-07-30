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
@XmlType(name = "EmergencyDestinationAttributes", propOrder = {"emergDestType", "emergDestination"})
public class KnEmergencyDestinationAttributes {
    @XmlElement(name = "emergDestType", required = true, namespace = "")
    private String emergDestType;
    @XmlElement(name = "emergDestination", required = false, namespace = "")
    private KnEmergencyDestination emergDestination;

    public String getEmergDestType() {
        return emergDestType;
    }

    public void setEmergDestType(String emergDestType) {
        this.emergDestType = emergDestType;
    }

    public KnEmergencyDestination getEmergDestination() {
        return emergDestination;
    }

    public void setEmergDestination(KnEmergencyDestination emergDestination) {
        this.emergDestination = emergDestination;
    }
}
