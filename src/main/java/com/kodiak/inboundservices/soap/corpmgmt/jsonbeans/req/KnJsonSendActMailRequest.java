/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSendActMailRequest.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMailInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSendActMailRequest {

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "mdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The MDN number", required = true)
    private String mdn;
    @JsonProperty(value = "clientType", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The clientType of the Subscriber\n" +
            "1 - Handset\n" +
            "2 – Desktop client\n" +
            "3 – Dispatcher client\n" +
            "4 – PoC donor radio \n" +
            "5 – Wi-Fi Only client\n" +
            "6 – 3rd Party PoC Client\n" +
            "10 – Cross Carrier\n" +
            "11 – PDV\n" +
            "12 – 3rd Party Dispatcher Client\n" +
            "13 – Mobile API Client \n" +
            "14 - PTT Radio Handset Client \n" +
            "15 - PTT Radio Cross Carrier Client \n" +
            "16 - PTT Radio Wifi Only Client\n", required = true)
    private String clientType;
    @JsonProperty(value = "activationCode", required = true)
    @Schema(description = "The Activation code", required = true)
    private String activationCode;
    @JsonProperty(value = "parentId")
    @Schema(description = "The parentId. E.g. in this case BAN Id is the parent of the Subscriber")
    private String parentId;
    @JsonProperty(value = "firstName")
    @Schema(description = "First name of the subscriber")
    private String firstName;
    @JsonProperty(value = "lastName")
    @Schema(description = "Last name of the subscriber")
    private String lastName;
    @JsonProperty(value = "mailInfo", required = true)
    @Schema(description = "The mail information", required = true)
    private final KnJsonMailInfo mailInfo;
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    /**
     * Default no-argument constructor required by frameworks (e.g., Jackson, Spring)
     * for deserializing fields like `corpId`, `inContextIdInfo`, `mdn`, etc.
     * via setter methods or reflection.
     */
    public KnJsonSendActMailRequest(){
        this.inContextIdInfo = null;
        this.mailInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor for securely deserializing the request with mandatory fields.
     *
     * <p>This constructor initializes the request with the provided authentication and transaction information,
     * as well as the in-context ID information, ensuring that these fields are set during deserialization.</p>
     *
     * @param transactionInfo   the transaction information for the API call
     * @param authInfo          the authentication information required for the request
     * @param inContextIdInfo   the in-context ID information related to the request
     * @param mailInfo          the mail information required for sending activation mail
     */
    @JsonCreator
    public KnJsonSendActMailRequest(@JsonProperty(value ="transactionInfo") KnJsonTransactionInfo transactionInfo,
                                    @JsonProperty(value ="authInfo") KnJsonAuthInfo authInfo,
                                    @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
                                    @JsonProperty(value = "mailInfo",required = true) KnJsonMailInfo mailInfo
    ){
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
        this.mailInfo = mailInfo;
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

    public String getActivationCode() {
        return activationCode;
    }

    public void setActivationCode(String activationCode) {
        this.activationCode = activationCode;
    }

    public KnJsonMailInfo getMailInfo() {
        return mailInfo;
    }

    public String getClientType() {
        return clientType;
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

}
