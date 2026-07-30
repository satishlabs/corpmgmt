/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnSubsStatsInfo {

    @JsonProperty(value ="activatedSubscribers")
    private String activatedSubscribers;
    @JsonProperty(value ="deactivateSubscribers")
    private String deactivateSubscribers;
    @JsonProperty(value ="provisionedSubscribers")
    private String provisionedSubscribers;
    @JsonProperty(value ="ClientTypeSubscribers")
    private List<KnSubsStatsClient> clientTypeSubscribers;

    public String getActivatedSubscribers() {
        return activatedSubscribers;
    }

    public void setActivatedSubscribers(String activatedSubscribers) {
        this.activatedSubscribers = activatedSubscribers;
    }

    public String getDeactivateSubscribers() {
        return deactivateSubscribers;
    }

    public void setDeactivateSubscribers(String deactivateSubscribers) {
        this.deactivateSubscribers = deactivateSubscribers;
    }

    public String getProvisionedSubscribers() {
        return provisionedSubscribers;
    }

    public void setProvisionedSubscribers(String provisionedSubscribers) {
        this.provisionedSubscribers = provisionedSubscribers;
    }

    public List<KnSubsStatsClient> getClientTypeSubscribers() {
        return clientTypeSubscribers;
    }

    public void setClientTypeSubscribers(List<KnSubsStatsClient> clientTypeSubscribers) {
        this.clientTypeSubscribers = clientTypeSubscribers;
    }

    @Override
    public String toString() {
        return "KnSubsStatsInfo{" +
                "activatedSubscribers='" + activatedSubscribers + '\'' +
                ", deactivateSubscribers='" + deactivateSubscribers + '\'' +
                ", provisionedSubscribers='" + provisionedSubscribers + '\'' +
                ", ClientTypeSubscribers='" + clientTypeSubscribers + '\'' +
                '}';
    }
}
