/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.couchbase.client.core.deps.com.fasterxml.jackson.annotation.JsonCreator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.couchbase.client.core.deps.com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonUpdateCATPermissionSetReq {
    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "extCorpId", required = true)
    @Schema(description = "" +
            "The Corporate Id of the Corporation", required = true)
    private String extCorpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "catAccessPermSet")
    @Schema(description = "The catAccessPermSet details w.r.t. the catAccessPermSet")
    private String catAccessPermSet;
    @JsonProperty(value = "catAccessPermUpdateTS")
    @Schema(description = "The catAccessPermUpdateTS details w.r.t. the catAccessPermUpdateTS")
    private String catAccessPermUpdateTS;
    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like authInfo, extCorpId, and transactionInfo are set using their respective setters.
     */
    public KnJsonUpdateCATPermissionSetReq() {
        // Default constructor for deserialization
        this.authInfo = null;
        this.inContextIdInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor used specifically for securely deserializing the {@code authInfo} field.
     *
     * <p>By setting {@code authInfo} via constructor injection instead of a setter,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param authInfo the authorization information to be injected during deserialization
     */
    @JsonCreator
    public KnJsonUpdateCATPermissionSetReq(@JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                           @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
                                           @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public void setExtCorpId(String extCorpId) {
        this.extCorpId = extCorpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getCatAccessPermSet() {
        return catAccessPermSet;
    }

    public void setCatAccessPermSet(String catAccessPermSet) {
        this.catAccessPermSet = catAccessPermSet;
    }

    public String getCatAccessPermUpdateTS() {
        return catAccessPermUpdateTS;
    }

    public void setCatAccessPermUpdateTS(String catAccessPermUpdateTS) {
        this.catAccessPermUpdateTS = catAccessPermUpdateTS;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public String toString() {
        return "KnJsonUpdateCATPermissionSetReq{" +
                "authInfo=" + authInfo +
                ", extCorpId='" + extCorpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", catAccessPermSet='" + catAccessPermSet + '\'' +
                ", catAccessPermUpdateTS='" + catAccessPermUpdateTS + '\'' +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}
