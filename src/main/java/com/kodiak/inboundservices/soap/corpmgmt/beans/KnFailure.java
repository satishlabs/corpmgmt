/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  Failure.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Dec 28, 2010      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Failure", propOrder = {"attribute", "value", "fcode", "msg"})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonAutoDetect
public class KnFailure {

    @XmlElement(name = "attribute", required = false)
    @JsonProperty(value ="attribute")
    private String attribute;
    @XmlElement(name = "value", required = false)
    @JsonProperty(value ="value")
    private String value;
    @XmlElement(name = "fcode", required = false)
    @JsonProperty(value ="fcode")
    private String fcode;
    @XmlElement(name = "msg", required = false)
    @JsonProperty(value ="msg")

    private String msg;

    public String getAttribute() {
        return attribute;
    }

    public void setAttribute(String attribute) {
        this.attribute = attribute;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getFcode() {
        return fcode;
    }

    public void setFcode(String fcode) {
        this.fcode = fcode;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(100);
        sb.append("attribute - ").append(attribute)
                .append(" , msg - ").append(msg)
                .append(" , fcode - ").append(fcode)
                .append(" , value - ").append(value);
        return sb.toString();
    }
}
