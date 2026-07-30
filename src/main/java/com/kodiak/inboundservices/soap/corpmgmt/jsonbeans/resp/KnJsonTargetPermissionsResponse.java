/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTargetMdnPermList;
import io.swagger.v3.oas.annotations.media.Schema;


/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonTargetPermissionsResponse.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Dec 07, 2017                9.0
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

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonTargetPermissionsResponse extends KnStatusInfo {

    @JsonProperty(value = "targetMdnPermList")
    @Schema(description = "Target MDN list with permissions")
    private KnJsonTargetMdnPermList targetMdnPermList;

    public KnJsonTargetMdnPermList getTargetMdnPermList() {
        return targetMdnPermList;
    }

    public void setTargetMdnPermList(KnJsonTargetMdnPermList targetMdnPermList) {
        this.targetMdnPermList = targetMdnPermList;
    }

    @Override
    public String toString() {
        return "KnJsonTargetPermissionsResponse{" +
                "targetMdnPermList=" + targetMdnPermList +
                '}';
    }
}
