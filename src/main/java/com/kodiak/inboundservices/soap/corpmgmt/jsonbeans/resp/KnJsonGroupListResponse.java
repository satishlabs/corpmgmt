/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonGroupListResponse.java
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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGroupInfoList;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupListResponse extends KnStatusInfo {

    @JsonProperty(value = "groupInfoList")
    @Schema(description = "groupInfoList")
    private KnJsonGroupInfoList groupInfoList;
    @JsonProperty(value = "count")
    @Schema(description = "The total number of groups in given corporation. Applicable only for paginated query response (i.e. if “nextToken” parameter is sent in the request)")
    private String count;

    public KnJsonGroupInfoList getGroupInfoList() {
        return groupInfoList;
    }

    public void setGroupInfoList(KnJsonGroupInfoList groupInfoList) {
        this.groupInfoList = groupInfoList;
    }

    public String getCount() {
        return count;
    }

    @Override
    public void setCount(String count) {
        this.count = count;
    }
}
