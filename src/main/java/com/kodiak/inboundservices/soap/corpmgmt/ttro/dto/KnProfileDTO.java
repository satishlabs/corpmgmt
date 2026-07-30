/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import java.util.Calendar;

public class KnProfileDTO {

    //stores the dto status
    protected int dtoStatus = -1;
    //stores the object Id
    private String objectId;
    //stores CorpId
    private int corpId;
    //stores the userId of the user
    private String mdn;
    //stores the user network name
    private String networkName;
    //stores the pocHome id
    private String pocHome;
    //stores the presence Home id
    private String presenceHome;
    //stores the XDMS Home id
    private String xdmsHome;
    //stores the serviceauthstatus
    private int serviceAuthStatus;
    //stores the creationTimestamp value of the profile
    private long creationTimestamp;
    //stores the profile last updated in DB
    private long profileLastUpdated;

    private String protocolVersion;

    private int serviceAuthStatusOP;

    private int serviceAuthStatusAU;

    public KnProfileDTO() {
        creationTimestamp = Calendar.getInstance().getTimeInMillis();
    }

    public int getDTOStatus() {
        return dtoStatus;
    }

    public void setDTOStatus(int dtoStatus) {
        this.dtoStatus = dtoStatus;
    }

    public int getCorpId() {
        return corpId;
    }

    public void setCorpId(int corpId) {
        this.corpId = corpId;
    }

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getNetworkName() {
        return networkName;
    }

    public void setNetworkName(String networkName) {
        this.networkName = networkName;
    }

    public String getPocHome() {
        return pocHome;
    }

    public void setPocHome(String pocHome) {
        this.pocHome = pocHome;
    }

    public String getPresenceHome() {
        return presenceHome;
    }

    public void setPresenceHome(String presenceHome) {
        this.presenceHome = presenceHome;
    }

    public String getXdmsHome() {
        return xdmsHome;
    }

    public void setXdmsHome(String xdmsHome) {
        this.xdmsHome = xdmsHome;
    }

    public String getObjectId() {
        return objectId;
    }

    public void setObjectId(String objectId) {
        this.objectId = objectId;
    }

    public int getServiceAuthStatus() {
        return serviceAuthStatus;
    }

    public void setServiceAuthStatus(int serviceAuthStatus) {
        this.serviceAuthStatus = serviceAuthStatus;
    }

    public long getProfileLastUpdated() {
        return profileLastUpdated;
    }

    public void setProfileLastUpdated(long profileLastUpdated) {
        this.profileLastUpdated = profileLastUpdated;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public void setProtocolVersion(String protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    public int getServiceAuthStatusOP() {
        return serviceAuthStatusOP;
    }

    public void setServiceAuthStatusOP(int serviceAuthStatusOP) {
        this.serviceAuthStatusOP = serviceAuthStatusOP;
    }

    public int getServiceAuthStatusAU() {
        return serviceAuthStatusAU;
    }

    public void setServiceAuthStatusAU(int serviceAuthStatusAU) {
        this.serviceAuthStatusAU = serviceAuthStatusAU;
    }


}
