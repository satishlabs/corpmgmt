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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGetExtContactDetailsRequest.java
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

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetExtContactDetailsRequest {

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "mdnList")
    @Schema(description = "The list of mdns")
    private final KnJsonStringArray mdnList;
    @JsonProperty(value = "aliasMdnList")
    @Schema(description = "The list of alias mdns")
    private final KnJsonStringArray aliasMdnList;
    @JsonProperty(value = "userIdList")
    @Schema(description = "The list of User Ids")
    private final KnJsonStringArray userIdList;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `mdnList`, `aliasMdnList`, etc.,
     * via setter methods or reflection.
     */
    public KnJsonGetExtContactDetailsRequest() {
        // Default constructor for deserialization
        this.mdnList = null;
        this.aliasMdnList = null;
        this.userIdList = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor used specifically for securely deserializing the request.
     *
     * <p>By setting fields via constructor injection instead of setters,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param transactionInfo the transaction information
     * @param mdnList the list of MDNs
     * @param aliasMdnList the list of alias MDNs
     * @param userIdList the list of User IDs
     * @param authInfo the authorization information
     */
    @JsonCreator
    public KnJsonGetExtContactDetailsRequest(@JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
                                             @JsonProperty("mdnList") KnJsonStringArray mdnList,
                                             @JsonProperty("aliasMdnList") KnJsonStringArray aliasMdnList,
                                             @JsonProperty("userIdList") KnJsonStringArray userIdList,
                                             @JsonProperty("authInfo") KnJsonAuthInfo authInfo) {
        this.transactionInfo = transactionInfo;
        this.mdnList = mdnList;
        this.aliasMdnList = aliasMdnList;
        this.userIdList = userIdList;
        this.authInfo = authInfo;

    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnJsonStringArray getMdnList() {
        return mdnList;
    }

    public KnJsonStringArray getAliasMdnList() {
        return aliasMdnList;
    }

    public KnJsonStringArray getUserIdList() {
        return userIdList;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }
}
