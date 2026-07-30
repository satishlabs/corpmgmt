/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubsProperty.java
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
public class KnJsonSubsProperty {

    @JsonProperty(value = "subscriberName")
    @Schema(description = "Format: Alpha-numeric; \n" +
            "Display name for the Subscriber")
    private String subscriberName;
    @JsonProperty(value = "subscriptionType")
    @Schema(description = "Format: Numeric; \n" +
            "Subscription type\n" +
            "1 = Corporate\n" +
            "2 = CorporateAndPublic\n")
    private String subscriptionType;
    @JsonProperty(value = "eMailAddress")
    @Schema(description = "Format: Alpha-Numeric; \n" +
            "Email Address of the Subscriber")
    private String eMailAddress;
    @JsonProperty(value = "dispatchType")
    @Schema(description = "Format: Numeric; \n" +
            "To identify if the Subscriber (Dispatcher) is enabled for Web Dispatcher services.\n" +
            "1 - Web Based\n")
    private String dispatchType;
    @JsonProperty(value = "userId")
    @Schema(description = "Format: Alpha-numeric; \n" +
            "To identify the Unique User Id of the Dispatch Subscriber")
    private String userId;
    @JsonProperty(value = "serviceAuthStatus")
    @Schema(description = "Format: Numeric; \n" +
            "Allowed values :- \n" +
            "2 – Activated \n" +
            "3 - Deactivated \n")
    private String serviceAuthStatus;
    @JsonProperty(value = "aliasMdn")
    @Schema(description = "Format: Numeric; \n" +
            "aliasMdn of the Subscriber. aliasMdn is numeric and can have a prefix ‘+’")
    private String aliasMdn;
    @JsonProperty(value = "tmpPwdMode")
    @Schema(description = "Format: Numeric; \n" +
            "Flag to send temp password via Email or SMS or None or both; 0: Email, 1: Message; 2: Both")
    private String tmpPwdMode;
    @JsonProperty(value = "sendAccountMail")
    @Schema(description = "Format: Numeric; \n" +
            "Flag to send account mail to user’s Mail-ID; 1: Send Account mail to User’s Mail-ID (Default), 2: Don’t send Account mail to User’s Mail-ID")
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
