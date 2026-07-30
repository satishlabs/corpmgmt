/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Arrays;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonTargetMdnPermList.java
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

public class KnJsonTargetMdnPermList {

    @JsonProperty(value = "targetMdnPerms", required = true)
    @Schema(description = "Target MDNs with permissions", required = true)
    private KnJsonMdnPerm[] targetMdnPerms;

    public KnJsonMdnPerm[] getTargetMdnPerms() {
        return targetMdnPerms;
    }

    public void setTargetMdnPerms(KnJsonMdnPerm[] targetMdnPerms) {
        if (targetMdnPerms != null) {
            this.targetMdnPerms = Arrays.copyOf(targetMdnPerms, targetMdnPerms.length);
        }
    }
}
