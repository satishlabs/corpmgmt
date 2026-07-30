/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;


public class KnUserProfileFS {
    @JsonProperty(value = "ptx")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define push to text\n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String ptx;
    @JsonProperty(value = "ptmd")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define push to multimedia\n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String ptmd;
    @JsonProperty(value = "ptloc")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define push to location\n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String ptloc;
    @JsonProperty(value = "tgsclnt")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define TGS client\n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String tgsclnt;
    @JsonProperty(value = "brdcrmb")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define the value of bread crumb feature\n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String brdcrmb;
    @JsonProperty(value = "geofnc")
    @Schema(description = "Format: Numeric; \n" +
            "Parameter to define the value of geo fence feature\n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String geofnc;
    @JsonProperty(value = "ambientListening")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for Ambient listening \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String ambientListening;
    @JsonProperty(value = "discreteListening")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for Discrete listening \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String discreteListening;
    @JsonProperty(value = "userCheck")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for User Check \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String userCheck;
    @JsonProperty(value = "userEnable")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for User Enabled/Disabled \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String userEnable;

    @JsonProperty(value = "locPublish")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for Restrict Location  \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String locPublish;

    @JsonProperty(value = "mcVideoTx")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for mcVideoTx: Linked to Enable/Disable MCVideo Feature \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String mcVideoTx;

    @JsonProperty(value = "mcVideoRx")
    @Schema(description = "Format: Numeric; \n" +
            "Permission for mcVideoRx: Linked to Enable/Disable MCVideo Feature  \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String mcVideoRx;

    @JsonProperty(value = "mcVideoGroupRx")
    @Schema(description = "Format: Numeric; \n" +
            "Permission enable/disable receive Group Video for Subscriber \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String mcVideoGroupRx;

    @JsonProperty(value = "mcVideoConfirmedPull")
    @Schema(description = "Format: Numeric; \n" +
            "Permission to a subscriber to be able to perform Confirmed Pull \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String mcVideoConfirmedPull;
    @JsonProperty(value = "osm")
    @Schema(description = "Format: Numeric; \n" +
            "Permission to a subscriber to be able to perform osm \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String osm;

    @JsonProperty(value = "emergency")
    @Schema(description = "Format: Numeric; \n" +
            "Permission to a subscriber to be able to perform emergency \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String emergency;

    @JsonProperty(value = "selfDnDPrivilege")
    @Schema(description = "Format: Numeric; \n" +
            "Permission to a subscriber to be able to perform selfDnDPrivilege \n" +
            "1 – Enabled \n" +
            "0 – Disabled \n")
    private String selfDnDPrivilege;

    public String getPtx() {
        return ptx;
    }

    public void setPtx(String ptx) {
        this.ptx = ptx;
    }

    public String getPtmd() {
        return ptmd;
    }

    public void setPtmd(String ptmd) {
        this.ptmd = ptmd;
    }

    public String getPtloc() {
        return ptloc;
    }

    public void setPtloc(String ptloc) {
        this.ptloc = ptloc;
    }

    public String getTgsclnt() {
        return tgsclnt;
    }

    public void setTgsclnt(String tgsclnt) {
        this.tgsclnt = tgsclnt;
    }

    public String getBrdcrmb() {
        return brdcrmb;
    }

    public void setBrdcrmb(String brdcrmb) {
        this.brdcrmb = brdcrmb;
    }

    public String getGeofnc() {
        return geofnc;
    }

    public void setGeofnc(String geofnc) {
        this.geofnc = geofnc;
    }

    public String getAmbientListening() {
        return ambientListening;
    }

    public void setAmbientListening(String ambientListening) {
        this.ambientListening = ambientListening;
    }

    public String getDiscreteListening() {
        return discreteListening;
    }

    public void setDiscreteListening(String discreteListening) {
        this.discreteListening = discreteListening;
    }

    public String getUserCheck() {
        return userCheck;
    }

    public void setUserCheck(String userCheck) {
        this.userCheck = userCheck;
    }

    public String getUserEnable() {
        return userEnable;
    }

    public void setUserEnable(String userEnable) {
        this.userEnable = userEnable;
    }

    public String getLocPublish() {
        return locPublish;
    }

    public void setLocPublish(String locPublish) {
        this.locPublish = locPublish;
    }

    public String getMcVideoTx() {
        return mcVideoTx;
    }

    public void setMcVideoTx(String mcVideoTx) {
        this.mcVideoTx = mcVideoTx;
    }

    public String getMcVideoRx() {
        return mcVideoRx;
    }

    public void setMcVideoRx(String mcVideoRx) {
        this.mcVideoRx = mcVideoRx;
    }

    public String getMcVideoGroupRx() {
        return mcVideoGroupRx;
    }

    public void setMcVideoGroupRx(String mcVideoGroupRx) {
        this.mcVideoGroupRx = mcVideoGroupRx;
    }

    public String getMcVideoConfirmedPull() {
        return mcVideoConfirmedPull;
    }

    public void setMcVideoConfirmedPull(String mcVideoConfirmedPull) {
        this.mcVideoConfirmedPull = mcVideoConfirmedPull;
    }

    public String getOsm() {
        return osm;
    }

    public void setOsm(String osm) {
        this.osm = osm;
    }

    public String getEmergency() { return emergency; }

    public void setEmergency(String emergency) { this.emergency = emergency; }

    public String getSelfDnDPrivilege() {
        return selfDnDPrivilege;
    }

    public void setSelfDnDPrivilege(String selfDnDPrivilege) {
        this.selfDnDPrivilege = selfDnDPrivilege;
    }

    @Override
    public String toString() {
        return "KnJsonCorpAdminFS{" +
                "ptx='" + ptx + '\'' +
                ", ptmd='" + ptmd + '\'' +
                ", ptloc='" + ptloc + '\'' +
                ", tgsclnt='" + tgsclnt + '\'' +
                ", brdcrmb='" + brdcrmb + '\'' +
                ", geofnc='" + geofnc + '\'' +
                ", ambientListening='" + ambientListening + '\'' +
                ", discreteListening='" + discreteListening + '\'' +
                ", userCheck='" + userCheck + '\'' +
                ", userEnable='" + userEnable + '\'' +
                ", locPublish='" + locPublish + '\'' +
                ", mcVideoTx='" + mcVideoTx + '\'' +
                ", mcVideoRx='" + mcVideoRx + '\'' +
                ", mcVideoGroupRx='" + mcVideoGroupRx + '\'' +
                ", mcVideoConfirmedPull='" + mcVideoConfirmedPull + '\'' +
                ", osm='" + osm + '\'' +
                ", emergency='" + emergency + '\'' +
                ", selfDnDPrivilege='" + selfDnDPrivilege + '\'' +
                '}';
    }
}
