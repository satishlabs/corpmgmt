/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import java.util.Arrays;

/**
 * ************************************************************************
 * <p>
 * File name:  KnAddonPackageInfo.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Feb 23, 2018                9.0+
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
public class KnAddonPackageInfo {
	
    @XmlElement(name = "value")
    private String[] type;

    /**
     * Getter method for the different Roaming Types
     *
     * @return String[] of type
     */
    public String[] getType() {
        return type;
    }

    /**
     * setter method for the different Roaming Types
     *
     * @param types String[]
     */
    public void setType(String[] types) {
        if (types != null) {
            this.type = Arrays.copyOf(types, types.length);
    }
    }

    public String toString() {
        StringBuffer strBuffer = new StringBuffer();
        strBuffer.append("");
        if(type !=null){
        for (String str : type) {
            strBuffer.append(str);
          //  strBuffer.append(", ");
        }
        }

        return strBuffer.toString();
    }

}
