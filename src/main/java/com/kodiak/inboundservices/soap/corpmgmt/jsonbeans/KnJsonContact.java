/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonContact.java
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
import com.kodiak.common.resources.KnGDPRTemplate;
import io.swagger.v3.oas.annotations.media.Schema;



@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonContact {
    @JsonProperty(value = "mdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "mdn number of the contact. Can have a prefix ‘+’")
    private String mdn;
    @JsonProperty(value = "displayName")
    @Schema(description = "The name of the contact mdn")
    private String displayName;
    @JsonProperty(value = "contactType")
    @Schema(description = "Format: Numeric; \n" +
            "1 – Corporate\n" +
            "2 – CorpAndPublic\n" +
            "3 – External\n")
    private String contactType;
    @JsonProperty(value = "serviceAuthStatus")
    @Schema(description = "Format: Numeric; \n" +
            "0 – Provisioned\n" +
            "2 – Activated\n" +
            "3 – Deactivated\n")
    private String serviceAuthStatus;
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
    @JsonProperty(value = "supervisor")
    @Schema(description = "Format: Numeric; \n" +
            "The flag indicating whether a group member is supervisor. " +
            "During Group creation this will be defaulted to 0 if not specified.\n" +
            "0 – normal member\n" +
            "1 – normal supervisor\n" +
            "2 – dispatcher member\n" +
            "3 – poc donor radio \n")
    private String supervisor;
    @JsonProperty(value = "isBroadcaster")
    @Schema(description = "Format: Numeric; \n" +
            "This flag is to indicate whether the MDN is a broadcaster of the broadcast group.\n" +
            "0 – Non  Broadcaster\n" +
            "1 – Broadcaster\n")
    private String broadcaster;
    @JsonProperty(value = "isLocWatcher")
    @Schema(description = "Format: Numeric; \n" +
            "This flag is to indicate a group member is location watcher.\n" +
            "0 – Non –watcher\n" +
            "1 – Watcher\n" +
            "If not passed in the request, server will take the default value.\n")
    private String locWatcher;
    @JsonProperty(value = "callPermission")
    @Schema(description = "<call initiate permission >,<call receive permission >,<in call permission>\n" +
            "\n" +
            "Below are enum values for associated permission:\n" +
            "\n" +
            "Call initiate permission.\n" +
            "0  – Allow \n" +
            "1  - Don’t allow.\n" +
            "\n" +
            "Call receive permission\n" +
            "0  – Allow \n" +
            "1  - Don’t allow.\n" +
            "\n" +
            "In call permissions\n" +
            "0 – Talk + listen.\n" +
            "1 – Listen only.\n" +
            "\n" +
            "Note: This is applicable only for group members.If this tag is not passed then default <0,0,0> will be applied\n")
    private String  callPermission; //Modified for 8.1.1 Changes
    @JsonProperty(value = "videoCallPermission")
    @Schema(description = "<video call initiate permission >,<video call receive permission >,<video in call permission>\n" +
            "\n" +
            "Below are enum values for associated permission:\n" +
            "\n" +
            "Video Call initiate permission.\n" +
            "0  – Allow \n" +
            "1  - Don’t allow.\n" +
            "\n" +
            "Video Call receive permission\n" +
            "0  – Allow \n" +
            "1  - Don’t allow.\n" +
            "\n" +
            "Video In call permissions\n" +
            "0 – Talk + listen.\n" +
            "1 – Listen only.\n" +
            "\n" +
            "Note: This is applicable only for group members.If this tag is not passed then default <0,0,0> will be applied\n")
    private String  videoCallPermission;
    @JsonProperty(value = "protocolVersion")
    @Schema(description = "Format: Numeric; \n" +
            "This flag is to indicate Subscriber Protocol Version")
    private String protocolVersion;
    @JsonProperty(value = "isOsmAuthorized")
    @Schema(description = "This flag indicates if member is authorized to OSM.")
    private String isOsmAuthorized;


    public String getVideoCallPermission() { return videoCallPermission; }

    public void setVideoCallPermission(String videoCallPermission) { this.videoCallPermission = videoCallPermission; }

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
        return broadcaster;
    }

    public void setBroadcaster(String broadcaster) {
        this.broadcaster = broadcaster;
    }

    public String getCallPermission() {
        return callPermission;
    }

    public void setCallPermission(String callPermission) {
        this.callPermission = callPermission;
    }

    public String getLocWatcher() {
        return locWatcher;
    }

    public void setLocWatcher(String locWatcher) {
        this.locWatcher = locWatcher;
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

	@Override
    public String toString() {
        return "KnJsonContact{" +
                "mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", displayName='" + KnGDPRTemplate.name(displayName) + '\'' +
                ", contactType='" + contactType + '\'' +
                ", serviceAuthStatus='" + serviceAuthStatus + '\'' +
                ", clientType='" + clientType + '\'' +
                ", supervisor='" + supervisor + '\'' +
                ", broadcaster='" + broadcaster + '\'' +
                ", locWatcher='" + locWatcher + '\'' +
                ", callPermission='" + callPermission + '\'' +
                ", protocolVersion='" + protocolVersion + '\'' +
                ", isOsmAuthorized='" + isOsmAuthorized + '\'' +
                ", videoCallPermission='" + videoCallPermission + '\'' +
                '}';
    }
}
