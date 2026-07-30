/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;


public class KnSubsDestEmergencyAttributesDTO extends KnSubsEmergencyAttributesDTO{

    private Integer emergDestTypeMgmt;

    private Integer emergDestPriority;

    private String emergDest;

    private String emergDesType;

    public Integer getEmergDestTypeMgmt() {
        return emergDestTypeMgmt;
    }

    public void setEmergDestTypeMgmt(Integer emergDestTypeMgmt) {
        this.emergDestTypeMgmt = emergDestTypeMgmt;
    }

    public Integer getEmergDestPriority() {
        return emergDestPriority;
    }

    public void setEmergDestPriority(Integer emergDestPriority) {
        this.emergDestPriority = emergDestPriority;
    }

    public String getEmergDest() {
        return emergDest;
    }

    public void setEmergDest(String emergDest) {
        this.emergDest = emergDest;
    }

    public String getEmergDesType() {
        return emergDesType;
    }

    public void setEmergDesType(String emergDesType) {
        this.emergDesType = emergDesType;
    }

    @Override
    public String toString() {
        return "KnSubsDestEmergencyAttributesDTO{" +
                "emergDestTypeMgmt=" + emergDestTypeMgmt +
                ", emergDestPriority=" + emergDestPriority +
                ", emergDest='" + emergDest + '\'' +
                super.toString()+
                '}';
    }
}
