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
public class KnJsonMDN {
    @JsonProperty(value = "mdn", required = true)
    @Schema(description = "Mdn number of the contact. Can have a prefix ‘+’", required = true)
    private String mdn;
    @JsonProperty(value = "name")
    @Schema(description = "The name of the contact")
    private String name;



    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "KnJsonMDN{" +
                "mdn='" + mdn + '\'' +
                ", name='" + name + '\'' +
                '}';
    }
}
