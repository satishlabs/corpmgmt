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
public class KnJsonGroupProfileListRequest {
	@JsonProperty(value = "corpId", required = true)
	@Schema(description = "Format: Numeric; \n" + "The Corporate Id of the Corporation", required = true)
	private String corpId;

	@JsonProperty(value = "startIndex", required = false)
	@Schema(description = "Format: Numeric; \n" + "The Start Index of the pagination", required = false)
	private String startIndex;

	@JsonProperty(value = "fetchSize", required = false)
	@Schema(description = "Format: Numeric; \n"
			+ "No of group profiles that needs to be fetched per request", required = false)
	private String fetchSize;

	@JsonProperty(value = "transactionInfo", required = true)
	@Schema(description = "Transaction info for API", required = true)
	private final KnJsonTransactionInfo transactionInfo;

	@JsonProperty(value = "authInfo", required = true)
	@Schema(description = "Authorization Header", required = true)
	private final KnJsonAuthInfo authInfo;

	@JsonProperty(value = "inContextIdInfo")
	@Schema(description = "The filtered list of ids w.r.t. the inContext Id")
	private final KnJsonInContextIdInfo inContextIdInfo;

    public KnJsonGroupProfileListRequest() {
        // Default constructor for deserialization
        this.transactionInfo = null;
        this.authInfo = null;
        this.inContextIdInfo = null;
    }

    @JsonCreator
    public KnJsonGroupProfileListRequest(
        @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo) {
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
    }

	public String getCorpId() {
		return corpId;
	}

	public String getStartIndex() {
		return startIndex;
	}

	public String getFetchSize() {
		return fetchSize;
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
		return "KnJsonGroupProfileListRequest [corpId=" + corpId + ", startIndex=" + startIndex + ", fetchSize="
				+ fetchSize + ", transactionInfo=" + transactionInfo + ", authInfo=" + authInfo + ", inContextIdInfo="
				+ inContextIdInfo + "]";
	}

}
