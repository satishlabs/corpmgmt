/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import static com.kodiak.common.resources.KnConstants.ADD_PKG_CODES;
import static com.kodiak.common.resources.KnConstants.TIER_PKG_CODE;
import static com.kodiak.common.resources.KnConstants.customKeys;
import static com.kodiak.common.resources.KnConstants.SUBS_CLIENT_TYPE.MOBILEAPI;
import static com.kodiak.common.resources.KnConstants.SUBS_CLIENT_TYPE.THIRDPARTYDISPATCHERCLIENT;
import static com.kodiak.common.resources.KnGeneralUtil.convertBitSetToHexString;
import static com.kodiak.common.resources.KnGeneralUtil.getDetailsFromUserAgent;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Set;
import java.util.BitSet;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Map.Entry;
import com.kodiak.common.commdto.common.*;
import com.kodiak.common.commdto.response.*;
import com.kodiak.common.commdto.response.KnXDMCorpGroupInfoRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpGroupListRespDTO;
import com.kodiak.common.commdto.common.KnXDMCorpContactDTO;
import com.kodiak.common.commdto.common.KnXDMCorpGrpSharedCorpListDTO;
import com.kodiak.common.commdto.common.KnXDMCorpSublistDTO;
import com.kodiak.common.commdto.common.KnXDMCorpGroupDTO;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnDeviceInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnEmergencyDestinationAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupListInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupMemberProp;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpGetRegionsRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpDelegatorTTROUtil;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import org.springframework.http.HttpStatus;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;

import com.kodiak.common.commdto.request.KnXDMTalkGroupInfoDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegatorUtil;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMGroupList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMInfoListDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonActCodeResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonAddlTalkGroupResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonAuthResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonAuthorizedMdnListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCampGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonContactInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorpSubsUserProfileResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDistributionListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonEmergencyAttributesResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonExtSubsListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetSubscFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSharedHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonMailInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonPoCLinkedGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonReverseContactResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSublistDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSublistInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSublistListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSubsDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSubscriberContactInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSubscriberInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonTargetPermissionsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonTempPasswordResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonUserEmergDestReponse;
import com.kodiak.microservices.platform.logger.KnLogger;


import static com.kodiak.common.resources.KnConstants.ENABLED;


/**
 * ************************************************************************
 * <p>
 * File name:  KnReqResPopulationUtil.java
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


public class KnReqResPopulationUtil {
    private static final KnLogger knLogger = KnLogger.getLogger(KnReqResPopulationUtil.class);

    private static KnReqResPopulationUtil instance;
    private KnCorpDelegatorUtil util;
    private KnActivationUtil activationUtil;
    private KnKmsUtil kmsUtil;

    private KnCorpDelegatorTTROUtil corpDelegatorTTROUtil;

    public static KnReqResPopulationUtil getInstance() {
        if (instance == null) {
            instance = new KnReqResPopulationUtil();
        }
        knLogger.info("getInstance()", "instance of KnReqResPopulationUtil");
        return instance;
    }

    public KnReqResPopulationUtil() {
        this.corpDelegatorTTROUtil = ApplicationContextProvider.getApplicationContext().getBean(KnCorpDelegatorTTROUtil.class);
    }

    public static KnTransactionInfo transactionInfo(KnJsonTransactionInfo jsonTransactionInfo) {
        final String methodName = "transactionInfo(KnJsonTransactionInfo)";
        KnTransactionInfo txnInfo = new KnTransactionInfo();
        if (jsonTransactionInfo != null) {
            if (null != jsonTransactionInfo.getApplicationId()) {
                txnInfo.setAppId(jsonTransactionInfo.getApplicationId());
            }
            if (null != jsonTransactionInfo.getTransactionId()) {
                txnInfo.setTxnId(jsonTransactionInfo.getTransactionId());
            }
            if (null != jsonTransactionInfo.getVersionId()) {
                txnInfo.setVersionId(jsonTransactionInfo.getVersionId());
            }
            if (null != jsonTransactionInfo.getMasterListVersionId()) {
                txnInfo.setMasterListVersionId(jsonTransactionInfo.getMasterListVersionId());
            }
        }
        knLogger.debug(methodName, "Exit Point :");
        return txnInfo;
    }

    public static KnAuthInfo authInfo(KnJsonAuthInfo jsonAuthInfo) {
        final String methodName = "authInfo(KnJsonAuthInfo)";
        KnAuthInfo authInfo = new KnAuthInfo();
        if (jsonAuthInfo != null) {
            KnJsonClientInfo jsonClientInfo = jsonAuthInfo.getClientInfo();
            KnClientInfo clientInfo = new KnClientInfo();
            if (null != jsonClientInfo.getClientType()) {
                clientInfo.setClientType(jsonClientInfo.getClientType());
            }
            if (null != jsonClientInfo.getProtocolVersion()) {
                clientInfo.setProtocolVersion(jsonClientInfo.getProtocolVersion());
            }
            authInfo.setClientInfo(clientInfo);
        }
        knLogger.debug(methodName, "Exit Point :");
        return authInfo;
    }

    public static KnJsonTransactionInfo transactionInfo(KnTransactionInfo transactionInfo) {
        final String methodName = "transactionInfo(KnTransactionInfo)";
        KnJsonTransactionInfo txnInfo = new KnJsonTransactionInfo();
        if (transactionInfo != null) {
            if (null != transactionInfo.getAppId()) {
                txnInfo.setApplicationId(transactionInfo.getAppId());
            }
            if (null != transactionInfo.getTxnId()) {
                txnInfo.setTransactionId(transactionInfo.getTxnId());
            }
            if (null != transactionInfo.getVersionId()) {
                txnInfo.setVersionId(transactionInfo.getVersionId());
            }
            if (null != transactionInfo.getMasterListVersionId()) {
                txnInfo.setMasterListVersionId(transactionInfo.getMasterListVersionId());
            }
        }
        knLogger.debug(methodName, "Exit Point :");
        return txnInfo;
    }

    public static KnJsonAuthInfo authInfo(KnAuthInfo authInfo) {
        final String methodName = "authInfo(KnAuthInfo)";
        KnJsonAuthInfo jsonAuthInfo = new KnJsonAuthInfo();
        if (authInfo != null) {
            KnClientInfo clientInfo = authInfo.getClientInfo();
            KnJsonClientInfo jsonClientInfo = new KnJsonClientInfo();
            if (null != clientInfo.getClientType()) {
                jsonClientInfo.setClientType(clientInfo.getClientType());
            }
            if (null != clientInfo.getProtocolVersion()) {
                jsonClientInfo.setProtocolVersion(clientInfo.getProtocolVersion());
            }
            jsonAuthInfo.setClientInfo(jsonClientInfo);
        }
        knLogger.debug(methodName, "Exit Point :");
        return jsonAuthInfo;
    }

    public static KnStringArray stringArrayInfo(KnJsonStringArray jsonStringArray) {
        final String methodName = "stringArrayInfo(KnJsonStringArray)";
        KnStringArray stringArrayInfo = null;
        if (jsonStringArray != null && jsonStringArray.getValue() != null) {
            stringArrayInfo = new KnStringArray();
            String[] strArray = new String[jsonStringArray.getValue().length];
            int index = 0;
            for (String str : jsonStringArray.getValue()) {
                strArray[index] = str;
                index++;
            }
            stringArrayInfo.setValue(strArray);
        }
        knLogger.debug(methodName, "Exit Point :");
        return stringArrayInfo;
    }

    public static KnInContextIdInfo inContextIdInfo(KnJsonInContextIdInfo jsonInContextIdInfo) {
        final String methodName = "inContextIdInfo(KnJsonInContextIdInfo)";
        KnInContextIdInfo inContextIdInfo = new KnInContextIdInfo();
        if (jsonInContextIdInfo != null) {
            KnJsonStringArray jsonStringArray = jsonInContextIdInfo.getInContextIdList();
            KnStringArray stringArrayInfo = new KnStringArray();
            if (jsonStringArray != null && jsonStringArray.getValue() != null) {
                String[] strArray = new String[jsonStringArray.getValue().length];
                int index = 0;
                for (String str : jsonStringArray.getValue()) {
                    strArray[index] = str;
                    index++;
                }
                stringArrayInfo.setValue(strArray);
            }
            inContextIdInfo.setInContextIdList(stringArrayInfo);
            inContextIdInfo.setIdType(jsonInContextIdInfo.getIdType());
            knLogger.debug(methodName, "Exit Point :");
        }
        return inContextIdInfo;
    }


    public static KnExtSubsList extSubsList(KnJsonExtSubsList jsonExtSubsList) {
        final String methodName = "extSubsList(KnJsonExtSubsList)";
        KnExtSubsList extSubsList = new KnExtSubsList();
        if (jsonExtSubsList != null) {
            KnJsonExtSubs[] jsonStringArray = jsonExtSubsList.getExtSubs();
            KnExtSubs[] strArray = new KnExtSubs[jsonStringArray.length];
            int index = 0;
            for (KnJsonExtSubs str : jsonStringArray) {
                KnExtSubs extSubs = new KnExtSubs();
                extSubs.setMdn(str.getMdn());
                extSubs.setAliasMdn(str.getAliasMdn());
                extSubs.setUserId(str.getUserId());
                extSubs.setName(str.getName());
                extSubs.setSubsType(str.getSubsType());
                strArray[index] = extSubs;
                index++;
            }
            extSubsList.setExtSubs(strArray);
            knLogger.debug(methodName, "Exit Point :");
        }
        return extSubsList;
    }

    public static KnSubsFeatureInfo modifySubsFeatureInfo(KnJsonSubsFeatureInfo subsFeatureInfo) {
        final String methodName = "modifySubsFeatureInfo(KnJsonSubsFeatureInfo)";
        KnSubsFeatureInfo subsInfo = new KnSubsFeatureInfo();
        if (subsFeatureInfo != null) {
            if (null != subsFeatureInfo.getTgScanningClientFeaturebit()) {
                subsInfo.setTgScanningClientFeaturebit(subsFeatureInfo.getTgScanningClientFeaturebit());
            }
        }
        knLogger.debug(methodName, "Exit Point :");
        return subsInfo;
    }

    public static KnSubscrCorpAdminFSList subsInfoList(KnJsonSubscrCorpAdminFSList subsFeatureInfo) {
        final String methodName = "subsInfoList(KnJsonSubscrCorpAdminFSList)";
        KnSubscrCorpAdminFSList corpAdminFSList = new KnSubscrCorpAdminFSList();
        if (subsFeatureInfo != null) {
            List<KnJsonSubscrCorpAdminFS> subscrCorpAdminFSList = subsFeatureInfo.getSubsFeatureInfo();
            List<KnSubscrCorpAdminFS> subscCorpAdminFSList = new ArrayList<>();
            KnSubscrCorpAdminFS subscrCorpAdminFS = null;
            for (KnJsonSubscrCorpAdminFS corpAdminFS : subscrCorpAdminFSList) {
                subscrCorpAdminFS = new KnSubscrCorpAdminFS();
                KnJsonCorpAdminFS corpAdminFS1 = corpAdminFS.getcAdminFS();
                KnCorpAdminFS adminFS = new KnCorpAdminFS();
                if (null != corpAdminFS1.getBrdcrmb()) {
                    adminFS.setBrdcrmb(corpAdminFS1.getBrdcrmb());
                }
                if (null != corpAdminFS1.getGeofnc()) {
                    adminFS.setGeofnc(corpAdminFS1.getGeofnc());
                }
                if (null != corpAdminFS1.getPtloc()) {
                    adminFS.setPtloc(corpAdminFS1.getPtloc());
                }
                if (null != corpAdminFS1.getPtmd()) {
                    adminFS.setPtmd(corpAdminFS1.getPtmd());
                }
                if (null != corpAdminFS1.getPtx()) {
                    adminFS.setPtx(corpAdminFS1.getPtx());
                }
                if (null != corpAdminFS1.getTgsclnt()) {
                    adminFS.setTgsclnt(corpAdminFS1.getTgsclnt());
                }
                if (null != corpAdminFS1.getGeofnc()) {
                    adminFS.setGeofnc(corpAdminFS1.getGeofnc());
                }
                if (null != corpAdminFS1.getAmbientListening()) {
                    adminFS.setAmbientListening(corpAdminFS1.getAmbientListening());
                }
                if (null != corpAdminFS1.getDiscreteListening()) {
                    adminFS.setDiscreteListening(corpAdminFS1.getDiscreteListening());
                }
                if (null != corpAdminFS1.getUserCheck()) {
                    adminFS.setUserCheck(corpAdminFS1.getUserCheck());
                }
                if (null != corpAdminFS1.getUserEnable()) {
                    adminFS.setUserEnable(corpAdminFS1.getUserEnable());
                }
                if (null != corpAdminFS1.getLocPublish()) {
                    adminFS.setLocPublish(corpAdminFS1.getLocPublish());
                }
                if (null != corpAdminFS1.getMcVideoTx()) {
                    adminFS.setMcVideoTx(corpAdminFS1.getMcVideoTx());
                }
                if (null != corpAdminFS1.getMcVideoRx()) {
                    adminFS.setMcVideoRx(corpAdminFS1.getMcVideoRx());
                }
                if (null != corpAdminFS1.getMcVideoGroupRx()) {
                    adminFS.setMcVideoGroupRx(corpAdminFS1.getMcVideoGroupRx());
                }
                if (null != corpAdminFS1.getMcVideoConfirmedPull()) {
                    adminFS.setMcVideoConfirmedPull(corpAdminFS1.getMcVideoConfirmedPull());
                }
                if (null != corpAdminFS1.getMcDevice()) {
                    adminFS.setMcDevice(corpAdminFS1.getMcDevice());
                }
                if (null != corpAdminFS1.getWdsPatching()) {
                    adminFS.setWdsPatching(corpAdminFS1.getWdsPatching());
                }
                if (null != corpAdminFS1.getWdsRecording()) {
                    adminFS.setWdsRecording(corpAdminFS1.getWdsRecording());
                }
                if (null != corpAdminFS1.getPttRecording()) {
                    adminFS.setPttRecording(corpAdminFS1.getPttRecording());
                }
                if (null != corpAdminFS1.getDataRecording()) {
                    adminFS.setDataRecording(corpAdminFS1.getDataRecording());
                }
                if (null != corpAdminFS1.getVideoRecording()) {
                    adminFS.setVideoRecording(corpAdminFS1.getVideoRecording());
                }
                if (null != corpAdminFS1.getSelfDnDPrivilege()) {
                    adminFS.setSelfDnDPrivilege(corpAdminFS1.getSelfDnDPrivilege());
                }
                if (null != corpAdminFS1.getLargeAgencyDispatch()) {
                    adminFS.setLargeAgencyDispatch(corpAdminFS1.getLargeAgencyDispatch());
                }
                subscrCorpAdminFS.setMdn(corpAdminFS.getMdn());
                subscrCorpAdminFS.setcAdminFS(adminFS);
                subscCorpAdminFSList.add(subscrCorpAdminFS);
            }
            corpAdminFSList.setSubsFeatureInfo(subscCorpAdminFSList);
        }
        knLogger.debug(methodName, "Exit Point :");
        return corpAdminFSList;
    }

    public static KnContactList contactListInfo(KnJsonContactList contactList) {
        final String methodName = "contactListInfo(KnJsonContactList)";
        KnContactList contList = new KnContactList();
        if (contactList != null) {
            KnJsonContact[] jsonContacts = contactList.getContact();
            KnContact[] strArray = new KnContact[jsonContacts.length];
            int index = 0;
            for (KnJsonContact str : jsonContacts) {
                KnContact contact = new KnContact();
                if (null != str.getMdn()) {
                    contact.setMdn(str.getMdn());
                }
                if (null != str.getClientType()) {
                    contact.setClientType(str.getClientType());
                }
                if (null != str.getContactType()) {
                    contact.setContactType(str.getContactType());
                }
                if (null != str.getBroadcaster()) {
                    contact.setBroadcaster(str.getBroadcaster());
                }
                if (null != str.getDisplayName()) {
                    contact.setDisplayName(str.getDisplayName());
                }
                if (null != str.getCallPermission()) {
                    contact.setCallPermission(str.getCallPermission());
                }if (null != str.getVideoCallPermission()) {
                    contact.setVideoCallPermission(str.getVideoCallPermission());
                }
                if (null != str.getLocWatcher()) {
                    contact.setLocWatcher(str.getLocWatcher());
                }
                if (null != str.getSupervisor()) {
                    contact.setSupervisor(str.getSupervisor());
                }
                if (null != str.getSupervisor()) {
                    contact.setServiceAuthStatus(str.getServiceAuthStatus());
                }
                if (null != str.getIsOsmAuthorized()) {
                    contact.setIsOsmAuthorized(str.getIsOsmAuthorized());
                }
                if (null != str.getIsOsmAuthorized()) {
                    contact.setIsOsmAuthorized(str.getIsOsmAuthorized());
                }
                if (null != str.getIsOsmAuthorized()) {
                    contact.setIsOsmAuthorized(str.getIsOsmAuthorized());
                }
                strArray[index] = contact;
                index++;
            }
            contList.setContact(strArray);
            knLogger.debug(methodName, "Exit Point :");
        }
        return contList;
    }

    public static KnCampGroupList campGroupListInfo(KnJsonCampGroupList jsonCampGroupList) {
        final String methodName = "campGroupListInfo(KnJsonCampGroupList)";
        KnCampGroupList campGroupList = new KnCampGroupList();
        if (jsonCampGroupList != null) {
            KnJsonCampGroup[] jsonStringArray = jsonCampGroupList.getCampGroup();
            KnCampGroup[] strArray = new KnCampGroup[jsonStringArray.length];
            int index = 0;
            for (KnJsonCampGroup str : jsonStringArray) {
                KnCampGroup campGroup = new KnCampGroup();
                if (null != str.getGroupId()) {
                    campGroup.setGroupId(str.getGroupId());
                }
                if (null != str.getGroupName()) {
                    campGroup.setGroupName(str.getGroupName());
                }
                if (null != str.getChannel()) {
                    campGroup.setChannel(str.getChannel());
                }
                if (null != str.getPriority()) {
                    campGroup.setPriority(str.getPriority());
                }
                strArray[index] = campGroup;
                index++;
            }
            campGroupList.setCampGroup(strArray);
            knLogger.debug(methodName, "Exit Point :");
        }
        return campGroupList;
    }

    public static KnSwitchSubsDetails subsDetailsInfo(KnJsonSubsDetails jsonSwitchSubsDetails) {
        final String methodName = "subsDetailsInfo(KnJsonCampGroupList)";
        KnSwitchSubsDetails switchSubsDetails = new KnSwitchSubsDetails();
        if (jsonSwitchSubsDetails != null) {
            if (null != jsonSwitchSubsDetails.getMdn()) {
                switchSubsDetails.setMdn(jsonSwitchSubsDetails.getMdn());
            }
            if (null != jsonSwitchSubsDetails.getEnablePttRadio()) {
                switchSubsDetails.setEnablePttRadio(jsonSwitchSubsDetails.getEnablePttRadio());
            }
            knLogger.debug(methodName, "Exit Point :");
        }
        return switchSubsDetails;
    }

    public static KnSubsProperty subsProperties(KnJsonSubsProperty jsonSubsProperty) {
        final String methodName = "subsProperties(KnJsonCampGroupList)";
        KnSubsProperty subsProperty = new KnSubsProperty();
        if (jsonSubsProperty != null) {
            if (null != jsonSubsProperty.getDispatchType()) {
                subsProperty.setDispatchType(jsonSubsProperty.getDispatchType());
            }
            if (null != jsonSubsProperty.getSubscriberName()) {
                subsProperty.setSubscriberName(jsonSubsProperty.getSubscriberName());
            }
            if (null != jsonSubsProperty.getSubscriptionType()) {
                subsProperty.setSubscriptionType(jsonSubsProperty.getSubscriptionType());
            }
            if (null != jsonSubsProperty.getServiceAuthStatus()) {
                subsProperty.setServiceAuthStatus(jsonSubsProperty.getServiceAuthStatus());
            }
            subsProperty.setEmail(jsonSubsProperty.getEmail());
            subsProperty.setUserId(jsonSubsProperty.getUserId());
            subsProperty.setAliasMdn(jsonSubsProperty.getAliasMdn());
            subsProperty.setTmpPwdMode(jsonSubsProperty.getTmpPwdMode());
            subsProperty.setSendAccountMail(jsonSubsProperty.getSendAccountMail());
            knLogger.debug(methodName, "Exit Point :");
        }
        return subsProperty;
    }

    public static KnMcsIds subsProperties(KnJsonMcsIds jsonSubsProperty) {
        final String methodName = "subsProperties(KnJsonMcsIds)";
        KnMcsIds mcsIds = null;
        if (jsonSubsProperty != null) {
            mcsIds = new KnMcsIds();
            if (null != jsonSubsProperty.getMcId()) {
                mcsIds.setMcId(jsonSubsProperty.getMcId());
            }
            if (null != jsonSubsProperty.getMcDataId()) {
                mcsIds.setMcDataId(jsonSubsProperty.getMcDataId());
            }
            if (null != jsonSubsProperty.getMcPttId()) {
                mcsIds.setMcPttId(jsonSubsProperty.getMcPttId());
            }
            if (null != jsonSubsProperty.getMcVideoId()) {
                mcsIds.setMcVideoId(jsonSubsProperty.getMcVideoId());
            }
            knLogger.debug(methodName, "Exit Point :");
        }
        return mcsIds;
    }

    /*public static KnSubsAliasEntities subsAliasEntities(KnJsonSubsAliasEntities jsonSubsAliasEntities) {
        final String methodName = "subsAliasEntities(KnJsonSubsAliasEntities)";
        KnSubsAliasEntities subsAliasEntities = null;
        if (jsonSubsAliasEntities != null) {
            subsAliasEntities = new KnSubsAliasEntities();
            if(null != jsonSubsAliasEntities.getUserId()){
                subsAliasEntities.setUserId(jsonSubsAliasEntities.getUserId());
            }
            if(null != jsonSubsAliasEntities.getAliasMdn()){
                subsAliasEntities.setAliasMdn(jsonSubsAliasEntities.getAliasMdn());
            }
            knLogger.debug(methodName, "Exit Point :");
        }
        return subsAliasEntities;
    }*/

    public static KnTargetMdnPermList targetMdnPermList(KnJsonTargetMdnPermList jsonTargetMdnPermList) {
        final String methodName = "targetMdnPermList(KnJsonTargetMdnPermList)";
        KnTargetMdnPermList targetMdnPermList = new KnTargetMdnPermList();
        if (jsonTargetMdnPermList != null) {
            KnJsonMdnPerm[] jsonStringArray = jsonTargetMdnPermList.getTargetMdnPerms();
            KnMdnPerm[] strArray = new KnMdnPerm[jsonStringArray.length];
            int index = 0;
            for (KnJsonMdnPerm str : jsonStringArray) {
                KnMdnPerm targetMdnPerm = new KnMdnPerm();
                if (null != str.getMdn()) {
                    targetMdnPerm.setMdn(str.getMdn());
                }
                if (null != str.getAmbientListening()) {
                    targetMdnPerm.setAmbientListening(str.getAmbientListening());
                }
                if (null != str.getDiscreteListening()) {
                    targetMdnPerm.setDiscreteListening(str.getDiscreteListening());
                }
                if (null != str.getUserCheck()) {
                    targetMdnPerm.setUserCheck(str.getUserCheck());
                }
                if (null != str.getUserEnable()) {
                    targetMdnPerm.setUserEnable(str.getUserEnable());
                }
                if (null != str.getRemoteEmergPermission()) {
                    targetMdnPerm.setRemoteEmergencyPermission(str.getRemoteEmergPermission());
                }
                if (null != str.getMcVideoUnConfirmedPull()) {
                    targetMdnPerm.setMcVideoUnConfirmedPull(str.getMcVideoUnConfirmedPull());
                }
                if (null != str.getCommonContact()) {
                    targetMdnPerm.setCommonContact(str.getCommonContact());
                }
                strArray[index] = targetMdnPerm;
                index++;
            }
            targetMdnPermList.setTargetMdnPerms(strArray);
            knLogger.debug(methodName, "Exit Point :");
        }
        return targetMdnPermList;
    }

    public static KnSubsEmergencyAttributes subsEmergencyAttributes(KnJsonSubsEmergencyAttributes jsonSubsEmergencyAttributes) {
        final String methodName = "subsEmergencyAttributes(KnJsonSubsEmergencyAttributes)";
        KnSubsEmergencyAttributes subsEmergencyAttributes = new KnSubsEmergencyAttributes();
        if (jsonSubsEmergencyAttributes != null) {
            KnJsonEmergencyDestinationAttributes jsonEmergencyDestinationAttributes = jsonSubsEmergencyAttributes.getEmergDestAttributes();
            KnEmergencyDestinationAttributes emergencyDestinationAttributes = new KnEmergencyDestinationAttributes();
            if (jsonEmergencyDestinationAttributes != null) {
                KnJsonEmergencyDestination jsonEmergencyDestination = jsonEmergencyDestinationAttributes.getEmergDestination();
                if (jsonEmergencyDestination != null) {
                    KnEmergencyDestination emergencyDestination = new KnEmergencyDestination();
                    emergencyDestination.setPriDestination(jsonEmergencyDestination.getPriDestination());
                    emergencyDestination.setSecDestination(jsonEmergencyDestination.getSecDestination());
                    emergencyDestinationAttributes.setEmergDestination(emergencyDestination);
                }
                if (null != jsonEmergencyDestinationAttributes.getEmergDestType()) {
                    emergencyDestinationAttributes.setEmergDestType(jsonEmergencyDestinationAttributes.getEmergDestType());
                }
            }
            subsEmergencyAttributes.setEmergDestAttributes(emergencyDestinationAttributes);
            if (null != jsonSubsEmergencyAttributes.getEmergInitPermission()) {
                subsEmergencyAttributes.setEmergInitPermission(jsonSubsEmergencyAttributes.getEmergInitPermission());
            }
            if (null != jsonSubsEmergencyAttributes.getEmergCallType()) {
                subsEmergencyAttributes.setEmergCallType(jsonSubsEmergencyAttributes.getEmergCallType());
            }
            if (null != jsonSubsEmergencyAttributes.getEmergCancelPermission()) {
                subsEmergencyAttributes.setEmergCancelPermission(jsonSubsEmergencyAttributes.getEmergCancelPermission());
            }
            if (null != jsonSubsEmergencyAttributes.getEmergLMRBehavior()) {
                subsEmergencyAttributes.setEmergLMRBehavior(jsonSubsEmergencyAttributes.getEmergLMRBehavior());
            }
            if (null != jsonSubsEmergencyAttributes.getEmergOriginBitSet()) {
                subsEmergencyAttributes.setEmergOriginBitSet(jsonSubsEmergencyAttributes.getEmergOriginBitSet());
            }
            if (null != jsonSubsEmergencyAttributes.getEmergTermBitSet()) {
                subsEmergencyAttributes.setEmergTermBitSet(jsonSubsEmergencyAttributes.getEmergTermBitSet());
            }
            if (null != jsonSubsEmergencyAttributes.getEmergConfigTimer()) {
                subsEmergencyAttributes.setEmergConfigTimer(jsonSubsEmergencyAttributes.getEmergConfigTimer());
            }
            knLogger.debug(methodName, "Exit Point :");
        }
        return subsEmergencyAttributes;
    }

    public static KnAddlTalkGroupList tgListInfo(KnJsonAddlTalkGroupList jsonExtSubsList) {
        final String methodName = "tgListInfo(KnJsonAddlTalkGroupList)";
        KnAddlTalkGroupList addlTalkGroupList = new KnAddlTalkGroupList();
        if (jsonExtSubsList != null) {
            KnJsonAddlTalkGroup[] jsonStringArray = jsonExtSubsList.getAddlTalkGroup();
            KnAddlTalkGroup[] strArray = new KnAddlTalkGroup[jsonStringArray.length];
            int index = 0;
            for (KnJsonAddlTalkGroup str : jsonStringArray) {
                KnAddlTalkGroup addlTalkGroup = new KnAddlTalkGroup();
                addlTalkGroup.setGroupId(str.getGroupId());
                addlTalkGroup.setZoneId(str.getZoneId());
                addlTalkGroup.setZoneName(str.getZoneName());
                addlTalkGroup.setChannelId(str.getChannelId());
                strArray[index] = addlTalkGroup;
                index++;
            }
            addlTalkGroupList.setAddlTalkGroup(strArray);
            knLogger.debug(methodName, "Exit Point :");
        }
        return addlTalkGroupList;
    }

    public static KnAddlTalkGroups addlTalkGroups(List<KnJsonAddlTalkGroup> addlTalkGroups) {
        final String methodName = "addlTalkGroups(KnJsonAddlTalkGroupList)";
        KnAddlTalkGroups addlTalkGroupList = null;
        if (addlTalkGroups != null) {
            addlTalkGroupList = new KnAddlTalkGroups();
            KnAddlTalkGroup[] strArray = new KnAddlTalkGroup[addlTalkGroups.size()];
            int index = 0;
            for (KnJsonAddlTalkGroup str : addlTalkGroups) {
                KnAddlTalkGroup addlTalkGroup = new KnAddlTalkGroup();
                addlTalkGroup.setGroupId(str.getGroupId());
                addlTalkGroup.setZoneId(str.getZoneId());
                addlTalkGroup.setZoneName(str.getZoneName());
                addlTalkGroup.setChannelId(str.getChannelId());
                addlTalkGroup.setPriority(str.getPriority());
                strArray[index] = addlTalkGroup;
                index++;
            }
            addlTalkGroupList.setAddlTalkGroup(strArray);
            knLogger.debug(methodName, "Exit Point :");
        }
        return addlTalkGroupList;
    }

    public ICorpResponseDTO masterListResponsePopulation(Object obj, KnCorpDelegatorUtil util, Integer
            filterType, int customApiCall, KnTransactionInfo transactionInfo) throws KnCorpDelegationException {
        final String methodName = "masterListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonSubscriberInfoListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null   - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpContactListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpContactListRespDTO xdmResp = (KnXDMCorpContactListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                //Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpContactDTO> xdmContactList = xdmResp.getContactInfoList();
                if (xdmContactList != null) {
                    KnJsonSubscriberInfoList contactInfoList = new KnJsonSubscriberInfoList();
                    KnJsonPackageInfo packageInfo;
                    KnJsonAddonPackageInfo addonPackageInfo;
                    KnJsonSubscriberInfo[] contactArr = new KnJsonSubscriberInfo[xdmContactList.size()];
                    int i = 0;
                    for (KnXDMCorpContactDTO xdmContact : xdmContactList) {
                        KnJsonSubscriberInfo contact = new KnJsonSubscriberInfo();
                        contact.setMdn(xdmContact.getMdn());
                        contact.setDisplayName(xdmContact.getName());
                        contact.setSubscriberType(xdmContact.getContactType());
                        contact.setSubscriberFeatureSet(xdmContact.getSubscriberFs2());
                        String serviceAuthStatus = xdmContact.getServiceAuthStatus();
                        contact.setVendorID(xdmContact.getTpAccount());
                        contact.setUserID(xdmContact.getTpUser());
                        if (xdmContact.getUserId() != null) contact.setSubsUserID(xdmContact.getUserId().toLowerCase());
                        if (xdmContact.getDispatchType() == KnConstants.DISPATCH_TYPE) {
                            contact.setDispatchType(String.valueOf(xdmContact.getDispatchType()));
                        }
                        contact.setAliasMdn(xdmContact.getAliasMdn());
                        contact.setLicenseType(String.valueOf(xdmContact.getLicenseType()));
                        Map<String, Object> customMap = xdmContact.getCustomMap();
                        KnJsonAddlSubscrInfo addlSubscrInfo = new KnJsonAddlSubscrInfo();
                        List<KnJsonCustomData> customDataList = new ArrayList<>();
                        if (customMap != null) {
                            Set<Entry<String, Object>> customEntrySet = customMap.entrySet();

                            Iterator<Entry<String, Object>> custEntryItr = customEntrySet.iterator();
                            while (custEntryItr.hasNext()) {
                                Entry<String, Object> custEntry = custEntryItr.next();
                                KnJsonCustomData data = new KnJsonCustomData();
                                data.setKey(custEntry.getKey());
                                data.setValue((String) custEntry.getValue());
                                customDataList.add(data);

                                addlSubscrInfo.setCustomData(customDataList);
                                contact.setAddlSubscriberInfo(addlSubscrInfo);
                            }
                        }
                        if (!serviceAuthStatus.equalsIgnoreCase(INVALID_SERVICE_AUTH_STATUS)) {
                            contact.setServiceAuthStatus(serviceAuthStatus);
                        }
                        contact.setContactCount(String.valueOf(xdmContact.getContactCount()));

                        contact.setActivationCode(xdmContact.getActivationCode());
                        contact.setActivationTimestamp(xdmContact.getActivationTimestamp());
                        contact.setClientType(String.valueOf(xdmContact.getClientType()));
                        contact.setExpiryTimestamp(xdmContact.getExpiryTime());
                        contact.setBroadcaster(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmContact.getActiveFs2(),
                                KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value()) ? KnConstants.ENABLED : KnConstants.DISABLED));
                        boolean interOpFlag = Boolean.FALSE;
                        boolean dataInterOp = Boolean.FALSE;
                        if (null != xdmContact.getSubscriberFs2()) {
                            interOpFlag = KnGeneralUtil.getFeatureBitValue(xdmContact.getSubscriberFs2(), KnConstants.FEATURE_SET.INTEROPFEATURE.value());
                            dataInterOp = KnGeneralUtil.getFeatureBitValue(xdmContact.getSubscriberFs2(), KnConstants.FEATURE_SET.DATAINTEROP.value());
                            contact.setBroadcaster(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmContact.getSubscriberFs2(),
                                    KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value()) ? KnConstants.ENABLED : KnConstants.DISABLED));
                        }
                        if (interOpFlag || dataInterOp) {
                            contact.setInterOpFeature(String.valueOf(KnConstants.ENABLED));
                        }
                       /* if (customApiCall == 1) {
                            contact.setParentId(xdmContact.getParentId());
                        }*/
                        contact.setMaxContactsLimitFlag("-1");
                        contact.setMcpttCompliance(String.valueOf(xdmContact.getMcpttCompliance()));
                        if (xdmContact.getCameraTypeExtM() != null) {
                            contact.setCameraType(String.valueOf(xdmContact.getCameraTypeExtM()));
                        }
                        if(xdmContact.getMcpttId() != null){
                            contact.setMcpttId(xdmContact.getMcpttId());
                        }
                        if(xdmContact.getDeviceId() != null){
                            contact.setDeviceId(xdmContact.getDeviceId());
                        }
                        if(xdmContact.getBillingMDN() != null){
                            contact.setBillingMDN(xdmContact.getBillingMDN());
                        }
                        contact.setExtGatewayId(xdmContact.getExtGatewayId());
                        if (null != xdmContact.getPackageInfo()) {
                            packageInfo = new KnJsonPackageInfo();
                            packageInfo.setTierPkgId((String) xdmContact.getPackageInfo().get("tierPackage"));
                            List<String> addonPkgList = (List<String>) xdmContact.getPackageInfo().get("addOnPackage");
                            String addonPkgs[] = addonPkgList.toArray(new String[addonPkgList.size()]);
                            addonPackageInfo = new KnJsonAddonPackageInfo();
                            addonPackageInfo.setType(addonPkgs);
                            packageInfo.setAddOnPkgId(addonPackageInfo);
                            contact.setPackageInfo(packageInfo);
                        }
                        contactArr[i++] = contact;
                    }
                    contactInfoList.setSubscriberInfo(contactArr);
                    transactionInfo.setVersionId(xdmResp.getEtag());
                    resp.setSubsInfoList(contactInfoList);
                }

                List<KnExternalSubsDetailsDTO> extCntList = xdmResp.getExtSubsList();
                if (extCntList != null) {
                    KnJsonExtSubsList extSubsList = new KnJsonExtSubsList();
                    KnJsonExtSubs[] extSubs = new KnJsonExtSubs[extCntList.size()];
                    int j = 0;
                    for (KnExternalSubsDetailsDTO extCnt : extCntList) {
                        KnJsonExtSubs contact = new KnJsonExtSubs();
                        contact.setMdn(extCnt.getMdn());
                        contact.setName(extCnt.getName());
                        contact.setSubsType(String.valueOf(extCnt.getType()));
                        extSubs[j++] = contact;
                    }
                    extSubsList.setExtSubs(extSubs);
                    resp.setExtSubsList(extSubsList);
                }

                if (filterType != 0) {
                    int count = xdmResp.getCount();
                    resp.setCount(String.valueOf(count));
                }
                if (customApiCall == 1) {
                    // set custom response parameters
                    Map<String, Object> customMap = xdmResp.getCustomParamMap();
                    if (customMap != null) {
                        KnJsonIdDetailsList idDetailsList = new KnJsonIdDetailsList();
                        KnIdDetailsListDTO idDetailsListDTO = null;
                        KnJsonInContextIdInfo inContextIdInfo = new KnJsonInContextIdInfo();
                        idDetailsListDTO = (KnIdDetailsListDTO) customMap.get(KnConstants.IDDETAILSLIST);
                        knLogger.debug(methodName, "idDetailsListDTO - ", idDetailsListDTO);
                        if (idDetailsListDTO != null) {
                            idDetailsList = util.prepareIdDetailsListForRest(idDetailsListDTO, null);
                            knLogger.debug(methodName, "idDetailsList - ", idDetailsList);
                        }
                        String respIdType = (String) customMap.get(KnConstants.IDTYPE);
                        knLogger.debug(methodName, "respIdType - ", respIdType);
                        @SuppressWarnings("unchecked")
                        Collection<String> inContextIdList = (Collection<String>) customMap.get(KnConstants.INCONTEXTIDLIST);
                        knLogger.debug(methodName, "inContextIdList - ", inContextIdList);
                        KnJsonStringArray inContextIdListArray = new KnJsonStringArray();
                        // todo remove if
                        if (inContextIdList != null) {
                            String[] strArray = new String[inContextIdList.size()];
                            int index = 0;
                            for (String str : inContextIdList) {
                                strArray[index] = str;
                                index++;
                            }
                            inContextIdListArray.setValue(strArray);
                        }
                        inContextIdInfo.setInContextIdList(inContextIdListArray);
                        inContextIdInfo.setIdType(respIdType);
                        resp.setIdDetailsList(idDetailsList);
                        resp.setInContextIdInfo(inContextIdInfo);
                    }
                }
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO generateActivationCodeResponsePopulation(Object obj, KnCorpDelegatorUtil util,
                                                                     KnActivationUtil activationUtil, String mdn)
            throws KnCorpDelegationException, KnDAOException {
        final String methodName = "generateActivationCodeResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.activationUtil = activationUtil;
        this.util = util;
        ICorpResponseDTO resp = new KnJsonActCodeResponse();
        knLogger.info(methodName, "Recieved XDM Server SUccess response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                //Success - populateXdmResp xdm success
                int clientType = xdmResp.getClientType();
                String name = xdmResp.getSubscrName();
                int pamAccId = xdmResp.getpAMEmailAccId();
                knLogger.debug(methodName, "clientType received - ", clientType);
                int messageId = 0;
                if (pamAccId != 0) {
                    if (clientType == CLIENT_TYPE_WI_FI_ONLY) {
                        messageId = MESSAGE_ID_WI_FI_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_DISPATCH_CLIENT) {
                        messageId = MESSAGE_ID_DISPATCH_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_DESKTOP_CLIENT) {
                        messageId = MESSAGE_ID_DESKTOP_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_3RD_PARTY_POC) {
                        messageId = MESSAGE_ID_3RD_PARTY_POC_CLIENT_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT) {
                        messageId = MESSAGE_ID_CROSS_CARRIER_PTTCLIENT_WITH_PSEUDOMDN;
                    } else if (clientType == MOBILEAPI.value()) {
                        messageId = MESSAGE_ID_MOBILE_API_CLIENT_FOR_PSEUDOMDN;
                    } else if (clientType == THIRDPARTYDISPATCHERCLIENT.value()) {
                        messageId = MESSAGE_ID_THIRD_PARTY_DISPATCHER_CLIENT_FOR_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_HANDSET) {
                        messageId = MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER) {
                        messageId = MMESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_WIFI_ONLY) {
                        messageId = MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT_WITH_PSEUDOMDN;
                    }
                } else {
                    if (clientType == CLIENT_TYPE_DESKTOP_CLIENT) {
                        messageId = MESSAGE_ID_DESKTOP_CLIENT;
                    } else if (clientType == CLIENT_TYPE_DISPATCH_CLIENT) {
                        messageId = MESSAGE_ID_DISPATCH_CLIENT;
                    } else if (clientType == CLIENT_TYPE_WI_FI_ONLY) {
                        messageId = MESSAGE_ID_WI_FI_ONLY;
                    } else if (clientType == CLIENT_TYPE_HANDSET_ONLY) {
                        messageId = MESSAGE_ID_HANDSET_ONLY;
                    } else if (clientType == CLIENT_TYPE_INTEROP_ONLY) {
                        messageId = MESSAGE_ID_INTER_OP_ONLY;
                    } else if (clientType == CLIENT_TYPE_3RD_PARTY_POC) {
                        messageId = MESSAGE_ID_3RD_PARTY_POC_CLIENT;
                    } else if (clientType == MOBILEAPI.value()) {
                        messageId = MESSAGE_ID_MOBILE_API_CLIENT_FOR_IDS;
                    } else if (clientType == THIRDPARTYDISPATCHERCLIENT.value()) {
                        messageId = MESSAGE_ID_THIRD_PARTY_DISPATCHER;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_HANDSET) {
                        messageId = MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER) {
                        messageId = MESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_WIFI_ONLY) {
                        messageId = MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT;
                    } else if (clientType == CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT) {
                        messageId = MESSAGE_ID_PTT_CROSS_CARRIER_PTTCLIENT;
                    }
                }
                Map<String, Object> customRespMap = xdmResp.getCustomParamMap();
                knLogger.debug(methodName, "customRespMap - ", customRespMap);

                if (customRespMap != null) {
                    String firstName = (String) customRespMap.get(KnConstants.SUBSCR_FIRST_NAME);
                    String lastName = (String) customRespMap.get(KnConstants.SUBSCR_LAST_NAME);
                    resp.setFirstName(firstName);
                    resp.setLastName(lastName);
                }
                knLogger.debug(methodName, "messageId - ", messageId);
                String subscriberEmail = xdmResp.getMailInfoDTO().getTo();
                knLogger.debug(methodName, "subscriberEmail - ", KnGDPRTemplate.email(subscriberEmail));
                String activationCode = xdmResp.getActivationCode();
                knLogger.debug(methodName, "activationCode - ", activationCode);

                knLogger.debug(methodName, "name - ", name);
                KnMailInfo mailInfo = activationUtil.getMailInfo(messageId);
                knLogger.debug(methodName, "mailInfo - ", mailInfo);

                Collection<String> emailParamTagList = KnGeneralUtil.getParamTagForMsgId();
                knLogger.debug(methodName, "emailParamTagList - ", emailParamTagList);
                String expiryTimestamp = xdmResp.getExpiryTimestamp();
                knLogger.debug(methodName, "expiryTimestamp  - ", expiryTimestamp);
                Map<String, String> paramTagValueMap = activationUtil.populateParamTagValue(emailParamTagList, activationCode,
                        mdn, name, Long.parseLong(expiryTimestamp));
                String properBody = activationUtil.prepareEmailBody(mailInfo.getBody(), paramTagValueMap);
                String properSubject = activationUtil.prepareEmailSubject(mailInfo.getSubject(), paramTagValueMap);
                knLogger.debug(methodName, "properBody - ", properBody);
                knLogger.debug(methodName, "properSubject - ", properSubject);
                mailInfo.setBody(properBody);
                mailInfo.setSubject(properSubject);
                mailInfo.setTo(subscriberEmail);
                knLogger.debug(methodName, "mailInfo 11 - ", mailInfo);
                String activationTimestamp = xdmResp.getActivationTimestamp();
                knLogger.debug(methodName, "activationTimestamp - ", activationTimestamp);
                resp.setActivationCode(activationCode);
                resp.setMailInfo(xmlToJsonMailInfo(mailInfo));
                resp.setActivationTimestamp(activationTimestamp);
                resp.setExpiryTimestamp(expiryTimestamp);
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public KnJsonMailInfo xmlToJsonMailInfo(KnMailInfo mailInfo) {
        final String methodName = "xmlToJsonMailInfo(KnMailInfo)";
        KnJsonMailInfo jsonMailInfo = new KnJsonMailInfo();
        if (mailInfo != null) {
            jsonMailInfo.setBcc(mailInfo.getBcc());
            jsonMailInfo.setBody(mailInfo.getBody());
            jsonMailInfo.setCc(mailInfo.getCc());
            jsonMailInfo.setFrom(mailInfo.getFrom());
            jsonMailInfo.setSubject(mailInfo.getSubject());
            jsonMailInfo.setTo(mailInfo.getTo());
            knLogger.debug(methodName, "Exit Point :");
        }
        return jsonMailInfo;
    }


    public static KnMailInfo jsonToXmlMailInfo(KnJsonMailInfo mailInfo) {
        final String methodName = "jsonToXmlMailInfo(KnJsonMailInfo)";
        KnMailInfo xmlMailInfo = new KnMailInfo();
        if (mailInfo != null) {
            xmlMailInfo.setBcc(mailInfo.getBcc());
            xmlMailInfo.setBody(mailInfo.getBody());
            xmlMailInfo.setCc(mailInfo.getCc());
            xmlMailInfo.setFrom(mailInfo.getFrom());
            xmlMailInfo.setSubject(mailInfo.getSubject());
            xmlMailInfo.setTo(mailInfo.getTo());
            knLogger.debug(methodName, "Exit Point :");
        }
        return xmlMailInfo;
    }

    public ICorpResponseDTO generateActivationCodesResponsePopulation(Object obj, KnCorpDelegatorUtil util,
                                                                      KnActivationUtil activationUtil)
            throws KnCorpDelegationException, KnDAOException {
        final String methodName = "generateActivationCodesResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.activationUtil = activationUtil;
        this.util = util;
        ICorpResponseDTO resp = new KnJsonActCodeListResponse();
        knLogger.info(methodName, "Recieved XDM Server SUccess response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            knLogger.info(methodName, "xdmStatus - ", xdmStatus);
            if (xdmStatus == 0) {
                //Success - populateXdmResp xdm success

                Collection<KnXDMCorpActivationDTO> activationCodeDetails = xdmResp.getActCodeList();
                knLogger.debug(methodName, "activationCodeDetails - ", activationCodeDetails);
                if (activationCodeDetails != null && !activationCodeDetails.isEmpty()) {
                    KnJsonActivationCodeInfo[] actCodeArr = new KnJsonActivationCodeInfo[activationCodeDetails.size()];
                    int i = 0;
                    for (KnXDMCorpActivationDTO corpActDTO : activationCodeDetails) {
                        KnJsonActivationCodeInfo actCode = new KnJsonActivationCodeInfo();
                        actCode.setActivationCode(corpActDTO.getActivationCode());
                        actCode.setMdn(corpActDTO.getMdn());
                        actCode.setActivationTimestamp(corpActDTO.getActivationTimestamp());
                        actCode.setExpiryTimestamp(corpActDTO.getExpiryTimestamp());
                        actCodeArr[i++] = actCode;
                    }
                    KnJsonActivationCodeList activationCodeList = new KnJsonActivationCodeList();
                    activationCodeList.setActivationCodeInfo(actCodeArr);
                    resp.setActivationCodeList(activationCodeList);
                }
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getMailInfoResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnActivationUtil activationUtil,
                                                          String mdn, KnStringArray mdnList)
            throws KnCorpDelegationException, KnDAOException {
        final String methodName = "getMailInfoResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.activationUtil = activationUtil;
        this.util = util;
        ICorpResponseDTO resp = new KnJsonMailInfoResponse();
        knLogger.info(methodName, "Recieved XDM Server SUccess response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
            //resp.set

            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                //Success - populateXdmResp xdm success
                int clientType = xdmResp.getClientType();
                String name = xdmResp.getSubscrName();
                int pamAccId = xdmResp.getpAMEmailAccId();
                knLogger.debug(methodName, "clientType received - ", clientType);
                int messageId = 0;
                if (pamAccId != 0) {
                    if (clientType == CLIENT_TYPE_WI_FI_ONLY) {
                        messageId = MESSAGE_ID_WI_FI_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_DISPATCH_CLIENT) {
                        messageId = MESSAGE_ID_DISPATCH_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_DESKTOP_CLIENT) {
                        messageId = MESSAGE_ID_DESKTOP_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_3RD_PARTY_POC) {
                        messageId = MESSAGE_ID_3RD_PARTY_POC_CLIENT_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT) {
                        messageId = MESSAGE_ID_CROSS_CARRIER_PTTCLIENT_WITH_PSEUDOMDN;
                    } else if (clientType == MOBILEAPI.value()) {
                        messageId = MESSAGE_ID_MOBILE_API_CLIENT_FOR_PSEUDOMDN;
                    } else if (clientType == THIRDPARTYDISPATCHERCLIENT.value()) {
                        messageId = MESSAGE_ID_THIRD_PARTY_DISPATCHER_CLIENT_FOR_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_HANDSET) {
                        messageId = MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER) {
                        messageId = MMESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT_WITH_PSEUDOMDN;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_WIFI_ONLY) {
                        messageId = MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT_WITH_PSEUDOMDN;
                    }
                } else {
                    if (clientType == CLIENT_TYPE_DESKTOP_CLIENT) {
                        messageId = MESSAGE_ID_DESKTOP_CLIENT;
                    } else if (clientType == CLIENT_TYPE_DISPATCH_CLIENT) {
                        messageId = MESSAGE_ID_DISPATCH_CLIENT;
                    } else if (clientType == CLIENT_TYPE_WI_FI_ONLY) {
                        messageId = MESSAGE_ID_WI_FI_ONLY;
                    } else if (clientType == CLIENT_TYPE_HANDSET_ONLY) {
                        messageId = MESSAGE_ID_HANDSET_ONLY;
                    } else if (clientType == CLIENT_TYPE_INTEROP_ONLY) {
                        messageId = MESSAGE_ID_INTER_OP_ONLY;
                    } else if (clientType == CLIENT_TYPE_3RD_PARTY_POC) {
                        messageId = MESSAGE_ID_3RD_PARTY_POC_CLIENT;
                    } else if (clientType == MOBILEAPI.value()) {
                        messageId = MESSAGE_ID_MOBILE_API_CLIENT_FOR_IDS;
                    } else if (clientType == THIRDPARTYDISPATCHERCLIENT.value()) {
                        messageId = MESSAGE_ID_THIRD_PARTY_DISPATCHER;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_HANDSET) {
                        messageId = MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER) {
                        messageId = MESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT;
                    } else if (clientType == CLIENT_TYPE_PTT_RADIO_WIFI_ONLY) {
                        messageId = MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT;
                    } else if (clientType == CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT) {
                        messageId = MESSAGE_ID_PTT_CROSS_CARRIER_PTTCLIENT;
                    }
                }
                Map<String, Object> customRespMap = xdmResp.getCustomParamMap();
                knLogger.debug(methodName, "customRespMap - ", customRespMap);

                if (customRespMap != null) {
                    String firstName = (String) customRespMap.get(KnConstants.SUBSCR_FIRST_NAME);
                    String lastName = (String) customRespMap.get(KnConstants.SUBSCR_LAST_NAME);
                    resp.setFirstName(firstName);
                    resp.setLastName(lastName);
                }
                knLogger.debug(methodName, "messageId - ", messageId);
                String subscriberEmail = xdmResp.getMailInfoDTO().getTo();
                knLogger.debug(methodName, "subscriberEmail - ", KnGDPRTemplate.email(subscriberEmail));
                String activationCode = xdmResp.getActivationCode();
                knLogger.debug(methodName, "activationCode - ", activationCode);
                String expiryTime = xdmResp.getExpiryTimestamp();

                KnMailInfo mailInfo = activationUtil.getMailInfo(messageId);
                knLogger.debug(methodName, "mailInfo - ", mailInfo);

                Collection<String> emailParamTagList = KnGeneralUtil.getParamTagForMsgId();
                knLogger.debug(methodName, "emailParamTagList - ", emailParamTagList);
                Map<String, String> paramTagValueMap = activationUtil.populateParamTagValue(emailParamTagList, activationCode,
                        mdn, name, Long.parseLong(expiryTime));
                String properBody = activationUtil.prepareEmailBody(mailInfo.getBody(), paramTagValueMap);
                String properSubject = activationUtil.prepareEmailSubject(mailInfo.getSubject(), paramTagValueMap);
                knLogger.debug(methodName, "properBody - ", properBody);
                knLogger.debug(methodName, "properSubject - ", properSubject);
                mailInfo.setBody(properBody);
                mailInfo.setSubject(properSubject);
                mailInfo.setTo(subscriberEmail);
                knLogger.debug(methodName, "mailInfo 11 - ", mailInfo);
                resp.setMailInfo(xmlToJsonMailInfo(mailInfo));
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getSubscriberContactListResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException, KnDAOException {
        final String methodName = "getSubscriberContactListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonSubscriberContactInfoListResponse();
        knLogger.info(methodName, "Recieved XDM Server SUccess response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpContactListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpContactListRespDTO xdmResp = (KnXDMCorpContactListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                //Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpContactDTO> xdmContactList = xdmResp.getContactInfoList();
                final int returnedContactCount = (xdmContactList == null) ? 0 : xdmContactList.size();
                final String maxContactsLimitFlag = (xdmResp.getTotalContactsCount() > returnedContactCount) ? "1" : "-1";
                if (xdmContactList != null && !xdmContactList.isEmpty()) {
                    KnJsonContactInfo[] contactArr = new KnJsonContactInfo[xdmContactList.size()];
                    int i = 0;
                    for (KnXDMCorpContactDTO xdmContact : xdmContactList) {
                        KnJsonContactInfo contact = new KnJsonContactInfo();
                        contact.setMdn(xdmContact.getMdn());
                        contact.setDisplayName(xdmContact.getName());
                        if (xdmContact.getClientType() != 0) {
                            contact.setClientType(String.valueOf(xdmContact.getClientType()));
                        }
                        contact.setContactType(xdmContact.getContactType());
                        contact.setClientType(String.valueOf(xdmContact.getClientType()));
                        String serviceAuthStatus = xdmContact.getServiceAuthStatus();
                        if (!serviceAuthStatus.equalsIgnoreCase(INVALID_SERVICE_AUTH_STATUS)) {
                            contact.setServiceAuthStatus(serviceAuthStatus);
                        }
                        if (xdmContact.getContactCount() != 0) {
                            contact.setContactCount(String.valueOf(xdmContact.getContactCount()));
                        }
                        contact.setMaxContactsLimitFlag(maxContactsLimitFlag);
                        contact.setProtocolVersion(String.valueOf(xdmContact.getClientMajorVersion()));
                        contactArr[i++] = contact;
                    }
                    KnJsonContactInfoList contactInfoList = new KnJsonContactInfoList();
                    contactInfoList.setContactInfo(contactArr);
                    resp.setContactInfoList(contactInfoList);
                }
                Collection<KnXDMCorpSublistDTO> xdmSublistList = xdmResp.getSublistLists();
                if (xdmSublistList != null && !xdmSublistList.isEmpty()) {
                    KnJsonSublistInfo[] sublistArr = new KnJsonSublistInfo[xdmSublistList.size()];
                    int j = 0;
                    for (KnXDMCorpSublistDTO xdmSublist : xdmSublistList) {
                        KnJsonSublistInfo sublist = new KnJsonSublistInfo();
                        sublist.setSublistId(xdmSublist.getSublistId());
                        sublist.setSublistName(xdmSublist.getSublistName());
                        sublist.setSublistType(xdmSublist.getSublistType());
                        sublist.setMemberCount(xdmSublist.getMemberCount());
                        if(null != xdmSublist.getUserProfileListType()) {
                            sublist.setUserProfileListType(xdmSublist.getUserProfileListType());
                        }
                        if(null != xdmSublist.getListDistribution()) {
                            sublist.setListDistribution(xdmSublist.getListDistribution());
                        }
                        sublistArr[j++] = sublist;
                    }
                    KnJsonSublistList sublistList = new KnJsonSublistList();
                    sublistList.setSublist(sublistArr);
                    resp.setSublistList(sublistList);
                }
                resp.setTotalContacts(String.valueOf(xdmResp.getTotalContactsCount()));
                resp.setMaxContactsLimitFlag(maxContactsLimitFlag);
                resp.setTotalGroups(String.valueOf(xdmResp.getTotalGroups()));
                resp.setTotalUpms(String.valueOf(xdmResp.getTotalUpms()));
                transactionInfo.setVersionId(xdmResp.getEtag());
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getExternalContactDetailsResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "getExternalContactDetailsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonExtSubsListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }

            if (!(obj instanceof KnXDMCorpContactListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpContactListRespDTO xdmResp = (KnXDMCorpContactListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                //Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);

                Collection<KnXDMCorpContactDTO> xdmContactList = xdmResp.getContactInfoList();
                KnJsonExtSubsList extSubsList = new KnJsonExtSubsList();
                KnJsonExtSubs[] contactArr = new KnJsonExtSubs[xdmContactList.size()];
                int i = 0;
                for (KnXDMCorpContactDTO xdmContact : xdmContactList) {
                    KnJsonExtSubs contact = new KnJsonExtSubs();
                    contact.setMdn(xdmContact.getMdn());
                    contact.setAliasMdn(xdmContact.getAliasMdn());
                    if (xdmContact.getUserId() != null) contact.setUserId(xdmContact.getUserId().toLowerCase());
                    contact.setName(xdmContact.getName());
                    contact.setSubsType(String.valueOf(xdmContact.getSubsType()));
                    contactArr[i++] = contact;
                }
                extSubsList.setExtSubs(contactArr);
                transactionInfo.setVersionId(xdmResp.getEtag());
                resp.setExtSubsList(extSubsList);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getSpecificContactListResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "getSpecificContactListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonContactInfoListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpContactListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpContactListRespDTO xdmResp = (KnXDMCorpContactListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                //Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpContactDTO> xdmContactList = xdmResp.getContactInfoList();
                if (xdmContactList != null && !xdmContactList.isEmpty()) {
                    KnJsonContactInfo[] contactArr = new KnJsonContactInfo[xdmContactList.size()];
                    int i = 0;
                    for (KnXDMCorpContactDTO xdmContact : xdmContactList) {
                        KnJsonContactInfo contact = new KnJsonContactInfo();
                        contact.setMdn(xdmContact.getMdn());
                        contact.setDisplayName(xdmContact.getName());
                        if (null != xdmContact.getCommonContact() && xdmContact.getCommonContact().equals(ENABLED)) {
                            contact.setCommonContact(xdmContact.getCommonContact());
                        }
                        //Removed below settings as its not required in trancated view
                        //contact.setContactType(xdmContact.getContactType());
                        //contact.setMaxContactsLimitFlag(xdmContact.getMaxContactsLimitFlag());
                        //contact.setServiceAuthStatus(xdmContact.getServiceAuthStatus());
                        //contact.setClientType(String.valueOf(xdmContact.getClientType()));
                        contactArr[i++] = contact;
                    }
                    KnJsonContactInfoList contactInfoList = new KnJsonContactInfoList();
                    contactInfoList.setContactInfo(contactArr);
                    resp.setContactInfoList(contactInfoList);
                }
                transactionInfo.setVersionId(xdmResp.getEtag());
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getSubsrReverseContactsResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getSubsrReverseContactsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonReverseContactResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnReverseContactResponseDto)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnReverseContactResponseDto xdmResp = (KnReverseContactResponseDto) obj;
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                knLogger.debug(methodName, "Processing XDM Server response - ");
                //Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                List<KnXDMMdnInfoDTO> xdmReversContacts = xdmResp.getReverseContacts();
                if (xdmReversContacts != null) {
                    List<KnJsonMDNInfo> mdnInfos = new ArrayList<>(xdmReversContacts.size());
                    for (KnXDMMdnInfoDTO xdmContact : xdmReversContacts) {
                        KnJsonMDNInfo mdnInfo = new KnJsonMDNInfo();
                        mdnInfo.setMdn(xdmContact.getMdn());
                        mdnInfo.setDisplayName(xdmContact.getName());
                        mdnInfos.add(mdnInfo);
                    }
                    KnJsonMDNInfoList mdnInfoList = new KnJsonMDNInfoList();
                    mdnInfoList.setMdnInfo(mdnInfos);
                    resp.setMdnInfoList(mdnInfoList);
                }
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }


    public ICorpResponseDTO authenticateResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "authenticateResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonAuthResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpProfileInfoRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpProfileInfoRespDTO xdmResp = (KnXDMCorpProfileInfoRespDTO) obj;
            knLogger.info(methodName, "Processing XDM Server response - ", xdmResp);
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                KnJsonCorpProfileInfo profileInfo = new KnJsonCorpProfileInfo();
                profileInfo.setCorpId(xdmResp.getCorpId());
                profileInfo.setExtCorpId(xdmResp.getExtCorpId().trim());
                profileInfo.setMaxContactsPerSubs(xdmResp.getMaxContactsPerSubsc());
                profileInfo.setMaxCorpGroups(xdmResp.getMaxCorpGroups());
                profileInfo.setMaxCorpLists(xdmResp.getMaxCorpLists());
                profileInfo.setMaxMemPerCorpGroup(xdmResp.getMaxMemPerCorpGroup());
                profileInfo.setMaxMemPerCorpList(xdmResp.getMaxMemPerCorpList());
                profileInfo.setMaxExtContactsPerCorp(String.valueOf(xdmResp.getMaxExtContactsPerCorp()));
                // Setting new parameters fro 7.2 release
                profileInfo.setSupervisoryOverrideEnabled(String.valueOf(xdmResp.isSupervisoryOverrideEnabled()));
                profileInfo.setDispatchEnabled(String.valueOf(xdmResp.isDispatchEnabled()));
                profileInfo.setMaxContactsPerRequest(String.valueOf(xdmResp.getMaxContactsPerRequest()));
                profileInfo.setMaxExtSubsPerCorp(String.valueOf(xdmResp.getMaxNniSubscrPerCorp()));
                profileInfo.setExtCorpName(xdmResp.getCorpName());
                profileInfo.setMaxDispatchGroups(String.valueOf(xdmResp.getMaxDispatchGroup()));
                profileInfo.setMaxMemPerDispatchGroup(String.valueOf(xdmResp.getMaxMembersPerDispatchGroup()));

                // Setting new parameters for 8.1.1 release
                profileInfo.setMaxSGPerGrp(String.valueOf(xdmResp.getMaxSGPerGrp()));
                // LMR client type changes
                profileInfo.setPttRadioScanListSize(String.valueOf(xdmResp.getPttRadioScanListSize()));
                profileInfo.setPttRadioChannelListSize(String.valueOf(xdmResp.getPttRadioChannelListSize()));
                profileInfo.setPttRadioDefScanMode(String.valueOf(xdmResp.getPttRadioDefScanMode()));
                Collection<KnDialPlanDTO> dialPlanInfoList = xdmResp.getDialPlanList();
                if (dialPlanInfoList != null && !dialPlanInfoList.isEmpty()) {
                    KnJsonDialPlanList dialPlanList = new KnJsonDialPlanList();
                    KnJsonDialPlanInfo[] dialPlanInfoArray = new KnJsonDialPlanInfo[dialPlanInfoList.size()];
                    int i = 0;
                    for (KnDialPlanDTO dialPlanDTO : dialPlanInfoList) {
                        KnJsonDialPlanInfo dialPlanInfo = new KnJsonDialPlanInfo();
                        dialPlanInfo.setCountryCode(dialPlanDTO.getCountryCode());
                        dialPlanInfo.setIntlPrefix(dialPlanDTO.getInternationalDialPrefix());
                        dialPlanInfo.setNationalPrefix(dialPlanDTO.getNationalDialPrefix());
                        dialPlanInfoArray[i++] = dialPlanInfo;
                    }
                    dialPlanList.setDialPlanInfo(dialPlanInfoArray);
                    profileInfo.setDialPlanList(dialPlanList);
                }
                profileInfo.setInterOpEnabled(String.valueOf(xdmResp.isPocDonorRadioSupport()));
                profileInfo.setRequestThresold(String.valueOf(xdmResp.getMaxSubsAllowedGenActvReq()));
                profileInfo.setTalkGroupEnabled(String.valueOf(xdmResp.isEnableTalkGroup()));
                profileInfo.setStandAlone(String.valueOf(Boolean.FALSE));
                resp.setProfileInfo(profileInfo);
                KnJsonIdDetailsList idDetailsList = new KnJsonIdDetailsList();
                // KnIdDetailsListDTO idDetailsListDTO = new
                // KnIdDetailsListDTO();
                Map<String, Object> customMap = xdmResp.getCustomParamMap();
                if (customMap != null) {
                    KnIdDetailsListDTO idDetailsListDTO = (KnIdDetailsListDTO) customMap.get(KnConstants.IDDETAILSLIST);
                    if (idDetailsListDTO != null) {
                        idDetailsList = util.prepareIdDetailsListForRest(idDetailsListDTO, profileInfo);
                        for (KnIdDetailsDTO idDetails : idDetailsListDTO.getIdDetailsDto()) {
                            if (idDetails.getSegmentIndicator() != null && idDetails.getSegmentIndicator().equals("1")) {
                                if(null!= idDetails.getSegmentIndicator()){
                                    profileInfo.setSegmentIndicator(idDetails.getSegmentIndicator());
                                }
                                break;
                            }
                        }
                    }
                    resp.setIdDetailsList(idDetailsList);
                }
                profileInfo.setHierarchyEnabled(String.valueOf(xdmResp.isHierarchyEnabled()));
                profileInfo.setPriorityRange(String.valueOf(xdmResp.getMaxPriority()));
                profileInfo.setMaxScanListSize(String.valueOf(xdmResp.getMaxScanListSize()));
                profileInfo.setBCGrpEnabled(String.valueOf(xdmResp.isBCGrpEnabled()));
                profileInfo.setMaxMemPerBCGrp(String.valueOf(xdmResp.getMaxMemPerBCGrp()));
                profileInfo.setPocSysId(String.valueOf(xdmResp.getPocSysId()));
                profileInfo.setIsGWEnabled(String.valueOf(xdmResp.isGWEnabled()));
                profileInfo.setAllowSUContact(String.valueOf(xdmResp.getAllowSUContact()));
                profileInfo.setMaxDispatcherMembersPerDispatchGrp(
                        String.valueOf(xdmResp.getMaxDispatchersPerDispatchGrp()));
                profileInfo.setConfigFeatureSet(String.valueOf(xdmResp.getConfigFeatureSet()));
                profileInfo.setMaxLocWatcherPerGrp(String.valueOf(xdmResp.getMaxLocWatcherGrp()));
                profileInfo.setMaxSGPatchPerGrp(String.valueOf(xdmResp.getMaxSGPatchPerGrp()));
                profileInfo.setAddExtContLimit(String.valueOf(xdmResp.getBulkExtContAllowed()));
                profileInfo.setMaxChannelsPerZone(xdmResp.getMaxChannelsPerZone());
                profileInfo.setMaxChannelAllowed(xdmResp.getMaxRadioChannels());
                profileInfo.setMaxZoneAllowed(xdmResp.getMaxZones());
                profileInfo.setMaxLgrGrp(String.valueOf(xdmResp.getMaxLrgGrpPerCorp()));
                profileInfo.setMaxMemPerLrgGrp(String.valueOf(xdmResp.getMaxMemPerLrgGrp()));
                profileInfo.setMaxLgrBCGrp(String.valueOf(xdmResp.getMaxLrgBGrpPerCorp()));
                profileInfo.setMaxMemPerLrgBCGrp(String.valueOf(xdmResp.getMaxMemPerLrgBGrp()));
                profileInfo.setMaxStatusMsgPerOsmList(xdmResp.getMaxStatusMsgPerOsmList());
                profileInfo.setMaxStatusShortTextLength(xdmResp.getMaxStatusShortTextLength());
                profileInfo.setMaxStatusMsgLength(xdmResp.getMaxStatusMsgLength());
                profileInfo.setUpdateCorpAdminFsLimit(xdmResp.getMaxBulkCorpAdminFsUpdateAllowed());
                profileInfo.setMaxUserProfiles(String.valueOf(xdmResp.getMaxUserProfiles()));
                profileInfo.setMaxMemNonAPSubList(String.valueOf(xdmResp.getMaxMemNonAPSubList()));
                profileInfo.setMaxAssignProfiles(String.valueOf(xdmResp.getMaxAssignProfiles()));
                profileInfo.setMaxGrpProfiles(xdmResp.getMaxGrpProfiles());
                profileInfo.setMaxGrpsPerCRIClient(String.valueOf(xdmResp.getMaxGrpsPerCriClient()));
                profileInfo.setMaxCommonContactLisSize(xdmResp.getMaxCommonContactLisSize());
                profileInfo.setMaxCommonContactlistPerSub(xdmResp.getMaxCommonContactlistPerSub());
                profileInfo.setSelfDnDPrivilege(xdmResp.getSelfDnDPrivilege());
                profileInfo.setCatAccessPermSet(xdmResp.getCatAccessPermSet());
                profileInfo.setCatAccessPermUpdateTS(xdmResp.getCatAccessPermUpdateTS());
                profileInfo.setLargeAgencyDispatch(xdmResp.getLargeAgencyDispatch());
                profileInfo.setEmergConfigTimerFeature(xdmResp.getEmergConfigTimerFeature());
            } else {
                knLogger.error(methodName, "Processing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }


    public ICorpResponseDTO getCorpHierarchyResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getCorpHierarchyResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonCorpHierarchyResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            KnXDMCorpContactListRespDTO xdmResp;
            if (!(obj instanceof KnXDMCorpContactListRespDTO)) {
                if (!(obj instanceof KnXDMRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    KnXDMRespDTO corpresp = (KnXDMRespDTO) obj;
                    util.populateFailureDetails((KnStatusInfo) resp, corpresp);
                }
            } else {
                xdmResp = (KnXDMCorpContactListRespDTO) obj;

                knLogger.info(methodName, "Processing XDM Server response - ", xdmResp);
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    // setting the custom response
                    resp.setCorpId(xdmResp.getCorpId());
                    KnJsonIdDetailsList idDetailsList = new KnJsonIdDetailsList();
                    // KnIdDetailsListDTO idDetailsListDTO = new
                    // KnIdDetailsListDTO();
                    Map<String, Object> customMap = xdmResp.getCustomParamMap();
                    if (customMap != null) {
                        KnIdDetailsListDTO idDetailsListDTO = (KnIdDetailsListDTO) customMap
                                .get(KnConstants.IDDETAILSLIST);
                        if (idDetailsListDTO != null) {
                            idDetailsList = util.prepareIdDetailsListForHierarchy(idDetailsListDTO, null);
                        }
                        resp.setIdDetailsList(idDetailsList);
                    }

                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getAllCorpSubscrFeatureSetsResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getAllCorpSubscrFeatureSetsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonGetSubscFSResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (!(obj instanceof KnCorpSubscrFeatureSetRespDto)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnCorpSubscrFeatureSetRespDto xdmResp = (KnCorpSubscrFeatureSetRespDto) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                // data population
                List<KnSubscriberFeatureBitInfo> subscriberFeatureBitInfos = xdmResp.getSubsFeatureInfoList();
                KnJsonSubscriberFSDetailList subscrInfoList = new KnJsonSubscriberFSDetailList();
                List<KnJsonSubscriberFSDetails> subsFeatureInfoList = new ArrayList<>();
                if (null != subscriberFeatureBitInfos) {
                    for (KnSubscriberFeatureBitInfo subsFeatureInfo : subscriberFeatureBitInfos) {
                        KnJsonSubscriberFSDetails subscriberFSDetails = new KnJsonSubscriberFSDetails();
                        subscriberFSDetails.setMdn(subsFeatureInfo.getMdn());
                        KnJsonCorpAdminFS cAdminFS = new KnJsonCorpAdminFS();
                        String xdmCorpAdminFS = subsFeatureInfo.getCorpAdminFS2();
                        String xdmClientFS = subsFeatureInfo.getClientFS2();
                        cAdminFS.setPtx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value()) ? 1 : 0));
                        cAdminFS.setPtloc(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.PUSHTOLOCATION.value()) ? 1 : 0));
                        cAdminFS.setPtmd(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value()) ? 1 : 0));

                        //Resetting ptx, ptloc and ptmd for MCDATA capable clients based on SDS and FDS bits.
                        if(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCDATAFD.value()) ||
                                KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCDATASDS.value())) {
                            cAdminFS.setPtx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCDATASDS.value()) ? 1 : 0));
                            cAdminFS.setPtloc(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCDATASDS.value()) ? 1 : 0));
                            cAdminFS.setPtmd(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCDATAFD.value()) ? 1 : 0));
                        }

                        cAdminFS.setTgsclnt(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value()) ? 1 : 0));
                        cAdminFS.setGeofnc(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.GEOFENCEFEATURE.value()) ? 1 : 0));
                        cAdminFS.setBrdcrmb(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.BREADCUMB.value()) ? 1 : 0));
                        cAdminFS.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.AMBIENTLISTENING.value()) ? 1 : 0));
                        cAdminFS.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.DISCRETELISTENING.value()) ? 1 : 0));
                        cAdminFS.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.USERCHECK.value()) ? 1 : 0));
                        cAdminFS.setUserEnable(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.USERENABLE.value()) ? 1 : 0));
                        cAdminFS.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCVIDEOTX.value()) ? 1 : 0));
                        cAdminFS.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCVIDEORX.value()) ? 1 : 0));
                        cAdminFS.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value()) ? 1 : 0));
                        cAdminFS.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value()) ? 1 : 0));
                        cAdminFS.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCDEVICE.value()) ? 1 : 0));
                        cAdminFS.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.WDSPATCHING.value()) ? 1 : 0));
                        cAdminFS.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.WDSRECORDING.value()) ? 1 : 0));
                        cAdminFS.setLocPublish(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value()) ? 1 : 0));
                        cAdminFS.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value()) ? 1 : 0));
                        cAdminFS.setLargeAgencyDispatch(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.LARGE_AGENCY_DISPATCH.value()) ? 1 : 0));
                        subscriberFSDetails.setcAdminFS(cAdminFS);

                        KnJsonClientFeatureSet clientFS = new KnJsonClientFeatureSet();

                        clientFS.setPtx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value()) ? 1 : 0));
                        clientFS.setPtloc(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.PUSHTOLOCATION.value()) ? 1 : 0));
                        clientFS.setPtmd(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value()) ? 1 : 0));
                        //Resetting ptx, ptloc and ptmd for MCDATA capable clients based on SDS and FDS bits.
                        if(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCDATAFD.value()) ||
                                KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCDATASDS.value())) {
                            clientFS.setPtx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCDATASDS.value()) ? 1 : 0));
                            clientFS.setPtloc(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCDATASDS.value()) ? 1 : 0));
                            clientFS.setPtmd(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCDATAFD.value()) ? 1 : 0));
                        }
                        clientFS.setTgsclnt(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value()) ? 1 : 0));
                        clientFS.setGeofnc(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.GEOFENCEFEATURE.value()) ? 1 : 0));
                        clientFS.setBrdcrmb(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.BREADCUMB.value()) ? 1 : 0));
                        clientFS.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.AMBIENTLISTENING.value()) ? 1 : 0));
                        clientFS.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.DISCRETELISTENING.value()) ? 1 : 0));
                        clientFS.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.USERCHECK.value()) ? 1 : 0));
                        clientFS.setUserEnable(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.USERENABLE.value()) ? 1 : 0));
                        clientFS.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCVIDEOTX.value()) ? 1 : 0));
                        clientFS.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCVIDEORX.value()) ? 1 : 0));
                        clientFS.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value()) ? 1 : 0));
                        clientFS.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value()) ? 1 : 0));
                        clientFS.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.MCDEVICE.value()) ? 1 : 0));
                        clientFS.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.WDSPATCHING.value()) ? 1 : 0));
                        clientFS.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.WDSRECORDING.value()) ? 1 : 0));
                        clientFS.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value()) ? 1 : 0));
                        clientFS.setLargeAgencyDispatch(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.LARGE_AGENCY_DISPATCH.value()) ? 1 : 0));
                        subscriberFSDetails.setClientFS(clientFS);

                        subsFeatureInfoList.add(subscriberFSDetails);
                    }
                    subscrInfoList.setSubsFeatureInfo(subsFeatureInfoList);
                }
                resp.setSubscrInfoList(subscrInfoList);
                if (null != util) {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is not null");
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                    corpDelegatorTTROUtil.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    corpDelegatorTTROUtil.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    knLogger.warn(methodName, "KnCorpDelegatorUtil is null, skipping populateXdmResp and populateXDMFailureDetails");
                }
            } else {
                if (null != util) {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    corpDelegatorTTROUtil.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO createGroupResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo) throws KnCorpDelegationException {
        final String methodName = "createGroupResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonGroupInfoResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
            KnXDMCorpGroupInfoRespDTO xdmResp = (KnXDMCorpGroupInfoRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                transactionInfo.setVersionId(xdmResp.getEtag());
                KnJsonGroupInfo groupInfo = new KnJsonGroupInfo();
                groupInfo.setGroupId(xdmResp.getGroupId());
                groupInfo.setGroupName(xdmResp.getGroupName());
                groupInfo.setGroupType(String.valueOf(xdmResp.getGroupType()));
                groupInfo.setAvatar(String.valueOf(xdmResp.getAvatar()));
                groupInfo.setMaxGroupMemberLimitFlag(String.valueOf(xdmResp.getMaxGroupMemberLimitFlag()));
                groupInfo.setMemberCount(String.valueOf(xdmResp.getGroupMemberCount()));
                groupInfo.setVideoPermission(String.valueOf(xdmResp.getVideoPermission()));
                resp.setGroupInfo(groupInfo);
                resp.setZonePositionAssignmentStatus(xdmResp.getZonePositionAssignmentStatus());
                resp.setUnassignedMdns(xdmResp.getUnassignedMdns());
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                // set group info
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getGroupDetailsResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "getGroupDetailsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonGroupDetailsResponse();
        List<KnXDMCorpGrpSharedCorpListDTO> xdmCorpGrpSharedCorpListDTOS;
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpGroupInfoRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpGroupInfoRespDTO xdmResp = (KnXDMCorpGroupInfoRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                resp.setGroupName(xdmResp.getGroupName());
                resp.setOwnerAgencyName(xdmResp.getOwnerAgencyName());
                resp.setOwnerOrganizationName(xdmResp.getOwnerOrganizationName());
                String grpType = String.valueOf(xdmResp.getGroupType());

                resp.setGroupType(grpType);
                if (xdmResp.getAvatar() != null) resp.setAvatar(String.valueOf(xdmResp.getAvatar()));
                if (xdmResp.getHangTimeOut() != null) resp.setHangTimeOut(String.valueOf(xdmResp.getHangTimeOut()));
                if (xdmResp.getEmergHangTimeAddOn() != null)
                    resp.setEmergHangTimeAddOn(String.valueOf(xdmResp.getEmergHangTimeAddOn()));
                if (xdmResp.getEmergOverrideDND() != null)
                    resp.setEmergOverrideDND(String.valueOf(xdmResp.getEmergOverrideDND()));
                if (xdmResp.getEmergAutoFloorTimer() != null)
                    resp.setEmergAutoFloorTimer(String.valueOf(xdmResp.getEmergAutoFloorTimer()));
                if (BROADCAST_GROUP_TYPE_VALUE.equalsIgnoreCase(grpType)) {
                    resp.setOverrideDND(String.valueOf(xdmResp.getOverrideDND()));
                }
                resp.setGroupMemberCount(String.valueOf(xdmResp.getGroupMemberCount()));
                Collection<KnXDMCorpContactDTO> xdmContactDto = xdmResp.getGroupMembers();
                KnJsonContactInfoList contactInfoList = new KnJsonContactInfoList();
                if (xdmContactDto != null && !xdmContactDto.isEmpty()) {
                    KnJsonContactInfo[] contactArr = new KnJsonContactInfo[xdmContactDto.size()];
                    int i = 0;
                    for (KnXDMCorpContactDTO xdmContact : xdmContactDto) {
                        KnJsonContactInfo contact = new KnJsonContactInfo();
                        contact.setMdn(xdmContact.getMdn());
                        contact.setDisplayName(xdmContact.getName());
                        contact.setContactType(xdmContact.getContactType());
                        contact.setMaxContactsLimitFlag(xdmContact.getMaxContactsLimitFlag());
                        String serviceAuthStatus = xdmContact.getServiceAuthStatus();
                        if (!serviceAuthStatus.equalsIgnoreCase(INVALID_SERVICE_AUTH_STATUS)) {
                            contact.setServiceAuthStatus(serviceAuthStatus);
                        }
                        contact.setContactCount(String.valueOf(xdmContact.getContactCount()));
                        contact.setBroadcaster(String.valueOf(xdmContact.getBroadcaster()));
                        contact.setSupervisor(String.valueOf(xdmContact.getSupervisor()));
                        contact.setLocWatcher(String.valueOf(xdmContact.getLocWatcher()));
                        contact.setClientType(String.valueOf(xdmContact.getClientType()));
                        contact.setIsOsmAuthorized(String.valueOf(xdmContact.getIsOSMAuthorize()));
                        contact.setCallPermission(xdmContact.getCallInitiatePermission() + ","
                                + xdmContact.getCallReceivePermission() + "," + xdmContact.getInCallPermission());
                        contact.setVideoCallPermission(xdmContact.getVideoCallInitiatePermission() + ","
                                + xdmContact.getVideoCallReceivePermission() + "," + xdmContact.getVideoInCallPermission());
                        contactArr[i++] = contact;
                    }
                    contactInfoList.setContactInfo(contactArr);
                    resp.setGroupMembers(contactInfoList);
                }

                Collection<KnXDMCorpContactDTO> xdmSupervisorContactDto = xdmResp.getGroupSupervisorMembers();
                KnJsonContactList supervisorContactInfoList = new KnJsonContactList();
                if (xdmSupervisorContactDto != null && !xdmSupervisorContactDto.isEmpty()) {
                    KnJsonContactInfo[] contactArr = new KnJsonContactInfo[xdmSupervisorContactDto.size()];
                    int i = 0;
                    for (KnXDMCorpContactDTO xdmContact : xdmSupervisorContactDto) {
                        KnJsonContactInfo contact = new KnJsonContactInfo();
                        contact.setMdn(xdmContact.getMdn());
                        if (xdmContact.getSupervisor() != 0) {
                            contact.setSupervisor(String.valueOf(xdmContact.getSupervisor()));
                        }
                        if (xdmContact.getLocWatcher() != 0) {
                            contact.setLocWatcher(String.valueOf(xdmContact.getLocWatcher()));
                        }
                        if (xdmContact.getBroadcaster() != 0) {
                            contact.setBroadcaster(String.valueOf(xdmContact.getBroadcaster()));
                        }
                        contact.setIsOsmAuthorized(String.valueOf(xdmContact.getIsOSMAuthorize()));
                        contact.setClientType(String.valueOf(xdmContact.getClientType()));
                        contact.setCallPermission(xdmContact.getCallInitiatePermission() + ","
                                + xdmContact.getCallReceivePermission() + "," + xdmContact.getInCallPermission());
                        contact.setDisplayName(xdmContact.getName());
                        contact.setServiceAuthStatus(String.valueOf(xdmContact.getServiceAuthStatus()));
                        contact.setVideoCallPermission(xdmContact.getVideoCallInitiatePermission() + ","
                                + xdmContact.getVideoCallReceivePermission() + "," + xdmContact.getVideoInCallPermission());
                        contactArr[i++] = contact;
                    }
                    supervisorContactInfoList.setContact(contactArr);
                    resp.setMemberProperties(supervisorContactInfoList);
                }
                transactionInfo.setVersionId(xdmResp.getEtag());
                Collection<KnXDMCorpSublistDTO> xdmSublistDto = xdmResp.getSublistList();
                KnJsonSublistList sublistList = new KnJsonSublistList();
                if (xdmSublistDto != null && !xdmSublistDto.isEmpty()) {
                    KnJsonSublistInfo[] sublistInfoArr = new KnJsonSublistInfo[xdmSublistDto.size()];
                    int j = 0;
                    for (KnXDMCorpSublistDTO xdmSublist : xdmSublistDto) {
                        KnJsonSublistInfo list = new KnJsonSublistInfo();
                        list.setSublistId(xdmSublist.getSublistId());
                        list.setSublistName(xdmSublist.getSublistName());
                        list.setSublistType(xdmSublist.getSublistType());
                        list.setMemberCount(xdmSublist.getMemberCount());
                        sublistInfoArr[j++] = list;
                    }
                    sublistList.setSublist(sublistInfoArr);
                    resp.setSublistList(sublistList);
                }
                resp.setIsEmergGrp(String.valueOf(xdmResp.isEmergGrp()));
                resp.setIsLargeGrp(String.valueOf(xdmResp.isLargeGroup()));
                resp.setOSMListDetails(xdmResp.getOSMListDetails());
                resp.setGroupUri(xdmResp.getGroupUri());
                String mcxGrpInd = String.valueOf(xdmResp.getMcxGrpInd());
                if (null != mcxGrpInd && !mcxGrpInd.isEmpty()) {
                    if (mcxGrpInd.equals("1")) {
                        resp.setMcxGrpInd(mcxGrpInd);
                    }
                }
                resp.setAudioCutIn(xdmResp.getAudioCutIn() == null ? null : String.valueOf(xdmResp.getAudioCutIn()));
                resp.setGrpProfileId(xdmResp.getGroupProfileId());
                resp.setGrpServiceType(xdmResp.getGroupServiceType() == null ? null : String.valueOf(xdmResp.getGroupServiceType()));
                resp.setGrpShared(xdmResp.getGrpShared() == null ? "0" : xdmResp.getGrpShared());
                if (xdmResp.getVideoPermission() != null) {
                    resp.setVideoPermission(String.valueOf(xdmResp.getVideoPermission()));
                }
//                resp.setIsPreConfiguredGroup(xdmResp.getIsPreConfiguredGroup() == null?"0":String.valueOf(xdmResp.getIsPreConfiguredGroup()));
                if (xdmResp.getIsPreConfiguredGroup() != null) {
                    resp.setIsPreConfiguredGroup(String.valueOf(xdmResp.getIsPreConfiguredGroup()));
                }
                if (xdmResp.getUgwInterop() != null) {
                    resp.setUgwInterop(String.valueOf(xdmResp.getUgwInterop()));
                }
                if (xdmResp.getRecordingFsVal() != null) {
                    resp.setRecordingFS(xdmResp.getRecordingFsVal());
                }
                if(xdmResp.getAuthorizedLargeTG() != null) {
                    resp.setAuthorizedLargeTG(String.valueOf(xdmResp.getAuthorizedLargeTG()));
                }
                List<KnJsonGrpSharedCorpInfo> jsonGrpSharedCorpInfoList = new ArrayList<>();
                xdmCorpGrpSharedCorpListDTOS = xdmResp.getGrpSharedCopList();
                if (xdmCorpGrpSharedCorpListDTOS != null && !xdmCorpGrpSharedCorpListDTOS.isEmpty()) {
                    for (KnXDMCorpGrpSharedCorpListDTO corpGroupInfoRespDTO : xdmCorpGrpSharedCorpListDTOS) {
                        KnJsonGrpSharedCorpInfo grpSharedCorpInfo = new KnJsonGrpSharedCorpInfo();
                        grpSharedCorpInfo.setExtCorpID(corpGroupInfoRespDTO.getExtCorpID());
                        grpSharedCorpInfo.setIntCorpID(String.valueOf(corpGroupInfoRespDTO.getIntCorpID()));
                        if (corpGroupInfoRespDTO.getGroupMemberProps() != null) {
                            KnCorpGroupMemberProp groupMemberProp = new KnCorpGroupMemberProp();
                            groupMemberProp.setCallPermission(corpGroupInfoRespDTO.getGroupMemberProps().getCallInitiatePermission() + "," + corpGroupInfoRespDTO.getGroupMemberProps().getCallReceivePermission() + "," + corpGroupInfoRespDTO.getGroupMemberProps().getInCallPermission());
                            groupMemberProp.setVideoCallPermission(corpGroupInfoRespDTO.getGroupMemberProps().getVideoCallInitiatePermission() + "," + corpGroupInfoRespDTO.getGroupMemberProps().getVideoCallReceivePermission() + "," + corpGroupInfoRespDTO.getGroupMemberProps().getVideoInCallPermission());
                            groupMemberProp.setIsOsmAuthorized(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getIsOSMAuthorize()));
                            groupMemberProp.setSupervisor(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getSupervisor()));
                            groupMemberProp.setIsBroadcaster(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getBroadcaster()));
                            groupMemberProp.setIsLocWatcher(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getLocWatcher()));
                            grpSharedCorpInfo.setGroupMemberProps(groupMemberProp);
                        }
                        // UCSPROVCONFIG-3162: Populate hierarchyList from XDM response
                        if (corpGroupInfoRespDTO.getHierarchyList() != null && !corpGroupInfoRespDTO.getHierarchyList().isEmpty()) {
                            List<KnJsonGrpHierarchyInfo> hierarchyList = new ArrayList<>();
                            for (com.kodiak.common.commdto.common.KnXDMHierarchyInfo xdmHier : corpGroupInfoRespDTO.getHierarchyList()) {
                                KnJsonGrpHierarchyInfo hierInfo = new KnJsonGrpHierarchyInfo();
                                hierInfo.setOwnerHierarchyId(xdmHier.getOwnerHierarchyId() != null ? xdmHier.getOwnerHierarchyId() : "");
                                hierInfo.setSharedHierarchyId(xdmHier.getSharedHierarchyId() != null ? xdmHier.getSharedHierarchyId() : "");
                                hierInfo.setSharedHierarchyName(xdmHier.getSharedHierarchyName() != null ? xdmHier.getSharedHierarchyName() : "");
                                hierarchyList.add(hierInfo);
                            }
                            grpSharedCorpInfo.setHierarchyList(hierarchyList);
                        }
                        jsonGrpSharedCorpInfoList.add(grpSharedCorpInfo);
                    }
                    resp.setGrpOwnerCorpId(xdmResp.getGrpOwnerCorpId());
                    resp.setGrpOwnerExtCorpId(xdmResp.getGrpOwnerExtCorpId());
                    resp.setGrpSharedCopList(jsonGrpSharedCorpInfoList);
                }
                resp.setOwnerIdList(xdmResp.getOwnerIdList());
                resp.setSharedIdList(xdmResp.getSharedIdList());
                // Phase 6: sharedHierarchyList
                if (xdmResp.getSharedHierarchyList() != null) {
                    List<KnJsonSharedHierarchyInfo> sharedHierList = new ArrayList<>();
                    for (com.kodiak.common.commdto.common.KnHierarchyMappingInfo m : xdmResp.getSharedHierarchyList()) {
                        KnJsonSharedHierarchyInfo info = new KnJsonSharedHierarchyInfo();
                        info.setTargetCorpId(m.getOwnerHierarchyId());
                        info.setTargetHierarchyId(m.getSharedHierarchyId());
                        sharedHierList.add(info);
                    }
                    resp.setSharedHierarchyList(sharedHierList);
                }
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);

            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getGroupListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getGroupListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonGroupListResponse();
        List<KnXDMCorpGrpSharedCorpListDTO> xdmCorpGrpSharedCorpListDTOS;
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpGroupListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpGroupListRespDTO xdmResp = (KnXDMCorpGroupListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpGroupDTO> xdmCorpGrpDto = xdmResp.getGroupList();
                KnJsonGroupInfoList grpInfoList = new KnJsonGroupInfoList();
                KnJsonGroupInfo[] grpInfoArr = new KnJsonGroupInfo[xdmCorpGrpDto.size()];
                int i = 0;
                for (KnXDMCorpGroupDTO corpGrp : xdmCorpGrpDto) {
                    KnJsonGroupInfo grpInfo = new KnJsonGroupInfo();
                    grpInfo.setGroupId(corpGrp.getGroupId());
                    grpInfo.setGroupName(corpGrp.getGroupName());
                    grpInfo.setGroupType(String.valueOf(corpGrp.getGroupType()));
                    grpInfo.setAvatar(String.valueOf(corpGrp.getAvatar()));
                    grpInfo.setMemberCount(String.valueOf(corpGrp.getMemberCount()));
                    grpInfo.setMaxGroupMemberLimitFlag(String.valueOf(corpGrp.getMaxGroupMemberLimitFlag()));
                    grpInfo.setLargeGrp(String.valueOf(corpGrp.isLargeGrp()));
                    grpInfo.setGroupUri(String.valueOf(corpGrp.getGroupUri()));
//                    grpInfo.setIsPreConfiguredGroup(corpGrp.getIsPreConfiguredGroup()==null?"0":String.valueOf(corpGrp.getIsPreConfiguredGroup()));
                    if (corpGrp.getIsPreConfiguredGroup() != null) {
                        grpInfo.setIsPreConfiguredGroup(String.valueOf(corpGrp.getIsPreConfiguredGroup()));
                    }
                    if (corpGrp.getUgwInterop() != null) {
                        grpInfo.setUgwInterop(String.valueOf(corpGrp.getUgwInterop()));
                    }
                    if (corpGrp.getRecordingFS() != null) {
                        knLogger.debug(methodName, "corpGrp object- todo ",corpGrp);
                        grpInfo.setRecordingFS((corpGrp.getRecordingFS()));
                        knLogger.debug(methodName, "valeu setting : TODO- ",grpInfo);
                    } if (corpGrp.getVideoPermission() != null) {
                        grpInfo.setVideoPermission(String.valueOf(corpGrp.getVideoPermission()));
                    }

                    if (corpGrp.getMcxGrpInd() != null) {
                        grpInfo.setMcxGrpInd(String.valueOf(corpGrp.getMcxGrpInd()));
                    }
                    KnJsonContactList finalContactList = new KnJsonContactList();
                    Collection<KnXDMCorpContactDTO> contactList = corpGrp.getSupervisorList();
                    if (contactList != null && !contactList.isEmpty()) {
                        KnJsonContact[] contacts = new KnJsonContact[contactList.size()];
                        int j = 0;
                        for (KnXDMCorpContactDTO contactDTO : corpGrp.getSupervisorList()) {
                            KnJsonContact contact = new KnJsonContact();
                            contact.setMdn(contactDTO.getMdn());
                            contact.setDisplayName(contactDTO.getName());
                            if (contactDTO.getSupervisor() != 0) {
                                contact.setSupervisor(String.valueOf(contactDTO.getSupervisor()));
                            }
                            if (contactDTO.getClientType() != 0) {
                                contact.setClientType(String.valueOf(contactDTO.getClientType()));
                            }
                            if (contactDTO.getBroadcaster() != 0) {
                                contact.setBroadcaster(String.valueOf(contactDTO.getBroadcaster()));
                            }
                            if (contactDTO.getLocWatcher() != 0) {
                                contact.setLocWatcher(String.valueOf(contactDTO.getLocWatcher()));
                            }
                            contact.setCallPermission(contactDTO.getCallInitiatePermission() + ","
                                    + contactDTO.getCallReceivePermission() + ","
                                    + contactDTO.getInCallPermission());
                            contact.setVideoCallPermission(contactDTO.getVideoCallInitiatePermission() + ","
                                    + contactDTO.getVideoCallReceivePermission() + ","
                                    + contactDTO.getVideoInCallPermission());
                            contacts[j++] = contact;
                        }
                        finalContactList.setContact(contacts);
                        grpInfo.setPrivilegeMembers(finalContactList);
                    }
                    if (corpGrp.getGrpProfileId() != null) {
                        grpInfo.setGrpProfileId(String.valueOf(corpGrp.getGrpProfileId()));
                    }
                    grpInfo.setGrpShared(corpGrp.getGrpShared() == null ? "0" : String.valueOf(corpGrp.getGrpShared()));
                    List<KnJsonGrpSharedCorpInfo> jsonGrpSharedCorpInfoList = new ArrayList<>();
                    xdmCorpGrpSharedCorpListDTOS = corpGrp.getGrpSharedCopList();
                    if (xdmCorpGrpSharedCorpListDTOS != null && !xdmCorpGrpSharedCorpListDTOS.isEmpty()) {
                        for (KnXDMCorpGrpSharedCorpListDTO corpGroupInfoRespDTO : xdmCorpGrpSharedCorpListDTOS) {
                            KnJsonGrpSharedCorpInfo grpSharedCorpInfo = new KnJsonGrpSharedCorpInfo();
                            grpSharedCorpInfo.setExtCorpID(corpGroupInfoRespDTO.getExtCorpID());
                            grpSharedCorpInfo.setIntCorpID(String.valueOf(corpGroupInfoRespDTO.getIntCorpID()));
                            if (corpGroupInfoRespDTO.getGroupMemberProps() != null) {
                                KnCorpGroupMemberProp groupMemberProp = new KnCorpGroupMemberProp();
                                groupMemberProp.setCallPermission(corpGroupInfoRespDTO.getGroupMemberProps().getCallInitiatePermission() + "," + corpGroupInfoRespDTO.getGroupMemberProps().getCallReceivePermission() + "," + corpGroupInfoRespDTO.getGroupMemberProps().getInCallPermission());
                                groupMemberProp.setIsOsmAuthorized(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getIsOSMAuthorize()));
                                groupMemberProp.setSupervisor(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getSupervisor()));
                                groupMemberProp.setIsBroadcaster(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getBroadcaster()));
                                groupMemberProp.setIsLocWatcher(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getLocWatcher()));
                                grpSharedCorpInfo.setGroupMemberProps(groupMemberProp);
                            }
                            jsonGrpSharedCorpInfoList.add(grpSharedCorpInfo);
                        }
                        grpInfo.setGrpSharedCopList(jsonGrpSharedCorpInfoList);
                    }
                    grpInfo.setGrpOwnerCorpId(corpGrp.getGrpOwnerCorpId());
                    grpInfo.setGrpOwnerExtCorpId(corpGrp.getGrpOwnerExtCorpId());
                    grpInfo.setOwnerIdList(corpGrp.getOwnerIdList());
                    knLogger.debug("getSharedIdList: ", corpGrp.getSharedIdList());
                    grpInfo.setSharedIdList(corpGrp.getSharedIdList());
                    grpInfoArr[i++] = grpInfo;
                }

                grpInfoList.setGroupInfo(grpInfoArr);
                resp.setGroupInfoList(grpInfoList);
                if (xdmResp.getCount() != null) {
                    resp.setCount(xdmResp.getCount());
                }
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getGroupListResponsePopulationWithCount(Object obj, KnCorpDelegatorUtil util, int nextToken, int fetchSize) throws KnCorpDelegationException {
        final String methodName = "getGroupListResponsePopulationWithCount(Object, KnCorpDelegatorUtil, int, int)";
        knLogger.entry(methodName, "Entry - ", nextToken);
        this.util = util;
        ICorpResponseDTO resp = new KnJsonGroupListResponse();
        List<KnXDMCorpGrpSharedCorpListDTO> xdmCorpGrpSharedCorpListDTOS;
        knLogger.info(methodName, "Received XDM Server Success response");
        try {
            if (null == obj) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpGroupListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpGroupListRespDTO xdmResp = (KnXDMCorpGroupListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (0 == xdmStatus) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpGroupDTO> xdmCorpGrpDto = xdmResp.getGroupList();
                KnJsonGroupInfoList grpInfoList = new KnJsonGroupInfoList();
                KnJsonGroupInfo[] grpInfoArr = new KnJsonGroupInfo[xdmCorpGrpDto.size()];
                int i = 0;
                for (KnXDMCorpGroupDTO corpGrp : xdmCorpGrpDto) {
                    KnJsonGroupInfo grpInfo = new KnJsonGroupInfo();
                    grpInfo.setGroupId(corpGrp.getGroupId());
                    grpInfo.setGroupName(corpGrp.getGroupName());
                    grpInfo.setGroupType(String.valueOf(corpGrp.getGroupType()));
                    grpInfo.setAvatar(String.valueOf(corpGrp.getAvatar()));
                    grpInfo.setMemberCount(String.valueOf(corpGrp.getMemberCount()));
                    grpInfo.setMaxGroupMemberLimitFlag(String.valueOf(corpGrp.getMaxGroupMemberLimitFlag()));
                    grpInfo.setLargeGrp(String.valueOf(corpGrp.isLargeGrp()));
                    grpInfo.setGroupUri(String.valueOf(corpGrp.getGroupUri()));
                    if (null != corpGrp.getIsPreConfiguredGroup()) {
                        grpInfo.setIsPreConfiguredGroup(String.valueOf(corpGrp.getIsPreConfiguredGroup()));
                    }
                    if (null != corpGrp.getUgwInterop()) {
                        grpInfo.setUgwInterop(String.valueOf(corpGrp.getUgwInterop()));
                    }
                    if (null != corpGrp.getRecordingFS()) {
                        knLogger.debug(methodName, "corpGrp object- todo ", corpGrp);
                        grpInfo.setRecordingFS((corpGrp.getRecordingFS()));
                        knLogger.debug(methodName, "value setting : TODO- ", grpInfo);
                    }
                    if(null != corpGrp.getAuthorizedLargeTG()){
                        grpInfo.setAuthorizedLargeTG(String.valueOf(corpGrp.getAuthorizedLargeTG()));
                    }
                    if (null != corpGrp.getVideoPermission()) {
                        grpInfo.setVideoPermission(String.valueOf(corpGrp.getVideoPermission()));
                    }
                    if (null != corpGrp.getMcxGrpInd()) {
                        grpInfo.setMcxGrpInd(String.valueOf(corpGrp.getMcxGrpInd()));
                    }
                    KnJsonContactList finalContactList = new KnJsonContactList();
                    Collection<KnXDMCorpContactDTO> contactList = corpGrp.getSupervisorList();
                    if (null != contactList && !contactList.isEmpty()) {
                        KnJsonContact[] contacts = new KnJsonContact[contactList.size()];
                        int j = 0;
                        for (KnXDMCorpContactDTO contactDTO : corpGrp.getSupervisorList()) {
                            KnJsonContact contact = new KnJsonContact();
                            contact.setMdn(contactDTO.getMdn());
                            contact.setDisplayName(contactDTO.getName());
                            if (0 != contactDTO.getSupervisor()) {
                                contact.setSupervisor(String.valueOf(contactDTO.getSupervisor()));
                            }
                            if (0 != contactDTO.getClientType()) {
                                contact.setClientType(String.valueOf(contactDTO.getClientType()));
                            }
                            if (0 != contactDTO.getBroadcaster()) {
                                contact.setBroadcaster(String.valueOf(contactDTO.getBroadcaster()));
                            }
                            if (0 != contactDTO.getLocWatcher()) {
                                contact.setLocWatcher(String.valueOf(contactDTO.getLocWatcher()));
                            }
                            contact.setCallPermission(contactDTO.getCallInitiatePermission() + ","
                                    + contactDTO.getCallReceivePermission() + ","
                                    + contactDTO.getInCallPermission());
                            contact.setVideoCallPermission(contactDTO.getVideoCallInitiatePermission() + ","
                                    + contactDTO.getVideoCallReceivePermission() + ","
                                    + contactDTO.getVideoInCallPermission());

                            contacts[j++] = contact;
                        }
                        finalContactList.setContact(contacts);
                        grpInfo.setPrivilegeMembers(finalContactList);
                    }
                    if (null != corpGrp.getGrpProfileId()) {
                        grpInfo.setGrpProfileId(String.valueOf(corpGrp.getGrpProfileId()));
                    }
                    grpInfo.setGrpShared(corpGrp.getGrpShared() == null ? "0" : String.valueOf(corpGrp.getGrpShared()));
                    List<KnJsonGrpSharedCorpInfo> jsonGrpSharedCorpInfoList = new ArrayList<>();
                    xdmCorpGrpSharedCorpListDTOS = corpGrp.getGrpSharedCopList();
                    if (null != xdmCorpGrpSharedCorpListDTOS && !xdmCorpGrpSharedCorpListDTOS.isEmpty()) {
                        for (KnXDMCorpGrpSharedCorpListDTO corpGroupInfoRespDTO : xdmCorpGrpSharedCorpListDTOS) {
                            KnJsonGrpSharedCorpInfo grpSharedCorpInfo = new KnJsonGrpSharedCorpInfo();
                            grpSharedCorpInfo.setExtCorpID(corpGroupInfoRespDTO.getExtCorpID());
                            grpSharedCorpInfo.setIntCorpID(String.valueOf(corpGroupInfoRespDTO.getIntCorpID()));
                            if (null != corpGroupInfoRespDTO.getGroupMemberProps()) {
                                KnCorpGroupMemberProp groupMemberProp = new KnCorpGroupMemberProp();
                                groupMemberProp.setCallPermission(corpGroupInfoRespDTO.getGroupMemberProps().getCallInitiatePermission() + "," + corpGroupInfoRespDTO.getGroupMemberProps().getCallReceivePermission() + "," + corpGroupInfoRespDTO.getGroupMemberProps().getInCallPermission());
                                groupMemberProp.setIsOsmAuthorized(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getIsOSMAuthorize()));
                                groupMemberProp.setSupervisor(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getSupervisor()));
                                groupMemberProp.setIsBroadcaster(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getBroadcaster()));
                                groupMemberProp.setIsLocWatcher(String.valueOf(corpGroupInfoRespDTO.getGroupMemberProps().getLocWatcher()));
                                grpSharedCorpInfo.setGroupMemberProps(groupMemberProp);
                            }
                            jsonGrpSharedCorpInfoList.add(grpSharedCorpInfo);
                        }
                        grpInfo.setGrpOwnerCorpId(corpGrp.getGrpOwnerCorpId());
                        grpInfo.setGrpOwnerExtCorpId(corpGrp.getGrpOwnerExtCorpId());
                        grpInfo.setGrpSharedCopList(jsonGrpSharedCorpInfoList);
                    }
                    grpInfo.setOwnerIdList(corpGrp.getOwnerIdList());
                    knLogger.debug("getSharedIdList: ", corpGrp.getSharedIdList());
                    grpInfo.setSharedIdList(corpGrp.getSharedIdList());
                    grpInfoArr[i++] = grpInfo;
                }

                grpInfoList.setGroupInfo(grpInfoArr);
                resp.setGroupInfoList(grpInfoList);
                if (0 <= nextToken && 0 < fetchSize) {
                    resp.setCount(xdmResp.getCount());
                }
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Processing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getSpecificGroupDetailsResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "getSpecificGroupDetailsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonGroupDetailsResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpGroupInfoRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpGroupInfoRespDTO xdmResp = (KnXDMCorpGroupInfoRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                resp.setGroupName(xdmResp.getGroupName());
                String grpType = String.valueOf(xdmResp.getGroupType());
                resp.setGroupType(grpType);
                resp.setAvatar(String.valueOf(xdmResp.getAvatar()));
                if (xdmResp.getHangTimeOut() != null) resp.setHangTimeOut(String.valueOf(xdmResp.getHangTimeOut()));
                if (xdmResp.getEmergHangTimeAddOn() != null)
                    resp.setEmergHangTimeAddOn(String.valueOf(xdmResp.getEmergHangTimeAddOn()));
                if (xdmResp.getEmergOverrideDND() != null)
                    resp.setEmergOverrideDND(String.valueOf(xdmResp.getEmergOverrideDND()));
                if (xdmResp.getEmergAutoFloorTimer() != null)
                    resp.setEmergAutoFloorTimer(String.valueOf(xdmResp.getEmergAutoFloorTimer()));
                if (xdmResp.getGroupOwner() != null) resp.setGroupOwner(xdmResp.getGroupOwner());
                if (xdmResp.getGroupCreatedBy() != null)
                    resp.setGroupCreatedBy(String.valueOf(xdmResp.getGroupCreatedBy()));
                if (BROADCAST_GROUP_TYPE_VALUE.equalsIgnoreCase(grpType)) {
                    resp.setOverrideDND(String.valueOf(xdmResp.getOverrideDND()));
                }
                int i = 0;
                Collection<KnXDMCorpContactDTO> xdmContactDto = xdmResp.getGroupMembers();
                if (xdmContactDto != null && !xdmContactDto.isEmpty()) {
                    KnJsonContactInfoList contactInfoList = new KnJsonContactInfoList();
                    KnJsonContactInfo[] contactArr = new KnJsonContactInfo[xdmContactDto.size()];
                    for (KnXDMCorpContactDTO xdmContact : xdmContactDto) {
                        KnJsonContactInfo contact = new KnJsonContactInfo();
                        contact.setMdn(xdmContact.getMdn());
                        contact.setDisplayName(xdmContact.getName());
                        contact.setContactType(xdmContact.getContactType());
                        contact.setMaxContactsLimitFlag(xdmContact.getMaxContactsLimitFlag());
                        contact.setServiceAuthStatus(xdmContact.getServiceAuthStatus());
                        contact.setSupervisor(String.valueOf(xdmContact.getSupervisor()));
                        contact.setLocWatcher(String.valueOf(xdmContact.getLocWatcher()));
                        contact.setBroadcaster(String.valueOf(xdmContact.getBroadcaster()));
                        contact.setClientType(String.valueOf(xdmContact.getClientType()));
                        contact.setContactCount(String.valueOf(xdmContact.getContactCount()));
                        contact.setCallPermission(xdmContact.getCallInitiatePermission() + ","
                                + xdmContact.getCallReceivePermission() + "," + xdmContact.getInCallPermission());
                        contactArr[i++] = contact;
                    }
                    contactInfoList.setContactInfo(contactArr);
                    resp.setGroupMembers(contactInfoList);
                    resp.setIsEmergGrp(String.valueOf(xdmResp.isEmergGrp()));
                    resp.setIsLargeGrp(String.valueOf(xdmResp.isLargeGroup()));
                    resp.setOSMListDetails(xdmResp.getOSMListDetails());
                    if (xdmResp.getGroupProfileId() != null) {
                        resp.setGrpProfileId(String.valueOf(xdmResp.getGroupProfileId()));
                    }
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                }
                transactionInfo.setVersionId(xdmResp.getEtag());
                resp.setGroupMemberCount(String.valueOf(i));
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getSubscriberScanListResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "getSubscriberScanListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonCampGroupListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMTalkGroupRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMTalkGroupRespDTO xdmResp = (KnXDMTalkGroupRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            util.populateXdmResp((KnStatusInfo) resp, xdmResp);
            int xdmStatus = xdmResp.getResponseStatus();
            knLogger.info(methodName, "GroupNameSK ", xdmStatus);
            if (xdmStatus == 0) {
                List<KnXDMTalkGroupInfoDTO> xdmTalkGroupInfoDTOs = xdmResp.getCampGrpList();
                knLogger.debug(methodName, "GroupNameSK1 ", xdmTalkGroupInfoDTOs);
                KnJsonCampGroup[] campGroup = new KnJsonCampGroup[xdmTalkGroupInfoDTOs.size()];
                for (int i = 0; i < xdmTalkGroupInfoDTOs.size(); i++) {
                    KnXDMTalkGroupInfoDTO xdmTalkGroupInfoDTO = xdmTalkGroupInfoDTOs.get(i);
                    KnJsonCampGroup group = new KnJsonCampGroup();
                    knLogger.debug(methodName, "GroupNameSK2 ", (String.valueOf(xdmTalkGroupInfoDTO.getGroupId())));
                    group.setGroupId(String.valueOf(xdmTalkGroupInfoDTO.getGroupId()));
                    knLogger.debug(methodName, "GroupNameSK3 ",
                            (String.valueOf(xdmTalkGroupInfoDTO.getGroupName())));
                    group.setGroupName(String.valueOf(xdmTalkGroupInfoDTO.getGroupName()));
                    if (xdmTalkGroupInfoDTO.getPriority() != null) {
                        group.setPriority(String.valueOf(xdmTalkGroupInfoDTO.getPriority()));
                    }
                    if (xdmTalkGroupInfoDTO.getChannel() != null) {
                        group.setChannel(String.valueOf(xdmTalkGroupInfoDTO.getChannel()));
                    }
                    campGroup[i] = group;

                }
                KnJsonCampGroupList campGroupList = new KnJsonCampGroupList();
                campGroupList.setCampGroup(campGroup);
                resp.setCampGroupList(campGroupList);
                resp.setMode(String.valueOf(xdmResp.getMode()));
                resp.setScanningEnabled(String.valueOf(xdmResp.getScanningEnabled()));
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                if (xdmResp.getEtag() != null) {
                    transactionInfo.setVersionId(xdmResp.getEtag());
                }
            } else {
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getPoCLinkedGroupListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getPoCLinkedGroupListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonPoCLinkedGroupListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMLinkedGroupListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMLinkedGroupListRespDTO xdmResp = (KnXDMLinkedGroupListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            util.populateXdmResp((KnStatusInfo) resp, xdmResp);
            int xdmStatus = xdmResp.getResponseStatus();
            knLogger.info(methodName, "xdmStatus -", xdmStatus);
            if (xdmStatus == 0) {
                Collection<KnXDMCorpGroupDTO> subscGroupList = xdmResp.getGroupList();
                knLogger.debug(methodName, "subscGroupList ", subscGroupList);
                KnJsonLinkedGroupInfo[] subsGrpArr = new KnJsonLinkedGroupInfo[subscGroupList.size()];
                int i = 0;
                for (KnXDMCorpGroupDTO subscGroup : subscGroupList) {
                    KnJsonLinkedGroupInfo group = new KnJsonLinkedGroupInfo();
                    knLogger.debug(methodName, "subscGroup groupid  ", (String.valueOf(subscGroup.getGroupId())));
                    group.setGroupId(String.valueOf(subscGroup.getGroupId()));
                    knLogger.debug(methodName, "GroupNameSK3 ", (String.valueOf(subscGroup.getGroupName())));
                    group.setGroupName(String.valueOf(subscGroup.getGroupName()));
                    group.setGroupMdn(subscGroup.getOwnerMdn());
                    group.setGroupType(String.valueOf(subscGroup.getGroupType()));

                    subsGrpArr[i] = group;
                    i++;
                }
                KnJsonLinkedGroupInfoList linkedGroupInfoList = new KnJsonLinkedGroupInfoList();
                linkedGroupInfoList.setLinkedGroupInfo(subsGrpArr);

                resp.setLinkedGroupInfoList(linkedGroupInfoList);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO createSubListResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "createSubListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonSublistInfoResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpContactListRespDTO xdmResp = (KnXDMCorpContactListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                transactionInfo.setVersionId(xdmResp.getEtag());
                KnXDMCorpSublistInfoDTO xdmContactList = xdmResp.getContactListInfo();
                KnJsonSublistInfo sublistInfo = new KnJsonSublistInfo();
                sublistInfo.setSublistId(xdmContactList.getSublistId());
                sublistInfo.setSublistName(xdmContactList.getSublistName());
                sublistInfo.setSublistType(xdmContactList.getSublistType());
                sublistInfo.setMemberCount(xdmContactList.getMemberCount());
                resp.setSublistInfo(sublistInfo);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }
    public ICorpResponseDTO getSublistDetailsResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "getSublistDetailsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonSublistDetailsResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpContactListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpContactListRespDTO xdmResp = (KnXDMCorpContactListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                KnXDMCorpSublistInfoDTO xdmContactList = xdmResp.getContactListInfo();
                KnJsonSublistInfo sublistInfo = new KnJsonSublistInfo();
                sublistInfo.setSublistId(xdmContactList.getSublistId());
                sublistInfo.setSublistName(xdmContactList.getSublistName());
                sublistInfo.setSublistType(xdmContactList.getSublistType());
                knLogger.debug(methodName, "--->xdmContactList.getUserProfileListType() - ", xdmContactList.getUserProfileListType());
                if (xdmContactList.getUserProfileListType() != null) {
                    sublistInfo.setUserProfileListType(xdmContactList.getUserProfileListType());
                }
                if(null != xdmContactList.getListDistribution()){
                    sublistInfo.setListDistribution(xdmContactList.getListDistribution());
                }
                // sublistInfo.setMemberCount(xdmContactList.getMemberCount());
                resp.setSublistInfo(sublistInfo);

                Collection<KnXDMCorpContactDTO> xdmMemberList = xdmContactList.getMemberList();
                KnJsonContactInfoList contactInfoList = new KnJsonContactInfoList();
                if (xdmMemberList != null && !xdmMemberList.isEmpty()) {
                    KnJsonContactInfo[] contactArr = new KnJsonContactInfo[xdmMemberList.size()];
                    int i = 0;
                    for (KnXDMCorpContactDTO xdmContact : xdmMemberList) {
                        KnJsonContactInfo contact = new KnJsonContactInfo();
                        contact.setMdn(xdmContact.getMdn());
                        contact.setDisplayName(xdmContact.getName());
                        contact.setContactType(xdmContact.getContactType());
                        contact.setMaxContactsLimitFlag(xdmContact.getMaxContactsLimitFlag());
                        String serviceAuthStatus = xdmContact.getServiceAuthStatus();
                        contact.setProtocolVersion(String.valueOf(xdmContact.getClientMajorVersion()));
                        if (!serviceAuthStatus.equalsIgnoreCase(INVALID_SERVICE_AUTH_STATUS)) {
                            contact.setServiceAuthStatus(serviceAuthStatus);
                        }
                        contact.setContactCount(String.valueOf(xdmContact.getContactCount()));
                        // contact.setSupervisor(String.valueOf(xdmContact.getSupervisor()));
                        int clientType = xdmContact.getClientType();
                        if (clientType != 0) {
                            contact.setClientType(String.valueOf(clientType));
                        }
                        contactArr[i++] = contact;
                    }
                    contactInfoList.setContactInfo(contactArr);
                    resp.setMemberList(contactInfoList);
                }
                resp.setAssignedSubsList(xdmContactList.getAssignedSubsList());
                transactionInfo.setVersionId(xdmContactList.getETag());
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    //raghuveer
    public ICorpResponseDTO getGroupStatsResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)throws KnCorpDelegationException
    {
        final String methodName = "getGroupStatsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsongetGroupStatsResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            KnXDMGroupStatsRespDTO xdmResp = null;
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
                if (!(obj instanceof KnXDMGroupStatsRespDTO))
                {

                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
                xdmResp = (KnXDMGroupStatsRespDTO) obj;
                knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success
                    util.populateXdmResp((KnJsongetGroupStatsResponse) resp, xdmResp);

              //util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnJsongetGroupStatsResponse) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getAllSublistResponsePopulation(Object obj, KnCorpDelegatorUtil util, int nextToken, int fetchSize) throws KnCorpDelegationException {
        final String methodName = "getAllSublistResponsePopulation(Object, KnCorpDelegatorUtil, int, int)";
        knLogger.entry(methodName, "Entry - ", nextToken);
        this.util = util;
        ICorpResponseDTO resp = new KnJsonSublistListResponse();
        knLogger.info(methodName, "Received XDM Server Success response");
        try {
            if (null == obj) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpSublistListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpSublistListRespDTO xdmResp = (KnXDMCorpSublistListRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (0 == xdmStatus) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpSublistDTO> xdmSublistLists = xdmResp.getSublistLists();
                KnJsonSublistList sublistList = new KnJsonSublistList();
                KnJsonSublistInfo[] listinfoArr = new KnJsonSublistInfo[xdmSublistLists.size()];
                int i = 0;
                for (KnXDMCorpSublistDTO xdmListInfo : xdmSublistLists) {
                    KnJsonSublistInfo list = new KnJsonSublistInfo();
                    list.setSublistId(xdmListInfo.getSublistId());
                    list.setSublistName(xdmListInfo.getSublistName());
                    list.setSublistType(xdmListInfo.getSublistType());
                    list.setMemberCount(xdmListInfo.getMemberCount());
                    knLogger.debug(methodName, "--->xdmListInfo.getUserProfileListType() - ", xdmListInfo.getUserProfileListType());
                    if (null != xdmListInfo.getUserProfileListType()) {
                        list.setUserProfileListType(xdmListInfo.getUserProfileListType());
                    }
                    if (null != xdmListInfo.getListDistribution()) {
                        list.setListDistribution(xdmListInfo.getListDistribution());
                    }
                    listinfoArr[i++] = list;
                }
                sublistList.setSublist(listinfoArr);
                resp.setSublistList(sublistList);
                if (0 <= nextToken && 0 < fetchSize) {
                    resp.setCount(xdmResp.getCount());
                }
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getDistributionListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getDistributionListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonDistributionListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpDistRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpDistRespDTO xdmResp = (KnXDMCorpDistRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpContactDTO> xdmContactList = xdmResp.getContactList();
                Collection<KnXDMCorpGroupDTO> xdmGroupList = xdmResp.getGroupList();

                if (xdmContactList != null) {
                    KnJsonDistributedContactInfo[] distContactInfoArr = new KnJsonDistributedContactInfo[xdmContactList
                            .size()];
                    KnJsonDistributedContactList distConList = new KnJsonDistributedContactList();
                    int i = 0;
                    for (KnXDMCorpContactDTO xdmConntactDto : xdmContactList) {
                        KnJsonDistributedContactInfo distContactInfo = new KnJsonDistributedContactInfo();
                        distContactInfo.setMdn(xdmConntactDto.getMdn());
                        distContactInfo.setDisplayName(xdmConntactDto.getName());
                        distContactInfo.setContactType(xdmConntactDto.getContactType());
                        distContactInfo.setServiceAuthStatus(xdmConntactDto.getServiceAuthStatus());
                        distContactInfo.setMaxContactsLimitFlag(xdmConntactDto.getMaxContactsLimitFlag());
                        distContactInfo.setDistributionType(String.valueOf(xdmConntactDto.getDistributionType()));
                        distContactInfo.setContactCount(String.valueOf(xdmConntactDto.getContactCount()));
                        distContactInfo.setSupervisor(String.valueOf(xdmConntactDto.getSupervisor()));
                        distContactInfo.setClientType(String.valueOf(xdmConntactDto.getClientType()));
                        distContactInfoArr[i++] = distContactInfo;
                    }
                    distConList.setDistributedContactInfo(distContactInfoArr);
                    resp.setContactList(distConList);
                }

                if (xdmGroupList != null) {
                    KnJsonGroupInfo[] grpInfoArr = new KnJsonGroupInfo[xdmGroupList.size()];
                    KnJsonGroupInfoList grpInfoList = new KnJsonGroupInfoList();
                    int j = 0;
                    for (KnXDMCorpGroupDTO grpGrpDto : xdmGroupList) {
                        KnJsonGroupInfo grpInfo = new KnJsonGroupInfo();
                        grpInfo.setGroupId(grpGrpDto.getGroupId());
                        grpInfo.setGroupName(grpGrpDto.getGroupName());
                        grpInfo.setGroupType(String.valueOf(grpGrpDto.getGroupType()));
                        grpInfo.setAvatar(String.valueOf(grpGrpDto.getAvatar()));
                        grpInfo.setMaxGroupMemberLimitFlag(String.valueOf(grpGrpDto.getMaxGroupMemberLimitFlag()));
                        grpInfo.setMemberCount(String.valueOf(grpGrpDto.getMemberCount()));
                        grpInfoArr[j++] = grpInfo;
                    }
                    grpInfoList.setGroupInfo(grpInfoArr);
                    resp.setGroupList(grpInfoList);
                }
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }


    public ICorpResponseDTO getSubscriberSublistsResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getSubscriberSublistsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonSublistListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpSublistListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
            KnXDMCorpSublistListRespDTO xdmResp = (KnXDMCorpSublistListRespDTO) obj;
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                knLogger.debug(methodName, "Processing XDM Server response - ");
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpSublistDTO> xdmSublistLists = xdmResp.getSublistLists();

                KnJsonSublistList sublistList = new KnJsonSublistList();
                KnJsonSublistInfo[] listinfoArr = new KnJsonSublistInfo[xdmSublistLists.size()];
                int i = 0;
                for (KnXDMCorpSublistDTO xdmListInfo : xdmSublistLists) {
                    KnJsonSublistInfo list = new KnJsonSublistInfo();
                    list.setSublistId(xdmListInfo.getSublistId());
                    list.setSublistName(xdmListInfo.getSublistName());
                    list.setSublistType(xdmListInfo.getSublistType());
                    listinfoArr[i++] = list;
                }
                sublistList.setSublist(listinfoArr);
                resp.setSublistList(sublistList);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getActivationCodeResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getActivationCodeResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonGetActCodeListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpClientActResponseDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpClientActResponseDTO xdmResp = (KnXDMCorpClientActResponseDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            knLogger.info(methodName, "xdmStatus - ", xdmStatus);
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success

                Collection<KnXDMCorpActivationDTO> activationCodeDetails = xdmResp.getActCodeList();
                knLogger.debug(methodName, "activationCodeDetails - ", activationCodeDetails);
                if (activationCodeDetails != null && !activationCodeDetails.isEmpty()) {
                    KnJsonActCodeInfo[] actCodeArr = new KnJsonActCodeInfo[activationCodeDetails.size()];
                    int i = 0;
                    for (KnXDMCorpActivationDTO corpActDTO : activationCodeDetails) {
                        KnJsonActCodeInfo actCode = new KnJsonActCodeInfo();
                        actCode.setActivationCode(corpActDTO.getActivationCode());
                        actCode.setMdn(corpActDTO.getMdn());
                        actCode.setActivationTimestamp(corpActDTO.getActivationTimestamp());
                        actCode.setExpiryTimestamp(corpActDTO.getExpiryTimestamp());
                        actCodeArr[i++] = actCode;
                    }
                    KnJsonGetActCodesList activationCodeList = new KnJsonGetActCodesList();
                    activationCodeList.setActCodeInfo(actCodeArr);
                    resp.setActCodesList(activationCodeList);
                }
                if (null != util) {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is not null");
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                    corpDelegatorTTROUtil.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    corpDelegatorTTROUtil.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    knLogger.warn(methodName, "KnCorpDelegatorUtil is null, skipping populateXdmResp and populateXDMFailureDetails");
                }

            } else {
                if (null != util) {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }else{
                    corpDelegatorTTROUtil.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public void getSubscriberPopulatereponse(KnCorpSubsInfoRespDTO xDMResponse, ICorpResponseDTO resp) {
        String methodName = "extracted";
        KnMobileInfo retrievedMobileInfo = new KnMobileInfo();
        KnSubsProvisionInfo subsProvInfo = new KnSubsProvisionInfo();
        KnRoamingTypes roamTypes = new KnRoamingTypes();
        KnServerConfigInfo serverConfigInfo = new KnServerConfigInfo();
        KnSubsStatusInfo subsStatusInfo = new KnSubsStatusInfo();
        // added for custom changes
        KnSubsAddlInfo subsAddlInfo = new KnSubsAddlInfo();
        KnFeatureBitInfo featureBitInfo = new KnFeatureBitInfo();
        KnFeatureBitInfo clientFSInfo = new KnFeatureBitInfo();
        KnFeatureBitInfo corpAdminFSInfo = new KnFeatureBitInfo();
        KnFeatureBitInfo subsFSInfo = new KnFeatureBitInfo();
        KnDeviceInfo deviceInfo = new KnDeviceInfo();
        KnCustomInfo customInfo = new KnCustomInfo();
        KnCorpSubsCameraInfo cameraInfo = new KnCorpSubsCameraInfo();
        KnJsonCameraInfo cameraInfoJson= new KnJsonCameraInfo();
        if(xDMResponse.getCameraInfo()!=null){
            cameraInfo.setIpIdentifier(xDMResponse.getCameraInfo().getIpIdentifier());
            cameraInfo.setCameraSerialId(xDMResponse.getCameraInfo().getCameraSerialId());
            cameraInfoJson.setIpIdentifier(xDMResponse.getCameraInfo().getIpIdentifier());
            cameraInfoJson.setCameraSerialId(xDMResponse.getCameraInfo().getCameraSerialId());

            resp.setCameraInfo(cameraInfo);
            resp.setCameraInfo(cameraInfoJson);
        }

        retrievedMobileInfo.setMdn(xDMResponse.getMdn());
        retrievedMobileInfo.setImei(xDMResponse.getIMEI());

        subsProvInfo.setMobileInfo(retrievedMobileInfo);
        subsProvInfo.setAccountId(xDMResponse.getAccountId());
        subsProvInfo.setAffiliateId(xDMResponse.getAffiliateId());
        String networkName = xDMResponse.getNetworkName();
        subsProvInfo.setNetworkName(networkName);
        subsProvInfo.setPairingInd(Boolean.toString(xDMResponse.getPairingInd()));
        subsProvInfo.setPayType(Integer.toString(xDMResponse.getPayType()));

        if (xDMResponse
                .getPublicSubscriptionType() == KnCorpServiceConstants.PUBLIC_SUBSCRIPTION_TYPE.PUBLIC
                .value()
                && xDMResponse
                .getCorporateSubscriptionType() == KnCorpServiceConstants.CORP_SUBSCRIPTION_TYPE.CORPORATE
                .value())
            subsProvInfo.setSubscriptionType(Integer
                    .toString(KnCorpServiceConstants.SUBSCRIPTION_TYPES.CORPORATE_AND_PUBLIC.value()));
        else if (xDMResponse
                .getCorporateSubscriptionType() == KnCorpServiceConstants.CORP_SUBSCRIPTION_TYPE.CORPORATE
                .value())
            subsProvInfo.setSubscriptionType(
                    Integer.toString(KnCorpServiceConstants.SUBSCRIPTION_TYPES.CORPORATE.value()));
        else if (xDMResponse
                .getPublicSubscriptionType() == KnCorpServiceConstants.PUBLIC_SUBSCRIPTION_TYPE.PUBLIC
                .value())
            subsProvInfo.setSubscriptionType(
                    Integer.toString(KnCorpServiceConstants.SUBSCRIPTION_TYPES.PUBLIC.value()));

        ArrayList<Integer> roamingTypes = (ArrayList<Integer>) xDMResponse.getRoamingType();
        if (roamingTypes.contains(-1)) {
            knLogger.debug(methodName, "roaming type contains -1");
            String[] roamingTypeArray = new String[]{NOT_APPLICABLE};
            roamTypes.setType(roamingTypeArray);
            subsProvInfo.setRoamingType(roamTypes);
            subsAddlInfo.setRoamingAllowed(NOT_APPLICABLE);
        } else {

            String[] roamingTypesArray = new String[roamingTypes.size()];
            for (int i = 0; i < roamingTypes.size(); i++) {
                roamingTypesArray[i] = String.valueOf(roamingTypes.get(i));
            }

            roamTypes.setType(roamingTypesArray);
            subsProvInfo.setRoamingType(roamTypes);
            subsAddlInfo.setRoamingAllowed(String.valueOf(xDMResponse.getRoamingAllowed()));
        }
        // added for 7.2 changes
        // set client type , email address and dispatch grp member
        subsProvInfo.setSubsClientType(String.valueOf(xDMResponse.getSubscriberClientType()));
        subsProvInfo.setEMailAddress(xDMResponse.getEmailAddress());
        subsProvInfo.setCorporateName(xDMResponse.getCorporateName());
        subsAddlInfo.setDispatchGrpMember(String.valueOf(xDMResponse.getDispatchGroupMember()));
        subsAddlInfo.setInternalCorpID(String.valueOf(xDMResponse.getCorpId()));
        subsAddlInfo.setUserAgent(xDMResponse.getUserAgent());
        subsAddlInfo.setSubsCreationTime(String.valueOf(xDMResponse.getSubsCreationTime()));
        KnUserAgentDTO userAgentDTO = getDetailsFromUserAgent(xDMResponse.getUserAgent());
        if (userAgentDTO != null) {
            subsAddlInfo.setProtocolVersion(userAgentDTO.getProtocolVersion());
            deviceInfo.setManufacturer(userAgentDTO.getManufactName());
            deviceInfo.setOS(userAgentDTO.getOsName());
            deviceInfo.setModel(userAgentDTO.getDeviceName());
            deviceInfo.setApplication(userAgentDTO.getAppName() + "-" + userAgentDTO.getAppVersion());
        }
        if (xDMResponse.getLastActivationTime() != 0) {
            subsAddlInfo.setLastActivationTime(String.valueOf(xDMResponse.getLastActivationTime()));
        }
        subsAddlInfo.setBillingMDN(xDMResponse.getBillingMDN());
        subsAddlInfo.setUserID(xDMResponse.getTpUser());
        subsAddlInfo.setVendorID(xDMResponse.getTpAccount());
        subsAddlInfo.setOnBoardingMailsReqd(String.valueOf(xDMResponse.getOnBoardingMailReq()));
        subsAddlInfo.setPttSettingDocId(xDMResponse.getPttSettingDocId());
        // set dispatchType and userId for dispatch client
        subsAddlInfo.setDispatchType(String.valueOf(xDMResponse.getDispatchType()));
        if (xDMResponse.getUserId() != null)
            subsAddlInfo.setSubsUserID(xDMResponse.getUserId().toLowerCase());
        subsAddlInfo.setAliasMdn(xDMResponse.getAliasMdn());
        subsAddlInfo.setLicenseType(String.valueOf(xDMResponse.getLicenseType()));
        subsAddlInfo.setSegmtIndc(xDMResponse.getSegmtIndc());
        if(xDMResponse.getCameraType()!=null){
            subsAddlInfo.setCameraType(String.valueOf(xDMResponse.getCameraType()));
        }
        subsAddlInfo.setTmpPwd(xDMResponse.getTmpPwd());
        subsAddlInfo.setTmpPwdExpiry(xDMResponse.getTmpPwdExpiry());
        subsAddlInfo.setMcId(xDMResponse.getMcId());
        subsAddlInfo.setMcpttId(xDMResponse.getMcpttId());
        subsAddlInfo.setMcVideoId(xDMResponse.getMcVideoId());
        subsAddlInfo.setMcDataId(xDMResponse.getMcDataId());
        subsAddlInfo.setMcpttCompliance(String.valueOf(xDMResponse.getMcpttCompliance()));
        subsAddlInfo.setUserProfileIndex(String.valueOf(xDMResponse.getUserProfileIndex()));
        subsAddlInfo.setUserProfileName(xDMResponse.getUserProfileName());
        subsAddlInfo.setIsDefaultProfile(String.valueOf(xDMResponse.getIsDefaultProfile()));

        String activeFS = xDMResponse.getActiveFS2();
        featureBitInfo.setInstaPOC(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.INSTAPOC.value())));
        featureBitInfo.setMissedCallAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MISSEDCALLALERT.value())));
        featureBitInfo.setCallEndedAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.CALLENDEDALERT.value())));
        featureBitInfo.setLocationSubscription(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.LOCATIONSUBSCRIPTION.value())));
        featureBitInfo.setSupervisoryOverride(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.SUPERVISORYOVERRIDE.value())));
        featureBitInfo.setBroadcastGrpService(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value())));
        featureBitInfo.setTuSms(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.TUSMS.value())));
        featureBitInfo.setXcapDocDiff(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.XCAPDOCDIFF.value())));
        featureBitInfo.setPocOverWifi(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.POCOVERWIFI.value())));
        featureBitInfo.setHttpsSupport(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.HTTPSSUPPORT.value())));
        featureBitInfo.setPagingMessageSupport(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PAGMSGSUPPORT.value())));
        featureBitInfo.setReloginMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.RELOGINMSGSUPPORT.value())));
        featureBitInfo.setTalkGrpSelectServer(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.TLKGRPSELSERVER.value())));
        featureBitInfo.setPresenceUpdateReduction(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.PRUPDATEREDUCTION.value())));
        featureBitInfo.setJitterStats(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.JITTERSTATS.value())));
        featureBitInfo.setHistoryBasedPresence(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.HISTBASEDPRES.value())));
        featureBitInfo.setDecouplePresenceAndCall(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.DECOUPPRESCALL.value())));
        featureBitInfo.setPeriodicClientLogsAndReport(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PERICLIENTLOGS.value())));
        featureBitInfo.setOnDemandClientLogs(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.ONDEMCLIENTLOGS.value())));
        featureBitInfo.setOnDemandLocation(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value())));
        featureBitInfo.setTalkGroupScanningClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value())));
        featureBitInfo.setBatteryUsageOptimization(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.BATTERYUSAGEOPTIMIZATION.value())));
        featureBitInfo.setTalkGrpSelectClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.TLKGRPSELCLIENT.value())));
        // New Feature Bit Enhancemet 8.1.2.
        knLogger.debug(methodName, "pushtoTest:", KnConstants.FEATURE_SET.PUSHTOTEXT.value(),
                " featureBitInfo :", featureBitInfo);
        featureBitInfo.setPushToText(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value())));
        featureBitInfo.setPushToMultimedia(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value())));
        featureBitInfo.setPushToLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.PUSHTOLOCATION.value())));
        featureBitInfo.setUrgentMsgOrig(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.URGENTMSGORIG.value())));
        featureBitInfo.setGeoFenceFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.GEOFENCEFEATURE.value())));
        featureBitInfo.setGrpMemLoc(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.GROUPMEMLOC.value())));
        featureBitInfo.setXcapCouchbaseClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.XCAPCOUCHCLIENT.value())));
        featureBitInfo.setVoiceMsgFallback(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.VOICEMSGFALLBACK.value())));
        featureBitInfo.setMediaReconnect3G(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.RESTRICTAVAILABILITY.value())));
        featureBitInfo.setSessionParticipants(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.SESSPARTTOORIG.value())));
        featureBitInfo.setClientUIStats(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.CLIENTUISTATS.value())));
        featureBitInfo.setgCMPushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.GCMPUSHNOTIFICATION.value())));
        featureBitInfo.setRemotePushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.REMOTEPUSHNOTIFICATION.value())));
        featureBitInfo.setPttRadioClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.PTTRADIOCLIENT.value())));
        featureBitInfo.setBreadcrumb(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.BREADCUMB.value())));
        featureBitInfo.setInterOpFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.INTEROPFEATURE.value())));
        featureBitInfo.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.AMBIENTLISTENING.value())));
        featureBitInfo.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.DISCRETELISTENING.value())));
        featureBitInfo.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.USERCHECK.value())));
        featureBitInfo.setUserService(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.USERENABLE.value())));
        featureBitInfo.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.EMERGENCY.value())));
        featureBitInfo.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCVIDEOTX.value())));
        featureBitInfo.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCVIDEORX.value())));
        featureBitInfo.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value())));
        featureBitInfo.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value())));
        featureBitInfo.setResPSCSservice(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.RESTRICTIONOFPSCSSERVICE.value())));
        featureBitInfo.setLmrROIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.LMRROIP.value())));
        featureBitInfo.setLmrP25(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.LMRP25.value())));
        featureBitInfo.setLmrWRG(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.LMRWRG.value())));
        featureBitInfo.setUserProfileMgmt(String.valueOf(KnGeneralUtil.getFeatureBitValue(xDMResponse.getSubsFeatureSet2(),
                KnConstants.FEATURE_SET.USERPROFILEMGMT.value())));
        featureBitInfo.setE2eSRTP(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.E2ESRTP.value())));
        featureBitInfo.setAffiliation(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.AFFILIATIONFEATURE.value())));
        featureBitInfo.setAffiliationMon(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.AFFILIATIONOTHERMONITORING.value())));
        featureBitInfo.setRega(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.REGA.value())));
        featureBitInfo.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCDEVICE.value())));
        featureBitInfo.setMikeySakke(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MIKEY_SAKKE.value())));
        featureBitInfo.setMcpttUser(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCTTPUSER.value())));
        featureBitInfo.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.WDSPATCHING.value())));
        featureBitInfo.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.WDSRECORDING.value())));
        featureBitInfo.setDataGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.DATAGROUP.value())));
        featureBitInfo.setMcDataMsgStore(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCDATAMESSAGESTORE.value())));
        featureBitInfo.setMsgStoreObjDelRest(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MESSAGESTOREOBJECTDELETERESTRICTION.value())));
        featureBitInfo.setMultiVideoSession(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MULTIPLESIMULTANEOUSVIDEOSESSIONS.value())));
        featureBitInfo.setMcDataPubGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCDATAPUBLICGROUPMSGFEATURE.value())));
        featureBitInfo.setMcDataUserReGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCDATAUSERREGROUP.value())));
        featureBitInfo.setMcxGroupReGroupAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCXGROUPREGROUPAU.value())));
        featureBitInfo.setMcxGroupReGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MCXGROUPREGROUP.value())));
        featureBitInfo.setF5ActiveActive(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.F5_ACTIVE_ACTIVE.value())));
        featureBitInfo.setSupportDualIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.SUPPORT_DUAL_IP.value())));
        featureBitInfo.setMcDataUserRegrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MC_DATA_USER_REGRP.value())));
        featureBitInfo.setGeoFence3gpp(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.GEO_FENCE_3GPP.value())));
        featureBitInfo.setBlastToneGrpMember(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.BLAST_TONE_GRP_MEMBER.value())));
        featureBitInfo.setBlastToneGrpOwner(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.BLAST_TONE_GRP_OWNER.value())));
        featureBitInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.FREQUENCY_SELECT.value())));
        featureBitInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.CODED_CLEAR.value())));
        featureBitInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.PBX_SUPPORT.value())));
        featureBitInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.COMMON_CONTACT_LIST.value())));
        featureBitInfo.setManDownAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MAN_DOWN_AU.value())));
        featureBitInfo.setManDownCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.MAN_DOWN_CAPABILITY.value())));
        featureBitInfo.setLoneWorkerAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.LONE_WORKER_AU.value())));
        featureBitInfo.setLoneWorkerCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.LONE_WORKER_CAPABILITY.value())));
        featureBitInfo.setPttRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.PTT_RECORDING.value())));
        featureBitInfo.setDataRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.DATA_RECORDING.value())));
        featureBitInfo.setVideoRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.VIDEO_RECORDING.value())));
        featureBitInfo.setSrtpMikeySakkeKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.SRTP_MIKEY_SAKKE_KEYS.value())));
        featureBitInfo.setSrtpMSIKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.SRTP_MSI_KEYS.value())));
        featureBitInfo.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value())));
        featureBitInfo.setOfflineRecordingForMCData(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.THIRD_PARTY_DATA_RECODING.value())));
        featureBitInfo.setHybridiOSPTTClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,
                KnConstants.FEATURE_SET.HYBRID_IOS_CLIENT.value())));

        String clientFS = xDMResponse.getClientFS2();
        // This is to set active FS 45th bit from response
        clientFSInfo.setInstaPOC(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.INSTAPOC.value())));
        clientFSInfo.setMissedCallAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MISSEDCALLALERT.value())));
        clientFSInfo.setCallEndedAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.CALLENDEDALERT.value())));
        clientFSInfo.setLocationSubscription(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.LOCATIONSUBSCRIPTION.value())));
        clientFSInfo.setSupervisoryOverride(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.SUPERVISORYOVERRIDE.value())));
        clientFSInfo.setBroadcastGrpService(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value())));
        clientFSInfo.setTuSms(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.TUSMS.value())));
        clientFSInfo.setXcapDocDiff(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.XCAPDOCDIFF.value())));
        clientFSInfo.setPocOverWifi(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.POCOVERWIFI.value())));
        clientFSInfo.setHttpsSupport(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.HTTPSSUPPORT.value())));
        clientFSInfo.setPagingMessageSupport(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PAGMSGSUPPORT.value())));
        clientFSInfo.setReloginMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.RELOGINMSGSUPPORT.value())));
        clientFSInfo.setTalkGrpSelectServer(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.TLKGRPSELSERVER.value())));
        clientFSInfo.setPresenceUpdateReduction(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.PRUPDATEREDUCTION.value())));
        clientFSInfo.setJitterStats(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.JITTERSTATS.value())));
        clientFSInfo.setHistoryBasedPresence(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.HISTBASEDPRES.value())));
        clientFSInfo.setDecouplePresenceAndCall(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.DECOUPPRESCALL.value())));
        clientFSInfo.setPeriodicClientLogsAndReport(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PERICLIENTLOGS.value())));
        clientFSInfo.setOnDemandClientLogs(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.ONDEMCLIENTLOGS.value())));
        clientFSInfo.setOnDemandLocation(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value())));
        clientFSInfo.setTalkGroupScanningClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value())));
        clientFSInfo.setBatteryUsageOptimization(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.BATTERYUSAGEOPTIMIZATION.value())));
        clientFSInfo.setTalkGrpSelectClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.TLKGRPSELCLIENT.value())));
        // New Feature Bit Enhancemet 8.1.2.
        clientFSInfo.setPushToText(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value())));
        clientFSInfo.setPushToMultimedia(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value())));
        clientFSInfo.setPushToLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.PUSHTOLOCATION.value())));
        clientFSInfo.setUrgentMsgOrig(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.URGENTMSGORIG.value())));
        clientFSInfo.setGeoFenceFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.GEOFENCEFEATURE.value())));
        clientFSInfo.setGrpMemLoc(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.GROUPMEMLOC.value())));
        clientFSInfo.setXcapCouchbaseClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.XCAPCOUCHCLIENT.value())));
        clientFSInfo.setVoiceMsgFallback(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.VOICEMSGFALLBACK.value())));
        clientFSInfo.setMediaReconnect3G(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.RESTRICTAVAILABILITY.value())));
        clientFSInfo.setSessionParticipants(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.SESSPARTTOORIG.value())));
        clientFSInfo.setClientUIStats(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.CLIENTUISTATS.value())));
        clientFSInfo.setgCMPushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.GCMPUSHNOTIFICATION.value())));
        clientFSInfo.setRemotePushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.REMOTEPUSHNOTIFICATION.value())));
        clientFSInfo.setPttRadioClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.PTTRADIOCLIENT.value())));
        clientFSInfo.setBreadcrumb(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.BREADCUMB.value())));
        clientFSInfo.setInterOpFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.INTEROPFEATURE.value())));
        clientFSInfo.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.AMBIENTLISTENING.value())));
        clientFSInfo.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.DISCRETELISTENING.value())));
        clientFSInfo.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.USERCHECK.value())));
        clientFSInfo.setUserService(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.USERENABLE.value())));
        clientFSInfo.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.EMERGENCY.value())));
        clientFSInfo.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCVIDEOTX.value())));
        clientFSInfo.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCVIDEORX.value())));
        clientFSInfo.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value())));
        clientFSInfo.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value())));
        clientFSInfo.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCDEVICE.value())));
        clientFSInfo.setMikeySakke(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MIKEY_SAKKE.value())));
        clientFSInfo.setMcpttUser(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCTTPUSER.value())));
        clientFSInfo.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.WDSPATCHING.value())));
        clientFSInfo.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.WDSRECORDING.value())));
        clientFSInfo.setDataGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.DATAGROUP.value())));
        clientFSInfo.setMcDataMsgStore(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCDATAMESSAGESTORE.value())));
        clientFSInfo.setMsgStoreObjDelRest(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MESSAGESTOREOBJECTDELETERESTRICTION.value())));
        clientFSInfo.setMultiVideoSession(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MULTIPLESIMULTANEOUSVIDEOSESSIONS.value())));
        clientFSInfo.setMcDataPubGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCDATAPUBLICGROUPMSGFEATURE.value())));
        clientFSInfo.setMcDataUserReGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCDATAUSERREGROUP.value())));
        clientFSInfo.setMcxGroupReGroupAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCXGROUPREGROUPAU.value())));
        clientFSInfo.setMcxGroupReGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MCXGROUPREGROUP.value())));
        clientFSInfo.setF5ActiveActive(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.F5_ACTIVE_ACTIVE.value())));
        clientFSInfo.setSupportDualIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.SUPPORT_DUAL_IP.value())));
        clientFSInfo.setMcDataUserRegrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MC_DATA_USER_REGRP.value())));
        clientFSInfo.setGeoFence3gpp(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.GEO_FENCE_3GPP.value())));
        clientFSInfo.setBlastToneGrpMember(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.BLAST_TONE_GRP_MEMBER.value())));
        clientFSInfo.setBlastToneGrpOwner(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.BLAST_TONE_GRP_OWNER.value())));
        clientFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.FREQUENCY_SELECT.value())));
        clientFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.CODED_CLEAR.value())));
        clientFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.PBX_SUPPORT.value())));
        clientFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.COMMON_CONTACT_LIST.value())));
        clientFSInfo.setManDownAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MAN_DOWN_AU.value())));
        clientFSInfo.setManDownCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.MAN_DOWN_CAPABILITY.value())));
        clientFSInfo.setLoneWorkerAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.LONE_WORKER_AU.value())));
        clientFSInfo.setLoneWorkerCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.LONE_WORKER_CAPABILITY.value())));
        clientFSInfo.setPttRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.PTT_RECORDING.value())));
        clientFSInfo.setDataRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.DATA_RECORDING.value())));
        clientFSInfo.setVideoRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.VIDEO_RECORDING.value())));
        clientFSInfo.setSrtpMikeySakkeKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.SRTP_MIKEY_SAKKE_KEYS.value())));
        clientFSInfo.setSrtpMSIKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.SRTP_MSI_KEYS.value())));
        clientFSInfo.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value())));
        clientFSInfo.setOfflineRecordingForMCData(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.THIRD_PARTY_DATA_RECODING.value())));
        clientFSInfo.setHybridiOSPTTClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,
                KnConstants.FEATURE_SET.HYBRID_IOS_CLIENT.value())));

        String corpAdminFS = xDMResponse.getCorpAdminFS2();
        corpAdminFSInfo.setInstaPOC(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.INSTAPOC.value())));
        corpAdminFSInfo.setMissedCallAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MISSEDCALLALERT.value())));
        corpAdminFSInfo.setCallEndedAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.CALLENDEDALERT.value())));
        corpAdminFSInfo.setLocationSubscription(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.LOCATIONSUBSCRIPTION.value())));
        corpAdminFSInfo.setSupervisoryOverride(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.SUPERVISORYOVERRIDE.value())));
        corpAdminFSInfo.setBroadcastGrpService(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value())));
        corpAdminFSInfo.setTuSms(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.TUSMS.value())));
        corpAdminFSInfo.setXcapDocDiff(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.XCAPDOCDIFF.value())));
        corpAdminFSInfo.setPocOverWifi(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.POCOVERWIFI.value())));
        corpAdminFSInfo.setHttpsSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.HTTPSSUPPORT.value())));
        corpAdminFSInfo.setPagingMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.PAGMSGSUPPORT.value())));
        corpAdminFSInfo.setReloginMessageSupport(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.RELOGINMSGSUPPORT.value())));
        corpAdminFSInfo.setTalkGrpSelectServer(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.TLKGRPSELSERVER.value())));
        corpAdminFSInfo.setPresenceUpdateReduction(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PRUPDATEREDUCTION.value())));
        corpAdminFSInfo.setJitterStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.JITTERSTATS.value())));
        corpAdminFSInfo.setHistoryBasedPresence(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.HISTBASEDPRES.value())));
        corpAdminFSInfo.setDecouplePresenceAndCall(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.DECOUPPRESCALL.value())));
        corpAdminFSInfo.setPeriodicClientLogsAndReport(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PERICLIENTLOGS.value())));
        corpAdminFSInfo.setOnDemandClientLogs(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.ONDEMCLIENTLOGS.value())));
        corpAdminFSInfo.setOnDemandLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.ONDEMLOCATION.value())));
        corpAdminFSInfo.setTalkGroupScanningClient(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value())));
        corpAdminFSInfo
                .setBatteryUsageOptimization(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                        KnConstants.FEATURE_SET.BATTERYUSAGEOPTIMIZATION.value())));
        corpAdminFSInfo.setTalkGrpSelectClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.TLKGRPSELCLIENT.value())));
        // New Feature Bit Enhancemet 8.1.2.
        corpAdminFSInfo.setPushToText(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value())));
        corpAdminFSInfo.setPushToMultimedia(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value())));
        corpAdminFSInfo.setPushToLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.PUSHTOLOCATION.value())));
        corpAdminFSInfo.setUrgentMsgOrig(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.URGENTMSGORIG.value())));
        corpAdminFSInfo.setGeoFenceFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.GEOFENCEFEATURE.value())));
        corpAdminFSInfo.setGrpMemLoc(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.GROUPMEMLOC.value())));
        corpAdminFSInfo.setXcapCouchbaseClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.XCAPCOUCHCLIENT.value())));
        corpAdminFSInfo.setVoiceMsgFallback(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.VOICEMSGFALLBACK.value())));
        corpAdminFSInfo.setMediaReconnect3G(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.RESTRICTAVAILABILITY.value())));
        corpAdminFSInfo.setSessionParticipants(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.SESSPARTTOORIG.value())));
        corpAdminFSInfo.setClientUIStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.CLIENTUISTATS.value())));
        corpAdminFSInfo.setgCMPushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.GCMPUSHNOTIFICATION.value())));
        corpAdminFSInfo.setRemotePushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.REMOTEPUSHNOTIFICATION.value())));
        corpAdminFSInfo.setPttRadioClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.PTTRADIOCLIENT.value())));
        corpAdminFSInfo.setBreadcrumb(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.BREADCUMB.value())));
        corpAdminFSInfo.setInterOpFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.INTEROPFEATURE.value())));
        corpAdminFSInfo.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.AMBIENTLISTENING.value())));
        corpAdminFSInfo.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.DISCRETELISTENING.value())));
        corpAdminFSInfo.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.USERCHECK.value())));
        corpAdminFSInfo.setUserService(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.USERENABLE.value())));
        corpAdminFSInfo.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.EMERGENCY.value())));
        corpAdminFSInfo.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCVIDEOTX.value())));
        corpAdminFSInfo.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCVIDEORX.value())));
        corpAdminFSInfo.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value())));
        corpAdminFSInfo.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value())));
        corpAdminFSInfo.setResPSCSservice(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.RESTRICTIONOFPSCSSERVICE.value())));
        corpAdminFSInfo.setLmrROIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.LMRROIP.value())));
        corpAdminFSInfo.setLmrP25(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.LMRP25.value())));
        corpAdminFSInfo.setLmrWRG(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.LMRWRG.value())));
        corpAdminFSInfo.setUserProfileMgmt(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.USERPROFILEMGMT.value())));
        corpAdminFSInfo.setE2eSRTP(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.E2ESRTP.value())));
        corpAdminFSInfo.setAffiliation(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.AFFILIATIONFEATURE.value())));
        corpAdminFSInfo.setAffiliationMon(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.AFFILIATIONOTHERMONITORING.value())));
        corpAdminFSInfo.setRega(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.REGA.value())));
        corpAdminFSInfo.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCDEVICE.value())));
        corpAdminFSInfo.setMikeySakke(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MIKEY_SAKKE.value())));
        corpAdminFSInfo.setMcpttUser(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCTTPUSER.value())));
        corpAdminFSInfo.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.WDSPATCHING.value())));
        corpAdminFSInfo.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.WDSRECORDING.value())));
        corpAdminFSInfo.setDataGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.DATAGROUP.value())));
        corpAdminFSInfo.setMcDataMsgStore(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCDATAMESSAGESTORE.value())));
        corpAdminFSInfo.setMsgStoreObjDelRest(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MESSAGESTOREOBJECTDELETERESTRICTION.value())));
        corpAdminFSInfo.setMultiVideoSession(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MULTIPLESIMULTANEOUSVIDEOSESSIONS.value())));
        corpAdminFSInfo.setMcDataPubGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCDATAPUBLICGROUPMSGFEATURE.value())));
        corpAdminFSInfo.setMcDataUserReGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCDATAUSERREGROUP.value())));
        corpAdminFSInfo.setMcxGroupReGroupAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCXGROUPREGROUPAU.value())));
        corpAdminFSInfo.setMcxGroupReGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MCXGROUPREGROUP.value())));
        corpAdminFSInfo.setF5ActiveActive(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.F5_ACTIVE_ACTIVE.value())));
        corpAdminFSInfo.setSupportDualIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.SUPPORT_DUAL_IP.value())));
        corpAdminFSInfo.setMcDataUserRegrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MC_DATA_USER_REGRP.value())));
        corpAdminFSInfo.setGeoFence3gpp(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.GEO_FENCE_3GPP.value())));
        corpAdminFSInfo.setBlastToneGrpMember(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.BLAST_TONE_GRP_MEMBER.value())));
        corpAdminFSInfo.setBlastToneGrpOwner(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.BLAST_TONE_GRP_OWNER.value())));
        corpAdminFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.FREQUENCY_SELECT.value())));
        corpAdminFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.CODED_CLEAR.value())));
        corpAdminFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.PBX_SUPPORT.value())));
        corpAdminFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.COMMON_CONTACT_LIST.value())));
        corpAdminFSInfo.setManDownAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MAN_DOWN_AU.value())));
        corpAdminFSInfo.setManDownCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.MAN_DOWN_CAPABILITY.value())));
        corpAdminFSInfo.setLoneWorkerAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.LONE_WORKER_AU.value())));
        corpAdminFSInfo.setLoneWorkerCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.LONE_WORKER_CAPABILITY.value())));
        corpAdminFSInfo.setPttRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.PTT_RECORDING.value())));
        corpAdminFSInfo.setDataRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.DATA_RECORDING.value())));
        corpAdminFSInfo.setVideoRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.VIDEO_RECORDING.value())));
        corpAdminFSInfo.setSrtpMikeySakkeKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.SRTP_MIKEY_SAKKE_KEYS.value())));
        corpAdminFSInfo.setSrtpMSIKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.SRTP_MSI_KEYS.value())));
        corpAdminFSInfo.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value())));
        corpAdminFSInfo.setOfflineRecordingForMCData(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.THIRD_PARTY_DATA_RECODING.value())));
        corpAdminFSInfo.setHybridiOSPTTClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,
                KnConstants.FEATURE_SET.HYBRID_IOS_CLIENT.value())));

        String subsFS = xDMResponse.getSubsFeatureSet2();
        subsFSInfo.setInstaPOC(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.INSTAPOC.value())));
        subsFSInfo.setMissedCallAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MISSEDCALLALERT.value())));
        subsFSInfo.setCallEndedAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.CALLENDEDALERT.value())));
        subsFSInfo.setLocationSubscription(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.LOCATIONSUBSCRIPTION.value())));
        subsFSInfo.setSupervisoryOverride(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.SUPERVISORYOVERRIDE.value())));
        subsFSInfo.setBroadcastGrpService(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value())));
        subsFSInfo.setTuSms(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.TUSMS.value())));
        subsFSInfo.setXcapDocDiff(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.XCAPDOCDIFF.value())));
        subsFSInfo.setPocOverWifi(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.POCOVERWIFI.value())));
        subsFSInfo.setHttpsSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.HTTPSSUPPORT.value())));
        subsFSInfo.setPagingMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.PAGMSGSUPPORT.value())));
        subsFSInfo.setReloginMessageSupport(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.RELOGINMSGSUPPORT.value())));
        subsFSInfo.setTalkGrpSelectServer(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.TLKGRPSELSERVER.value())));
        subsFSInfo.setPresenceUpdateReduction(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PRUPDATEREDUCTION.value())));
        subsFSInfo.setJitterStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.JITTERSTATS.value())));
        subsFSInfo.setHistoryBasedPresence(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.HISTBASEDPRES.value())));
        subsFSInfo.setDecouplePresenceAndCall(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.DECOUPPRESCALL.value())));
        subsFSInfo.setPeriodicClientLogsAndReport(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PERICLIENTLOGS.value())));
        subsFSInfo.setOnDemandClientLogs(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.ONDEMCLIENTLOGS.value())));
        subsFSInfo.setOnDemandLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.ONDEMLOCATION.value())));
        subsFSInfo.setTalkGroupScanningClient(String.valueOf(KnGeneralUtil
                .getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value())));
        subsFSInfo
                .setBatteryUsageOptimization(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                        KnConstants.FEATURE_SET.BATTERYUSAGEOPTIMIZATION.value())));
        subsFSInfo.setTalkGrpSelectClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.TLKGRPSELCLIENT.value())));
        // New Feature Bit Enhancemet 8.1.2.
        subsFSInfo.setPushToText(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value())));
        subsFSInfo.setPushToMultimedia(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value())));
        subsFSInfo.setPushToLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.PUSHTOLOCATION.value())));
        subsFSInfo.setUrgentMsgOrig(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.URGENTMSGORIG.value())));
        subsFSInfo.setGeoFenceFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.GEOFENCEFEATURE.value())));
        subsFSInfo.setGrpMemLoc(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.GROUPMEMLOC.value())));
        subsFSInfo.setXcapCouchbaseClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.XCAPCOUCHCLIENT.value())));
        subsFSInfo.setVoiceMsgFallback(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.VOICEMSGFALLBACK.value())));
        subsFSInfo.setMediaReconnect3G(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.RESTRICTAVAILABILITY.value())));
        subsFSInfo.setSessionParticipants(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.SESSPARTTOORIG.value())));
        subsFSInfo.setClientUIStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.CLIENTUISTATS.value())));
        subsFSInfo.setgCMPushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.GCMPUSHNOTIFICATION.value())));
        subsFSInfo.setRemotePushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.REMOTEPUSHNOTIFICATION.value())));
        subsFSInfo.setPttRadioClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.PTTRADIOCLIENT.value())));
        subsFSInfo.setBreadcrumb(String.valueOf(
                KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.BREADCUMB.value())));
        subsFSInfo.setInterOpFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.INTEROPFEATURE.value())));
        subsFSInfo.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.AMBIENTLISTENING.value())));
        subsFSInfo.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.DISCRETELISTENING.value())));
        subsFSInfo.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.USERCHECK.value())));
        subsFSInfo.setUserService(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.USERENABLE.value())));
        subsFSInfo.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.EMERGENCY.value())));
        subsFSInfo.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCVIDEOTX.value())));
        subsFSInfo.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCVIDEORX.value())));
        subsFSInfo.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value())));
        subsFSInfo.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value())));
        subsFSInfo.setResPSCSservice(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.RESTRICTIONOFPSCSSERVICE.value())));
        subsFSInfo.setLmrROIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.LMRROIP.value())));
        subsFSInfo.setLmrP25(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.LMRP25.value())));
        subsFSInfo.setLmrWRG(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.LMRWRG.value())));
        subsFSInfo.setUserProfileMgmt(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.USERPROFILEMGMT.value())));
        subsFSInfo.setE2eSRTP(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.E2ESRTP.value())));
        subsFSInfo.setAffiliation(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.AFFILIATIONFEATURE.value())));
        subsFSInfo.setAffiliationMon(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.AFFILIATIONOTHERMONITORING.value())));
        subsFSInfo.setRega(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.REGA.value())));
        subsFSInfo.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCDEVICE.value())));
        subsFSInfo.setMikeySakke(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MIKEY_SAKKE.value())));
        subsFSInfo.setMcpttUser(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCTTPUSER.value())));
        subsFSInfo.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.WDSPATCHING.value())));
        subsFSInfo.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.WDSRECORDING.value())));
        subsFSInfo.setDataGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.DATAGROUP.value())));
        subsFSInfo.setMcDataMsgStore(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCDATAMESSAGESTORE.value())));
        subsFSInfo.setMsgStoreObjDelRest(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MESSAGESTOREOBJECTDELETERESTRICTION.value())));
        subsFSInfo.setMultiVideoSession(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MULTIPLESIMULTANEOUSVIDEOSESSIONS.value())));
        subsFSInfo.setMcDataPubGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCDATAPUBLICGROUPMSGFEATURE.value())));
        subsFSInfo.setMcDataUserReGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCDATAUSERREGROUP.value())));
        subsFSInfo.setMcxGroupReGroupAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCXGROUPREGROUPAU.value())));
        subsFSInfo.setMcxGroupReGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MCXGROUPREGROUP.value())));
        subsFSInfo.setF5ActiveActive(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.F5_ACTIVE_ACTIVE.value())));
        subsFSInfo.setSupportDualIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.SUPPORT_DUAL_IP.value())));
        subsFSInfo.setMcDataUserRegrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MC_DATA_USER_REGRP.value())));
        subsFSInfo.setGeoFence3gpp(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.GEO_FENCE_3GPP.value())));
        subsFSInfo.setBlastToneGrpMember(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.BLAST_TONE_GRP_MEMBER.value())));
        subsFSInfo.setBlastToneGrpOwner(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.BLAST_TONE_GRP_OWNER.value())));
        subsFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.FREQUENCY_SELECT.value())));
        subsFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.CODED_CLEAR.value())));
        subsFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.PBX_SUPPORT.value())));
        subsFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.COMMON_CONTACT_LIST.value())));
        subsFSInfo.setManDownAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MAN_DOWN_AU.value())));
        subsFSInfo.setManDownCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.MAN_DOWN_CAPABILITY.value())));
        subsFSInfo.setLoneWorkerAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.LONE_WORKER_AU.value())));
        subsFSInfo.setLoneWorkerCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.LONE_WORKER_CAPABILITY.value())));
        subsFSInfo.setPttRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.PTT_RECORDING.value())));
        subsFSInfo.setDataRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.DATA_RECORDING.value())));
        subsFSInfo.setVideoRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.VIDEO_RECORDING.value())));
        subsFSInfo.setSrtpMikeySakkeKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.SRTP_MIKEY_SAKKE_KEYS.value())));
        subsFSInfo.setSrtpMSIKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.SRTP_MSI_KEYS.value())));
        subsFSInfo.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value())));
        subsFSInfo.setOfflineRecordingForMCData(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.THIRD_PARTY_DATA_RECODING.value())));
        subsFSInfo.setHybridiOSPTTClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,
                KnConstants.FEATURE_SET.HYBRID_IOS_CLIENT.value())));

        serverConfigInfo.setPoCServerName(xDMResponse.getPoCHome());
        serverConfigInfo.setPresenceServerName(xDMResponse.getPresenceHome());
        serverConfigInfo.setXDMServerName(xDMResponse.getXDMSHome());

        int pocStatus = xDMResponse.getServiceAuthStatus();
        if (pocStatus == DB_POC_STATUS.PROVISIONED.value())
            subsStatusInfo.setPoCStatus(Integer.toString(POC_STATUS.PROVISIONED.value()));
        else if (pocStatus == DB_POC_STATUS.ACTIVATED.value())
            subsStatusInfo.setPoCStatus(Integer.toString(POC_STATUS.ACTIVATED.value()));
        else if (pocStatus == DB_POC_STATUS.DEACTIVATED.value())
            subsStatusInfo.setPoCStatus(Integer.toString(POC_STATUS.DEACTIVATED.value()));

        //ServiceAuthStatus set by AuthUser and Operator
        subsStatusInfo.setPoCStatusAU(String.valueOf(xDMResponse.getPoCStatusAU()));
        subsStatusInfo.setPoCStatusOP(String.valueOf(xDMResponse.getPoCStatusOP()));

        // added for custom changes
        Map<String, Object> customizedMap = null;
        // add response map from server
        customizedMap = xDMResponse.getCustomParamMap();
        if (customizedMap != null && !customizedMap.isEmpty()) {
            // get properties from path
            List<KnCustomData> customDataLists = new ArrayList<KnCustomData>();
            for (Map.Entry<String, Object> entry : customizedMap.entrySet()) {
                KnCustomData customData = new KnCustomData();
                if (customKeys.contains(entry.getKey())) {
                    customData.setKey(entry.getKey());
                    customData.setValue(String.valueOf(entry.getValue()));
                    customDataLists.add(customData);
                }
            }

            KnCustomData[] customData = new KnCustomData[customDataLists.size()];
            for (int i = 0; i < customDataLists.size(); i++) {
                customData[i] = customDataLists.get(i);
            }
            customInfo.setCustomData(customData);
            resp.setCustomInfo(customInfo);
        }
        // Tier Package Addition:
        Map<String, Integer> pkgIds = null;
        if (xDMResponse.getPkgIdMap() != null) {
            pkgIds = xDMResponse.getPkgIdMap().get(ADD_PKG_CODES);
        }
        if (pkgIds != null && !pkgIds.isEmpty()) {
            knLogger.debug(methodName, "getSubs :  pkgIds", pkgIds);
            KnPackageInfo packageInfo = new KnPackageInfo();
            List<String> addonPkgList = new ArrayList<>();
            pkgIds.forEach((pkgCode, pkgValue) -> {
                if (pkgValue.equals(TIER_PKG_CODE)) {
                    packageInfo.setTierPkgId(pkgCode);
                } else {
                    addonPkgList.add(pkgCode);
                }
            });
            String addonPkgs[] = addonPkgList.toArray(new String[addonPkgList.size()]);
            KnAddonPackageInfo addonPackageInfo = new KnAddonPackageInfo();
            addonPackageInfo.setType(addonPkgs);
            packageInfo.setAddOnPkgId(addonPackageInfo);
            resp.setPackageInfo(packageInfo);
        }
        resp.setSubsProvisionInfo(subsProvInfo);
        resp.setServerConfigInfo(serverConfigInfo);
        resp.setSubsStatusInfo(subsStatusInfo);
        resp.setSubsAddlInfo(subsAddlInfo);
        resp.setFeatureBitInfo(featureBitInfo);
        resp.setClientFSInfo(clientFSInfo);
        resp.setCorpAdminFSInfo(corpAdminFSInfo);
        resp.setSubscriberFSInfo(subsFSInfo);
        resp.setDeviceInfo(deviceInfo);
        resp.setDeviceId(xDMResponse.getDeviceId());
        util.populateXdmResp((KnStatusInfo) resp, xDMResponse);
        util.populateXDMFailureDetails((KnStatusInfo) resp, xDMResponse);
    }

    public ICorpResponseDTO getSubscriberDetailsResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getSubscriberDetailsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonSubsDetailsResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnCorpSubsInfoRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnCorpSubsInfoRespDTO xDMResponse = (KnCorpSubsInfoRespDTO) obj;
            knLogger.debug(methodName, "P  rocessing XDM Server response - ", xDMResponse);
            // resp.set
            int xdmStatus = xDMResponse.getResponseStatus();
            knLogger.info(methodName, "xdmStatus - ", xdmStatus);
            if (xdmStatus == 0) {
                // response code SUCCESS got from Request Response Framework
                knLogger.debug(methodName, "Response OBJ : ", obj);
                KnJsonMobileInfo retrievedMobileInfo = new KnJsonMobileInfo();
                KnJsonSubsProvisionInfo subsProvInfo = new KnJsonSubsProvisionInfo();
                KnJsonRoamingTypes roamTypes = new KnJsonRoamingTypes();
                KnJsonServerConfigInfo serverConfigInfo = new KnJsonServerConfigInfo();
                KnJsonSubsStatusInfo subsStatusInfo = new KnJsonSubsStatusInfo();
                // added for custom changes
                KnJsonSubsAddlInfo subsAddlInfo = new KnJsonSubsAddlInfo();
                KnJsonFeatureBitInfo featureBitInfo = new KnJsonFeatureBitInfo();
                KnJsonFeatureBitInfo clientFSInfo = new KnJsonFeatureBitInfo();
                KnJsonFeatureBitInfo corpAdminFSInfo = new KnJsonFeatureBitInfo();
                KnJsonFeatureBitInfo subsFSInfo = new KnJsonFeatureBitInfo();
                KnJsonDeviceInfo deviceInfo = new KnJsonDeviceInfo();
                KnJsonCustomInfo customInfo = new KnJsonCustomInfo();
                KnJsonCameraInfo cameraInfo = new KnJsonCameraInfo();

                if (xDMResponse.getCameraInfo() != null) {
                    cameraInfo.setIpIdentifier(xDMResponse.getCameraInfo().getIpIdentifier());
                    cameraInfo.setCameraSerialId(xDMResponse.getCameraInfo().getCameraSerialId());
                    resp.setCameraInfo(cameraInfo);
                }

                retrievedMobileInfo.setMdn(xDMResponse.getMdn());
                retrievedMobileInfo.setImei(xDMResponse.getIMEI());

                subsProvInfo.setMobileInfo(retrievedMobileInfo);
                subsProvInfo.setAccountId(xDMResponse.getAccountId());
                subsProvInfo.setAffiliateId(xDMResponse.getAffiliateId());
                String networkName = xDMResponse.getNetworkName();
                subsProvInfo.setNetworkName(networkName);
                subsProvInfo.setPairingInd(Boolean.toString(xDMResponse.getPairingInd()));
                subsProvInfo.setPayType(Integer.toString(xDMResponse.getPayType()));

                if (xDMResponse.getPublicSubscriptionType() == PUBLIC_SUBSCRIPTION_TYPE.PUBLIC.value()
                        && xDMResponse.getCorporateSubscriptionType() == CORP_SUBSCRIPTION_TYPE.CORPORATE.value())
                    subsProvInfo.setSubscriptionType(Integer.toString(SUBSCRIPTION_TYPES.CORPORATE_AND_PUBLIC.value()));
                else if (xDMResponse.getCorporateSubscriptionType() == CORP_SUBSCRIPTION_TYPE.CORPORATE.value())
                    subsProvInfo.setSubscriptionType(Integer.toString(SUBSCRIPTION_TYPES.CORPORATE.value()));
                else if (xDMResponse.getPublicSubscriptionType() == PUBLIC_SUBSCRIPTION_TYPE.PUBLIC.value())
                    subsProvInfo.setSubscriptionType(Integer.toString(SUBSCRIPTION_TYPES.PUBLIC.value()));

                ArrayList<Integer> roamingTypes = (ArrayList<Integer>) xDMResponse.getRoamingType();
                if (roamingTypes.contains(-1)) {
                    knLogger.debug(methodName, "roaming type contains -1");
                    String[] roamingTypeArray = new String[]{KnCorpServiceConstants.NOT_APPLICABLE};
                    roamTypes.setType(roamingTypeArray);
                    subsProvInfo.setRoamingType(roamTypes);
                    subsAddlInfo.setRoamingAllowed(KnCorpServiceConstants.NOT_APPLICABLE);
                } else {
                    String[] roamingTypesArray = new String[roamingTypes.size()];
                    for (int i = 0; i < roamingTypes.size(); i++) {
                        roamingTypesArray[i] = String.valueOf(roamingTypes.get(i));
                    }
                    roamTypes.setType(roamingTypesArray);
                    subsProvInfo.setRoamingType(roamTypes);
                    subsAddlInfo.setRoamingAllowed(String.valueOf(xDMResponse.getRoamingAllowed()));
                }
                // added for 7.2 changes
                // set client type , email address and dispatch grp member
                subsProvInfo.setSubsClientType(String.valueOf(xDMResponse.getSubscriberClientType()));
                subsProvInfo.setEMailAddress(xDMResponse.getEmailAddress());
                subsProvInfo.setCorporateName(xDMResponse.getCorporateName());
                subsProvInfo.setExtGatewayId(xDMResponse.getExtGatewayId());
                subsAddlInfo.setDispatchGrpMember(String.valueOf(xDMResponse.getDispatchGroupMember()));
                subsAddlInfo.setInternalCorpID(String.valueOf(xDMResponse.getCorpId()));
                subsAddlInfo.setUserAgent(xDMResponse.getUserAgent());
                subsAddlInfo.setSubsCreationTime(String.valueOf(xDMResponse.getSubsCreationTime()));
                if (xDMResponse.getCameraType() != null) {
                    subsAddlInfo.setCameraType(String.valueOf(xDMResponse.getCameraType()));
                }
                KnUserAgentDTO userAgentDTO = getDetailsFromUserAgent(xDMResponse.getUserAgent());
                if (userAgentDTO != null) {
                    subsAddlInfo.setProtocolVersion(userAgentDTO.getProtocolVersion());
                    deviceInfo.setManufacturer(userAgentDTO.getManufactName());
                    deviceInfo.setOS(userAgentDTO.getOsName());
                    deviceInfo.setModel(userAgentDTO.getDeviceName());
                    deviceInfo.setApplication(userAgentDTO.getAppName() + "-" + userAgentDTO.getAppVersion());
                }
                if (xDMResponse.getLastActivationTime() != 0) {
                    subsAddlInfo.setLastActivationTime(String.valueOf(xDMResponse.getLastActivationTime()));
                }
                subsAddlInfo.setBillingMDN(xDMResponse.getBillingMDN());
                subsAddlInfo.setUserID(xDMResponse.getTpUser());
                subsAddlInfo.setVendorID(xDMResponse.getTpAccount());
                // set dispatchType and userId for dispatch client
                subsAddlInfo.setDispatchType(String.valueOf(xDMResponse.getDispatchType()));
                if (xDMResponse.getUserId() != null) subsAddlInfo.setSubsUserID(xDMResponse.getUserId().toLowerCase());
                subsAddlInfo.setAliasMdn(xDMResponse.getAliasMdn());
                subsAddlInfo.setLicenseType(String.valueOf(xDMResponse.getLicenseType()));
                subsAddlInfo.setSegmtIndc(xDMResponse.getSegmtIndc());
                subsAddlInfo.setTmpPwd(xDMResponse.getTmpPwd());
                subsAddlInfo.setTmpPwdExpiry(xDMResponse.getTmpPwdExpiry());
                subsAddlInfo.setMcId(xDMResponse.getMcId());
                subsAddlInfo.setMcpttId(xDMResponse.getMcpttId());
                subsAddlInfo.setMcVideoId(xDMResponse.getMcVideoId());
                subsAddlInfo.setMcDataId(xDMResponse.getMcDataId());
                subsAddlInfo.setUserProfileIndex(String.valueOf(xDMResponse.getUserProfileIndex()));
                subsAddlInfo.setUserProfileName(xDMResponse.getUserProfileName());
                subsAddlInfo.setIsDefaultProfile(String.valueOf(xDMResponse.getIsDefaultProfile()));
                subsAddlInfo.setOnBoardingMailsReqd(String.valueOf(xDMResponse.getOnBoardingMailReq()));
                subsAddlInfo.setMcpttCompliance(String.valueOf(xDMResponse.getMcpttCompliance()));
                if (xDMResponse.getPttSettingDocId() != null) {
                    subsAddlInfo.setPttSettingDocId(xDMResponse.getPttSettingDocId());
                }
                String activeFS = xDMResponse.getActiveFS2();
                featureBitInfo.setInstaPOC(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.INSTAPOC.value())));
                featureBitInfo.setMissedCallAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MISSEDCALLALERT.value())));
                featureBitInfo.setCallEndedAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.CALLENDEDALERT.value())));
                featureBitInfo.setLocationSubscription(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.LOCATIONSUBSCRIPTION.value())));
                featureBitInfo.setSupervisoryOverride(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.SUPERVISORYOVERRIDE.value())));
                featureBitInfo.setBroadcastGrpService(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value())));
                featureBitInfo.setTuSms(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.TUSMS.value())));
                featureBitInfo.setXcapDocDiff(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.XCAPDOCDIFF.value())));
                featureBitInfo.setPocOverWifi(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.POCOVERWIFI.value())));
                featureBitInfo.setHttpsSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.HTTPSSUPPORT.value())));
                featureBitInfo.setPagingMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PAGMSGSUPPORT.value())));
                featureBitInfo.setReloginMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.RELOGINMSGSUPPORT.value())));
                featureBitInfo.setTalkGrpSelectServer(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.TLKGRPSELSERVER.value())));
                featureBitInfo.setPresenceUpdateReduction(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PRUPDATEREDUCTION.value())));
                featureBitInfo.setJitterStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.JITTERSTATS.value())));
                featureBitInfo.setHistoryBasedPresence(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.HISTBASEDPRES.value())));
                featureBitInfo.setDecouplePresenceAndCall(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.DECOUPPRESCALL.value())));
                featureBitInfo.setPeriodicClientLogsAndReport(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PERICLIENTLOGS.value())));
                featureBitInfo.setOnDemandClientLogs(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.ONDEMCLIENTLOGS.value())));
                featureBitInfo.setOnDemandLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value())));
                featureBitInfo.setTalkGroupScanningClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value())));
                featureBitInfo.setBatteryUsageOptimization(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.BATTERYUSAGEOPTIMIZATION.value())));
                featureBitInfo.setTalkGrpSelectClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.TLKGRPSELCLIENT.value())));
                // New Feature Bit Enhancemet 8.1.2.
                knLogger.debug(methodName, "pushtoTest:", KnConstants.FEATURE_SET.PUSHTOTEXT.value(), " featureBitInfo :", featureBitInfo);
                //MINT-13083 - pushToText:- if (ActiveFS2#33=1 or ActiveFS2#64=1), then set value true; else set value as false.
                featureBitInfo.setPushToText(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value()) ||
                        KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCDATASDS.value())));
                //MINT-13083 - pushToMultimedia:- if (ActiveFS2#34=1 or ActiveFS2#65=1), then set value true; else set value as false.
                featureBitInfo.setPushToMultimedia(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value()) ||
                        KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCDATAFD.value())));
                //MINT-13083 - pushToLocation:- if (ActiveFS2#35=1 or ActiveFS2#64=1), then set value true; else set value as false.
                featureBitInfo.setPushToLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PUSHTOLOCATION.value()) ||
                        KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCDATASDS.value())));
                featureBitInfo.setUrgentMsgOrig(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.URGENTMSGORIG.value())));
                featureBitInfo.setGeoFenceFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.GEOFENCEFEATURE.value())));
                featureBitInfo.setGrpMemLoc(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.GROUPMEMLOC.value())));
                featureBitInfo.setXcapCouchbaseClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.XCAPCOUCHCLIENT.value())));
                featureBitInfo.setVoiceMsgFallback(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.VOICEMSGFALLBACK.value())));
                featureBitInfo.setMediaReconnect3G(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.RESTRICTAVAILABILITY.value())));
                featureBitInfo.setSessionParticipants(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.SESSPARTTOORIG.value())));
                featureBitInfo.setClientUIStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.CLIENTUISTATS.value())));
                featureBitInfo.setgCMPushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.GCMPUSHNOTIFICATION.value())));
                featureBitInfo.setRemotePushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.REMOTEPUSHNOTIFICATION.value())));
                featureBitInfo.setPttRadioClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PTTRADIOCLIENT.value())));
                featureBitInfo.setBreadcrumb(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.BREADCUMB.value())));
                featureBitInfo.setInterOpFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.INTEROPFEATURE.value())));
                featureBitInfo.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.AMBIENTLISTENING.value())));
                featureBitInfo.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.DISCRETELISTENING.value())));
                featureBitInfo.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.USERCHECK.value())));
                featureBitInfo.setUserService(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.USERENABLE.value())));
                featureBitInfo.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.EMERGENCY.value())));
                featureBitInfo.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCVIDEORX.value())));
                featureBitInfo.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCVIDEOTX.value())));
                featureBitInfo.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value())));
                featureBitInfo.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value())));
                featureBitInfo.setResPSCSservice(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.RESTRICTIONOFPSCSSERVICE.value())));
                featureBitInfo.setLmrROIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.LMRROIP.value())));
                featureBitInfo.setLmrP25(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.LMRP25.value())));
                featureBitInfo.setLmrWRG(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.LMRWRG.value())));
                featureBitInfo.setUserProfileMgmt(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.USERPROFILEMGMT.value())));
                featureBitInfo.setE2eSRTP(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.E2ESRTP.value())));
                featureBitInfo.setAffiliation(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.AFFILIATIONFEATURE.value())));
                featureBitInfo.setAffiliationMon(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.AFFILIATIONOTHERMONITORING.value())));
                featureBitInfo.setRega(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.REGA.value())));
                featureBitInfo.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCDEVICE.value())));
                featureBitInfo.setMikeySakke(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MIKEY_SAKKE.value())));
                featureBitInfo.setMcpttUser(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCTTPUSER.value())));
                featureBitInfo.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.WDSPATCHING.value())));
                featureBitInfo.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.WDSRECORDING.value())));
                featureBitInfo.setDataGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.DATAGROUP.value())));
                featureBitInfo.setMcDataMsgStore(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCDATAMESSAGESTORE.value())));
                featureBitInfo.setMsgStoreObjDelRest(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MESSAGESTOREOBJECTDELETERESTRICTION.value())));
                featureBitInfo.setMultiVideoSession(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MULTIPLESIMULTANEOUSVIDEOSESSIONS.value())));
                featureBitInfo.setMcDataPubGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCDATAPUBLICGROUPMSGFEATURE.value())));
                featureBitInfo.setMcDataUserReGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCDATAUSERREGROUP.value())));
                featureBitInfo.setMcxGroupReGroupAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCXGROUPREGROUPAU.value())));
                featureBitInfo.setMcxGroupReGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MCXGROUPREGROUP.value())));
                featureBitInfo.setF5ActiveActive(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.F5_ACTIVE_ACTIVE.value())));
                featureBitInfo.setSupportDualIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.SUPPORT_DUAL_IP.value())));
                featureBitInfo.setMcDataUserRegrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.MC_DATA_USER_REGRP.value())));
                featureBitInfo.setGeoFence3gpp(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.GEO_FENCE_3GPP.value())));
                featureBitInfo.setBlastToneGrpMember(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.BLAST_TONE_GRP_MEMBER.value())));
                featureBitInfo.setBlastToneGrpOwner(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.BLAST_TONE_GRP_OWNER.value())));
                featureBitInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.FREQUENCY_SELECT.value())));
                featureBitInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.CODED_CLEAR.value())));
                featureBitInfo.setPbxSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.PBX_SUPPORT.value())));
                featureBitInfo.setCommonContactList(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS, KnConstants.FEATURE_SET.COMMON_CONTACT_LIST.value())));
                featureBitInfo.setManDownAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.MAN_DOWN_AU.value())));
                featureBitInfo.setManDownCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.MAN_DOWN_CAPABILITY.value())));
                featureBitInfo.setLoneWorkerAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.LONE_WORKER_AU.value())));
                featureBitInfo.setLoneWorkerCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.LONE_WORKER_CAPABILITY.value())));
                featureBitInfo.setPttRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.PTT_RECORDING.value())));
                featureBitInfo.setDataRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.DATA_RECORDING.value())));
                featureBitInfo.setVideoRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.VIDEO_RECORDING.value())));
                featureBitInfo.setSrtpMikeySakkeKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.SRTP_MIKEY_SAKKE_KEYS.value())));
                featureBitInfo.setSrtpMSIKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.SRTP_MSI_KEYS.value())));
                featureBitInfo.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value())));
                featureBitInfo.setOfflineRecordingForMCData(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.THIRD_PARTY_DATA_RECODING.value())));
                featureBitInfo.setHybridiOSPTTClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.HYBRID_IOS_CLIENT.value())));
                featureBitInfo.setAmperGWClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.AMPER_GW_CLIENT.value())));
                featureBitInfo.setDualSimClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.DUAL_SIM_CLIENT.value())));
                featureBitInfo.setLargeAgencyDispatch(String.valueOf(KnGeneralUtil.getFeatureBitValue(activeFS,KnConstants.FEATURE_SET.LARGE_AGENCY_DISPATCH.value())));

                String clientFS = xDMResponse.getClientFS2();
                // This is to set active FS 45th bit from response
                clientFSInfo.setInstaPOC(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.INSTAPOC.value())));
                clientFSInfo.setMissedCallAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MISSEDCALLALERT.value())));
                clientFSInfo.setCallEndedAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.CALLENDEDALERT.value())));
                clientFSInfo.setLocationSubscription(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.LOCATIONSUBSCRIPTION.value())));
                clientFSInfo.setSupervisoryOverride(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.SUPERVISORYOVERRIDE.value())));
                clientFSInfo.setBroadcastGrpService(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value())));
                clientFSInfo.setTuSms(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.TUSMS.value())));
                clientFSInfo.setXcapDocDiff(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.XCAPDOCDIFF.value())));
                clientFSInfo.setPocOverWifi(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.POCOVERWIFI.value())));
                clientFSInfo.setHttpsSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.HTTPSSUPPORT.value())));
                clientFSInfo.setPagingMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PAGMSGSUPPORT.value())));
                clientFSInfo.setReloginMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.RELOGINMSGSUPPORT.value())));
                clientFSInfo.setTalkGrpSelectServer(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.TLKGRPSELSERVER.value())));
                clientFSInfo.setPresenceUpdateReduction(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PRUPDATEREDUCTION.value())));
                clientFSInfo.setJitterStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.JITTERSTATS.value())));
                clientFSInfo.setHistoryBasedPresence(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.HISTBASEDPRES.value())));
                clientFSInfo.setDecouplePresenceAndCall(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.DECOUPPRESCALL.value())));
                clientFSInfo.setPeriodicClientLogsAndReport(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PERICLIENTLOGS.value())));
                clientFSInfo.setOnDemandClientLogs(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.ONDEMCLIENTLOGS.value())));
                clientFSInfo.setOnDemandLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value())));
                clientFSInfo.setTalkGroupScanningClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value())));
                clientFSInfo.setBatteryUsageOptimization(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.BATTERYUSAGEOPTIMIZATION.value())));
                clientFSInfo.setTalkGrpSelectClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.TLKGRPSELCLIENT.value())));
                // New Feature Bit Enhancemet 8.1.2.
                clientFSInfo.setPushToText(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value())));
                clientFSInfo.setPushToMultimedia(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value())));
                clientFSInfo.setPushToLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PUSHTOLOCATION.value())));
                clientFSInfo.setUrgentMsgOrig(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.URGENTMSGORIG.value())));
                clientFSInfo.setGeoFenceFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.GEOFENCEFEATURE.value())));
                clientFSInfo.setGrpMemLoc(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.GROUPMEMLOC.value())));
                clientFSInfo.setXcapCouchbaseClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.XCAPCOUCHCLIENT.value())));
                clientFSInfo.setVoiceMsgFallback(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.VOICEMSGFALLBACK.value())));
                clientFSInfo.setMediaReconnect3G(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.RESTRICTAVAILABILITY.value())));
                clientFSInfo.setSessionParticipants(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.SESSPARTTOORIG.value())));
                clientFSInfo.setClientUIStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.CLIENTUISTATS.value())));
                clientFSInfo.setgCMPushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.GCMPUSHNOTIFICATION.value())));
                clientFSInfo.setRemotePushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.REMOTEPUSHNOTIFICATION.value())));
                clientFSInfo.setPttRadioClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PTTRADIOCLIENT.value())));
                clientFSInfo.setBreadcrumb(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.BREADCUMB.value())));
                clientFSInfo.setInterOpFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.INTEROPFEATURE.value())));
                clientFSInfo.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.AMBIENTLISTENING.value())));
                clientFSInfo.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.DISCRETELISTENING.value())));
                clientFSInfo.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.USERCHECK.value())));
                clientFSInfo.setUserService(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.USERENABLE.value())));
                clientFSInfo.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.EMERGENCY.value())));
                clientFSInfo.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCVIDEORX.value())));
                clientFSInfo.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCVIDEOTX.value())));
                clientFSInfo.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value())));
                clientFSInfo.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value())));
                clientFSInfo.setResPSCSservice(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.RESTRICTIONOFPSCSSERVICE.value())));
                clientFSInfo.setLmrROIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.LMRROIP.value())));
                clientFSInfo.setLmrP25(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.LMRP25.value())));
                clientFSInfo.setLmrWRG(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.LMRWRG.value())));
                clientFSInfo.setUserProfileMgmt(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.USERPROFILEMGMT.value())));
                clientFSInfo.setE2eSRTP(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.E2ESRTP.value())));
                clientFSInfo.setAffiliation(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.AFFILIATIONFEATURE.value())));
                clientFSInfo.setAffiliationMon(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.AFFILIATIONOTHERMONITORING.value())));
                clientFSInfo.setRega(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.REGA.value())));
                clientFSInfo.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCDEVICE.value())));
                clientFSInfo.setMikeySakke(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MIKEY_SAKKE.value())));
                clientFSInfo.setMcpttUser(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCTTPUSER.value())));
                clientFSInfo.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.WDSPATCHING.value())));
                clientFSInfo.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.WDSRECORDING.value())));
                clientFSInfo.setDataGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.DATAGROUP.value())));
                clientFSInfo.setMcDataMsgStore(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCDATAMESSAGESTORE.value())));
                clientFSInfo.setMsgStoreObjDelRest(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MESSAGESTOREOBJECTDELETERESTRICTION.value())));
                clientFSInfo.setMultiVideoSession(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MULTIPLESIMULTANEOUSVIDEOSESSIONS.value())));
                clientFSInfo.setMcDataPubGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCDATAPUBLICGROUPMSGFEATURE.value())));
                clientFSInfo.setMcDataUserReGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCDATAUSERREGROUP.value())));
                clientFSInfo.setMcxGroupReGroupAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCXGROUPREGROUPAU.value())));
                clientFSInfo.setMcxGroupReGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MCXGROUPREGROUP.value())));
                clientFSInfo.setF5ActiveActive(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.F5_ACTIVE_ACTIVE.value())));
                clientFSInfo.setSupportDualIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.SUPPORT_DUAL_IP.value())));
                clientFSInfo.setMcDataUserRegrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.MC_DATA_USER_REGRP.value())));
                clientFSInfo.setGeoFence3gpp(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.GEO_FENCE_3GPP.value())));
                clientFSInfo.setBlastToneGrpMember(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.BLAST_TONE_GRP_MEMBER.value())));
                clientFSInfo.setBlastToneGrpOwner(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.BLAST_TONE_GRP_OWNER.value())));
                clientFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.FREQUENCY_SELECT.value())));
                clientFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.CODED_CLEAR.value())));
                clientFSInfo.setPbxSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.PBX_SUPPORT.value())));
                clientFSInfo.setCommonContactList(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS, KnConstants.FEATURE_SET.COMMON_CONTACT_LIST.value())));
                clientFSInfo.setManDownAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.MAN_DOWN_AU.value())));
                clientFSInfo.setManDownCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.MAN_DOWN_CAPABILITY.value())));
                clientFSInfo.setLoneWorkerAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.LONE_WORKER_AU.value())));
                clientFSInfo.setLoneWorkerCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.LONE_WORKER_CAPABILITY.value())));
                clientFSInfo.setPttRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.PTT_RECORDING.value())));
                clientFSInfo.setDataRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.DATA_RECORDING.value())));
                clientFSInfo.setVideoRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.VIDEO_RECORDING.value())));
                clientFSInfo.setSrtpMikeySakkeKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.SRTP_MIKEY_SAKKE_KEYS.value())));
                clientFSInfo.setSrtpMSIKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.SRTP_MSI_KEYS.value())));
                clientFSInfo.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value())));
                clientFSInfo.setOfflineRecordingForMCData(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.THIRD_PARTY_DATA_RECODING.value())));
                clientFSInfo.setHybridiOSPTTClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.HYBRID_IOS_CLIENT.value())));
                clientFSInfo.setAmperGWClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.AMPER_GW_CLIENT.value())));
                clientFSInfo.setDualSimClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.DUAL_SIM_CLIENT.value())));
                clientFSInfo.setLargeAgencyDispatch(String.valueOf(KnGeneralUtil.getFeatureBitValue(clientFS,KnConstants.FEATURE_SET.LARGE_AGENCY_DISPATCH.value())));

                String corpAdminFS = xDMResponse.getCorpAdminFS2();
                corpAdminFSInfo.setInstaPOC(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.INSTAPOC.value())));
                corpAdminFSInfo.setMissedCallAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MISSEDCALLALERT.value())));
                corpAdminFSInfo.setCallEndedAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.CALLENDEDALERT.value())));
                corpAdminFSInfo.setLocationSubscription(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.LOCATIONSUBSCRIPTION.value())));
                corpAdminFSInfo.setSupervisoryOverride(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.SUPERVISORYOVERRIDE.value())));
                corpAdminFSInfo.setBroadcastGrpService(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value())));
                corpAdminFSInfo.setTuSms(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.TUSMS.value())));
                corpAdminFSInfo.setXcapDocDiff(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.XCAPDOCDIFF.value())));
                corpAdminFSInfo.setPocOverWifi(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.POCOVERWIFI.value())));
                corpAdminFSInfo.setHttpsSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.HTTPSSUPPORT.value())));
                corpAdminFSInfo.setPagingMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PAGMSGSUPPORT.value())));
                corpAdminFSInfo.setReloginMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.RELOGINMSGSUPPORT.value())));
                corpAdminFSInfo.setTalkGrpSelectServer(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.TLKGRPSELSERVER.value())));
                corpAdminFSInfo.setPresenceUpdateReduction(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PRUPDATEREDUCTION.value())));
                corpAdminFSInfo.setJitterStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.JITTERSTATS.value())));
                corpAdminFSInfo.setHistoryBasedPresence(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.HISTBASEDPRES.value())));
                corpAdminFSInfo.setDecouplePresenceAndCall(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.DECOUPPRESCALL.value())));
                corpAdminFSInfo.setPeriodicClientLogsAndReport(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PERICLIENTLOGS.value())));
                corpAdminFSInfo.setOnDemandClientLogs(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.ONDEMCLIENTLOGS.value())));
                corpAdminFSInfo.setOnDemandLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value())));
                corpAdminFSInfo.setTalkGroupScanningClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value())));
                corpAdminFSInfo.setBatteryUsageOptimization(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.BATTERYUSAGEOPTIMIZATION.value())));
                corpAdminFSInfo.setTalkGrpSelectClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.TLKGRPSELCLIENT.value())));
                // New Feature Bit Enhancemet 8.1.2.
                corpAdminFSInfo.setPushToText(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value())));
                corpAdminFSInfo.setPushToMultimedia(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value())));
                corpAdminFSInfo.setPushToLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PUSHTOLOCATION.value())));
                corpAdminFSInfo.setUrgentMsgOrig(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.URGENTMSGORIG.value())));
                corpAdminFSInfo.setGeoFenceFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.GEOFENCEFEATURE.value())));
                corpAdminFSInfo.setGrpMemLoc(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.GROUPMEMLOC.value())));
                corpAdminFSInfo.setXcapCouchbaseClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.XCAPCOUCHCLIENT.value())));
                corpAdminFSInfo.setVoiceMsgFallback(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.VOICEMSGFALLBACK.value())));
                corpAdminFSInfo.setMediaReconnect3G(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.RESTRICTAVAILABILITY.value())));
                corpAdminFSInfo.setSessionParticipants(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.SESSPARTTOORIG.value())));
                corpAdminFSInfo.setClientUIStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.CLIENTUISTATS.value())));
                corpAdminFSInfo.setgCMPushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.GCMPUSHNOTIFICATION.value())));
                corpAdminFSInfo.setRemotePushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.REMOTEPUSHNOTIFICATION.value())));
                corpAdminFSInfo.setPttRadioClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PTTRADIOCLIENT.value())));
                corpAdminFSInfo.setBreadcrumb(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.BREADCUMB.value())));
                corpAdminFSInfo.setInterOpFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.INTEROPFEATURE.value())));
                corpAdminFSInfo.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.AMBIENTLISTENING.value())));
                corpAdminFSInfo.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.DISCRETELISTENING.value())));
                corpAdminFSInfo.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.USERCHECK.value())));
                corpAdminFSInfo.setUserService(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.USERENABLE.value())));
                corpAdminFSInfo.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.EMERGENCY.value())));
                corpAdminFSInfo.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCVIDEORX.value())));
                corpAdminFSInfo.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCVIDEOTX.value())));
                corpAdminFSInfo.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value())));
                corpAdminFSInfo.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value())));
                corpAdminFSInfo.setResPSCSservice(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.RESTRICTIONOFPSCSSERVICE.value())));
                corpAdminFSInfo.setLmrROIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.LMRROIP.value())));
                corpAdminFSInfo.setLmrP25(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.LMRP25.value())));
                corpAdminFSInfo.setLmrWRG(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.LMRWRG.value())));
                corpAdminFSInfo.setUserProfileMgmt(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.USERPROFILEMGMT.value())));
                corpAdminFSInfo.setE2eSRTP(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.E2ESRTP.value())));
                corpAdminFSInfo.setAffiliation(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.AFFILIATIONFEATURE.value())));
                corpAdminFSInfo.setAffiliationMon(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.AFFILIATIONOTHERMONITORING.value())));
                corpAdminFSInfo.setRega(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.REGA.value())));
                corpAdminFSInfo.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCDEVICE.value())));
                corpAdminFSInfo.setMikeySakke(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MIKEY_SAKKE.value())));
                corpAdminFSInfo.setMcpttUser(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCTTPUSER.value())));
                corpAdminFSInfo.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.WDSPATCHING.value())));
                corpAdminFSInfo.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.WDSRECORDING.value())));
                corpAdminFSInfo.setDataGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.DATAGROUP.value())));
                corpAdminFSInfo.setMcDataMsgStore(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCDATAMESSAGESTORE.value())));
                corpAdminFSInfo.setMsgStoreObjDelRest(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MESSAGESTOREOBJECTDELETERESTRICTION.value())));
                corpAdminFSInfo.setMultiVideoSession(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MULTIPLESIMULTANEOUSVIDEOSESSIONS.value())));
                corpAdminFSInfo.setMcDataPubGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCDATAPUBLICGROUPMSGFEATURE.value())));
                corpAdminFSInfo.setMcDataUserReGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCDATAUSERREGROUP.value())));
                corpAdminFSInfo.setMcxGroupReGroupAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCXGROUPREGROUPAU.value())));
                corpAdminFSInfo.setMcxGroupReGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MCXGROUPREGROUP.value())));
                corpAdminFSInfo.setF5ActiveActive(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.F5_ACTIVE_ACTIVE.value())));
                corpAdminFSInfo.setSupportDualIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.SUPPORT_DUAL_IP.value())));
                corpAdminFSInfo.setMcDataUserRegrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.MC_DATA_USER_REGRP.value())));
                corpAdminFSInfo.setGeoFence3gpp(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.GEO_FENCE_3GPP.value())));
                corpAdminFSInfo.setBlastToneGrpMember(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.BLAST_TONE_GRP_MEMBER.value())));
                corpAdminFSInfo.setBlastToneGrpOwner(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.BLAST_TONE_GRP_OWNER.value())));
                corpAdminFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.FREQUENCY_SELECT.value())));
                corpAdminFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.CODED_CLEAR.value())));
                corpAdminFSInfo.setPbxSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.PBX_SUPPORT.value())));
                corpAdminFSInfo.setCommonContactList(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS, KnConstants.FEATURE_SET.COMMON_CONTACT_LIST.value())));
                corpAdminFSInfo.setManDownAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.MAN_DOWN_AU.value())));
                corpAdminFSInfo.setManDownCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.MAN_DOWN_CAPABILITY.value())));
                corpAdminFSInfo.setLoneWorkerAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.LONE_WORKER_AU.value())));
                corpAdminFSInfo.setLoneWorkerCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.LONE_WORKER_CAPABILITY.value())));
                corpAdminFSInfo.setPttRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.PTT_RECORDING.value())));
                corpAdminFSInfo.setDataRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.DATA_RECORDING.value())));
                corpAdminFSInfo.setVideoRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.VIDEO_RECORDING.value())));
                corpAdminFSInfo.setSrtpMikeySakkeKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.SRTP_MIKEY_SAKKE_KEYS.value())));
                corpAdminFSInfo.setSrtpMSIKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.SRTP_MSI_KEYS.value())));
                corpAdminFSInfo.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value())));
                corpAdminFSInfo.setOfflineRecordingForMCData(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.THIRD_PARTY_DATA_RECODING.value())));
                corpAdminFSInfo.setHybridiOSPTTClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.HYBRID_IOS_CLIENT.value())));
                corpAdminFSInfo.setAmperGWClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.AMPER_GW_CLIENT.value())));
                corpAdminFSInfo.setDualSimClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.DUAL_SIM_CLIENT.value())));
                corpAdminFSInfo.setLargeAgencyDispatch(String.valueOf(KnGeneralUtil.getFeatureBitValue(corpAdminFS,KnConstants.FEATURE_SET.LARGE_AGENCY_DISPATCH.value())));

                String subsFS = xDMResponse.getSubsFeatureSet2();
                subsFSInfo.setInstaPOC(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.INSTAPOC.value())));
                subsFSInfo.setMissedCallAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MISSEDCALLALERT.value())));
                subsFSInfo.setCallEndedAlert(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.CALLENDEDALERT.value())));
                subsFSInfo.setLocationSubscription(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.LOCATIONSUBSCRIPTION.value())));
                subsFSInfo.setSupervisoryOverride(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.SUPERVISORYOVERRIDE.value())));
                subsFSInfo.setBroadcastGrpService(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value())));
                subsFSInfo.setTuSms(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.TUSMS.value())));
                subsFSInfo.setXcapDocDiff(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.XCAPDOCDIFF.value())));
                subsFSInfo.setPocOverWifi(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.POCOVERWIFI.value())));
                subsFSInfo.setHttpsSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.HTTPSSUPPORT.value())));
                subsFSInfo.setPagingMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PAGMSGSUPPORT.value())));
                subsFSInfo.setReloginMessageSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.RELOGINMSGSUPPORT.value())));
                subsFSInfo.setTalkGrpSelectServer(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.TLKGRPSELSERVER.value())));
                subsFSInfo.setPresenceUpdateReduction(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PRUPDATEREDUCTION.value())));
                subsFSInfo.setJitterStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.JITTERSTATS.value())));
                subsFSInfo.setHistoryBasedPresence(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.HISTBASEDPRES.value())));
                subsFSInfo.setDecouplePresenceAndCall(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.DECOUPPRESCALL.value())));
                subsFSInfo.setPeriodicClientLogsAndReport(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PERICLIENTLOGS.value())));
                subsFSInfo.setOnDemandClientLogs(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.ONDEMCLIENTLOGS.value())));
                subsFSInfo.setOnDemandLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value())));
                subsFSInfo.setTalkGroupScanningClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value())));
                subsFSInfo.setBatteryUsageOptimization(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.BATTERYUSAGEOPTIMIZATION.value())));
                subsFSInfo.setTalkGrpSelectClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.TLKGRPSELCLIENT.value())));
                // New Feature Bit Enhancemet 8.1.2.
                subsFSInfo.setPushToText(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value())));
                subsFSInfo.setPushToMultimedia(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value())));
                subsFSInfo.setPushToLocation(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PUSHTOLOCATION.value())));
                subsFSInfo.setUrgentMsgOrig(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.URGENTMSGORIG.value())));
                subsFSInfo.setGeoFenceFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.GEOFENCEFEATURE.value())));
                subsFSInfo.setGrpMemLoc(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.GROUPMEMLOC.value())));
                subsFSInfo.setXcapCouchbaseClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.XCAPCOUCHCLIENT.value())));
                subsFSInfo.setVoiceMsgFallback(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.VOICEMSGFALLBACK.value())));
                subsFSInfo.setMediaReconnect3G(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.RESTRICTAVAILABILITY.value())));
                subsFSInfo.setSessionParticipants(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.SESSPARTTOORIG.value())));
                subsFSInfo.setClientUIStats(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.CLIENTUISTATS.value())));
                subsFSInfo.setgCMPushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.GCMPUSHNOTIFICATION.value())));
                subsFSInfo.setRemotePushNotify(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.REMOTEPUSHNOTIFICATION.value())));
                subsFSInfo.setPttRadioClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PTTRADIOCLIENT.value())));
                subsFSInfo.setBreadcrumb(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.BREADCUMB.value())));
                subsFSInfo.setInterOpFeature(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.INTEROPFEATURE.value())));
                subsFSInfo.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.AMBIENTLISTENING.value())));
                subsFSInfo.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.DISCRETELISTENING.value())));
                subsFSInfo.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.USERCHECK.value())));
                subsFSInfo.setUserService(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.USERENABLE.value())));
                subsFSInfo.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.EMERGENCY.value())));
                subsFSInfo.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCVIDEORX.value())));
                subsFSInfo.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCVIDEOTX.value())));
                subsFSInfo.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value())));
                subsFSInfo.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value())));
                subsFSInfo.setResPSCSservice(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.RESTRICTIONOFPSCSSERVICE.value())));
                subsFSInfo.setLmrROIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.LMRROIP.value())));
                subsFSInfo.setLmrP25(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.LMRP25.value())));
                subsFSInfo.setLmrWRG(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.LMRWRG.value())));
                subsFSInfo.setUserProfileMgmt(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.USERPROFILEMGMT.value())));
                subsFSInfo.setE2eSRTP(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.E2ESRTP.value())));
                subsFSInfo.setAffiliation(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.AFFILIATIONFEATURE.value())));
                subsFSInfo.setAffiliationMon(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.AFFILIATIONOTHERMONITORING.value())));
                subsFSInfo.setRega(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.REGA.value())));
                subsFSInfo.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCDEVICE.value())));
                subsFSInfo.setMikeySakke(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MIKEY_SAKKE.value())));
                subsFSInfo.setMcpttUser(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCTTPUSER.value())));
                subsFSInfo.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.WDSPATCHING.value())));
                subsFSInfo.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.WDSRECORDING.value())));
                subsFSInfo.setDataGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.DATAGROUP.value())));
                subsFSInfo.setMcDataMsgStore(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCDATAMESSAGESTORE.value())));
                subsFSInfo.setMsgStoreObjDelRest(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MESSAGESTOREOBJECTDELETERESTRICTION.value())));
                subsFSInfo.setMultiVideoSession(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MULTIPLESIMULTANEOUSVIDEOSESSIONS.value())));
                subsFSInfo.setMcDataPubGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCDATAPUBLICGROUPMSGFEATURE.value())));
                subsFSInfo.setMcDataUserReGrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCDATAUSERREGROUP.value())));
                subsFSInfo.setMcxGroupReGroupAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCXGROUPREGROUPAU.value())));
                subsFSInfo.setMcxGroupReGroup(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MCXGROUPREGROUP.value())));
                subsFSInfo.setF5ActiveActive(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.F5_ACTIVE_ACTIVE.value())));
                subsFSInfo.setSupportDualIP(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.SUPPORT_DUAL_IP.value())));
                subsFSInfo.setMcDataUserRegrp(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.MC_DATA_USER_REGRP.value())));
                subsFSInfo.setGeoFence3gpp(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.GEO_FENCE_3GPP.value())));
                subsFSInfo.setBlastToneGrpMember(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.BLAST_TONE_GRP_MEMBER.value())));
                subsFSInfo.setBlastToneGrpOwner(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.BLAST_TONE_GRP_OWNER.value())));
                subsFSInfo.setFrequencySelect(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.FREQUENCY_SELECT.value())));
                subsFSInfo.setCodedClear(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.CODED_CLEAR.value())));
                subsFSInfo.setPbxSupport(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.PBX_SUPPORT.value())));
                subsFSInfo.setCommonContactList(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS, KnConstants.FEATURE_SET.COMMON_CONTACT_LIST.value())));
                subsFSInfo.setManDownAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.MAN_DOWN_AU.value())));
                subsFSInfo.setManDownCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.MAN_DOWN_CAPABILITY.value())));
                subsFSInfo.setLoneWorkerAU(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.LONE_WORKER_AU.value())));
                subsFSInfo.setLoneWorkerCapability(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.LONE_WORKER_CAPABILITY.value())));
                subsFSInfo.setPttRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.PTT_RECORDING.value())));
                subsFSInfo.setDataRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.DATA_RECORDING.value())));
                subsFSInfo.setVideoRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.VIDEO_RECORDING.value())));
                subsFSInfo.setSrtpMikeySakkeKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.SRTP_MIKEY_SAKKE_KEYS.value())));
                subsFSInfo.setSrtpMSIKeys(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.SRTP_MSI_KEYS.value())));
                subsFSInfo.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value())));
                subsFSInfo.setOfflineRecordingForMCData(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.THIRD_PARTY_DATA_RECODING.value())));
                subsFSInfo.setHybridiOSPTTClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.HYBRID_IOS_CLIENT.value())));
                subsFSInfo.setAmperGWClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.AMPER_GW_CLIENT.value())));
                subsFSInfo.setDualSimClient(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.DUAL_SIM_CLIENT.value())));
                subsFSInfo.setLargeAgencyDispatch(String.valueOf(KnGeneralUtil.getFeatureBitValue(subsFS,KnConstants.FEATURE_SET.LARGE_AGENCY_DISPATCH.value())));

                serverConfigInfo.setPoCServerName(xDMResponse.getPoCHome());
                serverConfigInfo.setPresenceServerName(xDMResponse.getPresenceHome());
                serverConfigInfo.setXDMServerName(xDMResponse.getXDMSHome());

                int pocStatus = xDMResponse.getServiceAuthStatus();
                if (pocStatus == DB_POC_STATUS.PROVISIONED.value())
                    subsStatusInfo.setPoCStatus(Integer.toString(POC_STATUS.PROVISIONED.value()));
                else if (pocStatus == DB_POC_STATUS.ACTIVATED.value())
                    subsStatusInfo.setPoCStatus(Integer.toString(POC_STATUS.ACTIVATED.value()));
                else if (pocStatus == DB_POC_STATUS.DEACTIVATED.value())
                    subsStatusInfo.setPoCStatus(Integer.toString(POC_STATUS.DEACTIVATED.value()));

                //ServiceAuthStatus set by AuthUser and Operator
                subsStatusInfo.setPoCStatusAU(String.valueOf(xDMResponse.getPoCStatusAU()));
                subsStatusInfo.setPoCStatusOP(String.valueOf(xDMResponse.getPoCStatusOP()));

                // added for custom changes
                Map<String, Object> customizedMap = null;
                // add response map from server
                customizedMap = xDMResponse.getCustomParamMap();
                if (customizedMap != null && !customizedMap.isEmpty()) {
                    // get properties from path
                    List<KnJsonCustomData> customDataLists = new ArrayList<KnJsonCustomData>();
                    for (Entry<String, Object> entry : customizedMap.entrySet()) {
                        KnJsonCustomData customData = new KnJsonCustomData();
                        if (customKeys.contains(entry.getKey())) {
                            customData.setKey(entry.getKey());
                            customData.setValue(String.valueOf(entry.getValue()));
                            customDataLists.add(customData);
                        }
                    }
                    KnJsonCustomData[] customData = new KnJsonCustomData[customDataLists.size()];
                    for (int i = 0; i < customDataLists.size(); i++) {
                        customData[i] = customDataLists.get(i);
                    }
                    customInfo.setCustomData(customData);
                    resp.setCustomInfo(customInfo);
                }

                // Tier Package Addition:
                Map<String, Integer> pkgIds = null;
                if (xDMResponse.getPkgIdMap() != null) {
                    pkgIds = xDMResponse.getPkgIdMap().get(ADD_PKG_CODES);
                }
                if (pkgIds != null && !pkgIds.isEmpty()) {
                    knLogger.debug(methodName, "getSubs :  pkgIds", pkgIds);
                    KnJsonPackageInfo packageInfo = new KnJsonPackageInfo();
                    List<String> addonPkgList = new ArrayList<>();
                    pkgIds.forEach((pkgCode, pkgValue) -> {
                        if (pkgValue.equals(TIER_PKG_CODE)) {
                            packageInfo.setTierPkgId(pkgCode);
                        } else {
                            addonPkgList.add(pkgCode);
                        }
                    });
                    String addonPkgs[] = addonPkgList.toArray(new String[addonPkgList.size()]);
                    KnJsonAddonPackageInfo addonPackageInfo = new KnJsonAddonPackageInfo();
                    addonPackageInfo.setType(addonPkgs);
                    packageInfo.setAddOnPkgId(addonPackageInfo);
                    resp.setPackageInfo(packageInfo);
                }
                resp.setSubsProvisionInfo(subsProvInfo);
                resp.setServerConfigInfo(serverConfigInfo);
                resp.setSubsStatusInfo(subsStatusInfo);
                resp.setSubsAddlInfo(subsAddlInfo);
                resp.setFeatureBitInfo(featureBitInfo);
                resp.setClientFSInfo(clientFSInfo);
                resp.setCorpAdminFSInfo(corpAdminFSInfo);
                resp.setSubscriberFSInfo(subsFSInfo);
                resp.setDeviceInfo(deviceInfo);
                resp.setDeviceId(xDMResponse.getDeviceId());
                if (null != util) {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is not null");
                    util.populateXdmResp((KnStatusInfo) resp, xDMResponse);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xDMResponse);
                } else {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                    corpDelegatorTTROUtil.populateXdmResp((KnStatusInfo) resp, xDMResponse);
                    corpDelegatorTTROUtil.populateXDMFailureDetails((KnStatusInfo) resp, xDMResponse);
                    knLogger.warn(methodName, "KnCorpDelegatorUtil is null, skipping populateXdmResp and populateXDMFailureDetails");
                }
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                if (null != util) {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is not null");
                    util.populateFailureDetails((KnStatusInfo) resp, xDMResponse);
                } else {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                    corpDelegatorTTROUtil.populateFailureDetails((KnStatusInfo) resp, xDMResponse);
                }
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getCorpSubsUserProfileResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getCorpSubsUserProfileResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonCorpSubsUserProfileResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj instanceof KnXDMCorpRespDTO) {
                KnCorpSubsUserDetailsRespDTO xdmResp = (KnCorpSubsUserDetailsRespDTO) obj;
                knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                    KnXDMCorpUserDetailsRespDTO userDetails = xdmResp.getIdmSubscriberDTO();
                    if (userDetails != null) {
                        KnJsonUserProfile userProfile = new KnJsonUserProfile();
                        userProfile.setUserId(userDetails.getUserId());
                        userProfile.setUserType(userDetails.getUserType());
                        userProfile.setMdn(userDetails.getMdn());
                        userProfile.setAliasMdn(userDetails.getAliasMdn());
                        userProfile.setAccState(userDetails.getAccState());
                        userProfile.setActCode(userDetails.getActCode());
                        userProfile.setCreationDate(userDetails.getCreationDate());
                        resp.setUserProfile(userProfile);
                    }
                    if (null != util) {
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    } else {
                        knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                        corpDelegatorTTROUtil.populateXdmResp((KnStatusInfo) resp, xdmResp);
                        corpDelegatorTTROUtil.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    }

                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    if(null != util) {
                        util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                    }else{
                        knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                        corpDelegatorTTROUtil.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                    }
                }
            } else {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getAuthUserPermissionResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getAuthUserPermissionResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonTargetPermissionsResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpAuthUserPermissionRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpAuthUserPermissionRespDTO xdmResp = (KnXDMCorpAuthUserPermissionRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            knLogger.info(methodName, "xdmStatus - ", xdmStatus);
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                List<KnTargetMdnPermissionBitInfo> targetMdnPermissionBitInfo = xdmResp.getTargetMdnPermissionBitInfo();
                knLogger.debug(methodName, "targetMdnPermissionBitInfo - ", targetMdnPermissionBitInfo);
                if (targetMdnPermissionBitInfo != null && !targetMdnPermissionBitInfo.isEmpty()) {
                    KnJsonMdnPerm[] jsonTargetMdnPerms = new KnJsonMdnPerm[targetMdnPermissionBitInfo.size()];
                    int i = 0;
                    for (KnTargetMdnPermissionBitInfo targetMdnPerm : targetMdnPermissionBitInfo) {
                        KnJsonMdnPerm targetMdnPerms = new KnJsonMdnPerm();
                        targetMdnPerms.setMdn(targetMdnPerm.getMdn());
                        targetMdnPerms.setAmbientListening(String.valueOf(targetMdnPerm.getAmbientListening()));
                        targetMdnPerms.setDiscreteListening(String.valueOf(targetMdnPerm.getDiscreteListening()));
                        targetMdnPerms.setUserCheck(String.valueOf(targetMdnPerm.getUserCheck()));
                        targetMdnPerms.setUserEnable(String.valueOf(targetMdnPerm.getUserEnable()));
                        targetMdnPerms.setRemoteEmergPermission(String.valueOf(targetMdnPerm.getEmergPermission()));
                        targetMdnPerms.setMcVideoUnConfirmedPull(String.valueOf(targetMdnPerm.getMcVideoUnConfirmedPull()));
                        if(targetMdnPerm.getCommonContact() != null) {
                            targetMdnPerms.setCommonContact(String.valueOf(targetMdnPerm.getCommonContact()));
                        }
                        jsonTargetMdnPerms[i++] = targetMdnPerms;
                    }
                    KnJsonTargetMdnPermList jsonTargetMdnPermList = new KnJsonTargetMdnPermList();
                    jsonTargetMdnPermList.setTargetMdnPerms(jsonTargetMdnPerms);
                    resp.setTargetMdnPermList(jsonTargetMdnPermList);
                }
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getAuthUserResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getAuthUserResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonAuthorizedMdnListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpAuthUserPermissionRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpAuthUserPermissionRespDTO xdmResp = (KnXDMCorpAuthUserPermissionRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            knLogger.info(methodName, "xdmStatus - ", xdmStatus);
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                List<KnTargetMdnPermissionBitInfo> authPermissionBitInfo = xdmResp.getTargetMdnPermissionBitInfo();
                knLogger.debug(methodName, "authPermissionBitInfo - ", authPermissionBitInfo);
                if (authPermissionBitInfo != null && !authPermissionBitInfo.isEmpty()) {
                    KnJsonMdnPerm[] jsonAuthMdnPerms = new KnJsonMdnPerm[authPermissionBitInfo.size()];
                    int i = 0;
                    for (KnTargetMdnPermissionBitInfo authMdnPerm : authPermissionBitInfo) {
                        KnJsonMdnPerm authMdnPerms = new KnJsonMdnPerm();
                        authMdnPerms.setMdn(authMdnPerm.getMdn());
                        authMdnPerms.setSubsName(authMdnPerm.getSubsName());
                        authMdnPerms.setAmbientListening(String.valueOf(authMdnPerm.getAmbientListening()));
                        authMdnPerms.setDiscreteListening(String.valueOf(authMdnPerm.getDiscreteListening()));
                        authMdnPerms.setUserCheck(String.valueOf(authMdnPerm.getUserCheck()));
                        authMdnPerms.setUserEnable(String.valueOf(authMdnPerm.getUserEnable()));
                        authMdnPerms.setRemoteEmergPermission(String.valueOf(authMdnPerm.getEmergPermission()));
                        jsonAuthMdnPerms[i++] = authMdnPerms;
                    }
                    KnJsonAuthorizedMdnPermList jsonAuthMdnPermList = new KnJsonAuthorizedMdnPermList();
                    jsonAuthMdnPermList.setAuthMdnPerms(jsonAuthMdnPerms);
                    resp.setAuthorizedMdnList(jsonAuthMdnPermList);
                }
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getEmergencyAttributesResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getEmergencyAttributesResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonEmergencyAttributesResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpEmergencyRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpEmergencyRespDTO xdmResp = (KnXDMCorpEmergencyRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            knLogger.info(methodName, "xdmStatus - ", xdmStatus);
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                KnUserEmergencyAttributes userEmergencyAttributes = xdmResp.getUserEmergencyAttributes();
                resp.setMdn(userEmergencyAttributes.getMdn());
                KnJsonSubsEmergencyAttributes subsEmergencyAttributes = new KnJsonSubsEmergencyAttributes();
                KnJsonEmergencyDestinationAttributes emergencyDestinationAttributes = new KnJsonEmergencyDestinationAttributes();
                KnJsonEmergencyDestination emergencyDestination = new KnJsonEmergencyDestination();
                emergencyDestination.setPriDestination(userEmergencyAttributes.getPriDestination());
                emergencyDestination.setSecDestination(userEmergencyAttributes.getSecDestination());
                if (userEmergencyAttributes.getEmergDestType() != null) {
                    emergencyDestinationAttributes.setEmergDestType(String.valueOf(userEmergencyAttributes.getEmergDestType()));
                }
                emergencyDestinationAttributes.setEmergDestination(emergencyDestination);
                subsEmergencyAttributes.setEmergDestAttributes(emergencyDestinationAttributes);
                if (userEmergencyAttributes.getEmergCallType() != null) {
                    subsEmergencyAttributes.setEmergCallType(String.valueOf(userEmergencyAttributes.getEmergCallType()));
                }
                if (userEmergencyAttributes.getEmergCancelPermission() != null) {
                    subsEmergencyAttributes.setEmergCancelPermission(String.valueOf(userEmergencyAttributes.getEmergCancelPermission()));
                }
                if (userEmergencyAttributes.getEmergOriginBitSet() != null) {
                    subsEmergencyAttributes.setEmergOriginBitSet(String.valueOf(userEmergencyAttributes.getEmergOriginBitSet()));
                }
                if (userEmergencyAttributes.getEmergTermBitSet() != null) {
                    subsEmergencyAttributes.setEmergTermBitSet(String.valueOf(userEmergencyAttributes.getEmergTermBitSet()));
                }
                if (userEmergencyAttributes.getEmergLMRBehavior() != null) {
                    subsEmergencyAttributes.setEmergLMRBehavior(String.valueOf(userEmergencyAttributes.getEmergLMRBehavior()));
                }
                if (userEmergencyAttributes.getEmergInitPermission() != null) {
                    subsEmergencyAttributes.setEmergInitPermission(String.valueOf(userEmergencyAttributes.getEmergInitPermission()));
                }
                if(null != userEmergencyAttributes.getEmergConfigTimer()) {
                    subsEmergencyAttributes.setEmergConfigTimer(userEmergencyAttributes.getEmergConfigTimer());
                }
                resp.setSubsEmergencyAttributes(subsEmergencyAttributes);
                if (util != null) {
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                    corpDelegatorTTROUtil.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    corpDelegatorTTROUtil.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    knLogger.warn(methodName, "KnCorpDelegatorUtil is null, skipping populateXdmResp and populateXDMFailureDetails");
                }
            } else {
                knLogger.error(methodName, "Processing Failure response from XDM Server");
                if (util != null) {
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    corpDelegatorTTROUtil.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getUserEmergencyDestResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getUserEmergencyDestResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonUserEmergDestReponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnUserEmergDestResponseDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnUserEmergDestResponseDTO xdmResp = (KnUserEmergDestResponseDTO) obj;
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                knLogger.debug(methodName, "Processing XDM Server response - ");
                //Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                List<KnXDMMdnInfoDTO> emergencyUsers = xdmResp.getEmergencyUsers();
                if (emergencyUsers != null) {
                    List<KnJsonMDNInfo> mdnInfos = new ArrayList<>(emergencyUsers.size());
                    for (KnXDMMdnInfoDTO xdmContact : emergencyUsers) {
                        KnJsonMDNInfo mdnInfo = new KnJsonMDNInfo();
                        mdnInfo.setMdn(xdmContact.getMdn());
                        mdnInfos.add(mdnInfo);
                    }
                    KnJsonMDNInfoList mdnInfoList = new KnJsonMDNInfoList();
                    mdnInfoList.setMdnInfo(mdnInfos);
                    resp.setMdnInfoList(mdnInfoList);
                }

                if (util != null) {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is not null");
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                    corpDelegatorTTROUtil.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    knLogger.warn(methodName, "KnCorpDelegatorUtil is null, skipping populateXdmResp and populateXDMFailureDetails");
                }
            } else {
                if (util != null) {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.info(methodName, "KnCorpDelegatorUtil is null, going  corpDelegatorTTROUtil");
                    corpDelegatorTTROUtil.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                    knLogger.warn(methodName, "KnCorpDelegatorUtil is null, skipping populateXdmResp and populateXDMFailureDetails");
                }
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getRegionsReponsePopulation(Object obj,KnCorpDelegatorUtil util) throws KnCorpDelegationException{
        final String methodName = "getRegionsReponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        KnJsonGetRegionsResponse resp = new KnJsonGetRegionsResponse();
        knLogger.info(methodName, "Recieved Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnCorpGetRegionsRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnCorpGetRegionsRespDTO ttroResp = (KnCorpGetRegionsRespDTO) obj;
            //resp.set
            int ttroStatus = ttroResp.getStatus();
            if (ttroStatus == 0) {
                knLogger.debug(methodName, "Processing Server response - ");
                //Success - populateXdmResp xdm success
                corpDelegatorTTROUtil.populateTTROResp((KnStatusInfo) resp, ttroResp);
                resp.setCorpId(ttroResp.getCorpId());
                if (ttroResp.getHierarchyId() != null) resp.setHierarchyId(ttroResp.getHierarchyId());
                resp.setGeoCodeList(ttroResp.getGeoCodeList());

            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getSubscriberTGListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getSubscriberTGListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonAddlTalkGroupResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMTalkGroupRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
            KnXDMTalkGroupRespDTO xdmResp = (KnXDMTalkGroupRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            util.populateXdmResp((KnStatusInfo) resp, xdmResp);
            int xdmStatus = xdmResp.getResponseStatus();
            knLogger.info(methodName, "xdmStatus -", xdmStatus);
            if (xdmStatus == 0) {
                Collection<KnXDMAddlTalkGroupInfoDTO> addlTalkGroupInfoDTOS = xdmResp.getAddlTalkGroupInfo();
                knLogger.debug(methodName, "addlTalkGroupInfoDTOS ", addlTalkGroupInfoDTOS);
                if (addlTalkGroupInfoDTOS != null) {
                    KnJsonAddlTalkGroup[] addlTalkGroupsArr = new KnJsonAddlTalkGroup[addlTalkGroupInfoDTOS.size()];
                    int i = 0;
                    for (KnXDMAddlTalkGroupInfoDTO addlTalkGroupInfoDTO : addlTalkGroupInfoDTOS) {
                        KnJsonAddlTalkGroup addlTalkGroup = new KnJsonAddlTalkGroup();
                        addlTalkGroup.setGroupId(String.valueOf(addlTalkGroupInfoDTO.getGroupId()));
                        addlTalkGroup.setZoneId(String.valueOf(addlTalkGroupInfoDTO.getZoneId()));
                        addlTalkGroup.setZoneName(addlTalkGroupInfoDTO.getZoneName());
                        addlTalkGroup.setChannelId(String.valueOf(addlTalkGroupInfoDTO.getChannelId()));
                        addlTalkGroupsArr[i] = addlTalkGroup;
                        i++;
                    }
                    KnJsonAddlTalkGroupList addlTalkGroupList = new KnJsonAddlTalkGroupList();
                    addlTalkGroupList.setAddlTalkGroup(addlTalkGroupsArr);
                    resp.setAddlTGList(addlTalkGroupList);
                }
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getTempPwdResponse(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getTempPwdResponse(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonTempPasswordResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnCorpSubsInfoRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
            KnCorpSubsInfoRespDTO xdmResp = (KnCorpSubsInfoRespDTO) obj;
            //resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                knLogger.debug(methodName, "Processing XDM Server response - ");
                //Success - populateXdmResp xdm success
                resp.setSubscriberMdn(xdmResp.getMdn());
                resp.setAliasMdn(xdmResp.getAliasMdn());
                resp.setTmpPwd(xdmResp.getTmpPwd());
                resp.setTmpPwdExpiry(xdmResp.getTmpPwdExpiry());
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public KnCorpOSMInfoListDetailsResponse corpOSMListDetailsResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "corpOSMListDetailsResponsePopulation()";
        this.util = util;
        KnCorpOSMInfoListDetailsResponse resp = new KnCorpOSMInfoListDetailsResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpOSMListDetailsRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
            KnXDMCorpOSMListDetailsRespDTO xdmResp = (KnXDMCorpOSMListDetailsRespDTO) obj;
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                knLogger.debug(methodName, "Processing XDM Server response - ");
                if (!StringUtils.isEmpty(xdmResp.getOSMListDetails())) {
                    resp.setOSMListDetails(xdmResp.getOSMListDetails());
                }

                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);

            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public KnCorpOSMInfoListResponse corpOSMListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "corpOSMListResponsePopulation()";
        this.util = util;
        KnCorpOSMInfoListResponse resp = new KnCorpOSMInfoListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpOSMListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
            KnXDMCorpOSMListRespDTO xdmResp = (KnXDMCorpOSMListRespDTO) obj;
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                knLogger.debug(methodName, "Processing XDM Server response - ");
                if (!StringUtils.isEmpty(xdmResp.getOSMListInfo())) {
                    resp.setOSMListInfo(xdmResp.getOSMListInfo());
                }

                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public KnCorpOSMGroupListResponse corpOSMGroupListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "corpOSMGroupListResponsePopulation()";
        this.util = util;
        KnCorpOSMGroupListResponse resp = new KnCorpOSMGroupListResponse();
        List<KnCorpOSMGroupList> OSMIdListMap = new ArrayList<>();
        final MultiValueMap<String, String> multiOSMValMap = new LinkedMultiValueMap<>();

        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpOSMGroupListRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
            KnXDMCorpOSMGroupListRespDTO xdmResp = (KnXDMCorpOSMGroupListRespDTO) obj;
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                knLogger.debug(methodName, "Processing XDM Server response - ");

                for (KnXDMCorpOSMGroupList osmInfo : xdmResp.getOSMIdListMap()) {
                    multiOSMValMap.add(osmInfo.getOSMListId(), osmInfo.getGroupIds());
                }

                for (Entry<String, List<String>> entry : multiOSMValMap.entrySet()) {
                    String[] strArray = new String[entry.getValue().size()];
                    int index = 0;
                    for (String str : entry.getValue()) {
                        strArray[index] = str;
                        index++;
                    }
                    KnStringArray inContextIdListArray = new KnStringArray();
                    inContextIdListArray.setValue(strArray);
                    OSMIdListMap.add(new KnCorpOSMGroupList(entry.getKey(), inContextIdListArray));
                }

                resp.setOSMIdListMap(OSMIdListMap);
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    /**
     * This method maps server code to HTTP status code.
     *
     * @param statusCode
     * @return HttpStatus
     */
    public static HttpStatus getStatusCode(String statusCode) {
        knLogger.debug("getStatusCode()", "statusCode : ", statusCode);
        HttpStatus responseStatus;
        switch (statusCode) {
            case "00000":
                responseStatus = HttpStatus.OK;
                break;
            case "-24001":
                responseStatus = HttpStatus.INTERNAL_SERVER_ERROR;
                break;
            case "-24002":
                responseStatus = HttpStatus.REQUEST_TIMEOUT;
                break;
            case "-24003":
                responseStatus = HttpStatus.SERVICE_UNAVAILABLE;
                break;
            case "202":
                responseStatus = HttpStatus.ACCEPTED;
                break;
            default:
                responseStatus = HttpStatus.BAD_REQUEST;
        }
        return responseStatus;
    }

    public ICorpResponseDTO getUserProfileListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getUserProfileListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonUserProfileList();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpUserProfileRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpUserProfileRespDTO xdmResp = (KnXDMCorpUserProfileRespDTO) obj;
            knLogger.debug(methodName, "--->xdmResp - ", xdmResp);
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {

                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpUserProfileDTO> xdmUserProfileLists = xdmResp.getUserProfilelistLists();
                knLogger.debug(methodName, "--->xdmUserProfileLists - ", xdmUserProfileLists);

                KnJsonUserProfileList userProfileList = new KnJsonUserProfileList();
                KnJsonUserProfileInfo[] listinfoArr = new KnJsonUserProfileInfo[xdmUserProfileLists.size()];
                int i = 0;
                for (KnXDMCorpUserProfileDTO xdmListInfo : xdmUserProfileLists) {
                    KnJsonUserProfileInfo list = new KnJsonUserProfileInfo();
                    list.setProfileName(xdmListInfo.getProfileName());
                    list.setUserProfileId(xdmListInfo.getProfileId());
                    list.setUserProfileIndex(xdmListInfo.getUserProfileIndex());
                    list.setSubscribersCnt(xdmListInfo.getMaxCountPerProfileIndex());
                    list.setOwnerIdList(xdmListInfo.getOwnerIdList());
                    if (xdmListInfo.getSharingEnabled() != null && xdmListInfo.getSharingEnabled()) {
                        list.setSharingEnabled(KnConstants.ONE_MSG_STATUS.ENABLED.value());
                    } else {
                        list.setSharingEnabled(KnConstants.ONE_MSG_STATUS.DISABLED.value());
                    }
                    list.setOwnerCorpId(xdmListInfo.getOwnerCorpId());

                    listinfoArr[i++] = list;
                }
                userProfileList.setUserProfile(listinfoArr);
                resp.setUserProfile(listinfoArr);
                resp.setMaxTotalCount(xdmResp.getMaxTotalCount());
                knLogger.debug(methodName, "--->userProfileList - ", userProfileList);
                knLogger.debug(methodName, "--->resp - ", resp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public String getUPMFSHex(KnUserProfileFS userProfileFS) {
        final String methodName = "getUPMFSHex";
        Map<Integer, Integer> upmFS = new HashMap<>();
        if (userProfileFS.getPtx() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.PUSHTOTEXT.value()), Integer.valueOf(userProfileFS.getPtx()));
        if (userProfileFS.getPtmd() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value()), Integer.valueOf(userProfileFS.getPtmd()));
        if (userProfileFS.getPtloc() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.PUSHTOLOCATION.value()), Integer.valueOf(userProfileFS.getPtloc()));
        if (userProfileFS.getTgsclnt() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value()), Integer.valueOf(userProfileFS.getTgsclnt()));
        if (userProfileFS.getBrdcrmb() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.BREADCUMB.value()), Integer.valueOf(userProfileFS.getBrdcrmb()));
        if (userProfileFS.getGeofnc() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.GEOFENCEFEATURE.value()), Integer.valueOf(userProfileFS.getGeofnc()));
        if (userProfileFS.getAmbientListening() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.AMBIENTLISTENING.value()), Integer.valueOf(userProfileFS.getAmbientListening()));
        if (userProfileFS.getDiscreteListening() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.DISCRETELISTENING.value()), Integer.valueOf(userProfileFS.getDiscreteListening()));
        if (userProfileFS.getUserCheck() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.USERCHECK.value()), Integer.valueOf(userProfileFS.getUserCheck()));
        if (userProfileFS.getLocPublish() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.ONDEMLOCATION.value()), Integer.valueOf(userProfileFS.getLocPublish()));
        if (userProfileFS.getMcVideoTx() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.MCVIDEOTX.value()), Integer.valueOf(userProfileFS.getMcVideoTx()));
        if (userProfileFS.getMcVideoRx() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.MCVIDEORX.value()), Integer.valueOf(userProfileFS.getMcVideoRx()));
        if (userProfileFS.getMcVideoGroupRx() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value()), Integer.valueOf(userProfileFS.getMcVideoGroupRx()));
        if (userProfileFS.getMcVideoConfirmedPull() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value()), Integer.valueOf(userProfileFS.getMcVideoConfirmedPull()));
        if (userProfileFS.getOsm() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.OPERATIONALSTATUSMESSAGING.value()), Integer.valueOf(userProfileFS.getOsm()));
        if (userProfileFS.getEmergency() != null)
            upmFS.put(Integer.valueOf(KnConstants.FEATURE_SET.EMERGENCY.value()), Integer.valueOf(userProfileFS.getEmergency()));

        BitSet bitset = new BitSet();
        for (Entry<Integer, Integer> provEntry : upmFS.entrySet()) {
            if (provEntry.getValue() == 1) {
                bitset.set(provEntry.getKey());
            } else {
                bitset.clear(provEntry.getKey());
            }
        }
        String upmHex = convertBitSetToHexString(bitset);
        knLogger.debug(methodName, "upmHex -", upmHex);
        return upmHex;
    }

    public ICorpResponseDTO getSubscriberUserProfileListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getUserProfileListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonSubscriberUserProfileListResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpUserProfileRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpUserProfileRespDTO xdmResp = (KnXDMCorpUserProfileRespDTO) obj;
            knLogger.debug(methodName, "--->xdmResp - ", xdmResp);
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {

                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                Collection<KnXDMCorpUserProfileDTO> xdmUserProfileLists = xdmResp.getUserProfilelistLists();
                knLogger.debug(methodName, "--->xdmUserProfileLists - ", xdmUserProfileLists);

                KnJsonSubscriberUserProfileListResponse userProfileList = new KnJsonSubscriberUserProfileListResponse();
                KnJsonUserProfileInfo[] listinfoArr = new KnJsonUserProfileInfo[xdmUserProfileLists.size()];
                int i = 0;
                for (KnXDMCorpUserProfileDTO xdmListInfo : xdmUserProfileLists) {
                    KnJsonUserProfileInfo list = new KnJsonUserProfileInfo();
                    list.setProfileName(xdmListInfo.getProfileName());
                    list.setUserProfileId(xdmListInfo.getProfileId());
                    list.setUserProfileIndex(xdmListInfo.getUserProfileIndex());
                    list.setIsDefaultProfile(xdmListInfo.getIsDefaultProfile());
                    list.setOwnerIdList(xdmListInfo.getOwnerIdList());
                    listinfoArr[i++] = list;
                }
                userProfileList.setUserProfile(listinfoArr);
                resp.setUserProfile(listinfoArr);
                knLogger.debug(methodName, "--->userProfileList - ", userProfileList);
                //resp.setUserProfileList(userProfileList);
                knLogger.debug(methodName, "--->resp - ", resp);
                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);

            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    /**
     * Utility method to convert KnJsonMdnPerm[] to KnMdnPerm
     *
     * @param jsonTargetMdnArr
     * @return
     */

    public static KnMdnPerm[] targetMdnPermArray(KnJsonMdnPerm[] jsonTargetMdnArr) {
        final String methodName = "targetMdnPermArray(KnJsonTargetMdnPermList)";
        KnMdnPerm[] mdnPerms = null;
        if (jsonTargetMdnArr != null) {
            mdnPerms = new KnMdnPerm[jsonTargetMdnArr.length];
            int index = 0;
            for (KnJsonMdnPerm str : jsonTargetMdnArr) {
                KnMdnPerm targetMdnPerm = new KnMdnPerm();
                if (null != str.getMdn()) {
                    targetMdnPerm.setMdn(str.getMdn());
                }
                if (null != str.getAmbientListening()) {
                    targetMdnPerm.setAmbientListening(str.getAmbientListening());
                }
                if (null != str.getDiscreteListening()) {
                    targetMdnPerm.setDiscreteListening(str.getDiscreteListening());
                }
                if (null != str.getUserCheck()) {
                    targetMdnPerm.setUserCheck(str.getUserCheck());
                }
                if (null != str.getUserEnable()) {
                    targetMdnPerm.setUserEnable(str.getUserEnable());
                }
                if (null != str.getRemoteEmergPermission()) {
                    targetMdnPerm.setRemoteEmergencyPermission(str.getRemoteEmergPermission());
                }
                if (null != str.getMcVideoUnConfirmedPull()) {
                    targetMdnPerm.setMcVideoUnConfirmedPull(str.getMcVideoUnConfirmedPull());
                }
                mdnPerms[index] = targetMdnPerm;
                index++;
            }
            knLogger.debug(methodName, "Exit Point :");
        }
        return mdnPerms;
    }

    /**
     * @param obj
     * @param util
     * @return
     * @throws KnCorpDelegationException
     */

    public ICorpResponseDTO getUserProfileSubscriberListResponsePopulation(Object obj, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getUserProfileSubscriberListResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonUserProfileSubscriberListResponse();
        knLogger.info(methodName, "Recevied XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpUserProfileRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpUserProfileRespDTO xdmResp = (KnXDMCorpUserProfileRespDTO) obj;
            knLogger.debug(methodName, "--->xdmResp - ");
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                List<KnXDMMdnInfoDTO> xdmUserProfileMdnLists = xdmResp.getMdnList();
                knLogger.debug(methodName, "--->xdmUserProfileMdnLists - ", xdmUserProfileMdnLists);

                if (xdmUserProfileMdnLists != null) {
                    List<KnJsonMDNInfo> mdnInfos = new ArrayList<>(xdmUserProfileMdnLists.size());
                    for (KnXDMMdnInfoDTO xdmMdnInfoDTO : xdmUserProfileMdnLists) {
                        KnJsonMDNInfo mdnInfo = new KnJsonMDNInfo();
                        mdnInfo.setMdn(xdmMdnInfoDTO.getMdn());
                        mdnInfo.setDisplayName(xdmMdnInfoDTO.getName());
                        mdnInfo.setCorpID(xdmMdnInfoDTO.getCorpID());
                        mdnInfos.add(mdnInfo);
                    }
                    KnJsonMDNInfoList mdnInfoList = new KnJsonMDNInfoList();
                    mdnInfoList.setMdnInfo(mdnInfos);
                    resp.setMdnInfoList(mdnInfoList);
                    knLogger.debug(methodName, "--->mdnInfoList - ", mdnInfoList);

                    resp.setMdnList(mdnInfoList);

                    knLogger.debug(methodName, "--->resp - ", resp);
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getUserProfileDetailsResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "getUserProfileDetailsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        KnJsonUserProfileDetailsResponse resp = new KnJsonUserProfileDetailsResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpUserProfileRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpUserProfileRespDTO xdmResp = (KnXDMCorpUserProfileRespDTO) obj;
            knLogger.debug(methodName, "--->xdmResp - ", xdmResp);
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                //KnXDMUserProfileInfoDTO userProfileDetails = xdmResp.getUserProfileInfo();
                KnXDMCorpUserProfileDTO xdmuserProfileDetails = xdmResp.getUserProfileInfo();
                knLogger.debug(methodName, "--->xdmuserProfileDetails - ", xdmuserProfileDetails);
                KnJsonUserProfileInfo userProfileInfo = new KnJsonUserProfileInfo();
                //  userProfileInfo.setUserProfileId(xdmContactList.getProfileId());
                if (xdmuserProfileDetails.getProfileName() != null)
                    userProfileInfo.setProfileName(xdmuserProfileDetails.getProfileName());
                if (xdmuserProfileDetails.getContactListId() != null)
                    userProfileInfo.setContactListId(xdmuserProfileDetails.getContactListId());
                if (xdmuserProfileDetails.getTgscMode() != null) {
                    userProfileInfo.setTgscMode(xdmuserProfileDetails.getTgscMode());
                }

                   /* if(xdmuserProfileDetails.getSharingEnabled() != null) {
                        userProfileInfo.setSharingEnabled(String.valueOf(xdmuserProfileDetails.getSharingEnabled()));
                    }
                    if(xdmuserProfileDetails.getOwnerCorpId() != null) {
                        userProfileInfo.setOwnerCorpId(String.valueOf(xdmuserProfileDetails.getOwnerCorpId()));
                    }*/

                //userProfileFS parsing starts
                KnUserProfileFS userProfileFS = new KnUserProfileFS();
                String xdmUserProfileFS = xdmuserProfileDetails.getUserProfileFS();
                if (xdmUserProfileFS != null) {
                    userProfileFS.setPtx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.PUSHTOTEXT.value()) ? 1 : 0));
                    userProfileFS.setPtloc(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.PUSHTOLOCATION.value()) ? 1 : 0));
                    userProfileFS.setPtmd(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.PUSHTOMULTIMEDIA.value()) ? 1 : 0));
                    userProfileFS.setTgsclnt(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.TLKGRPSCANCLIENT.value()) ? 1 : 0));
                    userProfileFS.setGeofnc(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.GEOFENCEFEATURE.value()) ? 1 : 0));
                    userProfileFS.setBrdcrmb(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.BREADCUMB.value()) ? 1 : 0));
                    userProfileFS.setAmbientListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.AMBIENTLISTENING.value()) ? 1 : 0));
                    userProfileFS.setDiscreteListening(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.DISCRETELISTENING.value()) ? 1 : 0));
                    userProfileFS.setUserCheck(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.USERCHECK.value()) ? 1 : 0));
                    userProfileFS.setUserEnable(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.USERENABLE.value()) ? 1 : 0));
                    userProfileFS.setLocPublish(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value()) ? 1 : 0));
                    userProfileFS.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.MCVIDEOTX.value()) ? 1 : 0));
                    userProfileFS.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.MCVIDEORX.value()) ? 1 : 0));
                    userProfileFS.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value()) ? 1 : 0));
                    userProfileFS.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value()) ? 1 : 0));
                    userProfileFS.setOsm(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.OPERATIONALSTATUSMESSAGING.value()) ? 1 : 0));
                    userProfileFS.setEmergency(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.EMERGENCY.value()) ? 1 : 0));
                    userProfileFS.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmUserProfileFS, KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value()) ? 1 : 0));
                    userProfileInfo.setUserProfileFS(userProfileFS);
                }

                //userProfileFS parsing ends


                //emergencyConfig mapping new after starts--->
                KnEmergencyConfig emergencyConfig = new KnEmergencyConfig();
                KnJsonSubsEmergencyAttributes knSubsEmergencyConfigDTO = new KnJsonSubsEmergencyAttributes();
                KnXDMEmergencyConfig xdmEmergencyConfig = xdmuserProfileDetails.getEmergencyAttributes();
                if (xdmEmergencyConfig != null) {

                    knSubsEmergencyConfigDTO.setEmergCallType(xdmEmergencyConfig.getEmergCallType());
                    knSubsEmergencyConfigDTO.setEmergCancelPermission(xdmEmergencyConfig.getEmergCancelPermission());
                    knSubsEmergencyConfigDTO.setEmergInitPermission(xdmEmergencyConfig.getEmergInitPermission());
                    knSubsEmergencyConfigDTO.setEmergLMRBehavior(xdmEmergencyConfig.getEmergLMRBehavior());
                    knSubsEmergencyConfigDTO.setEmergOriginBitSet(xdmEmergencyConfig.getEmergOriginBitSet());
                    knSubsEmergencyConfigDTO.setEmergTermBitSet(xdmEmergencyConfig.getEmergTermBitSet());

                    Set<com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnEmergencyDestinationAttributes> emergDestAttributes = null;
                    Set<KnXDMEmergencyDestAttributes> xdmdestAttributes = xdmuserProfileDetails.getEmergencyAttributes().getEmergDestAttributes();
                    if (xdmdestAttributes != null) {
                        emergDestAttributes = new HashSet<>();
                        for (KnXDMEmergencyDestAttributes xdmdestAttribute : xdmdestAttributes) {
                            com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnEmergencyDestinationAttributes emergencyDestAttribute = new com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnEmergencyDestinationAttributes();
                            KnEmergencyDestination knEmergencyDestination = new KnEmergencyDestination();
                            emergencyDestAttribute.setDestAttributeCategory(xdmdestAttribute.getDestAttributeCategory());
                            emergencyDestAttribute.setDestAttributeType(xdmdestAttribute.getDestAttributeType());
                            emergencyDestAttribute.setDestAttributeUri(xdmdestAttribute.getDestAttributeUri());
                            emergDestAttributes.add(emergencyDestAttribute);
                        }
                    }

                    emergencyConfig.setEmergCallType(xdmEmergencyConfig.getEmergCallType());
                    emergencyConfig.setEmergCancelPermission(xdmEmergencyConfig.getEmergCancelPermission());
                    emergencyConfig.setEmergInitPermission(xdmEmergencyConfig.getEmergInitPermission());
                    emergencyConfig.setEmergLMRBehavior(xdmEmergencyConfig.getEmergLMRBehavior());
                    emergencyConfig.setEmergOriginBitSet(xdmEmergencyConfig.getEmergOriginBitSet());
                    emergencyConfig.setEmergTermBitSet(xdmEmergencyConfig.getEmergTermBitSet());
                    emergencyConfig.setEmergDestType(xdmEmergencyConfig.getEmergDestType());
                    emergencyConfig.setEmergDestAttributes(emergDestAttributes);
                    emergencyConfig.setEmergConfigTimer(xdmEmergencyConfig.getEmergConfigTimer());
                    userProfileInfo.setEmergencyConfig(emergencyConfig);
                }

                //emergencyConfig mapping new after ends--->
                //--->pppgrouplistinfo parsi
                Collection<KnCorpGroupListInfo> groupMembers = null;
                Collection<KnXDMGroupListInfoDTO> xdmGroupMembers = xdmuserProfileDetails.getGroupListInfo();
                knLogger.debug(methodName, "--->xdmGroupMembers - ", xdmGroupMembers);
                if (xdmGroupMembers != null) {
                    groupMembers = new ArrayList<KnCorpGroupListInfo>();
                    for (KnXDMGroupListInfoDTO xdmgroupMember : xdmGroupMembers) {
                        KnCorpGroupListInfo groupMember = new KnCorpGroupListInfo();
                        groupMember.setGroupId(xdmgroupMember.getGroupId());
                        groupMember.setZoneId(xdmgroupMember.getZoneId());
                        groupMember.setChannelId(xdmgroupMember.getChannelId());
                        groupMember.setPriority(xdmgroupMember.getPriority());
                        groupMember.setGroupName(xdmgroupMember.getGroupName().trim());
                        groupMember.setGroupType(xdmgroupMember.getGroupType());
                        KnCorpGroupMemberProp groupmemberprops = new KnCorpGroupMemberProp();
                        KnXDMGroupMdnInfoDTO xdmgrpMemProps = xdmgroupMember.getGroupMemProp();
                        groupmemberprops.setIsBroadcaster(String.valueOf(xdmgrpMemProps.getBroadcaster()));
                        groupmemberprops.setSupervisor(String.valueOf(xdmgrpMemProps.getSupervisor()));
                        groupmemberprops.setCallPermission(xdmgrpMemProps.getCallInitiatePermission() + ","
                                + xdmgrpMemProps.getCallReceivePermission() + "," + xdmgrpMemProps.getInCallPermission());
                        groupmemberprops.setVideoCallPermission(xdmgrpMemProps.getVideoCallInitiatePermission() + ","
                                + xdmgrpMemProps.getVideoCallReceivePermission() + "," + xdmgrpMemProps.getVideoInCallPermission());

                        groupmemberprops.setIsOsmAuthorized(String.valueOf(xdmgrpMemProps.getIsOSMAuthorize()));
                        groupmemberprops.setIsLocWatcher(String.valueOf(xdmgrpMemProps.getLocWatcher()));
                        groupMember.setGroupMemberProp(groupmemberprops);
                        groupMembers.add(groupMember);
                    }
                    Set<KnCorpGroupListInfo> groupListInfo = new HashSet<KnCorpGroupListInfo>(groupMembers);
                    knLogger.debug(methodName, "--->groupListInfo - ", groupListInfo);
                    userProfileInfo.setGroupListInfo(groupListInfo);
                }


                KnJsonMdnPerm[] knJsonMdnPerms = null;
                Collection<KnTargetMdnPermissionBitInfo> targetMdnPermissionBitInfoList = xdmuserProfileDetails.getTargetMdnPermissionBitInfoList();
                if (targetMdnPermissionBitInfoList != null && targetMdnPermissionBitInfoList.size() > 0) {
                    knJsonMdnPerms = new KnJsonMdnPerm[targetMdnPermissionBitInfoList.size()];
                    int cnt = 0;
                    for (KnTargetMdnPermissionBitInfo knTargetMdnPermissionBitInfo : targetMdnPermissionBitInfoList) {
                        KnJsonMdnPerm mdnPerm = new KnJsonMdnPerm();
                        mdnPerm.setAmbientListening(String.valueOf(knTargetMdnPermissionBitInfo.getAmbientListening()));
                        mdnPerm.setDiscreteListening(String.valueOf(knTargetMdnPermissionBitInfo.getDiscreteListening()));
                        mdnPerm.setMcVideoUnConfirmedPull(String.valueOf(knTargetMdnPermissionBitInfo.getMcVideoUnConfirmedPull()));
                        mdnPerm.setUserCheck(String.valueOf(knTargetMdnPermissionBitInfo.getUserCheck()));
                        mdnPerm.setUserEnable(String.valueOf(knTargetMdnPermissionBitInfo.getUserEnable()));
                        mdnPerm.setRemoteEmergPermission(String.valueOf(knTargetMdnPermissionBitInfo.getEmergPermission()));
                        mdnPerm.setMdn(String.valueOf(knTargetMdnPermissionBitInfo.getMdn()));
                        knJsonMdnPerms[cnt] = mdnPerm;
                        cnt++;

                    }
                }
                userProfileInfo.setTargetMdnPerms(knJsonMdnPerms);
                knLogger.debug(methodName, "--->userProfileInfo - ", userProfileInfo);
                resp.setUserProfileInfo(userProfileInfo);

                if (xdmResp.getOwnerIDList() != null) {
                    resp.setOwnerIdList(xdmResp.getOwnerIDList());
                }
                if (xdmResp.getSharingEnabled() != null) {
                    resp.setSharingEnabled(xdmResp.getSharingEnabled());
                }

                if (xdmResp.getUserProfileSharedCorpList() != null) {
                    resp.setUserProfileSharedCorpList(xdmResp.getUserProfileSharedCorpList());
                }
                resp.setOwnerCorpId(xdmResp.getOwnerCorpId());
                resp.setOwnerExtCorpId(xdmResp.getOwnerExtCorpId());
                knLogger.debug(methodName, "--->resp - ", resp);

                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);

            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }

    public ICorpResponseDTO getGroupUgwConfigDetailsResponsePopulation(Object obj, KnCorpDelegatorUtil util, KnTransactionInfo transactionInfo)
            throws KnCorpDelegationException {
        final String methodName = "getGroupUgwConfigDetailsResponsePopulation(Object)";
        knLogger.entry("Entry - ");
        this.util = util;
        ICorpResponseDTO resp = new KnJsonGroupUGWConfigDetailsResponse();
        knLogger.info(methodName, "Recieved XDM Server Success response");
        try {
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }
            if (!(obj instanceof KnXDMCorpGroupUgwConfigInfoRespDTO)) {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

            KnXDMCorpGroupUgwConfigInfoRespDTO xdmResp = (KnXDMCorpGroupUgwConfigInfoRespDTO) obj;
            knLogger.debug(methodName, "Processing XDM Server response - ");
            // resp.set
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                // Success - populateXdmResp xdm success
                util.populateXdmResp((KnStatusInfo) resp, xdmResp);

                resp.setCorpId(xdmResp.getCorpId());
                resp.setGroupId(xdmResp.getGroupId());
                resp.setUgwConfig(xdmResp.getUgwConfig());

                transactionInfo.setVersionId(xdmResp.getEtag());

                util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
            } else {
                knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        }
        return resp;
    }
    public KnXDMUserProfileFSDTO upmFsCommDtoConverter(KnUserProfileFS userProfileFS) {
        final String methodName = "upmFsCommDtoConverter()";
        knLogger.debug(methodName, "Entry userProfileFS:", userProfileFS);
        KnXDMUserProfileFSDTO upmFsDto = new KnXDMUserProfileFSDTO();
        upmFsDto.setAmbientListening(userProfileFS.getAmbientListening());
        upmFsDto.setBrdcrmb(userProfileFS.getBrdcrmb());
        upmFsDto.setDiscreteListening(userProfileFS.getDiscreteListening());
        upmFsDto.setGeofnc(userProfileFS.getGeofnc());
        upmFsDto.setLocPublish(userProfileFS.getLocPublish());
        upmFsDto.setMcVideoConfirmedPull(userProfileFS.getMcVideoConfirmedPull());
        upmFsDto.setMcVideoGroupRx(userProfileFS.getMcVideoGroupRx());
        upmFsDto.setMcVideoRx(userProfileFS.getMcVideoRx());
        upmFsDto.setMcVideoTx(userProfileFS.getMcVideoTx());
        upmFsDto.setPtloc(userProfileFS.getPtloc());
        upmFsDto.setPtmd(userProfileFS.getPtmd());
        upmFsDto.setPtx(userProfileFS.getPtx());
        upmFsDto.setTgsclnt(userProfileFS.getTgsclnt());
        upmFsDto.setUserCheck(userProfileFS.getUserCheck());
        upmFsDto.setUserEnable(userProfileFS.getUserEnable());
        upmFsDto.setOsm(userProfileFS.getOsm());
        upmFsDto.setEmergency(userProfileFS.getEmergency());
        upmFsDto.setSelfDnDPrivilege(userProfileFS.getSelfDnDPrivilege());
        knLogger.debug(methodName, "Exit upmFsDto:", upmFsDto);
        return upmFsDto;
    }


    public KnMailInfo sendTrkMaterialDataPopulation(KnCorpSubsInfoRespDTO xdmResp, KnCorpDelegatorUtil util,
                                                    KnActivationUtil activationUtil, String trkInfo)
            throws KnCorpDelegationException, KnDAOException {
        final String methodName = "sendTrkMaterialDataPopulation(Object)";
        knLogger.entry("Entry - ");
        this.activationUtil = activationUtil;
        this.util = util;
        KnMailInfo mailInfo = new KnMailInfo();
        knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);

        String userId = xdmResp.getUserId();
        String subscriberEmail = xdmResp.getEmailAddress();

        int messageId = MESSAGE_ID_THRIDPARTY_TRK_MATERIAL;

        knLogger.debug(methodName, "userId - ", KnGDPRTemplate.userId(userId));
        mailInfo = activationUtil.getMailInfo(messageId);
        knLogger.debug(methodName, "mailInfo - ", mailInfo);

        Collection<String> emailParamTagList = KnGeneralUtil.getParamTagForMsgId();
        knLogger.debug(methodName, "emailParamTagList - ", emailParamTagList);

        String cSkew = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnConstants.CSKSKEW);
        String pcSkew = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnConstants.PCKSKEW);
        String gmkSkew = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnConstants.GMKSKEW);
        String gmsDomain = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnConstants.GMSDOMAINID);
        String mcxDomain = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnConstants.MCXDOMAINID);

        Map<String, String> paramTagValueMap = populateTrkMaterialParamTagValue(emailParamTagList, trkInfo,
                cSkew, pcSkew, gmkSkew, gmsDomain, mcxDomain, userId);

        String properBody = activationUtil.prepareEmailBody(mailInfo.getBody(), paramTagValueMap);
        String properSubject = activationUtil.prepareEmailSubject(mailInfo.getSubject(), paramTagValueMap);
        knLogger.debug(methodName, "properBody - ", properBody);
        knLogger.debug(methodName, "properSubject - ", properSubject);

        mailInfo.setBody(properBody);
        mailInfo.setSubject(properSubject);
        mailInfo.setTo(userId);
        mailInfo.setMdn(xdmResp.getMdn());
        mailInfo.setMsgType(KnConstants.MSG_TYPE.EMAIL);
        knLogger.debug(methodName, "mailInfo - ", mailInfo);

        return mailInfo;
    }


    private Map<String, String> populateTrkMaterialParamTagValue(Collection<String> emailParamTagList, String trkInfo,
                                                                 String cSkew, String pcSkew, String gmkSkew, String gmsDomain, String mcxDomain, String userId) {
        String methodName = "populateParamTagValue(paramTagValueMap, emailParamTagList,activationCode,vasKeyValidity)";
        knLogger.info(methodName, "ENTRY, emailParamTagList -  ", emailParamTagList);
        Map<String, String> paramTagValueMap = new HashMap<String, String>();
        for (String paramTag : emailParamTagList) {
            if (EMAIL_TAG_USER_ID.equalsIgnoreCase(paramTag)) {
                paramTagValueMap.put(DOL_EMAIL_USER_ID, userId);
            } else if (EMAIL_TAG_TRK_MATERIAL.equalsIgnoreCase(paramTag)) {
                paramTagValueMap.put(DOL_EMAIL_TRK_MATERIAL, trkInfo);
            } else if (EMAIL_TAG_CSK_SKEW.equalsIgnoreCase(paramTag)) {
                paramTagValueMap.put(DOL_EMAIL_CSK_SKEW, cSkew);
            } else if (EMAIL_TAG_PCK_SKEW.equalsIgnoreCase(paramTag)) {
                paramTagValueMap.put(DOL_EMAIL_PCK_SKEW, pcSkew);
            } else if (EMAIL_TAG_GMK_SKEW.equalsIgnoreCase(paramTag)) {
                paramTagValueMap.put(DOL_EMAIL_GMK_SKEW, gmkSkew);
            } else if (EMAIL_TAG_GMS_DOMAINID.equalsIgnoreCase(paramTag)) {
                paramTagValueMap.put(DOL_EMAIL_GMS_DOMAINID, gmsDomain);
            } else if (EMAIL_TAG_MCX_DOMAINID.equalsIgnoreCase(paramTag)) {
                paramTagValueMap.put(DOL_EMAIL_MCX_DOMAINID, mcxDomain);
            }
        }
        return paramTagValueMap;

    }

    public Map<String, String> populateAccntMailParamTagValue(Collection<String> emailParamTagList, String userId, String mcId, String mcsTempPwd, String mcsDigestPwd, String deviceIMPU, String deviceIMPI, String loginUrl, String subscriberName) {
        String methodName = "populateAccntMailParamTagValue(paramTagValueMap, emailParamTagList,userId,mcId, mcsTempPwd, mcsDigestPwd, deviceIMPU, deviceIMPI, loginUrl, subscriberName)";
        knLogger.info( methodName, "ENTRY, emailParamTagList -  ", emailParamTagList);
        Map<String, String> paramTagValueMap = new HashMap<String, String>();
        for (String paramTag : emailParamTagList) {
            if (paramTag.equalsIgnoreCase(EMAIL_TAG_NETWORK_NAME)) {
                paramTagValueMap.put(DOL_EMAIL_NETWORK_NAME, subscriberName);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_MC_ID)) {
                paramTagValueMap.put(DOL_EMAIL_MC_ID, mcId);
            } else if (paramTag.equalsIgnoreCase(EMAIL_MCS_DIGEST_PASSWORD)) {
                paramTagValueMap.put(DOL_EMAIL_MCS_DIGEST_PASSWORD, mcsDigestPwd);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_DEVICE_IMPI)) {
                paramTagValueMap.put(DOL_EMAIL_DEVICE_IMPI, deviceIMPI);
            } else if (paramTag.equalsIgnoreCase(EMAIL_DEVICE_IMPU)) {
                paramTagValueMap.put(DOL_EMAIL_DEVICE_IMPU, deviceIMPU);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_MCS_LOGIN_URL)) {
                paramTagValueMap.put(DOL_EMAIL_MCS_LOGIN_URL, loginUrl);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_MCS_TEMP_PASSWORD)) {
                paramTagValueMap.put(DOL_EMAIL_MCS_TEMP_PASSWORD, mcsTempPwd);
            } else if (paramTag.equalsIgnoreCase(EMAIL_TAG_USER_ID)) {
                paramTagValueMap.put(DOL_EMAIL_USER_ID, userId);
            }
        }
        return paramTagValueMap;
    }
}


