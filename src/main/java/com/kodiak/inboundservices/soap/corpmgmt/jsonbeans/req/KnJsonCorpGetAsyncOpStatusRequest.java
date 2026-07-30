/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public class KnJsonCorpGetAsyncOpStatusRequest extends KnJsonSubscribersRequest{

    @JsonProperty(value = "corpId")
    @Schema(description = "corpId")
    private String corpId;

    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "inContextIdInfo")
    private KnJsonInContextIdInfo inContextIdInfo;

    @JsonProperty(value = "txnList")
    @Schema(description = "The transaction info list ")
    private List<String> txnList;

    public List<String> getTxnList() {
        return txnList;
    }

    public void setTxnList(List<String> txnList) {
        this.txnList = txnList;
    }

    @Override
    public String toString() {
        return "KnJsonCorpGetAsyncOpStatusRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", txnList=" + txnList +
                '}';
    }
}
