/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnJsonAddBulkGroupsToSubscriberRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Saurabh Kumar      Jan 10, 2019      9.03
 * <p/>
 * <p/>
 * 9th Floor, MFar Manyata Tech Park
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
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
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonAddBulkGroupsToSubscriberRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "toMdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = false)
    private String toMdn;

    @JsonProperty(value = "fromMdn", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = false)
    private String fromMdn;

    @JsonProperty(value = "groupIds")
    @Schema(description = "groupIds: It can have multiple groups")
    private final KnJsonStringArray groupIds;

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    public KnJsonAddBulkGroupsToSubscriberRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.groupIds = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonAddBulkGroupsToSubscriberRequest(
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value = "groupIds") KnJsonStringArray groupIds,
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.groupIds = groupIds;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getToMdn() {
        return toMdn;
    }

    public String getFromMdn() {
        return fromMdn;
    }

    public KnJsonStringArray getGroupIds() {
        return groupIds;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public String toString() {
        return "KnJsonAddBulkGroupsToSubscriber{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", toMdn='" + KnGDPRTemplate.mdn(toMdn) + '\'' +
                ", fromMdn='" + KnGDPRTemplate.mdn(fromMdn) + '\'' +
                ", groupIds=" + groupIds +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}

