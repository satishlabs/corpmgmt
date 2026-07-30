/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubscriberInfoListResponse.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubscriberInfoListResponse extends KnStatusInfo {
    @JsonProperty(value = "subsInfoList", required = true)
    @Schema(description = "Place holder for the Internal Subscribers", required = true)
    private KnJsonSubscriberInfoList subsInfoList;
    @JsonProperty(value = "extSubsList")
    @Schema(description = "Place holder for external subscriber")
    private KnJsonExtSubsList extSubsList;
    @JsonProperty(value = "idDetailsList")
    @Schema(description = "The id details list containing the Corporate hierarchy details")
    private KnJsonIdDetailsList idDetailsList;
    @JsonProperty(value = "inContextIdInfo")
    @Schema(description = "The inContextIdInfo details w.r.t. the idInContext")
    private KnJsonInContextIdInfo inContextIdInfo;
    @JsonProperty(value = "count")
    @Schema(description = "The total count of subscriber for specific filter type.Applicable only during filtering")
    private String count;

    public void setSubsInfoList(KnJsonSubscriberInfoList subsInfoList) {
        this.subsInfoList = subsInfoList;
    }

    public void setExtSubsList(KnJsonExtSubsList extSubsList) {
        this.extSubsList = extSubsList;
    }

    public void setIdDetailsList(KnJsonIdDetailsList idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public void setInContextIdInfo(KnJsonInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public void setCount(String count) {
        this.count = count;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(100);
        sb.append("subsInfoList - ").append(subsInfoList)
                .append(", idDetailsList - ").append(idDetailsList);
        return sb.toString();
    }
}
