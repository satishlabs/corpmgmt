/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

public class KnCorpOSMGroupListResponse extends KnStatusInfo {

	@JsonProperty(value = "OSMIdListMap")
	private List<KnCorpOSMGroupList> OSMIdListMap;

	public List<KnCorpOSMGroupList> getOSMIdListMap() {
		return OSMIdListMap;
	}
	@JsonProperty(value = "OSMIdListMap")
	public void setOSMIdListMap(List<KnCorpOSMGroupList> oSMIdListMap) {
		OSMIdListMap = oSMIdListMap;
	}

	@Override
	public String toString() {
		return "KnCorpOSMGroupListResponse [OSMIdListMap=" + OSMIdListMap + "]";
	}

}
