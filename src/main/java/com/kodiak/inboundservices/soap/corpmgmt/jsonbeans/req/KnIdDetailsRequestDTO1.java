/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import java.io.Serializable;
import java.util.List;

public class KnIdDetailsRequestDTO1 implements Serializable {
    private static final long serialVersionUID = 1234567890123456790L;
    private String idKey;
    private String extId;
    private String idName;
    private String idType;
    private String alias;
    private String status;
    private List<String> geoCode;
    private KnIdDetailsListRequest2 idDetailsList;

    public String getIdKey() {
        return idKey;
    }

    public void setIdKey(String idKey) {
        this.idKey = idKey;
    }

    public String getExtId() {
        return extId;
    }

    public void setExtId(String extId) {
        this.extId = extId;
    }

    public String getIdName() {
        return idName;
    }

    public void setIdName(String idName) {
        this.idName = idName;
    }

    public String getIdType() {
        return idType;
    }

    public void setIdType(String idType) {
        this.idType = idType;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public KnIdDetailsListRequest2 getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnIdDetailsListRequest2 idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public List<String> getGeoCode() {
        return geoCode;
    }

    public void setGeoCode(List<String> geoCode) {
        this.geoCode = geoCode;
    }

    @Override
    public String toString() {
        return "KndDetailsRequestDTO{" +
                "idKey='" + idKey + '\'' +
                ", extId='" + extId + '\'' +
                ", idName='" + idName + '\'' +
                ", idType='" + idType + '\'' +
                ", alias='" + alias + '\'' +
                ", status='" + status + '\'' +
                ", geoCode=" + geoCode +
                ", idDetailsList=" + idDetailsList +
                '}';
    }
}
