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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetDeviceListRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value ="nextToken")
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the next index from which fetching to be performed", allowableValues = "0")
    private String nextToken;
    @JsonProperty(value ="filterType")
    @Schema(description = "Format: Numeric; \n" +
            "Device categorization: " +
            "1- All Devices\n" +
            "2- Internal Interop Devices.\n", allowableValues = "0")
    private String filterType;
    @JsonProperty(value ="fetchSize")
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the size of the current fetch. Max value supported is configurable", allowableValues = "1000")
    private String fetchSize;
    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    public KnJsonGetDeviceListRequest() {
        // Default constructor for deserialization
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonGetDeviceListRequest(
        @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public String getNextToken() {
        return nextToken;
    }

    public String getFilterType() {
        return filterType;
    }

    public String getFetchSize() {
        return fetchSize;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public String toString() {
        return "KnJsonGetDeviceListRequest{" +
                "corpId='" + corpId + '\'' +
                ", nextToken='" + nextToken + '\'' +
                ", filterType='" + filterType + '\'' +
                ", fetchSize='" + fetchSize + '\'' +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}
