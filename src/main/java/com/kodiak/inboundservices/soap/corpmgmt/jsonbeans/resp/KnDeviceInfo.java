/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnDeviceInfo.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Sunil Biradar             Aug 04, 2022                12.3+
 * <p>
 * <p>
 * Copyright (c) 2022 Kodiak Networks, Inc., a Motorola Solutions, Inc. company
 * Motorola Solutions, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Motorola Solutions
 * Inc.(MSI) company. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with MSI.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.commdto.common.KnXDMDeviceAddlInfoDTO;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnDeviceInfo {
    @JsonProperty(value = "deviceId")
    private String deviceId;
    @JsonProperty(value = "deviceType")
    private int deviceType;
    @JsonProperty(value = "deviceName")
    private String deviceName;
    @JsonProperty(value = "ugwInterop")
    private String ugwInterop;
    @JsonProperty(value = "deviceSubscrMdn")
    private String deviceSubscrMdn;

    @JsonProperty(value = "deviceAddlInfo")
    private KnXDMDeviceAddlInfoDTO deviceAddlInfo;

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public int getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(int deviceType) {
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

    public KnXDMDeviceAddlInfoDTO getDeviceAddlInfo() {
        return deviceAddlInfo;
    }

    public void setDeviceAddlInfo(KnXDMDeviceAddlInfoDTO deviceAddlInfo) {
        this.deviceAddlInfo = deviceAddlInfo;
    }

    @Override
    public String toString() {
        return "KnDeviceInfo{" +
                "deviceId='" + deviceId + '\'' +
                ", deviceType=" + deviceType +
                ", deviceName='" + deviceName + '\'' +
                ", ugwInterop='" + ugwInterop + '\'' +
                ", deviceSubscrMdn='" + deviceSubscrMdn +
                ", deviceAddlInfo='" + deviceAddlInfo +
                '}';
    }
}
