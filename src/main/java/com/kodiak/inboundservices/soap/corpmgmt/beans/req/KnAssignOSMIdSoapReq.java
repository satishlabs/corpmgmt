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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnOSMGroupMap;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AssignOSMIdSoapReq", propOrder = { "corpId", "OSMIdMap", "inContextIdInfo" })
public class KnAssignOSMIdSoapReq {

	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;
	@XmlElement(name = "OSMIdMap", required = true, namespace = "")
	private KnOSMGroupMap OSMIdMap;
	@XmlElement(name = "inContextIdInfo", required = true, namespace = "")
	private KnInContextIdInfo inContextIdInfo;

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public KnOSMGroupMap getOSMIdMap() {
		return OSMIdMap;
	}

	public void setOSMIdMap(KnOSMGroupMap oSMIdMap) {
		OSMIdMap = oSMIdMap;
	}

	public KnInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
		this.inContextIdInfo = inContextIdInfo;
	}

	@Override
	public String toString() {
		return "KnAssignOSMIdSoapReq [corpId=" + corpId + ", OSMIdMap=" + OSMIdMap + ", inContextIdInfo="
				+ inContextIdInfo + "]";
	}

}
