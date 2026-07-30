/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonActCodeResponse.java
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

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMailInfo;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonActCodeResponse extends KnStatusInfo {

    @JsonProperty(value = "activationCode")
    @Schema(description = "The newly generated Activation code")
    private String activationCode;
    @JsonProperty(value = "firstName")
    @Schema(description = "First name of the subscriber")
    private String firstName;
    @JsonProperty(value = "lastName")
    @Schema(description = "Last name of the subscriber")
    private String lastName;
    @JsonProperty(value = "activationTimestamp")
    @Schema(description = "Format: Timestamp; \n" +
            "The timestamp of activationCodeGeneration. Applicable if ActivationCode is returned")
    private String activationTimestamp;
    @JsonProperty(value = "expiryTimestamp")
    @Schema(description = "Format: Timestamp; \n" +
            "The expiry timestamp of the activation code")
    private String expiryTimestamp;
    @JsonProperty(value = "mailInfo")
    @Schema(description = "The mail info w.r.t. the Activation process")
    private KnJsonMailInfo mailInfo;

    public String getActivationCode() {
        return activationCode;
    }

    public void setActivationCode(String activationCode) {
        this.activationCode = activationCode;
    }

    public KnJsonMailInfo getMailInfo() {
        return mailInfo;
    }

    public void setMailInfo(KnJsonMailInfo mailInfo) {
        this.mailInfo = mailInfo;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getActivationTimestamp() {
        return activationTimestamp;
    }

    public void setActivationTimestamp(String activationTimestamp) {
        this.activationTimestamp = activationTimestamp;
    }

    public String getExpiryTimestamp() {
        return expiryTimestamp;
    }

    public void setExpiryTimestamp(String expiryTimestamp) {
        this.expiryTimestamp = expiryTimestamp;
    }
}
