/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonModifySubscFeatureRequest.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSubsFeatureInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonModifySubscFeatureRequest {
	@JsonProperty(value ="corpId", required = true)
	@Schema(description = "Format: Numeric; \n" +
			"The Corporate Id of the Corporation", required = true)
	private String corpId;
	@JsonProperty(value = "subscriberMdn", required = true)
	@Schema(description = "Format: Numeric; \n" +
			"mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = true)
	private String subscriberMdn;
	@JsonProperty(value ="subsFeatureInfo", required = true)
	@Schema(description = "subsFeatureInfo", required = true)
	private final KnJsonSubsFeatureInfo subsFeatureInfo;
	@JsonProperty(value ="authInfo", required = true)
	@Schema(description = "Authorization Header", required = true)
	private final KnJsonAuthInfo authInfo;
	@JsonProperty(value ="transactionInfo", required = true)
	@Schema(description = "Transaction info for API", required = true)
	private final KnJsonTransactionInfo transactionInfo;

	@JsonProperty(value = "inContextIdInfo")
	@Schema(description = "The filtered list of ids w.r.t. the inContext Id")
	private final KnJsonInContextIdInfo inContextIdInfo;

	/**
	 * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
	 * for deserializing non-final fields via setter methods or reflection.
	 * Fields like corpId, subscriberMdn, subsFeatureInfo, authInfo, transactionInfo,
	 * and inContextIdInfo are set using their respective setters.
	 */
	public KnJsonModifySubscFeatureRequest() {
        this.subsFeatureInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
        this.inContextIdInfo = null;
	}

	/**
	 * Constructor used specifically for securely deserializing the {@code subsFeatureInfo} field.
	 *
	 * <p>By setting {@code subsFeatureInfo} via constructor injection instead of a setter,
	 * this approach mitigates mass assignment vulnerabilities and satisfies
	 * Checkmarx static code analysis for secure deserialization.</p>
	 *
	 * @param inContextIdInfo the context ID information
	 * @param transactionInfo the transaction information
	 * @param authInfo the authorization information
	 * @param subsFeatureInfo the subscriber feature information to be injected during deserialization
	 */
	@JsonCreator
	public KnJsonModifySubscFeatureRequest(@JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
										   @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
										   @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
										   @JsonProperty(value = "subsFeatureInfo", required = true) KnJsonSubsFeatureInfo subsFeatureInfo){

		this.inContextIdInfo = inContextIdInfo;
		this.transactionInfo = transactionInfo;
		this.authInfo = authInfo;
		this.subsFeatureInfo = subsFeatureInfo;
	}

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public String getSubscriberMdn() {
		return subscriberMdn;
	}

	public void setSubscriberMdn(String subscriberMdn) {
		this.subscriberMdn = subscriberMdn;
	}

	public KnJsonSubsFeatureInfo getSubsFeatureInfo() {
		return subsFeatureInfo;
	}

	public KnJsonAuthInfo getAuthInfo() {
		return authInfo;
	}

	public KnJsonTransactionInfo getTransactionInfo() {
		return transactionInfo;
	}

	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}
}
