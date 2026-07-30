/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonUserProfile.java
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
public class KnJsonUserProfile {

    @JsonProperty(value = "userId", required = true)
    @Schema(description = "To identify the Unique User Id of the " +
            "Subscriber (Subscriber email id)", required = true)
    private String userId;
    @JsonProperty(value = "userType", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "1 – Super admin, 2 – Other", required = true)
    private String userType;
    @JsonProperty(value = "mdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Subscriber MDN, Applicable for Dispatcher",  required = true)
    private String mdn;
    @JsonProperty(value = "accState")
    @Schema(description = "Format: Numeric; \n" +
            "0 – unverified, 1 – verified, 3 – disabled")
    private String accState;
    @JsonProperty(value = "actCode")
    @Schema(description = "Subscribers activation code, applicable for Dispatcher")
    private String actCode;
    @JsonProperty(value = "creationDate")
    @Schema(description = "The user creation date in milliseconds")
    private String creationDate;
    @JsonProperty(value = "aliasMdn", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "Alias MDN, Applicable for LicenseType User",  required = false)
    private String aliasMdn;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getAccState() {
        return accState;
    }

    public void setAccState(String accState) {
        this.accState = accState;
    }

    public String getActCode() {
        return actCode;
    }

    public void setActCode(String actCode) {
        this.actCode = actCode;
    }

    public String getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(String creationDate) {
        this.creationDate = creationDate;
    }

    public String getAliasMdn() {
        return aliasMdn;
    }

    public void setAliasMdn(String aliasMdn) {
        this.aliasMdn = aliasMdn;
    }
}
