/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

public class KnCorpServiceInfoDTO {

    private Integer corpId;
    private String serviceType;
    private Integer serviceGrpId;
    private long lastUpdateTime;

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public long getLastUpdateTime() {
        return lastUpdateTime;
    }

    public void setLastUpdateTime(long lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }

    public Integer getCorpId() {
        return corpId;
    }

    public void setCorpId(Integer corpId) {
        this.corpId = corpId;
    }

    public Integer getServiceGrpId() {
        return serviceGrpId;
    }

    public void setServiceGrpId(Integer serviceGrpId) {
        this.serviceGrpId = serviceGrpId;
    }

    @Override
    public String toString() {
        return "KnCorpServiceInfoDTO{" +
                "corpId='" + corpId + '\'' +
                ", serviceType='" + serviceType + '\'' +
                ", serviceGrpId='" + serviceGrpId + '\'' +
                ", lastUpdateTime=" + lastUpdateTime +
                '}';
    }

}
