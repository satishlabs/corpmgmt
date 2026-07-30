/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public class KnGroupStats {

    @JsonProperty(value = "groupCount")
    @Schema(description = "Gives Group count")
    private String groupCount ;
    @JsonProperty(value = "stdGroups")
    @Schema(description = "Gives stdGroups")
    private String stdGroups ;
    @JsonProperty(value = "largeGroups")
    @Schema(description = "Gives largeGroups")
    private String largeGroups ;
    @JsonProperty(value = "interopGroups")
    @Schema(description = "Gives interopGroups")
    private String interopGroups;

    @JsonProperty(value = "mcxGroups")
    @Schema(description = "Gives mcxGroups")
    private String mcxGroups;

    public String getMcxGroups() {
        return mcxGroups;
    }

    public void setMcxGroups(String mcxGroups) {
        this.mcxGroups = mcxGroups;
    }

    public String getGroupCount() {
        return groupCount;
    }

    public void setGroupCount(String groupCount) {
        this.groupCount = groupCount;
    }

    public String getStdGroups() {
        return stdGroups;
    }

    public void setStdGroups(String stdGroups) {
        this.stdGroups = stdGroups;
    }

    public String getLargeGroups() {
        return largeGroups;
    }

    public void setLargeGroups(String largeGroups) {
        this.largeGroups = largeGroups;
    }

    public String getInteropGroups() {
        return interopGroups;
    }

    public void setInteropGroups(String interopGroups) {
        this.interopGroups = interopGroups;
    }

    @Override
    public String toString() {
        return "KnGroupStats{" +
                "groupCount='" + groupCount + '\'' +
                ", stdGroups='" + stdGroups + '\'' +
                ", largeGroups='" + largeGroups + '\'' +
                ", interopGroups='" + interopGroups + '\'' +
                '}';
    }
}
