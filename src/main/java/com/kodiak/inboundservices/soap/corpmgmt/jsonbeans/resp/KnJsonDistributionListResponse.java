/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonDistributionListResponse.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonDistributedContactList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGroupInfoList;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonDistributionListResponse extends KnStatusInfo {

    @JsonProperty(value = "contactList")
    @Schema(description = "contactList")
    private KnJsonDistributedContactList contactList;
    @JsonProperty(value = "groupList")
    @Schema(description = "groupList")
    private KnJsonGroupInfoList groupList;

    public KnJsonDistributedContactList getContactList() {
        return contactList;
    }

    public void setContactList(KnJsonDistributedContactList contactList) {
        this.contactList = contactList;
    }

    public KnJsonGroupInfoList getGroupList() {
        return groupList;
    }

    public void setGroupList(KnJsonGroupInfoList groupList) {
        this.groupList = groupList;
    }
}
