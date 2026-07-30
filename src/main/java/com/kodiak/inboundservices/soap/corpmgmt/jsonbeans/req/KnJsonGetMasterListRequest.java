/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGetMasterListRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetMasterListRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value ="idList")
    @Schema(description = "The original list of ids (either FANs or BANs whatever came in the UI launching request)")
    private final KnJsonStringArray idList;
    @JsonProperty(value ="inContextId")
    @Schema(description = "The inContextId. e.g. BAN in context or FAN in context. inContextId must belong to the Corporate w.r.t. the corpId passed")
    private String inContextId;
    @JsonProperty(value ="idType")
    @Schema(description = "Format: Numeric; \n" +
            "The type of idList passed. Currently supported id types are:\n" +
            "1 – BAN\n" +
            "2 – FAN \n")
    private String idType;
    @JsonProperty(value ="nextToken")
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the next index from which fetching to be performed", allowableValues = "0")
    private String nextToken;
    @JsonProperty(value ="fetchSize")
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the size of the current fetch. Max value supported is configurable", allowableValues = "1000")
    private String fetchSize;
    @JsonProperty(value ="filterType")
    @Schema(description = "Format: Numeric; \n" +
            "Subscriber's categorization: " +
            "0 – All (Valid only for Small Corporates)\n" +
            "1 – Internal Subscribers\n" +
            "2 – External Contacts (Kodiak)\n" +
            "3 – External Subscribers\n" +
            "4 – Internal Interop Subscribers\n", allowableValues = "0")
    private String filterType;
    @JsonProperty(value ="sortType")
    @Schema(description = "Format: Numeric; \n" +
            "Subscriber's sorting: " +
            "0 – No sorting \n" +
            "1 – Sort by MDN\n" +
            "2 – Sort by Name\n", allowableValues = "0")
    private String sortType;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `idList`, `inContextId`, etc.,
     * via setter methods or reflection.
     */
    public KnJsonGetMasterListRequest() {
        this.idList = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor used specifically for securely deserializing the request.
     *
     * <p>By setting fields like `authInfo`, `transactionInfo`, and `idList` via constructor injection,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param authInfo the authorization information
     * @param transactionInfo the transaction information
     * @param idList the list of IDs to be processed
     */
    @JsonCreator
    public KnJsonGetMasterListRequest(@JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                      @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
                                      @JsonProperty(value ="idList") KnJsonStringArray idList

    ) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.idList = idList;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnJsonStringArray getIdList() {
        return idList;
    }

    public String getInContextId() {
        return inContextId;
    }

    public void setInContextId(String inContextId) {
        this.inContextId = inContextId;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getNextToken() {
        return nextToken;
    }

    public void setNextToken(String nextToken) {
        this.nextToken = nextToken;
    }

    public String getFetchSize() {
        return fetchSize;
    }

    public void setFetchSize(String fetchSize) {
        this.fetchSize = fetchSize;
    }

    public String getFilterType() {
        return filterType;
    }

    public void setFilterType(String filterType) {
        this.filterType = filterType;
    }

    public String getSortType() {
        return sortType;
    }

    public void setSortType(String sortType) {
        this.sortType = sortType;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }
}
