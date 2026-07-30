/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.common.commdto.response.KnXDMCorpOSMInfoRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

public class KnCorpOSMInfoListResponse extends KnStatusInfo {

	@JsonProperty(value = "OSMListInfo")
	private Set<KnXDMCorpOSMInfoRespDTO> OSMListInfo;
	@JsonProperty(value = "count")
	private String count;

	public Set<KnXDMCorpOSMInfoRespDTO> getOSMListInfo() {
		return OSMListInfo;
	}
	@JsonProperty(value = "OSMListInfo")
	public void setOSMListInfo(Set<KnXDMCorpOSMInfoRespDTO> oSMListInfo) {
		OSMListInfo = oSMListInfo;
	}

	public String getCount() {
		return count;
	}
	@JsonProperty(value = "count")
	public void setCount(String count) {
		this.count = count;
	}

	@Override
	public String toString() {
		return "KnCorpOSMInfoListResponse [OSMListInfo=" + OSMListInfo + ", count=" + count + "]";
	}

}
