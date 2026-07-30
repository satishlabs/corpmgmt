/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonInclude(JsonInclude.Include.ALWAYS)
public class KnJsonModifyIDDetailsRequest {

    @JsonProperty(value = "idKey",required = true)
    @Schema(description = "ID Key to be modified", requiredMode = Schema.RequiredMode.REQUIRED)
    private String idKey;


    @JsonProperty(value = "idName")
    @Schema(description = "Name associated with the ID")
    private String idName;

    @JsonProperty(value = "alias", required = true)
    @Schema(description = "Alias for the ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String alias;

    @JsonProperty(value = "addedChildRelation")
    @Schema(description = "List of added child relations")
    private KnAddChildRelationRequest addedChildRelation;

    @JsonProperty(value = "removedChildRelation")
    @Schema(description = "List of removed child relations")
    private List<String> removedChildRelation;

    @JsonProperty(value = "removedGeoCode")
    @Schema(description = "List of removed geo codes")
    private List<String> removedGeoCode;

    @JsonProperty(value = "addedGeoCode")
    @Schema(description = "List of added geo codes")
    private List<String> addedGeoCode;

    public KnJsonModifyIDDetailsRequest() {
    }


    public KnJsonModifyIDDetailsRequest(String idKey, String idName, String alias,
                                        List<String> removedChildRelation, List<String> removedGeoCode,
                                        List<String> addedGeoCode, KnAddChildRelationRequest addedChildRelation) {
        this.idKey = idKey;
        this.idName = idName;
        this.alias = alias;
        this.removedChildRelation = removedChildRelation;
        this.removedGeoCode = removedGeoCode;
        this.addedGeoCode = addedGeoCode;
        this.addedChildRelation = addedChildRelation;
    }

    public String getIdKey() {
        return idKey;
    }

    public void setIdKey(String idKey) {
        this.idKey = idKey;
    }

    public String getIdName() {
        return idName;
    }

    public void setIdName(String idName) {
        this.idName = idName;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public List<String> getRemovedChildRelation() {
        return removedChildRelation;
    }

    public void setRemovedChildRelation(List<String> removedChildRelation) {
        this.removedChildRelation = removedChildRelation;
    }

    public List<String> getRemovedGeoCode() {
        return removedGeoCode;
    }

    public void setRemovedGeoCode(List<String> removedGeoCode) {
        this.removedGeoCode = removedGeoCode;
    }

    public List<String> getAddedGeoCode() {
        return addedGeoCode;
    }

    public void setAddedGeoCode(List<String> addedGeoCode) {
        this.addedGeoCode = addedGeoCode;
    }

    public KnAddChildRelationRequest getAddedChildRelation() {
        return addedChildRelation;
    }

    public void setAddedChildRelation(KnAddChildRelationRequest addedChildRelation) {
        this.addedChildRelation = addedChildRelation;
    }

    @Override
    public String toString() {
        return "KnJsonModifyIDDetailsRequest{" +
                "idKey='" + idKey + '\'' +
                ", name='" + idName + '\'' +
                ", alias='" + alias + '\'' +
                ", removedChildRelation=" + removedChildRelation +
                ", removedGeoCode=" + removedGeoCode +
                ", addedGeoCode=" + addedGeoCode +
                ", addedChildRelation=" + addedChildRelation +
                '}';
    }
}
