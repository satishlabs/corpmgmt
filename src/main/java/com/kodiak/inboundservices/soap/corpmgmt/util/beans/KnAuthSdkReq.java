/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;


import java.util.List;

public class KnAuthSdkReq {

    private String userId;
    private String corpId;
    private String operationName;
    private List<KnResouceInfo> resouceList;
    private List<KnEntityAccessInfo> entityAccessInfoList;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<KnResouceInfo> getResouceList() {
        return resouceList;
    }

    public void setResouceList(List<KnResouceInfo> resouceList) {
        this.resouceList = resouceList;
    }

    public String getOperationName() {
        return operationName;
    }

    public void setOperationName(String operationName) {
        this.operationName = operationName;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }
    public List<KnEntityAccessInfo> getEntityAccessInfoList() {
        return entityAccessInfoList;
    }

    public void setEntityAccessInfoList(List<KnEntityAccessInfo> entityAccessInfoList) {
        this.entityAccessInfoList = entityAccessInfoList;
    }

    @Override
    public String toString() {
        return "KnAuthSdkReq{" +
                "userId='" + userId + '\'' +
                ", corpId='" + corpId + '\'' +
                ", operationName='" + operationName + '\'' +
                ", resouceList=" + resouceList +
                ", entityAccessInfoList=" + entityAccessInfoList +
                '}';
    }
}
