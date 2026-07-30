/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnUserInfo.java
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
@XmlType(name = "clientInfo", propOrder = {"clientNotifyURL", "authType", "protocolVersion"})
public class KnUserInfo {

    //stores clientType of user
    @XmlElement(name = "clientNotifyURL")
    private String clientNotifyURL;

    @XmlElement(required = true, name = "authType")
    private String authType;
    //stores protocol version of user

    @XmlElement(required = true, name = "protocolVersion")
    private String protocolVersion;


    public KnUserInfo() {
    }

    /**
     * Parameterized Constructor
     *
     * @param authType      the authType of user
     * @param protocolVersion protocolVersion of the user
     */
    public KnUserInfo(String authType, String protocolVersion) {
        this.authType = authType;
        this.protocolVersion = protocolVersion;
    }

    public String getAuthType() {
        return authType;
    }

    public void setAuthType(String authType) {
        this.authType = authType;
    }

    /**
     * getter method for the Protocol Version
     *
     * @return String protocolVersion
     */
    public String getProtocolVersion() {
        return protocolVersion;
    }

    /**
     * setter method for the protocol Version
     *
     * @param protocolVersion String
     */
    public void setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    public String getClientNotifyURL() {
        return clientNotifyURL;
    }

    public void setClientNotifyURL(String clientNotifyURL) {
        this.clientNotifyURL = clientNotifyURL;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append(" authType - ").append(authType);
        sb.append(", ProtocolVersion - ").append(protocolVersion);
        sb.append(", clientNotifyURL - ").append(clientNotifyURL);
        return sb.toString();
    }
}
