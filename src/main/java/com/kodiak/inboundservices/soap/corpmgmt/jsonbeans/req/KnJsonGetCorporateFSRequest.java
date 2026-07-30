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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetCorporateFSRequest {

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like authInfo, transactionInfo, inContextIdInfo, and corpId are set using their respective setters.
     */
    public KnJsonGetCorporateFSRequest() {
        // Default constructor for deserialization
        this.authInfo = null;
        this.transactionInfo = null;
        this.inContextIdInfo = null;
    }

    /**
     * Constructor used specifically for securely deserializing the {@code authInfo}, {@code transactionInfo},
     * and {@code inContextIdInfo} fields.
     *
     * <p>By setting these fields via constructor injection instead of setters,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param authInfo the authorization information to be injected during deserialization
     * @param transactionInfo the transaction information to be injected during deserialization
     * @param inContextIdInfo the in-context ID information to be injected during deserialization
     */
    @JsonCreator
    public KnJsonGetCorporateFSRequest(@JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
                                       @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
                                       @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo
                                       ){
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.inContextIdInfo = inContextIdInfo;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }
}
