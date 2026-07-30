/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMDNInfoList;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonUserProfileSubscriberListResponse extends KnStatusInfo {

    @JsonProperty(value = "mdnInfoList",required = true)
    @Schema(description = "mdnInfoList")
    private KnJsonMDNInfoList mdnInfoList;

    public KnJsonMDNInfoList getMdnInfoList() {
        return mdnInfoList;
    }

    public void setMdnInfoList(KnJsonMDNInfoList mdnInfoList) {
        this.mdnInfoList = mdnInfoList;
    }
}
