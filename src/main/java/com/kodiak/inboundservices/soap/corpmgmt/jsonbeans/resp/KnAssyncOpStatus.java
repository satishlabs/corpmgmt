/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.List;

public class KnAssyncOpStatus extends KnStatusInfo {
    @JsonProperty(value = "txnListInfo")
    @Schema(description = "txnListInfo")
    private List<KnTransactioInfo> txnListInfo;

    public List<KnTransactioInfo> getTxnListInfo() {
        return txnListInfo;
    }

    public void setTxnListInfo(List<KnTransactioInfo> txnListInfo) {
        this.txnListInfo = txnListInfo;
    }
}
