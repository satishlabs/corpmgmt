/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by IntelliJ IDEA.
 * File name:   KnSubsDetailsResponse.java
 * Subsystem:   PoC SOAP Wrapper Module
 * <p/>
 * Name                  Date           Release
 * -----------------    -----------     -------
 * Ravi Shanker .P       Nov 26, 2010     7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "subsDetailsResponse", propOrder = {"subsProvisionInfo", "serverConfigInfo", "subsStatusInfo", "subsAddlInfo",
        "featureBitInfo", "clientFSInfo", "corpAdminFSInfo", "customInfo", "subscriberFSInfo", "packageInfo", "deviceInfo", "cameraInfo","deviceId"})

public class KnSubsDetailsResponse extends KnStatusInfo {

    @XmlElement(required = false, name = "subsProvisionInfo")
    private KnSubsProvisionInfo subsProvisionInfo;

    @XmlElement(required = false, name = "serverConfigInfo")
    private KnServerConfigInfo serverConfigInfo;

    @XmlElement(required = false, name = "subStatusInfo")
    private KnSubsStatusInfo subsStatusInfo;

    @XmlElement(required = false, name = "subsAddlInfo")
    private KnSubsAddlInfo subsAddlInfo;

    @XmlElement(required = false, name = "featureBitInfo")
    private KnFeatureBitInfo featureBitInfo;

    @XmlElement(required = false, name = "clientFSInfo")
    private KnFeatureBitInfo clientFSInfo;

    @XmlElement(required = false, name = "corpAdminFSInfo")
    private KnFeatureBitInfo corpAdminFSInfo;

    @XmlElement(required = false, name = "customInfo")
    private KnCustomInfo customInfo;

    @XmlElement(required = false, name = "subscriberFSInfo")
    private KnFeatureBitInfo subscriberFSInfo;

    @XmlElement(required = false, name = "packageInfo")
    private KnPackageInfo packageInfo;

    @XmlElement(required = false, name = "deviceInfo")
    private KnDeviceInfo deviceInfo;

    @XmlElement(required = false, name = "cameraInfo")
    private KnCorpSubsCameraInfo cameraInfo;

    @XmlElement(required = false, name = "deviceId")
    private String deviceId;
    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    /**
     * getter method for Subscriber Provision Info
     *
     * @return KnPoCSubsProvisionInfo Object
     */
    public KnSubsProvisionInfo getSubsProvisionInfo() {
        return subsProvisionInfo;
    }

    /**
     * setter method to hold the Subscriber Provision Info
     *
     * @param subsProvisionInfo KnPoCSubsProvisionInfo Object
     */
    public void setSubsProvisionInfo(KnSubsProvisionInfo subsProvisionInfo) {
        this.subsProvisionInfo = subsProvisionInfo;
    }

    /**
     * getter method for Server Config Info
     *
     * @return KnServerConfigInfo Object
     */
    public KnServerConfigInfo getServerConfigInfo() {
        return serverConfigInfo;
    }

    /**
     * setter method for Server Config Info
     *
     * @param serverConfigInfo KnServerConfigInfo Object
     */
    public void setServerConfigInfo(KnServerConfigInfo serverConfigInfo) {
        this.serverConfigInfo = serverConfigInfo;
    }

    /**
     * getter method for Subscriber Status Info
     *
     * @return KnPoCStatusInfo Object
     */
    public KnSubsStatusInfo getSubsStatusInfo() {
        return subsStatusInfo;
    }

    /**
     * setter method for Subscriber Status Info
     *
     * @param subsStatusInfo KnPoCSubsStatusInfo Object
     */
    public void setSubsStatusInfo(KnSubsStatusInfo subsStatusInfo) {
        this.subsStatusInfo = subsStatusInfo;
    }


    /**
     * @return Subscriber Addlitional Info
     */
    public KnSubsAddlInfo getSubsAddlInfo() {
        return subsAddlInfo;
    }

    /**
     * @param subsAddlInfo
     */
    public void setSubsAddlInfo(KnSubsAddlInfo subsAddlInfo) {
        this.subsAddlInfo = subsAddlInfo;
    }

    /**
     * getter for feature bit info
     *
     * @return
     */
    public KnFeatureBitInfo getFeatureBitInfo() {
        return featureBitInfo;
    }

    /**
     * setter for feature bit info
     *
     * @param featureBitInfo
     */
    public void setFeatureBitInfo(KnFeatureBitInfo featureBitInfo) {
        this.featureBitInfo = featureBitInfo;
    }

    /**
     * @return Custom Info
     */
    public KnCustomInfo getCustomInfo() {
        return customInfo;
    }

    /**
     * setter method for Prov Additional Info
     *
     * @param customInfo
     */
    public void setCustomInfo(KnCustomInfo customInfo) {
        this.customInfo = customInfo;
    }

    public KnFeatureBitInfo getClientFSInfo() {
        return clientFSInfo;
    }

    public void setClientFSInfo(KnFeatureBitInfo clientFSInfo) {
        this.clientFSInfo = clientFSInfo;
    }

    public KnFeatureBitInfo getCorpAdminFSInfo() {
        return corpAdminFSInfo;
    }

    public void setCorpAdminFSInfo(KnFeatureBitInfo corpAdminFSInfo) {
        this.corpAdminFSInfo = corpAdminFSInfo;
    }

    public KnFeatureBitInfo getSubscriberFSInfo() {
        return subscriberFSInfo;
    }

    public void setSubscriberFSInfo(KnFeatureBitInfo subscriberFSInfo) {
        this.subscriberFSInfo = subscriberFSInfo;
    }

    public KnPackageInfo getPackageInfo() {
        return packageInfo;
    }

    public void setPackageInfo(KnPackageInfo packageInfo) {
        this.packageInfo = packageInfo;
    }

    public KnDeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(KnDeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public KnCorpSubsCameraInfo getCameraInfo() {
        return cameraInfo;
    }

    public void setCameraInfo(KnCorpSubsCameraInfo cameraInfo) {
        this.cameraInfo = cameraInfo;
    }

    public String toString() {
        StringBuilder strBuffer = new StringBuilder();
        strBuffer.append(super.toString());
        strBuffer.append(" Subs Provision Info - ").append(subsProvisionInfo);
        strBuffer.append(", Subs Server Config Info - ").append(serverConfigInfo);
        strBuffer.append(",Subs Additional Info - ").append(subsAddlInfo);
        strBuffer.append(", Feature Bit Info - ").append(featureBitInfo);
        strBuffer.append(", Custom Info - ").append(customInfo);
        strBuffer.append(", Subs Status Info - ").append(subsStatusInfo);
        strBuffer.append(", ClientFS Info - ").append(clientFSInfo);
        strBuffer.append(", CorpAdminFS Info - ").append(corpAdminFSInfo);
        strBuffer.append(", subscriberFS Info - ").append(subscriberFSInfo);
        strBuffer.append(", package Info - ").append(packageInfo);
        strBuffer.append(", deviceInfo - ").append(deviceInfo);
        strBuffer.append(", cameraInfo - ").append(cameraInfo);
        strBuffer.append(", deviceId - ").append(deviceId);
        return strBuffer.toString();
    }
}
