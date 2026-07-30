/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonCustomData.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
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

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCustomData {

    //String to hold various Keys

    @JsonProperty(value ="key", required = true)
    @Schema(description = "Parameter name for the subscribers additional information to indicate FAN or BAN. Below strings will be used for:-\n" +
            "FAN ID : INT_FAN_ID; \n" +
            "BAN ID : INT_BAN_ID\n", required = true)
    private String key;

    //String to hold various values

    @JsonProperty(value ="value", required = true)
    @Schema(description = "Value of the parameter", required = true)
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

