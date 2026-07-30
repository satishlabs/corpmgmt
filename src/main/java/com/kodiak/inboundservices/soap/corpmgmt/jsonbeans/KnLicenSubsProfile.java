/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnLicenSubsProfile.java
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

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "licenSubsProfile", propOrder = {"mdn", "name", "serviceAuthStatus", "markStatus", "userID", "vendorID", "subscriptionType"})

public class KnLicenSubsProfile {

    @XmlElement(name = "mdn", required = false)
    private String mdn;
    @XmlElement(name = "name", required = false)
    private String name;
    @XmlElement(name = "serviceAuthStatus", required = false)
    private String serviceAuthStatus;
    @XmlElement(name = "markStatus", required = false)
    private String markStatus;
    @XmlElement(name = "userID", required = false)
    private String userID;
    @XmlElement(name = "vendorID", required = false)
    private String vendorID;
    @XmlElement(name = "subscriptionType", required = false)
    private String subscriptionType;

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

	public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getServiceAuthStatus() {
        return serviceAuthStatus;
    }

    public void setServiceAuthStatus(String serviceAuthStatus) {
        this.serviceAuthStatus = serviceAuthStatus;
    }

    public String getMarkStatus() {
        return markStatus;
    }

    public void setMarkStatus(String markStatus) {
        this.markStatus = markStatus;
    }

    public String getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(String subscriptionType) {
        this.subscriptionType = subscriptionType;
    }
}
