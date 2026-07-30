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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonModifySublistRequest.java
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
public class KnJsonModifySublistRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "sublistId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Sublist Id", required = true)
    private String sublistId;
    @JsonProperty(value = "newSublistName")
    @Schema(description = "The new Sublist name")
    private String newSublistName;
    @JsonProperty(value = "addedMdnList")
    @Schema(description = "The list of mdns to be added")
    private final KnJsonStringArray addedMdnList;
    @JsonProperty(value = "removedMdnList")
    @Schema(description = "The list of mdns to be removed")
    private final KnJsonStringArray removedMdnList;
    @JsonProperty(value = "distribution", defaultValue = "false")
    @Schema(description = "This flag will indicate if the Sublist needs to be " +
            "distributed to the new members and/or if distribution needs to be " +
            "removed for the removed members")
    private String distribution;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like corpId, inContextIdInfo, sublistId, newSublistName, addedMdnList,
     * removedMdnList, distribution, authInfo, and transactionInfo are set using their respective setters.
     */
    public KnJsonModifySublistRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.addedMdnList = null;
        this.removedMdnList = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor for securely deserializing the request.
     *
     * <p>Using constructor injection for fields like inContextIdInfo, authInfo, and transactionInfo
     * helps prevent mass assignment vulnerabilities and complies with secure deserialization practices
     * recommended by Checkmarx.</p>
     *
     * @param inContextIdInfo   the in-context ID information
     * @param authInfo          the authorization information
     * @param transactionInfo   the transaction information
     * @param removedMdnList    the list of MDNs to be removed
     * @param addedMdnList      the list of MDNs to be added
     */
    @JsonCreator
    public KnJsonModifySublistRequest(
            @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
            @JsonProperty(value = "removedMdnList") KnJsonStringArray removedMdnList,
            @JsonProperty(value = "addedMdnList") KnJsonStringArray addedMdnList) {
        this.inContextIdInfo = inContextIdInfo;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.removedMdnList = removedMdnList;
        this.addedMdnList = addedMdnList;
    }

    public String getCorpId() {
        return corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getSublistId() {
        return sublistId;
    }

    public String getNewSublistName() {
        return newSublistName;
    }

    public KnJsonStringArray getAddedMdnList() {
        return addedMdnList;
    }

    public KnJsonStringArray getRemovedMdnList() {
        return removedMdnList;
    }

    public String getDistribution() {
        return distribution;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }
}
