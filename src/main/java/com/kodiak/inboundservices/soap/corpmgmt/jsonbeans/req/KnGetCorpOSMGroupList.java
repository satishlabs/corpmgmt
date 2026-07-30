/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;

public class KnGetCorpOSMGroupList {
	private String corpId;
	private final KnJsonInContextIdInfo inContextIdInfo;
	private final KnJsonTransactionInfo transactionInfo;
	private final KnJsonAuthInfo authInfo;
	@JsonProperty(value="OSMListIds")
	private final KnStringArray OSMListIds;

    public KnGetCorpOSMGroupList() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
        this.OSMListIds = null;
    }

    @JsonCreator
    public KnGetCorpOSMGroupList(
        @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
        @JsonProperty("authInfo") KnJsonAuthInfo authInfo,
        @JsonProperty(value="OSMListIds") KnStringArray OSMListIds) {
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.OSMListIds = OSMListIds;
    }

	public String getCorpId() {
		return corpId;
	}

	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public KnJsonTransactionInfo getTransactionInfo() {
		return transactionInfo;
	}

	public KnJsonAuthInfo getAuthInfo() {
		return authInfo;
	}

	public KnStringArray getOSMListIds() {
		return OSMListIds;
	}
	@JsonProperty(value="OSMListIds")

	@Override
	public String toString() {
		return "KnGetCorpOSMGroupList [corpId=" + corpId + ", inContextIdInfo=" + inContextIdInfo + ", transactionInfo="
				+ transactionInfo + ", authInfo=" + authInfo + ", OSMListIds=" + OSMListIds + "]";
	}

}
