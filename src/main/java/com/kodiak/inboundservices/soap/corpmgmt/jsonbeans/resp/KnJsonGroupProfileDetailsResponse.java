/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupProfileDetailsResponse extends KnStatusInfo {
	@JsonProperty(value = "grpProfileDetails", required = true)
	@Schema(description = "The group profile details")
	KnJsonGroupProfile grpProfileDetails;

	public KnJsonGroupProfile getGrpProfileDetails() {
		return grpProfileDetails;
	}

	public void setGrpProfileDetails(KnJsonGroupProfile grpProfileDetails) {
		this.grpProfileDetails = grpProfileDetails;
	}

	@Override
	public String toString() {
		return "KnJsonGroupProfileDetailsResponse [grpProfileDetails=" + grpProfileDetails + "]";
	}

	
	
}
