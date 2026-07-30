/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonCreateHirarchyRequest {

    @JsonProperty(value = "authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private KnJsonAuthInfo authInfo;

    @JsonProperty(value = "transactionInfo", required = true)
    @Schema(description = "Transaction Information", required = true)
    private KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Corporate ID", required = true)
    private String corpId;

    @JsonProperty(value = "idDetailsList")
    @Schema(description = "The id details list containing the Corporate hierarchy details", required = true)
    private KnJsonIdDetailsListRequest idDetailsList;

    @JsonProperty(value = "removedHierarchy")
    @JsonAlias("idKeyList")
    @Schema(description = "List of hierarchy ULIDs to be removed (for deleteHierarchy). Accepts 'removedHierarchy' or 'idKeyList' in JSON.")
    private List<String> removedHierarchy;

    @JsonProperty(value = "extCorpId")
    @Schema(description = "External Corporate ID")
    private String extCorpId;

    @JsonProperty(value = "admin")
    @Schema(description = "Admin identifier")
    private String admin;

    @JsonProperty(value = "inContextIdInfo", required = true)
    @Schema(description = "In-Context ID Information", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private KnInContextIdInfo inContextIdInfo;


    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    public void setAuthInfo(KnJsonAuthInfo authInfo) {
        this.authInfo = authInfo;
    }

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public void setTransactionInfo(KnJsonTransactionInfo transactionInfo) {
        this.transactionInfo = transactionInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnJsonIdDetailsListRequest getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnJsonIdDetailsListRequest idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public List<String> getRemovedHierarchy() {
        return removedHierarchy;
    }

    public void setRemovedHierarchy(java.util.List<String> removedHierarchy) {
        this.removedHierarchy = removedHierarchy;
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public void setExtCorpId(String extCorpId) {
        this.extCorpId = extCorpId;
    }

    public String getAdmin() {
        return admin;
    }

    public void setAdmin(String admin) {
        this.admin = admin;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    @Override
    public String toString() {
        return "KnJsonCreateHirarchyRequest{" +
                "authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", corpId='" + corpId + '\'' +
                ", idDetailsList=" + idDetailsList +
                ", removedHierarchy=" + removedHierarchy +
                ", extCorpId='" + extCorpId + '\'' +
                '}';
    }
}