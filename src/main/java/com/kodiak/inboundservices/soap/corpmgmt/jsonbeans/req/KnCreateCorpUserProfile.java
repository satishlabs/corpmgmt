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

import java.util.List;

public class KnCreateCorpUserProfile {

    private final KnJsonInContextIdInfo inContextIdInfo;
    private final KnJsonTransactionInfo transactionInfo;
    private final KnJsonAuthInfo authInfo;
    private String corpId;
    private final KnUserProfileInfo userProfileInfo;
    private final List<String> ownerIdList;
    private String sharingEnabled;
    private final List<String> userProfileSharedCorpList;

    public KnCreateCorpUserProfile() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
        this.userProfileInfo = null;
        this.ownerIdList = null;
        this.userProfileSharedCorpList = null;
    }

    @JsonCreator
    public KnCreateCorpUserProfile(
        @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
        @JsonProperty("authInfo") KnJsonAuthInfo authInfo,
        @JsonProperty("userProfileInfo") KnUserProfileInfo userProfileInfo,
        @JsonProperty("ownerIdList") List<String> ownerIdList,
        @JsonProperty("userProfileSharedCorpList") List<String> userProfileSharedCorpList) {
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.userProfileInfo = userProfileInfo;
        this.ownerIdList = ownerIdList;
        this.userProfileSharedCorpList = userProfileSharedCorpList;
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

    public KnUserProfileInfo getUserProfileInfo() {
        return userProfileInfo;
    }

    public List<String> getOwnerIdList() {
        return ownerIdList;
    }

    public String getSharingEnabled() {
        return sharingEnabled;
    }

    public List<String> getUserProfileSharedCorpList() {
        return userProfileSharedCorpList;
    }

    @Override
    public String toString() {
        return "KnCreateCorpUserProfile{" +
                "inContextIdInfo=" + inContextIdInfo +
                ", transactionInfo=" + transactionInfo +
                ", authInfo=" + authInfo +
                ", corpId='" + corpId + '\'' +
                ", userProfileInfo=" + userProfileInfo +
                ", ownerIdList=" + ownerIdList +
                ", sharingEnabled=" + sharingEnabled +
                ", userProfileSharedCorpList=" + userProfileSharedCorpList +
                '}';
    }
}
