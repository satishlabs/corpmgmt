/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ************************************************************************
 * <p>
 * File name: KnJsonGetBillingNumbersRequest.java Subsystem: PoC
 * <p>
 * Name Date Release -------------------- ---------------- ------------------
 * vikas Kalla Nov 05, 2017 9.0+
 * <p>
 * <p>
 * Manyata Tech Park' Greenheart Phase IV, Nagawara Bangalore - 560 045
 * www.kodiakptt.com All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and shall
 * use it only in accordance with the terms of the license agreement you entered
 * into with Kodiak Networks.
 * ************************************************************************
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetBillingNumbersRequest {

	@JsonProperty(value = "corpId", required = true)
	@Schema(description = "Format: Numeric; \n" + "The Corporate Id of the Corporation", required = true)
	private String corpId;
	@JsonProperty(value = "idList")
	@Schema(description = "The original list of ids (either FANs or BANs whatever came in the UI launching request)")
	private final KnJsonStringArray idList;
	@JsonProperty(value = "inContextId")
	@Schema(description = "The inContextId. e.g. BAN in context or FAN in context. inContextId must belong to the Corporate w.r.t. the corpId passed")
	private String inContextId;
	@JsonProperty(value = "idType")
	@Schema(description = "Format: Numeric; \n" + "The type of idList passed. Currently supported id types are:\n"
			+ "1 – BAN\n" + "2 – FAN \n")
	private String idType;
	@JsonProperty(value = "authInfo", required = true)
	@Schema(description = "Authorization Header", required = true)
	private final KnJsonAuthInfo authInfo;
	@JsonProperty(value = "transactionInfo", required = true)
	@Schema(description = "Transaction info for API", required = true)
	private final KnJsonTransactionInfo transactionInfo;

	/**
	 * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
	 * for deserializing non-final fields via setter methods or reflection.
	 * Fields like corpId, idList, inContextId, idType, authInfo, and transactionInfo
	 * are set using their respective setters.
	 */
	public KnJsonGetBillingNumbersRequest() {
        this.idList = null;
        this.authInfo = null;
        this.transactionInfo = null;
	}

	/**
	 * Constructor used specifically for securely deserializing the {@code idList} field.
	 *
	 * <p>By setting {@code idList} via constructor injection instead of a setter,
	 * this approach mitigates mass assignment vulnerabilities and satisfies
	 * Checkmarx static code analysis for secure deserialization.</p>
	 *
	 * @param idList the list of ids to be injected during deserialization
	 */
	@JsonCreator
	public KnJsonGetBillingNumbersRequest(
			@JsonProperty(value = "idList") KnJsonStringArray idList,
			@JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
			@JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
		this.idList = idList;
		this.authInfo = authInfo;
		this.transactionInfo = transactionInfo;
	}

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public KnJsonStringArray getIdList() {
		return idList;
	}

	public String getInContextId() {
		return inContextId;
	}

	public void setInContextId(String inContextId) {
		this.inContextId = inContextId;
	}

	public String getIdType() {
		return idType;
	}

	public void setIdType(String idType) {
		this.idType = idType;
	}

	public KnJsonAuthInfo getAuthInfo() {
		return authInfo;
	}

	public KnJsonTransactionInfo getTransactionInfo() {
		return transactionInfo;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("KnJsonGetBillingNumbersRequest [corpId=");
		builder.append(corpId);
		builder.append(", idList=");
		builder.append(idList);
		builder.append(", inContextId=");
		builder.append(inContextId);
		builder.append(", idType=");
		builder.append(idType);
		builder.append(", authInfo=");
		builder.append(authInfo);
		builder.append(", transactionInfo=");
		builder.append(transactionInfo);
		builder.append("]");
		return builder.toString();
	}
}
