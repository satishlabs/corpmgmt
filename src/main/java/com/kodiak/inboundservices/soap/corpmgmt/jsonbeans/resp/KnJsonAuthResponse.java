/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonAuthResponse.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonCorpProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetailsList;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonAuthResponse extends KnStatusInfo {

    @JsonProperty(value = "idDetailsList")
    @Schema(description = "The id details information")
    private KnJsonIdDetailsList idDetailsList;
    @JsonProperty(value = "profileInfo", required = true)
    @Schema(description = "The profile information for the Corporation", required = true)
    private KnJsonCorpProfileInfo profileInfo;

    public KnJsonIdDetailsList getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnJsonIdDetailsList idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public KnJsonCorpProfileInfo getProfileInfo() {
        return profileInfo;
    }

    public void setProfileInfo(KnJsonCorpProfileInfo profileInfo) {
        this.profileInfo = profileInfo;
    }
}
