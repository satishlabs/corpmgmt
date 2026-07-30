/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonModifySubscContactsRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonModifySubscContactsRequest {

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
    @JsonProperty(value = "addedMdnList")
    @Schema(description = "The list of mdns to be added")
    private final KnJsonStringArray addedMdnList;
    @JsonProperty(value = "removedMdnList")
    @Schema(description = "The list of mdns to be removed")
    private final KnJsonStringArray removedMdnList;
    @JsonProperty(value = "addedSublistIds")
    @Schema(description = "The list of sublistIds to be added")
    private final KnJsonStringArray addedSublistIds;
    @JsonProperty(value = "removedSublistIds")
    @Schema(description = "The list of sublistIds to be removed")
    private final KnJsonStringArray removedSublistIds;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `subscriberMdn`, etc.,
     * via setter methods or reflection.
     */
    public KnJsonModifySubscContactsRequest() {
        this.inContextIdInfo = null;
        this.addedMdnList = null;
        this.removedMdnList = null;
        this.addedSublistIds = null;
        this.removedSublistIds = null;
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
     * @param transactionInfo   the transaction information
     * @param authInfo          the authorization information
     * @param removedSublistId  the list of sublist IDs to be removed
     * @param addedSublistIds   the list of sublist IDs to be added
     * @param removedMdnList    the list of MDNs to be removed
     * @param addedMdnList      the list of MDNs to be added
     * @param inContextIdInfo   the in-context ID information
     */
    @JsonCreator
    public KnJsonModifySubscContactsRequest(@JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
                                            @JsonProperty("authInfo") KnJsonAuthInfo authInfo,
                                            @JsonProperty("removedSublistIds") KnJsonStringArray removedSublistId,
                                            @JsonProperty("addedSublistIds") KnJsonStringArray addedSublistIds,
                                            @JsonProperty("removedMdnList") KnJsonStringArray removedMdnList,
                                            @JsonProperty("addedMdnList") KnJsonStringArray addedMdnList,
                                            @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo){
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.removedSublistIds = removedSublistId;
        this.addedSublistIds = addedSublistIds;
        this.removedMdnList = removedMdnList;
        this.addedMdnList = addedMdnList;
        this.inContextIdInfo = inContextIdInfo;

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

    public KnJsonStringArray getAddedMdnList() {
        return addedMdnList;
    }

    public KnJsonStringArray getRemovedMdnList() {
        return removedMdnList;
    }

    public KnJsonStringArray getAddedSublistIds() {
        return addedSublistIds;
    }

    public KnJsonStringArray getRemovedSublistIds() {
        return removedSublistIds;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

}
