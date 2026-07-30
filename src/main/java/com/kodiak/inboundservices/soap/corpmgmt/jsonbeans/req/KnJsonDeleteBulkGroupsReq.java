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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonDeleteBulkGroupsReq {
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private final KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private final KnJsonAuthInfo authInfo;

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The Corporate Id of the Corporation", required = true)
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The filtered list of ids w.r.t. the inContext Id")
    private final KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "groupIdList", required = true)
    @Schema(description = "Format: Alphanumeric; \n" +
            "List of group ID's to be deleted", required = true)
    private List<String> groupIdList;

    @JsonProperty(value ="grpProfileName")
    @Schema(description = "Group profile name used to create group")
    private String grpProfileName;

    @JsonProperty(value ="grpProfileId")
    @Schema(description = "Group profile ID used for group creation")
    private String grpProfileID;

    public KnJsonDeleteBulkGroupsReq() {
        // Default constructor for deserialization
        this.transactionInfo = null;
        this.authInfo = null;
        this.inContextIdInfo = null;
    }

    @JsonCreator
    public KnJsonDeleteBulkGroupsReq(
        @JsonProperty(value ="transactionInfo", required = true) KnJsonTransactionInfo transactionInfo,
        @JsonProperty(value ="authInfo", required = true) KnJsonAuthInfo authInfo,
        @JsonProperty(value = "inContextIdInfo") KnJsonInContextIdInfo inContextIdInfo,
        @JsonProperty(value = "groupIdList", required = true) List<String> groupIdList) {
        this.transactionInfo = transactionInfo;
        this.authInfo = authInfo;
        this.inContextIdInfo = inContextIdInfo;
        this.groupIdList = groupIdList;
    }

    public KnJsonTransactionInfo getTransactionInfo() { return transactionInfo; }

    public KnJsonAuthInfo getAuthInfo() {  return authInfo; }

    public String getCorpId() { return corpId; }

    public void setCorpId(String corpId) { this.corpId = corpId; }

    public KnJsonInContextIdInfo getInContextIdInfo() { return inContextIdInfo; }

    public List<String> getGroupIdList() { return groupIdList; }

    public void setGroupIdList(List<String> groupIdList) { this.groupIdList = groupIdList; }

    public String getGrpProfileName() { return grpProfileName; }

    public void setGrpProfileName(String grpProfileName) { this.grpProfileName = grpProfileName; }

    public String getGrpProfileID() { return grpProfileID; }

    public void setGrpProfileID(String grpProfileID) { this.grpProfileID = grpProfileID; }

    @Override
    public String toString() {
        return "KnJsonDeleteBulkGroupsReq{" +
                ", corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", groupIdList=" + groupIdList +
                ", grpProfileName='" + grpProfileName + '\'' +
                ", grpProfileID='" + grpProfileID + '\'' +
                '}';
    }
}
