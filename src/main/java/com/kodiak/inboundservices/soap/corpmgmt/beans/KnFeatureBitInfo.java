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

/**
 * Created by IntelliJ IDEA.
 * File name:   KnFeatureBitInfoList.java
 * Subsystem:   PoC SOAP Wrapper Module
 * <p/>
 * Name                  Date           Release
 * -----------------    -----------     -------
 * Ajit Kumar           Nov 05, 2013     7.7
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
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "featureBitInfo", propOrder = {"instaPOC", "missedCallAlert", "callEndedAlert", "locationSubscription", "supervisoryOverride", "tuSms",
        "xcapDocDiff", "pocOverWifi", "httpsSupport", "pagingMessageSupport", "reloginMessageSupport", "talkGrpSelectServer", "presenceUpdateReduction",
        "jitterStats", "historyBasedPresence", "decouplePresenceAndCall", "periodicClientLogsAndReport", "onDemandClientLogs",
        "onDemandLocation", "talkGrpSelectClient", "talkGroupScanningClient", "batteryUsageOptimization", "broadcastGrpService","xcapCouchbaseClient",
        "pushToText", "pushToMultimedia", "pushToLocation", "urgentMsgOrig", "grpMemLoc", "geoFenceFeature", "voiceMsgFallback", "pttRadioClient",
        "remotePushNotify", "gCMPushNotify", "clientUIStats", "sessionParticipants", "mediaReconnect3G", "breadcrumb", "interOpFeature",
        "ambientListening", "discreteListening", "userCheck", "userService", "emergency","mcVideoTx","mcVideoRx","mcVideoGroupRx","mcVideoConfirmedPull",
        "resPSCSservice","lmrROIP","lmrP25","lmrWRG","userProfileMgmt","e2eSRTP","affiliation","affiliationMon","rega", "mcDevice","mikeySakke","mcpttUser","wdsPatching",
        "wdsRecording", "dataGroup", "mcDataMsgStore", "msgStoreObjDelRest", "multiVideoSession", "mcDataPubGrp", "mcDataUserReGrp", "mcxGroupReGroupAU", "mcxGroupReGroup",
        "f5ActiveActive", "supportDualIP", "mcDataUserRegrp", "geoFence3gpp", "blastToneGrpMember", "blastToneGrpOwner", "frequencySelect", "codedClear", "pbxSupport",
        "commonContactList", "manDownAU", "manDownCapability", "loneWorkerAU", "loneWorkerCapability", "pttRecording", "dataRecording", "videoRecording","srtpMikeySakkeKeys",
        "srtpMSIKeys","selfDnDPrivilege","offlineRecordingForMCData","hybridiOSPTTClient"})
public class KnFeatureBitInfo {

    @XmlElement(required = false, name = "talkGrpSelectClient")
    private String talkGrpSelectClient;

    @XmlElement(required = false, name = "talkGrpSelectServer")
    private String talkGrpSelectServer;

    @XmlElement(required = false, name = "instaPOC")
    private String instaPOC;

    @XmlElement(required = false, name = "missedCallAlert")
    private String missedCallAlert;

    @XmlElement(required = false, name = "callEndedAlert")
    private String callEndedAlert;

    @XmlElement(required = false, name = "locationSubscription")
    private String locationSubscription;

    @XmlElement(required = false, name = "supervisoryOverride")
    private String supervisoryOverride;

    @XmlElement(required = false, name = "tuSms")
    private String tuSms;

    @XmlElement(required = false, name = "xcapDocDiff")
    private String xcapDocDiff;

    @XmlElement(required = false, name = "pocOverWifi")
    private String pocOverWifi;

    @XmlElement(required = false, name = "httpsSupport")
    private String httpsSupport;

    @XmlElement(required = false, name = "pagingMessageSupport")
    private String pagingMessageSupport;

    @XmlElement(required = false, name = "reloginMessageSupport")
    private String reloginMessageSupport;

    @XmlElement(required = false, name = "presenceUpdateReduction")
    private String presenceUpdateReduction;

    @XmlElement(required = false, name = "jitterStats")
    private String jitterStats;

    @XmlElement(required = false, name = "historyBasedPresence")
    private String historyBasedPresence;

    @XmlElement(required = false, name = "decouplePresenceAndCall")
    private String decouplePresenceAndCall;

    @XmlElement(required = false, name = "periodicClientLogsAndReport")
    private String periodicClientLogsAndReport;

    @XmlElement(required = false, name = "onDemandClientLogs")
    private String onDemandClientLogs;

    @XmlElement(required = false, name = "onDemandLocation")
    private String onDemandLocation;

    @XmlElement(required = false, name = "talkGroupScanningClient")
    private String talkGroupScanningClient;

    @XmlElement(required = false, name = "batteryUsageOptimization")
    private String batteryUsageOptimization;

    @XmlElement(required = false, name = "broadcastGrpService")
    private String broadcastGrpService;

    @XmlElement(required = false, name = "xcapCouchbaseClient")
    private String xcapCouchbaseClient;

    @XmlElement(required = false, name = "pushToText")
    private String pushToText;

    @XmlElement(required = false, name = "pushToMultimedia")
    private String pushToMultimedia;

    @XmlElement(required = false, name = "pushToLocation")
    private String pushToLocation;

    @XmlElement(required = false, name = "urgentMsgOrig")
    private String urgentMsgOrig;

    @XmlElement(required = false, name = "grpMemLoc")
    private String grpMemLoc;

    @XmlElement(required = false, name = "geoFenceFeature")
    private String geoFenceFeature;

    @XmlElement(required = false, name = "voiceMsgFallback")
    private String voiceMsgFallback ;

    @XmlElement(required = false, name = "pttRadioClient")
    private String pttRadioClient;

    @XmlElement(required = false, name = "remotePushNotify")
    private String remotePushNotify;

    @XmlElement(required = false, name = "gCMPushNotify")
    private String gCMPushNotify;

    @XmlElement(required = false, name = "clientUIStats")
    private String clientUIStats;

    @XmlElement(required = false, name = "sessionParticipants")
    private String sessionParticipants;

    @XmlElement(required = false, name = "mediaReconnect3G")
    private String mediaReconnect3G;

    @XmlElement(required = false, name = "breadcrumb")
    private String breadcrumb;

    @XmlElement(required = false, name = "interOpFeature")
    private String interOpFeature;

    @XmlElement(required = false, name = "ambientListening")
    private String ambientListening;

    @XmlElement(required = false, name = "discreteListening")
    private String discreteListening;

    @XmlElement(required = false, name = "userCheck")
    private String userCheck;

    @XmlElement(required = false, name = "userService")
    private String userService;

    @XmlElement(required = false, name = "emergency")
    private String emergency;
    
    @XmlElement(required = false, name = "mcVideoTx")
    private String mcVideoTx;
    
    @XmlElement(required = false, name = "mcVideoRx")
    private String mcVideoRx;
    
    @XmlElement(required = false, name = "mcVideoGroupRx")
    private String mcVideoGroupRx;
    
    @XmlElement(required = false, name = "mcVideoConfirmedPull")
    private String mcVideoConfirmedPull;

    @XmlElement(required = false, name = "resPSCSservice")
    private String resPSCSservice;

    @XmlElement(required = false, name = "lmrROIP")
    private String lmrROIP;

    @XmlElement(required = false, name = "lmrP25")
    private String lmrP25;

    @XmlElement(required = false, name = "lmrWRG")
    private String lmrWRG;

    @XmlElement(required = false, name = "userProfileMgmt")
    private String userProfileMgmt;

    @XmlElement(required = false, name = "e2eSRTP")
    private String e2eSRTP;

    @XmlElement(required = false, name = "affiliation")
    private String affiliation;

    @XmlElement(required = false, name = "affiliationMon")
    private String affiliationMon;

    @XmlElement(required = false, name = "rega")
    private String rega;

    @XmlElement(required = false, name = "mcDevice")
    private String mcDevice;

    @XmlElement(required = false, name = "mikeySakke")
    private String mikeySakke;

    @XmlElement(required = false, name = "mcpttUser")
    private String mcpttUser;

    @XmlElement(required = false, name = "wdsPatching")
    private String wdsPatching;

    @XmlElement(required = false, name = "wdsRecording")
    private String wdsRecording;

    @XmlElement(required = false, name = "dataGroup")
    private String dataGroup;

    @XmlElement(required = false, name = "mcDataMsgStore")
    private String mcDataMsgStore;

    @XmlElement(required = false, name = "msgStoreObjDelRest")
    private String msgStoreObjDelRest;

    @XmlElement(required = false, name = "multiVideoSession")
    private String multiVideoSession;

    @XmlElement(required = false, name = "mcDataPubGrp")
    private String mcDataPubGrp;

    @XmlElement(required = false, name = "mcDataUserReGrp")
    private String mcDataUserReGrp;

    @XmlElement(required = false, name = "mcxGroupReGroupAU")
    private String mcxGroupReGroupAU;

    @XmlElement(required = false, name = "mcxGroupReGroup")
    private String mcxGroupReGroup;

    @XmlElement(required = false, name = "F5ActiveActive")
    private String f5ActiveActive;

    @XmlElement(required = false, name = "supportDualIP")
    private String supportDualIP;

    @XmlElement(required = false, name = "mcDataUserRegrp")
    private String mcDataUserRegrp;

    @XmlElement(required = false, name = "geoFence3gpp")
    private String geoFence3gpp;

    @XmlElement(required = false, name = "blastToneGrpMember")
    private String blastToneGrpMember;

    @XmlElement(required = false, name = "blastToneGrpOwner")
    private String blastToneGrpOwner;

    @XmlElement(required = false, name = "frequencySelect")
    private String frequencySelect;

    @XmlElement(required = false, name = "codedClear")
    private String codedClear;

    @XmlElement(required = false, name = "pbxSupport")
    private String pbxSupport;

    @XmlElement(required = false, name = "commonContactList")
    private String commonContactList;

    @XmlElement(required = false, name = "manDownAU")
    private String manDownAU;

    @XmlElement(required = false, name = "manDownCapability")
    private String manDownCapability;

    @XmlElement(required = false, name = "loneWorkerAU")
    private String loneWorkerAU;

    @XmlElement(required = false, name = "loneWorkerCapability")
    private String loneWorkerCapability;

    @XmlElement(required = false, name = "pttRecording")
    private String pttRecording;

    @XmlElement(required = false, name = "dataRecording")
    private String dataRecording;

    @XmlElement(required = false, name = "videoRecording")
    private String videoRecording;

    @XmlElement(required = false, name = "srtpMikeySakkeKeys")
    private String srtpMikeySakkeKeys;

    @XmlElement(required = false, name = "srtpMSIKeys")
    private String srtpMSIKeys;

    @XmlElement(required = false, name = "selfDnDPrivilege")
    private String selfDnDPrivilege;

    @XmlElement(required = false, name = "offlineRecordingForMCData")
    private String offlineRecordingForMCData;

    @XmlElement(required = false, name = "hybridiOSPTTClient")
    private String hybridiOSPTTClient;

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

    public String getMikeySakke() { return mikeySakke; }

    public void setMikeySakke(String mikeySakke) { this.mikeySakke = mikeySakke; }

    public String getMcpttUser() { return mcpttUser; }

    public void setMcpttUser(String mcpttUser) { this.mcpttUser = mcpttUser; }

    public String getWdsPatching() { return wdsPatching; }

    public void setWdsPatching(String wdsPatching) { this.wdsPatching = wdsPatching; }

    public String getWdsRecording() { return wdsRecording; }

    public void setWdsRecording(String wdsRecording) { this.wdsRecording = wdsRecording; }

    public String getDataGroup() { return dataGroup; }

    public void setDataGroup(String dataGroup) { this.dataGroup = dataGroup; }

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

    public void setManDownAU(String manDownAU) { this.manDownAU = manDownAU; }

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
        sb.append(", mcDataMsgStore='").append(mcDataMsgStore).append('\'');
        sb.append(", msgStoreObjDelRest='").append(msgStoreObjDelRest).append('\'');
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
        sb.append('}');
        return sb.toString();
    }
}
