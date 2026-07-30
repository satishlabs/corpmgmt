/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

public class KnCorpOSMListDetails {

	private String OSMListName;
	private String OSMListId;
	@JsonProperty(value = "default")
	private String isDefault;
	private Set<KnOSMInfo> OSMMsgInfo;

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

	public String getIsDefault() {
		return isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public Set<KnOSMInfo> getOSMMsgInfo() {
		return OSMMsgInfo;
	}

	public void setOSMMsgInfo(Set<KnOSMInfo> oSMMsgInfo) {
		OSMMsgInfo = oSMMsgInfo;
	}

	@Override
	public String toString() {
		return "KnCorpOSMListDetails [OSMListName=" + OSMListName + ", OSMListId=" + OSMListId + ", isDefault="
				+ isDefault + ", OSMMsgInfo=" + OSMMsgInfo + "]";
	}

}
