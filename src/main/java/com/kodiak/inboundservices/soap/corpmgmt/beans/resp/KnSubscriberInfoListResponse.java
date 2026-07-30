/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnSubscriberInfoListResponse.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 27, 2011      7.0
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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnExtSubsList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSubscriberInfoList;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubsInfoListResponse", propOrder = {"subsInfoList", "extSubsList", "idDetailsList", "inContextIdInfo", "count"})
public class KnSubscriberInfoListResponse extends KnStatusInfo {

    @XmlElement(name = "subsInfoList", required = false)
    private KnSubscriberInfoList subsInfoList;
    @XmlElement(name = "extSubsList", required = false)
    private KnExtSubsList extSubsList;
    @XmlElement(name = "idDetailsList", required = false)
    private KnIdDetailsList idDetailsList;
    @XmlElement(name = "inContextIdInfo", required = false)
    private KnInContextIdInfo inContextIdInfo;
    //    @XmlElement(name = "nextToken")
//    private String nextToken; - deprecated
    @XmlElement(name = "count")
    private String count;

    public KnSubscriberInfoList getSubsInfoList() {
        return subsInfoList;
    }

    public void setSubsInfoList(KnSubscriberInfoList subsInfoList) {
        this.subsInfoList = subsInfoList;
    }

    public KnExtSubsList getExtSubsList() {
        return extSubsList;
    }

    public void setExtSubsList(KnExtSubsList extSubsList) {
        this.extSubsList = extSubsList;
    }

    public KnIdDetailsList getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnIdDetailsList idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public String getCount() {
        return count;
    }

    public void setCount(String count) {
        this.count = count;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(100);
        sb.append("subsInfoList - ").append(subsInfoList)
                .append(", idDetailsList - ").append(idDetailsList);
        return sb.toString();
    }
}
