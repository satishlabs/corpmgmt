/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;

/**
 * ************************************************************************
 * <p>
 * File name:  KnPackageInfo.java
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

@XmlAccessorType(XmlAccessType.FIELD)
public class KnPackageInfo {
	@XmlElement(required = false, name = "tierPkgId")
	private String tierPkgId;
	@XmlElement(required = false, name = "addOnPkgId")
	private KnAddonPackageInfo addOnPkgId;

	public String getTierPkgId() {
		return tierPkgId;
	}



	public void setTierPkgId(String tierPkgId) {
		this.tierPkgId = tierPkgId;
	}



	public KnAddonPackageInfo getAddOnPkgId() {
		return addOnPkgId;
	}



	public void setAddOnPkgId(KnAddonPackageInfo addOnPkgId) {
		this.addOnPkgId = addOnPkgId;
	}



	@Override
	public String toString() {
		StringBuffer strBuffer = new StringBuffer();
		strBuffer.append(" tierPkgId - ").append(tierPkgId).
		append(", addOnPkgId - ").append(addOnPkgId);

		return strBuffer.toString();
	}

}
