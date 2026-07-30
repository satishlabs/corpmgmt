/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonModifyGroupProfileInfo extends KnJsonGroupProfileInfo {
	@JsonProperty(value = "newGrpProfileName", required = false)
	@Schema(description = "Format: AlphaNumeric; \n" + "The newGrpProfileName of the group profile", required = true)
	private String newGrpProfileName;
	@JsonProperty(value = "grpProfileId", required = false)
	@Schema(description = "Format: Numeric; \n" + "The grpProfileId of the group profile", required = false)
	private String grpProfileId;
	public String getNewGrpProfileName() {
		return newGrpProfileName;
	}
	public void setNewGrpProfileName(String newGrpProfileName) {
		this.newGrpProfileName = newGrpProfileName;
	}
	public String getGrpProfileId() {
		return grpProfileId;
	}
	public void setGrpProfileId(String grpProfileId) {
		this.grpProfileId = grpProfileId;
	}
	@Override
	public String toString() {
		return super.toString()+"KnJsonModifyGroupProfileInfo [newGrpProfileName=" + newGrpProfileName + ", grpProfileId=" + grpProfileId
				+ "]";
	}

}
