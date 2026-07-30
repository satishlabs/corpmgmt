/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by asanjiv on 13/3/15.
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "customData", propOrder = {"key", "value"})
public class KnCustomData {

    //String to hold various Keys

    @XmlElement(required = true, name = "key")
    private String key;

    //String to hold various values

    @XmlElement(required = true, name = "value")
    private String value;

    /**
     * Getter method for the different Keys
     *
     * @return String of key
     */


    public String getKey() {
        return key;
    }

    /**
     * setter method for the key
     *
     * @param key String
     */

    public void setKey(String key) {
        this.key = key;
    }

    /**
     * Getter method for the value
     *
     * @return String of value
     */

    public String getValue() {
        return value;
    }

    /**
     * setter method for the value
     *
     * @param value String
     */

    public void setValue(String value) {
        this.value = value;
    }


    public String toString() {
        StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(" key - ").append(key);
        strBuffer.append(", value - ").append(value);
        return strBuffer.toString();
    }
}

