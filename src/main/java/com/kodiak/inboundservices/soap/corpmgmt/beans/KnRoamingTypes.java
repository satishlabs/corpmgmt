/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by IntelliJ IDEA.
 * File name:   KnRoamingTypes.java
 * Subsystem:
 * <p/>
 * Name                  Date           Release
 * -----------------    -----------     -------
 * Ravi Shanker .P       Nov 26, 2010     7.0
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
@XmlType(name = "roamingTypes")
public class KnRoamingTypes {

    //String to hold various Roaming Types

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
