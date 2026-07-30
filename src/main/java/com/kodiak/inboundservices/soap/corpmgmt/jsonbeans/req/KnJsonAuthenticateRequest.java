/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonAuthenticateRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonAuthenticateRequest {

    @JsonProperty(value ="idList")
    @Schema(description = "The original list of ids (either FANs or " +
            "BANs whatever came in the UI launching request)")
    private final KnJsonStringArray idList;
    @JsonProperty(value = "inContextId")
    @Schema(description = "The inContextId. e.g. BAN in context or FAN in context")
    private String inContextId;
    @JsonProperty(value ="idType")
    @Schema(description = "Format: Numeric; \n" +
            "The type of idList passed. Currently supported id types are:\n" +
            "1 – BAN\n" +
            "2 – FAN \n")
    private String idType;
    @JsonProperty(value ="extCorpId")
    @Schema(description = "The external Corporate Id of the Corporation")
    private String extCorpId;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like idList, inContextId, idType, extCorpId, authInfo, and transactionInfo
     * are set using their respective setters.
     */
    public KnJsonAuthenticateRequest() {
        this.idList = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor used for securely deserializing the request.
     *
     * <p>Using constructor injection for {@code transactionInfo} and {@code authInfo}
     * helps prevent mass assignment vulnerabilities and complies with secure deserialization
     * practices recommended by Checkmarx.</p>
     *
     * @param transactionInfo the transaction information to be injected during deserialization
     * @param idList the list of ids to be injected during deserialization
     * @param authInfo the authentication information to be injected during deserialization
     */
    @JsonCreator
    public KnJsonAuthenticateRequest(@JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
                                        @JsonProperty(value = "idList") KnJsonStringArray idList,
                                        @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo
    ) {
        this.transactionInfo = transactionInfo;
        this.idList = idList;
        this.authInfo = authInfo;
    }

    public KnJsonStringArray getIdList() {
        return idList;
    }

    public String getInContextId() {
        return inContextId;
    }

    public void setInContextId(String inContextId) {
        this.inContextId = inContextId;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public void setExtCorpId(String extCorpId) {
        this.extCorpId = extCorpId;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

}
