/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnAuthenticateRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 21, 2011      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AuthenticateRequest", propOrder = {"idList", "inContextId", "idType", "extCorpId"})
public class KnAuthenticateRequest {

    @XmlElement(name = "idList", required = false, namespace ="")
    private KnStringArray idList;
    @XmlElement(name = "inContextId", required = false, namespace ="")
    private String inContextId;
    @XmlElement(name = "idType", required = false, namespace ="")
    private String idType; //1 - BAN, 2 - FAN
    @XmlElement(name = "extCorpId", required = false,namespace ="")
    private String extCorpId;


    public KnStringArray getIdList() {
        return idList;
    }

    public void setIdList(KnStringArray idList) {
        this.idList = idList;
    }

    public String getInContextId() {
        return inContextId;
    }

    public void setInContextId(String inContextId) {
        this.inContextId = inContextId;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public void setExtCorpId(String extCorpId) {
        this.extCorpId = extCorpId;
    }
}
