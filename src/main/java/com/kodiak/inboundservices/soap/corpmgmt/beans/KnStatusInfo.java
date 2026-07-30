/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnStatusInfo.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Dec 28, 2010      7.0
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

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.commdto.common.KnJsonClientSettings;
import com.kodiak.common.commdto.response.KnXDMCorpOSMInfoRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberUserProfileListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnUserProfileList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;

import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.List;
import java.util.Map;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "StatusInfo", propOrder = {"code", "message", "details", "isSublistExists", "catAccessPermUpdateTS","additionalInfo", "osmListId"})
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonAutoDetect
public class KnStatusInfo extends KnJsonResponseHeaders implements ICorpResponseDTO {
    @XmlElement(name = "code", required = true)
    @JsonProperty(value ="code", required = true)
    @Schema(description = "Format: Alpha-numeric\n" +
            "Value to uniquely identify the error", required = true)
    private String code;
    @XmlElement(name = "message", required = true)
    @JsonProperty(value ="message", required = true)
    @Schema(description = "A user friendly message that can be logged for debugging or info", required = true)
    private String message;
    @XmlElement(name = "details", required = false)
    @JsonProperty(value ="details")
    @Schema(description = "The list of failures")
    private KnDetails details;
    @XmlElement(name = "isSublistExists", required = false)
    @JsonProperty(value ="isSublistExists")
    private String isSublistExists;

    @XmlElement(name = "osmListId", required = false)
    @JsonProperty(value ="osmListId")
    private String osmListId;

    @XmlElement(name = "catAccessPermUpdateTS", required = false)
    @JsonProperty(value ="catAccessPermUpdateTS")
    private String catAccessPermUpdateTS;

    @XmlElement(name = "additionalInfo")
    @JsonProperty(value ="additionalInfo")
    private Map<String, Object> additionalInfo;

    public String getCatAccessPermUpdateTS() {
        return catAccessPermUpdateTS;
    }
    public void setCatAccessPermUpdateTS(String catAccessPermUpdateTS) {
        this.catAccessPermUpdateTS = catAccessPermUpdateTS;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public KnDetails getDetails() {
        return details;
    }

    public void setDetails(KnDetails details) {
        this.details = details;
    }

    public String getIsSublistExists() {
        return isSublistExists;
    }

    public void setIsSublistExists(String isSublistExists) {
        this.isSublistExists = isSublistExists;
    }

    public String getOsmListId() {
        return osmListId;
    }

    public void setOsmListId(String osmListId) { this.osmListId = osmListId; }

    public Map<String, Object> getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(Map<String, Object> additionalInfo) {
        this.additionalInfo = additionalInfo;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(100);
        sb.append("code - ").append(code)
                .append(", message - ").append(message)
                .append(", details").append(details)
                .append(", isSublistExists").append(isSublistExists)
                .append(", catAccessPermUpdateTS").append(catAccessPermUpdateTS);
        return sb.toString();
    }

    @Override
    public void setSubsInfoList(KnSubscriberInfoList subsInfoList) {

    }

    @Override
    public void setExtSubsList(KnExtSubsList extSubsList) {

    }

    @Override
    public void setIdDetailsList(KnIdDetailsList idDetailsList) {

    }

    @Override
    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {

    }

    @Override
    public void setCount(String count) {

    }

    @Override
    public void setSubsInfoList(KnJsonSubscriberInfoList subsInfoList) {

    }

    @Override
    public void setExtSubsList(KnJsonExtSubsList extSubsList) {

    }

    @Override
    public void setIdDetailsList(KnJsonIdDetailsList idDetailsList) {

    }

    @Override
    public void setInContextIdInfo(KnJsonInContextIdInfo inContextIdInfo) {

    }

    @Override
    public void setActivationCode(String activationCode) {

    }

    @Override
    public void setMailInfo(KnMailInfo mailInfo) {

    }

    @Override
    public void setMailInfo(KnJsonMailInfo mailInfo) {

    }

    @Override
    public void setActivationCodeList(KnJsonActivationCodeList activationCodeList) {

    }

    @Override
    public void setActCodeList(KnActivationCodeList actCodeList) {

    }

    @Override
    public void setSublistList(KnJsonSublistList sublistList) {

    }

    @Override
    public void setSublistList(KnSublistList sublistList) {

    }

    @Override
    public void setTotalContacts(String totalContacts) {

    }

    @Override
    public void setMaxContactsLimitFlag(String maxContactsLimitFlag) {

    }

    @Override
    public void setContactInfoList(KnJsonContactInfoList contactInfoList) {

    }

    @Override
    public void setContactInfoList(KnContactInfoList contactInfoList) {

    }

    @Override
    public void setMdnInfoList(KnMDNInfoList mdnInfoList) {

    }

    @Override
    public void setMdnInfoList(KnJsonMDNInfoList mdnInfoList) {

    }

    @Override
    public void setProfileInfo(KnJsonCorpProfileInfo profileInfo) {

    }

    @Override
    public void setProfileInfo(KnCorpProfileInfo profileInfo) {

    }

    @Override
    public void setCorpId(String corpId) {

    }

    @Override
    public void setSubscrInfoList(KnJsonSubscriberFSDetailList subscrInfoList) {

    }

    @Override
    public void setSubscrInfoList(KnSubscriberFSDetailList subscrInfoList) {

    }

    @Override
    public void setGroupInfo(KnGroupInfo groupInfo) {

    }

    @Override
    public void setGroupInfo(KnJsonGroupInfo groupInfo) {

    }

    @Override
    public void setGroupName(String groupName) {

    }

    @Override
    public void setGroupType(String groupType) {

    }

    @Override
    public void setGroupMembers(KnContactInfoList groupMembers) {

    }

    @Override
    public void setMemberProperties(KnContactList memberProperties) {

    }

    @Override
    public void setGroupMembers(KnJsonContactInfoList groupMembers) {

    }

    @Override
    public void setMemberProperties(KnJsonContactList memberProperties) {

    }

    @Override
    public void setGroupMemberCount(String groupMemberCount) {

    }

    @Override
    public void setOverrideDND(String overrideDND) {

    }

    @Override
    public void setAvatar(String avatar) {

    }

    @Override
    public void setGroupInfoList(KnGroupInfoList groupInfoList) {

    }

    @Override
    public void setGroupInfoList(KnJsonGroupInfoList groupInfoList) {

    }

    @Override
    public void setCampGroupList(KnCampGroupList campGroupList) {

    }

    @Override
    public void setCampGroupList(KnJsonCampGroupList campGroupList) {

    }

    @Override
    public void setMode(String mode) {

    }

    @Override
    public void setScanningEnabled(String scanningEnabled) {

    }

    @Override
    public void setLinkedGroupInfoList(KnJsonLinkedGroupInfoList linkedGroupInfoList) {

    }

    @Override
    public void setLinkedGroupInfoList(KnLinkedGroupInfoList linkedGroupInfoList) {

    }

    @Override
    public void setSublistInfo(KnSublistInfo sublistInfo) {

    }

    @Override
    public void setSublistInfo(KnJsonSublistInfo sublistInfo) {

    }

    @Override
    public void setMemberList(KnContactInfoList memberList) {

    }

    @Override
    public void setMemberList(KnJsonContactInfoList memberList) {

    }

    @Override
    public void setContactList(KnDistributedContactList contactList) {

    }

    @Override
    public void setGroupList(KnGroupInfoList groupList) {

    }

    @Override
    public void setContactList(KnJsonDistributedContactList contactList) {

    }

    @Override
    public void setGroupList(KnJsonGroupInfoList groupList) {

    }

    @Override
    public void setActCodeList(KnGetActCodesList actCodeList) {

    }

    @Override
    public void setActCodesList(KnJsonGetActCodesList actCodeList) {

    }

    @Override
    public void setSubsProvisionInfo(KnSubsProvisionInfo subsProvisionInfo) {

    }

    @Override
    public void setServerConfigInfo(KnServerConfigInfo serverConfigInfo) {

    }

    @Override
    public void setSubsStatusInfo(KnSubsStatusInfo subsStatusInfo) {

    }

    @Override
    public void setSubsAddlInfo(KnSubsAddlInfo subsAddlInfo) {

    }

    @Override
    public void setFeatureBitInfo(KnFeatureBitInfo featureBitInfo) {

    }

    @Override
    public void setCustomInfo(KnCustomInfo customInfo) {

    }

    @Override
    public void setClientFSInfo(KnFeatureBitInfo clientFSInfo) {

    }

    @Override
    public void setCorpAdminFSInfo(KnFeatureBitInfo corpAdminFSInfo) {

    }

    @Override
    public void setSubsProvisionInfo(KnJsonSubsProvisionInfo subsProvisionInfo) {

    }

    @Override
    public void setServerConfigInfo(KnJsonServerConfigInfo serverConfigInfo) {

    }

    @Override
    public void setSubsStatusInfo(KnJsonSubsStatusInfo subsStatusInfo) {

    }

    @Override
    public void setSubsAddlInfo(KnJsonSubsAddlInfo subsAddlInfo) {

    }

    @Override
    public void setFeatureBitInfo(KnJsonFeatureBitInfo featureBitInfo) {

    }

    @Override
    public void setCustomInfo(KnJsonCustomInfo customInfo) {

    }

    @Override
    public void setClientFSInfo(KnJsonFeatureBitInfo clientFSInfo) {

    }

    @Override
    public void setCorpAdminFSInfo(KnJsonFeatureBitInfo corpAdminFSInfo) {

    }

    @Override
    public void setUserProfile(KnUserProfile userProfile) {

    }

    @Override
    public void setUserProfile(KnJsonUserProfile userProfile) {

    }

    @Override
    public void setTargetMdnPermList(KnTargetMdnPermList targetMdnPermList) {

    }

    @Override
    public void setTargetMdnPermList(KnJsonTargetMdnPermList targetMdnPermList) {

    }

    @Override
    public void setHangTimeOut(String hangTimeOut) {

    }

    @Override
    public void setEmergOverrideDND(String emergOverrideDND) {

    }

    @Override
    public void setEmergHangTimeAddOn(String emergHangTimeAddOn) {

    }

    @Override
    public void setEmergAutoFloorTimer(String emergAutoFloorTimer) {

    }

    @Override
    public void setMdn(String mdn) {

    }

    @Override
    public void setSubsEmergencyAttributes(KnSubsEmergencyAttributes subsEmergencyAttributes) {

    }

    @Override
    public void setSubsEmergencyAttributes(KnJsonSubsEmergencyAttributes subsEmergencyAttributes) {

    }

    @Override
    public void setAuthorizedMdnList(KnAuthorizedMdnPermList authorizedMdnList) {

    }

    @Override
    public void setAuthorizedMdnList(KnJsonAuthorizedMdnPermList authorizedMdnList) {

    }

    @Override
    public void setSubscriberFSInfo(KnFeatureBitInfo subscriberFSInfo) {

    }

    @Override
    public void setSubscriberFSInfo(KnJsonFeatureBitInfo subscriberFSInfo) {

    }

    @Override
    public void setPackageInfo(KnPackageInfo packageInfo) {

    }

    @Override
    public void setPackageInfo(KnJsonPackageInfo packageInfo) {

    }

    @Override
    public void setIsEmergGrp(String isEmergGrp) {

    }

    @Override
    public void setGroupOwner(String groupOwner) {

    }

    @Override
    public void setGroupCreatedBy(String groupCreatedBy) {

    }

    @Override
    public void setDeviceInfo(KnDeviceInfo deviceInfo) {

    }

    @Override
    public void setDeviceInfo(KnJsonDeviceInfo deviceInfo) {

    }

    @Override
    public void setCameraInfo(KnCorpSubsCameraInfo cameraInfo) {

    }

    @Override
    public void setCameraInfo(KnJsonCameraInfo cameraInfo) {

    }
    @Override
    public void setUserName(String userName) {

    }

    @Override
    public void setTmpPwd(String tmpPwd) {

    }

    @Override
    public void setTmpPwdExpiry(String tmpPwdExpiry) {

    }

    @Override
    public void setEmail(String email) {

    }

    @Override
    public void setEmailVerified(String emailVerified) {

    }

    @Override
    public void setMcpttId(String mcpttId) {

    }

    @Override
    public void setProfileType(String profileType) {

    }

    @Override
    public void setEnabled(String enabled) {

    }

    @Override
    public void setAddlTGList(KnAddlTalkGroupList addlTGList) {

    }

    @Override
    public void setAddlTGList(KnJsonAddlTalkGroupList addlTGList) {

    }

    @Override
    public void setFirstName(String firstName) {

    }

    @Override
    public void setLastName(String lastName) {

    }

    @Override
    public void setActivationTimestamp(String activationTimestamp) {

    }

    @Override
    public void setExpiryTimestamp(String expiryTimestamp) {

    }
    @Override
    public void setIsLargeGrp(String isLargeGrp) {

    }

    @Override
    public void setSubscriberMdn(String subscriberMdn) {

    }

    @Override
    public void setAliasMdn(String aliasMdn) {

    }

	@Override
	public void setOSMListDetails(KnXDMCorpOSMInfoRespDTO oSMListDetails) {
		// TODO Auto-generated method stub
		
	}

    @Override
    public void setGroupUri(String groupUri) {

    }

    @Override
    public void setUserProfileInfo(KnUserProfileInfo userProfileInfo){}

    @Override
    public void setUserProfileInfo(KnJsonUserProfileInfo userProfileInfo){}

    @Override
    public void setUserProfileList(KnUserProfileList userProfileList){}

    @Override
    public void setUserProfileList(KnJsonUserProfileList userProfileList){}

    public void setUserProfile(KnJsonUserProfileInfo[] userProfile) {}

    public void setUserProfile(KnUserProfileInfo[] userProfile){}

    public void setMaxTotalCount(Integer maxTotalCount){}

	@Override
	public void setUserProfileList(KnJsonSubscriberUserProfileListResponse userProfileList) {}

	@Override
	public void setUserProfileList(KnSubscriberUserProfileListResponse userProfileList) {}

    @Override
    public void setMdnList(KnJsonMDNInfoList mdnList) { }
    
   @Override
   public void setMcxGrpInd(String mcxGrpInd) {}

    @Override
    public void setAudioCutIn(String audioCutIn) {}

    @Override
    public void setGrpProfileId(String groupProfileId) {}

    @Override
    public void setGrpServiceType(String groupServiceType) {}

    @Override
    public void setGroupList(KnJsonGroupList groupList) { }

    @Override
    public void setGrpProfileList(KnJsonGroupProfileList grpProfileList) {}

    @Override
    public void setTotalGrpProfilesCount(String totalGrpProfiles) { }

    @Override
    public void setTotalGrpCount(String totalGrpCount) { }

    @Override
    public void setGrpShared(String grpShared) {

    }

    @Override
    public void setGrpSharedCopList(List<KnJsonGrpSharedCorpInfo> grpSharedCopList) {

    }

    @Override
    public void setGrpOwnerCorpId(String grpOwnerCorpId) {

    }

    @Override
    public void setGrpOwnerExtCorpId(String grpOwnerExtCorpId) {

    }

    @Override
    public void setSubscrClientSettings(KnJsonClientSettings recordingStatus){

    }

    @Override
    public void setOwnerIdList(List<String> ownerIdList) {

    }

    @Override
    public void setIsPreConfiguredGroup(String isPreConfiguredGroup) {

    }

    @Override
    public void setUgwInterop(String ugwInterop) {

    }

    @Override
    public void setGroupId(String groupId) {

    }

    @Override
    public void setUgwConfig(String ugwConfig) {

    }

    @Override
    public void setAssignedSubsList(List<String> assignedSubsList){

    }

    @Override
    public void setDeviceId(String deviceId) {

    }

    @Override
    public void setRecordingFS(String recordingFS) {

    }

    @Override
    public void setSharedIdList(List<String> sharedIdList) {
    }

    @Override
    public void setSharedHierarchyList(List<KnJsonSharedHierarchyInfo> sharedHierarchyList) {
    }

    @Override
    public void setTotalGrpProfilesUnfilteredCount(String totalUnfilteredGrpProfilesCount) {
    }

    @Override
    public void setTotalGroups(String totalGroups) {
    }

    @Override
    public void setTotalUpms(String totalUpms) {
    }

    @Override
    public void setAuthorizedLargeTG(String authorizedLargeTG) {
    }
    @Override
    public void setVideoPermission(String videoPermission) {
    }
    @Override
    public void setZonePositionAssignmentStatus(String zonePositionAssignmentStatus){

    }

    @Override
    public void setUnassignedMdns(List<String> unassignedMdns) {
    }

    @Override
    public void setOwnerAgencyName(String ownerAgencyName) {

    }

    @Override
    public void setOwnerOrganizationName(String ownerOrganizationName) {

    }


}
