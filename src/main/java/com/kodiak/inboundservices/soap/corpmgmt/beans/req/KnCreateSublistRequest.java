/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCreateSublistRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 20, 2011      7.0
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
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CreateSublistRequest", propOrder = {"corpId", "inContextIdInfo", "sublistName", "mdnList", "distribution","userProfileListType", "listDistribution"})
public class KnCreateSublistRequest {

    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "inContextIdInfo", required = false, namespace = "")
    private KnInContextIdInfo inContextIdInfo;
    @XmlElement(name = "sublistName", required = true, namespace = "")
    private String sublistName;
    @XmlElement(name = "mdnList", required = false, namespace = "")
    private KnStringArray mdnList;
    @XmlElement(name = "distribution", required = false, namespace = "")
    private String distribution;
    @XmlElement(name = "listType", required = false, namespace = "")
    private Integer userProfileListType;
    @XmlElement(name = "listDistribution", required = false, namespace = "")
    private Integer listDistribution;


    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getSublistName() {
        return sublistName;
    }

    public void setSublistName(String sublistName) {
        this.sublistName = sublistName;
    }

    public KnStringArray getMdnList() {
        return mdnList;
    }

    public void setMdnList(KnStringArray mdnList) {
        this.mdnList = mdnList;
    }

    public String getDistribution() {
        return distribution;
    }

    public void setDistribution(String distribution) {
        this.distribution = distribution;
    }

    public Integer getUserProfileListType() {
        return userProfileListType;
    }

    public void setUserProfileListType(Integer userProfileListType) {
        this.userProfileListType = userProfileListType;
    }

    public Integer getListDistribution() {
        return listDistribution;
    }

    public void setListDistribution(Integer listDistribution) {
        this.listDistribution = listDistribution;
    }
}
