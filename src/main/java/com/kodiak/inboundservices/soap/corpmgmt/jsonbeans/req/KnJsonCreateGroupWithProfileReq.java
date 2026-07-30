/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public class KnJsonCreateGroupWithProfileReq {

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value ="corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "CorpId of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextId. e.g. BAN in context or FAN in context")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value ="grpProfileName")
    @Schema(description = "Group profile name used to create group")
    private String grpProfileName;

    @JsonProperty(value ="grpProfileId")
    @Schema(description = "Group profile ID used for group creation")
    private String grpProfileID;

    @JsonProperty(value ="groupName", required = true)
    @Schema(description = "Name of the Corporate group being created", required = true)
    private String groupName;

    @JsonProperty(value ="groupMembers")
    @Schema(description = "Group Member details")
    private final KnJsonContactList groupMembers;

    @JsonProperty(value ="sublistMemberProperties")
    @Schema(description = "Sublist Members details")
    private final KnJsonContactList sublistMemberProperties;

    @JsonProperty(value ="sublistIds")
    @Schema(description = "The list of Sublist Ids")
    private final KnJsonStringArray sublistIds;

    @JsonProperty(value = "grpShared")
    @Schema(description = "Format: Numeric; \n" +
            "Indicates whether the group is shared (1 = shared, 0 = not shared)")
    private String grpShared;

    @JsonProperty(value = "grpSharedCopList")
    @Schema(description = "List of corporations the group is shared with, including hierarchy scopes")
    private List<KnJsonGrpSharedCorpInfo> grpSharedCopList;

    public KnJsonCreateGroupWithProfileReq() {
        // Default constructor for deserialization
        this.authInfo = null;
        this.transactionInfo = null;
        this.inContextIdInfo = null;
        this.groupMembers = null;
        this.sublistMemberProperties = null;
        this.sublistIds = null;
    }

    @JsonCreator
    public KnJsonCreateGroupWithProfileReq(
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value ="groupMembers") KnJsonContactList groupMembers,
        @JsonProperty(value ="sublistMemberProperties") KnJsonContactList sublistMemberProperties,
        @JsonProperty(value ="sublistIds") KnJsonStringArray sublistIds) {
        this.authInfo = authInfo;
        this.transactionInfo = transactionInfo;
        this.inContextIdInfo = inContextIdInfo;
        this.groupMembers = groupMembers;
        this.sublistMemberProperties = sublistMemberProperties;
        this.sublistIds = sublistIds;
    }

    public String getCorpId() {
        return corpId;
    }

    public KnJsonInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public String getGroupName() {
        return groupName;
    }

    public KnJsonContactList getGroupMembers() {
        return groupMembers;
    }

    public KnJsonContactList getSublistMemberProperties() {
        return sublistMemberProperties;
    }

    public KnJsonStringArray getSublistIds() {
        return sublistIds;
    }

    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public String getGrpProfileName() {
        return grpProfileName;
    }

    public String getGrpProfileID() {
        return grpProfileID;
    }

    public String getGrpShared() {
        return grpShared;
    }

    public void setGrpShared(String grpShared) {
        this.grpShared = grpShared;
    }

    public List<KnJsonGrpSharedCorpInfo> getGrpSharedCopList() {
        return grpSharedCopList;
    }

    public void setGrpSharedCopList(List<KnJsonGrpSharedCorpInfo> grpSharedCopList) {
        this.grpSharedCopList = grpSharedCopList;
    }

    @Override
    public String toString() {
        return "KnJsonCreateGroupRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", grpProfileName='" + grpProfileName + '\'' +
                ", grpProfileID='" + grpProfileID + '\'' +
                ", groupName='" + groupName + '\'' +
                ", groupMembers=" + groupMembers +
                ", sublistMemberProperties=" + sublistMemberProperties +
                ", sublistIds=" + sublistIds +
                ", grpShared='" + grpShared + '\'' +
                ", grpSharedCopList=" + grpSharedCopList +
                '}';
    }
}
