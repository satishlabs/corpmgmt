/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonDeviceInfoResponse extends KnStatusInfo {

    private KnDeviceInfoResponse deviceInfo;

    public KnDeviceInfoResponse getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(KnDeviceInfoResponse deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    @Override
    public String toString() {
        return "KnJsonDeviceInfoResponse{" +
                "deviceInfoResponse=" + deviceInfo +
                '}';
    }
}
