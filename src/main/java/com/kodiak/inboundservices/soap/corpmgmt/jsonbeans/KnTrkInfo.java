/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;

public class KnTrkInfo {

    @JsonProperty(value = "trk_id")
    private String trkId;

    @JsonProperty(value = "trk")
    private String trk;

    @JsonProperty(value = "valid_from")
    private String validFrom;

    @JsonProperty(value = "valid_to")
    private String validTo;

    public String getTrkId() { return trkId; }

    public void setTrkId(String trkId) { this.trkId = trkId; }

    public String getTrk() { return trk; }

    public void setTrk(String trk) { this.trk = trk; }

    public String getValidFrom() { return validFrom; }

    public void setValidFrom(String validFrom) {  this.validFrom = validFrom; }

    public String getValidTo() { return validTo; }

    public void setValidTo(String validTo) { this.validTo = validTo; }

    @Override
    public String toString() {
        return "KnTrkInfo{" +
                "trkId='" + trkId + '\'' +
                ", trk='" + trk + '\'' +
                ", validFrom='" + validFrom + '\'' +
                ", validTo='" + validTo + '\'' +
                '}';
    }
}
