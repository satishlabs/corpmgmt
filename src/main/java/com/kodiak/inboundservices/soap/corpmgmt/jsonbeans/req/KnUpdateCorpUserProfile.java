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

import java.util.ArrayList;

public class KnUpdateCorpUserProfile {
    private final KnJsonInContextIdInfo inContextIdInfo;
    private final KnJsonTransactionInfo transactionInfo;
    private final KnJsonAuthInfo authInfo;
    private String corpId;
    private String userProfileId;
    private final KnModifyUserProfileInfo modifyUserProfileInfo;
    private String callBackUri;
    private final ArrayList<String> addedOwnerIdList;
    private final ArrayList<String> removedOwnerIdList;
    private String sharingEnabled;
    private final ArrayList<String> addUserProfileSharedCorpList;
    private final ArrayList<String> removeUserProfileSharedCorpList;
    private String videoPermission;

    public KnUpdateCorpUserProfile() {
        // Default constructor for deserialization
        this.inContextIdInfo = null;
        this.transactionInfo = null;
        this.authInfo = null;
        this.modifyUserProfileInfo = null;
        this.addedOwnerIdList = null;
        this.removedOwnerIdList = null;
        this.addUserProfileSharedCorpList = null;
        this.removeUserProfileSharedCorpList = null;
    }

    @JsonCreator
    public KnUpdateCorpUserProfile(
        @JsonProperty("inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty("transactionInfo") KnJsonTransactionInfo transactionInfo,
        @JsonProperty("authInfo") KnJsonAuthInfo authInfo,
        @JsonProperty("modifyUserProfileInfo") KnModifyUserProfileInfo modifyUserProfileInfo,
        @JsonProperty("addedOwnerIdList") ArrayList<String> addedOwnerIdList,
        @JsonProperty("removedOwnerIdList") ArrayList<String> removedOwnerIdList,
        @JsonProperty("addUserProfileSharedCorpList") ArrayList<String> addUserProfileSharedCorpList,
        @JsonProperty("removeUserProfileSharedCorpList") ArrayList<String> removeUserProfileSharedCorpList) {
        this.inContextIdInfo = inContextIdInfo;
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.modifyUserProfileInfo = modifyUserProfileInfo;
        this.addedOwnerIdList = addedOwnerIdList;
        this.removedOwnerIdList = removedOwnerIdList;
        this.addUserProfileSharedCorpList = addUserProfileSharedCorpList;
        this.removeUserProfileSharedCorpList = removeUserProfileSharedCorpList;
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

    public KnModifyUserProfileInfo getModifyUserProfileInfo() {
        return modifyUserProfileInfo;
    }

    public String getCallBackUri() {
        return callBackUri;
    }

    public ArrayList<String> getAddedOwnerIdList() {
        return addedOwnerIdList;
    }

    public ArrayList<String> getRemovedOwnerIdList() {
        return removedOwnerIdList;
    }

    public String getSharingEnabled() { return sharingEnabled; }

    public ArrayList<String> getAddUserProfileSharedCorpList() { return addUserProfileSharedCorpList; }

    public ArrayList<String> getRemoveUserProfileSharedCorpList() { return removeUserProfileSharedCorpList; }
    public String getVideoPermission() {
        return videoPermission;
    }

    public void setVideoPermission(String videoPermission) {
        this.videoPermission = videoPermission;
    }
    @Override
    public String toString() {
        return "KnUpdateCorpUserProfile{" +
                "inContextIdInfo=" + inContextIdInfo +
                ", transactionInfo=" + transactionInfo +
                ", authInfo=" + authInfo +
                ", corpId='" + corpId + '\'' +
                ", userProfileId='" + userProfileId + '\'' +
                ", modifyUserProfileInfo=" + modifyUserProfileInfo +
                ", callBackUri=" + callBackUri +
                ", addedOwnerIdList=" + addedOwnerIdList +
                ", removedOwnerIdList=" + removedOwnerIdList +
                ", sharingEnabled=" + sharingEnabled +
                ", addUserProfileSharedCorpList=" + addUserProfileSharedCorpList +
                ", removeUserProfileSharedCorpList=" + removeUserProfileSharedCorpList +
                ", videoPermission='" + videoPermission + '\'' +
                '}';
    }
}
