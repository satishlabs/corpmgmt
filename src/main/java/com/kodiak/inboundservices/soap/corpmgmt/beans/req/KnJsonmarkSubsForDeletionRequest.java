/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnListOfMdns;
import io.swagger.v3.oas.annotations.media.Schema;



/**
 * ************************************************************************
 * <p>
 * File name: KnJsonmarkSubsForDeletionRequest.java Subsystem: PoC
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
public class KnJsonmarkSubsForDeletionRequest {
	@JsonProperty(value = "corpId", required = true)
	@Schema(description = "Format: Numeric; \n" + "The Corporate Id of the Corporation", required = true)
	private String corpId;
	@JsonProperty(value = "billingNumber", required = true)
	@Schema(description = "Format: Numeric; \n "
			+ "Billing Number is an MSISDN , which should be in international format (CC + NPA + SN).")
	private String billingNumber;
	@JsonProperty(value = "inContextIdInfo")
	@Schema(description = "The filtered list of ids w.r.t. the inContext Id")
	private KnJsonInContextIdInfo inContextIdInfo;
	@JsonProperty(value = "markList")
	@Schema(description = "markList for license subscribers")
	private KnListOfMdns markList;
	@JsonProperty(value = "unMarkList")
	@Schema(description = "unMarkList for license subscribers")
	private KnListOfMdns unmarkList;
	@JsonProperty(value = "authInfo", required = true)
	@Schema(description = "Authorization Header", required = true)
	private KnJsonAuthInfo authInfo;
	@JsonProperty(value = "transactionInfo", required = true)
	@Schema(description = "Transaction info for API", required = true)
	private KnJsonTransactionInfo transactionInfo;

	/**
	 * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
	 * for deserializing fields like `corpId`, `billingNumber`, `inContextIdInfo`, `markList`, `unmarkList`, `authInfo`, and `transactionInfo`
	 * via setter methods or reflection.
	 */
	public KnJsonmarkSubsForDeletionRequest() {
	}

	/**
	 * Constructor for securely deserializing the {@code markList} and {@code unmarkList} fields.
	 *
	 * <p>Using constructor injection for {@code markList} and {@code unmarkList} helps prevent mass assignment vulnerabilities
	 * and complies with secure deserialization practices recommended by Checkmarx.</p>
	 *
	 * @param inContextIdInfo the in-context ID information
	 * @param authInfo the authentication information
	 * @param transactionInfo the transaction information
	 * @param markList the list of marks for deletion
	 * @param unmarkList the list of unmarks for deletion
	 */
	@JsonCreator
	public KnJsonmarkSubsForDeletionRequest(
			@JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
			@JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
			@JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
			@JsonProperty(value = "markList") KnListOfMdns markList,
			@JsonProperty(value = "unMarkList") KnListOfMdns unmarkList) {
		this.inContextIdInfo = inContextIdInfo;
		this.authInfo = authInfo;
		this.transactionInfo = transactionInfo;
		this.markList = markList;
		this.unmarkList = unmarkList;
	}


	public String getCorpId() {
		return corpId;
	}
	public String getBillingNumber() {
		return billingNumber;
	}
	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}
	public KnListOfMdns getMarkList() {
		return markList;
	}
	public KnListOfMdns getUnmarkList() {
		return unmarkList;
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
		builder.append("KnJsonmarkSubsForDeletionRequest [corpId=");
		builder.append(corpId);
		builder.append(", billingNumber=");
		builder.append(KnGDPRTemplate.mdn(billingNumber));
		builder.append(", inContextIdInfo=");
		builder.append(inContextIdInfo);
		builder.append(", markList=");
		builder.append(markList);
		builder.append(", unmarkList=");
		builder.append(unmarkList);
		builder.append(", authInfo=");
		builder.append(authInfo);
		builder.append(", transactionInfo=");
		builder.append(transactionInfo);
		builder.append("]");
		return builder.toString();
	}
}
