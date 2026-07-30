/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnSubscriberInfo.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 27, 2011      7.0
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
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubscriberInfo", propOrder = {"mdn", "displayName", "subscriberType", "serviceAuthStatus",
        "maxContactsLimitFlag", "contactCount", "clientType", "activationCode", "activationTimestamp",
        "expiryTimestamp", "isBroadcaster", "addlSubscriberInfo", "userID", "vendorID", "dispatchType", "subsUserID",
        "interOpFeature", "aliasMdn", "licenseType","mcpttCompliance","cameraType"})
public class KnSubscriberInfo {

    @XmlElement(name = "mdn", required = false)
    private String mdn;
    @XmlElement(name = "displayName", required = false)
    private String displayName;
    @XmlElement(name = "subscriberType", required = false)
    private String subscriberType;
    @XmlElement(name = "serviceAuthStatus", required = false)
    private String serviceAuthStatus;
    @XmlElement(name = "maxContactsLimitFlag", required = false)
    private String maxContactsLimitFlag;
    @XmlElement(name = "contactCount", required = false)
    private String contactCount;
    @XmlElement(name = "clientType", required = false)
    private String clientType;
    @XmlElement(name = "activationCode", required = false)
    private String activationCode;
    @XmlElement(name = "activationTimestamp", required = false)
    private String activationTimestamp;
    @XmlElement(name = "expiryTimestamp", required = false)
    private String expiryTimestamp;
    @XmlElement(name = "isBroadcaster", required = false)
    private String isBroadcaster;
    @XmlElement(name = "addlSubscriberInfo", required = false)
    private KnAddlSubscrInfo addlSubscriberInfo;
    @XmlElement(name = "userID", required = false)
    private String userID;
    @XmlElement(name = "vendorID", required = false)
    private String vendorID;
    @XmlElement(name = "dispatchType", required = false)
    private String dispatchType;
    @XmlElement(name = "subsUserID", required = false)
    private String subsUserID;
    @XmlElement(name = "interOpFeature", required = false)
    private String interOpFeature;
    @XmlElement(name = "aliasMdn", required = false)
    private String aliasMdn;
    @XmlElement(name = "licenseType", required = false)
    private String licenseType;
    @XmlElement(name = "mcpttCompliance", required = false)
    private String mcpttCompliance;
    @XmlElement(name = "cameraType", required = false)
    private String cameraType;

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
        return isBroadcaster;
    }

    public void setBroadcaster(String isBroadcaster) {
        this.isBroadcaster = isBroadcaster;
    }

    public KnAddlSubscrInfo getAddlSubscriberInfo() {
        return addlSubscriberInfo;
    }

    public void setAddlSubscriberInfo(KnAddlSubscrInfo addlSubscriberInfo) {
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
}
