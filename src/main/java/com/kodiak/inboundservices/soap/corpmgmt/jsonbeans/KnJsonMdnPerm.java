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
 * File name:  KnJsonMdnPerm.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Dec 07, 2017                9.0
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
public class KnJsonMdnPerm {
    @JsonProperty(value = "mdn", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Mdn number of the contact. Can have a prefix ‘+’", required = true)
    private String mdn;
    @JsonProperty(value = "subsName")
    @Schema(description = "Format: String; \n" +
            "Subscriber Name")
    private String subsName;
    @JsonProperty(value = "ambientListening")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for Ambient listening \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String ambientListening;
    @JsonProperty(value = "discreteListening")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for Discrete listening \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String discreteListening;
    @JsonProperty(value = "userCheck")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for User Check \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String userCheck;
    @JsonProperty(value = "userEnable")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for User Enabled/Disabled \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String userEnable;
    @JsonProperty(value = "remoteEmergPermission")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for User Enabled/Disabled \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String remoteEmergPermission;
    @JsonProperty(value = "mcVideoUnConfirmedPull")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for User Enabled/Disabled \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String mcVideoUnConfirmedPull;
    @JsonProperty(value = "commonContact")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for User Enabled/Disabled \n" +
            "1 – Enabled \n")
    private String commonContact;

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getSubsName() {
        return subsName;
    }

    public void setSubsName(String subsName) {
        this.subsName = subsName;
    }

    public String getAmbientListening() {
        return ambientListening;
    }

    public void setAmbientListening(String ambientListening) {
        this.ambientListening = ambientListening;
    }

    public String getDiscreteListening() {
        return discreteListening;
    }

    public void setDiscreteListening(String discreteListening) {
        this.discreteListening = discreteListening;
    }

    public String getUserCheck() {
        return userCheck;
    }

    public void setUserCheck(String userCheck) {
        this.userCheck = userCheck;
    }

    public String getUserEnable() {
        return userEnable;
    }

    public void setUserEnable(String userEnable) {
        this.userEnable = userEnable;
    }

    public String getRemoteEmergPermission() {
        return remoteEmergPermission;
    }

    public void setRemoteEmergPermission(String remoteEmergPermission) {
        this.remoteEmergPermission = remoteEmergPermission;
    }

    public String getMcVideoUnConfirmedPull() {
        return mcVideoUnConfirmedPull;
    }

    public void setMcVideoUnConfirmedPull(String mcVideoUnConfirmedPull) {
        this.mcVideoUnConfirmedPull = mcVideoUnConfirmedPull;
    }

    public String getCommonContact() { return commonContact; }

    public void setCommonContact(String commonContact) { this.commonContact = commonContact; }
}
