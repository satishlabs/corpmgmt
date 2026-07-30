/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnAllocationDTO {

    @JsonProperty("hierarchy_id")
    private String hierarchyId;

    @JsonProperty("mdnList")
    private List<KnMdnDetailsDTO> mdnList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KnMdnDetailsDTO {

        @JsonProperty("geoCode")
        private String geoCode;

        @JsonProperty("mdn")
        private List<String> mdn;
    }
}


