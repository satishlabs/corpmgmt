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
@XmlType(name = "UpdateCorpOSMInfoSoapReq", propOrder = { "corpId", "inContextIdInfo", "OSMListName", "OSMListId",
		"addedOSMMsgList", "modifiedOSMMsgList", "removedOSMMsgList", "defaultValue" })
public class KnUpdateCorpOSMInfoSoapReq {

	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;
	@XmlElement(name = "inContextIdInfo", required = false, namespace = "")
	private KnInContextIdInfo inContextIdInfo;
	@XmlElement(name = "OSMListName", required = true, namespace = "")
	private String OSMListName;
	@XmlElement(name = "OSMListId", required = true, namespace = "")
	private String OSMListId;
	@XmlElement(name = "addedOSMMsgList", required = false, namespace = "")
	private Set<KnOSMInfoDTO> addedOSMMsgList;
	@XmlElement(name = "modifiedOSMMsgList", required = false, namespace = "")
	private Set<KnOSMInfoDTO> modifiedOSMMsgList;
	@XmlElement(name = "removedOSMMsgList", required = false, namespace = "")
	private Set<KnOSMInfoDTO> removedOSMMsgList;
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

	public String getOSMListId() {
		return OSMListId;
	}

	public void setOSMListId(String oSMListId) {
		OSMListId = oSMListId;
	}

	public Set<KnOSMInfoDTO> getAddedOSMMsgList() {
		return addedOSMMsgList;
	}

	public void setAddedOSMMsgList(Set<KnOSMInfoDTO> addedOSMMsgList) {
		this.addedOSMMsgList = addedOSMMsgList;
	}

	public Set<KnOSMInfoDTO> getModifiedOSMMsgList() {
		return modifiedOSMMsgList;
	}

	public void setModifiedOSMMsgList(Set<KnOSMInfoDTO> modifiedOSMMsgList) {
		this.modifiedOSMMsgList = modifiedOSMMsgList;
	}

	public Set<KnOSMInfoDTO> getRemovedOSMMsgList() {
		return removedOSMMsgList;
	}

	public void setRemovedOSMMsgList(Set<KnOSMInfoDTO> removedOSMMsgList) {
		this.removedOSMMsgList = removedOSMMsgList;
	}

	public String getDefaultValue() {
		return defaultValue;
	}

	public void setDefaultValue(String defaultValue) {
		this.defaultValue = defaultValue;
	}

	@Override
	public String toString() {
		return "KnUpdateCorpOSMInfoSoapReq [corpId=" + corpId + ", inContextIdInfo=" + inContextIdInfo
				+ ", OSMListName=" + OSMListName + ", OSMListId=" + OSMListId + ", addedOSMMsgList=" + addedOSMMsgList
				+ ", modifiedOSMMsgList=" + modifiedOSMMsgList + ", removedOSMMsgList=" + removedOSMMsgList
				+ ", defaultValue=" + defaultValue + "]";
	}

}
