/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.common.resources.KnGDPRTemplate;

public class KnUserTrkInfo {
    @JsonProperty(value = "mdn")
    private String mdn;
    @JsonProperty(value = "trk_info")
    private KnTrkInfo trkInfo;

    public String getMdn() { return mdn; }

    public void setMdn(String mdn) { this.mdn = mdn; }

    public KnTrkInfo getTrkInfo() { return trkInfo; }

    public void setTrkInfo(KnTrkInfo trkInfo) { this.trkInfo = trkInfo; }

    @Override
    public String toString() {
        return "KnUserTrkInfo{" +
                "mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", trkInfo=" + trkInfo +
                '}';
    }
}
