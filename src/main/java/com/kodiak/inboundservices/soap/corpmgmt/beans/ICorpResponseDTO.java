/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import com.kodiak.common.commdto.common.KnJsonClientSettings;
import com.kodiak.common.commdto.common.KnXDMCorpGrpSharedCorpListDTO;
import com.kodiak.common.commdto.response.KnXDMCorpOSMInfoRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberUserProfileListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnUserProfileInfor;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnUserProfileList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupProfileList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSubscriberUserProfileListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonUserProfileList;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * ************************************************************************
 * <p>
 * File name:  ICorpResponseDTO.java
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

public interface ICorpResponseDTO {

    public void setSubsInfoList(KnSubscriberInfoList subsInfoList);

    public void setExtSubsList(KnExtSubsList extSubsList);

    public void setIdDetailsList(KnIdDetailsList idDetailsList);

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo);

    public void setCount(String count);

    public void setSubsInfoList(KnJsonSubscriberInfoList subsInfoList);

    public void setExtSubsList(KnJsonExtSubsList extSubsList);

    public void setIdDetailsList(KnJsonIdDetailsList idDetailsList);

    public void setInContextIdInfo(KnJsonInContextIdInfo inContextIdInfo);

    public void setActivationCode(String activationCode);

    public void setMailInfo(KnMailInfo mailInfo);

    public void setFirstName(String firstName);

    public void setLastName(String lastName);

    public void setActivationTimestamp(String activationTimestamp);

    public void setExpiryTimestamp(String expiryTimestamp);

    public void setMailInfo(KnJsonMailInfo mailInfo);

    public void setActivationCodeList(KnJsonActivationCodeList activationCodeList);

    public void setActCodeList(KnActivationCodeList actCodeList);

    public void setSublistList(KnJsonSublistList sublistList);

    public void setSublistList(KnSublistList sublistList);

    public void setTotalContacts(String totalContacts);

    public void setMaxContactsLimitFlag(String maxContactsLimitFlag);

    public void setContactInfoList(KnJsonContactInfoList contactInfoList);

    public void setContactInfoList(KnContactInfoList contactInfoList);

    public void setMdnInfoList(KnMDNInfoList mdnInfoList);

    public void setMdnInfoList(KnJsonMDNInfoList mdnInfoList);

    public void setProfileInfo(KnJsonCorpProfileInfo profileInfo);

    public void setProfileInfo(KnCorpProfileInfo profileInfo);

    public void setCorpId(String corpId);

    public void setSubscrInfoList(KnJsonSubscriberFSDetailList subscrInfoList);

    public void setSubscrInfoList(KnSubscriberFSDetailList subscrInfoList);

    public void setGroupInfo(KnGroupInfo groupInfo);

    public void setGroupInfo(KnJsonGroupInfo groupInfo);

    public void setGroupName(String groupName);

    public void setGroupType(String groupType);

    public void setGroupMembers(KnContactInfoList groupMembers);

    public void setMemberProperties(KnContactList memberProperties);

    public void setGroupMembers(KnJsonContactInfoList groupMembers);

    public void setMemberProperties(KnJsonContactList memberProperties);

    public void setGroupMemberCount(String groupMemberCount);

    public void setOverrideDND(String overrideDND);

    public void setAvatar(String avatar);

    public void setGroupInfoList(KnGroupInfoList groupInfoList);

    public void setGroupInfoList(KnJsonGroupInfoList groupInfoList);

    public void setCampGroupList(KnCampGroupList campGroupList);

    public void setCampGroupList(KnJsonCampGroupList campGroupList);

    public void setMode(String mode);

    public void setScanningEnabled(String scanningEnabled);

    public void setLinkedGroupInfoList(KnJsonLinkedGroupInfoList linkedGroupInfoList);

    public void setLinkedGroupInfoList(KnLinkedGroupInfoList linkedGroupInfoList);

    public void setSublistInfo(KnSublistInfo sublistInfo);

    public void setSublistInfo(KnJsonSublistInfo sublistInfo);

    public void setMemberList(KnContactInfoList memberList);

    public void setMemberList(KnJsonContactInfoList memberList);

    public void setContactList(KnDistributedContactList contactList);

    public void setGroupList(KnGroupInfoList groupList);

    public void setContactList(KnJsonDistributedContactList contactList);

    public void setGroupList(KnJsonGroupInfoList groupList);

    public void setActCodeList(KnGetActCodesList actCodeList);

    public void setActCodesList(KnJsonGetActCodesList actCodesList);

    public void setSubsProvisionInfo(KnSubsProvisionInfo subsProvisionInfo);

    public void setServerConfigInfo(KnServerConfigInfo serverConfigInfo);

    public void setSubsStatusInfo(KnSubsStatusInfo subsStatusInfo);

    public void setSubsAddlInfo(KnSubsAddlInfo subsAddlInfo);

    public void setFeatureBitInfo(KnFeatureBitInfo featureBitInfo);

    public void setCustomInfo(KnCustomInfo customInfo);

    public void setClientFSInfo(KnFeatureBitInfo clientFSInfo);

    public void setCorpAdminFSInfo(KnFeatureBitInfo corpAdminFSInfo);

    public void setSubsProvisionInfo(KnJsonSubsProvisionInfo subsProvisionInfo);

    public void setServerConfigInfo(KnJsonServerConfigInfo serverConfigInfo);

    public void setSubsStatusInfo(KnJsonSubsStatusInfo subsStatusInfo);

    public void setSubsAddlInfo(KnJsonSubsAddlInfo subsAddlInfo);

    public void setFeatureBitInfo(KnJsonFeatureBitInfo featureBitInfo);

    public void setCustomInfo(KnJsonCustomInfo customInfo);

    public void setClientFSInfo(KnJsonFeatureBitInfo clientFSInfo);

    public void setCorpAdminFSInfo(KnJsonFeatureBitInfo corpAdminFSInfo);

    public void setUserProfile(KnUserProfile userProfile);

    public void setUserProfile(KnJsonUserProfile userProfile);

    public void setTargetMdnPermList(KnTargetMdnPermList targetMdnPermList);

    public void setTargetMdnPermList(KnJsonTargetMdnPermList targetMdnPermList);

    public void setHangTimeOut(String hangTimeOut);

    public void setEmergOverrideDND(String emergOverrideDND);

    public void setEmergHangTimeAddOn(String emergHangTimeAddOn);

    public void setEmergAutoFloorTimer(String emergAutoFloorTimer);

    public void setMdn(String mdn);

    public void setSubsEmergencyAttributes(KnSubsEmergencyAttributes subsEmergencyAttributes);

    public void setSubsEmergencyAttributes(KnJsonSubsEmergencyAttributes subsEmergencyAttributes);

    public void setAuthorizedMdnList(KnAuthorizedMdnPermList authorizedMdnList);

    public void setAuthorizedMdnList(KnJsonAuthorizedMdnPermList authorizedMdnList);

    public void setSubscriberFSInfo(KnFeatureBitInfo subscriberFSInfo);

    public void setSubscriberFSInfo(KnJsonFeatureBitInfo subscriberFSInfo);

    public void setPackageInfo(KnPackageInfo packageInfo);

    public void setPackageInfo(KnJsonPackageInfo packageInfo);

    public void setIsEmergGrp(String isEmergGrp);

    public void setGroupOwner(String groupOwner);

    public void setGroupCreatedBy(String groupCreatedBy);

    public void setDeviceInfo(KnDeviceInfo deviceInfo);

    public void setDeviceInfo(KnJsonDeviceInfo deviceInfo);

    public void setCameraInfo(KnCorpSubsCameraInfo cameraInfo);

    public void setCameraInfo(KnJsonCameraInfo cameraInfo);

    public void setUserName(String userName);

    public void setTmpPwd(String tmpPwd);

    public void setTmpPwdExpiry(String tmpPwdExpiry);

    public void setEmail(String email);

    public void setEmailVerified(String emailVerified);

    public void setMcpttId(String mcpttId);

    public void setProfileType(String profileType);

    public void setEnabled(String enabled);

    public void setAddlTGList(KnAddlTalkGroupList addlTGList);

    public void setAddlTGList(KnJsonAddlTalkGroupList addlTGList);

    public void setIsLargeGrp(String isLargeGrp);

    public void setSubscriberMdn(String subscriberMdn);

    public void setAliasMdn(String aliasMdn);
    
    public void setOSMListDetails(KnXDMCorpOSMInfoRespDTO oSMListDetails);

    public void setGroupUri(String groupUri);

    public void setUserProfileInfo(KnUserProfileInfo userProfileInfo);

    public void setUserProfileInfo(KnJsonUserProfileInfo userProfileInfo);

    public void setUserProfileList(KnUserProfileList userProfileList);

    public void setUserProfileList(KnJsonUserProfileList userProfileList);

    public void setUserProfile(KnJsonUserProfileInfo[] userProfile);

    public void setUserProfile(KnUserProfileInfo[] userProfile);

    public void setMaxTotalCount(Integer maxTotalCount);
    
    public void setUserProfileList(KnJsonSubscriberUserProfileListResponse userProfileList);

    public void setUserProfileList(KnSubscriberUserProfileListResponse userProfileList);

    public void setMdnList(KnJsonMDNInfoList mdnList);
    
    public void setMcxGrpInd(String mcxGrpInd);

    public void setAudioCutIn(String audioCutIn);

    public void setGrpProfileId(String groupProfileId);

    public void setGrpServiceType(String groupServiceType);

    public void setGroupList(KnJsonGroupList groupList);

    public void setGrpProfileList(KnJsonGroupProfileList grpProfileList);

    public void setTotalGrpProfilesCount(String totalGrpProfiles);

    public void setTotalGrpCount(String totalGrpCount);

    public void setGrpShared(String grpShared);

    public void setGrpSharedCopList(List<KnJsonGrpSharedCorpInfo> grpSharedCopList);

    public void setGrpOwnerCorpId(String grpOwnerCorpId);

    public void setGrpOwnerExtCorpId(String grpOwnerExtCorpId);

    public void setSubscrClientSettings(KnJsonClientSettings recordingStatus);

    public void setOwnerIdList(List<String> ownerIdList);

    public void setIsPreConfiguredGroup(String isPreConfiguredGroup);

    public void setUgwInterop(String ugwInterop);

    public void setGroupId(String groupId);

    public void setUgwConfig(String ugwConfig);

    public void setAssignedSubsList(List<String> assignedSubsList);

    public void setDeviceId(String deviceId);

    public void setRecordingFS(String recordingFS);

    public void setSharedIdList(List<String> sharedIdList);

    public void setSharedHierarchyList(List<KnJsonSharedHierarchyInfo> sharedHierarchyList);

   public void setTotalGrpProfilesUnfilteredCount(String totalUnfilteredGrpProfilesCount);

    public void setTotalGroups(String totalGroups);

    public void setTotalUpms(String totalUpms);
    public void setAuthorizedLargeTG(String authorizedLargeTG);
    public void setZonePositionAssignmentStatus(String zonePositionAssignmentStatus);
    public void setUnassignedMdns(List<String> unassignedMdns) ;
    public void setVideoPermission(String videoPermission);
    void setOwnerAgencyName(String ownerAgencyName);
    void setOwnerOrganizationName(String ownerOrganizationName);

    }

