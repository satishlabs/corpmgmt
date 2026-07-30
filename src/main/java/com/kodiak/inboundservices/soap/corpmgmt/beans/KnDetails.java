/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnDetails.java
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

import java.util.Arrays;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Details", propOrder = {"detail"})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonAutoDetect
public class KnDetails {

    @XmlElement(name = "detail", required = false)
    @JsonProperty(value ="detail")
    private KnFailure[] detail;

    public KnFailure[] getDetail() {
        return detail;
    }

    public void setDetail(KnFailure[] detail) {
        if (detail != null) {
            this.detail = Arrays.copyOf(detail, detail.length);
        }
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(25);
        List tmpList = null;
        if (detail != null) {
        	tmpList = Arrays.asList(detail);
        }
        sb.append("KnFailure - ").append(tmpList);
        return sb.toString();
    }

}
