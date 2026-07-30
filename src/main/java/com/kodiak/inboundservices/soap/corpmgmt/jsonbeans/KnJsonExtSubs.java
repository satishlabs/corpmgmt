/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonExtSubs.java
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
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonExtSubs {
    @JsonProperty(value = "mdn")
    @Schema(description = "Format: Numeric; \n" +
            "Mdn number of the contact. Can have a prefix ‘+’ \n" +
            "Priority: 1")
    private String mdn;
    @JsonProperty(value = "aliasMdn")
    @Schema(description = "Format: Numeric; \n" +
            "aliasMdn number of the contact. Can have a prefix ‘+’ \n" +
            "Priority: 2")
    private String aliasMdn;
    @JsonProperty(value = "userId")
    @Schema(description = "Format: Alpha-Numeric; \n" +
            "UserId(emailAddress) of the Subscriber \n" +
            "Priority: 3")
    private String userId;
    @JsonProperty(value = "name")
    @Schema(description = "The name of the contact")
    private String name;
    @JsonProperty(value = "subsType")
    @Schema(description = "Format: Numeric; \n" +
            "1 – Kodiak External contact\n" +
            "2 – MPTT NNI Subscriber\n")
    private String subsType;

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getAliasMdn() {
        return aliasMdn;
    }

    public void setAliasMdn(String aliasMdn) {
        this.aliasMdn = aliasMdn;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSubsType() {
        return subsType;
    }

    public void setSubsType(String subsType) {
        this.subsType = subsType;
    }
}
