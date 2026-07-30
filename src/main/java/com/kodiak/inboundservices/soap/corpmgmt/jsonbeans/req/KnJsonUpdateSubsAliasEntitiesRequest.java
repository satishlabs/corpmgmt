/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSubsAliasEntities;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonUpdateSubsAliasEntitiesRequest.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             March 08, 2018                9.0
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
public class KnJsonUpdateSubsAliasEntitiesRequest {
    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "subscriberMdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = true)
    private String subscriberMdn;
    @JsonProperty(value = "subsAliasEntities", required = true)
    @Schema(description = "The Subscriber's Alias Entities", required = true)
    private KnJsonSubsAliasEntities subsAliasEntities;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private KnJsonTransactionInfo transactionInfo;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnJsonInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getSubscriberMdn() {
        return subscriberMdn;
    }

    public void setSubscriberMdn(String subscriberMdn) {
        this.subscriberMdn = subscriberMdn;
    }

    public KnJsonSubsAliasEntities getSubsAliasEntities() {
        return subsAliasEntities;
    }

    public void setSubsAliasEntities(KnJsonSubsAliasEntities subsAliasEntities) {
        this.subsAliasEntities = subsAliasEntities;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public void setAuthInfo(KnJsonAuthInfo authInfo) {
        this.authInfo = authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public void setTransactionInfo(KnJsonTransactionInfo transactionInfo) {
        this.transactionInfo = transactionInfo;
    }
}
