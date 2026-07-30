/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubsFeatureInfo.java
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
public class KnJsonSubsFeatureInfo {
	@JsonProperty(value ="tgScanningClientFeaturebit")
	@Schema(description = "Format: Numeric; \n" +
			"Indicates if Client Scanning bit is enabled.\n" +
			"0 – disabled\n" +
			"1 – enabled\n")
	String tgScanningClientFeaturebit;

	public String getTgScanningClientFeaturebit() {
		return tgScanningClientFeaturebit;
	}

	public void setTgScanningClientFeaturebit(String tgScanningClientFeaturebit) {
		this.tgScanningClientFeaturebit = tgScanningClientFeaturebit;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("KnSubsFeatureInfo [tgScanningClientFeaturebit=").append(tgScanningClientFeaturebit).append("]");
		return builder.toString();
	}
}
