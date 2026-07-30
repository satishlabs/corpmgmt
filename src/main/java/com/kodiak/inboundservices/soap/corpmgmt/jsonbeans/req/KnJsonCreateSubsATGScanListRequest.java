/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnJsonCreateSubsATGScanListRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Saurabh Kumar      Jan 10, 2019      9.03
 * <p/>
 * <p/>
 * 9th Floor, MFar Manyata Tech Park
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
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
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCreateSubsATGScanListRequest {
    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "subscriberMdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = true)
    private String subscriberMdn;

    @JsonProperty(value = "addlTalkGroups", required = true)
    @Schema(description = "addlTalkGroups", required = true)
    private final List<KnJsonAddlTalkGroup> addlTalkGroups;

    @JsonProperty(value ="authInfo", required = false)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;
    @JsonProperty(value = "mode", defaultValue = "1")
    @Schema(description = "Format: Numeric; \n" +
            "The scan mode of the scanlist: \n" +
            "0 – disabled\n" +
            "1 – enabled\n")
    private String mode;

    public KnJsonCreateSubsATGScanListRequest() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.addlTalkGroups = null;
        this.authInfo = null;
        this.transactionInfo = null;
    }

    @JsonCreator
    public KnJsonCreateSubsATGScanListRequest(
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value = "addlTalkGroups", required = true) List<KnJsonAddlTalkGroup> addlTalkGroups,
        @JsonProperty(value ="authInfo", required = false) KnJsonAuthInfo authInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.addlTalkGroups = addlTalkGroups;
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getSubscriberMdn() {
        return subscriberMdn;
    }

    public List<KnJsonAddlTalkGroup> getAddlTalkGroups() {
        return addlTalkGroups;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public String getMode() {
        return mode;
    }

    @Override
    public String toString() {
        return "KnJsonAddlTGCopyPasteRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", subscriberMdn='" + KnGDPRTemplate.mdn(subscriberMdn) + '\'' +
                ", addlTalkGroups=" + addlTalkGroups +
                ", authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", mode='" + mode + '\'' +
                '}';
    }
}
