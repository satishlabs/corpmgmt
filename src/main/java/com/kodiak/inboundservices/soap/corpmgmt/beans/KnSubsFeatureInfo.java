/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubsFeatureInfo", propOrder = { "tgScanningClientFeaturebit" })
public class KnSubsFeatureInfo {
	@XmlElement(name = "tgScanningClientFeaturebit", required = false, namespace = "")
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
