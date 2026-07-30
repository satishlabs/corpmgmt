/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonPushSublistRequest.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonPushSublistRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "mdnList", required = true)
    @Schema(description = "The list of mdns for which activation codes to be generated", required = true)
    private KnJsonStringArray mdnList;
    @JsonProperty(value = "sublistId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Sublist Id", required = true)
    private String sublistId;
    @JsonProperty(value = "sublistIds")
    @Schema(description = "The Sublist Ids")
    private KnJsonStringArray sublistIds;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private KnJsonTransactionInfo transactionInfo;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnJsonInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public KnJsonStringArray getMdnList() {
        return mdnList;
    }

    public void setMdnList(KnJsonStringArray mdnList) {
        this.mdnList = mdnList;
    }

    public String getSublistId() {
        return sublistId;
    }

    public void setSublistId(String sublistId) {
        this.sublistId = sublistId;
    }

    public KnJsonStringArray getSublistIds() {
        return sublistIds;
    }

    public void setSublistIds(KnJsonStringArray sublistIds) {
        this.sublistIds = sublistIds;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public void setAuthInfo(KnJsonAuthInfo authInfo) {
        this.authInfo = authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public void setTransactionInfo(KnJsonTransactionInfo transactionInfo) {
        this.transactionInfo = transactionInfo;
    }
}
