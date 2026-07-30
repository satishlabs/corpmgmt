/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import java.util.List;

public class KnSubOperationInfo {
    private int subOperationType;
    private List<String> entityList;

    public int getSubOperationType() {
        return subOperationType;
    }

    public void setSubOperationType(int subOperationType) {
        this.subOperationType = subOperationType;
    }

    public List<String> getEntityList() {
        return entityList;
    }

    public void setEntityList(List<String> entityList) {
        this.entityList = entityList;
    }

    @Override
    public String toString() {
        return "KnSubOperationInfo{" +
                "subOperationType=" + subOperationType +
                ", entityList=" + entityList +
                '}';
    }
}
