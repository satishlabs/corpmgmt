/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubscriberFSDetailList.java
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
public class KnJsonSubscriberFSDetailList {

    @JsonProperty(value = "subsFeatureInfo")
    @Schema(description = "List of subs feature")
    private List<KnJsonSubscriberFSDetails> subsFeatureInfo;

    public List<KnJsonSubscriberFSDetails> getSubsFeatureInfo() {
        return subsFeatureInfo;
    }

    public void setSubsFeatureInfo(List<KnJsonSubscriberFSDetails> subsFeatureInfo) {
        this.subsFeatureInfo = subsFeatureInfo;
    }

    @Override
    public String toString() {
        return "KnSubscriberFSDetailList{" +
                "subsFeatureInfo=" + subsFeatureInfo +
                '}';
    }
}
