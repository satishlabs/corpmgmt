/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGenerateActCodeRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGenerateActCodeRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "CorpId of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "mdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "mdn number of the contact. Can have a prefix ‘+’", required = true)
    private String mdn;
    @JsonProperty(value = "lang", defaultValue = "en-US")
    @Schema(description = "The local specific indicator. Default is US English (en-US)")
    private String lang;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `mdn`, `lang`, etc.,
     * via setter methods or reflection.
     */
    KnJsonGenerateActCodeRequest(){
    }

    /**
     * Constructor for securely deserializing the request with mandatory fields.
     *
     * <p>This constructor initializes the request with the provided authentication and transaction information,
     * as well as the in-context ID information, ensuring that these fields are set during deserialization.</p>
     *
     * @param authInfo          the authentication information required for the request
     * @param transactionInfo   the transaction information for the API call
     * @param inContextIdInfo   the in-context ID information related to the request
     */
    @JsonCreator
    KnJsonGenerateActCodeRequest(@JsonProperty(value ="authInfo") KnJsonAuthInfo authInfo,
                                 @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
                                 @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo

    ){
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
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

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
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
