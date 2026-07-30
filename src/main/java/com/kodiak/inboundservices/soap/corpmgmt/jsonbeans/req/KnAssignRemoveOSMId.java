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

public class KnAssignRemoveOSMId {

	private String corpId;
	@JsonProperty(value="OSMIdMap")
	private final KnOSMGroupMap OSMIdMap;
	private final KnJsonInContextIdInfo inContextIdInfo;
	private final KnJsonTransactionInfo transactionInfo;
	private final KnJsonAuthInfo authInfo;

    public KnAssignRemoveOSMId() {
        // Default constructor for deserialization
        this.OSMIdMap = null;
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnAssignRemoveOSMId(
        @JsonProperty(value="OSMIdMap") KnOSMGroupMap OSMIdMap,
        @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
        @JsonProperty("authInfo") KnJsonAuthInfo authInfo) {
        this.OSMIdMap = OSMIdMap;
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
    }

	public String getCorpId() {
		return corpId;
	}

	public KnOSMGroupMap getOSMIdMap() {
		return OSMIdMap;
	}
	@JsonProperty(value="OSMIdMap")

	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public KnJsonTransactionInfo getTransactionInfo() {
		return transactionInfo;
	}

	public KnJsonAuthInfo getAuthInfo() {
		return authInfo;
	}

	@Override
	public String toString() {
		return "KnAssignRemoveOSMId [corpId=" + corpId + ", OSMIdMap=" + OSMIdMap + ", inContextIdInfo="
				+ inContextIdInfo + ", transactionInfo=" + transactionInfo + ", authInfo=" + authInfo + "]";
	}

}
