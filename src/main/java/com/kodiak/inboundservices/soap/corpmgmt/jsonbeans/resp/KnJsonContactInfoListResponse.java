/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonContactInfoListResponse.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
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

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonContactInfoList;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonContactInfoListResponse extends KnStatusInfo {

    @JsonProperty(value = "contactInfoList")
    private KnJsonContactInfoList contactInfoList;
    @JsonProperty(value = "nextToken")
    private String nextToken;

    public KnJsonContactInfoList getContactInfoList() {
        return contactInfoList;
    }

    public void setContactInfoList(KnJsonContactInfoList contactInfoList) {
        this.contactInfoList = contactInfoList;
    }

    public String getNextToken() {
        return nextToken;
    }

    public void setNextToken(String nextToken) {
        this.nextToken = nextToken;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(100);
        sb.append("contactInfoList - ").append(contactInfoList)
                .append(", nextToken - ").append(nextToken);
        return sb.toString();
    }

}
