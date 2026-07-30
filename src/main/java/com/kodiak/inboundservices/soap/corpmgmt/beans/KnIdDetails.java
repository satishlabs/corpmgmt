/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnIdDetails.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      10/12/11      7.0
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

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "IdDetails", propOrder = {"idKey", "extId", "idName", "idType", "idDetailsList", "isStandAlone"})
public class KnIdDetails {

    @XmlElement(name = "idKey", required = false)
    private String idKey;
    @XmlElement(name = "extId", required = false)
    private String extId;
    @XmlElement(name = "idName", required = false)
    private String idName;
    @XmlElement(name = "idType", required = false)
    private String idType;
    @XmlElement(name = "idDetailsList", required = false)
    private KnIdDetailsList idDetailsList;
    @XmlElement(name = "isStandAlone", required = false)
    private String isStandAlone;

    public String getIdKey() {
        return idKey;
    }

    public void setIdKey(String idKey) {
        this.idKey = idKey;
    }

    public String getExtId() {
        return extId;
    }

    public void setExtId(String extId) {
        this.extId = extId;
    }

    public String getIdName() {
        return idName;
    }

    public void setIdName(String idName) {
        this.idName = idName;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public KnIdDetailsList getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnIdDetailsList idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public String getStandAlone() {
        return isStandAlone;
    }

    public void setStandAlone(String standAlone) {
        isStandAlone = standAlone;
    }
}
