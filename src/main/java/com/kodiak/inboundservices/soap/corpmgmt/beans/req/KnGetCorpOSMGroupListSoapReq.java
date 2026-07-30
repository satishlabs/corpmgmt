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
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetCorpOSMGroupListSoapReq", propOrder = { "corpId", "inContextIdInfo", "OSMListIds" })
public class KnGetCorpOSMGroupListSoapReq {

	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;
	@XmlElement(name = "inContextIdInfo", required = false, namespace = "")
	private KnInContextIdInfo inContextIdInfo;
	@XmlElement(name = "OSMListIds", required = true, namespace = "")
	private KnStringArray OSMListIds;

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

	public KnStringArray getOSMListIds() {
		return OSMListIds;
	}

	public void setOSMListIds(KnStringArray oSMListIds) {
		OSMListIds = oSMListIds;
	}

	@Override
	public String toString() {
		return "KnGetCorpOSMGroupListSoapReq [corpId=" + corpId + ", inContextIdInfo=" + inContextIdInfo
				+ ", OSMListIds=" + OSMListIds + "]";
	}

}
