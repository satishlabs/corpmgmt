/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonCampGroupListResponse.java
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

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonCampGroupList;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCampGroupListResponse extends KnStatusInfo {

    @JsonProperty(value = "campGroupList")
    @Schema(description = "The list of Groups part of the  scan list")
    private KnJsonCampGroupList campGroupList;

    @JsonProperty(value = "mode", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The scan mode of the scanlist.\n" +
            "0 – disabled\n" +
            "1 – enabled\n", required = true)
    private String mode;

    @JsonProperty(value = "scanningEnabled")
    @Schema(description = "Format: Numeric; \n" +
            "This is to indicate the scanlist feature supports:-\n" +
            "1 – Server\n" +
            "2 – Client \n")
	private String scanningEnabled;

    public KnJsonCampGroupList getCampGroupList() {
        return campGroupList;
    }

    public void setCampGroupList(KnJsonCampGroupList campGroupList) {
        this.campGroupList = campGroupList;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

	public String getScaningEnabled() {
		return scanningEnabled;
	}

	public void setScanningEnabled(String scanningEnabled) {
		this.scanningEnabled = scanningEnabled;
	}

}
