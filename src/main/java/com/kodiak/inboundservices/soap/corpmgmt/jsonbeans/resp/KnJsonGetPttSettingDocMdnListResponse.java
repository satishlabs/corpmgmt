/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMDN;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonGetPttSettingDocMdnListResponse extends KnStatusInfo {


    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private KnJsonTransactionInfo transactionInfo;
    @JsonProperty(value = "mdnList")
    @Schema(description = "mdnList")
    private List<KnJsonMDN> mdnList;
    @JsonProperty(value = "corpid")
    @Schema(description = "corpid")
    private String corpid;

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

    public List<KnJsonMDN> getMdnList() {
        return mdnList;
    }

    public void setMdnList(List<KnJsonMDN> mdnList) {
        this.mdnList = mdnList;
    }

    public String getCorpid() {
        return corpid;
    }

    public void setCorpid(String corpid) {
        this.corpid = corpid;
    }

    @Override
    public String toString() {
        return "KnJsonGetPttSettingDocMdnListResponse{" +
                "authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", mdnList=" + mdnList +
                ", corpid='" + corpid + '\'' +
                '}';
    }
}
