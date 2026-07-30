/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnSublistDetailsResponse.java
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
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnContactInfoList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSublistInfo;

import java.util.List;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SublistDetailsResponse", propOrder = {"sublistInfo", "memberList", "assignedSubsList"})
public class KnSublistDetailsResponse extends KnStatusInfo {

    @XmlElement(name = "sublist", required = true)
    private KnSublistInfo sublistInfo;
    @XmlElement(name = "memberList", required = false)
    private KnContactInfoList memberList;
    @XmlElement(name = "assignedSubsList", required = false)
    private List<String> assignedSubsList;
    public KnSublistInfo getSublistInfo() {
        return sublistInfo;
    }

    public void setSublistInfo(KnSublistInfo sublistInfo) {
        this.sublistInfo = sublistInfo;
    }

    public KnContactInfoList getMemberList() {
        return memberList;
    }

    public void setMemberList(KnContactInfoList memberList) {
        this.memberList = memberList;
    }

    public List<String> getAssignedSubsList() {
        return assignedSubsList;
    }

    @Override
    public void setAssignedSubsList(List<String> assignedSubsList) {
        this.assignedSubsList = assignedSubsList;
    }
}
