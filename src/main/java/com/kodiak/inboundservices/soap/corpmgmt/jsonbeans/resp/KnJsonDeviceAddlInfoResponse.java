/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonDeviceAddlInfoResponse {

    @JsonProperty(value = "deviceSerialNo")
    @Schema(description = "Device Serial Number")
    private String deviceSerialNo;
    @JsonProperty(value = "deviceIMEI1")
    @Schema(description = "Device IMEI1")
    private String deviceIMEI1;
    @JsonProperty(value = "deviceIMEI2")
    @Schema(description = "Device IMEI2")
    private String deviceIMEI2;
    @JsonProperty(value = "deviceInfo")
    @Schema(description = "Device Info")
    private String deviceInfo;
    @JsonProperty(value = "deviceVersion")
    @Schema(description = "Device Version")
    private String deviceVersion;

    public String getDeviceSerialNo() {
        return deviceSerialNo;
    }

    public void setDeviceSerialNo(String deviceSerialNo) {
        this.deviceSerialNo = deviceSerialNo;
    }

    public String getDeviceIMEI1() {
        return deviceIMEI1;
    }

    public void setDeviceIMEI1(String deviceIMEI1) {
        this.deviceIMEI1 = deviceIMEI1;
    }

    public String getDeviceIMEI2() {
        return deviceIMEI2;
    }

    public void setDeviceIMEI2(String deviceIMEI2) {
        this.deviceIMEI2 = deviceIMEI2;
    }

    public String getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public String getDeviceVersion() {
        return deviceVersion;
    }

    public void setDeviceVersion(String deviceVersion) {
        this.deviceVersion = deviceVersion;
    }

    @Override
    public String toString() {
        return "KnJsonDeviceAddlInfoResponse{" +
                "deviceSerialNo='" + deviceSerialNo + '\'' +
                ", deviceIMEI1='" + deviceIMEI1 + '\'' +
                ", deviceIMEI2='" + deviceIMEI2 + '\'' +
                ", deviceInfo='" + deviceInfo + '\'' +
                ", deviceVersion='" + deviceVersion + '\'' +
                '}';
    }
}
