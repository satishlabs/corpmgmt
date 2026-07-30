/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonGroupRehomeRequest {

    @JsonProperty(value = "extcorpId", required = true)
    @Schema(description = "Format: String; \n" +
            "External Corporate Id of the Corporation", required = true)
    private String extcorpId;

    @JsonProperty(value = "groupIds", required = true)
    @Schema(description = "groupIds: List of group Ids to be rehomed", required = true)
    private final KnJsonStringArray groupIds;

    @JsonProperty(value = "pocHomeId", required = true)
    @Schema(description = "Format: String; \n" +
            "The target PoC Home Id to which the groups will be rehomed", required = true)
    private String pocHomeId;

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     */
    public KnJsonGroupRehomeRequest() {
        this.groupIds = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor used specifically for securely deserializing final fields.
     *
     * <p>By setting final fields via constructor injection instead of setters,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param groupIds         the list of group IDs to be rehomed
     * @param authInfo         the authorization information to be injected during deserialization
     * @param transactionInfo  the transaction information to be injected during deserialization
     */
    @JsonCreator
    public KnJsonGroupRehomeRequest(
            @JsonProperty(value = "groupIds", required = true) KnJsonStringArray groupIds,
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.groupIds = groupIds;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
    }

    public String getExtcorpId() {
        return extcorpId;
    }

    public void setExtcorpId(String extcorpId) {
        this.extcorpId = extcorpId;
    }

    public KnJsonStringArray getGroupIds() {
        return groupIds;
    }

    public String getPocHomeId() {
        return pocHomeId;
    }

    public void setPocHomeId(String pocHomeId) {
        this.pocHomeId = pocHomeId;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public String toString() {
        return "KnJsonGroupRehomeRequest{" +
                "extcorpId='" + extcorpId + '\'' +
                ", groupIds=" + groupIds +
                ", pocHomeId='" + pocHomeId + '\'' +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}
