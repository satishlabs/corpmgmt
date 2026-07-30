/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;

public class KnUpdateCorpOSMInfo {

	private String corpId;
	private final KnJsonInContextIdInfo inContextIdInfo;
	@JsonProperty(value = "OSMListName")
	private String OSMListName;
	@JsonProperty(value = "OSMListId")
	private String OSMListId;
	@JsonProperty(value = "addedOSMMsgList")
	private final Set<KnOSMInfoDTO> addedOSMMsgList;
	@JsonProperty(value = "modifiedOSMMsgList")
	private final Set<KnOSMInfoDTO> modifiedOSMMsgList;
	@JsonProperty(value = "removedOSMMsgList")
	private final Set<KnOSMInfoDTO> removedOSMMsgList;
	@JsonProperty(value = "defaultValue")
	private String defaultValue;
	private final KnJsonTransactionInfo transactionInfo;
	private final KnJsonAuthInfo authInfo;

    public KnUpdateCorpOSMInfo() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.addedOSMMsgList = null;
        this.modifiedOSMMsgList = null;
        this.removedOSMMsgList = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnUpdateCorpOSMInfo(
        @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value = "addedOSMMsgList") Set<KnOSMInfoDTO> addedOSMMsgList,
        @JsonProperty(value = "modifiedOSMMsgList") Set<KnOSMInfoDTO> modifiedOSMMsgList,
        @JsonProperty(value = "removedOSMMsgList") Set<KnOSMInfoDTO> removedOSMMsgList,
        @JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
        @JsonProperty("authInfo") KnJsonAuthInfo authInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.addedOSMMsgList = addedOSMMsgList;
        this.modifiedOSMMsgList = modifiedOSMMsgList;
        this.removedOSMMsgList = removedOSMMsgList;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
    }

	public String getCorpId() {
		return corpId;
	}

	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public String getOSMListName() {
		return OSMListName;
	}
	@JsonProperty(value = "OSMListName")

	public String getOSMListId() {
		return OSMListId;
	}
	@JsonProperty(value = "OSMListId")

	public Set<KnOSMInfoDTO> getAddedOSMMsgList() {
		return addedOSMMsgList;
	}

	public Set<KnOSMInfoDTO> getModifiedOSMMsgList() {
		return modifiedOSMMsgList;
	}

	public Set<KnOSMInfoDTO> getRemovedOSMMsgList() {
		return removedOSMMsgList;
	}

	public String getDefaultValue() {
		return defaultValue;
	}

	public KnJsonTransactionInfo getTransactionInfo() {
		return transactionInfo;
	}

	public KnJsonAuthInfo getAuthInfo() {
		return authInfo;
	}

	@Override
	public String toString() {
		return "KnUpdateCorpOSMInfo [corpId=" + corpId + ", inContextIdInfo=" + inContextIdInfo + ", OSMListName="
				+ OSMListName + ", OSMListId=" + OSMListId + ", addedOSMMsgList=" + addedOSMMsgList
				+ ", modifiedOSMMsgList=" + modifiedOSMMsgList + ", removedOSMMsgList=" + removedOSMMsgList
				+ ", isDefault=" + defaultValue + ", transactionInfo=" + transactionInfo + ", authInfo=" + authInfo + "]";
	}

}
