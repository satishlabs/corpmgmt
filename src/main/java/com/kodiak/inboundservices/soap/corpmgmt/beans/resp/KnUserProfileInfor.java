/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnSublistInfo.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Jan 4, 2011      7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSubsEmergencyAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnEmergencyConfig;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupListInfo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.Set;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "UserProfile", propOrder = {"userProfileId", "profileName", "userProfileIndex", "contactListId","groupListInfo","emergencyConfig"})
public class KnUserProfileInfor {

    @XmlElement(name = "userProfileId", required = false)
    private String userProfileId;
    @XmlElement(name = "profileName", required = false)
    private String profileName;
    @XmlElement(name = "userProfileIndex", required = false)
    private String userProfileIndex;

    @XmlElement(name = "contactListId", required = false)
    private String contactListId;
    @XmlElement(name = "groupListInfo", required = false)
    private Set<KnCorpGroupListInfo> groupListInfo;
    @XmlElement(name = "emergencyConfig", required = true)
    private KnEmergencyConfig emergencyConfig;

    public String getUserProfileId() {
        return userProfileId;
    }

    public void setUserProfileId(String userProfileId) {
        this.userProfileId = userProfileId;
    }

    public String getProfileName() {
        return profileName;
    }

    public void setProfileName(String profileName) {
        this.profileName = profileName;
    }

    public String getUserProfileIndex() {
        return userProfileIndex;
    }

    public void setUserProfileIndex(String userProfileIndex) {
        this.userProfileIndex = userProfileIndex;
    }

    public String getContactListId() {
        return contactListId;
    }

    public void setContactListId(String contactListId) {
        this.contactListId = contactListId;
    }

    public Set<KnCorpGroupListInfo> getGroupListInfo() {
        return groupListInfo;
    }

    public void setGroupListInfo(Set<KnCorpGroupListInfo> groupListInfo) {
        this.groupListInfo = groupListInfo;
    }

    public KnEmergencyConfig getEmergencyConfig() {
        return emergencyConfig;
    }

    public void setEmergencyConfig(KnEmergencyConfig emergencyConfig) {
        this.emergencyConfig = emergencyConfig;
    }
}
