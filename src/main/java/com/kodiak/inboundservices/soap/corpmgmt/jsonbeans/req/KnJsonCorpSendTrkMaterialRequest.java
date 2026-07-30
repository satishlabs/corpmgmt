/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.resources.KnGDPRTemplate;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCorpSendTrkMaterialRequest extends KnJsonSubscribersRequest {

    @JsonProperty(value = "aliasMdn")
    @Schema(description = "Format: Numeric; \n" +
            "aliasMdn of the Subscriber. aliasMdn is numeric and can have a prefix ‘+’")
    private String aliasMdn;

    public String getAliasMdn() { return aliasMdn; }

    public void setAliasMdn(String aliasMdn) { this.aliasMdn = aliasMdn; }

    @Override
    public String toString() {
        return "KnJsonCorpSendTrkMaterialRequest{" +
                "aliasMdn='" + KnGDPRTemplate.mdn(aliasMdn) + '\'' +
                '}';
    }
}
