/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;



/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonFeatureBitInfo.java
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

@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonFeatureBitInfo {

    @JsonProperty(value = "talkGrpSelectClient")
    @Schema(description = "Format: Boolean; \n" +
            "talkGrpSelectClient")
    private String talkGrpSelectClient;

    @JsonProperty(value = "talkGrpSelectServer")
    @Schema(description = "Format: Boolean; \n" +
            "talkGrpSelectServer")
    private String talkGrpSelectServer;

    @JsonProperty(value = "instaPOC")
    @Schema(description = "Format: Boolean; \n" +
            "instaPOC")
    private String instaPOC;

    @JsonProperty(value = "missedCallAlert")
    @Schema(description = "Format: Boolean; \n" +
            "missedCallAlert")
    private String missedCallAlert;

    @JsonProperty(value = "callEndedAlert")
    @Schema(description = "Format: Boolean; \n" +
            "callEndedAlert")
    private String callEndedAlert;

    @JsonProperty(value = "locationSubscription")
    @Schema(description = "Format: Boolean; \n" +
            "locationSubscription")
    private String locationSubscription;

    @JsonProperty(value = "supervisoryOverride")
    @Schema(description = "Format: Boolean; \n" +
            "supervisoryOverride")
    private String supervisoryOverride;

    @JsonProperty(value = "tuSms")
    @Schema(description = "Format: Boolean; \n" +
            "tuSms")
    private String tuSms;

    @JsonProperty(value = "xcapDocDiff")
    @Schema(description = "Format: Boolean; \n" +
            "xcapDocDiff")
    private String xcapDocDiff;

    @JsonProperty(value = "pocOverWifi")
    @Schema(description = "Format: Boolean; \n" +
            "pocOverWifi")
    private String pocOverWifi;

    @JsonProperty(value = "httpsSupport")
    @Schema(description = "Format: Boolean; \n" +
            "httpsSupport")
    private String httpsSupport;

    @JsonProperty(value = "pagingMessageSupport")
    @Schema(description = "Format: Boolean; \n" +
            "pagingMessageSupport")
    private String pagingMessageSupport;

    @JsonProperty(value = "reloginMessageSupport")
    @Schema(description = "Format: Boolean; \n" +
            "reloginMessageSupport")
    private String reloginMessageSupport;

    @JsonProperty(value = "presenceUpdateReduction")
    @Schema(description = "Format: Boolean; \n" +
            "presenceUpdateReduction")
    private String presenceUpdateReduction;

    @JsonProperty(value = "jitterStats")
    @Schema(description = "Format: Boolean; \n" +
            "jitterStats")
    private String jitterStats;

    @JsonProperty(value = "historyBasedPresence")
    @Schema(description = "Format: Boolean; \n" +
            "historyBasedPresence")
    private String historyBasedPresence;

    @JsonProperty(value = "decouplePresenceAndCall")
    @Schema(description = "Format: Boolean; \n" +
            "decouplePresenceAndCall")
    private String decouplePresenceAndCall;

    @JsonProperty(value = "periodicClientLogsAndReport")
    @Schema(description = "Format: Boolean; \n" +
            "periodicClientLogsAndReport")
    private String periodicClientLogsAndReport;

    @JsonProperty(value = "onDemandClientLogs")
    @Schema(description = "Format: Boolean; \n" +
            "onDemandClientLogs")
    private String onDemandClientLogs;

    @JsonProperty(value = "onDemandLocation")
    @Schema(description = "Format: Boolean; \n" +
            "onDemandLocation")
    private String onDemandLocation;

    @JsonProperty(value = "talkGroupScanningClient")
    @Schema(description = "Format: Boolean; \n" +
            "talkGroupScanningClient")
    private String talkGroupScanningClient;

    @JsonProperty(value = "batteryUsageOptimization")
    @Schema(description = "Format: Boolean; \n" +
            "batteryUsageOptimization")
    private String batteryUsageOptimization;

    @JsonProperty(value = "broadcastGrpService")
    @Schema(description = "Format: Boolean; \n" +
            "broadcastGrpService")
    private String broadcastGrpService;

    @JsonProperty(value = "xcapCouchbaseClient")
    @Schema(description = "Format: Boolean; \n" +
            "xcapCouchbaseClient")
    private String xcapCouchbaseClient;

    @JsonProperty(value = "pushToText")
    @Schema(description = "Format: Boolean; \n" +
            "pushToText")
    private String pushToText;

    @JsonProperty(value = "pushToMultimedia")
    @Schema(description = "Format: Boolean; \n" +
            "pushToMultimedia")
    private String pushToMultimedia;

    @JsonProperty(value = "pushToLocation")
    @Schema(description = "Format: Boolean; \n" +
            "pushToLocation")
    private String pushToLocation;

    @JsonProperty(value = "urgentMsgOrig")
    @Schema(description = "Format: Boolean; \n" +
            "urgentMsgOrig")
    private String urgentMsgOrig;

    @JsonProperty(value = "grpMemLoc")
    @Schema(description = "Format: Boolean; \n" +
            "grpMemLoc")
    private String grpMemLoc;

    @JsonProperty(value = "geoFenceFeature")
    @Schema(description = "Format: Boolean; \n" +
            "geoFenceFeature")
    private String geoFenceFeature;

    @JsonProperty(value = "voiceMsgFallback")
    @Schema(description = "Format: Boolean; \n" +
            "voiceMsgFallback")
    private String voiceMsgFallback;

    @JsonProperty(value = "pttRadioClient")
    @Schema(description = "Format: Boolean; \n" +
            "pttRadioClient")
    private String pttRadioClient;

    @JsonProperty(value = "remotePushNotify")
    @Schema(description = "Format: Boolean; \n" +
            "remotePushNotify")
    private String remotePushNotify;

    @JsonProperty(value = "gCMPushNotify")
    @Schema(description = "Format: Boolean; \n" +
            "gCMPushNotify")
    private String gCMPushNotify;

    @JsonProperty(value = "clientUIStats")
    @Schema(description = "Format: Boolean; \n" +
            "clientUIStats")
    private String clientUIStats;

    @JsonProperty(value = "sessionParticipants")
    @Schema(description = "Format: Boolean; \n" +
            "sessionParticipants")
    private String sessionParticipants;

    @JsonProperty(value = "mediaReconnect3G")
    @Schema(description = "Format: Boolean; \n" +
            "mediaReconnect3G")
    private String mediaReconnect3G;

    @JsonProperty(value = "breadcrumb")
    @Schema(description = "Format: Boolean; \n" +
            "breadcrumb")
    private String breadcrumb;

    @JsonProperty(value = "interOpFeature")
    @Schema(description = "Format: Boolean; \n" +
            "interOpFeature")
    private String interOpFeature;

    @JsonProperty(value = "ambientListening")
    @Schema(description = "Format: Boolean; \n" +
            "ambientListening")
    private String ambientListening;

    @JsonProperty(value = "discreteListening")
    @Schema(description = "Format: Boolean; \n" +
            "discreteListening")
    private String discreteListening;

    @JsonProperty(value = "userCheck")
    @Schema(description = "Format: Boolean; \n" +
            "userCheck")
    private String userCheck;

    @JsonProperty(value = "userService")
    @Schema(description = "Format: Boolean; \n" +
            "userService")
    private String userService;

    @JsonProperty(value = "emergency")
    @Schema(description = "Format: Boolean; \n" +
            "emergency")
    private String emergency;

    @JsonProperty(value = "mcVideoTx")
    @Schema(description = "Format: Boolean; \n" +
            "mcVideoTx")
    private String mcVideoTx;

    @JsonProperty(value = "mcVideoRx")
    @Schema(description = "Format: Boolean; \n" +
            "mcVideoRx")
    private String mcVideoRx;

    @JsonProperty(value = "mcVideoGroupRx")
    @Schema(description = "Format: Boolean; \n" +
            "mcVideoGroupRx")
    private String mcVideoGroupRx;

    @JsonProperty(value = "mcVideoConfirmedPull")
    @Schema(description = "Format: Boolean; \n" +
            "mcVideoConfirmedPull")
    private String mcVideoConfirmedPull;
    @JsonProperty(value = "resPSCSservice")
    @Schema(description = "Format: Boolean; \n" +
            "resPSCSservice")
    private String resPSCSservice;
    @JsonProperty(value = "lmrROIP")
    @Schema(description = "Format: Boolean; \n" +
            "lmrROIP")
    private String lmrROIP;
    @JsonProperty(value = "lmrP25")
    @Schema(description = "Format: Boolean; \n" +
            "lmrP25")
    private String lmrP25;
    @JsonProperty(value = "lmrWRG")
    @Schema(description = "Format: Boolean; \n" +
            "lmrWRG")
    private String lmrWRG;
    @JsonProperty(value = "userProfileMgmt")
    @Schema(description = "Format: Boolean; \n" +
            "userProfileMgmt")
    private String userProfileMgmt;
    @JsonProperty(value = "e2eSRTP")
    @Schema(description = "Format: Boolean; \n" +
            "e2eSRTP")
    private String e2eSRTP;
    @JsonProperty(value = "affiliation")
    @Schema(description = "Format: Boolean; \n" +
            "affiliation")
    private String affiliation;
    @JsonProperty(value = "affiliationMon")
    @Schema(description = "Format: Boolean; \n" +
            "affiliationMon")
    private String affiliationMon;
    @JsonProperty(value = "rega")
    @Schema(description = "Format: Boolean; \n" +
            "rega")
    private String rega;
    @JsonProperty(value = "mcDevice")
    @Schema(description = "Format: Boolean; \n" +
            "rega")
    private String mcDevice;
    @JsonProperty(value = "mikeySakke")
    @Schema(description = "Format: Boolean; \n" +
            "rega")
    private String mikeySakke;

    @JsonProperty(value = "mcpttUser")
    @Schema(description = "Format: Boolean; \n" +
            "mcpttUser")
    private String mcpttUser;

    @JsonProperty(value = "wdsPatching")
    @Schema(description = "Format: Boolean; \n" +
            "wdsPatching")
    private String wdsPatching;

    @JsonProperty(value = "wdsRecording")
    @Schema(description = "Format: Boolean; \n" +
            "wdsRecording")
    private String wdsRecording;

    @JsonProperty(value = "dataGroup")
    @Schema(description = "Format: Boolean; \n" +
            "dataGroup")
    private String dataGroup;

    @JsonProperty(value = "mcDataMsgStore")
    @Schema(description = "Format: Boolean; \n" +
            "dataGroup")
    private String mcDataMsgStore;

    @JsonProperty(value = "msgStoreObjDelRest")
    @Schema(description = "Format: Boolean; \n" +
            "dataGroup")
    private String msgStoreObjDelRest;

    @JsonProperty(value = "multiVideoSession")
    @Schema(description = "Format: Boolean; \n" +
            "multiVideoSession")
    private String multiVideoSession;

    @JsonProperty(value = "mcDataPubGrp")
    @Schema(description = "Format: Boolean; \n" +
            "mcDataPubGrp")
    private String mcDataPubGrp;

    @JsonProperty(value = "mcDataUserReGrp")
    @Schema(description = "Format: Boolean; \n" +
            "mcDataUserReGrp")
    private String mcDataUserReGrp;

    @JsonProperty(value = "mcxGroupReGroupAU")
    @Schema(description = "Format: Boolean; \n" +
            "mcxGroupReGroupAU")
    private String mcxGroupReGroupAU;

    @JsonProperty(value = "mcxGroupReGroup")
    @Schema(description = "Format: Boolean; \n" +
            "mcxGroupReGroup")
    private String mcxGroupReGroup;

    @JsonProperty(value = "F5ActiveActive")
    @Schema(description = "Format: Boolean; \n" +
            "F5ActiveActive")
    private String f5ActiveActive;

    @JsonProperty(value = "supportDualIP")
    @Schema(description = "Format: Boolean; \n" +
            "supportDualIP")
    private String supportDualIP;

    @JsonProperty(value = "mcDataUserRegrp")
    @Schema(description = "Format: Boolean; \n" +
            "mcDataUserRegrp")
    private String mcDataUserRegrp;

    @JsonProperty(value = "geoFence3gpp")
    @Schema(description = "Format: Boolean; \n" +
            "geoFence3gpp")
    private String geoFence3gpp;

    @JsonProperty(value = "blastToneGrpMember")
    @Schema(description = "Format: Boolean; \n" +
            "blastToneGrpMember")
    private String blastToneGrpMember;

    @JsonProperty(value = "blastToneGrpOwner")
    @Schema(description = "Format: Boolean; \n" +
            "blastToneGrpOwner")
    private String blastToneGrpOwner;

    @JsonProperty(value = "frequencySelect")
    @Schema(description = "Format: Boolean; \n" +
            "frequencySelect")
    private String frequencySelect;

    @JsonProperty(value = "codedClear")
    @Schema(description = "Format: Boolean; \n" +
            "codedClear")
    private String codedClear;

    @JsonProperty(value = "pbxSupport")
    @Schema(description = "Format: Boolean; \n" +
            "pbxSupport")
    private String pbxSupport;

    @JsonProperty(value = "commonContactList")
    @Schema(description = "Format: Boolean; \n" +
            "commonContactList")
    private String commonContactList;

    @JsonProperty(value = "manDownAU")
    @Schema(description = "Format: Boolean; \n" +
            "manDownAU")
    private String manDownAU;

    @JsonProperty(value = "manDownCapability")
    @Schema(description = "Format: Boolean; \n" +
            "manDownCapability")
    private String manDownCapability;

    @JsonProperty(value = "loneWorkerAU")
    @Schema(description = "Format: Boolean; \n" +
            "loneWorkerAU")
    private String loneWorkerAU;

    @JsonProperty(value = "loneWorkerCapability")
    @Schema(description = "Format: Boolean; \n" +
            "loneWorkerCapability")
    private String loneWorkerCapability;

    @JsonProperty(value = "pttRecording")
    @Schema(description = "Format: Boolean; \n" +
            "pttRecording")
    private String pttRecording;

    @JsonProperty(value = "dataRecording")
    @Schema(description = "Format: Boolean; \n" +
            "dataRecording")
    private String dataRecording;

    @JsonProperty(value = "videoRecording")
    @Schema(description = "Format: Boolean; \n" +
            "videoRecording")
    private String videoRecording;

    @JsonProperty(value = "srtpMikeySakkeKeys")
    @Schema(description = "Format: Boolean; \n" +
            "srtpMikeySakkeKeys")
    private String srtpMikeySakkeKeys;

    @JsonProperty(value = "srtpMSIKeys")
    @Schema(description = "Format: Boolean; \n" +
            "srtpMSIKeys")
    private String srtpMSIKeys;

    @JsonProperty(value = "selfDnDPrivilege")
    @Schema(description = "Format: Boolean; \n" +
            "selfDnDPrivilege")
    private String selfDnDPrivilege;

    @JsonProperty(value = "offlineRecordingForMCData")
    @Schema(description = "Format: Boolean; \n" +
            "offlineRecordingForMCData")
    private String offlineRecordingForMCData;

    @JsonProperty(value = "hybridiOSPTTClient")
    @Schema(description = "Format: Boolean; \n" +
            "hybridiOSPTTClient")
    private String hybridiOSPTTClient;

    @JsonProperty(value = "amperGWClient")
    @Schema(description = "Format: Boolean; \n" +
            "amperGWClient")
    private String amperGWClient;

    @JsonProperty(value = "dualSimClient")
    @Schema(description = "Format: Boolean; \n" +
            "dualSimClient")
    private String dualSimClient;

    @JsonProperty(value = "largeAgencyDispatch")
    @Schema(description = "Format: Boolean; \n" +
            "largeAgencyDispatch")
    private String largeAgencyDispatch;

    public String getMultiVideoSession() {
        return multiVideoSession;
    }

    public void setMultiVideoSession(String multiVideoSession) {
        this.multiVideoSession = multiVideoSession;
    }

    public String getMcDataPubGrp() {
        return mcDataPubGrp;
    }

    public void setMcDataPubGrp(String mcDataPubGrp) {
        this.mcDataPubGrp = mcDataPubGrp;
    }

    public String getMcDataUserReGrp() {
        return mcDataUserReGrp;
    }

    public void setMcDataUserReGrp(String mcDataUserReGrp) {
        this.mcDataUserReGrp = mcDataUserReGrp;
    }

    public String getMcxGroupReGroupAU() {
        return mcxGroupReGroupAU;
    }

    public void setMcxGroupReGroupAU(String mcxGroupReGroupAU) {
        this.mcxGroupReGroupAU = mcxGroupReGroupAU;
    }

    public String getMcxGroupReGroup() {
        return mcxGroupReGroup;
    }

    public void setMcxGroupReGroup(String mcxGroupReGroup) {
        this.mcxGroupReGroup = mcxGroupReGroup;
    }

    public String getTalkGrpSelectClient() {
        return talkGrpSelectClient;
    }

    public void setTalkGrpSelectClient(String talkGrpSelectClient) {
        this.talkGrpSelectClient = talkGrpSelectClient;
    }

    public String getTalkGrpSelectServer() {
        return talkGrpSelectServer;
    }

    public void setTalkGrpSelectServer(String talkGrpSelectServer) {
        this.talkGrpSelectServer = talkGrpSelectServer;
    }

    public String getInstaPOC() {
        return instaPOC;
    }

    public void setInstaPOC(String instaPOC) {
        this.instaPOC = instaPOC;
    }

    public String getMissedCallAlert() {
        return missedCallAlert;
    }

    public void setMissedCallAlert(String missedCallAlert) {
        this.missedCallAlert = missedCallAlert;
    }

    public String getCallEndedAlert() {
        return callEndedAlert;
    }

    public void setCallEndedAlert(String callEndedAlert) {
        this.callEndedAlert = callEndedAlert;
    }

    public String getLocationSubscription() {
        return locationSubscription;
    }

    public void setLocationSubscription(String locationSubscription) {
        this.locationSubscription = locationSubscription;
    }

    public String getSupervisoryOverride() {
        return supervisoryOverride;
    }

    public void setSupervisoryOverride(String supervisoryOverride) {
        this.supervisoryOverride = supervisoryOverride;
    }

    public String getTuSms() {
        return tuSms;
    }

    public void setTuSms(String tuSms) {
        this.tuSms = tuSms;
    }

    public String getXcapDocDiff() {
        return xcapDocDiff;
    }

    public void setXcapDocDiff(String xcapDocDiff) {
        this.xcapDocDiff = xcapDocDiff;
    }

    public String getPocOverWifi() {
        return pocOverWifi;
    }

    public void setPocOverWifi(String pocOverWifi) {
        this.pocOverWifi = pocOverWifi;
    }

    public String getHttpsSupport() {
        return httpsSupport;
    }

    public void setHttpsSupport(String httpsSupport) {
        this.httpsSupport = httpsSupport;
    }

    public String getPagingMessageSupport() {
        return pagingMessageSupport;
    }

    public void setPagingMessageSupport(String pagingMessageSupport) {
        this.pagingMessageSupport = pagingMessageSupport;
    }

    public String getReloginMessageSupport() {
        return reloginMessageSupport;
    }

    public void setReloginMessageSupport(String reloginMessageSupport) {
        this.reloginMessageSupport = reloginMessageSupport;
    }

    public String getPresenceUpdateReduction() {
        return presenceUpdateReduction;
    }

    public void setPresenceUpdateReduction(String presenceUpdateReduction) {
        this.presenceUpdateReduction = presenceUpdateReduction;
    }

    public String getJitterStats() {
        return jitterStats;
    }

    public void setJitterStats(String jitterStats) {
        this.jitterStats = jitterStats;
    }

    public String getHistoryBasedPresence() {
        return historyBasedPresence;
    }

    public void setHistoryBasedPresence(String historyBasedPresence) {
        this.historyBasedPresence = historyBasedPresence;
    }

    public String getDecouplePresenceAndCall() {
        return decouplePresenceAndCall;
    }

    public void setDecouplePresenceAndCall(String decouplePresenceAndCall) {
        this.decouplePresenceAndCall = decouplePresenceAndCall;
    }

    public String getPeriodicClientLogsAndReport() {
        return periodicClientLogsAndReport;
    }

    public void setPeriodicClientLogsAndReport(String periodicClientLogsAndReport) {
        this.periodicClientLogsAndReport = periodicClientLogsAndReport;
    }

    public String getOnDemandClientLogs() {
        return onDemandClientLogs;
    }

    public void setOnDemandClientLogs(String onDemandClientLogs) {
        this.onDemandClientLogs = onDemandClientLogs;
    }

    public String getOnDemandLocation() {
        return onDemandLocation;
    }

    public void setOnDemandLocation(String onDemandLocation) {
        this.onDemandLocation = onDemandLocation;
    }

    public String getTalkGroupScanningClient() {
        return talkGroupScanningClient;
    }

    public void setTalkGroupScanningClient(String talkGroupScanningClient) {
        this.talkGroupScanningClient = talkGroupScanningClient;
    }

    public String getBatteryUsageOptimization() {
        return batteryUsageOptimization;
    }

    public void setBatteryUsageOptimization(String batteryUsageOptimization) {
        this.batteryUsageOptimization = batteryUsageOptimization;
    }

    public String getBroadcastGrpService() {
        return broadcastGrpService;
    }

    public void setBroadcastGrpService(String broadcastGrpService) {
        this.broadcastGrpService = broadcastGrpService;
    }

    public String getXcapCouchbaseClient() {
        return xcapCouchbaseClient;
    }

    public void setXcapCouchbaseClient(String xcapCouchbaseClient) {
        this.xcapCouchbaseClient = xcapCouchbaseClient;
    }

    public String getPushToText() {
        return pushToText;
    }

    public void setPushToText(String pushToText) {
        this.pushToText = pushToText;
    }

    public String getPushToMultimedia() {
        return pushToMultimedia;
    }

    public void setPushToMultimedia(String pushToMultimedia) {
        this.pushToMultimedia = pushToMultimedia;
    }

    public String getPushToLocation() {
        return pushToLocation;
    }

    public void setPushToLocation(String pushToLocation) {
        this.pushToLocation = pushToLocation;
    }

    public String getUrgentMsgOrig() {
        return urgentMsgOrig;
    }

    public void setUrgentMsgOrig(String urgentMsgOrig) {
        this.urgentMsgOrig = urgentMsgOrig;
    }

    public String getGrpMemLoc() {
        return grpMemLoc;
    }

    public void setGrpMemLoc(String grpMemLoc) {
        this.grpMemLoc = grpMemLoc;
    }

    public String getGeoFenceFeature() {
        return geoFenceFeature;
    }

    public void setGeoFenceFeature(String geoFenceFeature) {
        this.geoFenceFeature = geoFenceFeature;
    }

    public String getVoiceMsgFallback() {
        return voiceMsgFallback;
    }

    public void setVoiceMsgFallback(String voiceMsgFallback) {
        this.voiceMsgFallback = voiceMsgFallback;
    }

    public String getPttRadioClient() {
        return pttRadioClient;
    }

    public void setPttRadioClient(String pttRadioClient) {
        this.pttRadioClient = pttRadioClient;
    }

    public String getRemotePushNotify() {
        return remotePushNotify;
    }

    public void setRemotePushNotify(String remotePushNotify) {
        this.remotePushNotify = remotePushNotify;
    }

    public String getgCMPushNotify() {
        return gCMPushNotify;
    }

    public void setgCMPushNotify(String gCMPushNotify) {
        this.gCMPushNotify = gCMPushNotify;
    }

    public String getClientUIStats() {
        return clientUIStats;
    }

    public void setClientUIStats(String clientUIStats) {
        this.clientUIStats = clientUIStats;
    }

    public String getSessionParticipants() {
        return sessionParticipants;
    }

    public void setSessionParticipants(String sessionParticipants) {
        this.sessionParticipants = sessionParticipants;
    }

    public String getMediaReconnect3G() {
        return mediaReconnect3G;
    }

    public void setMediaReconnect3G(String mediaReconnect3G) {
        this.mediaReconnect3G = mediaReconnect3G;
    }

    public String getBreadcrumb() {
        return breadcrumb;
    }

    public void setBreadcrumb(String breadcrumb) {
        this.breadcrumb = breadcrumb;
    }

    public String getInterOpFeature() {
        return interOpFeature;
    }

    public void setInterOpFeature(String interOpFeature) {
        this.interOpFeature = interOpFeature;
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

    public String getUserService() {
        return userService;
    }

    public void setUserService(String userService) {
        this.userService = userService;
    }

    public String getEmergency() {
        return emergency;
    }

    public void setEmergency(String emergency) {
        this.emergency = emergency;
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

    public String getResPSCSservice() {
        return resPSCSservice;
    }

    public void setResPSCSservice(String resPSCSservice) {
        this.resPSCSservice = resPSCSservice;
    }

    public String getLmrROIP() {
        return lmrROIP;
    }

    public void setLmrROIP(String lmrROIP) {
        this.lmrROIP = lmrROIP;
    }

    public String getLmrP25() {
        return lmrP25;
    }

    public void setLmrP25(String lmrP25) {
        this.lmrP25 = lmrP25;
    }

    public String getLmrWRG() {
        return lmrWRG;
    }

    public void setLmrWRG(String lmrWRG) {
        this.lmrWRG = lmrWRG;
    }

    public String getUserProfileMgmt() {
        return userProfileMgmt;
    }

    public void setUserProfileMgmt(String userProfileMgmt) {
        this.userProfileMgmt = userProfileMgmt;
    }

    public String getE2eSRTP() {
        return e2eSRTP;
    }

    public void setE2eSRTP(String e2eSRTP) {
        this.e2eSRTP = e2eSRTP;
    }

    public String getAffiliation() {
        return affiliation;
    }

    public void setAffiliation(String affiliation) {
        this.affiliation = affiliation;
    }

    public String getAffiliationMon() {
        return affiliationMon;
    }

    public void setAffiliationMon(String affiliationMon) {
        this.affiliationMon = affiliationMon;
    }

    public String getRega() {
        return rega;
    }

    public void setRega(String rega) {
        this.rega = rega;
    }

    public String getMcDevice() {
        return mcDevice;
    }

    public void setMcDevice(String mcDevice) {
        this.mcDevice = mcDevice;
    }

    public String getMikeySakke() {
        return mikeySakke;
    }

    public void setMikeySakke(String mikeySakke) {
        this.mikeySakke = mikeySakke;
    }

    public String getMcpttUser() {
        return mcpttUser;
    }

    public void setMcpttUser(String mcpttUser) {
        this.mcpttUser = mcpttUser;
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

    public String getDataGroup() {
        return dataGroup;
    }

    public void setDataGroup(String dataGroup) {
        this.dataGroup = dataGroup;
    }

    public String getMcDataMsgStore() {
        return mcDataMsgStore;
    }

    public void setMcDataMsgStore(String mcDataMsgStore) {
        this.mcDataMsgStore = mcDataMsgStore;
    }

    public String getMsgStoreObjDelRest() {
        return msgStoreObjDelRest;
    }

    public void setMsgStoreObjDelRest(String msgStoreObjDelRest) {
        this.msgStoreObjDelRest = msgStoreObjDelRest;
    }

    public String getF5ActiveActive() {
        return f5ActiveActive;
    }

    public void setF5ActiveActive(String f5ActiveActive) {
        this.f5ActiveActive = f5ActiveActive;
    }

    public String getSupportDualIP() {
        return supportDualIP;
    }

    public void setSupportDualIP(String supportDualIP) {
        this.supportDualIP = supportDualIP;
    }

    public String getMcDataUserRegrp() {
        return mcDataUserRegrp;
    }

    public void setMcDataUserRegrp(String mcDataUserRegrp) {
        this.mcDataUserRegrp = mcDataUserRegrp;
    }

    public String getGeoFence3gpp() {
        return geoFence3gpp;
    }

    public void setGeoFence3gpp(String geoFence3gpp) {
        this.geoFence3gpp = geoFence3gpp;
    }

    public String getBlastToneGrpMember() {
        return blastToneGrpMember;
    }

    public void setBlastToneGrpMember(String blastToneGrpMember) {
        this.blastToneGrpMember = blastToneGrpMember;
    }

    public String getBlastToneGrpOwner() {
        return blastToneGrpOwner;
    }

    public void setBlastToneGrpOwner(String blastToneGrpOwner) {
        this.blastToneGrpOwner = blastToneGrpOwner;
    }

    public String getFrequencySelect() {
        return frequencySelect;
    }

    public void setFrequencySelect(String frequencySelect) {
        this.frequencySelect = frequencySelect;
    }

    public String getCodedClear() {
        return codedClear;
    }

    public void setCodedClear(String codedClear) {
        this.codedClear = codedClear;
    }

    public String getPbxSupport() {
        return pbxSupport;
    }

    public void setPbxSupport(String pbxSupport) {
        this.pbxSupport = pbxSupport;
    }

    public String getCommonContactList() {
        return commonContactList;
    }

    public void setCommonContactList(String commonContactList) {
        this.commonContactList = commonContactList;
    }


    public String getManDownAU() {
        return manDownAU;
    }

    public void setManDownAU(String manDownAU) {
        this.manDownAU = manDownAU;
    }

    public String getManDownCapability() {
        return manDownCapability;
    }

    public void setManDownCapability(String manDownCapability) {
        this.manDownCapability = manDownCapability;
    }

    public String getLoneWorkerAU() {
        return loneWorkerAU;
    }

    public void setLoneWorkerAU(String loneWorkerAU) {
        this.loneWorkerAU = loneWorkerAU;
    }

    public String getLoneWorkerCapability() {
        return loneWorkerCapability;
    }

    public void setLoneWorkerCapability(String loneWorkerCapability) {
        this.loneWorkerCapability = loneWorkerCapability;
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

    public String getSrtpMikeySakkeKeys() {
        return srtpMikeySakkeKeys;
    }

    public void setSrtpMikeySakkeKeys(String srtpMikeySakkeKeys) {
        this.srtpMikeySakkeKeys = srtpMikeySakkeKeys;
    }

    public String getSrtpMSIKeys() {
        return srtpMSIKeys;
    }

    public void setSrtpMSIKeys(String srtpMSIKeys) {
        this.srtpMSIKeys = srtpMSIKeys;
    }

    public String getSelfDnDPrivilege() {
        return selfDnDPrivilege;
    }

    public void setSelfDnDPrivilege(String selfDnDPrivilege) {
        this.selfDnDPrivilege = selfDnDPrivilege;
    }

    public String getOfflineRecordingForMCData() {
        return offlineRecordingForMCData;
    }

    public void setOfflineRecordingForMCData(String offlineRecordingForMCData) {
        this.offlineRecordingForMCData = offlineRecordingForMCData;
    }

    public String getHybridiOSPTTClient() {
        return hybridiOSPTTClient;
    }

    public void setHybridiOSPTTClient(String hybridiOSPTTClient) {
        this.hybridiOSPTTClient = hybridiOSPTTClient;
    }

    public String getAmperGWClient() {
        return amperGWClient;
    }

    public void setAmperGWClient(String amperGWClient) {
        this.amperGWClient = amperGWClient;
    }

    public String getDualSimClient() {
        return dualSimClient;
    }

    public void setDualSimClient(String dualSimClient) {
        this.dualSimClient = dualSimClient;
    }

    public String getLargeAgencyDispatch() {
        return largeAgencyDispatch;
    }

    public void setLargeAgencyDispatch(String largeAgencyDispatch) { this.largeAgencyDispatch = largeAgencyDispatch; }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("KnFeatureBitInfo{");
        sb.append("talkGrpSelectClient='").append(talkGrpSelectClient).append('\'');
        sb.append(", talkGrpSelectServer='").append(talkGrpSelectServer).append('\'');
        sb.append(", instaPOC='").append(instaPOC).append('\'');
        sb.append(", missedCallAlert='").append(missedCallAlert).append('\'');
        sb.append(", callEndedAlert='").append(callEndedAlert).append('\'');
        sb.append(", locationSubscription='").append(locationSubscription).append('\'');
        sb.append(", supervisoryOverride='").append(supervisoryOverride).append('\'');
        sb.append(", tuSms='").append(tuSms).append('\'');
        sb.append(", xcapDocDiff='").append(xcapDocDiff).append('\'');
        sb.append(", pocOverWifi='").append(pocOverWifi).append('\'');
        sb.append(", httpsSupport='").append(httpsSupport).append('\'');
        sb.append(", pagingMessageSupport='").append(pagingMessageSupport).append('\'');
        sb.append(", reloginMessageSupport='").append(reloginMessageSupport).append('\'');
        sb.append(", presenceUpdateReduction='").append(presenceUpdateReduction).append('\'');
        sb.append(", jitterStats='").append(jitterStats).append('\'');
        sb.append(", historyBasedPresence='").append(historyBasedPresence).append('\'');
        sb.append(", decouplePresenceAndCall='").append(decouplePresenceAndCall).append('\'');
        sb.append(", periodicClientLogsAndReport='").append(periodicClientLogsAndReport).append('\'');
        sb.append(", onDemandClientLogs='").append(onDemandClientLogs).append('\'');
        sb.append(", onDemandLocation='").append(onDemandLocation).append('\'');
        sb.append(", talkGroupScanningClient='").append(talkGroupScanningClient).append('\'');
        sb.append(", batteryUsageOptimization='").append(batteryUsageOptimization).append('\'');
        sb.append(", broadcastGrpService='").append(broadcastGrpService).append('\'');
        sb.append(", xcapCouchbaseClient='").append(xcapCouchbaseClient).append('\'');
        sb.append(", pushToText='").append(pushToText).append('\'');
        sb.append(", pushToMultimedia='").append(pushToMultimedia).append('\'');
        sb.append(", pushToLocation='").append(pushToLocation).append('\'');
        sb.append(", urgentMsgOrig='").append(urgentMsgOrig).append('\'');
        sb.append(", grpMemLoc='").append(grpMemLoc).append('\'');
        sb.append(", geoFenceFeature='").append(geoFenceFeature).append('\'');
        sb.append(", voiceMsgFallback='").append(voiceMsgFallback).append('\'');
        sb.append(", pttRadioClient='").append(pttRadioClient).append('\'');
        sb.append(", remotePushNotify='").append(remotePushNotify).append('\'');
        sb.append(", gCMPushNotify='").append(gCMPushNotify).append('\'');
        sb.append(", clientUIStats='").append(clientUIStats).append('\'');
        sb.append(", sessionParticipants='").append(sessionParticipants).append('\'');
        sb.append(", mediaReconnect3G='").append(mediaReconnect3G).append('\'');
        sb.append(", breadcrumb='").append(breadcrumb).append('\'');
        sb.append(", interOpFeature='").append(interOpFeature).append('\'');
        sb.append(", ambientListening='").append(ambientListening).append('\'');
        sb.append(", discreteListening='").append(discreteListening).append('\'');
        sb.append(", userCheck='").append(userCheck).append('\'');
        sb.append(", userService='").append(userService).append('\'');
        sb.append(", emergency='").append(emergency).append('\'');
        sb.append(", mcVideoTx='").append(mcVideoTx).append('\'');
        sb.append(", mcVideoRx='").append(mcVideoRx).append('\'');
        sb.append(", mcVideoGroupRx='").append(mcVideoGroupRx).append('\'');
        sb.append(", mcVideoConfirmedPull='").append(mcVideoConfirmedPull).append('\'');
        sb.append(", resPSCSservice='").append(resPSCSservice).append('\'');
        sb.append(", lmrROIP='").append(lmrROIP).append('\'');
        sb.append(", lmrP25='").append(lmrP25).append('\'');
        sb.append(", lmrWRG='").append(lmrWRG).append('\'');
        sb.append(", userProfileMgmt='").append(userProfileMgmt).append('\'');
        sb.append(", e2eSRTP='").append(e2eSRTP).append('\'');
        sb.append(", affiliation='").append(affiliation).append('\'');
        sb.append(", affiliationMon='").append(affiliationMon).append('\'');
        sb.append(", rega='").append(rega).append('\'');
        sb.append(", mcDevice='").append(mcDevice).append('\'');
        sb.append(", mikeySakke='").append(mikeySakke).append('\'');
        sb.append(", mcpttUser='").append(mcpttUser).append('\'');
        sb.append(", wdsPatching='").append(wdsPatching).append('\'');
        sb.append(", wdsRecording='").append(wdsRecording).append('\'');
        sb.append(", dataGroup='").append(dataGroup).append('\'');
        sb.append(", multiVideoSession='").append(multiVideoSession).append('\'');
        sb.append(", mcDataPubGrp='").append(mcDataPubGrp).append('\'');
        sb.append(", mcDataUserReGrp='").append(mcDataUserReGrp).append('\'');
        sb.append(", mcxGroupReGroupAU='").append(mcxGroupReGroupAU).append('\'');
        sb.append(", mcxGroupReGroup='").append(mcxGroupReGroup).append('\'');
        sb.append(", F5ActiveActive='").append(f5ActiveActive).append('\'');
        sb.append(", supportDualIP='").append(supportDualIP).append('\'');
        sb.append(", mcDataUserRegrp='").append(mcDataUserRegrp).append('\'');
        sb.append(", geoFence3gpp='").append(geoFence3gpp).append('\'');
        sb.append(", blastToneGrpMember='").append(blastToneGrpMember).append('\'');
        sb.append(", blastToneGrpOwner='").append(blastToneGrpOwner).append('\'');
        sb.append(", frequencySelect='").append(frequencySelect).append('\'');
        sb.append(", codedClear='").append(codedClear).append('\'');
        sb.append(", pbxSupport='").append(pbxSupport).append('\'');
        sb.append(", commonContactList='").append(commonContactList).append('\'');
        sb.append(", manDownAU='").append(manDownAU).append('\'');
        sb.append(", manDownCapability='").append(manDownCapability).append('\'');
        sb.append(", loneWorkerAU='").append(loneWorkerAU).append('\'');
        sb.append(", loneWorkerCapability='").append(loneWorkerCapability).append('\'');
        sb.append(", pttRecording='").append(pttRecording).append('\'');
        sb.append(", dataRecording='").append(dataRecording).append('\'');
        sb.append(", videoRecording='").append(videoRecording).append('\'');
        sb.append(", srtpMikeySakkeKeys='").append(srtpMikeySakkeKeys).append('\'');
        sb.append(", srtpMSIKeys='").append(srtpMSIKeys).append('\'');
        sb.append(", selfDnDPrivilege='").append(selfDnDPrivilege).append('\'');
        sb.append(", offlineRecordingForMCData='").append(offlineRecordingForMCData).append('\'');
        sb.append(", hybridiOSPTTClient='").append(hybridiOSPTTClient).append('\'');
        sb.append(", amperGWClient='").append(amperGWClient).append('\'');
        sb.append(", dualSimClient='").append(dualSimClient).append('\'');
        sb.append(", largeAgencyDispatch='").append(largeAgencyDispatch).append('\'');
        sb.append('}');
        return sb.toString();
    }
}
