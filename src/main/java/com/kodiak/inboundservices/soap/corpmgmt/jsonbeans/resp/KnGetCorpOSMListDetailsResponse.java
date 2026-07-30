/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

public class KnGetCorpOSMListDetailsResponse extends KnStatusInfo {

	private KnCorpOSMListDetails OSMListDetails;

	public KnCorpOSMListDetails getOSMListDetails() {
		return OSMListDetails;
	}

	public void setOSMListDetails(KnCorpOSMListDetails oSMListDetails) {
		OSMListDetails = oSMListDetails;
	}

	@Override
	public String toString() {
		return "KnGetCorpOSMListDetailsResponse [OSMListDetails=" + OSMListDetails + "]";
	}

}
