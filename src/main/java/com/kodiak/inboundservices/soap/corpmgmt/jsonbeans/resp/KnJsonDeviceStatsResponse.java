/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonDeviceStatsResponse extends KnStatusInfo {
    private KnDeviceStatsInfo deviceStats;

    public KnDeviceStatsInfo getDeviceStats() {
        return deviceStats;
    }

    public void setDeviceStats(KnDeviceStatsInfo deviceStats) {
        this.deviceStats = deviceStats;
    }
}
