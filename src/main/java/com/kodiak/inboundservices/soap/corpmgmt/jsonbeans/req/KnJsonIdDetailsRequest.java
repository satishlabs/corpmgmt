/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonIdDetailsRequest {
    @JsonProperty(value = "idKey", required = true)
    @Schema(description = "ID Key", required = true)
    private String idKey;

    @JsonProperty(value = "extId", required = true)
    @Schema(description = "External ID", required = true)
    private String extId;

    @JsonProperty(value = "idName")
    @Schema(description = "ID Name")
    private String idName;

    @JsonProperty(value = "idType", required = true)
    @Schema(description = "ID Type", required = true)
    private String idType;

    @JsonProperty(value = "alias")
    @Schema(description = "Alias")
    private String alias;

    @JsonProperty(value = "status")
    @Schema(description = "Status")
    private String status;

    @JsonProperty(value = "geoCode", required = true)
    @Schema(description = "List of Geo Codes", required = true)
    private List<String> geoCode;

    @JsonProperty(value = "idDetailsList")
    @Schema(description = "Nested ID Details List")
    private KnJsonIdDetailsListRequest idDetailsList;

    @JsonProperty(value ="admins")
    private List<KnJsonAdminDTO> admins;

    @JsonProperty(value = "addedGeoCode")
    @Schema(description = "List of Geo Codes to be added")
    private List<String> addedGeoCode;

    @JsonProperty(value = "removedGeoCode")
    @Schema(description = "List of Geo Codes to be removed")
    private List<String> removedGeoCode;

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

    public KnJsonIdDetailsListRequest getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnJsonIdDetailsListRequest idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public List<String> getGeoCode() {
        return geoCode;
    }

    public void setGeoCode(List<String> geoCode) {
        this.geoCode = geoCode;
    }

    public List<KnJsonAdminDTO> getAdmins() {
        return admins;
    }

    public void setAdmins(List<KnJsonAdminDTO> admins) {
        this.admins = admins;
    }

    public List<String> getAddedGeoCode() {
        return addedGeoCode;
    }

    public void setAddedGeoCode(List<String> addedGeoCode) {
        this.addedGeoCode = addedGeoCode;
    }

    public List<String> getRemovedGeoCode() {
        return removedGeoCode;
    }

    public void setRemovedGeoCode(List<String> removedGeoCode) {
        this.removedGeoCode = removedGeoCode;
    }

    @Override
    public String toString() {
        return "KnJsonIdDetailsRequest1{" +
                "idKey='" + idKey + '\'' +
                ", extId='" + extId + '\'' +
                ", idName='" + idName + '\'' +
                ", idType='" + idType + '\'' +
                ", alias='" + alias + '\'' +
                ", status='" + status + '\'' +
                ", geoCode=" + geoCode + '\'' +
                ", admins=" + admins + '\'' +
                ", idDetailsList=" + idDetailsList +
                ", addedGeoCodes=" + addedGeoCode +
                ", removedGeoCodes=" + removedGeoCode +
                '}';
    }
}