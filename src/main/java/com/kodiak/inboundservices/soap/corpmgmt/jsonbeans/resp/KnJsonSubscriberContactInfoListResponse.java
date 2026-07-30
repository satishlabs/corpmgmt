/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubscriberContactInfoListResponse.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSublistList;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubscriberContactInfoListResponse extends KnJsonContactInfoListResponse {

    @JsonProperty(value = "sublistList")
    @Schema(description = "sublistList")
    private KnJsonSublistList sublistList;
    @JsonProperty(value = "totalContacts", required = true)
    @Schema(description = "The total contacts count of the Subscriber", required = true)
    private String totalContacts;
    @JsonProperty(value = "maxContactsLimitFlag")
    @Schema(description = "Format: Numeric; \n" +
            "-1 – less than max limit\n" +
            "0 – equal to max limit\n" +
            "1 – greater than max limit\n")
    private String maxContactsLimitFlag;
    @JsonProperty(value = "totalGroups")
    @Schema(description = "The total groups count of the Subscriber", required = false)
    private String totalGroups;
    @JsonProperty(value = "totalUpms")
    @Schema(description = "The total upms count of the Subscriber", required = false)
    private String totalUpms;

    public KnJsonSublistList getSublistList() {
        return sublistList;
    }

    public void setSublistList(KnJsonSublistList sublistList) {
        this.sublistList = sublistList;
    }

    public String getTotalContacts() {
        return totalContacts;
    }

    public void setTotalContacts(String totalContacts) {
        this.totalContacts = totalContacts;
    }

    public String getMaxContactsLimitFlag() {
        return maxContactsLimitFlag;
    }

    public void setMaxContactsLimitFlag(String maxContactsLimitFlag) {
        this.maxContactsLimitFlag = maxContactsLimitFlag;
    }

    public String getTotalGroups() {
        return totalGroups;
    }

    public void setTotalGroups(String totalGroups) {
        this.totalGroups = totalGroups;
    }

    public String getTotalUpms() {
        return totalUpms;
    }

    public void setTotalUpms(String totalUpms) {
        this.totalUpms = totalUpms;
    }
}
