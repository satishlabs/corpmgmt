/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonListOfMdns.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Jan 19, 2017                9.0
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

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.common.resources.KnGDPRTemplate;

import java.util.Arrays;

public class KnJsonListOfMdns {
    @JsonProperty(value = "mdnList", required = false)
    private String[] mdns;

    public String[] getMdns() {
        return mdns;
    }

    public void setMdns(String[] mdns) {
        if (mdns != null) {
            this.mdns = Arrays.copyOf(mdns, mdns.length);
        }
    }

    public String toString() {
        StringBuilder strBuffer = new StringBuilder();
        strBuffer.append("");
        if(mdns != null){
            for (String str : mdns) {
                strBuffer.append(KnGDPRTemplate.mdn(str));
            }
        }
        return strBuffer.toString();
    }
}
