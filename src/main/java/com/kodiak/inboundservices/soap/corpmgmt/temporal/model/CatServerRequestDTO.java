/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"corpId", "operationType", "source", "subscriberMdnSet", "timeStamp"})
public class CatServerRequestDTO {

    @JsonProperty("corpId")
    private String corpId;

    @JsonProperty("operationType")
    private String operationType;

    @JsonProperty("source")
    private String source;

    @JsonProperty("subscriberMdnSet")
    private List<String> subscriberMdnSet;

    @JsonProperty("timeStamp")
    private String timeStamp;
}
