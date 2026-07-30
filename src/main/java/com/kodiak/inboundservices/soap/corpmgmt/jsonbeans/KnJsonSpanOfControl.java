/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Arrays;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSpanOfControl.java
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

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSpanOfControl {

    @JsonProperty(value = "spanInfo")
    @Schema(description = "List of Span Info")
    private KnJsonSpanInfo[] spanInfo;

    public KnJsonSpanInfo[] getSpanInfo() {
        return spanInfo;
    }

    public void setSpanInfo(KnJsonSpanInfo[] spanInfo) {
        if (spanInfo != null) {
            this.spanInfo = Arrays.copyOf(spanInfo, spanInfo.length);
        }
    }
}
