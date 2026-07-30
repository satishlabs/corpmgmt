/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonAddlTalkGroupRequest.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             April 26, 2018                9.0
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
public class KnJsonAddlTalkGroupRequest {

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
    @JsonProperty(value = "addedAddlTGList")
    @Schema(description = "The list of Groups, Zone, Channel to be added into the Additional Talk Group list")
    private final KnJsonAddlTalkGroupList addedAddlTGList;
    @JsonProperty(value = "modifiedAddlTGList")
    @Schema(description = "The list of Groups, Zone, Channel to be modified in the Additional Talk Group list; " +
            "Place holder for modifying Additional TG properties (e.g. priority)")
    private final KnJsonAddlTalkGroupList modifiedAddlTGList;
    @JsonProperty(value = "removedAddlTGList")
    @Schema(description = "The list of groupIds to be removed from Additional Talk Group list")
    private final KnJsonStringArray removedAddlTGList;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    public KnJsonAddlTalkGroupRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.addedAddlTGList = null;
        this.modifiedAddlTGList = null;
        this.removedAddlTGList = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonAddlTalkGroupRequest(
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value = "addedAddlTGList") KnJsonAddlTalkGroupList addedAddlTGList,
        @JsonProperty(value = "modifiedAddlTGList") KnJsonAddlTalkGroupList modifiedAddlTGList,
        @JsonProperty(value = "removedAddlTGList") KnJsonStringArray removedAddlTGList,
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.addedAddlTGList = addedAddlTGList;
        this.modifiedAddlTGList = modifiedAddlTGList;
        this.removedAddlTGList = removedAddlTGList;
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

    public KnJsonAddlTalkGroupList getAddedAddlTGList() {
        return addedAddlTGList;
    }

    public KnJsonAddlTalkGroupList getModifiedAddlTGList() {
        return modifiedAddlTGList;
    }

    public KnJsonStringArray getRemovedAddlTGList() {
        return removedAddlTGList;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

}
