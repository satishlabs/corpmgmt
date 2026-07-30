/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import java.util.Set;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnOSMInfoDTO;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CreateCorpOSMInfoSoapReq", propOrder = { "corpId", "inContextIdInfo", "OSMListName",
		"OSMMsgInfo", "defaultValue" })
public class KnCreateCorpOSMInfoSoapReq {

	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;
	@XmlElement(name = "inContextIdInfo", required = false, namespace = "")
	private KnInContextIdInfo inContextIdInfo;
	@XmlElement(name = "OSMListName", required = true, namespace = "")
	private String OSMListName;
	@XmlElement(name = "OSMMsgInfo", required = true, namespace = "")
	private Set<KnOSMInfoDTO> OSMMsgInfo;
	@XmlElement(name = "defaultValue", required = true, namespace = "")
	private String defaultValue;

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

	public String getOSMListName() {
		return OSMListName;
	}

	public void setOSMListName(String oSMListName) {
		OSMListName = oSMListName;
	}

	public Set<KnOSMInfoDTO> getOSMMsgInfo() {
		return OSMMsgInfo;
	}

	public void setOSMMsgInfo(Set<KnOSMInfoDTO> oSMMsgInfo) {
		OSMMsgInfo = oSMMsgInfo;
	}

	public String getDefaultValue() {
		return defaultValue;
	}

	public void setDefaultValue(String defaultValue) {
		this.defaultValue = defaultValue;
	}

	@Override
	public String toString() {
		return "KnCreateCorpOSMInfoSoapReq [corpId=" + corpId + ", inContextIdInfo=" + inContextIdInfo
				+ ", OSMListName=" + OSMListName + ", OSMMsgInfo=" + OSMMsgInfo + ", defaultValue=" + defaultValue + "]";
	}

}
