/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnGetMasterListRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      10/13/11      7.0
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

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetMasterListRequest", propOrder = {"corpId", "idList", "inContextId", "idType", "nextToken", "fetchSize", "filterType", "sortType"})
public class KnGetMasterListRequest {

    @XmlElement(name = "corpId", required = true, namespace = "")
    private String corpId;
    @XmlElement(name = "idList", required = false, namespace = "")
    private KnStringArray idList;
    @XmlElement(name = "inContextId", required = false, namespace = "")
    private String inContextId;
    @XmlElement(name = "idType", required = false, namespace = "")
    private String idType;
    @XmlElement(name = "nextToken", required = false, namespace = "")
    private String nextToken;
    @XmlElement(name = "fetchSize", required = false, namespace = "")
    private String fetchSize;
    @XmlElement(name = "filterType", required = false, namespace = "")
    private String filterType;
    @XmlElement(name = "sortType", required = false, namespace = "")
    private String sortType;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnStringArray getIdList() {
        return idList;
    }

    public void setIdList(KnStringArray idList) {
        this.idList = idList;
    }

    public String getInContextId() {
        return inContextId;
    }

    public void setInContextId(String inContextId) {
        this.inContextId = inContextId;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getNextToken() {
        return nextToken;
    }

    public void setNextToken(String nextToken) {
        this.nextToken = nextToken;
    }

    public String getFetchSize() {
        return fetchSize;
    }

    public void setFetchSize(String fetchSize) {
        this.fetchSize = fetchSize;
    }

    public String getFilterType() {
        return filterType;
    }

    public void setFilterType(String filterType) {
        this.filterType = filterType;
    }

    public String getSortType() {
        return sortType;
    }

    public void setSortType(String sortType) {
        this.sortType = sortType;
    }
}
