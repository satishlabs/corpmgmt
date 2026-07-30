/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonContactInfo.java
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
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonContactInfo extends KnJsonContact {

    @JsonProperty(value = "maxContactsLimitFlag")
    @Schema(description = "Format: Numeric; \n" +
            "-1: below max limit\n" +
            "0: equal to max limit\n" +
            "1: more than max limit\n")
    private String maxContactsLimitFlag;
    @JsonProperty(value = "contactCount")
    @Schema(description = "Format: Numeric; \n" +
            "The current contact count of the mdn")
    private String contactCount;
//    @XmlElement(name = "activationCode")
//    private String activationCode;
    @JsonProperty(value = "commonContact")
    @Schema(description = "Format: Numeric; \n" +
            "1, where 1 - Yes")
    private Integer commonContact;

    public String getMaxContactsLimitFlag() {
        return maxContactsLimitFlag;
    }

    public void setMaxContactsLimitFlag(String maxContactsLimitFlag) {
        this.maxContactsLimitFlag = maxContactsLimitFlag;
    }

    public String getContactCount() {
        return contactCount;
    }

    public void setContactCount(String contactCount) {
        this.contactCount = contactCount;
    }

    public Integer getCommonContact() {
        return commonContact;
    }

    public void setCommonContact(Integer commonContact) {
        this.commonContact = commonContact;
    }
}
