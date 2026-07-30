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

/**
 * ************************************************************************
 * <p>
 * File name:  KnSubsProperty.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Jan 30, 2017                8.3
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

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "subsProperties", propOrder = {"subscriberName", "subscriptionType", "eMailAddress", "dispatchType",
        "userId", "serviceAuthStatus", "aliasMdn", "tmpPwdMode", "sendAccountMail"})
public class KnSubsProperty {

    @XmlElement(name = "subscriberName", required = false)
    private String subscriberName;
    @XmlElement(name = "subscriptionType", required = false)
    private String subscriptionType;
    @XmlElement(name = "eMailAddress", required = false)
    private String eMailAddress;
    @XmlElement(name = "dispatchType", required = false)
    private String dispatchType;
    @XmlElement(name = "userId", required = false)
    private String userId;
    @XmlElement(name = "serviceAuthStatus", required = false)
    private String serviceAuthStatus;
    @XmlElement(name = "aliasMdn", required = false)
    private String aliasMdn;
    @XmlElement(name = "tmpPwdMode", required = false)
    private String tmpPwdMode;
    @XmlElement(name = "sendAccountMail", required = false)
    private String sendAccountMail;

    public String getSubscriberName() {
        return subscriberName;
    }

    public void setSubscriberName(String subscriberName) {
        this.subscriberName = subscriberName;
    }

    public String getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(String subscriptionType) {
        this.subscriptionType = subscriptionType;
    }

    public String getEmail() {
        return eMailAddress;
    }

    public void setEmail(String eMailAddress) {
        this.eMailAddress = eMailAddress;
    }

    public String getDispatchType() {
        return dispatchType;
    }

    public void setDispatchType(String dispatchType) {
        this.dispatchType = dispatchType;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getServiceAuthStatus() {
        return serviceAuthStatus;
    }

    public void setServiceAuthStatus(String serviceAuthStatus) {
        this.serviceAuthStatus = serviceAuthStatus;
    }

    public String getAliasMdn() {
        return aliasMdn;
    }

    public void setAliasMdn(String aliasMdn) {
        this.aliasMdn = aliasMdn;
    }

    public String getTmpPwdMode() {
        return tmpPwdMode;
    }

    public void setTmpPwdMode(String tmpPwdMode) {
        this.tmpPwdMode = tmpPwdMode;
    }

    public String getSendAccountMail() {
        return sendAccountMail;
    }

    public void setSendAccountMail(String sendAccountMail) {
        this.sendAccountMail = sendAccountMail;
    }
}
