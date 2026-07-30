/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import com.fasterxml.jackson.annotation.JsonProperty;

public class KnCorpGroupListInfo {
    private String groupId;
    private String zoneId;
    private String channelId;
    private String priority;
    private KnCorpGroupMemberProp groupMemberProp;
    private String groupName;
    private String groupType;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getZoneId() {
        return zoneId;
    }

    public KnCorpGroupListInfo setZoneId(String zoneId) {
        this.zoneId = zoneId;
        return this;
    }

    public String getChannelId() {
        return channelId;
    }

    public KnCorpGroupListInfo setChannelId(String channelId) {
        this.channelId = channelId;
        return this;
    }

    public String getPriority() {
        return priority;
    }

    public KnCorpGroupListInfo setPriority(String priority) {
        this.priority = priority;
        return this;
    }

    public KnCorpGroupMemberProp getGroupMemberProp() {
        return groupMemberProp;
    }

    public void setGroupMemberProp(KnCorpGroupMemberProp groupMemberProp) {
        this.groupMemberProp = groupMemberProp;
    }

    public String getGroupName() { return groupName; }

    public void setGroupName(String groupName) { this.groupName = groupName; }

    public String getGroupType() { return groupType; }

    public void setGroupType(String groupType) { this.groupType = groupType; }

    @Override
    public String toString() {
        return "KnCorpGroupListInfo{" +
                "groupId='" + groupId + '\'' +
                ", zoneId='" + zoneId + '\'' +
                ", channelId='" + channelId + '\'' +
                ", priority='" + priority + '\'' +
                ", groupMemberProp=" + groupMemberProp +
                ", groupName=" + groupName +
                ", groupType=" + groupType +
                '}';
    }
}
