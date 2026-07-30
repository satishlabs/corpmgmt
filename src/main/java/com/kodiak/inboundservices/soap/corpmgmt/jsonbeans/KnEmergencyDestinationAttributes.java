/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;


public class KnEmergencyDestinationAttributes {

    @JsonProperty(value = "destAttributeType", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Destination Type:-" +
            "Allowed Value: 1 - Group, 2 - Contact", required = false)
    private String destAttributeType;
    @JsonProperty(value = "destAttributeUri", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Destination URI:-" +
            "Allowed Value: GroupId or ContactId", required = false)
    private String destAttributeUri;
    @JsonProperty(value = "destAttributeCategory", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Destination category:-" +
            "Allowed Value: 1 - Primary, 2 - Secondary", required = false)
    private String destAttributeCategory;

    public String getDestAttributeType() {
        return destAttributeType;
    }

    public void setDestAttributeType(String destAttributeType) {
        this.destAttributeType = destAttributeType;
    }

    public String getDestAttributeUri() {
        return destAttributeUri;
    }

    public void setDestAttributeUri(String destAttributeUri) {
        this.destAttributeUri = destAttributeUri;
    }

    public String getDestAttributeCategory() {
        return destAttributeCategory;
    }

    public void setDestAttributeCategory(String destAttributeCategory) {
        this.destAttributeCategory = destAttributeCategory;
    }

    @Override
    public String toString() {
        return "KnEmergencyDestinationAttributes{" +
                "destAttributeType='" + destAttributeType + '\'' +
                ", destAttributeUri='" + destAttributeUri + '\'' +
                ", destAttributeCategory='" + destAttributeCategory + '\'' +
                '}';
    }
}
