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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonGetRegionsRequest {

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Corporation ID", required = true)
    private String corpId;

    @JsonProperty(value = "hierarchy_id", required = false)
    @Schema(description = "Hierarchy ID - if not provided, returns all geocodes for Super Admin", required = false)
    private String hierarchyId;

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `inContextIdInfo`, `mdn`, etc.
     * via setter methods or reflection.
     */
    public KnJsonGetRegionsRequest() {
        this.inContextIdInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor for securely deserializing the request with mandatory fields.
     *
     * <p>This constructor initializes the request with the provided authentication and transaction information,
     * as well as the in-context ID information, ensuring that these fields are set during deserialization.</p>
     *
     * @param transactionInfo the transaction information for the API call
     * @param authInfo        the authentication information required for the request
     * @param inContextIdInfo the in-context ID information related to the request
     */
    @JsonCreator
    public KnJsonGetRegionsRequest(@JsonProperty(value = "transactionInfo") KnJsonTransactionInfo transactionInfo,
                                     @JsonProperty(value = "authInfo") KnJsonAuthInfo authInfo,
                                     @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo) {
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public String getHierarchyId() {
        return hierarchyId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public void setHierarchyId(String hierarchyId) {
        this.hierarchyId = hierarchyId;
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
}
