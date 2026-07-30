/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonServerConfigInfo.java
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
public class KnJsonServerConfigInfo {

    @JsonProperty(value = "poCServerName", required = true)
    @Schema(description = "Indicates PoC Server Name", required = true)
    private String PoCServerName;

    @JsonProperty(value = "XDMServerName", required = true)
    @Schema(description = "Indicates XDM Server Name", required = true)
    private String XDMServerName;

    @JsonProperty(value = "presenceServerName", required = true)
    @Schema(description = "Indicates Presence Server Name", required = true)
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
