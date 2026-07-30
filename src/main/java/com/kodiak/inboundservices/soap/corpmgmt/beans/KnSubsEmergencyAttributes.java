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
import java.util.Set;

/**
 * ************************************************************************
 * <p>
 * File name:  KnSubsEmergencyAttributes.java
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
@XmlType(name = "SubsEmergencyAttributes", propOrder = {"emergInitPermission", "emergDestAttributes",
        "emergCallType", "emergCancelPermission", "emergOriginBitSet", "emergTermBitSet",
        "emergLMRBehavior"/*,"emergDestAttributesset"*/, "emergConfigTimer"})
public class KnSubsEmergencyAttributes {
    @XmlElement(name = "emergInitPermission", required = false, namespace = "")
    private String emergInitPermission;
    @XmlElement(name = "emergDestAttributes", required = true, namespace = "")
    private KnEmergencyDestinationAttributes emergDestAttributes;
    @XmlElement(name = "emergCallType", required = true, namespace = "")
    private String emergCallType;
    @XmlElement(name = "emergCancelPermission", required = true, namespace = "")
    private String emergCancelPermission;
    @XmlElement(name = "emergOriginBitSet", required = false, namespace = "")
    private String emergOriginBitSet;
    @XmlElement(name = "emergTermBitSet", required = false, namespace = "")
    private String emergTermBitSet;
    @XmlElement(name = "emergLMRBehavior", required = false, namespace = "")
    private String emergLMRBehavior;
   /* @XmlElement(name = "emergDestAttributesset", required = true)
    private Set<KnEmergencyDestinationAttributes> emergDestAttributesset;*/
    @XmlElement(name = "emergConfigTimer", required = false, namespace = "")
    private String emergConfigTimer;

    public String getEmergInitPermission() {
        return emergInitPermission;
    }

    public void setEmergInitPermission(String emergInitPermission) {
        this.emergInitPermission = emergInitPermission;
    }

    public KnEmergencyDestinationAttributes getEmergDestAttributes() {
        return emergDestAttributes;
    }

    public void setEmergDestAttributes(KnEmergencyDestinationAttributes emergDestAttributes) {
        this.emergDestAttributes = emergDestAttributes;
    }

    public String getEmergCallType() {
        return emergCallType;
    }

    public void setEmergCallType(String emergCallType) {
        this.emergCallType = emergCallType;
    }

    public String getEmergCancelPermission() {
        return emergCancelPermission;
    }

    public void setEmergCancelPermission(String emergCancelPermission) {
        this.emergCancelPermission = emergCancelPermission;
    }

    public String getEmergOriginBitSet() {
        return emergOriginBitSet;
    }

    public void setEmergOriginBitSet(String emergOriginBitSet) {
        this.emergOriginBitSet = emergOriginBitSet;
    }

    public String getEmergTermBitSet() {
        return emergTermBitSet;
    }

    public void setEmergTermBitSet(String emergTermBitSet) {
        this.emergTermBitSet = emergTermBitSet;
    }

    public String getEmergLMRBehavior() {
        return emergLMRBehavior;
    }

    public void setEmergLMRBehavior(String emergLMRBehavior) {
        this.emergLMRBehavior = emergLMRBehavior;
    }

   /* public Set<KnEmergencyDestinationAttributes> getEmergDestAttributesset() {
        return emergDestAttributesset;
    }

    public void setEmergDestAttributesset(Set<KnEmergencyDestinationAttributes> emergDestAttributesset) {
        this.emergDestAttributesset = emergDestAttributesset;
    }*/

   public String getEmergConfigTimer() {
       return emergConfigTimer;
   }

    public void setEmergConfigTimer(String emergConfigTimer) {
        this.emergConfigTimer = emergConfigTimer;
    }

}
