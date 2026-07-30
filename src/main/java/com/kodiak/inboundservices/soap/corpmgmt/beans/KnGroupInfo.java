/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnGroupInfo.java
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
@XmlType(name = "GroupInfo", propOrder = {"maxGroupMemberLimitFlag", "memberCount", "privilegeMembers"})
public class KnGroupInfo extends KnGroup {

    @XmlElement(name = "maxGroupMemberLimitFlag", required = false)
    private String maxGroupMemberLimitFlag;

    @XmlElement(name = "memberCount", required = false)
    private String memberCount;

    @XmlElement(name = "privilegeMembers", required = false)
    private KnContactList privilegeMembers;

    public String getMaxGroupMemberLimitFlag() {
        return maxGroupMemberLimitFlag;
    }

    public void setMaxGroupMemberLimitFlag(String maxGroupMemberLimitFlag) {
        this.maxGroupMemberLimitFlag = maxGroupMemberLimitFlag;
    }

    public String getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(String memberCount) {
        this.memberCount = memberCount;
    }

    public KnContactList getPrivilegeMembers() {
        return privilegeMembers;
    }

    public void setPrivilegeMembers(KnContactList privilegeMembers) {
        this.privilegeMembers = privilegeMembers;
    }

}
