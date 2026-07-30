/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.common.dto.IIdentifier;

public class KnEmergencyAttributesDTO implements IIdentifier {

    private static final long serialVersionUID = 7526471155645676179L;

    private Integer emergInitPerm;

    private Integer emergCancelPerm;

    private Integer emergCallType;

    private Integer emergOrigBitSet;

    private Integer emergDestType;

    public Integer getEmergInitPerm() {
        return emergInitPerm;
    }

    public void setEmergInitPerm(Integer emergInitPerm) {
        this.emergInitPerm = emergInitPerm;
    }

    public Integer getEmergCancelPerm() {
        return emergCancelPerm;
    }

    public void setEmergCancelPerm(Integer emergCancelPerm) {
        this.emergCancelPerm = emergCancelPerm;
    }

    public Integer getEmergCallType() {
        return emergCallType;
    }

    public void setEmergCallType(Integer emergCallType) {
        this.emergCallType = emergCallType;
    }

    public Integer getEmergOrigBitSet() {
        return emergOrigBitSet;
    }

    public void setEmergOrigBitSet(Integer emergOrigBitSet) {
        this.emergOrigBitSet = emergOrigBitSet;
    }

    public Integer getEmergDestType() {
        return emergDestType;
    }

    public void setEmergDestType(Integer emergDestType) {
        this.emergDestType = emergDestType;
    }

    @Override
    public String getObjectId() {
        return null;
    }

    @Override
    public String toString() {
        return "KnEmergencyAttributesDTO{" +
                "emergInitPerm=" + emergInitPerm +
                ", emergCancelPerm=" + emergCancelPerm +
                ", emergCallType=" + emergCallType +
                ", emergOrigBitSet=" + emergOrigBitSet +
                ", emergDestType=" + emergDestType +
                '}';
    }
}
