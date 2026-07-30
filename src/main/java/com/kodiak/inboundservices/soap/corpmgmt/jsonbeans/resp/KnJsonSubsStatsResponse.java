/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubsStatsResponse extends KnStatusInfo {

    private KnSubsStatsInfo subsStats;

    public KnSubsStatsInfo getSubsStats() {
        return subsStats;
    }

    public void setSubsStats(KnSubsStatsInfo subsStats) {
        this.subsStats = subsStats;
    }

    @Override
    public String toString() {
        return "KnJsonSubsStatsResponse{" +
                "subsStats=" + subsStats +
                '}';
    }
}
