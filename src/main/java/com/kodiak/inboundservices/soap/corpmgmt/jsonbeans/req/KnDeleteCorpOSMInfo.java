/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;

public class KnDeleteCorpOSMInfo {

	private String corpId;
	private final KnJsonInContextIdInfo inContextIdInfo;
	@JsonProperty(value="OSMListId")
	private String OSMListId;
	private final KnJsonTransactionInfo transactionInfo;
	private final KnJsonAuthInfo authInfo;

    public KnDeleteCorpOSMInfo() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnDeleteCorpOSMInfo(
        @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
        @JsonProperty("authInfo") KnJsonAuthInfo authInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
    }

	public String getCorpId() {
		return corpId;
	}

	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public String getOSMListId() {
		return OSMListId;
	}
	@JsonProperty(value="OSMListId")

	public KnJsonTransactionInfo getTransactionInfo() {
		return transactionInfo;
	}

	public KnJsonAuthInfo getAuthInfo() {
		return authInfo;
	}

	@Override
	public String toString() {
		return "KnCorpDeleteOperationStatusMesssageInfo [corpId=" + corpId + ", inContextIdInfo=" + inContextIdInfo
				+ ", OSMListId=" + OSMListId + ", transactionInfo=" + transactionInfo + ", authInfo=" + authInfo + "]";
	}

}
