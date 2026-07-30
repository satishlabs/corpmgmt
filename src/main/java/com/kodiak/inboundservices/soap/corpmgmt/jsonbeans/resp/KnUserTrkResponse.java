/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnUserTrkInfo;

public class KnUserTrkResponse {

    @JsonProperty(value = "user_trk_info")
    private KnUserTrkInfo userTrkInfo;

    public KnUserTrkInfo getUserTrkInfo() { return userTrkInfo; }

    public void setUserTrkInfo(KnUserTrkInfo userTrkInfo) { this.userTrkInfo = userTrkInfo; }

    @Override
    public String toString() {
        return "KnUserTrkResponse{" +
                "userTrkInfo=" + userTrkInfo +
                '}';
    }
}
