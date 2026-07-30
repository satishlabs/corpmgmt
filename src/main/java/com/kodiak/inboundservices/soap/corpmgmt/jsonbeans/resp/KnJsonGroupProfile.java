/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;


import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupProfile {
	@JsonProperty(value = "grpProfileId")
	private String grpProfileId;
	@JsonProperty(value = "grpCount")
	private String grpCount;
	@JsonProperty(value = "grpProfileName")
	private String grpProfileName;
	@JsonProperty(value = "grpType")
	private String grpType;
	@JsonProperty(value = "grpAvatar")
	private String grpAvatar;
	@JsonProperty(value = "grpServiceType")
	private String grpServiceType;
	@JsonProperty(value = "grpOSMListId")
	private String grpOSMListId;
	@JsonProperty(value = "audioCutIn")
	private String audioCutIn;
	@JsonProperty(value = "mcxGroup")
	private String mcxGroup;
	@JsonProperty(value = "overrideDND")
	private String overrideDND;
	@JsonProperty(value = "grpShared")
	private String grpShared;
	@JsonProperty(value = "grpSharedCorpList")
	private List<KnJsonGrpSharedCorpInfo> grpSharedCopList;
	@JsonProperty(value = "grpOwnerCorpId")
	private String grpOwnerCorpId;
	@JsonProperty(value = "grpOwnerExtCorpId")
	private String grpOwnerExtCorpId;
	@JsonProperty(value = "ugwInterop")
	private String ugwInterop;

	public void setGrpProfileId(String grpProfileId) {
		this.grpProfileId = grpProfileId;
	}

	public void setGrpCount(String grpCount) {
		this.grpCount = grpCount;
	}

	public void setGrpProfileName(String grpProfileName) {
		this.grpProfileName = grpProfileName;
	}

	public void setGrpType(String grpType) {
		this.grpType = grpType;
	}

	public void setGrpAvatar(String grpAvatar) {
		this.grpAvatar = grpAvatar;
	}

	public void setGrpServiceType(String grpServiceType) {
		this.grpServiceType = grpServiceType;
	}

	public void setGrpOSMListId(String grpOSMListId) {
		this.grpOSMListId = grpOSMListId;
	}

	public void setAudioCutIn(String audioCutIn) {
		this.audioCutIn = audioCutIn;
	}

	public void setMcxGroup(String mcxGroup) {
		this.mcxGroup = mcxGroup;
	}

	public String getGrpProfileId() {
		return grpProfileId;
	}

	public String getGrpCount() {
		return grpCount;
	}

	public String getGrpProfileName() {
		return grpProfileName;
	}

	public String getGrpType() {
		return grpType;
	}

	public String getGrpAvatar() {
		return grpAvatar;
	}

	public String getGrpServiceType() {
		return grpServiceType;
	}

	public String getGrpOSMListId() {
		return grpOSMListId;
	}

	public String getAudioCutIn() {
		return audioCutIn;
	}

	public String getMcxGroup() {
		return mcxGroup;
	}

	public String getOverrideDND() { return overrideDND; }

	public void setOverrideDND(String overrideDND) { this.overrideDND = overrideDND; }

	public String getGrpShared() { return grpShared; }

	public void setGrpShared(String grpShared) { this.grpShared = grpShared; }

	public List<KnJsonGrpSharedCorpInfo> getGrpSharedCopList() { return grpSharedCopList; }

	public void setGrpSharedCopList(List<KnJsonGrpSharedCorpInfo> grpSharedCopList) { this.grpSharedCopList = grpSharedCopList; }

	public String getGrpOwnerCorpId() { return grpOwnerCorpId; }

	public void setGrpOwnerCorpId(String grpOwnerCorpId) { this.grpOwnerCorpId = grpOwnerCorpId; }

	public String getGrpOwnerExtCorpId() { return grpOwnerExtCorpId; }

	public void setGrpOwnerExtCorpId(String grpOwnerExtCorpId) { this.grpOwnerExtCorpId = grpOwnerExtCorpId; }

	public String getUgwInterop() {
		return ugwInterop;
	}

	public void setUgwInterop(String ugwInterop) {
		this.ugwInterop = ugwInterop;
	}

	@Override
	public String toString() {
		return "KnJsonGroupProfile{" +
				"grpProfileId='" + grpProfileId + '\'' +
				", grpCount='" + grpCount + '\'' +
				", grpProfileName='" + grpProfileName + '\'' +
				", grpType='" + grpType + '\'' +
				", grpAvatar='" + grpAvatar + '\'' +
				", grpServiceType='" + grpServiceType + '\'' +
				", grpOSMListId='" + grpOSMListId + '\'' +
				", audioCutIn='" + audioCutIn + '\'' +
				", mcxGroup='" + mcxGroup + '\'' +
				", overrideDND='" + overrideDND + '\'' +
				", grpShared='" + grpShared + '\'' +
				", grpSharedCopList=" + grpSharedCopList +
				", grpOwnerCorpId='" + grpOwnerCorpId + '\'' +
				", grpOwnerExtCorpId='" + grpOwnerExtCorpId + '\'' +
				", ugwInterop='" + ugwInterop + '\'' +
				'}';
	}
}
