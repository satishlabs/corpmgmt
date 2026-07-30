/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CorpAdminFS", propOrder = {"ptx", "ptmd", "ptloc", "tgsclnt", "brdcrmb", "geofnc", "ambientListening",
        "discreteListening", "userCheck", "userEnable", "locPublish", "mcVideoTx", "mcVideoRx", "mcVideoGroupRx",
        "mcVideoConfirmedPull", "mcDevice", "wdsPatching" ,"wdsRecording","pttRecording","dataRecording","videoRecording", "selfDnDPrivilege",
        "largeAgencyDispatch"})
public class KnCorpAdminFS {

    @XmlElement(name = "ptx", required = false, namespace = "")
    private String ptx;
    @XmlElement(name = "ptmd", required = false, namespace = "")
    private String ptmd;
    @XmlElement(name = "ptloc", required = false, namespace = "")
    private String ptloc;
    @XmlElement(name = "tgsclnt", required = false, namespace = "")
    private String tgsclnt;
    @XmlElement(name = "brdcrmb", required = false, namespace = "")
    private String brdcrmb;
    @XmlElement(name = "geofnc", required = false, namespace = "")
    private String geofnc;
    @XmlElement(name = "ambientListening", required = false, namespace = "")
    private String ambientListening;
    @XmlElement(name = "discreteListening", required = false, namespace = "")
    private String discreteListening;
    @XmlElement(name = "userCheck", required = false, namespace = "")
    private String userCheck;
    @XmlElement(name = "userEnable", required = false, namespace = "")
    private String userEnable;
    @XmlElement(name = "locPublish", required = false, namespace = "")
    private String locPublish;
    @XmlElement(name = "mcVideoTx", required = false, namespace = "")
    private String mcVideoTx;
    @XmlElement(name = "mcVideoRx", required = false, namespace = "")
    private String mcVideoRx;
    @XmlElement(name = "mcVideoGroupRx", required = false, namespace = "")
    private String mcVideoGroupRx;
    @XmlElement(name = "mcVideoConfirmedPull", required = false, namespace = "")
    private String mcVideoConfirmedPull;
    @XmlElement(name = "mcDevice", required = false, namespace = "")
    private String mcDevice;
    @XmlElement(name = "wdsPatching", required = false, namespace = "")
    private String wdsPatching;
    @XmlElement(name = "wdsRecording", required = false, namespace = "")
    private String wdsRecording;
    @XmlElement(name = "pttRecording", required = false, namespace = "")
    private String pttRecording;
    @XmlElement(name = "dataRecording", required = false, namespace = "")
    private String dataRecording;
    @XmlElement(name = "videoRecording", required = false, namespace = "")
    private String videoRecording;
    @XmlElement(name = "selfDnDPrivilege", required = false)
    private String selfDnDPrivilege;
    @XmlElement(name = "largeAgencyDispatch", required = false, namespace = "")
    private String largeAgencyDispatch;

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

    public String getMcDevice() {
        return mcDevice;
    }

    public void setMcDevice(String mcDevice) {
        this.mcDevice = mcDevice;
    }

    public String getWdsPatching() {
        return wdsPatching;
    }

    public void setWdsPatching(String wdsPatching) {
        this.wdsPatching = wdsPatching;
    }

    public String getWdsRecording() {
        return wdsRecording;
    }

    public void setWdsRecording(String wdsRecording) {
        this.wdsRecording = wdsRecording;
    }

    public String getPttRecording() {
        return pttRecording;
    }

    public void setPttRecording(String pttRecording) {
        this.pttRecording = pttRecording;
    }

    public String getDataRecording() {
        return dataRecording;
    }

    public void setDataRecording(String dataRecording) {
        this.dataRecording = dataRecording;
    }

    public String getVideoRecording() {
        return videoRecording;
    }

    public void setVideoRecording(String videoRecording) {
        this.videoRecording = videoRecording;
    }

    public String getSelfDnDPrivilege() { return selfDnDPrivilege; }

    public void setSelfDnDPrivilege(String selfDnDPrivilege) { this.selfDnDPrivilege = selfDnDPrivilege; }

    public String getLargeAgencyDispatch() { return largeAgencyDispatch; }

    public void setLargeAgencyDispatch(String largeAgencyDispatch) { this.largeAgencyDispatch = largeAgencyDispatch; }

    @Override
    public String toString() {
        return "KnCorpAdminFS{" +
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
                ", mcDevice='" + mcDevice + '\'' +
                ", wdsPatching='" + wdsPatching + '\'' +
                ", wdsRecording='" + wdsRecording + '\'' +
                ", pttRecording='" + pttRecording + '\'' +
                ", dataRecording='" + dataRecording + '\'' +
                ", videoRecording='" + videoRecording + '\'' +
                ", selfDnDPrivilege='" + selfDnDPrivilege + '\'' +
                ", largeAgencyDispatch='" + largeAgencyDispatch + '\'' +
                '}';
    }
}
