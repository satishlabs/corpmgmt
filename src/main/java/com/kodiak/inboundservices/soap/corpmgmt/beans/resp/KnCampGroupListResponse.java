/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCampGroupList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubscriberScanListResponse", propOrder = { "campGroupList", "mode", "scanningEnabled" })
public class KnCampGroupListResponse extends KnStatusInfo {

    @XmlElement(name = "campGroupList", required = false)
    private KnCampGroupList campGroupList;

    @XmlElement(name = "mode", required = false)
    private String mode;

	@XmlElement(name = "scanningEnabled", required = false)
	private String scanningEnabled;

    public KnCampGroupList getCampGroupList() {
        return campGroupList;
    }

    public void setCampGroupList(KnCampGroupList campGroupList) {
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
