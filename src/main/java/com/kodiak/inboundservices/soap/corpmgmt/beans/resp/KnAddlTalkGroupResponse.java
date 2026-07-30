/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAddlTalkGroupList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * ************************************************************************
 * <p>
 * File name:  KnAddlTalkGroupResponse.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             April 26, 2018                9.0
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AddlTalkGroupResponse", propOrder = {"addlTGList"})
public class KnAddlTalkGroupResponse extends KnStatusInfo {

    @XmlElement(name = "addlTGList", required = false)
    private KnAddlTalkGroupList addlTGList;

    public KnAddlTalkGroupList getAddlTGList() {
        return addlTGList;
    }

    public void setAddlTGList(KnAddlTalkGroupList addlTGList) {
        this.addlTGList = addlTGList;
    }
}
