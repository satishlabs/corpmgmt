/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

public class KnCorpGroupMemberProp {
    private String supervisor;
    private String isBroadcaster;
    private String callPermission;
    private String isLocWatcher;
    private String isOsmAuthorized;
    private String videoCallPermission;
    public String getSupervisor() {
        return supervisor;
    }

    public String getVideoCallPermission() { return videoCallPermission; }

    public void setVideoCallPermission(String videoCallPermission) { this.videoCallPermission = videoCallPermission; }

    public void setSupervisor(String supervisor) {
        this.supervisor = supervisor;
    }

    public String getIsBroadcaster() {
        return isBroadcaster;
    }

    public void setIsBroadcaster(String isBroadcaster) {
        this.isBroadcaster = isBroadcaster;
    }

    public String getCallPermission() {
        return callPermission;
    }

    public void setCallPermission(String callPermission) {
        this.callPermission = callPermission;
    }

    public String getIsLocWatcher() {
        return isLocWatcher;
    }

    public void setIsLocWatcher(String isLocWatcher) {
        this.isLocWatcher = isLocWatcher;
    }

    public String getIsOsmAuthorized() {
        return isOsmAuthorized;
    }

    public void setIsOsmAuthorized(String isOsmAuthorized) {
        this.isOsmAuthorized = isOsmAuthorized;
    }

    @Override
    public String toString() {
        return "KnCorpGroupMemberProp{" +
                "supervisor='" + supervisor + '\'' +
                ", isBroadcaster='" + isBroadcaster + '\'' +
                ", callPermission='" + callPermission + '\'' +
                ", isLocWatcher='" + isLocWatcher + '\'' +
                ", isOsmAuthorized='" + isOsmAuthorized + '\'' +
                ", videoCallPermission='" + videoCallPermission + '\'' +
                '}';
    }
}
