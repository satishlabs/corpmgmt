/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnEmergencyConfig {

    @JsonProperty(value = "emergInitPermission", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Initiate Permission:- \n" +
            "Allowed Value: 0 - Not Allowed, 1 - Allowed; \n" +
            "Default Value: 0", required = false)
    private String emergInitPermission;
    @JsonProperty(value = "emergDestType", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Destination Type:-" +
            "Allowed Value: 1 - User Selected Destination, 2 - Cat/Admin Configured Destination", required = true)
    private String emergDestType;
    @JsonProperty(value = "emergCallType", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Call Type:- \n" +
            "Allowed Value: 1 - Manual, 2 - Automatic", required = true)
    private String emergCallType;
    @JsonProperty(value = "emergCancelPermission", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency Cancel Permission for Self:- \n" +
            "Allowed Value: 0 - Not Allowed, 1 - Allowed", required = true)
    private String emergCancelPermission;
    @JsonProperty(value = "emergOriginBitSet", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency AV Notification Originator:- \n" +
            "0-Based Bitset, where 0th Bit – Audio, 1st Bit – Visual, 2nd Bit - Banner; \n" +
            "Default Value: 7", required = false)
    private String emergOriginBitSet;
    @JsonProperty(value = "emergTermBitSet", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency AV Notification Terminator:- \n" +
            "0-Based Bitset, where 0th Bit – Audio, 1st Bit – Visual, 2nd Bit - Banner; \n" +
            "Default Value: 7", required = false)
    private String emergTermBitSet;
    @JsonProperty(value = "emergLMRBehavior", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "LMR Behavior Flag:- \n" +
            "Allowed Value: 0 - Disabled, 1 - Enabled \n" +
            "Default Value: 0", required = false)
    private String emergLMRBehavior;
    @JsonProperty(value = "emergDestAttributes", required = true)
    @Schema(description = "Format: Complex; \n" +
            "Emergency Destination Type", required = true)
    private Set<KnEmergencyDestinationAttributes> emergDestAttributes;

    @JsonProperty(value = "emergConfigTimer", required = false)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency config timer", required = false)
    private String emergConfigTimer;

    public String getEmergInitPermission() {
        return emergInitPermission;
    }

    public void setEmergInitPermission(String emergInitPermission) {
        this.emergInitPermission = emergInitPermission;
    }

    public String getEmergDestType() {
        return emergDestType;
    }

    public void setEmergDestType(String emergDestType) {
        this.emergDestType = emergDestType;
    }

    public String getEmergCallType() {
        return emergCallType;
    }

    public void setEmergCallType(String emergCallType) {
        this.emergCallType = emergCallType;
    }

    public String getEmergCancelPermission() {
        return emergCancelPermission;
    }

    public void setEmergCancelPermission(String emergCancelPermission) {
        this.emergCancelPermission = emergCancelPermission;
    }

    public String getEmergOriginBitSet() {
        return emergOriginBitSet;
    }

    public void setEmergOriginBitSet(String emergOriginBitSet) {
        this.emergOriginBitSet = emergOriginBitSet;
    }

    public String getEmergTermBitSet() {
        return emergTermBitSet;
    }

    public void setEmergTermBitSet(String emergTermBitSet) {
        this.emergTermBitSet = emergTermBitSet;
    }

    public String getEmergLMRBehavior() {
        return emergLMRBehavior;
    }

    public void setEmergLMRBehavior(String emergLMRBehavior) {
        this.emergLMRBehavior = emergLMRBehavior;
    }

    public Set<KnEmergencyDestinationAttributes> getEmergDestAttributes() {
        return emergDestAttributes;
    }

    public void setEmergDestAttributes(Set<KnEmergencyDestinationAttributes> emergDestAttributes) {
        this.emergDestAttributes = emergDestAttributes;
    }

    public String getEmergConfigTimer() {
        return emergConfigTimer;
    }

    public void setEmergConfigTimer(String emergConfigTimer) {
        this.emergConfigTimer = emergConfigTimer;
    }

    @Override
    public String toString() {
        return "KnEmergencyConfig{" +
                "emergInitPermission='" + emergInitPermission + '\'' +
                ", emergDestType='" + emergDestType + '\'' +
                ", emergCallType='" + emergCallType + '\'' +
                ", emergCancelPermission='" + emergCancelPermission + '\'' +
                ", emergOriginBitSet='" + emergOriginBitSet + '\'' +
                ", emergTermBitSet='" + emergTermBitSet + '\'' +
                ", emergLMRBehavior='" + emergLMRBehavior + '\'' +
                ", emergDestAttributes=" + emergDestAttributes + '\'' +
                ", emergConfigTimer=" + emergConfigTimer +
                '}';
    }
}
