/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSubsEmergencyAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTargetMdnPermList;
import io.swagger.v3.oas.annotations.media.Schema;


/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonEmergencyAttributesResponse.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Dec 07, 2017                9.0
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

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonEmergencyAttributesResponse extends KnStatusInfo {
    @JsonProperty(value = "mdn", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = false)
    private String mdn;
    @JsonProperty(value ="subsEmergencyAttributes", required = false)
    @Schema(description = "Emergency Attributes of a MDN", required = false)
    private KnJsonSubsEmergencyAttributes subsEmergencyAttributes;

    public String getMdn() {
        return mdn;
    }

    @Override
    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public KnJsonSubsEmergencyAttributes getSubsEmergencyAttributes() {
        return subsEmergencyAttributes;
    }

    public void setSubsEmergencyAttributes(KnJsonSubsEmergencyAttributes subsEmergencyAttributes) {
        this.subsEmergencyAttributes = subsEmergencyAttributes;
    }
}
