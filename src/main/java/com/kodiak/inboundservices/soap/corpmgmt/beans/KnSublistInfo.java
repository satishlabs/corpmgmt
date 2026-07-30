/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnSublistInfo.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 4, 2011      7.0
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
@XmlType(name = "Sublist", propOrder = {"sublistId", "sublistName", "sublistType", "memberCount", "userProfileListType", "listDistribution"})
public class KnSublistInfo {

    @XmlElement(name = "sublistId", required = false)
    private String sublistId;
    @XmlElement(name = "sublistName", required = false)
    private String sublistName;
    @XmlElement(name = "sublistType", required = false)
    private String sublistType;
    @XmlElement(name = "memberCount", required = false)
    private String memberCount;

    @XmlElement(name = "listType", required = false)
    private Integer userProfileListType;

    @XmlElement(name = "listDistribution", required = false)
    private Integer listDistribution;


    public String getSublistId() {
        return sublistId;
    }

    public void setSublistId(String sublistId) {
        this.sublistId = sublistId;
    }

    public String getSublistName() {
        return sublistName;
    }

    public void setSublistName(String sublistName) {
        this.sublistName = sublistName;
    }

    public String getSublistType() {
        return sublistType;
    }

    public void setSublistType(String sublistType) {
        this.sublistType = sublistType;
    }

    public String getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(String memberCount) {
        this.memberCount = memberCount;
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
