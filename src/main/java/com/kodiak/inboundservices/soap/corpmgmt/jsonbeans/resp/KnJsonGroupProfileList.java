/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupProfileList  {
	@JsonProperty(value = "grpProfileDetails", required = true)
	@Schema(description = "The group profile details")
	List<KnJsonGroupProfile> grpProfileDetails;

	public List<KnJsonGroupProfile> getGrpProfileDetails() {
		return grpProfileDetails;
	}

	public void setGrpProfileDetails(List<KnJsonGroupProfile> grpProfileDetails) {
		this.grpProfileDetails = grpProfileDetails;
	}

	@Override
	public String toString() {
		return "KnJsonGroupProfileList [grpProfileDetails=" + grpProfileDetails + "]";
	}

	
	
}
