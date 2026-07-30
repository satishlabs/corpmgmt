/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCorporateFSResponse extends KnStatusInfo {

    @JsonProperty(value = "corporateFS")
    @Schema(description = "corporateFS is wrapper to accommodate the pttRecording, dataRecording and videoRecording")
    private KnCorpGetCorpFSResponse corporateFSInfo ;

    public KnCorpGetCorpFSResponse getCorporateFSInfo() {
        return corporateFSInfo;
    }

    public void setCorporateFSInfo(KnCorpGetCorpFSResponse corporateFSInfo) {
        this.corporateFSInfo = corporateFSInfo;
    }

    @Override
    public String toString() {
        return "KnJsonCorporateFSResponse{" +
                "corporateFSInfo=" + corporateFSInfo +
                '}';
    }
}
