/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnLinkedGroupInfoRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date            Release
 * -------------------- ------------    -------------------------------------
 * Namita P Nair        April 9, 2015   8.0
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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "LinkedGroupInfoRequest", propOrder = {"corpId", "inContextIdInfo", "eTag"})
public class KnLinkedGroupInfoRequest {

    //CorpId of the Corporate
    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    //Incontext Ids of the corporates
    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;

    //Incontext Ids of the corporates
    @XmlElement(name = "eTag", required = false, namespace = "")
    private String eTag;

    /**
     * Getter of the corporate Id
     * @return String
     */
    public String getCorpId() {
        return corpId;
    }

    /**
     * Setter of the corpId
     * @param corpId
     */
    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    /**
     * Getter of the InContextIds
     * @return KnInContextIdInfo
     */
    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    /**
     * Setter of the inContextInds
     * @param inContextIdInfo
     */
    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getETag() {
        return eTag;
    }

    public void setETag(String eTag) {
        this.eTag = eTag;
    }
}