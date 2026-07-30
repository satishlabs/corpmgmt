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


public class KnJsonEmergencyDestination {
    @JsonProperty(value = "priDestination", required = false)
    @Schema(description = "Format: String; \n" +
            "Primary destination:-" +
            "Either Contact or GroupId; Max: 50 Char", required = false)
    private String priDestination;
    @JsonProperty(value = "secDestination", required = false)
    @Schema(description = "Format: String; \n" +
            "Secondary destination:-" +
            "Either Contact or GroupId; Max: 50 Char", required = false)
    private String secDestination;

    public String getPriDestination() {
        return priDestination;
    }

    public void setPriDestination(String priDestination) {
        this.priDestination = priDestination;
    }

    public String getSecDestination() {
        return secDestination;
    }

    public void setSecDestination(String secDestination) {
        this.secDestination = secDestination;
    }
}
