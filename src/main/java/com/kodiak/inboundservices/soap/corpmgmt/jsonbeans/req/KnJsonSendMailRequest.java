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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMailInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSendMailRequest {
    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "subscriberMdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The subscriberMdn number", required = true)
    private String subscriberMdn;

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
     * for deserializing non-final fields via setter methods or reflection.
     * Fields like corpId, subscriberMdn, mailInfo, authInfo, and transactionInfo are set using their respective setters.
     */
    public KnJsonSendMailRequest() {
        this.inContextIdInfo = null;
        this.mailInfo = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    /**
     * Constructor used specifically for securely deserializing the required fields.
     *
     * <p>By setting the required fields via constructor injection instead of setters,
     * this approach mitigates mass assignment vulnerabilities and satisfies
     * Checkmarx static code analysis for secure deserialization.</p>
     *
     * @param mailInfo the mail information to be injected during deserialization
     * @param authInfo the authorization information to be injected during deserialization
     * @param transactionInfo the transaction information to be injected during deserialization
     * @param inContextIdInfo the in-context ID information, can be null
     */
    @JsonCreator
    public KnJsonSendMailRequest(@JsonProperty(value = "mailInfo", required = true) KnJsonMailInfo mailInfo,
                                 @JsonProperty(value = "authInfo", required = true) KnJsonAuthInfo authInfo,
                                 @JsonProperty(value = "transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
                                 @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo){
        this.mailInfo = mailInfo;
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

    public String getSubscriberMdn() {
        return subscriberMdn;
    }

    public void setSubscriberMdn(String subscriberMdn) {
        this.subscriberMdn = subscriberMdn;
    }

    public KnJsonMailInfo getMailInfo() {
        return mailInfo;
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
