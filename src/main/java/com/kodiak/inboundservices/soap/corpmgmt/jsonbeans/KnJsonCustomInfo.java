/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonCustomInfo.java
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


import java.util.Arrays;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCustomInfo {

    //String to hold various Keys

    @JsonProperty(value = "customData")
    @Schema(description = "This is applicable only when any customer’s related " +
            "information is required to be provided")
    private KnJsonCustomData[] customData;

    /**
       * Getter method for the different customData
       *
       * @return array of KnCustomData
       */

    public KnJsonCustomData[] getCustomData() {
        return customData;
    }

    /**
     * setter method for the  customData
     *
     * @param custData
     */

    public void setCustomData(KnJsonCustomData[] custData) {
        if (custData != null) {
            this.customData = Arrays.copyOf(custData, custData.length);
    }
    }


    public String toString() {
        StringBuffer strBuffer = new StringBuffer();
        strBuffer.append("");
        if (customData != null) {
            for (KnJsonCustomData info : customData) {
                strBuffer.append(info);
                strBuffer.append(", ");
            }
        }

        return strBuffer.toString();
    }
}
