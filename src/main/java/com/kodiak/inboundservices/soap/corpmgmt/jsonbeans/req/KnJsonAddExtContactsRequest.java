/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonAddExtContactsRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonExtSubsList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonAddExtContactsRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "CorpId of the Corporation Admin", required = true)
    private String corpId;
    @JsonProperty(value ="extSubsList", required = true)
    @Schema(description = "extSubsList", required = true)
    private final KnJsonExtSubsList extSubsList;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `extSubsList`, `authInfo`, and `transactionInfo`
     * via setter methods or reflection.
     */
    public KnJsonAddExtContactsRequest() {
        this.extSubsList = null;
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
     * @param transactionInfo the transaction information to be injected during deserialization
     * @param authInfo the authorization information to be injected during deserialization
     * @param extSubsList the external subscription list to be injected during deserialization
     */
    @JsonCreator
    public KnJsonAddExtContactsRequest(@JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
                                       @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                       @JsonProperty(value = "extSubsList", required = true) KnJsonExtSubsList extSubsList){

        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.extSubsList = extSubsList;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnJsonExtSubsList getExtSubsList() {
        return extSubsList;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

}
