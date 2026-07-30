/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonIdDetails.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonIdDetails {

    @JsonProperty(value ="idKey")
    @Schema(description = "The key of the id")
    private String idKey;
    @JsonProperty(value ="extId")
    @Schema(description = "The external id w.r.t. the idKey")
    private String extId;
    @JsonProperty(value ="idName")
    @Schema(description = "The name of the id")
    private String idName;
    @JsonProperty(value ="idType")
    @Schema(description = "The type of the id. E.g. Presently\n" +
            "1 – BAN\n" +
            "2 – FAN\n")
    private String idType;
    @JsonProperty(value ="idDetailsList")
    @Schema(description = "idDetailsList of child id if any exists")
    private KnJsonIdDetailsList idDetailsList;
    @JsonProperty(value ="isStandAlone")
    @Schema(description = "Format: Boolean\n" +
            "Indicates if the id is Standalone")
    private String standAlone;
    @JsonProperty(value ="geoCode")
    @Schema(description = "Geocode of the id")
    private List<String> geoCode;
    @JsonProperty(value ="segmentIndicator")
    @Schema(description = "0-Disabled\n" +
            "1-Enabled")
    private String segmentIndicator;
    @JsonProperty(value ="alias")
    private String alias;
    @JsonProperty(value ="status")
    private String status;
    @JsonProperty(value ="admins")
    private List<KnJsonAdminDTO> admins;
    @JsonProperty(value ="parentIdName")
    @Schema(description = "The name of the parent node. Populated only for subtree requests (when idKey is specified). Null for the root node of the full hierarchy.")
    private String parentIdName;

    public String getIdKey() {
        return idKey;
    }

    public void setIdKey(String idKey) {
        this.idKey = idKey;
    }

    public String getExtId() {
        return extId;
    }

    public String getSegmentIndicator() { return segmentIndicator; }

    public void setSegmentIndicator(String segmentIndicator) { this.segmentIndicator = segmentIndicator; }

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

    public KnJsonIdDetailsList getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnJsonIdDetailsList idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public String getStandAlone() {
        return standAlone;
    }

    public void setStandAlone(String standAlone) {
        this.standAlone = standAlone;
    }

    public List<String> getGeoCode() {
        return geoCode;
    }

    public void setGeoCode(List<String> geoCode) {
        this.geoCode = geoCode;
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

    public List<KnJsonAdminDTO> getAdmins() {
        return admins;
    }

    public void setAdmins(List<KnJsonAdminDTO> admins) {
        this.admins = admins;
    }

    public String getParentIdName() {
        return parentIdName;
    }

    public void setParentIdName(String parentIdName) {
        this.parentIdName = parentIdName;
    }

}
