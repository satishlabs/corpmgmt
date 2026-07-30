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

import io.swagger.v3.oas.annotations.media.Schema;

public class KnJsonmodifyGroupsUGWConfigRequest {

	@JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "CorpId of the Corporation", required = true)
    private String corpId;
	@JsonProperty(value = "groupId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "groupId of the group", required = true)
    private String groupId;
	@JsonProperty(value = "ugwConfig", required = true)
    @Schema(description = "Format: XML String; \n" +
            "UGW Config structure which is generally in the format of xml payload", required = true)
    private String ugwConfig;
	@JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;
	@JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;
	@JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    public KnJsonmodifyGroupsUGWConfigRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnJsonmodifyGroupsUGWConfigRequest(
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
    }

	public String getCorpId() {
		return corpId;
	}

	public String getGroupId() {
		return groupId;
	}

	public String getUgwConfig() {
		return ugwConfig;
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

	@Override
	public String toString() {
		return "KnJsonmodifyGroupsUGWConfigRequest [corpId=" + corpId + ", groupId=" + groupId + ", ugwConfig="
				+ ugwConfig + ", inContextIdInfo=" + inContextIdInfo + ", transactionInfo=" + transactionInfo
				+ ", authInfo=" + authInfo + "]";
	}
}
