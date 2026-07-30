/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;


@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonPTTSettingDocDetail {

    @JsonProperty(value = "templateName", required = true)
    @Schema(description = "PTT Setting DOC Name", required = true)
    private String templateName;

    @JsonProperty(value = "pttSettingDocId", required = true)
    @Schema(description = "pttSettingDocument Id", required = true)
    private String pttSettingDocId;

    @JsonProperty(value = "templateVer")
    @Schema(description = " template Version")
    private String templateVer;

    @JsonProperty("pttSettingInfo")
    @Schema(description = "ptt setting doc configurations fields")
    private Map<String, List<Integer>> pttSettingInfo;

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getPttSettingDocId() {
        return pttSettingDocId;
    }

    public void setPttSettingDocId(String pttSettingDocId) {
        this.pttSettingDocId = pttSettingDocId;
    }

    public String getTemplateVer() {
        return templateVer;
    }

    public void setTemplateVer(String templateVer) {
        this.templateVer = templateVer;
    }

    public Map<String, List<Integer>> getPttSettingInfo() {
        return pttSettingInfo;
    }

    public void setPttSettingInfo(Map<String, List<Integer>> pttSettingInfo) {
        this.pttSettingInfo = pttSettingInfo;
    }

}
