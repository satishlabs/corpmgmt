/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMcsIds;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnJsonUpdateCorpSubscriberMCSIdsRequest.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Saurabh Kumar      May 28, 2019      9.1.1
 * <p/>
 * <p/>
 * 9th Floor, MFar Manyata Tech Park
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

public class KnJsonUpdateCorpSubscriberMCSIdsRequest extends KnJsonCorpSubscriberRequest {

    @JsonProperty(value = "mcsIds", required = true)
    @Schema(description = "The Subscriber Property of the MDNs", required = true)
    private final KnJsonMcsIds mcsIds;

    public KnJsonUpdateCorpSubscriberMCSIdsRequest() {
        // Default constructor for deserialization
        this.mcsIds = null;
    }

    @JsonCreator
    public KnJsonUpdateCorpSubscriberMCSIdsRequest(
        @JsonProperty(value = "mcsIds", required = true) KnJsonMcsIds mcsIds) {
        this.mcsIds = mcsIds;
    }

    public KnJsonMcsIds getMcsIds() {
        return mcsIds;
    }

}
