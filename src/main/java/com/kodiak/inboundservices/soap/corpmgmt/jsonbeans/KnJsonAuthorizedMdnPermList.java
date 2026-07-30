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
 * File name:  KnJsonAuthorizedMdnPermList.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Feb 23, 2018                9.0+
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

public class KnJsonAuthorizedMdnPermList {
    @JsonProperty(value = "authMdnPerms", required = true)
    @Schema(description = "Authorized MDNs with permissions", required = true)
    private KnJsonMdnPerm[] authMdnPerms;

    public KnJsonMdnPerm[] getAuthMdnPerms() {
        return authMdnPerms;
    }

    public void setAuthMdnPerms(KnJsonMdnPerm[] authMdnPerms) {
        if (authMdnPerms != null) {
            this.authMdnPerms = Arrays.copyOf(authMdnPerms, authMdnPerms.length);
        }
    }
}
