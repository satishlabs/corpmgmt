/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;

public class KnDeleteCorpUserProfile {

    private final KnJsonInContextIdInfo inContextIdInfo;
    private final KnJsonTransactionInfo transactionInfo;
    private final KnJsonAuthInfo authInfo;
    private String corpId;
    private String userProfileId;

    public KnDeleteCorpUserProfile() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnDeleteCorpUserProfile(
        @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
        @JsonProperty("authInfo") KnJsonAuthInfo authInfo) {
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public String getUserProfileId() {
        return userProfileId;
    }

    @Override
    public String toString() {
        return "KnDeleteCorpUserProfile{" +
                "inContextIdInfo=" + inContextIdInfo +
                ", transactionInfo=" + transactionInfo +
                ", authInfo=" + authInfo +
                ", corpId='" + corpId + '\'' +
                ", userProfileId='" + userProfileId + '\'' +
                '}';
    }
}
