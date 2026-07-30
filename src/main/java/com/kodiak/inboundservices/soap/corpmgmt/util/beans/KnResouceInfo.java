/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import java.util.List;

public class KnResouceInfo {
    private Integer resourceType;
    private Integer operationType;
    private String resourceId;
    private List<KnSubOperationInfo> subOperationList;

    public Integer getResourceType() {
        return resourceType;
    }

    public void setResourceType(Integer resourceType) {
        this.resourceType = resourceType;
    }

    public String getResourceId() { return resourceId; }

    public void setResourceId(String resourceId) { this.resourceId = resourceId; }

    public List<KnSubOperationInfo> getSubOperationList() {
        return subOperationList;
    }

    public void setSubOperationList(List<KnSubOperationInfo> subOperationList) {
        this.subOperationList = subOperationList;
    }

    public Integer getOperationType() { return operationType; }

    public void setOperationType(Integer operationType) { this.operationType = operationType; }

    @Override
    public String toString() {
        return "KnResouceInfo{" +
                "resourceType='" + resourceType + '\'' +
                ", resourceId=" + resourceId +
                ", subOperationList=" + subOperationList +
                '}';
    }
}
