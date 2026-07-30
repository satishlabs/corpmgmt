/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

public class KnServiceGroupInfoDTO {

    private Integer serviceGrpId;
    private String serviceType;
    private String serviceVer;
    private Integer isDefault;
    private long lastUpdateTime;

    public Integer getServiceGrpId() {
        return serviceGrpId;
    }

    public void setServiceGrpId(Integer serviceGrpId) {
        this.serviceGrpId = serviceGrpId;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getServiceVer() {
        return serviceVer;
    }

    public void setServiceVer(String serviceVer) {
        this.serviceVer = serviceVer;
    }

    public Integer getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Integer isDefault) {
        this.isDefault = isDefault;
    }

    public long getLastUpdateTime() {
        return lastUpdateTime;
    }

    public void setLastUpdateTime(long lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }

    @Override
    public String toString() {
        return "KnServiceGroupInfoDTO{" +
                "serviceGrpId=" + serviceGrpId +
                ", serviceType='" + serviceType + '\'' +
                ", serviceVer='" + serviceVer + '\'' +
                ", isDefault=" + isDefault +
                ", lastUpdateTime=" + lastUpdateTime +
                '}';
    }

}
