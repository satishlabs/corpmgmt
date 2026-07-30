/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.resources.KnGDPRTemplate;
import io.swagger.v3.oas.annotations.media.Schema;


/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubsAddlInfo.java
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

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubsAddlInfo {

    @JsonProperty(value = "dispatchGrpMember")
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the state of the dispatcher. \n" +
            "Supported values are \n" +
            "0 – Not a Dispatch Group Member\n" +
            "1 – Dispatch Group Member\n")
    private String dispatchGrpMember;

    @JsonProperty(value = "internalCorpID")
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the internal corpId for the corporate")
    private String internalCorpID;

    @JsonProperty(value = "userAgent")
    @Schema(description = "User Agent information of the subscriber Client ")
    private String userAgent;

    @JsonProperty(value = "protocolVersion")
    @Schema(description = "Client Protocol version ")
    private String protocolVersion;

    @JsonProperty(value = "subsCreationTime")
    @Schema(description = "Format: Long; \n" +
            "Subscriber Profile creation time in Milli Seconds in UTC")
    private String subsCreationTime;

    @JsonProperty(value = "lastActivationTime")
    @Schema(description = "Format: Long; \n" +
            "Subscriber last activated time in milliseconds in UTC")
    private String lastActivationTime;

    @JsonProperty(value = "billingMDN")
    @Schema(description = "This field shall be available if the MDN is pseudo number " +
            "and this shall represented as  Billing MDN or PAM Account ID")
    private String billingMDN;

    @JsonProperty(value = "roamingAllowed")
    @Schema(description = "Format: Integer; \n" +
            "This field shall describe about the Roaming profile type allowed for a Subscriber\n" +
            "ENUM applicable are: \n" +
            "1 - Home\n" +
            "2 - National\n" +
            "3 – International\n")
    private String roamingAllowed;

    @JsonProperty(value = "userID")
    @Schema(description = "This field shall be available if the userID is associated for a Subscriber")
    private String userID;

    @JsonProperty(value = "vendorID")
    @Schema(description = "This field shall be available if  the vendorID is associated for a Subscriber")
    private String vendorID;

    @JsonProperty(value = "dispatchType")
    @Schema(description = "Format: Numeric; \n" +
            "Dispatcher Type. \n" +
            "Supported Values:\n" +
            "0 – PC Dispatch\n" +
            "1 – Web Dispatch\n")
    private String dispatchType;

    @JsonProperty(value = "subsUserID")
    @Schema(description = "Format: Alpha-Numeric; \n" +
            "Unique Email Address associated with the Subscriber")
    private String subsUserID;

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

    @JsonProperty(value = "segmtIndc")
    @Schema(description = "Format: String; \n" +
            "This value identifies the MDN Type. E.g FirstNet Users etc \n")
    private String segmtIndc;

    @JsonProperty(value = "tmpPwd")
    @Schema(description = "Format: Password Regex; \n" +
            "This value identifies the temp password of User \n")
    private String tmpPwd;

    @JsonProperty(value = "tmpPwdExpiry")
    @Schema(description = "Format: Timestamp in String; Expiry time of generated temp password")
    private String tmpPwdExpiry;

    @JsonProperty(value = "mcId")
    @Schema(description = "Format: Unique URI associated with subscriber")
    private String mcId;

    @JsonProperty(value = "mcpttId")
    @Schema(description = "Format: Unique URI associated with subscriber")
    private String mcpttId;

    @JsonProperty(value = "mcVideoId")
    @Schema(description = "Format: Unique URI associated with subscriber")
    private String mcVideoId;

    @JsonProperty(value = "mcDataId")
    @Schema(description = "Format: Unique URI associated with subscriber")
    private String mcDataId;

    @JsonProperty(value = "mcpttCompliance")
    @Schema(description = "Format: Numeric; \n" +
            "Mcptt Compliance Type. \n" +
            "Supported Values:\n" +
            "0 – NON-MCPTT Compliance\n" +
            "1 – MCPTT Compliance\n")
    private String mcpttCompliance;
    
    @JsonProperty(value = "userProfileIndex")
    @Schema(description = "user Profile Index")
    private String userProfileIndex;

    @JsonProperty(value = "userProfileName")
    @Schema(description = "user Profile Name")
    private String userProfileName;
    
    @JsonProperty(value = "isDefaultProfile")
    @Schema(description = "is Default Profile")
    private String isDefaultProfile;

    @JsonProperty(value = "onBoardingMailsReqd")
    @Schema(description = "on BoardingMails Reqd")
    private String onBoardingMailsReqd;

    @JsonProperty(value = "cameraType")
    @Schema(description = "Camera Type of Standalone Camera ")
    private String cameraType;

    @JsonProperty(value = "pttSettingDocId")
    @Schema(description = "pttSettingDocId")
    private String pttSettingDocId;

    public String getCameraType() {
        return cameraType;
    }

    public void setCameraType(String cameraType) {
        this.cameraType = cameraType;
    }

    /**
     * getter method for Dispacth Group Member
     *
     * @return String dispatchGrpMember
     */

    public String getDispatchGrpMember() {
        return dispatchGrpMember;
    }

    public String getInternalCorpID() {
        return internalCorpID;
    }

    public void setInternalCorpID(String internalCorpID) {
        this.internalCorpID = internalCorpID;
    }

    /**
     * getter method for Dispacth Group Member
     *
     * @return String dispatchGrpMember
     */
    public void setDispatchGrpMember(String dispatchGrpMember) {
        this.dispatchGrpMember = dispatchGrpMember;
    }

    /**
     * getter method for User Agent
     *
     * @return String userAgent
     */

    public String getUserAgent() {
        return userAgent;
    }

    /**
     * setter method for User Agent
     *
     * @param userAgent
     */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    /**
     * getter method for Subscriber Creation Time
     *
     * @return String subsCreationTime
     */

    public String getSubsCreationTime() {
        return subsCreationTime;
    }

    /**
     * setter method for Subscriber Creation Time
     *
     * @param subsCreationTime
     */
    public void setSubsCreationTime(String subsCreationTime) {
        this.subsCreationTime = subsCreationTime;
    }

    public String getLastActivationTime() {
        return lastActivationTime;
    }

    public void setLastActivationTime(String lastActivationTime) {
        this.lastActivationTime = lastActivationTime;
    }

    public String getBillingMDN() {
        return billingMDN;
    }

    public void setBillingMDN(String billingMDN) {
        this.billingMDN = billingMDN;
    }

    public String getRoamingAllowed() {
        return roamingAllowed;
    }

    public void setRoamingAllowed(String roamingAllowed) {
        this.roamingAllowed = roamingAllowed;
    }

    public String getDispatchType() {
        return dispatchType;
    }

    public void setDispatchType(String dispatchType) {
        this.dispatchType = dispatchType;
    }

    public String getSubsUserID() {
        return subsUserID;
    }

    public void setSubsUserID(String subsUserID) {
        this.subsUserID = subsUserID;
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

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public void setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    public String getSegmtIndc() {
        return segmtIndc;
    }

    public void setSegmtIndc(String segmtIndc) {
        this.segmtIndc = segmtIndc;
    }

    public String getTmpPwd() {
        return tmpPwd;
    }

    public void setTmpPwd(String tmpPwd) {
        this.tmpPwd = tmpPwd;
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

    public String getTmpPwdExpiry() {
        return tmpPwdExpiry;
    }

    public void setTmpPwdExpiry(String tmpPwdExpiry) {
        this.tmpPwdExpiry = tmpPwdExpiry;
    }

    public String getMcId() {
        return mcId;
    }

    public void setMcId(String mcId) {
        this.mcId = mcId;
    }

    public String getMcpttId() {
        return mcpttId;
    }

    public void setMcpttId(String mcpttId) {
        this.mcpttId = mcpttId;
    }

    public String getMcVideoId() {
        return mcVideoId;
    }

    public void setMcVideoId(String mcVideoId) {
        this.mcVideoId = mcVideoId;
    }

    public String getMcDataId() {
        return mcDataId;
    }

    public void setMcDataId(String mcDataId) {
        this.mcDataId = mcDataId;
    }

    public String getMcpttCompliance() { return mcpttCompliance; }

    public void setMcpttCompliance(String mcpttCompliance) { this.mcpttCompliance = mcpttCompliance; }
    
    public String getUserProfileIndex() {
		return userProfileIndex;
	}

	public void setUserProfileIndex(String userProfileIndex) {
		this.userProfileIndex = userProfileIndex;
	}

	public String getUserProfileName() {
		return userProfileName;
	}

	public void setUserProfileName(String userProfileName) {
		this.userProfileName = userProfileName;
	}

	public String getIsDefaultProfile() {
		return isDefaultProfile;
	}

	public void setIsDefaultProfile(String isDefaultProfile) {
		this.isDefaultProfile = isDefaultProfile;
	}

    public String getOnBoardingMailsReqd() {return onBoardingMailsReqd; }

    public void setOnBoardingMailsReqd(String onBoardingMailsReqd) {this.onBoardingMailsReqd = onBoardingMailsReqd; }

    public String getPttSettingDocId() {
        return pttSettingDocId;
    }

    public void setPttSettingDocId(String pttSettingDocId) {
        this.pttSettingDocId = pttSettingDocId;
    }

    @Override
    public String toString() {
        return "KnJsonSubsAddlInfo{" +
                "dispatchGrpMember='" + dispatchGrpMember + '\'' +
                ", internalCorpID='" + internalCorpID + '\'' +
                ", userAgent='" + userAgent + '\'' +
                ", protocolVersion='" + protocolVersion + '\'' +
                ", subsCreationTime='" + subsCreationTime + '\'' +
                ", lastActivationTime='" + lastActivationTime + '\'' +
                ", billingMDN='" + KnGDPRTemplate.mdn(billingMDN) + '\'' +
                ", roamingAllowed='" + roamingAllowed + '\'' +
                ", userID='" + KnGDPRTemplate.userId(userID) + '\'' +
                ", vendorID='" + vendorID + '\'' +
                ", dispatchType='" + dispatchType + '\'' +
                ", subsUserID='" + KnGDPRTemplate.userId(subsUserID) + '\'' +
                ", aliasMdn='" + KnGDPRTemplate.mdn(aliasMdn) + '\'' +
                ", licenseType='" + licenseType + '\'' +
                ", segmtIndc='" + segmtIndc + '\'' +
                ", tmpPwd='" + tmpPwd + '\'' +
                ", tmpPwdExpiry='" + tmpPwdExpiry + '\'' +
                ", mcId='" + KnGDPRTemplate.mcId(mcId) + '\'' +
                ", mcpttId='" + KnGDPRTemplate.mcpttId(mcpttId) + '\'' +
                ", mcVideoId='" + KnGDPRTemplate.mcvideoId(mcVideoId) + '\'' +
                ", mcDataId='" + KnGDPRTemplate.mcdataId(mcDataId) + '\'' +
                ", mcpttCompliance='" + mcpttCompliance + '\'' +
                ", userProfileIndex='" + userProfileIndex + '\'' +
                ", userProfileName='" + userProfileName + '\'' +
                ", isDefaultProfile='" + isDefaultProfile + '\'' +
                ", onBoardingMailsReqd='" + onBoardingMailsReqd + '\'' +
                ", cameraType='" + cameraType + '\'' +
                ", pttSettingDocId='" + pttSettingDocId + '\'' +
                '}';
    }
}
