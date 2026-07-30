/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by IntelliJ IDEA.
 * File name:   KnAuthHeader.java
 * Subsystem:   SOAP Wrapper for PAM Subs Acc
 * <p/>
 * Name                          Date           Release
 * -------------------          -----------     -------
 * Shaik Mahaaboob Basha         Oct 1, 2014     7.10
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
 */
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCredentialInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "authInfo", propOrder = {"userInfo", "credentialInfo"})
public class KnAuthHeader {
    @XmlElement(required = true, name = "clientInfo")
    private KnUserInfo userInfo;

    @XmlElement(name = "credentialInfo")
    private KnCredentialInfo credentialInfo;

    /**
     *
     */
    public KnAuthHeader() {
    }

    /**
     * @param userInfo       KnUserInfo Object
     * @param credentialInfo KnCredentialInfo Object
     */
    public KnAuthHeader(KnUserInfo userInfo, KnCredentialInfo credentialInfo) {
        this.userInfo = userInfo;
        this.credentialInfo = credentialInfo;
    }

    /**
     * getter method for the UserInfo Object
     *
     * @return KnUserInfo Object
     */
    public KnUserInfo getUserInfo() {
        return userInfo;
    }

    /**
     * setter method for the UserInfo Object
     *
     * @param userInfo KnUserInfo Object
     */
    public void setUserInfo(KnUserInfo userInfo) {
        this.userInfo = userInfo;
    }

    /**
     * getter method for the Credential Info Object
     *
     * @return KnCredentialInfo Object
     */
    public KnCredentialInfo getCredentialInfo() {
        return credentialInfo;
    }

    /**
     * setter method for the Credential Info Object
     *
     * @param credentialInfo KnCredentialInfo Object
     */
    public void setCredentialInfo(KnCredentialInfo credentialInfo) {
        this.credentialInfo = credentialInfo;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder(300);
        sb.append("AuthHeader Info Object :");
        sb.append(", UserInfo - ").append(userInfo);
        sb.append(", CredentialInfo - ").append(credentialInfo);
        return sb.toString();
    }
}
