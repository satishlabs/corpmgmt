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
@XmlType(name = "GetCorpOSMInfoListDetailsSoapReq", propOrder = { "corpId", "OSMListId", "inContextIdInfo" })
public class KnGetCorpOSMInfoListDetailsSoapReq {

	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;
	@XmlElement(name = "OSMListId", required = true, namespace = "")
	private String OSMListId;
	@XmlElement(name = "inContextIdInfo", required = true, namespace = "")
	private KnInContextIdInfo inContextIdInfo;
	
	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public String getOSMListId() {
		return OSMListId;
	}

	public void setOSMListId(String oSMListId) {
		OSMListId = oSMListId;
	}

	public KnInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
		this.inContextIdInfo = inContextIdInfo;
	}

	@Override
	public String toString() {
		return "KnGetCorpOSMInfoListDetailsSoapReq [corpId=" + corpId + ", OSMListId=" + OSMListId
				+ ", inContextIdInfo=" + inContextIdInfo + "]";
	}

}
