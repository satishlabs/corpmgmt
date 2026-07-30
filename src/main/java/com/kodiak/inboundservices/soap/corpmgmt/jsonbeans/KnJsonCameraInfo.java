/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonCameraInfo.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Bandita Tamuli             May 10, 2021                11.2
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

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCameraInfo {

    @JsonProperty(value = "ipIdentifier")
    @Schema(description = "ipIdentifier")
    private String ipIdentifier;

    @JsonProperty(value = "cameraSerialId")
    @Schema(description =  "cameraSerialId")
    private String cameraSerialId;

    public String getIpIdentifier() {
        return ipIdentifier;
    }

    public void setIpIdentifier(String ipIdentifier) {
        this.ipIdentifier = ipIdentifier;
    }

    public String getCameraSerialId() {
        return cameraSerialId;
    }

    public void setCameraSerialId(String cameraSerialId) {
        this.cameraSerialId = cameraSerialId;
    }
}
