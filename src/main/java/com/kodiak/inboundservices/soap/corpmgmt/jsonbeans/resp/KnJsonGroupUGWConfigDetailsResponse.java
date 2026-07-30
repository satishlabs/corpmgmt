/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import io.swagger.v3.oas.annotations.media.Schema;



@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGroupUGWConfigDetailsResponse extends KnStatusInfo {

    @JsonProperty(value = "corpId")
    @Schema(description = "Format: Numeric; \n" + "This parameter shall provide the CorpId of the Corporation")
    private String corpId;
    @JsonProperty(value = "groupId")
    @Schema(description = "Format: Numeric; \n" + "This parameter shall provide the GroupId of the group")
    private String groupId;
    @JsonProperty(value = "ugwConfig")
    @Schema(description = "Format: String; \n" + "This parameter shall provide the UGW Config structure which is generally in the format of xml payload")
    private String ugwConfig;

    public String getCorpId() {
        return corpId;
    }

    @Override
    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getUgwConfig() {
        return ugwConfig;
    }

    public void setUgwConfig(String ugwConfig) {
        this.ugwConfig = ugwConfig;
    }

    @Override
    public String toString() {
        return "KnJsonGroupUGWConfigDetailsResponse{" +
                "corpId='" + corpId + '\'' +
                ", groupId='" + groupId + '\'' +
                ", ugwConfig='" + ugwConfig + '\'' +
                '}';
    }
}
