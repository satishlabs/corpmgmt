/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnJsonTempPasswordResponse.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Saurabh Kumar      Jan 10, 2019      9.03
 * <p/>
 * <p/>
 * 9th Floor, MFar Manyata Tech Park
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonTempPasswordResponse extends KnStatusInfo {
    @JsonProperty(value = "subscriberMdn", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’", required = false)
    private String subscriberMdn;
    @JsonProperty(value = "aliasMdn")
    @Schema(description = "Format: Numeric; \n" +
            "aliasMdn of the Subscriber. aliasMdn is numeric and can have a prefix ‘+’")
    private String aliasMdn;
    @JsonProperty(value = "tmpPwd")
    @Schema(description = "Format: String; Temporary password of the subscriber")
    private String tmpPwd;
    @JsonProperty(value = "tmpPwdExpiry")
    @Schema(description = "Format: Timestamp in String; Expiry time of generated temp password")
    private String tmpPwdExpiry;

    public String getSubscriberMdn() {
        return subscriberMdn;
    }

    @Override
    public void setSubscriberMdn(String subscriberMdn) {
        this.subscriberMdn = subscriberMdn;
    }

    public String getAliasMdn() {
        return aliasMdn;
    }

    @Override
    public void setAliasMdn(String aliasMdn) {
        this.aliasMdn = aliasMdn;
    }

    public String getTmpPwd() {
        return tmpPwd;
    }

    @Override
    public void setTmpPwd(String tmpPwd) {
        this.tmpPwd = tmpPwd;
    }

    public String getTmpPwdExpiry() {
        return tmpPwdExpiry;
    }

    @Override
    public void setTmpPwdExpiry(String tmpPwdExpiry) {
        this.tmpPwdExpiry = tmpPwdExpiry;
    }

    @Override
    public String toString() {
        return "KnJsonTempPasswordResponse{" +
                "subscriberMdn='" +KnGDPRTemplate.mdn(subscriberMdn)+ '\'' +
                ", aliasMdn='" + KnGDPRTemplate.mdn(aliasMdn)+ '\'' +
                ", tmpPwd='" + tmpPwd + '\'' +
                ", tmpPwdExpiry='" + tmpPwdExpiry + '\'' +
                '}';
    }
}
