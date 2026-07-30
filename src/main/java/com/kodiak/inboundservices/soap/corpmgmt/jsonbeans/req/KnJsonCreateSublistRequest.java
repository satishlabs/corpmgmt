/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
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
public class KnJsonCreateSublistRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextId. e.g. BAN in context or FAN in context")
    private final KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value ="sublistName", required = true)
    @Schema(description = "The name of the Sublist", required = true)
    private String sublistName;
    @JsonProperty(value ="mdnList")
    @Schema(description = "The list of mdns to be included into the Sublist")
    private final KnJsonStringArray mdnList;
    @JsonProperty(value ="distribution")
    @Schema(description = "Format: Boolean; \n" +
            "This flag will indicate if the Sublist needs to be distributed " +
            "to the members by default")
    private String distribution;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value ="listType", required = true)
    @Schema(description = "userProfileListType flag for API", required = true)
    private Integer userProfileListType;
    @JsonProperty(value ="listDistribution", required = true)
    @Schema(description = "listDistribution flag for API", required = true)
    private Integer listDistribution;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     */
    public KnJsonCreateSublistRequest() {
        // Default constructor
        this.inContextIdInfo = null;
        this.mdnList = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor for securely deserializing the {@code inContextIdInfo} field.
     *
     * <p>Using constructor injection for {@code inContextIdInfo} helps prevent mass assignment vulnerabilities
     * and complies with secure deserialization practices recommended by Checkmarx.</p>
     *
     * @param inContextIdInfo the in-context ID information to be injected during deserialization
     */
    @JsonCreator
    public KnJsonCreateSublistRequest(
            @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
            @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
            @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
            @JsonProperty(value = "mdnList") KnJsonStringArray mdnList) {
        this.inContextIdInfo = inContextIdInfo;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.mdnList = mdnList;
    }

    public String getCorpId() {
        return corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getSublistName() {
        return sublistName;
    }

    public KnJsonStringArray getMdnList() {
        return mdnList;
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

    public Integer getUserProfileListType() {
        return userProfileListType;
    }

    public Integer getListDistribution() {
        return listDistribution;
    }
}
