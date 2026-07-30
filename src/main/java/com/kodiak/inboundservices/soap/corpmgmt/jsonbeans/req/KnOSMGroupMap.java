/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OSMGroupMap", propOrder = { "OSMListId", "addedGroupIds", "removedGroupIds" })
public class KnOSMGroupMap {

	@XmlElement(name = "OSMListId", required = true, namespace = "")
	@JsonProperty(value="OSMListId")
	private String OSMListId;
	@XmlElement(name = "addedGroupIds", required = true, namespace = "")
	private KnStringArray addedGroupIds;
	@XmlElement(name = "removedGroupIds", required = true, namespace = "")
	private KnStringArray removedGroupIds;

	public String getOSMListId() {
		return OSMListId;
	}
	@JsonProperty(value="OSMListId")
	public void setOSMListId(String oSMListId) {
		OSMListId = oSMListId;
	}

	public KnStringArray getAddedGroupIds() {
		return addedGroupIds;
	}

	public void setAddedGroupIds(KnStringArray addedGroupIds) {
		this.addedGroupIds = addedGroupIds;
	}

	public KnStringArray getRemovedGroupIds() {
		return removedGroupIds;
	}

	public void setRemovedGroupIds(KnStringArray removedGroupIds) {
		this.removedGroupIds = removedGroupIds;
	}

	@Override
	public String toString() {
		return "KnOSMGroupMap [OSMListId=" + OSMListId + ", addedGroupIds=" + addedGroupIds + ", removedGroupIds="
				+ removedGroupIds + "]";
	}

}
