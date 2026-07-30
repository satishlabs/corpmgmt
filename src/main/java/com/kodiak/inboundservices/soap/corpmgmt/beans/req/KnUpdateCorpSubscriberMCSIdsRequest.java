/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnMcsIds;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnUpdateCorpSubscriberMCSIdsRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Saurabh Kumar      May 28, 2019      9.1.1
 * <p/>
 * <p/>
 * 9th Floor, MFar Manyata Tech Park
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UpdateCorpSubscriberMCSIdsRequest", propOrder = {"mcsIds"})
public class KnUpdateCorpSubscriberMCSIdsRequest extends KnCorpSubscriberRequest {

    @XmlElement(name = "mcsIds", required = true, namespace = "")
    private KnMcsIds mcsIds;

    public KnMcsIds getMcsIds() {
        return mcsIds;
    }

    public void setMcsIds(KnMcsIds mcsIds) {
        this.mcsIds = mcsIds;
    }
}
