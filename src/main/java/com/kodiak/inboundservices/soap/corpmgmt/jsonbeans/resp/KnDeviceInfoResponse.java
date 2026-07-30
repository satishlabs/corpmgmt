/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnDeviceInfoResponse {

    @JsonProperty(value = "deviceId")
    @Schema(description = "Unique identifier of the Device")
    private String deviceId;
    @JsonProperty(value = "deviceType")
    @Schema(description = "Indicates type of device")
    private Integer deviceType;
    @JsonProperty(value = "deviceName")
    @Schema(description = "Name of the device")
    private String deviceName;
    @JsonProperty(value = "ugwInterop")
    @Schema(description = "Indicates if the device is UGW system Interopable or not")
    private String ugwInterop;
    @JsonProperty(value = "deviceSubscrMdn")
    @Schema(description = "Susbcriber MDN associated with the Device")
    private String deviceSubscrMdn;
    @JsonProperty(value = "deviceAddlInfo")
    @Schema(description = "Device Additional Info")
    private KnJsonDeviceAddlInfoResponse deviceAddlInfo;


    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Integer getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(Integer deviceType) {
        this.deviceType = deviceType;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getUgwInterop() {
        return ugwInterop;
    }

    public void setUgwInterop(String ugwInterop) {
        this.ugwInterop = ugwInterop;
    }

    public String getDeviceSubscrMdn() {
        return deviceSubscrMdn;
    }

    public void setDeviceSubscrMdn(String deviceSubscrMdn) {
        this.deviceSubscrMdn = deviceSubscrMdn;
    }

    public KnJsonDeviceAddlInfoResponse getDeviceAddlInfo() {
        return deviceAddlInfo;
    }

    public void setDeviceAddlInfo(KnJsonDeviceAddlInfoResponse deviceAddlInfo) {
        this.deviceAddlInfo = deviceAddlInfo;
    }

    @Override
    public String toString() {
        return "KnDeviceInfoResponse{" +
                "deviceId='" + deviceId + '\'' +
                ", deviceType=" + deviceType +
                ", deviceName='" + deviceName + '\'' +
                ", ugwInterop='" + ugwInterop + '\'' +
                ", deviceSubscrMdn='" + deviceSubscrMdn + '\'' +
                ", deviceAddlInfo=" + deviceAddlInfo +
                '}';
    }
}
