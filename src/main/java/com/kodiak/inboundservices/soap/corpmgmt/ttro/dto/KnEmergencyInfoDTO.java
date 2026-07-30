/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;


import com.kodiak.common.dto.IIdentifier;

public class KnEmergencyInfoDTO implements IIdentifier {

    private static final long serialVersionUID = 7526471155645676170L;

    private String destination;

    private Integer destType;

    private Integer destPriority;

    @Override
    public String getObjectId() {
        return destination;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public Integer getDestType() {
        return destType;
    }

    public void setDestType(Integer destType) {
        this.destType = destType;
    }

    public Integer getDestPriority() {
        return destPriority;
    }

    public void setDestPriority(Integer destPriority) {
        this.destPriority = destPriority;
    }

    @Override
    public String toString() {
        return "KnEmergencyInfoDTO{" +
                "destination='" + destination + '\'' +
                ", destType=" + destType +
                ", destPriority=" + destPriority +
                '}';
    }
}
