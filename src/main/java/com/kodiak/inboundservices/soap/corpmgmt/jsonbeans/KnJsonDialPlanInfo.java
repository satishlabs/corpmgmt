/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonDialPlanInfo.java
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
public class KnJsonDialPlanInfo {

    @JsonProperty(value = "countryCode", required = true)
    @Schema(description = "The Country Code", required = true)
    private String countryCode;
    @JsonProperty(value = "nationalPrefix", required = true)
    @Schema(description = "The National Prefix", required = true)
    private String nationalPrefix;
    @JsonProperty(value = "intlPrefix", required = true)
    @Schema(description = "The International Prefix", required = true)
    private String intlPrefix;

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getNationalPrefix() {
        return nationalPrefix;
    }

    public void setNationalPrefix(String nationalPrefix) {
        this.nationalPrefix = nationalPrefix;
    }

    public String getIntlPrefix() {
        return intlPrefix;
    }

    public void setIntlPrefix(String intlPrefix) {
        this.intlPrefix = intlPrefix;
    }
}
