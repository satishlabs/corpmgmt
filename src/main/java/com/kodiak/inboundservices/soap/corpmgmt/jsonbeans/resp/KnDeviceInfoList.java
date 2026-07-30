/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnDeviceInfoList {

    @JsonProperty(value = "deviceInfo")
    private List<KnDeviceInfo> deviceInfo;

    public void setDeviceInfo(List<KnDeviceInfo> deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public List<KnDeviceInfo> getDeviceInfo() {
        return this.deviceInfo;
    }

    @Override
    public String toString() {
        return "KnDeviceInfoList{" +
                "deviceInfo='" + deviceInfo + '\'' +
                '}';
    }
}
