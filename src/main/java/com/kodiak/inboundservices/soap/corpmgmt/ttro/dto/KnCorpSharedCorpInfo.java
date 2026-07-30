/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.common.commdto.common.KnCorpGroupContactDTO;

public class KnCorpSharedCorpInfo {

    private Integer corpId;
    //Ext-CorpId for the corporate Profile which is referred by the CAT tool
    private String extCorpId;

    private int ownerCorpId;

    private KnCorpGroupContactDTO grpMemProps;

    private Long memFeaturesAllowed;

    private int corpGroupId;

    public Integer getCorpId() {
        return corpId;
    }

    public void setCorpId(Integer corpId) {
        this.corpId = corpId;
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public void setExtCorpId(String extCorpId) {
        this.extCorpId = extCorpId;
    }

    public KnCorpGroupContactDTO getGrpMemProps() {
        return grpMemProps;
    }

    public void setGrpMemProps(KnCorpGroupContactDTO grpMemProps) {
        this.grpMemProps = grpMemProps;
    }

    public Long getMemFeaturesAllowed() {
        return memFeaturesAllowed;
    }

    public void setMemFeaturesAllowed(Long memFeaturesAllowed) {
        this.memFeaturesAllowed = memFeaturesAllowed;
    }

    public int getOwnerCorpId() {
        return ownerCorpId;
    }

    public void setOwnerCorpId(int ownerCorpId) {
        this.ownerCorpId = ownerCorpId;
    }

    public int getCorpGroupId() {
        return corpGroupId;
    }

    public void setCorpGroupId(int corpGroupId) {
        this.corpGroupId = corpGroupId;
    }

    @Override
    public String toString() {
        return "KnCorpSharedCorpInfo{" +
                "corpId=" + corpId +
                ", extCorpId='" + extCorpId + '\'' +
                ", ownerCorpId=" + ownerCorpId +
                ", grpMemProps=" + grpMemProps +
                ", corpGroupId=" + corpGroupId +
                ", memFeaturesAllowed=" + memFeaturesAllowed +
                '}';
    }
}
