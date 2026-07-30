/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGroupCampingRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupCampingRequest {

	@JsonProperty(value ="corpId", required = true)
	@Schema(description = "Format: Numeric; \n" +
			"The Corporate Id of the Corporation", required = true)
	private String corpId;
	@JsonProperty(value = "inContextIdInfo")
	@Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
	private final KnJsonInContextIdInfo inContextIdInfo;
	@JsonProperty(value = "subscriberMdn", required = true)
	@Schema(description = "Format: Numeric; \n" +
			"mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = true)
	private String subscriberMdn;
	@JsonProperty(value = "addedScanGroupList")
	@Schema(description = "The list of Groups to be added into the scan list")
	private final KnJsonCampGroupList addedScanGroupList;
	@JsonProperty(value = "modifiedScanGroupList")
	@Schema(description = "The list of Groups to be modified in the scan list; " +
			"Place holder for modifying camp group properties (e.g. priority)")
	private final KnJsonCampGroupList modifiedScanGroupList;
	@JsonProperty(value = "removedGroupIds")
	@Schema(description = "The list of groupIds to be removed from scan list")
	private final KnJsonStringArray removedScanGroupList;
	@JsonProperty(value = "mode", defaultValue = "1")
	@Schema(description = "Format: Numeric; \n" +
			"The scan mode of the scanlist: \n" +
			"0 – disabled\n" +
			"1 – enabled\n")
	private String mode;
	@JsonProperty(value ="authInfo", required = true)
	@Schema(description = "Authorization Header", required = true)
	private final KnJsonAuthInfo authInfo;
	@JsonProperty(value ="transactionInfo", required = true)
	@Schema(description = "Transaction info for API", required = true)
	private final KnJsonTransactionInfo transactionInfo;

	/**
	 * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
	 * for deserializing non-final fields via setter methods or reflection.
	 * Fields like corpId, subscriberMdn, and mode are set using their respective setters.
	 */
	public KnJsonGroupCampingRequest() {

        this.inContextIdInfo = null;
        this.addedScanGroupList = null;
        this.modifiedScanGroupList = null;
        this.removedScanGroupList = null;
        this.authInfo = null;
        this.transactionInfo = null;
	}

	@JsonCreator
	public KnJsonGroupCampingRequest(
			@JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
			@JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
			@JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
			@JsonProperty(value = "removedGroupIds") KnJsonStringArray removedScanGroupList,
			@JsonProperty(value = "modifiedScanGroupList") KnJsonCampGroupList modifiedScanGroupList,
			@JsonProperty(value = "addedScanGroupList") KnJsonCampGroupList addedScanGroupList) {
		this.inContextIdInfo = inContextIdInfo;
		this.authInfo = authInfo;
		this.transactionInfo = transactionInfo;
		this.removedScanGroupList = removedScanGroupList;
		this.modifiedScanGroupList = modifiedScanGroupList;
		this.addedScanGroupList = addedScanGroupList;
	}

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public KnJsonInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public String getSubscriberMdn() {
		return subscriberMdn;
	}

	public void setSubscriberMdn(String subscriberMdn) {
		this.subscriberMdn = subscriberMdn;
	}

	public KnJsonCampGroupList getAddedScanGroupList() {
		return addedScanGroupList;
	}

	public KnJsonCampGroupList getModifiedScanGroupList() {
		return modifiedScanGroupList;
	}

	public KnJsonStringArray getRemovedScanGroupList() {
		return removedScanGroupList;
	}

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	public KnJsonAuthInfo getAuthInfo() {
		return authInfo;
	}

	public KnJsonTransactionInfo getTransactionInfo() {
		return transactionInfo;
	}
}
