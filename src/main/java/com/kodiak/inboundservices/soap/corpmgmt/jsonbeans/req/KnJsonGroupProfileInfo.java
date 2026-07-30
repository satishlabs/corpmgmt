/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;

import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Arrays;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupProfileInfo {

	@JsonProperty(value = "grpProfileName", required = true)
	@Schema(description = "Format: AlphaNumeric; \n" + "The grpProfileName of the group profile", required = true)
	private String grpProfileName;

	@JsonProperty(value = "grpType", required = false)
	@Schema(description = "Format: Numeric; \n" + "The grpType of the group profile", required = false)
	private String grpType;

	@JsonProperty(value = "grpAvatar", required = false)
	@Schema(description = "Format: Numeric; \n" + "The grpAvatar of the group profile", required = false)
	private String grpAvatar;

	@JsonProperty(value = "grpServiceType", required = false)
	@Schema(description = "Format: Numeric; \n" + "The grpServiceType of the group profile", required = false)
	private String grpServiceType;

	@JsonProperty(value = "grpOSMListId", required = false)
	@Schema(description = "Format: Numeric; \n" + "The grpOSMListId of the group profile", required = false)
	private String grpOSMListId;

	@JsonProperty(value = "audioCutIn", required = false)
	@Schema(description = "Format: Numeric; \n" + "The audioCutIn of the group profile", required = false)
	private String audioCutIn;

	@JsonProperty(value = "mcxGroup", required = false)
	@Schema(description = "Format: Numeric; \n" + "The mcxGroup of the group profile", required = false)
	private String mcxGroup;

	@JsonProperty(value = "overrideDND", required = false)
	@Schema(description = "Format: Numeric; \n" + "The overrideDND of the group profile", required = false)
	private String overrideDND;

	@JsonProperty(value = "grpShared", required = false)
	@Schema(description = "Format: Numeric; \n" + "created groups with this profile are shared with other corporate or not", required = false)
	private String grpShared;

	@JsonProperty(value = "grpSharedCorpList", required = false)
	@Schema(description = "Format: Complex Type; \n" + "shared corporate information", required = false)
	private List<KnJsonGrpSharedCorpInfo> grpSharedCopList;

	@JsonProperty(value = "ugwInterop", required = false)
	@Schema(description = "Format: Numeric; \n" + "The User gateway flag which is a 0 based bitset value. " +
			"001 (1)- PTT Interop Enabled, 010 (2)- Data Interop Enabled, 100 (4)- Video Interop Enabled, " +
			"111 (7)- All the above features are enabled", required = false)
	private String ugwInterop;

	public String getGrpProfileName() {
		return grpProfileName;
	}

	public void setGrpProfileName(String grpProfileName) {
		this.grpProfileName = grpProfileName;
	}

	public String getGrpType() {
		return grpType;
	}

	public void setGrpType(String grpType) {
		this.grpType = grpType;
	}

	public String getGrpAvatar() {
		return grpAvatar;
	}

	public void setGrpAvatar(String grpAvatar) {
		this.grpAvatar = grpAvatar;
	}

	public String getGrpServiceType() {
		return grpServiceType;
	}

	public void setGrpServiceType(String grpServiceType) {
		this.grpServiceType = grpServiceType;
	}

	public String getGrpOSMListId() {
		return grpOSMListId;
	}

	public void setGrpOSMListId(String grpOSMListId) {
		this.grpOSMListId = grpOSMListId;
	}

	public String getAudioCutIn() {
		return audioCutIn;
	}

	public void setAudioCutIn(String audioCutIn) {
		this.audioCutIn = audioCutIn;
	}

	public String getMcxGroup() {
		return mcxGroup;
	}

	public void setMcxGroup(String mcxGroup) {
		this.mcxGroup = mcxGroup;
	}

	public String getOverrideDND() { return overrideDND; }

	public void setOverrideDND(String overrideDND) { this.overrideDND = overrideDND; }

	public String getGrpShared() { return grpShared; }

	public void setGrpShared(String grpShared) { this.grpShared = grpShared; }

	public List<KnJsonGrpSharedCorpInfo> getGrpSharedCopList() { return grpSharedCopList; }

	public void setGrpSharedCopList(List<KnJsonGrpSharedCorpInfo> grpSharedCopList) { this.grpSharedCopList = grpSharedCopList; }

	public String getUgwInterop() {
		return ugwInterop;
	}

	public void setUgwInterop(String ugwInterop) {
		this.ugwInterop = ugwInterop;
	}

	@Override
	public String toString() {
		return "KnJsonGroupProfileInfo{" +
				"grpProfileName='" + grpProfileName + '\'' +
				", grpType='" + grpType + '\'' +
				", grpAvatar='" + grpAvatar + '\'' +
				", grpServiceType='" + grpServiceType + '\'' +
				", grpOSMListId='" + grpOSMListId + '\'' +
				", audioCutIn='" + audioCutIn + '\'' +
				", mcxGroup='" + mcxGroup + '\'' +
				", overrideDND='" + overrideDND + '\'' +
				", grpShared='" + grpShared + '\'' +
				", grpSharedCopList=" + grpSharedCopList +
				", ugwInterop=" + ugwInterop +
				'}';
	}
}
