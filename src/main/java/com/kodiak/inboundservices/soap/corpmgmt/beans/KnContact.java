/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnContact.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Dec 28, 2010      7.0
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

import com.kodiak.common.resources.KnGDPRTemplate;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Contact", propOrder = {"mdn", "displayName", "contactType", "serviceAuthStatus",
        "clientType", "supervisor", "isLocWatcher", "isBroadcaster", "callPermission", "protocolVersion","isOsmAuthorized", "videoCallPermission"})
public class KnContact {

    @XmlElement(name = "mdn", required = false, namespace = "")
    private String mdn;
    @XmlElement(name = "displayName", required = false, namespace = "")
    private String displayName;
    @XmlElement(name = "contactType", required = false, namespace = "")
    private String contactType;
    @XmlElement(name = "serviceAuthStatus", required = false, namespace = "")
    private String serviceAuthStatus;
    @XmlElement(name = "clientType", required = false, namespace = "")
    private String clientType;
    @XmlElement(name = "supervisor", required = false, namespace = "")
    private String supervisor; // 0 - normal member, 1 - normal supervisor, 2 - dispatcher
    @XmlElement(name = "isBroadcaster", required = false, namespace = "")
    private String isBroadcaster; // 0 - non-broadcaster, 1 - broadcaster
    @XmlElement(name = "isLocWatcher", required = false, namespace = "")
    private String isLocWatcher; // 0 - nonLocWatcher, 1 - locWatcher
    //Modified for 8.1.1 Changes
    @XmlElement(name = "callPermission", required = false, namespace = "")
    private String  callPermission;
    @XmlElement(name = "protocolVersion", required = false, namespace = "")
    private String  protocolVersion;
    @XmlElement(name = "isOsmAuthorized", required = false, namespace = "")
    private String isOsmAuthorized;
    @XmlElement(name = "videoCallPermission", required = false, namespace = "")
    private String  videoCallPermission;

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

    public String getContactType() {
        return contactType;
    }

    public void setContactType(String contactType) {
        this.contactType = contactType;
    }

    public String getServiceAuthStatus() {
        return serviceAuthStatus;
    }

    public void setServiceAuthStatus(String serviceAuthStatus) {
        this.serviceAuthStatus = serviceAuthStatus;
    }

    public String getClientType() {
        return clientType;
    }

    public void setClientType(String clientType) {
        this.clientType = clientType;
    }

    public String getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(String supervisor) {
        this.supervisor = supervisor;
    }

    public String getBroadcaster() {
        return isBroadcaster;
    }

    public void setBroadcaster(String isBroadcaster) {
        this.isBroadcaster = isBroadcaster;
    }

    public String getCallPermission() {
        return callPermission;
    }

    public void setCallPermission(String callPermission) {
        this.callPermission = callPermission;
    }

    public String getLocWatcher() {
        return isLocWatcher;
    }

    public void setLocWatcher(String isLocWatcher) {
        this.isLocWatcher = isLocWatcher;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public void setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

	public String getIsOsmAuthorized() {
		return isOsmAuthorized;
	}

	public void setIsOsmAuthorized(String isOsmAuthorized) {
		this.isOsmAuthorized = isOsmAuthorized;
	}

    public String getVideoCallPermission() { return videoCallPermission; }

    public void setVideoCallPermission(String videoCallPermission) { this.videoCallPermission = videoCallPermission; }

    @Override
    public String toString() {
        return "KnContact{" +
                "mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", displayName='" + KnGDPRTemplate.name(displayName) + '\'' +
                ", contactType='" + contactType + '\'' +
                ", serviceAuthStatus='" + serviceAuthStatus + '\'' +
                ", clientType='" + clientType + '\'' +
                ", supervisor='" + supervisor + '\'' +
                ", isBroadcaster='" + isBroadcaster + '\'' +
                ", isLocWatcher='" + isLocWatcher + '\'' +
                ", callPermission='" + callPermission + '\'' +
                ", protocolVersion='" + protocolVersion + '\'' +
                ", isOsmAuthorized='" + isOsmAuthorized + '\'' +
                ", videoCallPermission='" + videoCallPermission + '\'' +
                '}';
    }
}
