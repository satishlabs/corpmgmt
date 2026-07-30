/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSubscriberFSDetailList;

/**
 * Created by asanjiv on 10/7/16.
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetSubscFSResponse", propOrder = {"subscrInfoList"})
public class KnGetSubscFSResponse extends KnStatusInfo {

    @XmlElement(name = "subscrInfoList", required = true)
    private KnSubscriberFSDetailList subscrInfoList;

    public KnSubscriberFSDetailList getSubscrInfoList() {
        return subscrInfoList;
    }

    public void setSubscrInfoList(KnSubscriberFSDetailList subscrInfoList) {
        this.subscrInfoList = subscrInfoList;
    }

    @Override
    public String toString() {
        return "KnGetSubscFSResponse{" +
                "subscrInfoList=" + subscrInfoList +
                '}';
    }
}
