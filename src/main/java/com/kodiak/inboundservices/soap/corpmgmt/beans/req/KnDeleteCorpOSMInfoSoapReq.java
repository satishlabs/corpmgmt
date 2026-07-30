/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeleteCorpOSMInfoSoapReq", propOrder = { "corpId", "inContextIdInfo",
		"OSMListId" })
public class KnDeleteCorpOSMInfoSoapReq {

	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;
	@XmlElement(name = "inContextIdInfo", required = false, namespace = "")
	private KnInContextIdInfo inContextIdInfo;
	@XmlElement(name = "OSMListId", required = true, namespace = "")
	private String OSMListId;
	
	public KnDeleteCorpOSMInfoSoapReq() {}

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public KnInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
		this.inContextIdInfo = inContextIdInfo;
	}

	public String getOSMListId() {
		return OSMListId;
	}

	public void setOSMListId(String oSMListId) {
		OSMListId = oSMListId;
	}

	@Override
	public String toString() {
		return "KnDeleteCorpOSMInfoSoapReq [corpId=" + corpId + ", inContextIdInfo=" + inContextIdInfo + ", OSMListId="
				+ OSMListId + "]";
	}

}
