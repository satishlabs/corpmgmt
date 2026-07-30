/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnAllocationDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonAllocateSubsRequest {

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
    @JsonProperty("allocationList")
    private List<KnAllocationDTO> allocationList;

    @JsonProperty("admin")
    @Schema(description = "Admin user id who initiated the request")
    private String admin;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `inContextIdInfo`, `mdn`, etc.
     * via setter methods or reflection.
     */
    public KnJsonAllocateSubsRequest() {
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
    public KnJsonAllocateSubsRequest(@JsonProperty(value = "transactionInfo") KnJsonTransactionInfo transactionInfo,
                                     @JsonProperty(value = "authInfo") KnJsonAuthInfo authInfo,
                                     @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo) {
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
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

    public List<KnAllocationDTO> getAllocationList() {
        return allocationList;
    }

    public void setAllocationList(List<KnAllocationDTO> allocationList) {
        this.allocationList = allocationList;
    }

    public String getAdmin() {
        return admin;
    }

    public void setAdmin(String admin) {
        this.admin = admin;
    }
}
