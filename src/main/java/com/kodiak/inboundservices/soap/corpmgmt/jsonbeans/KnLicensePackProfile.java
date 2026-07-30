/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnLicensePackProfile.java
 * Subsystem:  PoC
 * <p/>
 * Name                     Date         Release
 * -------------------- ------------ -------------------------------------
 * Shaik Mahaaboob Basha     Sep 30, 2014      7.10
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
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCustomInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "licenPacksProf", propOrder = {"billingNumber", "billingName", "totalNoOfLines", "corpId",
        "corpName", "subscriptionType", "subsClientType", "subsProfile", "serviceAuthStatus", "featureBitInfoList"})
public class KnLicensePackProfile {

    @XmlElement(required = true, name = "billingNumber")
    private String billingNumber;

    @XmlElement(name = "billingName")
    private String billingName;

    @XmlElement(name = "totalNoOfLines")
    private String totalNoOfLines;

    @XmlElement(name = "corpId")
    private String corpId;

    @XmlElement(name = "corpName")
    private String corpName;

    @XmlElement(name = "subscriptionType")
    private String subscriptionType;

    @XmlElement(name = "subsClientType")
    private String subsClientType;

    @XmlElement(name = "addlLicensePackProfile")
    private KnCustomInfo subsProfile;
    
    @XmlElement(name = "serviceAuthStatus")
    private String serviceAuthStatus;

    @XmlElement(name = "featureBitInfoList")
    private KnFeatureBitInfoList featureBitInfoList;

    public String getServiceAuthStatus() {
		return serviceAuthStatus;
	}

	public void setServiceAuthStatus(String serviceAuthStatus) {
		this.serviceAuthStatus = serviceAuthStatus;
	}

	public String getBillingNumber() {
        return billingNumber;
    }

    public void setBillingNumber(String billingNumber) {
        this.billingNumber = billingNumber;
    }

    public String getBillingName() {
        return billingName;
    }

    public void setBillingName(String billingName) {
        this.billingName = billingName;
    }

    public String getTotalNoOfLines() {
        return totalNoOfLines;
    }

    public void setTotalNoOfLines(String totalNoOfLines) {
        this.totalNoOfLines = totalNoOfLines;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public String getCorpName() {
        return corpName;
    }

    public void setCorpName(String corpName) {
        this.corpName = corpName;
    }

    public String getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(String subscriptionType) {
        this.subscriptionType = subscriptionType;
    }

    public String getSubsClientType() {
        return subsClientType;
    }

    public void setSubsClientType(String subsClientType) {
        this.subsClientType = subsClientType;
    }

    public KnCustomInfo getSubsProfile() {
        return subsProfile;
    }

    public void setSubsProfile(KnCustomInfo subsProfile) {
        this.subsProfile = subsProfile;
    }

    public KnFeatureBitInfoList getFeatureBitInfoList() {
        return featureBitInfoList;
    }

    public void setFeatureBitInfoList(KnFeatureBitInfoList featureBitInfoList) {
        this.featureBitInfoList = featureBitInfoList;
    }
}
