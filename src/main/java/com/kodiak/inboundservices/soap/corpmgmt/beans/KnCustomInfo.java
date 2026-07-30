/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by IntelliJ IDEA.
 * File name:   KnCustomData.java
 * Subsystem:
 * <p/>
 * Name                  Date           Release
 * -----------------    -----------     -------
 * Ajit Kumar           Nov 08, 2011     7.2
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

import java.util.Arrays;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "customInfo")
public class KnCustomInfo {

    //String to hold various Keys

    @XmlElement(required=false, name = "customData")
    private KnCustomData[] customData;

    /**
       * Getter method for the different customData
       *
       * @return array of KnCustomData
       */

    public KnCustomData[] getCustomData() {
        return customData;
    }

    /**
     * setter method for the  customData
     *
     * @param custData
     */

    public void setCustomData(KnCustomData[] custData) {
        if (custData != null) {
            this.customData = Arrays.copyOf(custData, custData.length);
    }
    }


    public String toString() {
        StringBuffer strBuffer = new StringBuffer();
        strBuffer.append("");
        if (customData != null) {
            for (KnCustomData info : customData) {
                strBuffer.append(info);
                strBuffer.append(", ");
            }
        }

        return strBuffer.toString();
    }
}
