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
 * File name:  KnMdnPerm.java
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
@XmlType(name = "MdnPerm", propOrder = {"mdn", "subsName", "ambientListening", "discreteListening", "userCheck", "userEnable",
        "remoteEmergPermission", "mcVideoUnConfirmedPull","commonContact"})
public class KnMdnPerm {
    @XmlElement(name = "mdn", required = true, namespace = "")
    private String mdn;
    @XmlElement(name = "subsName", required = false, namespace = "")
    private String subsName;
    @XmlElement(name = "ambientListening", required = false, namespace = "")
    private String ambientListening;
    @XmlElement(name = "discreteListening", required = false, namespace = "")
    private String discreteListening;
    @XmlElement(name = "userCheck", required = false, namespace = "")
    private String userCheck;
    @XmlElement(name = "userEnable", required = false, namespace = "")
    private String userEnable;
    @XmlElement(name = "remoteEmergPermission", required = false, namespace = "")
    private String remoteEmergPermission;
    @XmlElement(name = "mcVideoUnConfirmedPull", required = false, namespace = "")
    private String mcVideoUnConfirmedPull;
    @XmlElement(name = "commonContact", required = false, namespace = "")
    private String commonContact;

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getSubsName() {
        return subsName;
    }

    public void setSubsName(String subsName) {
        this.subsName = subsName;
    }

    public String getAmbientListening() {
        return ambientListening;
    }

    public void setAmbientListening(String ambientListening) {
        this.ambientListening = ambientListening;
    }

    public String getDiscreteListening() {
        return discreteListening;
    }

    public void setDiscreteListening(String discreteListening) {
        this.discreteListening = discreteListening;
    }

    public String getUserCheck() {
        return userCheck;
    }

    public void setUserCheck(String userCheck) {
        this.userCheck = userCheck;
    }

    public String getUserEnable() {
        return userEnable;
    }

    public void setUserEnable(String userEnable) {
        this.userEnable = userEnable;
    }

    public String getRemoteEmergencyPermission() {
        return remoteEmergPermission;
    }

    public void setRemoteEmergencyPermission(String remoteEmergPermission) {
        this.remoteEmergPermission = remoteEmergPermission;
    }

    public String getMcVideoUnConfirmedPull() {
        return mcVideoUnConfirmedPull;
    }

    public void setMcVideoUnConfirmedPull(String mcVideoUnConfirmedPull) {
        this.mcVideoUnConfirmedPull = mcVideoUnConfirmedPull;
    }

    public String getCommonContact() { return commonContact; }

    public void setCommonContact(String commonContact) { this.commonContact = commonContact; }
}
