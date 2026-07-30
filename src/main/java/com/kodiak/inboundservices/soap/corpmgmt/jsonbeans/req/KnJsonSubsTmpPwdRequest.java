/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubsTmpPwdRequest.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Nov 20, 2018                   9.0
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
public class KnJsonSubsTmpPwdRequest {
    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "subscriberMdn", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = false)
    private String subscriberMdn;
    @JsonProperty(value = "aliasMdn")
    @Schema(description = "Format: Numeric; \n" +
            "aliasMdn of the Subscriber. aliasMdn is numeric and can have a prefix ‘+’")
    private String aliasMdn;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;
    @JsonProperty(value = "tmpPwdMode")
    @Schema(description = "Format: Numeric; \n" +
            "Flag to send temp password via Email or SMS or None or both; 0: Email, 1: Message; 2: Both")
    private String tmpPwdMode;
    @JsonProperty(value = "tmpPwd")
    @Schema(description = "Format: String; Temporary password of the subscriber")
    private String tmpPwd;
    @JsonProperty(value = "tmpPwdExpiry")
    @Schema(description = "Format: Timestamp in String; Expiry time of generated temp password")
    private String tmpPwdExpiry;

    public KnJsonSubsTmpPwdRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonSubsTmpPwdRequest(
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getSubscriberMdn() {
        return subscriberMdn;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public String getTmpPwdMode() {
        return tmpPwdMode;
    }

    public String getTmpPwd() {
        return tmpPwd;
    }

    public String getTmpPwdExpiry() {
        return tmpPwdExpiry;
    }

    public String getAliasMdn() {
        return aliasMdn;
    }

    @Override
    public String toString() {
        return "KnJsonSubsTmpPwdRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", subscriberMdn='" + KnGDPRTemplate.mdn(subscriberMdn) + '\'' +
                ", aliasMdn='" + KnGDPRTemplate.mdn(aliasMdn) + '\'' +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", tmpPwdMode='" + tmpPwdMode + '\'' +
                ", tmpPwd='" + tmpPwd + '\'' +
                ", tmpPwdExpiry='" + tmpPwdExpiry + '\'' +
                '}';
    }
}
