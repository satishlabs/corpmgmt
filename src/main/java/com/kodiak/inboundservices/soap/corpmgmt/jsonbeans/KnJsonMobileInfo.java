/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonMobileInfo.java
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
import com.kodiak.common.resources.KnGDPRTemplate;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonMobileInfo {
    @JsonProperty(value = "mdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Mobile Directory Number\n" +
            "MSISDN should be in international format (CC + NPA + SN).\n" +
            "\n" +
            "If the MDN is sent without CC then MDN is normalized to international " +
            "format and then validated with the min and max values as indicated\n", required = true)
    private String mdn;

    @JsonProperty(value = "imei")
    @Schema(description = "Format: Hex Decimal; \n" +
            "International Mobile Equipment Identity.\n")
    private String imei;

    public KnJsonMobileInfo() {
    }

    public KnJsonMobileInfo(String mdn, String min) {
        this.mdn = mdn;
        this.imei = min;
    }

    /**
     * getter method for the MDN
     *
     * @return String mdn
     */
    public String getMdn() {
        return mdn;
    }

    /**
     * setter method for the MDN
     *
     * @param mdn String
     */
    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    /**
     * getter method for IMEI
     *
     * @return String IMEI
     */
    public String getImei() {
        return imei;
    }

    /**
     * setter method for IMEI
     *
     * @param imei String
     */
    public void setImei(String imei) {
        this.imei = imei;
    }

    public String toString() {
        StringBuffer strBuffer = new StringBuffer();

        strBuffer.append(" MDN - ").append(KnGDPRTemplate.mdn(mdn));
        strBuffer.append(", IMEI - ").append(imei);

        return strBuffer.toString();
    }
}
