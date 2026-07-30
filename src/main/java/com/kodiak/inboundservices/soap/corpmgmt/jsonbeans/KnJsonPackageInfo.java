/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonPackageInfo.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Feb 23, 2018                9.0+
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

public class KnJsonPackageInfo {
	@JsonProperty(value = "tierPkgId", required = false)
	private String tierPkgId;
	@JsonProperty(value = "addOnPkgId", required = false)
	private KnJsonAddonPackageInfo addOnPkgId;

	public String getTierPkgId() {
		return tierPkgId;
	}

	public void setTierPkgId(String tierPkgId) {
		this.tierPkgId = tierPkgId;
	}

	public KnJsonAddonPackageInfo getAddOnPkgId() {
		return addOnPkgId;
	}

	public void setAddOnPkgId(KnJsonAddonPackageInfo addOnPkgId) {
		this.addOnPkgId = addOnPkgId;
	}

	@Override
	public String toString() {
		return "KnJsonPackageInfo{" +
				"tierPkgId='" + tierPkgId + '\'' +
				", addOnPkgId=" + addOnPkgId +
				'}';
	}
}
