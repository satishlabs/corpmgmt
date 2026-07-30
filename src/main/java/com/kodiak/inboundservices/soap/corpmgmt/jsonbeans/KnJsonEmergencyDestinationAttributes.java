/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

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

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;


public class KnJsonEmergencyDestinationAttributes {
    @JsonProperty(value = "emergDestType", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Destination Type:-" +
            "Allowed Value: 1 - User Selected Destination, 2 - Cat/Admin Configured Destination", required = true)
    private String emergDestType;
    @JsonProperty(value = "emergDestination", required = false)
    @Schema(description = "Format: Complex; \n" +
            "Emergency Destinations either contact or Group:-", required = false)
    private KnJsonEmergencyDestination emergDestination;

    public String getEmergDestType() {
        return emergDestType;
    }

    public void setEmergDestType(String emergDestType) {
        this.emergDestType = emergDestType;
    }

    public KnJsonEmergencyDestination getEmergDestination() {
        return emergDestination;
    }

    public void setEmergDestination(KnJsonEmergencyDestination emergDestination) {
        this.emergDestination = emergDestination;
    }
}
