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
@XmlType(name = "CampGroupList", propOrder = { "campGroup" })
public class KnCampGroupList {
	
	@XmlElement(name = "campGroup", required = false, namespace = "")
	private KnCampGroup campGroup[];

	public KnCampGroup[] getCampGroup() {
		return campGroup;
	}

	public void setCampGroup(KnCampGroup[] campGroup) {
		this.campGroup = campGroup;
	}

}
