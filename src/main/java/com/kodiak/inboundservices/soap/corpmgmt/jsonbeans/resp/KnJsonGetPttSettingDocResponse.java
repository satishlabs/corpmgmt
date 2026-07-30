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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMDN;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonPTTSettingDocDetail;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonGetPttSettingDocResponse extends KnStatusInfo {




    @JsonProperty(value ="authInfo")
    @Schema(description = "Authorization Header")
    private KnJsonAuthInfo authInfo;
    @JsonProperty(value ="transactionInfo")
    @Schema(description = "Transaction info for API")
    private KnJsonTransactionInfo transactionInfo;
    @JsonProperty(value = "corpid")
    @Schema(description = "corpid")
    private String corpid;
    @JsonProperty(value = "pttSettingDocDetail")
    @Schema(description = "pttSettingDocDetail")
    private KnJsonPTTSettingDocDetail pttSettingDocDetail;

    @Override
    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    @Override
    public void setAuthInfo(KnJsonAuthInfo authInfo) {
        this.authInfo = authInfo;
    }

    @Override
    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public void setTransactionInfo(KnJsonTransactionInfo transactionInfo) {
        this.transactionInfo = transactionInfo;
    }

    public String getCorpid() {
        return corpid;
    }

    public void setCorpid(String corpid) {
        this.corpid = corpid;
    }

    public KnJsonPTTSettingDocDetail getPttSettingDocDetail() {
        return pttSettingDocDetail;
    }

    public void setPttSettingDocDetail(KnJsonPTTSettingDocDetail pttSettingDocDetail) {
        this.pttSettingDocDetail = pttSettingDocDetail;
    }

    @Override
    public String toString() {
        return "KnJsonGetPttSettingDocResponse{" +
                "authInfo=" + authInfo +
                ", transactionInfo=" + transactionInfo +
                ", corpid='" + corpid + '\'' +
                ", pttSettingDocDetail=" + pttSettingDocDetail +
                '}';
    }
}
