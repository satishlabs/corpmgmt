/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import java.io.Serializable;
import java.util.List;

public class KnIdDetailsRequest2 implements Serializable {
    private static final long serialVersionUID = 876543210987654322L;
    private String idKey;
    private String extId;
    private String idName;
    private String idType;
    private String isStandAlone;
    private String alias;
    private String status;
    private List<String> geoCode;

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

    public String getIsStandAlone() {
        return isStandAlone;
    }

    public void setIsStandAlone(String isStandAlone) {
        this.isStandAlone = isStandAlone;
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

    public List<String> getGeoCode() {
        return geoCode;
    }

    public void setGeoCode(List<String> geoCode) {
        this.geoCode = geoCode;
    }

    @Override
    public String toString() {
        return "KnIdDetailsRequest{" +
                "idKey='" + idKey + '\'' +
                ", extId='" + extId + '\'' +
                ", idName='" + idName + '\'' +
                ", idType='" + idType + '\'' +
                ", isStandAlone='" + isStandAlone + '\'' +
                ", alias='" + alias + '\'' +
                ", status='" + status + '\'' +
                ", geoCode='" + geoCode + '\'' +
                '}';
    }
}
