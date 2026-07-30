/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubscriberInfo.java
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

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubscriberInfo {

    @JsonProperty(value = "mdn")
    @Schema(description = "Format: Numeric; \n" +
            "mdn number of the contact. Can have a prefix ‘+’")
    private String mdn;
    @JsonProperty(value = "displayName")
    @Schema(description = "The name of the contact mdn")
    private String displayName;
    @JsonProperty(value = "subscriberType")
    @Schema(description = "Format: Numeric; \n" +
            "1 – Corporate\n" +
            "2 – CorpAndPublic\n" +
            "3 – External\n")
    private String subscriberType;
    @JsonProperty(value = "serviceAuthStatus")
    @Schema(description = "Format: Numeric; \n" +
            "0 – Provisioned\n" +
            "2 – Activated\n" +
            "3 – Deactivated\n")
    private String serviceAuthStatus;
    @JsonProperty(value = "maxContactsLimitFlag")
    @Schema(description = "Format: Numeric; \n" +
            "-1 – less than max limit\n" +
            "0 – equal to max limit\n" +
            "1 – greater than max limit\n")
    private String maxContactsLimitFlag;
    @JsonProperty(value = "contactCount")
    @Schema(description = "Format: Numeric; \n" +
            "The current contact count of the mdn")
    private String contactCount;
    @JsonProperty(value = "clientType")
    @Schema(description = "Format: Numeric; \n" +
            "1 – Handset client\n" +
            "2 – Desktop client\n" +
            "3 – Dispatcher client\n" +
            "4 – PoC donor radio\n" +
            "5 – Wi-Fi Only client\n" +
            "6 – 3rd Party PoC Client\n" +
            "7 – SU MDN\n" +
            "8 - SG MDN\n" +
            "10 – Cross Carrier\n" +
            "11 – PDV\n" +
            "12– 3rd Party Dispatcher Client\n" +
            "13 – Mobile API Client\n" +
            "14 - PTT Radio Handset Client \n" +
            "15-  PTT Radio Cross Carrier Client \n" +
            "16-  PTT Radio Wifi Only Client. \n" +
            "17- LMR Patch Client\n")
    private String clientType;
    @JsonProperty(value = "activationCode")
    @Schema(description = "The Activation code. This Activation code is applicable only for clients in Provisioned state")
    private String activationCode;
    @JsonProperty(value = "activationTimestamp")
    @Schema(description = "Format: Timestamp; \n" +
            "The timestamp of activationCodeGeneration. Applicable if ActivationCode is returned")
    private String activationTimestamp;
    @JsonProperty(value ="expiryTimestamp")
    @Schema(description = "Format: Timestamp; \n" +
            "The expiry timestamp of the activation code")
    private String expiryTimestamp;
    @JsonProperty(value = "isBroadcaster")
    @Schema(description = "Format: Numeric; \n" +
            "This is to indicate the subscriber can be broadcaster to a broadcast group\n" +
            "0 – Not Capable\n" +
            "1 - Capable\n")
    private String broadcaster;
    @JsonProperty(value = "addlSubscriberInfo")
    @Schema(description = "This is to hold the BAN and FAN id for a subscriber")
    private KnJsonAddlSubscrInfo addlSubscriberInfo;
    @JsonProperty(value = "userID")
    @Schema(description = "This field shall be available if the userID is associated for a Subscriber")
    private String userID;
    @JsonProperty(value = "vendorID")
    @Schema(description = "This field shall be available if the vendorID is associated for a Subscriber")
    private String vendorID;
    @JsonProperty(value = "dispatchType")
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the dispatch type of dispatch subscribers :-\n" +
            "1 – Web Dispatcher\n" +
            "0 – PC Dispatcher.\n" +
            "If the tag is missing consider as 0\n")
    private String dispatchType;
    @JsonProperty(value = "subsUserID")
    @Schema(description = "subsUserID defined the userId which is uniquely associated with the subscriber")
    private String subsUserID;
    @JsonProperty(value = "interOpFeature")
    @Schema(description = "Format: Numeric; \n" +
            "Subscribers InterOp feature indicator\n" +
            "0 – Disabled\n" +
            "1- Enabled\n")
    private String interOpFeature;
    @JsonProperty(value = "aliasMdn")
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’")
    private String aliasMdn;
    @JsonProperty(value = "licenseType")
    @Schema(description = "Format: Numeric; \n" +
            "License Type. \n" +
            "Supported Values:\n" +
            "0 – Handset Standard\n" +
            "1 – User License Standard\n")
    private String licenseType;

    @JsonProperty(value = "mcpttCompliance")
    @Schema(description = "Format: Numeric; \n" +
            "Mcptt Compliance Type. \n" +
            "Supported Values:\n" +
            "0 – NON-MCPTT Compliance\n" +
            "1 – MCPTT Compliance\n")
    private String mcpttCompliance;

    @JsonProperty(value = "cameraType")
    @Schema(description = "Format: Numeric; \n" +
            "Camera Type. \n" +
            "Supported Value:\n" +
            "1 – Standalone 4RE Camera\n")
    private String cameraType;

    @JsonProperty(value = "mcpttId")
    @Schema(description = "Format: String; \n" +
            "mission critical ptt Id. \n")
    private String mcpttId;

    @JsonProperty(value = "deviceId")
    @Schema(description = "Format: String; \n" +
            "device id. \n")
    private String deviceId;

    @JsonProperty(value = "billingMDN")
    @Schema(description = "Format: String; \n" +
            "billingMDN. \n")
    private String billingMDN;

    @JsonProperty(value = "subscriberFeatureSet")
    @Schema(description = "Format: String; \n" +
            "subscriberFeatureSet. \n")
    private String subscriberFeatureSet;

    @JsonProperty(value = "packageInfo")
    @Schema(description = "packageInfo")
    private KnJsonPackageInfo packageInfo;

    @JsonProperty(value = "extGatewayId")
    @Schema(description = "Format: Alpha-Numeric; \n" +
            "extGatewayId:\n" +
            "Applicable for corporate and Corporate&Public Subscribers\n")
    private String extGatewayId;

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getSubscriberType() {
        return subscriberType;
    }

    public void setSubscriberType(String subscriberType) {
        this.subscriberType = subscriberType;
    }

    public String getServiceAuthStatus() {
        return serviceAuthStatus;
    }

    public void setServiceAuthStatus(String serviceAuthStatus) {
        this.serviceAuthStatus = serviceAuthStatus;
    }

    public String getMaxContactsLimitFlag() {
        return maxContactsLimitFlag;
    }

    public void setMaxContactsLimitFlag(String maxContactsLimitFlag) {
        this.maxContactsLimitFlag = maxContactsLimitFlag;
    }

    public String getContactCount() {
        return contactCount;
    }

    public void setContactCount(String contactCount) {
        this.contactCount = contactCount;
    }

    public String getClientType() {
        return clientType;
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }

    public String getActivationCode() {
        return activationCode;
    }

    public void setActivationCode(String activationCode) {
        this.activationCode = activationCode;
    }

    public String getActivationTimestamp() {
        return activationTimestamp;
    }

    public void setActivationTimestamp(String activationTimestamp) {
        this.activationTimestamp = activationTimestamp;
    }

    public String getExpiryTimestamp() {
        return expiryTimestamp;
    }

    public void setExpiryTimestamp(String expiryTimestamp) {
        this.expiryTimestamp = expiryTimestamp;
    }

    public String getBroadcaster() {
        return broadcaster;
    }

    public void setBroadcaster(String broadcaster) {
        this.broadcaster = broadcaster;
    }

    public KnJsonAddlSubscrInfo getAddlSubscriberInfo() {
        return addlSubscriberInfo;
    }

    public void setAddlSubscriberInfo(KnJsonAddlSubscrInfo addlSubscriberInfo) {
        this.addlSubscriberInfo = addlSubscriberInfo;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getVendorID() {
        return vendorID;
    }

    public void setVendorID(String vendorID) {
        this.vendorID = vendorID;
    }

    public String getSubsUserID() {
        return subsUserID;
    }

    public void setSubsUserID(String subsUserID) {
        this.subsUserID = subsUserID;
    }

    public String getDispatchType() {
        return dispatchType;
    }

    public void setDispatchType(String dispatchType) {
        this.dispatchType = dispatchType;
    }

    public String getInterOpFeature() {
        return interOpFeature;
    }

    public void setInterOpFeature(String interOpFeature) {
        this.interOpFeature = interOpFeature;
    }

    public String getAliasMdn() {
        return aliasMdn;
    }

    public void setAliasMdn(String aliasMdn) {
        this.aliasMdn = aliasMdn;
    }

    public String getLicenseType() {
        return licenseType;
    }

    public void setLicenseType(String licenseType) {
        this.licenseType = licenseType;
    }

    public String getMcpttCompliance() { return mcpttCompliance; }

    public void setMcpttCompliance(String mcpttCompliance) { this.mcpttCompliance = mcpttCompliance; }

    public String getCameraType() {
        return cameraType;
    }

    public void setCameraType(String cameraType) {
        this.cameraType = cameraType;
    }

    public String getMcpttId() {
        return mcpttId;
    }

    public void setMcpttId(String mcpttId) {
        this.mcpttId = mcpttId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getBillingMDN() {
        return billingMDN;
    }

    public void setBillingMDN(String billingMDN) {
        this.billingMDN = billingMDN;
    }

    public String getSubscriberFeatureSet() {
        return subscriberFeatureSet;
    }

    public void setSubscriberFeatureSet(String subscriberFeatureSet) {
        this.subscriberFeatureSet = subscriberFeatureSet;
    }

    public KnJsonPackageInfo getPackageInfo() {
        return packageInfo;
    }

    public void setPackageInfo(KnJsonPackageInfo packageInfo) {
        this.packageInfo = packageInfo;
    }

    public String getExtGatewayId() {
        return extGatewayId;
    }

    public void setExtGatewayId(String extGatewayId) {
        this.extGatewayId = extGatewayId;
    }
}
