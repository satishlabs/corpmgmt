/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGetCorpHierarchyRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetCorpHierarchyRequest {

    @JsonProperty(value ="extCorpId")
    @Schema(description = "The external Corporate Id of the Corporation")
    private String extCorpId;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;
    @JsonProperty(value = "idKey")
    @Schema(description = "Optional identifier key for the request")
    private String idKey;
    @JsonProperty(value = "corpId")
    @Schema(description = "The internal Corporate Id of the Corporation")
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "In-Context ID Information", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private KnInContextIdInfo inContextIdInfo;
    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `extCorpId`, `authInfo`, and `transactionInfo`
     * via setter methods or reflection.
     */
    public KnJsonGetCorpHierarchyRequest() {
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor for securely deserializing the `authInfo` and `transactionInfo` fields.
     *
     * <p>Using constructor injection for `authInfo` and `transactionInfo` helps prevent mass assignment vulnerabilities
     * and complies with secure deserialization practices recommended by Checkmarx.</p>
     *
     * @param transactionInfo the transaction information to be injected during deserialization
     * @param authInfo the authorization information to be injected during deserialization
     */
    @JsonCreator
    public KnJsonGetCorpHierarchyRequest(@JsonProperty(value = "transactionInfo",required = true) KnJsonTransactionInfo transactionInfo,
                                         @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                         @JsonProperty(value = "idKey") String idKey) {
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.idKey = idKey;
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public void setExtCorpId(String extCorpId) {
        this.extCorpId = extCorpId;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public String getIdKey() {
        return idKey;
    }

    public void setIdKey(String idKey) {
        this.idKey = idKey;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }
}
