/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubsDetailsResponse.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubsDetailsResponse extends KnStatusInfo {

    @JsonProperty(value = "subsProvisionInfo")
    @Schema(description = "SubsProvisionInfo is wrapper to accommodate the mobileinfo, name etc")
    private KnJsonSubsProvisionInfo subsProvisionInfo;

    @JsonProperty(value = "serverConfigInfo")
    @Schema(description = "serverConfigInfo")
    private KnJsonServerConfigInfo serverConfigInfo;

    @JsonProperty(value = "subStatusInfo")
    @Schema(description = "subStatusInfo")
    private KnJsonSubsStatusInfo subsStatusInfo;

    @JsonProperty(value = "subsAddlInfo")
    @Schema(description = "subsAddlInfo")
    private KnJsonSubsAddlInfo subsAddlInfo;

    @JsonProperty(value = "featureBitInfo")
    @Schema(description = "featureBitInfo")
    private KnJsonFeatureBitInfo featureBitInfo;

    @JsonProperty(value = "clientFSInfo")
    @Schema(description = "clientFSInfo")
    private KnJsonFeatureBitInfo clientFSInfo;

    @JsonProperty(value = "corpAdminFSInfo")
    @Schema(description = "corpAdminFSInfo")
    private KnJsonFeatureBitInfo corpAdminFSInfo;

    @JsonProperty(value = "customInfo")
    @Schema(description = "customInfo")
    private KnJsonCustomInfo customInfo;

    @JsonProperty(value = "subscriberFSInfo")
    @Schema(description = "subscriberFSInfo")
    private KnJsonFeatureBitInfo subscriberFSInfo;

    @JsonProperty(value = "packageInfo")
    @Schema(description = "packageInfo")
    private KnJsonPackageInfo packageInfo;

    @JsonProperty(value = "deviceInfo")
    @Schema(description = "deviceInfo")
    private KnJsonDeviceInfo deviceInfo;

    @JsonProperty(value = "cameraInfo")
    @Schema(description = "cameraInfo")
    private KnJsonCameraInfo cameraInfo;
    @JsonProperty(value = "deviceId")
    @Schema(description = "deviceId")
    private String deviceId;

    public KnJsonCameraInfo getCameraInfo() {
        return cameraInfo;
    }

    @Override
    public void setCameraInfo(KnJsonCameraInfo cameraInfo) {
        this.cameraInfo = cameraInfo;
    }

    public KnJsonSubsProvisionInfo getSubsProvisionInfo() {
        return subsProvisionInfo;
    }

    public void setSubsProvisionInfo(KnJsonSubsProvisionInfo subsProvisionInfo) {
        this.subsProvisionInfo = subsProvisionInfo;
    }

    public KnJsonServerConfigInfo getServerConfigInfo() {
        return serverConfigInfo;
    }

    public void setServerConfigInfo(KnJsonServerConfigInfo serverConfigInfo) {
        this.serverConfigInfo = serverConfigInfo;
    }

    public KnJsonSubsStatusInfo getSubsStatusInfo() {
        return subsStatusInfo;
    }

    public void setSubsStatusInfo(KnJsonSubsStatusInfo subsStatusInfo) {
        this.subsStatusInfo = subsStatusInfo;
    }

    public KnJsonSubsAddlInfo getSubsAddlInfo() {
        return subsAddlInfo;
    }

    public void setSubsAddlInfo(KnJsonSubsAddlInfo subsAddlInfo) {
        this.subsAddlInfo = subsAddlInfo;
    }

    public KnJsonFeatureBitInfo getFeatureBitInfo() {
        return featureBitInfo;
    }

    public void setFeatureBitInfo(KnJsonFeatureBitInfo featureBitInfo) {
        this.featureBitInfo = featureBitInfo;
    }

    public KnJsonFeatureBitInfo getClientFSInfo() {
        return clientFSInfo;
    }

    public void setClientFSInfo(KnJsonFeatureBitInfo clientFSInfo) {
        this.clientFSInfo = clientFSInfo;
    }

    public KnJsonFeatureBitInfo getCorpAdminFSInfo() {
        return corpAdminFSInfo;
    }

    public void setCorpAdminFSInfo(KnJsonFeatureBitInfo corpAdminFSInfo) {
        this.corpAdminFSInfo = corpAdminFSInfo;
    }

    public KnJsonCustomInfo getCustomInfo() {
        return customInfo;
    }

    public void setCustomInfo(KnJsonCustomInfo customInfo) {
        this.customInfo = customInfo;
    }

    public KnJsonFeatureBitInfo getSubscriberFSInfo() {
        return subscriberFSInfo;
    }

    public void setSubscriberFSInfo(KnJsonFeatureBitInfo subscriberFSInfo) {
        this.subscriberFSInfo = subscriberFSInfo;
    }

    public KnJsonPackageInfo getPackageInfo() {
        return packageInfo;
    }

    public void setPackageInfo(KnJsonPackageInfo packageInfo) {
        this.packageInfo = packageInfo;
    }

    public KnJsonDeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(KnJsonDeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    @Override
    public String toString() {
        return "KnJsonSubsDetailsResponse{" +
                "subsProvisionInfo=" + subsProvisionInfo +
                ", serverConfigInfo=" + serverConfigInfo +
                ", subsStatusInfo=" + subsStatusInfo +
                ", subsAddlInfo=" + subsAddlInfo +
                ", featureBitInfo=" + featureBitInfo +
                ", clientFSInfo=" + clientFSInfo +
                ", corpAdminFSInfo=" + corpAdminFSInfo +
                ", customInfo=" + customInfo +
                ", subscriberFSInfo=" + subscriberFSInfo +
                ", packageInfo=" + packageInfo +
                ", deviceInfo=" + deviceInfo +
                ", cameraInfo=" +cameraInfo +
                ", deviceId=" +deviceId +
                '}';
    }
}
