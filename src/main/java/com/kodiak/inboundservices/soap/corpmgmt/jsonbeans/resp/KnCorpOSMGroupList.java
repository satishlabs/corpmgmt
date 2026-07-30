/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

public class KnCorpOSMGroupList {

	@JsonProperty(value = "OSMListId")
	private String OSMListId;
	@JsonProperty(value = "groupIds")
	private KnStringArray groupIds;
	
	public KnCorpOSMGroupList() {}

	public KnCorpOSMGroupList(String oSMListId, KnStringArray groupIds) {
		super();
		OSMListId = oSMListId;
		this.groupIds = groupIds;
	}

	public String getOSMListId() {
		return OSMListId;
	}

	@JsonProperty(value = "OSMListId")
	public void setOSMListId(String OSMListId) {
		this.OSMListId = OSMListId;
	}

	public KnStringArray getGroupIds() {
		return groupIds;
	}

	@JsonProperty(value = "groupIds")
	public void setGroupIds(KnStringArray groupIds) {
		this.groupIds = groupIds;
	}

	@Override
	public String toString() {
		return "KnCorpOSMGroupList [OSMListId=" + OSMListId + ", groupIds=" + groupIds + "]";
	}

}
