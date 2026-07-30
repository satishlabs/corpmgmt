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

public class KnCreateCorpOSMInfo {

	private String corpId;
	private final KnJsonInContextIdInfo inContextIdInfo;
	@JsonProperty(value = "OSMListName")
	private String OSMListName;
	@JsonProperty(value = "OSMMsgInfo")
	private final Set<KnOSMInfoDTO> OSMMsgInfo;
	@JsonProperty(value = "defaultValue")
	private String defaultValue;
	private final KnJsonTransactionInfo transactionInfo;
	private final KnJsonAuthInfo authInfo;

    public KnCreateCorpOSMInfo() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.OSMMsgInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnCreateCorpOSMInfo(
        @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value = "OSMMsgInfo") Set<KnOSMInfoDTO> OSMMsgInfo,
        @JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
        @JsonProperty("authInfo") KnJsonAuthInfo authInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.OSMMsgInfo = OSMMsgInfo;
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

	public Set<KnOSMInfoDTO> getOSMMsgInfo() {
		return OSMMsgInfo;
	}
    @JsonProperty(value = "OSMMsgInfo")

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
		return "KnCreateCorpOSMInfo [corpId=" + corpId + ", inContextIdInfo=" + inContextIdInfo + ", OSMListName="
				+ OSMListName + ", OSMMsgInfo=" + OSMMsgInfo + ", isDefault=" + defaultValue + ", transactionInfo="
				+ transactionInfo + ", authInfo=" + authInfo + "]";
	}

}
