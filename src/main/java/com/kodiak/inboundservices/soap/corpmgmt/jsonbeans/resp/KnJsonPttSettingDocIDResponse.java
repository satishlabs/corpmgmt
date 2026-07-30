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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonPTTSettingDocIds;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonPttSettingDocIDResponse extends KnStatusInfo {
    @JsonProperty(value = "pttSettingDocList")
    @Schema(description = "its list of pttSettingDocIds")
    private List<KnJsonPTTSettingDocIds> pttSettingDocList;



    public List<KnJsonPTTSettingDocIds> getPttSettingDocList() {
        return pttSettingDocList;
    }

    public void setPttSettingDocList(List<KnJsonPTTSettingDocIds> pttSettingDocList) {
        this.pttSettingDocList = pttSettingDocList;
    }

    @Override
    public String toString() {
        return "KnJsonPttSettingDocIDResponse{" +
                "pttSettingDocList=" + pttSettingDocList +
                '}';
    }
}
