/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnSubErrorCode.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        11-01-2011      7.0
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
public class KnSubErrorCode {

    private String id;
    private String attribute;
    private String errorMsg;
    private String fCode;


    public KnSubErrorCode(String id, String attribute, String errorMsg, String fCode) {
        this.id = id;
        this.attribute = attribute;
        this.errorMsg = errorMsg;
        this.fCode = fCode;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAttribute() {
        return attribute;
    }

    public void setAttribute(String attribute) {
        this.attribute = attribute;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public String getFCode() {
        return fCode;
    }

    public void setFCode(String fCode) {
        this.fCode = fCode;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(50);
        sb.append("id - ").append(id)
                .append(" , attribute Name - ").append(attribute)
                .append(", error message - ").append(errorMsg)
                .append(" , Failure Code - ").append(fCode);
        return sb.toString();
    }
}
