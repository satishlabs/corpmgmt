/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import java.util.List;

public class KnAuthSdkResp {
    private String code;
    private String message;
    private List<KnResouceInfo> resouceInfoList;
    private List<KnEntityRespObj> entityRespObjList;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<KnResouceInfo> getResouceInfoList() {
        return resouceInfoList;
    }

    public void setResouceInfoList(List<KnResouceInfo> resouceInfoList) {
        this.resouceInfoList = resouceInfoList;
    }

    public List<KnEntityRespObj> getEntityRespObjList() {
        return entityRespObjList;
    }

    public void setEntityRespObjList(List<KnEntityRespObj> entityRespObjList) {
        this.entityRespObjList = entityRespObjList;
    }

}
