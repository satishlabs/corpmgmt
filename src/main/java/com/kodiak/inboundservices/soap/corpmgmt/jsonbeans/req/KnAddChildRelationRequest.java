/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serial;
import java.io.Serializable;

@JsonInclude(JsonInclude.Include.ALWAYS)
public class KnAddChildRelationRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @JsonProperty(value = "idDetailsList", required = true)
    @Schema(description = "List of ID Details to add as child relations", requiredMode = Schema.RequiredMode.REQUIRED)
    private KnJsonIdDetailsListRequest idDetailsList;

    // Required for Jackson map-to-POJO conversion in Temporal entity workflow.
    public KnAddChildRelationRequest() {
    }

    public KnAddChildRelationRequest(KnJsonIdDetailsListRequest idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public KnJsonIdDetailsListRequest getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnJsonIdDetailsListRequest idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    @Override
    public String toString() {
        return "KnAddChildRelationRequest{" +
                "idDetailsList=" + idDetailsList +
                '}';
    }
}
