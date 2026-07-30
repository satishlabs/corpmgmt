/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpProfileInfo.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Feb 18, 2011      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.fasterxml.jackson.annotation.JsonProperty;



@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ProfileInfo", propOrder = {"corpId", "extCorpId", "extCorpName", "maxCorpLists",
        "maxMemPerCorpList", "maxCorpGroups", "maxMemPerCorpGroup", "maxContactsPerSubs", "maxExtContactsPerCorp",
        "maxExtSubsPerCorp", "maxDispatchGroups", "maxMemPerDispatchGroup", "supervisoryOverrideEnabled", "dispatchEnabled",
        "maxContactsPerRequest", "requestThresold", "isHierarchyEnabled", "isStandAlone", "isInterOpEnabled",
        "isTalkGroupEnabled", "dialPlanList","maxScanListSize","priorityRange", "isBCGrpEnabled", "maxMemPerBCGrp",
        "pocSysId", "isGWEnabled", "allowSUContact", "maxDispatcherMembersPerDispatchGrp", "maxLocWatcherPerGrp",
        "configFeatureSet", "maxSGPerGrp", "pttRadioScanListSize", "pttRadioChannelListSize", "pttRadioDefScanMode",
        "maxSGPatchPerGrp", "addExtContLimit", "maxChannelAllowed", "maxZoneAllowed", "maxChannelsPerZone", "maxLgrGrp",
        "maxLgrBCGrp", "maxMemPerLrgGrp", "maxMemPerLrgBCGrp", "maxStatusMsgPerOsmList", "maxStatusShortTextLength", "maxStatusMsgLength",
        "updateCorpAdminFsLimit","maxUserProfiles","maxMemNonAPSubList","maxAssignProfiles","maxGrpProfiles","maxGrpsPerCRIClient",
        "groupSharingFeature", "selfDnDPrivilege", "catAccessPermSet","catAccessPermUpdateTS", "largeAgencyDispatch", "emergConfigTimerFeature"})

public class KnCorpProfileInfo {

    @XmlElement(name = "corpId", required = true)
    private String corpId;
    //Ext-CorpId for the corporate Profile which is referred by the CAT tool
    @XmlElement(name = "extCorpId", required = true)
    private String extCorpId;
    //extCorpName for the corporate Profile which is referred by the CAT tool
    @XmlElement(name = "extCorpName", required = false)
    private String extCorpName;
    //This is the max CorporateList that a corporate can have
    @XmlElement(name = "maxCorpLists", required = true)
    private int maxCorpLists;
    //This is the max members per CorporateList that a corporate can have
    @XmlElement(name = "maxMemPerCorpList", required = true)
    private int maxMemPerCorpList;
    //This is the max Groups that a Corporate can have
    @XmlElement(name = "maxCorpGroups", required = true)
    private int maxCorpGroups;
    @XmlElement(name = "maxExtSubsPerCorp", required = false)
    private String maxExtSubsPerCorp;
    //This is the max Members Per Groups that a Corporate can have
    @XmlElement(name = "maxMemPerCorpGroup", required = true)
    private int maxMemPerCorpGroup;

    //From global table DG.XDMS_Svc_Config_<pttserverid>//
    //this variable will hold the max contacts that a subscriber can have
    @XmlElement(name = "maxContactsPerSubs", required = true)
    private int maxContactsPerSubs;
    @XmlElement(name = "maxExtContactsPerCorp", required = true)
    private String maxExtContactsPerCorp;
    @XmlElement(name = "maxDispatchGroups", required = false)
    private String maxDispatchGroups;
    @XmlElement(name = "maxMemPerDispatchGroup", required = false)
    private String maxMemPerDispatchGroup;
    @XmlElement(name = "supervisoryOverrideEnabled", required = false)
    private String supervisoryOverrideEnabled;
    @XmlElement(name = "dispatchEnabled", required = false)
    private String dispatchEnabled;
    @XmlElement(name = "maxContactsPerRequest", required = false)
    private String maxContactsPerRequest;
    @XmlElement(name = "requestThresold", required = false)
    private String requestThresold;
    @XmlElement(name = "isHierarchyEnabled", required = false)
    private String isHierarchyEnabled;
    @XmlElement(name = "isStandAlone", required = false)
    private String isStandAlone;
    @XmlElement(name = "isInterOpEnabled", required = false)
    private String isInterOpEnabled;
    @XmlElement(name = "isTalkGroupEnabled", required = false)
    private String isTalkGroupEnabled;
    @XmlElement(name = "dialPlanList", required = false)
    private KnDialPlanList dialPlanList;
    @XmlElement(name = "maxScanListSize", required = true)
    private String maxScanListSize;
    @XmlElement(name = "priorityRange", required = true)
    private String  priorityRange;
    @XmlElement(name = "isBCGrpEnabled", required = false)
    private String isBCGrpEnabled;
    @XmlElement(name = "isGWEnabled", required = false)
    private String isGWEnabled;
    @XmlElement(name = "pocSysId", required = true)
    private String pocSysId;
    @XmlElement(name = "maxMemPerBCGrp", required = true)
    private String maxMemPerBCGrp;
    @XmlElement(name = "allowSUContact", required = true)
    private String allowSUContact;
    @XmlElement(name = "maxDispatcherMembersPerDispatchGrp", required = true)
    private String maxDispatcherMembersPerDispatchGrp;
    @XmlElement(name = "maxLocWatcherPerGrp", required = true)
    private String maxLocWatcherPerGrp;
    @XmlElement(name = "configFeatureSet", required = true)
    private String configFeatureSet;
    @XmlElement(name = "maxSGPerGrp", required = true)
    private String maxSGPerGrp;
    //LMR client type changes
    @XmlElement(name = "pttRadioScanListSize", required = true)
    private String pttRadioScanListSize;
    @XmlElement(name = "pttRadioChannelListSize", required = true)
    private String pttRadioChannelListSize;
    @XmlElement(name = "pttRadioDefScanMode", required = true)
    private String pttRadioDefScanMode;
    @XmlElement(name = "maxSGPatchPerGrp", required = true)
    private String maxSGPatchPerGrp;
    @XmlElement(name = "addExtContLimit", required = true)
    private String addExtContLimit;
    @XmlElement(name = "maxChannelAllowed", required = true)
    private String maxChannelAllowed;
    @XmlElement(name = "maxZoneAllowed", required = true)
    private String maxZoneAllowed;
    @XmlElement(name = "maxChannelsPerZone", required = true)
    private String maxChannelsPerZone;
    @XmlElement(name = "maxLgrGrp", required = true)
    private String maxLgrGrp;
    @XmlElement(name = "maxLgrBCGrp", required = true)
    private String maxLgrBCGrp;
    @XmlElement(name = "maxMemPerLrgGrp", required = true)
    private String maxMemPerLrgGrp;
    @XmlElement(name = "maxMemPerLrgBCGrp", required = true)
    private String maxMemPerLrgBCGrp;
    
    @XmlElement(name = "maxStatusMsgPerOsmList", required = true)
    private String maxStatusMsgPerOsmList;
    @XmlElement(name = "maxStatusShortTextLength", required = true)
    private String maxStatusShortTextLength;
    @XmlElement(name = "maxStatusMsgLength", required = true)
    private String maxStatusMsgLength;
    @XmlElement(name = "updateCorpAdminFsLimit", required = true)
    private String updateCorpAdminFsLimit;
    
	@XmlElement(name = "maxUserProfiles", required = true)
	private String maxUserProfiles;
	@XmlElement(name = "maxMemNonAPSubList", required = true)
	private String maxMemNonAPSubList;
	@XmlElement(name = "maxAssignProfiles", required = true)
	private String maxAssignProfiles;
    @XmlElement(name = "maxGrpProfiles", required = true)
	private String maxGrpProfiles;

    @XmlElement(name = "maxGrpsPerCRIClient", required = true)
    private String maxGrpsPerCRIClient;

    @XmlElement(name = "groupSharingFeature", required = true)
    private String groupSharingFeature;

    @XmlElement(name = "selfDnDPrivilege", required = true)
    private String selfDnDPrivilege;

    @XmlElement(name = "catAccessPermSet", required = true)
    private String catAccessPermSet;
    @XmlElement(name = "catAccessPermUpdateTS", required = true)
    private String catAccessPermUpdateTS;
    @XmlElement(name = "largeAgencyDispatch", required = true)
    private String largeAgencyDispatch;

    @XmlElement(name = "emergConfigTimerFeature", required = true)
    private String emergConfigTimerFeature;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public void setExtCorpId(String extCorpId) {
        this.extCorpId = extCorpId;
    }

    public int getMaxCorpLists() {
        return maxCorpLists;
    }

    public void setMaxCorpLists(int maxCorpLists) {
        this.maxCorpLists = maxCorpLists;
    }

    public int getMaxMemPerCorpList() {
        return maxMemPerCorpList;
    }

    public void setMaxMemPerCorpList(int maxMemPerCorpList) {
        this.maxMemPerCorpList = maxMemPerCorpList;
    }

    public int getMaxCorpGroups() {
        return maxCorpGroups;
    }

    public void setMaxCorpGroups(int maxCorpGroups) {
        this.maxCorpGroups = maxCorpGroups;
    }

    public int getMaxMemPerCorpGroup() {
        return maxMemPerCorpGroup;
    }

    public void setMaxMemPerCorpGroup(int maxMemPerCorpGroup) {
        this.maxMemPerCorpGroup = maxMemPerCorpGroup;
    }

    public int getMaxContactsPerSubs() {
        return maxContactsPerSubs;
    }

    public void setMaxContactsPerSubs(int maxContactsPerSubs) {
        this.maxContactsPerSubs = maxContactsPerSubs;
    }

    public String getMaxExtSubsPerCorp() {
        return maxExtSubsPerCorp;
    }

    public void setMaxExtSubsPerCorp(String maxExtSubsPerCorp) {
        this.maxExtSubsPerCorp = maxExtSubsPerCorp;
    }

    public String getMaxExtContactsPerCorp() {
        return maxExtContactsPerCorp;
    }

    public void setMaxExtContactsPerCorp(String maxExtContactsPerCorp) {
        this.maxExtContactsPerCorp = maxExtContactsPerCorp;
    }

    public String getMaxDispatchGroups() {
        return maxDispatchGroups;
    }

    public void setMaxDispatchGroups(String maxDispatchGroups) {
        this.maxDispatchGroups = maxDispatchGroups;
    }

    public String getMaxMemPerDispatchGroup() {
        return maxMemPerDispatchGroup;
    }

    public void setMaxMemPerDispatchGroup(String maxMemPerDispatchGroup) {
        this.maxMemPerDispatchGroup = maxMemPerDispatchGroup;
    }

    public String getSupervisoryOverrideEnabled() {
        return supervisoryOverrideEnabled;
    }

    public void setSupervisoryOverrideEnabled(String supervisoryOverrideEnabled) {
        this.supervisoryOverrideEnabled = supervisoryOverrideEnabled;
    }

    public String getDispatchEnabled() {
        return dispatchEnabled;
    }

    public void setDispatchEnabled(String dispatchEnabled) {
        this.dispatchEnabled = dispatchEnabled;
    }

    public String getMaxContactsPerRequest() {
        return maxContactsPerRequest;
    }

    public void setMaxContactsPerRequest(String maxContactsPerRequest) {
        this.maxContactsPerRequest = maxContactsPerRequest;
    }

    public String getRequestThresold() {
        return requestThresold;
    }

    public void setRequestThresold(String requestThresold) {
        this.requestThresold = requestThresold;
    }

    public String getHierarchyEnabled() {
        return isHierarchyEnabled;
    }

    public void setHierarchyEnabled(String hierarchyEnabled) {
        isHierarchyEnabled = hierarchyEnabled;
    }

    public String getStandAlone() {
        return isStandAlone;
    }

    public void setStandAlone(String standAlone) {
        isStandAlone = standAlone;
    }

    public String getInterOpEnabled() {
        return isInterOpEnabled;
    }

    public void setInterOpEnabled(String interOpEnabled) {
        isInterOpEnabled = interOpEnabled;
    }

    public String getTalkGroupEnabled() {
        return isTalkGroupEnabled;
    }

    public void setTalkGroupEnabled(String talkGroupEnabled) {
        isTalkGroupEnabled = talkGroupEnabled;
    }

    public KnDialPlanList getDialPlanList() {
        return dialPlanList;
    }

    public void setDialPlanList(KnDialPlanList dialPlanList) {
        this.dialPlanList = dialPlanList;
    }

    public String getExtCorpName() {
        return extCorpName;
    }

    public void setExtCorpName(String extCorpName) {
        this.extCorpName = extCorpName;
    }

    public String getMaxScanListSize() {
        return maxScanListSize;
    }

    public void setMaxScanListSize(String maxScanListSize) {
        this.maxScanListSize = maxScanListSize;
    }

    public String getPriorityRange() {
        return priorityRange;
    }

    public void setPriorityRange(String priorityRange) {
        this.priorityRange = priorityRange;
    }

    public String getBCGrpEnabled() {
        return isBCGrpEnabled;
    }

    public void setBCGrpEnabled(String isBCGrpEnabled) {
        this.isBCGrpEnabled = isBCGrpEnabled;
    }

    public String getMaxMemPerBCGrp() {
        return maxMemPerBCGrp;
    }

    public void setMaxMemPerBCGrp(String maxMemPerBCGrp) {
        this.maxMemPerBCGrp = maxMemPerBCGrp;
    }

    public String getIsGWEnabled() { return isGWEnabled;  }

    public void setIsGWEnabled(String isGWEnabled) { this.isGWEnabled = isGWEnabled; }

    public String getPocSysId() { return pocSysId; }

    public void setPocSysId(String pocSysId) { this.pocSysId = pocSysId; }

    public String getAllowSUContact() {
        return allowSUContact;
    }

    public void setAllowSUContact(String allowSUContact) {
        this.allowSUContact = allowSUContact;
    }

    public String getMaxDispatcherMembersPerDispatchGrp() {
        return maxDispatcherMembersPerDispatchGrp;
    }

    public void setMaxDispatcherMembersPerDispatchGrp(String maxDispatcherMembersPerDispatchGrp) {
        this.maxDispatcherMembersPerDispatchGrp = maxDispatcherMembersPerDispatchGrp;
    }

    public String getConfigFeatureSet() {
        return configFeatureSet;
    }

    public void setConfigFeatureSet(String configFeatureSet) {
        this.configFeatureSet = configFeatureSet;
    }

    public String getMaxSGPerGrp() {
        return maxSGPerGrp;
    }

    public void setMaxSGPerGrp(String maxSGPerGrp) {
        this.maxSGPerGrp = maxSGPerGrp;
    }
    public String getPttRadioScanListSize() {
        return pttRadioScanListSize;
    }

  	public void setPttRadioScanListSize(String pttRadioScanListSize) {
  		this.pttRadioScanListSize = pttRadioScanListSize;
  	}

    public String getPttRadioChannelListSize() {
        return pttRadioChannelListSize;
    }

  	public void setPttRadioChannelListSize(String pttRadioChannelListSize) {
  		this.pttRadioChannelListSize = pttRadioChannelListSize;
  	}
  	
  	 public String getPttRadioDefScanMode() {
 		return pttRadioDefScanMode;
 	}

    public void setPttRadioDefScanMode(String pttRadioDefScanMode) {
        this.pttRadioDefScanMode = pttRadioDefScanMode;
    }

    public String getMaxLocWatcherPerGrp() {
        return maxLocWatcherPerGrp;
    }

    public void setMaxLocWatcherPerGrp(String maxLocWatcherPerGrp) {
        this.maxLocWatcherPerGrp = maxLocWatcherPerGrp;
    }

    public String getMaxSGPatchPerGrp() {
        return maxSGPatchPerGrp;
    }

    public void setMaxSGPatchPerGrp(String maxSGPatchPerGrp) {
        this.maxSGPatchPerGrp = maxSGPatchPerGrp;
    }

    public String getAddExtContLimit() {
        return addExtContLimit;
    }

    public void setAddExtContLimit(String addExtContLimit) {
        this.addExtContLimit = addExtContLimit;
    }

    public String getMaxChannelAllowed() {
        return maxChannelAllowed;
    }

    public void setMaxChannelAllowed(String maxChannelAllowed) {
        this.maxChannelAllowed = maxChannelAllowed;
    }

    public String getMaxZoneAllowed() {
        return maxZoneAllowed;
    }

    public void setMaxZoneAllowed(String maxZoneAllowed) {
        this.maxZoneAllowed = maxZoneAllowed;
    }

    public String getMaxChannelsPerZone() {
        return maxChannelsPerZone;
    }

    public void setMaxChannelsPerZone(String maxChannelsPerZone) {
        this.maxChannelsPerZone = maxChannelsPerZone;
    }

    public String getMaxLgrGrp() {
        return maxLgrGrp;
    }

    public void setMaxLgrGrp(String maxLgrGrp) {
        this.maxLgrGrp = maxLgrGrp;
    }

    public String getMaxLgrBCGrp() {
        return maxLgrBCGrp;
    }

    public void setMaxLgrBCGrp(String maxLgrBCGrp) {
        this.maxLgrBCGrp = maxLgrBCGrp;
    }

    public String getMaxMemPerLrgGrp() {
        return maxMemPerLrgGrp;
    }

    public void setMaxMemPerLrgGrp(String maxMemPerLrgGrp) {
        this.maxMemPerLrgGrp = maxMemPerLrgGrp;
    }

    public String getMaxMemPerLrgBCGrp() {
        return maxMemPerLrgBCGrp;
    }

    public void setMaxMemPerLrgBCGrp(String maxMemPerLrgBCGrp) {
        this.maxMemPerLrgBCGrp = maxMemPerLrgBCGrp;
    }

	public String getMaxStatusMsgPerOsmList() {
		return maxStatusMsgPerOsmList;
	}

	public void setMaxStatusMsgPerOsmList(String maxStatusMsgPerOsmList) {
		this.maxStatusMsgPerOsmList = maxStatusMsgPerOsmList;
	}

	public String getMaxStatusShortTextLength() {
		return maxStatusShortTextLength;
	}

	public void setMaxStatusShortTextLength(String maxStatusShortTextLength) {
		this.maxStatusShortTextLength = maxStatusShortTextLength;
	}

	public String getMaxStatusMsgLength() {
		return maxStatusMsgLength;
	}

	public void setMaxStatusMsgLength(String maxStatusMsgLength) {
		this.maxStatusMsgLength = maxStatusMsgLength;
	}

    public String getUpdateCorpAdminFsLimit() {
        return updateCorpAdminFsLimit;
    }

    public void setUpdateCorpAdminFsLimit(String updateCorpAdminFsLimit) {
        this.updateCorpAdminFsLimit = updateCorpAdminFsLimit;
    }

	public String getMaxUserProfiles() {
		return maxUserProfiles;
	}

	public void setMaxUserProfiles(String maxUserProfiles) {
		this.maxUserProfiles = maxUserProfiles;
	}

	public String getMaxMemNonAPSubList() {
		return maxMemNonAPSubList;
	}

	public void setMaxMemNonAPSubList(String maxMemNonAPSubList) {
		this.maxMemNonAPSubList = maxMemNonAPSubList;
	}

	public String getMaxAssignProfiles() {
		return maxAssignProfiles;
	}

	public void setMaxAssignProfiles(String maxAssignProfiles) {
		this.maxAssignProfiles = maxAssignProfiles;
	}

    public String getMaxGrpProfiles() {
        return maxGrpProfiles;
    }

    public void setMaxGrpProfiles(String maxGrpProfiles) {
        this.maxGrpProfiles = maxGrpProfiles;
    }

    public String getMaxGrpsPerCRIClient() {
        return maxGrpsPerCRIClient;
    }

    public void setMaxGrpsPerCRIClient(String maxGrpsPerCRIClient) {
        this.maxGrpsPerCRIClient = maxGrpsPerCRIClient;
    }

    public String getGroupSharingFeature() {  return groupSharingFeature; }

    public void setGroupSharingFeature(String groupSharingFeature) {  this.groupSharingFeature = groupSharingFeature;}

    public String getSelfDnDPrivilege() { return selfDnDPrivilege; }

    public void setSelfDnDPrivilege(String selfDnDPrivilege) { this.selfDnDPrivilege = selfDnDPrivilege; }

    public String getCatAccessPermSet() {
        return catAccessPermSet;
    }
    public void setCatAccessPermSet(String catAccessPermSet) {
        this.catAccessPermSet = catAccessPermSet;
    }
    public String getCatAccessPermUpdateTS() {
        return catAccessPermUpdateTS;
    }
    public void setCatAccessPermUpdateTS(String catAccessPermUpdateTS) {
        this.catAccessPermUpdateTS = catAccessPermUpdateTS;
    }
    public String getLargeAgencyDispatch() {
        return largeAgencyDispatch;
    }
    public void setLargeAgencyDispatch(String largeAgencyDispatch) {
        this.largeAgencyDispatch = largeAgencyDispatch;
    }

    public String getEmergConfigTimerFeature() {
        return emergConfigTimerFeature;
    }

    public void setEmergConfigTimerFeature(String emergConfigTimerFeature) {
        this.emergConfigTimerFeature = emergConfigTimerFeature;
    }

}