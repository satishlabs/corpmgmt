/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubscrCorpAdminFSList.java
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


import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubscrCorpAdminFSList {

    @JsonProperty(value = "subsFeatureInfo")
    @Schema(description = "List of Subs Featre info for update corp  admin FS")
    List<KnJsonSubscrCorpAdminFS> subsFeatureInfo;

    public List<KnJsonSubscrCorpAdminFS> getSubsFeatureInfo() {
        return subsFeatureInfo;
    }

    public void setSubsFeatureInfo(List<KnJsonSubscrCorpAdminFS> subsFeatureInfo) {
        this.subsFeatureInfo = subsFeatureInfo;
    }

    @Override
    public String toString() {
        return "KnSubscrCorpAdminFSList{" +
                "subsFeatureInfo=" + subsFeatureInfo +
                '}';
    }
}
