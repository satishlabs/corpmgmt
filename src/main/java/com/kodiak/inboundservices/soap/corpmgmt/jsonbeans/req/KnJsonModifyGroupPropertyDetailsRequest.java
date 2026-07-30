/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.couchbase.client.core.deps.com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import com.couchbase.client.core.deps.com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonModifyGroupPropertyDetailsRequest {

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "groupPropertyList", required = true)
    @Schema(description = "Format: Complex Type; \n" + "Group Property", required = true)
    private final KnJsonGrpPropertyList groupPropertyList;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like corpId, inContextIdInfo, authInfo, transactionInfo, and groupPropertyList
     * are set using their respective setters.
     */
    public KnJsonModifyGroupPropertyDetailsRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
        this.groupPropertyList = null;
    }

    /**
     * Constructor used specifically for securely deserializing the {@code groupPropertyList} field.
     *
     * <p>By setting {@code groupPropertyList} via constructor injection instead of a setter,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param inContextIdInfo the in-context ID information
     * @param authInfo the authorization information
     * @param transactionInfo the transaction information
     * @param groupPropertyList the group property list to be injected during deserialization
     */
    @JsonCreator
    public KnJsonModifyGroupPropertyDetailsRequest(@JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
                                                   @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                                   @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
                                                   @JsonProperty(value = "groupPropertyList", required = true) KnJsonGrpPropertyList groupPropertyList) {
        this.inContextIdInfo = inContextIdInfo;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.groupPropertyList = groupPropertyList;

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

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public KnJsonGrpPropertyList getGroupPropertyList() {
        return groupPropertyList;
    }

    @Override
    public String toString() {
        return "KnJsonModifyGroupPropertyDetailsRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", groupPropertyList=" + groupPropertyList +
                '}';
    }
}
