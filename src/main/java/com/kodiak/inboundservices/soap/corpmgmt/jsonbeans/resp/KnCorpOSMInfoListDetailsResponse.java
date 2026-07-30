/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.common.commdto.response.KnXDMCorpOSMInfoRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

public class KnCorpOSMInfoListDetailsResponse extends KnStatusInfo {

	@JsonProperty(value = "OSMListDetails")
	private KnXDMCorpOSMInfoRespDTO OSMListDetails;

	public KnXDMCorpOSMInfoRespDTO getOSMListDetails() {
		return OSMListDetails;
	}
	@JsonProperty(value = "OSMListDetails")
	public void setOSMListDetails(KnXDMCorpOSMInfoRespDTO oSMListDetails) {
		OSMListDetails = oSMListDetails;
	}

	@Override
	public String toString() {
		return "KnCorpOSMInfoListDetailsResponse [OSMListDetails=" + OSMListDetails + "]";
	}

}
