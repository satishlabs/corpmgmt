/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import java.util.List;

public class KnCorpGetRegionsRespDTO extends KnCorpResponseDTO implements ICorpResponseDTO {
    private String corpId;
    private String hierarchyId;
    private List<String> geoCodeList;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public String getHierarchyId() {
        return hierarchyId;
    }

    public void setHierarchyId(String hierarchyId) {
        this.hierarchyId = hierarchyId;
    }

    public List<String> getGeoCodeList() {
        return geoCodeList;
    }

    public void setGeoCodeList(List<String> geoCodeList) {
        this.geoCodeList = geoCodeList;
    }
}

