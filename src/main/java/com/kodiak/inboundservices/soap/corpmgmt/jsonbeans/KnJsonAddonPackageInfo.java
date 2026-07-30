/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Arrays;

/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonAddonPackageInfo.java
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

public class KnJsonAddonPackageInfo {
    @JsonProperty(value = "value", required = false)
    private String[] type;

    public String[] getType() {
        return type;
    }

    public void setType(String[] types) {
        if (types != null) {
            this.type = Arrays.copyOf(types, types.length);
        }
    }

    public String toString() {
        StringBuffer strBuffer = new StringBuffer();
        strBuffer.append("");
        if (type != null) {
            for (String str : type) {
                strBuffer.append(str);
            }
        }
        return strBuffer.toString();
    }
}
