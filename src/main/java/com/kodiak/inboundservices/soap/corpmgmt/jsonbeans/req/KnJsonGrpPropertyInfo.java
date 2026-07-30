/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.couchbase.client.core.deps.com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonGrpPropertyInfo {

    @JsonProperty(value = "groupId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "groupId of the group", required = true)
    private String groupId;

    @JsonProperty(value = "ugwInterop", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "ugwInterop of the group", required = false)
    private String ugwInterop;

    @JsonProperty(value = "recordingFS", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "recordingFS of the group", required = false)
    private String recordingFS;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getUgwInterop() {
        return ugwInterop;
    }

    public void setUgwInterop(String ugwInterop) {
        this.ugwInterop = ugwInterop;
    }

    public String getRecordingFS() {
        return recordingFS;
    }

    public void setRecordingFS(String recordingFS) {
        this.recordingFS = recordingFS;
    }

    @Override
    public String toString() {
        return "KnJsonGrpPropertyInfo{" +
                "groupId='" + groupId + '\'' +
                ", ugwInterop='" + ugwInterop + '\'' +
                ", recordingFS='" + recordingFS + '\'' +
                '}';
    }
}
