/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class KnJsonIdDetailsListRequest {
    @JsonProperty(value = "idDetails")
    @Schema(description = "List of ID Details")
    private KnJsonIdDetailsRequest[] idDetails;

    public KnJsonIdDetailsRequest[] getIdDetails() {
        return idDetails;
    }

    public void setIdDetails(KnJsonIdDetailsRequest[] idDetails) {
        this.idDetails = idDetails;
    }
}