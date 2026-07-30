/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubscrCorpAdminFS.java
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
import com.kodiak.common.resources.KnGDPRTemplate;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubscrCorpAdminFS {

    @JsonProperty(value = "subscriberMdn")
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’")
    private String mdn;
    @JsonProperty(value = "cAdminFS")
    @Schema(description = "Corporate Admin feature set for a subscriber")
    private KnJsonCorpAdminFS cAdminFS;

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public KnJsonCorpAdminFS getcAdminFS() {
        return cAdminFS;
    }

    public void setcAdminFS(KnJsonCorpAdminFS cAdminFS) {
        this.cAdminFS = cAdminFS;
    }

    @Override
    public String toString() {
        return "KnSubscrCorpAdminFS{" +
                "mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", cAdminFS=" + cAdminFS +
                '}';
    }
}

