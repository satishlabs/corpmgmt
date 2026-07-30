/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import java.util.Arrays;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * ************************************************************************
 * <p>
 * File name:  KnFeatureBitInfoList.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             April 03, 2017                8.3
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
@XmlType(name = "featureBitInfoList")
public class KnFeatureBitInfoList {

    @XmlElement(required = false, name = "featureBitInfo")
    private KnFeatureBit[] featureBitInfo;

    public KnFeatureBit[] getFeatureBitInfo() {
        return featureBitInfo;
    }

    public void setFeatureBitInfo(KnFeatureBit[] featureBitInfo) {
        if (featureBitInfo != null) {
            this.featureBitInfo = Arrays.copyOf(featureBitInfo, featureBitInfo.length);
        }
    }

    public String toString() {
        StringBuilder strBuffer = new StringBuilder();
        strBuffer.append("");
        if (featureBitInfo != null) {
            for (KnFeatureBit info : featureBitInfo) {
                strBuffer.append(info);
                strBuffer.append(", ");
            }
        }

        return strBuffer.toString();
    }
}