/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonCorpProfileInfo.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;



@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonCorpProfileInfo {

    @JsonProperty(value = "corpId", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The internal corpId of the Corporation", required = true)
    private String corpId;
    @JsonProperty(value = "extCorpId", required = true)
    @Schema(description = "The external corporate Id of the Corporation", required = true)
    private String extCorpId;
    @JsonProperty(value = "extCorpName")
    @Schema(description = "The external Corporate Name of the Corporate")
    private String extCorpName;
    @JsonProperty(value = "maxCorpLists", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max Sublist limit for the Corporation", required = true)
    private int maxCorpLists;
    @JsonProperty(value = "maxMemPerCorpList", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max members limit for a Sublist List", required = true)
    private int maxMemPerCorpList;
    @JsonProperty(value = "maxCorpGroups", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max groups limit for the Corporation", required = true)
    private int maxCorpGroups;
    @JsonProperty(value = "maxExtSubsPerCorp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The external subscribers limit for the Corporate.This the Non Kodiak external " +
            "contact limit for the corporation", required = true)
    private String maxExtSubsPerCorp;
    @JsonProperty(value = "maxMemPerCorpGroup", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max members limit for a Corporate Group", required = true)
    private int maxMemPerCorpGroup;
    @JsonProperty(value = "maxContactsPerSubs", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max contacts limit for a Subscriber", required = true)
    private int maxContactsPerSubs;
    @JsonProperty(value = "maxExtContactsPerCorp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max external contacts limit for the Corporate", required = true)
    private String maxExtContactsPerCorp;
    @JsonProperty(value = "maxDispatchGroups", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max dispatch groups limit for the Corporation", required = true)
    private String maxDispatchGroups;
    @JsonProperty(value = "maxMemPerDispatchGroup", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max members limit for a Corporate Dispatch Group", required = true)
    private String maxMemPerDispatchGroup;
    @JsonProperty(value = "supervisoryOverrideEnabled", required = true)
    @Schema(description = "Format: Boolean; \n" +
            "The flag indicating whether SupervisoryOverride feature is enabled. Create/Modify group operations " +
            "should not support SupervisoryOverride if this flag is not enabled", required = true)
    private String supervisoryOverrideEnabled;
    @JsonProperty(value = "dispatchEnabled", required = true)
    @Schema(description = "Format: Boolean; \n" +
            "The flag indicating whether dispatch feature is enabled. Group operations should not support " +
            "Dispatcher related functionalities if this flag is not enabled", required = true)
    private String dispatchEnabled;
    @JsonProperty(value = "maxContactsPerRequest", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max contacts/members limit allowed while adding/removing contacts or members", required = true)
    private String maxContactsPerRequest;
    @JsonProperty(value = "requestThresold", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The threshold limit that can be accommodated in a single request", required = true)
    private String requestThresold;
    @JsonProperty(value = "isHierarchyEnabled", required = true)
    @Schema(description = "Format: Boolean; \n" +
            "The flag indicating if Corporate Hierarchy view is enabled or not", required = true)
    private String isHierarchyEnabled;
    @JsonProperty(value = "isStandAlone", required = true)
    @Schema(description = "Format: Boolean; \n" +
            "Indicates if the id is Standalone", required = true)
    private String isStandAlone;
    @JsonProperty(value = "isInterOpEnabled", required = true)
    @Schema(description = "Format: Boolean; \n" +
            "Indicates if InterOp feature is enabled", required = true)
    private String isInterOpEnabled;
    @JsonProperty(value = "isTalkGroupEnabled", required = true)
    @Schema(description = "Format: Boolean; \n" +
            "Indicates System wide Talk group feature is enabled.", required = true)
    private String isTalkGroupEnabled;
    @JsonProperty(value = "dialPlanList", required = true)
    @Schema(description = "The list of dial plan information configured in server", required = true)
    private KnJsonDialPlanList dialPlanList;
    @JsonProperty(value = "maxScanListSize", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the max size of a scan list", required = true)
    private String maxScanListSize;
    @JsonProperty(value = "priorityRange", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max priority indicating the range of priority that can be set starting with 1.\n" +
            "0 – no priority\n" +
            "1 – highest priority\n" +
            "\n" +
            "e.g. if the value is 3, it indicates the range 1 – 3 and having 3 the lowest priority.\n", required = true)
    private String  priorityRange;
    @JsonProperty(value = "isBCGrpEnabled", required = true)
    @Schema(description = "Format: Boolean; \n" +
            "Indicates System wide Broadcast group feature is enabled", required = true)
    private String isBCGrpEnabled;
    @JsonProperty(value = "isGWEnabled", required = true)
    @Schema(description = "Format: Boolean; \n" +
            "This specifies if the gateway link will be available in the CAT UI. " +
            "This is enabled if there are any Alias or Group MDN in the corporate", required = true)
    private String isGWEnabled;
    @JsonProperty(value = "pocSysId")
    @Schema(description = "Format: String; \n" +
            "This specifies the poc system id. This is a unique id for the POC system")
    private String pocSysId;
    @JsonProperty(value = "maxMemPerBCGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max members limit in Broadcast group for a Corporate", required = true)
    private String maxMemPerBCGrp;
    @JsonProperty(value = "allowSUContact", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "This specifies if SU MDNs are allowed to be added as contact\n" +
            "0 – Not Allow\n" +
            "1 – Allow\n", required = true)
    private String allowSUContact;
    @JsonProperty(value = "maxDispatcherMembersPerDispatchGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max number of dispatchers per dispatch group", required = true)
    private String maxDispatcherMembersPerDispatchGrp;
    @JsonProperty(value = "maxLocWatcherPerGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the allowed maximum number of location watcher in a group", required = true)
    private String maxLocWatcherPerGrp;
    @JsonProperty(value = "configFeatureSet", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "This gives the system config feature set. The binary bit specification mentioned" +
            "0: \t0/1\t: Unused\n" +
            "1: \t0/1\t: Handset client is supported\n" +
            "2: \t0/1\t: Desktop client is supported\n" +
            "3: \t0/1\t: Dispatch client is supported\n" +
            "4: \t0/1\t: InterOp client is supported\n" +
            "5: \t0/1\t: Wifi client is supported\n" +
            "6: \t0/1\t: 3rd Party POC client is supported\n" +
            "7: \t0/1\t: NNI Alias MDN client is supported\n" +
            "8: \t0/1\t: NNI Alias Group MDN client is supported\n" +
            "9: \t0/1\t: Mobile APIs client is supported\n" +
            "10: \t0/1\t: Cross Carrier client is supported\n" +
            "11: \t0/1\t: PDV Connect client is supported\n" +
            "12: \t0/1\t: Gateway Tool indicator\n" +
            "13: \t0/1\t: License Management Tool Indicator\n" +
            "14: \t0/1\t: Supervisory Override  feature indicator\n" +
            "15: \t0/1\t: Talk Group Enabled feature indicator\n" +
            "16: \t0/1\t: Allow Su Contact \n" +
            "17: \t0/1\t: 3rd Party Dispatcher Client\n" +
            "20: \t0/1\t: New Interface Indicator\n" +
            "21: \t0/1\t: PTT Radio Handset Client is supported\n" +
            "22: \t0/1\t: PTT Radio Cross Carrier Client is supported\n" +
            "23: \t0/1\t: PTT Radio Wifi Only Client is supported\n" +
            "24: \t0/1\t: Group member location watcher feature indicator\n" +
            "25: \t0/1\t: Converged client feature indicator\n" +
            "26: \t0/1\t: Push To Text feature indicator\n" +
            "27: \t0/1\t: Push To Multimedia feature indicator\n" +
            "28: \t0/1\t: Push To Location feature indicator\n" +
            "29: \t0/1\t: Indicates the conversion of PC dispatcher to Web Dispatcher\n" +
            "30: \t0/1\t: Indicates MRC based licensing scheme \n" +
            "31: \t0/1\t: SG Patch Client is supported\n" +
            "32: \t0/1\t: Ambient Listening is supported\n" +
            "33: \t0/1\t: Discrete Listening is supported\n" +
            "34: \t0/1\t: User Check is supported\n" +
            "35: \t0/1\t: User Service Control is supported\n" +
            "36: \t0/1\t: Emergency Feature is supported\n", required = true)
    private String configFeatureSet;
    @JsonProperty(value = "maxSGPerGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "The max number of SG MDNs per group", required = true)
    private String maxSGPerGrp;
    @JsonProperty(value = "pttRadioScanListSize", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the size of a PTT Radio scan list", required = true)
    private String pttRadioScanListSize;
    @JsonProperty(value = "pttRadioChannelListSize", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the size of a PTT Radio channel list", required = true)
    private String pttRadioChannelListSize;
    @JsonProperty(value = "pttRadioDefScanMode", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Indicates the default scan mode for PTT Radio", required = true)
    private String pttRadioDefScanMode;
    @JsonProperty(value = "maxSGPatchPerGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured maximum SG Patch MDN allowed per group", required = true)
    private String maxSGPatchPerGrp;
    @JsonProperty(value = "addExtContLimit", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured maximum external contact allowed for bulk addition", required = true)
    private String addExtContLimit;
    @JsonProperty(value = "maxChannelAllowed", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured maximum Number of Channels", required = true)
    private String maxChannelAllowed;
    @JsonProperty(value = "maxZoneAllowed", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured maximum Max Number of Zones", required = true)
    private String maxZoneAllowed;
    @JsonProperty(value = "maxChannelsPerZone", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured maximum Number of Channels per Zone", required = true)
    private String maxChannelsPerZone;
    @JsonProperty(value = "maxLgrGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured Max allowed large groups in a corporation", required = true)
    private String maxLgrGrp;
    @JsonProperty(value = "maxLgrBCGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured Max allowed large broadcast groups in a corporation", required = true)
    private String maxLgrBCGrp;
    @JsonProperty(value = "maxMemPerLrgGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured Max allowed members in a pre-defined large group", required = true)
    private String maxMemPerLrgGrp;
    @JsonProperty(value = "maxMemPerLrgBCGrp", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured Max allowed members in a large broadcast group", required = true)
    private String maxMemPerLrgBCGrp;
    
    @JsonProperty(value = "maxStatusMsgPerOsmList", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Max allowed OSM Status Msg per OSM List", required = true)
    private String maxStatusMsgPerOsmList;

    @JsonProperty(value = "maxStatusShortTextLength", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Max allowed OSM Message short text length", required = true)
    private String maxStatusShortTextLength;

    @JsonProperty(value = "maxStatusMsgLength", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Max allowed OSM Message length", required = true)
    private String maxStatusMsgLength;

    @JsonProperty(value = "updateCorpAdminFsLimit", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Configured maximum MDNs for UpdateCorpAdminFs Update", required = true)
    private String updateCorpAdminFsLimit;
    
	@JsonProperty(value = "maxUserProfiles", required = true)
	@Schema(description = "Format: Numeric; \n" + 
			"Max User profiles allowed in System.", required = true)
	private String maxUserProfiles;

	@JsonProperty(value = "maxMemNonAPSubList", required = true)
	@Schema(description = "Format: Numeric; \n"
			+ "Max Auto-Pairing Disabled Contact/Sub List size.", required = true)
	private String maxMemNonAPSubList;

	@JsonProperty(value = "maxAssignProfiles", required = true)
	@Schema(description = "Format: Numeric; \n" +
			"Max User Profiles allowed per Subscriber", required = true)
	private String maxAssignProfiles;
    @JsonProperty(value = "maxGrpProfiles", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Max Group Profiles allowed", required = true)
    private String maxGrpProfiles;

    @JsonProperty(value = "maxGrpsPerCRIClient", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Max allowed number of groups a CRI client can be member of", required = true)
    private String maxGrpsPerCRIClient;

    @JsonProperty(value = "maxCommonContactLisSize", required = true)
    @Schema(description = "Format: String; \n" +
            " Max Common Contact List Size ", required = true)
    private String maxCommonContactLisSize;

    @JsonProperty(value = "maxCommonContactlistPerSub", required = true)
    @Schema(description = "Format: String; \n" +
            "Max Common Contact List Per Sub", required = true)
    private String maxCommonContactlistPerSub;

    @JsonProperty(value = "segmentIndicator", required = true)
    @Schema(description = "Format: String; \n" +
            "segmentIndicator", required = true)
    private String segmentIndicator;

    @JsonProperty(value = "selfDnDPrivilege", required = true)
    @Schema(description = "Format: String; \n" +
            "selfDnDPrivilege", required = true)
    private String selfDnDPrivilege;

    @JsonProperty(value = "catAccessPermSet", required = true)
    @Schema(description = "Format: String; \n" +
            "catAccessPermSet", required = true)
    private String catAccessPermSet;

    @JsonProperty(value = "catAccessPermUpdateTS", required = true)
    @Schema(description = "Format: String; \n" +
            "catAccessPermUpdateTS", required = true)
    private String catAccessPermUpdateTS;

    @JsonProperty(value = "largeAgencyDispatch", required = true)
    @Schema(description = "Format: String; \n" +
            "largeAgencyDispatch", required = true)
    private String largeAgencyDispatch;

    @JsonProperty(value = "emergConfigTimerFeature", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Emergency config timer", required = true)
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

    public KnJsonDialPlanList getDialPlanList() {
        return dialPlanList;
    }

    public void setDialPlanList(KnJsonDialPlanList dialPlanList) {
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

    public String getMaxCommonContactLisSize() {
        return maxCommonContactLisSize;
    }

    public void setMaxCommonContactLisSize(String maxCommonContactLisSize) {
        this.maxCommonContactLisSize = maxCommonContactLisSize;
    }

    public String getMaxCommonContactlistPerSub() {
        return maxCommonContactlistPerSub;
    }

    public void setMaxCommonContactlistPerSub(String maxCommonContactlistPerSub) {
        this.maxCommonContactlistPerSub = maxCommonContactlistPerSub;
    }

    public String getSegmentIndicator() {
        return segmentIndicator;
    }

    public void setSegmentIndicator(String segmentIndicator) {
        this.segmentIndicator = segmentIndicator;
    }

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

    public String getLargeAgencyDispatch() { return largeAgencyDispatch; }

    public void setLargeAgencyDispatch(String largeAgencyDispatch) { this.largeAgencyDispatch = largeAgencyDispatch; }

    public String getEmergConfigTimerFeature() {
        return emergConfigTimerFeature;
    }

    public void setEmergConfigTimerFeature(String emergConfigTimerFeature) {
        this.emergConfigTimerFeature = emergConfigTimerFeature;
    }
}