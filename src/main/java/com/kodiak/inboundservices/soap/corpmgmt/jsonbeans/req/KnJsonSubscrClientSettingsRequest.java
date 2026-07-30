/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.commdto.common.KnJsonClientSettings;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSubsProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubscrClientSettingsRequest extends KnJsonSubscribersRequest{

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "mdnList", required = true)
    @Schema(description = "Format: String; \n" +
            "mdn of the mdn", required = true)
    private List<String>  mdnList;

    @Schema(description = "Format: String; \n" +
            "clientSettings to set the recording status. value is String and can have ‘1’ or '2' or '3' ")
    @JsonProperty(value ="clientSettings")
    private final KnJsonClientSettings clientSettings;

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private final String corpId;

    public String getSubscriberMDN() {
        return subscriberMDN;
    }

    private String subscriberMDN;

    public KnJsonSubsProperty getSubsProperties() {
        return subsProperties;
    }

    private final KnJsonSubsProperty subsProperties;

    public KnJsonSubscrClientSettingsRequest() {
        // Default constructor for deserialization
        this.authInfo = null;
        this.transactionInfo = null;
        this.inContextIdInfo = null;
        this.clientSettings = null;
        this.subsProperties = null;
        this.corpId = null;
    }

    @JsonCreator
    public KnJsonSubscrClientSettingsRequest(
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value = "mdnList", required = true) List<String> mdnList,
        @JsonProperty(value ="clientSettings") KnJsonClientSettings clientSettings,
        @JsonProperty("subsProperties") KnJsonSubsProperty subsProperties,
        @JsonProperty(value = "corpId", required = true) String corpId) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.inContextIdInfo = inContextIdInfo;
        this.mdnList = mdnList;
        this.clientSettings = clientSettings;
        this.subsProperties = subsProperties;
        this.corpId = corpId;
    }

    public String getCorpId() {
        return corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public List<String>  getMdnList() {
        return mdnList;
    }

    public void getMdnList(List<String> mdnList) {
        this.mdnList = mdnList;
    }

    public KnJsonClientSettings getClientSettings() {
        return clientSettings;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public String toString() {
        return "KnJsonSubscrClientSettingsRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", mdn=" + mdnList +
                ", clientSettings='" + clientSettings + '\'' +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                '}';
    }
}
