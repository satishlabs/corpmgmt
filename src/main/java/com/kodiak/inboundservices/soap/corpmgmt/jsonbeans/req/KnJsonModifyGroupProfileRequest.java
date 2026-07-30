/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonModifyGroupProfileRequest {
	@JsonProperty(value = "corpId", required = true)
	@Schema(description = "Format: Numeric; \n" + "The Corporate Id of the Corporation", required = true)
	private String corpId;

	@JsonProperty(value = "grpProfileInfo", required = false)
	@Schema(description = "Format: Complex type; \n" + "The grpProfileInfo of the groupProfile", required = false)
	private final KnJsonModifyGroupProfileInfo grpProfileInfo;

	@JsonProperty(value = "transactionInfo", required = true)
	@Schema(description = "Transaction info for API", required = true)
	private final KnJsonTransactionInfo transactionInfo;

	@JsonProperty(value = "authInfo", required = true)
	@Schema(description = "Authorization Header", required = true)
	private final KnJsonAuthInfo authInfo;

	@JsonProperty(value = "inContextIdInfo")
	@Schema(description = "The filtered list of ids w.r.t. the inContext Id")
	private final KnJsonInContextIdInfo inContextIdInfo;

    public KnJsonModifyGroupProfileRequest() {
        // Default constructor for deserialization
        this.grpProfileInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
        this.inContextIdInfo = null;
    }

    @JsonCreator
    public KnJsonModifyGroupProfileRequest(
        @JsonProperty(value = "grpProfileInfo", required = false) KnJsonModifyGroupProfileInfo grpProfileInfo,
        @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo) {
        this.grpProfileInfo = grpProfileInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
    }

	public String getCorpId() {
		return corpId;
	}

	public KnJsonModifyGroupProfileInfo getGrpProfileInfo() {
		return grpProfileInfo;
	}

	public KnJsonTransactionInfo getTransactionInfo() {
		return transactionInfo;
	}

	public KnJsonAuthInfo getAuthInfo() {
		return authInfo;
	}

	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	@Override
	public String toString() {
		return "KnJsonModifyGroupProfileRequest [corpId=" + corpId + ", grpProfileInfo=" + grpProfileInfo
				+ ", transactionInfo=" + transactionInfo + ", authInfo=" + authInfo + ", inContextIdInfo="
				+ inContextIdInfo + "]";
	}

}
