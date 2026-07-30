/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCorporateFS {

    @JsonProperty(value = "pttRecording")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define the value for PTT Recording for a Subscriber \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String pttRecording;

    @JsonProperty(value = "dataRecording")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define the value for Data Recording for a Subscriber \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String dataRecording;

    @JsonProperty(value = "videoRecording")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define the value for Video Recording for a Subscriber \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String videoRecording;

    @JsonProperty(value = "selfDnDPrivilege")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define the value for Self DND feature for a Corporate \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String selfDnDPrivilege;

    @JsonProperty(value = "largeAgencyDispatch")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define the value for Large Agency Dispatch feature for a Corporate \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String largeAgencyDispatch;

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

    public String getSelfDnDPrivilege() {
        return selfDnDPrivilege;
    }

    public void setSelfDnDPrivilege(String selfDnDPrivilege) {
        this.selfDnDPrivilege = selfDnDPrivilege;
    }

    public String getLargeAgencyDispatch() {
        return largeAgencyDispatch;
    }

    public void setLargeAgencyDispatch(String largeAgencyDispatch) {
        this.largeAgencyDispatch = largeAgencyDispatch;
    }

    @Override
    public String toString() {
        return "KnJsonCorporateFS{" +
                "pttRecording='" + pttRecording + '\'' +
                ", dataRecording='" + dataRecording + '\'' +
                ", videoRecording='" + videoRecording + '\'' +
                ", selfDnDPrivilege='" + selfDnDPrivilege + '\'' +
                ", largeAgencyDispatch='" + largeAgencyDispatch + '\'' +
                '}';
    }
}
