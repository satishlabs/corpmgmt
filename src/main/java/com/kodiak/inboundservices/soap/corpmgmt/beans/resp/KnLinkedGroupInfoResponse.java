/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnLinkedGroupInfoResponse.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date                Release
 * -------------------- ------------       ------------------------------------
 * Namita P Nair         April 9, 2015      8.0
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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GroupInfo", propOrder = {"groupMdn", "groupId", "groupName","groupType"})
public class KnLinkedGroupInfoResponse extends KnStatusInfo {

    @XmlElement(name = "groupMdn", required = false)
    String groupMdn;
    @XmlElement(name = "groupId", required = false)
    String groupId;
    @XmlElement(name = "groupName", required = false)
    String groupName;
    @XmlElement(name = "groupType", required = false)
    String groupType;

    public String getGroupMdn() {
        return groupMdn;
    }

    public void setGroupMdn(String groupMdn) {
        this.groupMdn = groupMdn;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupType() {
        return groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }
}
