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

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetDeviceListResponse extends KnStatusInfo {

    @JsonProperty(value = "deviceInfoList")
    @Schema(description = "Place holder for the device info")
    private KnDeviceInfoList deviceInfoList;
    @JsonProperty(value = "count")
    @Schema(description = "The total count of device in the corp")
    private String count;

    public KnDeviceInfoList getDeviceInfoList() {
        return deviceInfoList;
    }

    public void setDeviceInfoList(KnDeviceInfoList deviceInfoList) {
        this.deviceInfoList = deviceInfoList;
    }

    public String getCount() {
        return count;
    }

    @Override
    public void setCount(String count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "KnJsonGetDeviceListResponse{" +
                "deviceInfoList=" + deviceInfoList +
                ", count='" + count + '\'' +
                '}';
    }
}
