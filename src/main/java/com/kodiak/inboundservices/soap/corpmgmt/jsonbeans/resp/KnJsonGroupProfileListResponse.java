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
public class KnJsonGroupProfileListResponse extends KnStatusInfo {
	@JsonProperty(value = "grpProfileList", required = true)
	@Schema(description = "The group profile list")
	KnJsonGroupProfileList grpProfileList;

	@JsonProperty(value = "totalGrpProfiles", required = true)
	@Schema(description = "Total no.of group profile for the corp")
	String totalGrpProfilesCount;

	@JsonProperty(value = "totalGrpProfilesUnfiltered", required = false)
	@Schema(description = "Total no.of group profile in the corp without search filter")
	String totalGrpProfilesUnfilteredCount;

	public KnJsonGroupProfileList getGrpProfileList() {
		return grpProfileList;
	}

	public void setGrpProfileList(KnJsonGroupProfileList grpProfileList) {
		this.grpProfileList = grpProfileList;
	}

	public String getTotalGrpProfilesCount() { return totalGrpProfilesCount; }

	@Override
	public void setTotalGrpProfilesCount(String totalGrpProfilesCount) { this.totalGrpProfilesCount = totalGrpProfilesCount; }

	public String getTotalUnfilteredGrpProfilesCount() {
		return totalGrpProfilesUnfilteredCount;
	}

	public void setTotalGrpProfilesUnfilteredCount(String totalUnfilteredGrpProfilesCount) {
		this.totalGrpProfilesUnfilteredCount = totalUnfilteredGrpProfilesCount;
	}

	@Override
	public String toString() {
		return "KnJsonGroupProfileListResponse{" +
				"grpProfileList=" + grpProfileList +
				", totalGrpProfilesCount='" + totalGrpProfilesCount + '\'' +
				", totalUnfilteredGrpProfilesCount='" + totalGrpProfilesUnfilteredCount + '\'' +
				'}';
	}
}
