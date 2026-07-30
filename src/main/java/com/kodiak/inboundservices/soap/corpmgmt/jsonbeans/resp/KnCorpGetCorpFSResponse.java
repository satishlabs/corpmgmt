/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.couchbase.client.core.deps.com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonInclude;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnCorpGetCorpFSResponse {

    @JsonProperty(value = "pttRecording")
    @Schema(description = "Format: Boolean; \n" +
            "pttRecording")
    private String pttRecording;

    @JsonProperty(value = "dataRecording")
    @Schema(description = "Format: Boolean; \n" +
            "dataRecording")
    private String dataRecording;

    @JsonProperty(value = "videoRecording")
    @Schema(description = "Format: Boolean; \n" +
            "videoRecording")
    private String videoRecording;

    @JsonProperty(value = "selfDnDPrivilege")
    @Schema(description = "Format: Boolean; \n" +
            "selfDnDPrivilege")
    private String selfDnDPrivilege;

    public String getPttRecording() {
        return pttRecording;
    }

    public void setPttRecording(String pttRecording) {
        this.pttRecording = pttRecording;
    }

    public String getDataRecording() {
        return dataRecording;
    }

    public void setDataRecording(String dataRecording) {
        this.dataRecording = dataRecording;
    }

    public String getVideoRecording() {
        return videoRecording;
    }

    public void setVideoRecording(String videoRecording) {
        this.videoRecording = videoRecording;
    }

    public String getSelfDnDPrivilege() { return selfDnDPrivilege; }

    public void setSelfDnDPrivilege(String selfDnDPrivilege) { this.selfDnDPrivilege = selfDnDPrivilege; }

    @Override
    public String toString() {
        return "KnJsonCorporateFSInfo{" +
                "pttRecording='" + pttRecording + '\'' +
                ", dataRecording='" + dataRecording + '\'' +
                ", videoRecording='" + videoRecording + '\'' +
                ", selfDnDPrivilege='" + selfDnDPrivilege + '\'' +
                '}';
    }
}
