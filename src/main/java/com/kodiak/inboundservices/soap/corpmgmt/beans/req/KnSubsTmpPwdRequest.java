/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * ************************************************************************
 * <p>
 * File name:  KnSubsTmpPwdRequest.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Nov 20, 2018                   9.0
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
@XmlType(name = "SubsTmpPwdRequest", propOrder = {"corpId", "inContextIdInfo", "subscriberMdn", "aliasMdn", "tmpPwd", "tmpPwdMode", "tmpPwdExpiry"})
public class KnSubsTmpPwdRequest {
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "subscriberMdn", required = false, namespace = "")
    private String subscriberMdn;
    @XmlElement(name = "aliasMdn", required = false, namespace = "")
    private String aliasMdn;
    @XmlElement(name = "tmpPwd", required = true, namespace = "")
    private String tmpPwd;
    @XmlElement(name = "tmpPwdMode", required = false, namespace = "")
    private String tmpPwdMode;
    @XmlElement(name = "tmpPwdExpiry", required = true, namespace = "")
    private String tmpPwdExpiry;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getSubscriberMdn() {
        return subscriberMdn;
    }

    public void setSubscriberMdn(String subscriberMdn) {
        this.subscriberMdn = subscriberMdn;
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

    public String getTmpPwd() {
        return tmpPwd;
    }

    public void setTmpPwd(String tmpPwd) {
        this.tmpPwd = tmpPwd;
    }

    public String getTmpPwdExpiry() {
        return tmpPwdExpiry;
    }

    public void setTmpPwdExpiry(String tmpPwdExpiry) {
        this.tmpPwdExpiry = tmpPwdExpiry;
    }

    @Override
    public String toString() {
        return "KnSubsTmpPwdRequest{" +
                "corpId='" + corpId + '\'' +
                ", inContextIdInfo=" + inContextIdInfo +
                ", subscriberMdn='" + KnGDPRTemplate.mdn(subscriberMdn) + '\'' +
                ", aliasMdn='" + KnGDPRTemplate.mdn(aliasMdn) + '\'' +
                ", tmpPwd='" + tmpPwd + '\'' +
                ", tmpPwdMode='" + tmpPwdMode + '\'' +
                ", tmpPwdExpiry='" + tmpPwdExpiry + '\'' +
                '}';
    }
}
