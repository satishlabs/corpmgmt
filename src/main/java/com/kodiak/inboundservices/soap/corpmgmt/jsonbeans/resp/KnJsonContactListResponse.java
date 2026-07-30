/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonContactListResponse.java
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
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonContactListResponse extends KnStatusInfo {

    @JsonProperty(value = "contactList", required = true)
    @Schema(description = "contactList", required = true)
    private KnJsonContactInfoList contactList;
//    @XmlElement(name = "nextToken")
//    private String nextToken;

    public KnJsonContactInfoList getContactList() {
        return contactList;
    }

    public void setContactList(KnJsonContactInfoList contactList) {
        this.contactList = contactList;
    }

//    public String getNextToken() {
//        return nextToken;
//    }
//
//    public void setNextToken(String nextToken) {
//        this.nextToken = nextToken;
//    }

    public String toString() {
        StringBuffer sb = new StringBuffer(50);
        sb.append("contactList - ").append(contactList);
//                .append(", nextToken - ").append(nextToken);
        return sb.toString();
    }

}
