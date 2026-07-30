/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubsStatusInfo.java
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
public class KnJsonSubsStatusInfo  {

//String to hold the PoC Status

    @JsonProperty(value = "poCStatus", required = true)
    @Schema(description = "poCStatus", required = true)
    private String poCStatus;
    @JsonProperty(value = "poCStatusAU", required = true)
    @Schema(description = "serviceAuthStatus set by Auth User", required = true)
    private String poCStatusAU;
    @JsonProperty(value = "poCStatusOP", required = true)
    @Schema(description = "serviceAuthStatus set by Operator", required = true)
    private String poCStatusOP;

    public String getPoCStatus() {
        return poCStatus;
    }

    public void setPoCStatus(String poCStatus) {
        this.poCStatus = poCStatus;
    }

    public String getPoCStatusAU() {
        return poCStatusAU;
    }

    public void setPoCStatusAU(String poCStatusAU) {
        this.poCStatusAU = poCStatusAU;
    }

    public String getPoCStatusOP() {
        return poCStatusOP;
    }

    public void setPoCStatusOP(String poCStatusOP) {
        this.poCStatusOP = poCStatusOP;
    }

    @Override
    public String toString() {
        return "KnJsonSubsStatusInfo{" +
                "poCStatus='" + poCStatus + '\'' +
                ", poCStatusAU='" + poCStatusAU + '\'' +
                ", poCStatusOP='" + poCStatusOP + '\'' +
                '}';
    }
}