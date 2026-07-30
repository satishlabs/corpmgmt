/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonPTTSettingDocIds {


    @JsonProperty(value = "docId", required = true)
    @Schema(description = "Format: AlphaNumeric; \n" + "The externalCorpId", required = true)
    private String docId;
    @JsonProperty(value = "docName", required = true)
    @Schema(description = "Format: AlphaNumeric; \n" + "The docName", required = true)
    private String docName;
    @JsonProperty(value = "isDefault", required = true)
    @Schema(description = "Format: Numeric; \n" + "The isDefault", required = true)
    private int isDefault;
    @JsonProperty(value = "mdnCount", required = false)
    @Schema(description = "Format: Numeric; \n" + "mdnCount", required = false)
    private int mdnCount;

    @JsonProperty(value = "isSystemDefault", required = true)
    @Schema(description = "Format: Numeric; \n" + "The isSystemDefault", required = true)
    private int isSystemDefault;

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public String getDocName() {
        return docName;
    }

    public void setDocName(String docName) {
        this.docName = docName;
    }

    public int getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(int isDefault) {
        this.isDefault = isDefault;
    }

    public int getMdnCount() {
        return mdnCount;
    }

    public void setMdnCount(int mdnCount) {
        this.mdnCount = mdnCount;
    }

    public int getIsSystemDefault() {
        return isSystemDefault;
    }

    public void setIsSystemDefault(int isSystemDefault) {
        this.isSystemDefault = isSystemDefault;
    }

    @Override
    public String toString() {
        return "KnJsonPTTSettingDocIds{" +
                "docId='" + docId + '\'' +
                ", docName='" + docName + '\'' +
                ", isDefault='" + isDefault + '\'' +
                ", mdnCount='" + mdnCount + '\'' +
                ", isSystemDefault='" + isSystemDefault + '\'' +
                '}';
    }
}
