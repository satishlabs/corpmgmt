/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGenerateActivationCodesRequest.java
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

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGenerateActivationCodesRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "CorpId of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "mdnList", required = true)
    @Schema(description = "The list of mdns for which activation codes to be generated", required = true)
    private final KnJsonStringArray mdnList;
    @JsonProperty(value = "countryCode")
    @Schema(description = "countryCode")
    private String countryCode;
    @JsonProperty(value = "lang", defaultValue = "en-US")
    @Schema(description = "The local specific indicator. Default is US English (en-US)")
    private String lang;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `inContextIdInfo`, `mdnList`, etc.
     */
    public KnJsonGenerateActivationCodesRequest(){
        this.inContextIdInfo = null;
        this.mdnList = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor for securely deserializing the request.
     *
     * <p>Using constructor injection for fields like `transactionInfo`, `authInfo`, `mdnList`, and `inContextIdInfo`
     * helps prevent mass assignment vulnerabilities and complies with secure deserialization practices.</p>
     *
     * @param transactionInfo the transaction information to be injected during deserialization
     * @param authInfo the authorization information to be injected during deserialization
     * @param mdnList the list of MDNs for which activation codes are to be generated
     * @param inContextIdInfo the in-context ID information
     */
    @JsonCreator
    public KnJsonGenerateActivationCodesRequest(@JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
                                                @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                                @JsonProperty(value = "mdnList", required = true) KnJsonStringArray mdnList,
                                                @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo

    ){
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.mdnList = mdnList;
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

    public KnJsonStringArray getMdnList() {
        return mdnList;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

}

