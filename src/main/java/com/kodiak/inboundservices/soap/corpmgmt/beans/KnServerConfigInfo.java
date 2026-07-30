/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by IntelliJ IDEA.
 * File name:   KnServerConfigInfo.java
 * Subsystem:   PoC SOAP Wrapper module
 * <p/>
 * Name                  Date           Release
 * -----------------    -----------     -------
 * Ravi Shanker .P       Nov 26, 2010     7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "serverConfigInfo", propOrder = {"PoCServerName", "XDMServerName", "presenceServerName"})
public class KnServerConfigInfo {

    @XmlElement(required = true,name = "poCServerName")
    private String PoCServerName;

    @XmlElement(required = true,name = "XDMServerName")
    private String XDMServerName;

    @XmlElement(required = true,name = "presenceServerName")
    private String presenceServerName;

    /**
     * getter method for PoC Server Name
     *
     * @return String PoCServerName
     */
    public String getPoCServerName() {
        return PoCServerName;
    }

    /**
     * setter method for PoC Server Name
     *
     * @param poCServerName String
     */
    public void setPoCServerName(String poCServerName) {
        this.PoCServerName = poCServerName;
    }

    /**
     * getter method for XDM Server Name
     *
     * @return String XDMServerName
     */
    public String getXDMServerName() {
        return XDMServerName;
    }

    /**
     * setter method for XDM Server Name
     *
     * @param XDMServerName String
     */
    public void setXDMServerName(String XDMServerName) {
        this.XDMServerName = XDMServerName;
    }

    /**
     * getter method for Presence Server Name
     *
     * @return String presenceServerName
     */
    public String getPresenceServerName() {
        return presenceServerName;
    }

    /**
     * setter method for Presence Server Name
     *
     * @param presenceServerName String
     */
    public void setPresenceServerName(String presenceServerName) {
        this.presenceServerName = presenceServerName;
    }


    public String toString() {
        StringBuffer strBuffer = new StringBuffer();
        strBuffer.append(" PoC Server Name - ").append(PoCServerName);
        strBuffer.append(", XDM Server Name - ").append(XDMServerName);
        strBuffer.append(", Presence Server Name - ").append(presenceServerName);

        return strBuffer.toString();
    }
}
