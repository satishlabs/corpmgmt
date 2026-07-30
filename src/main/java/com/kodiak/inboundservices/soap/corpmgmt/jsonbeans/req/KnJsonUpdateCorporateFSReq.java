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
public class KnJsonUpdateCorporateFSReq {

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "corporateFS")
    @Schema(description = "Feature set of the corporate")
    private final KnJsonCorporateFS corporateFS;

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like corpId, inContextIdInfo, corporateFS, authInfo, and transactionInfo
     * are set using their respective setters.
     */
    public KnJsonUpdateCorporateFSReq() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.corporateFS = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor used specifically for securely deserializing the {@code corporateFS} field.
     *
     * <p>By setting {@code corporateFS} via constructor injection instead of a setter,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param inContextIdInfo the inContextIdInfo details w.r.t. the idInContext
     * @param corporateFS the corporate feature set to be injected during deserialization
     * @param authInfo the authorization information
     * @param transactionInfo the transaction information
     */
    @JsonCreator
    public KnJsonUpdateCorporateFSReq(@JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
                                      @JsonProperty(value = "corporateFS") KnJsonCorporateFS corporateFS,
                                      @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                      @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.corporateFS = corporateFS;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;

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

    public KnJsonCorporateFS getCorporateFS() {
        return corporateFS;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public String toString() {
        return "KnJsonUpdateCorporateFSReq{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", corporateFS=" + corporateFS +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}

