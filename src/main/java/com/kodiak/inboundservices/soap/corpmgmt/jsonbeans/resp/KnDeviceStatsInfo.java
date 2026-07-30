/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnDeviceStatsInfo {
    @JsonProperty(value ="deviceTypes")
    private List<KnDeviceStatsClient> deviceTypeCount;

    public List<KnDeviceStatsClient> getDeviceTypeCount() {
        return deviceTypeCount;
    }

    public void setDeviceTypeCount(List<KnDeviceStatsClient> deviceTypeCount) {
        this.deviceTypeCount = deviceTypeCount;
    }

    @Override
    public String toString() {
        return "KnDeviceStatsInfo{" +
                "deviceTypeCount=" + deviceTypeCount +
                '}';
    }
}