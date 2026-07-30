/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSubscriberFSDetailList;
import io.swagger.v3.oas.annotations.media.Schema;


/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGetSubscFSResponse.java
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

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGetSubscFSResponse extends KnStatusInfo {

    @JsonProperty(value = "subscrInfoList", required = true)
    @Schema(description = "Feature set of the subscribers", required = true)
    private KnJsonSubscriberFSDetailList subscrInfoList;

    public KnJsonSubscriberFSDetailList getSubscrInfoList() {
        return subscrInfoList;
    }

    public void setSubscrInfoList(KnJsonSubscriberFSDetailList subscrInfoList) {
        this.subscrInfoList = subscrInfoList;
    }

    @Override
    public String toString() {
        return "KnGetSubscFSResponse{" +
                "subscrInfoList=" + subscrInfoList +
                '}';
    }
}
