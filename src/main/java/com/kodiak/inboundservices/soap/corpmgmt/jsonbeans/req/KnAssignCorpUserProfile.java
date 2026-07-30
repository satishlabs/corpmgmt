/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;

public class KnAssignCorpUserProfile {

    private final KnJsonInContextIdInfo inContextIdInfo;
    private final KnJsonTransactionInfo transactionInfo;
    private final KnJsonAuthInfo authInfo;
    private String corpId;
    //private final KnUserProfileInfo userProfileInfo;
    private String mdn;
    private String isDefaultProfile;
    private String callBackUri;
    private String userProfileId;

    public KnAssignCorpUserProfile() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
    }

    @JsonCreator
    public KnAssignCorpUserProfile(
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

    public String getMdn() {
        return mdn;
    }

    public String getIsDefaultProfile() {
        return isDefaultProfile;
    }

    public String getCallBackUri() {
        return callBackUri;
    }

    public String getUserProfileId() {
        return userProfileId;
    }

    @Override
    public String toString() {
        return "KnAssignCorpUserProfile{" +
                "inContextIdInfo=" + inContextIdInfo +
                ", transactionInfo=" + transactionInfo +
                ", authInfo=" + authInfo +
                ", corpId='" + corpId + '\'' +
                ", mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", isDefaultProfile='" + isDefaultProfile + '\'' +
                ", callBackUri='" + callBackUri + '\'' +
                ", userProfileId='" + userProfileId + '\'' +
                '}';
    }
}
