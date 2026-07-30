/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ************************************************************************
 * <p>
 * File name: KnJsonGetLicenseSubscribers.java Subsystem: PoC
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
public class KnJsonGetLicenseSubscribers {

	@JsonProperty(value = "corpId")
	@Schema(description = "Format: Numeric; \n" + "The Corporate Id of the Corporation", required = true)
	private String corpId;
	@JsonProperty(value = "billingNumber", required = true)
	@Schema(description = "Format: Numeric; \n "
			+ "Billing Number is an MSISDN , which should be in international format (CC + NPA + SN).")
	private String billingNumber;
	@JsonProperty(value = "inContextIdInfo")
	@Schema(description = "The filtered list of ids w.r.t. the inContext Id")
	private final KnJsonInContextIdInfo inContextIdInfo;
	@JsonProperty(value = "authInfo", required = true)
	@Schema(description = "Authorization Header", required = true)
	private final KnJsonAuthInfo authInfo;
	@JsonProperty(value = "transactionInfo", required = true)
	@Schema(description = "Transaction info for API", required = true)
	private final KnJsonTransactionInfo transactionInfo;

	/**
	 * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
	 * for deserializing fields like `corpId`, `billingNumber`, `inContextIdInfo`, `authInfo`, and `transactionInfo`
	 * via setter methods or reflection.
	 */
	public KnJsonGetLicenseSubscribers() {
        this.inContextIdInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
	}

	/**
	 * Constructor for securely deserializing the {@code inContextIdInfo} field.
	 *
	 * <p>Using constructor injection for {@code inContextIdInfo} helps prevent mass assignment vulnerabilities
	 * and complies with secure deserialization practices recommended by Checkmarx.</p>
	 *
	 * @param inContextIdInfo the in-context ID information to be injected during deserialization
	 */
	@JsonCreator
	public KnJsonGetLicenseSubscribers(
			@JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
			@JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
			@JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
		this.inContextIdInfo = inContextIdInfo;
		this.authInfo = authInfo;
		this.transactionInfo = transactionInfo;
	}

	public String getCorpId() {
		return corpId;
	}
	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}
	public String getBillingNumber() {
		return billingNumber;
	}

	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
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
		builder.append("KnJsonGetLicenseSubscribers [corpId=");
		builder.append(corpId);
		builder.append(", billingNumber=");
		builder.append(KnGDPRTemplate.mdn(billingNumber));
		builder.append(", inContextIdInfo=");
		builder.append(inContextIdInfo);
		builder.append(", authInfo=");
		builder.append(authInfo);
		builder.append(", transactionInfo=");
		builder.append(transactionInfo);
		builder.append("]");
		return builder.toString();
	}
}
