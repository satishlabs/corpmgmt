/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;

import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.common.resources.KnGDPRTemplate;

/**
 * Created by IntelliJ IDEA.
 * File name:   KnServerConfigInfo.java
 * Subsystem:   PoC SOAP Wrapper module
 * <p/>
 * Name                  Date           Release
 * -----------------    -----------     -------
 * Ajit Kumar           Nov 12, 2011     7.2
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


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "subsAddlInfo", propOrder = {"dispatchGrpMember", "internalCorpID", "userAgent", "protocolVersion",
        "subsCreationTime", "lastActivationTime", "billingMDN", "roamingAllowed", "userID", "vendorID", "dispatchType",
        "subsUserID", "aliasMdn", "licenseType", "segmtIndc", "cameraType", "tmpPwd", "tmpPwdExpiry", "mcId", "mcpttId", "mcVideoId",
        "mcDataId","mcpttCompliance","userProfileIndex","userProfileName","isDefaultProfile","onBoardingMailsReqd","pttSettingDocId"})
public class KnSubsAddlInfo {

    @XmlElement(name = "dispatchGrpMember")
    private String dispatchGrpMember;

    @XmlElement(name = "internalCorpID")
    private String internalCorpID;

    @XmlElement(name = "userAgent")
    private String userAgent;

    @XmlElement(name = "protocolVersion")
    private String protocolVersion;

    @XmlElement(name = "subsCreationTime")
    private String subsCreationTime;

    @XmlElement(name = "lastActivationTime")
    private String lastActivationTime;

    @XmlElement(name = "billingMDN")
    private String billingMDN;

    @XmlElement(name = "roamingAllowed")
    private String roamingAllowed;

    @XmlElement(name = "userID")
    private String userID;

    @XmlElement(name = "vendorID")
    private String vendorID;

    @XmlElement(name = "dispatchType")
    private String dispatchType;

    @XmlElement(name = "subsUserID")
    private String subsUserID;

    @XmlElement(name = "aliasMdn")
    private String aliasMdn;

    @XmlElement(name = "licenseType")
    private String licenseType;

    @XmlElement(name = "segmtIndc")
    private String segmtIndc;

    @XmlElement(name = "cameraType")
    private String cameraType;

    @XmlElement(name = "tmpPwd")
    private String tmpPwd;

    @XmlElement(name = "tmpPwdExpiry")
    private String tmpPwdExpiry;

    @XmlElement(name = "mcId")
    private String mcId;

    @XmlElement(name = "mcpttId")
    private String mcpttId;

    @XmlElement(name = "mcVideoId")
    private String mcVideoId;

    @XmlElement(name = "mcDataId")
    private String mcDataId;

    @XmlElement(name = "mcpttCompliance")
    private String mcpttCompliance;
    
    @XmlElement(name = "userProfileIndex")
    private String userProfileIndex;

    @XmlElement(name = "userProfileName")
    private String userProfileName;
    
    @XmlElement(name = "isDefaultProfile")
    private String isDefaultProfile;

    @XmlElement(name = "onBoardingMailsReqd")
    private String onBoardingMailsReqd;

    @XmlElement(name = "pttSettingDocId")
    private String pttSettingDocId;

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

    public String getCameraType() { return cameraType; }

    public void setCameraType(String cameraType) { this.cameraType = cameraType; }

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

    public void setPttSettingDocId(String pttSettingId) {
        this.pttSettingDocId = pttSettingDocId;
    }

    @Override
    public String toString() {
        return "KnSubsAddlInfo{" +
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
                ", cameraType='" + cameraType + '\'' +
                ", tmpPwd='" + tmpPwd + '\'' +
                ", tmpPwdExpiry='" + tmpPwdExpiry + '\'' +
                ", mcId='" + KnGDPRTemplate.mcId(mcId) + '\'' +
                ", mcpttId='" + KnGDPRTemplate.mcpttId(mcpttId) + '\'' +
                ", mcVideoId='" + KnGDPRTemplate.mcvideoId(mcVideoId) + '\'' +
                ", mcDataId='" + KnGDPRTemplate.mcdataId(mcDataId) + '\'' +
                ", mcpttCompliance='" + mcpttCompliance + '\'' +
                ", onBoardingMailsReqd='" + onBoardingMailsReqd + '\'' +
                ", userProfileIndex='" + userProfileIndex + '\'' +
                ", userProfileName='" + userProfileName + '\'' +
                ", isDefaultProfile='" + isDefaultProfile + '\'' +
                ", pttSettingDocId='" + pttSettingDocId + '\'' +
                '}';
    }
}
