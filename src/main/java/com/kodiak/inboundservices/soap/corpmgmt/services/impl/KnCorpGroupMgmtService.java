/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpGroupMgmtService.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        29-12-2010      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import static com.kodiak.authZService.util.KnAuthServiceConstants.Operation_Type.READ;
import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ALLOWEDSUPERVISORLIST.DISPATCHER;
import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ALLOWEDSUPERVISORLIST.INTEROP;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil.transactionInfo;
import static com.kodiak.authZService.util.KnAuthServiceConstants.Entity_Type.*;
import static com.kodiak.authZService.util.KnAuthServiceConstants.Operation_Type.*;
import static com.kodiak.authZService.util.KnAuthServiceConstants.SubOperation.*;

import java.util.*;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGroupInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGrpPropertyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSharedHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGrpPropertyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyGroupDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyGroupPropertyDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnParent;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntity;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntityAccessInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSubOperationInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnResouceInfo;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSubOperationInfo;
import org.springframework.util.StringUtils;

import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCorpAuthValidationResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnAuthZClientUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnAuthZPopulateReqUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpValidateRequestAuthHeader;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSubOperationInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpGroupMgmtXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpGroupMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpService;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GROUP_BROADCASTER_VALUES;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnConstants.SOFTWARE_PKG;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import com.kodiak.microservices.platform.logger.KnAuditWriter;

public class KnCorpGroupMgmtService extends KnCorpBaseService implements ICorpGroupMgmtService, ICorpService {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpGroupMgmtService.class);

    private static final String CLASS = KnCorpGroupMgmtService.class.getName();
    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnNormalizeImpl normalizer;
    private KnCorpGroupMgmtXDMDelegator groupMgmtDelegator;
    private KnAuditWriter audit;
    private KnAuthZPopulateReqUtil authZPopulateReqUtil;
    private KnAuthZClientUtil authZClientUtil;
    private KnCorpValidateRequestAuthHeader validateRequestAuthHeader;

    public KnCorpGroupMgmtService(String validationConfigFile, String errorMapperConfigFile, String subErrorConfigFile, String custErrorConfigFile, String businessErrorConfigFile) {
        validator = KnCorpValidator.getInstance(validationConfigFile);
        errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        subErrorMapper = KnCorpServiceSubError.getInstance(subErrorConfigFile, businessErrorConfigFile);
        groupMgmtDelegator = new KnCorpGroupMgmtXDMDelegator(errorMapper);
        authZPopulateReqUtil = new KnAuthZPopulateReqUtil();
        authZClientUtil = ApplicationContextProvider.getApplicationContext().getBean(KnAuthZClientUtil.class);
        this.validateRequestAuthHeader = new KnCorpValidateRequestAuthHeader();
        validateRequestAuthHeader = new KnCorpValidateRequestAuthHeader();
        try {
            //audit =  KnAuditHelper.getAuditLogger("4041");
            audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
            normalizer = KnNormalizeImpl.getInstance();
            knLogger.info("KnCorpGroupMgmtService()", "Audit initialized - ", audit);
        } catch (KnNormException e) {
            knLogger.error("KnCorpGroupMgmtService()", "Normalisation Failure - ", e);
            //todo
        } catch (Exception e) {
            knLogger.fatal("KnCorpGroupMgmtService()", "Unexpected Exception while initializing Service - ",
                    new KnException("", e.getMessage(), e));
        }
    }

    /**
     * This method is called by the CAT tool to create Group with the specified name
     * and the specified members or the sublists
     *
     * @param txnInfo      -transaction info holding the application and transaction ID
     * @param authInfo     -Holding the auth info i.e client type and protocol version
     * @param corpId       -Corporate id for which the group has to be created
     * @param groupName    -Name of the Group to be added
     * @param groupMembers -Members to be added to the group
     * @param sublistIds   -SubList Ids to be added to the group
     * @param OSMListId
     * @param grpShared
     * @param grpSharedCopList
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public ICorpResponseDTO createGroup(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String groupName,
                                        KnContactList groupMembers, KnStringArray sublistIds, KnInContextIdInfo inContextIdInfo,
                                        String groupType, KnContactList sublistMemberProperties, String contactPairing,
                                        String overrideDND, String avatar, String hangTimeOut, String emergOverrideDND,
                                        String emergHangTimeAddOn, String emergAutoFloorTimer, String OSMListId, String mcxGrpInd, String grpShared,
                                        List<KnJsonGrpSharedCorpInfo> grpSharedCopList,List<String> ownerIdList,String isPreConfigGroup,String ugwInterop,
                                        String authorizedLargeTG, String videoPermission, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "createGroup(KnTransactionInfo, KnAuthInfo, String, String, KnContactList, KnStringArray," +
                "KnInContextIdInfo, String, KnContactList, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "createGroup";
        // Creating instance of req dto and setting corpId, groupName, groupType, avatar, overrideDND, osmListId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setGroupName(groupName);
        reqDTO.setGroupType(groupType);
        reqDTO.setAvatar(avatar);
        reqDTO.setVideoPermission(videoPermission);
        reqDTO.setOverrideDND(overrideDND);
        reqDTO.setOSMListId(OSMListId);
        reqDTO.setGrpShared(grpShared);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.createGroup.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value()); 
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_NUM_CREATE_BROADCAST_GRP_REQ_RCVD);
        ICorpResponseDTO groupInfo;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            groupInfo = new KnJsonGroupInfoResponse();
        } else {
            groupInfo = new KnGroupInfoResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            if (!StringUtils.isEmpty(OSMListId)) {
                inputMap.put(OSMLISTID, OSMListId);
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "The createion of groups contact list contains the new  sublists Ids - "
                    , sublistIds);
            if (!isObjectNull(sublistIds)) {
                getIdsForValidation(ADDED_SUBLISTS, sublistIds.getValue(), inputMap);
                //Duplicate of Sublist id passed to be added
                knLogger.debug(methodName, "Duplicate check for the addedSublistIds - ", sublistIds);
                checkDuplicate(sublistIds, DUPLICATE_SUBLIST_IDS, failureList, subErrorMapper);
            }
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            //inputMap.put(OSMLISTID, osmListId);
            knLogger.debug(methodName, "Group Name passed in request - ", groupName);
            if (!KnCorpServiceCommonUtil.isNullOrEmpty(groupName)) {
                groupName = groupName.trim();
            }
            inputMap.put(GROUP_NAME, groupName);
            if (!isObjectNull(groupType)) {
                inputMap.put(GROUP_TYPE, groupType);
            }
            if (!isObjectNull(avatar)) {
                inputMap.put(AVATAR, avatar);
            } else {
                avatar = AVATAR_DEFAULT_VALUE;
            }
			if (!isObjectNull(mcxGrpInd)) {
				inputMap.put(MCX_GRP, mcxGrpInd);
			}if (!isObjectNull(videoPermission) && !videoPermission.isEmpty()) {
                inputMap.put(VIDEO_PERMISSION, videoPermission);
            }
            // This variable will be use to verify atleast 1 dispatcher required while creating group
            int dispatcherMemberCounter = 0;
            //Group Broadcaster counter for validating atleast 1 broadcaster required in broadcast group.
            int groupBroadcasterCount = 0;
            knLogger.debug(methodName, "The ContactList Ids to be added - ", groupMembers);
            KnContactList allMemberList = new KnContactList();
            Collection<KnContact> allMemberListColl = new ArrayList<KnContact>();
            Collection<String> supervisorColl = new ArrayList<String>();
            Collection<String> locWatcherColl = new ArrayList<>();
            List<String> broadcasterColl = new ArrayList<String>();
            List<String> callPermissionList = new ArrayList<>();
            List<String> videoCallPermissionList = new ArrayList<>();
            List<String> isOsmAuthorizedList = new ArrayList<>();
            if (!isObjectNull(groupMembers)) {
                KnContact[] groupMemContactList = groupMembers.getContact();
                if (!isObjectNull(groupMemContactList)) {
                    for (KnContact contact : groupMemContactList) {
                        allMemberListColl.add(contact);
                        String supervisor = contact.getSupervisor();
                        String broadcaster = contact.getBroadcaster();
                        String locWatcher = contact.getLocWatcher();
                        if (!isObjectNull(broadcaster)) {
                            broadcasterColl.add(broadcaster);
                        }
                        if (!isObjectNull(locWatcher)) {
                            locWatcherColl.add(locWatcher);
                        }
                        if (!isObjectNull(contact.getIsOsmAuthorized())) {
                            isOsmAuthorizedList.add(contact.getIsOsmAuthorized());
                        }
                        if (GROUP_BROADCASTER_VALUES.BROADCASTER.value().equalsIgnoreCase(broadcaster)) {
                            groupBroadcasterCount++;
                        }
                        // If surevisor is null don't set for validation and also if supervisor value equal to
                        // SUPERVISOR_EXCEPTIONAL_ALLOWED_VALUE don't set for validation because 2 is allowed
                        // for dispatch group
                        if (supervisor != null) {
                            if (DISPATCH_GROUP_TYPE_VALUE.equalsIgnoreCase(groupType)) {
                                if (!supervisor.equalsIgnoreCase(DISPATCHER.value()) &&
                                        !supervisor.equalsIgnoreCase(INTEROP.value())) {
                                    supervisorColl.add(contact.getSupervisor());
                                }
                                if (supervisor.equalsIgnoreCase(DISPATCHER.value())) {
                                    dispatcherMemberCounter++;
                                }
                            } else {
                                if (!supervisor.equalsIgnoreCase(INTEROP.value())) {
                                    supervisorColl.add(contact.getSupervisor());
                                }
                            }
                        }
                        if (!isObjectNull(contact.getCallPermission()))
                            callPermissionList.add(contact.getCallPermission());
                        if (!isObjectNull(contact.getVideoCallPermission()))
                            videoCallPermissionList.add(contact.getVideoCallPermission());

                    }
                }
            }

            // call validation for atleast 1 dispatcher required for dispatch group
            //commented below lines since empty group creation has to be support for UPM
			/*
			 * if (DISPATCH_GROUP_TYPE_VALUE.equalsIgnoreCase(groupType)) {
			 * validateMinMemPropCount(dispatcherMemberCounter, MINIMUM_DISPATCH_MEMBER,
			 * failureList, subErrorMapper); }
			 */

            knLogger.debug(methodName, "sublistMemberProperties - ", sublistMemberProperties);
            if (!isObjectNull(sublistMemberProperties)) {
                KnContact[] listMemContactList = sublistMemberProperties.getContact();
                if (!isObjectNull(listMemContactList)) {
                    for (KnContact contact : listMemContactList) {
                        allMemberListColl.add(contact);
                        knLogger.debug(methodName, "contact.getSupervisor() - ", KnGDPRTemplate.mdn(contact.getSupervisor()));
                        String sup = contact.getSupervisor();
                        String broadcaster = contact.getBroadcaster();
                        String locWatcher = contact.getLocWatcher();
                        if (!isObjectNull(broadcaster)) {
                            broadcasterColl.add(broadcaster);
                        }
                        if (GROUP_BROADCASTER_VALUES.BROADCASTER.value().equalsIgnoreCase(broadcaster)) {
                            groupBroadcasterCount++;
                        }
                        if (!isObjectNull(sup)) {
                            supervisorColl.add(sup);
                        }
                        if (!isObjectNull(locWatcher)) {
                            locWatcherColl.add(locWatcher);
                        }
                        String callPermossion = contact.getCallPermission();
                        if (!isObjectNull(callPermossion))
                            callPermissionList.add(callPermossion);
                        String videoCallPermission = contact.getVideoCallPermission();
                        if (!isObjectNull(videoCallPermission))
                            videoCallPermissionList.add(videoCallPermission);
                    }
                }
            }

            // call validation for atleast 1 broadcaster required for broadcast group
            if (BROADCAST_GROUP_TYPE_VALUE.equalsIgnoreCase(groupType)) {
            	//commented below line since empty group creation has to be support for UPM
                //validateMinMemPropCount(groupBroadcasterCount, MINIMUM_BROADCAST_MEMBER, failureList, subErrorMapper);
                String[] broadcasterArr = broadcasterColl.toArray(new String[broadcasterColl.size()]);
                setBroadcasterValuesForValidation(BROADCASTER_LIST, broadcasterArr, inputMap);
                if (!isObjectNull(overrideDND)) {
                    inputMap.put(OVERRIDEDND, overrideDND);
                } else {
                    overrideDND = OVERRIDEDND_DEFAULT_VALUE;
                }
            } else if(IS_MCX_GROUP.equals(mcxGrpInd)){

                //Check for supervisors if it has values other than 1 or 2.
                String[] supervisorArr = new String[supervisorColl.size()];
                int supervisiorIndex = 0;
                for (String str : supervisorColl) {
                    knLogger.debug(methodName, "supervisorArr value - ", str);
                    supervisorArr[supervisiorIndex] = str;
                    supervisiorIndex = supervisiorIndex + 1;
                }
                setMcxGroupSupervisorValuesForValidation(SUPERVISOR_LIST, supervisorArr, inputMap);
                // LocWatcher validation: it should be 0 or 1; otherwise error will popup.
                String[] locWatcherArr = new String[locWatcherColl.size()];
                int locWatcherIndex = 0;
                for (String locStr : locWatcherColl) {
                    knLogger.debug(methodName, "locWatcherArr value - ", locStr);
                    locWatcherArr[locWatcherIndex] = locStr;
                    locWatcherIndex = locWatcherIndex + 1;
                }
                setLocWatcherValuesForValidation(LOCWATCHER_LIST, locWatcherArr, inputMap);
            }
            else{
                //Check for supervisors if it has values other than 1 or 2.
                String[] supervisorArr = new String[supervisorColl.size()];
                int supervisiorIndex = 0;
                for (String str : supervisorColl) {
                    knLogger.debug(methodName, "supervisorArr value - ", str);
                    supervisorArr[supervisiorIndex] = str;
                    supervisiorIndex = supervisiorIndex + 1;
                }
                setSupervisorValuesForValidation(SUPERVISOR_LIST, supervisorArr, inputMap);
                // LocWatcher validation: it should be 0 or 1; otherwise error will popup.
                String[] locWatcherArr = new String[locWatcherColl.size()];
                int locWatcherIndex = 0;
                for (String locStr : locWatcherColl) {
                    knLogger.debug(methodName, "locWatcherArr value - ", locStr);
                    locWatcherArr[locWatcherIndex] = locStr;
                    locWatcherIndex = locWatcherIndex + 1;
                }
                setLocWatcherValuesForValidation(LOCWATCHER_LIST, locWatcherArr, inputMap);
            }

            if (!callPermissionList.isEmpty())
                setCallPermissionValuesForValidation(CALL_PERMISSION_LIST, callPermissionList, inputMap);
            if (!videoCallPermissionList.isEmpty())
                setVideoCallPermissionValuesForValidation(VIDEO_CALL_PERMISSION_LIST, videoCallPermissionList, inputMap);

            if (!isOsmAuthorizedList.isEmpty()) {
                setIsOsmAuthorizeValuesForValidation(OSM_AUTHORIZE_LIST, isOsmAuthorizedList, inputMap);
            }

            KnContact[] allMemberListArr = new KnContact[allMemberListColl.size()];
            int i = 0;
            for (KnContact contact : allMemberListColl) {
                allMemberListArr[i] = contact;
                i = i + 1;
            }

            allMemberList.setContact(allMemberListArr);

            // if (groupMembers != null) {
            //allMemberList = groupMembers;
            // KnContact[] contactList = groupMembers.getContact();
            normalisedMdnListInContactListForValidation(MDN_LIST, allMemberList, inputMap, normalizer, KnCorpServiceConstants.CREATE_GROUP);
            // }
            
            //commented below lines since empty group creation has to be support for UPM

          /*  if (((isObjectNull(inputMap.get(MDN_LIST)) || ((List<Map<String, String>>) inputMap.get(MDN_LIST)).size() <= 0)
                    &&
                    (isObjectNull(sublistIds) || (isObjectNull(sublistIds.getValue()) || sublistIds.getValue().length <= 0)))

                    ||
                    ((isObjectNull(sublistIds) || (isObjectNull(sublistIds.getValue()) || sublistIds.getValue().length <= 0))
                            &&
                            (isObjectNull(groupMembers) || (isObjectNull(groupMembers.getContact()) || groupMembers.getContact().length <= 0)))
            ) {

                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(GROUP_MEMBERS);
                inputParameters.add(SUBLIST_IDS);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            } */

            Collection<String[]> strMdnList = new ArrayList<String[]>();
            //Check for duplicates values passed in the request.
            //Duplicate of mdn passed to be added
            if (groupMembers != null) {
                String[] contacts = convertContactListToStringToArray(groupMembers);
                knLogger.debug(methodName, "Duplicate check for the contacts - ", KnGDPRTemplate.mdnArray(contacts));
                checkDuplicate(contacts, DUPLICATE_GROUP_MEMBERS, failureList, subErrorMapper);
                if (!isObjectNull(contacts) && contacts.length > 0) {
                    strMdnList.add(contacts);
                }
            }
            knLogger.debug(methodName, "After check Dpulicates failurelist - ", failureList);


            //Diuplicate check in sublistMemberProperties
            if (!isObjectNull(sublistMemberProperties)) {
                String[] sublistMembersProps = convertContactListToStringToArray(sublistMemberProperties);
                knLogger.debug(methodName, "Duplicate check for the sublistMembersProps - ", sublistMembersProps);
                checkDuplicate(sublistMembersProps, DUPLICATE_SUBLIST_MEMBERS_PROPS, failureList, subErrorMapper);
                if (!isObjectNull(sublistMembersProps) && sublistMembersProps.length > 0) {
                    strMdnList.add(sublistMembersProps);
                }
            }

            if (DISPATCH_GROUP_TYPE_VALUE.equalsIgnoreCase(groupType)) {
                if (!isObjectNull(contactPairing)) {
                    inputMap.put(CONTACT_PAIRING, contactPairing);
                }
            }
            /*knLogger.debug( methodName, "Before checkDupilcateBetweenList for checking Duplicates between any Mdn List passed.");
        checkDupilcateBetweenList(DUPLICATES_ACCROSS_MDNS, failureList, subErrorMapper, strMdnList);
        knLogger.debug( methodName, "After checkDupilcateBetweenList.");*/

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            String hierarchyId = null;
            boolean isHierarchyIdPassed = false;
            knLogger.debug(methodName, "createGroup: isHierarchyIdPassed initialized to - ", isHierarchyIdPassed);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            hierarchyId = inContextIdList.getValue()[0];
                            isHierarchyIdPassed = true;
                            knLogger.debug(methodName, "createGroup: isHierarchyIdPassed set to - ", isHierarchyIdPassed, ", hierarchyId - ", hierarchyId);
                            inputMap.put(HIERARCHYID, hierarchyId);
                        } else {
                            knLogger.debug(methodName, "idType=3 but inContextIdList is empty, no hierarchyId to validate");
                        }
                    } else {
                        // Existing idType=1 (BAN) / idType=2 (FAN) flow — unchanged
                        inputMap.put(ID_TYPE, idType);
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            String[] inContextlist = inContextIdList.getValue();
                            setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                            if (!isObjectNull(ownerIdList)) {
                                String ownerIds[] = ownerIdList.toArray(new String[ownerIdList.size()]);
                                setOwnerFanIdsIntoMapForValidation(ID_LIST_LIST, ownerIds, inputMap, idType);
                            }
                        } else {
                            if (!isObjectNull(mcxGrpInd)) {
                                Collection<String> inputParameters = new ArrayList<String>();
                                inputParameters.add(ID_LIST_LIST);
                                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                                failureList.add(failure);
                            }
                        }
                    }
                }
            }
            if (!isObjectNull(hangTimeOut) && !isEmpty(hangTimeOut)) {
                inputMap.put(HANG_TIME_OUT, hangTimeOut);
            }
            if (!isObjectNull(emergOverrideDND) && !isEmpty(emergOverrideDND)) {
                inputMap.put(EMERGENCY_OVERRIDE_DND, emergOverrideDND);
            }
            if (!isObjectNull(emergHangTimeAddOn) && !isEmpty(emergHangTimeAddOn)) {
                inputMap.put(EMERGENCY_HANG_TIME_ADDON, emergHangTimeAddOn);
            }
            if (!isObjectNull(emergAutoFloorTimer) && !isEmpty(emergAutoFloorTimer)) {
                inputMap.put(EMERGENCY_AUTO_FLOOR_TIMER, emergAutoFloorTimer);
            }

            if(!isObjectNull(grpShared)){
                inputMap.put(GROUP_SHARED, grpShared);
            }

            if(!isObjectNull(grpSharedCopList)){
                Set<String> extCorpIdSet = new HashSet<>();
                Set<String> intCorpIdSet = new HashSet<>();
                for(KnJsonGrpSharedCorpInfo sharedCorpInfo :grpSharedCopList){
                    if(!isObjectNull(sharedCorpInfo.getExtCorpID()))
                        extCorpIdSet.add(sharedCorpInfo.getExtCorpID().trim());

                    if(!isObjectNull(sharedCorpInfo.getIntCorpID()))
                        intCorpIdSet.add(sharedCorpInfo.getIntCorpID());
                }

                if (!isObjectNull(extCorpIdSet)) {
                    String[] sharedExtCorpIdArray = extCorpIdSet.toArray(new String[extCorpIdSet.size()]);
                    getIdsForValidation(EXTCORPID_LIST, EXT_CORPID, sharedExtCorpIdArray, inputMap);

                }

                if (!isObjectNull(intCorpIdSet)) {
                    String[] sharedIntCorpIdArray = intCorpIdSet.toArray(new String[intCorpIdSet.size()]);
                    getIdsForValidation(CORPID_LIST, CORPID, sharedIntCorpIdArray, inputMap);

                }

                //TODO:validate grp properties

            }
            if (!isObjectNull(isPreConfigGroup)) {
                if (Objects.equals(isPreConfigGroup, FEATURE_ENABLED) && groupMembers != null && groupMembers.getContact() != null
                        && (groupMembers.getContact().length != 0)) {
                    knLogger.debug(methodName, "members are not allowed for PreConfigGroup ", groupMembers);
                    Collection<String> inputParameters = new ArrayList<String>();
                    KnFailure failure = formSubErrorForIds(MEMBERS_NOT_ALLOWED, subErrorMapper, inputParameters);
                    failureList.add(failure);
                }
                if(Objects.equals(isPreConfigGroup, FEATURE_ENABLED) && Objects.equals(mcxGrpInd, FEATURE_ENABLED)){
                    knLogger.debug(methodName, "mcx are not allowed for PreConfigGroup ", mcxGrpInd);
                    Collection<String> inputParameters = new ArrayList<String>();
                    inputParameters.add(ADDED_GROUP_MEMBERS);
                    KnFailure failure = formSubErrorForIds(MCXGROUP_FEATURE_NOT_ALLOWED, subErrorMapper, inputParameters);
                    failureList.add(failure);
                }

            }
            if(!isObjectNull(isPreConfigGroup)){
                knLogger.debug( "adding it ", isPreConfigGroup);
                inputMap.put(IS_PRE_CONFIG_GROUP, isPreConfigGroup);
            }

            if(!isObjectNull(ugwInterop)){
                knLogger.debug("Adding ugwInterop,",ugwInterop);
                inputMap.put(UGW_INTEROP,ugwInterop);
            }
            if(!isObjectNull(authorizedLargeTG)){
                knLogger.debug("Adding authorizedLargeTG,",authorizedLargeTG);
                inputMap.put(AUTHORIZED_LARGE_TG,authorizedLargeTG);
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    String userId = null;
                    if (isHierarchyIdPassed) {
                        HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                        KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                        if (!authValidationResponse.isSuccess()) {
                            knLogger.error("Authentication failed for createGroup - CorpId: " + corpId);
                            setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupInfo, errorMapper);
                            return groupInfo;
                        }
                        userId = authValidationResponse.getUserId();
                        knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                        knLogger.debug(methodName, "AuthZ Check: Validating CREATE permission for TALKGROUP - CorpId: ", corpId);
                        KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), null, KnAuthServiceConstants.Operation_Type.CREATE.value(), null);
                        if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                            knLogger.error(methodName, "AuthZ: User is not authorized to create group - CorpId: ", corpId);
                            setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupInfo, errorMapper);
                            return groupInfo;
                        }
                        knLogger.debug(methodName, "AuthZ Check: User authorized to create group");
                    } else {
                        knLogger.debug(methodName, "AuthZ Check: User authorized to create group");
                    }
                    knLogger.debug(methodName, "Calling the delegator to createGroup.");
                    groupInfo = groupMgmtDelegator.createGroup(txnInfo, authInfo, corpId, groupName, groupMembers, sublistIds,
                            inContextIdInfo, groupType, sublistMemberProperties, contactPairing, overrideDND, avatar, hangTimeOut,
                            emergOverrideDND, emergHangTimeAddOn, emergAutoFloorTimer, OSMListId, mcxGrpInd,grpShared,grpSharedCopList,
                            ownerIdList,hierarchyInterfaceType, intfType, isPreConfigGroup,ugwInterop,authorizedLargeTG,hierarchyId,videoPermission);
                    knLogger.debug(methodName, "After call to the delegator to createGroup.",
                            " Result Ontained i.e statusInfo - ", groupInfo);
                if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) groupInfo).getCode())) {
                    KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_NUM_CREATE_BROADCAST_GRP_REQ_SUCC);
                    try {
                        KnJsonGroupInfoResponse knJsonGroupInfoResponse = (KnJsonGroupInfoResponse) groupInfo;
                        KnJsonGroupInfo knJsonGroupInfo = knJsonGroupInfoResponse.getGroupInfo();
                        String createdGroupId = knJsonGroupInfo.getGroupId();
                        knLogger.debug(methodName, "AuthZ: Registering created group with ID: ", createdGroupId);
                        String formattedResourceId = "G_"+corpId+"."+createdGroupId;
                        // Use utility method to create setEntityList request
                        List<String> adminList = new ArrayList<>();
                        adminList.add(userId);
                        KnAuthSdkReq setEntityListReq = null;
                        if(isHierarchyIdPassed){
                            knLogger.debug(methodName, "AuthZ: Registering group under hierarchyId: ", hierarchyId);
                            setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                                    formattedResourceId,KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),hierarchyId,null,adminList);
                        }else{
                            knLogger.debug(methodName, "AuthZ: Registering group under corpId: ", corpId);
                            setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                                    formattedResourceId,KnAuthServiceConstants.Entity_Type.AGENCY.value(),corpId,null,adminList);
                        }
                        authZClientUtil.setEntityList(setEntityListReq, txnInfo);
                        knLogger.debug(methodName, "AuthZ: Successfully registered group ", createdGroupId, " with AuthZ");
                    } catch (Exception e) {
                        knLogger.error(methodName, "AuthZ: Failed to register group with AuthZ (non-blocking): ", e);
                        if (isHierarchyIdPassed) {
                            try {
                                KnJsonGroupInfoResponse knJsonGroupInfoResponse = (KnJsonGroupInfoResponse) groupInfo;
                                KnJsonGroupInfo knJsonGroupInfo = knJsonGroupInfoResponse.getGroupInfo();
                                String createdGroupId = knJsonGroupInfo.getGroupId();
                                knLogger.debug(methodName, "AuthZ: Registering created group with ID: ", createdGroupId);
                                String formattedResourceId = "G_" + corpId + "." + createdGroupId;
                                // Use utility method to create setEntityList request
                                List<String> adminList = new ArrayList<>();
                                adminList.add(userId);
                                // Build parent list: owner hierarchy (or corp) + all shared hierarchies
                                List<KnParent> parentList = new ArrayList<>();
                                if (isHierarchyIdPassed) {
                                    knLogger.debug(methodName, "AuthZ: Registering group under hierarchyId: ", hierarchyId);
                                    KnParent ownerParent = new KnParent();
                                    ownerParent.setParentEntityType(KnAuthServiceConstants.Entity_Type.ORGANIZATION.value());
                                    ownerParent.setParentEntityId(hierarchyId);
                                    parentList.add(ownerParent);
                                } else {
                                    knLogger.debug(methodName, "AuthZ: Registering group under corpId: ", corpId);
                                    KnParent corpParent = new KnParent();
                                    corpParent.setParentEntityType(KnAuthServiceConstants.Entity_Type.AGENCY.value());
                                    corpParent.setParentEntityId(corpId);
                                    parentList.add(corpParent);
                                }
                                // Add all sharedHierarchyIds from grpSharedCopList
                                if (grpSharedCopList != null) {
                                    for (KnJsonGrpSharedCorpInfo sharedCorpInfo : grpSharedCopList) {
                                        if (sharedCorpInfo.getHierarchyList() != null) {
                                            for (KnJsonGrpHierarchyInfo hierInfo : sharedCorpInfo.getHierarchyList()) {
                                                if (hierInfo.getSharedHierarchyId() != null && !hierInfo.getSharedHierarchyId().isEmpty()) {
                                                    KnParent sharedParent = new KnParent();
                                                    sharedParent.setParentEntityType(KnAuthServiceConstants.Entity_Type.ORGANIZATION.value());
                                                    sharedParent.setParentEntityId(hierInfo.getSharedHierarchyId());
                                                    parentList.add(sharedParent);
                                                    knLogger.debug(methodName, "AuthZ: Adding sharedHierarchyId to parent list: ", hierInfo.getSharedHierarchyId());
                                                }
                                            }
                                        }
                                    }
                                }
                                KnAuthSdkReq setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId,
                                        KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), formattedResourceId, parentList, null, adminList);
                                authZClientUtil.setEntityList(setEntityListReq, txnInfo);
                                knLogger.debug(methodName, "AuthZ: Successfully registered group ", createdGroupId, " with AuthZ");
                            } catch (Exception ex) {
                                knLogger.error(methodName, "AuthZ: Failed to register group with AuthZ (non-blocking): ", ex);
                            }
                        }
                    }
                }
                    setServiceError(subErrorMapper, (KnStatusInfo) groupInfo);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) groupInfo);
                    setFailureListInStatus((KnStatusInfo) groupInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in createGroup :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in createGroup :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) groupInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while createGroup - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupInfo, errorMapper);

        } finally {
            if (((KnStatusInfo) groupInfo).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupInfo).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return groupInfo;
    }


    /**
     * This method will return the groups available for the corporate.
     *
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id for which the group List has to be fetched
     * @return KnGroupListResponse -List of Group available for the Corporate
     */
    public ICorpResponseDTO getGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                         KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType, String fetchSize, String nextToken) {
        final String methodName = "getGroupList(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo, KnConstants.INTERFACE_TYPE, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getGroupList";
        // Creating instance of req dto and setting corpId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getGroupList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO groupList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            groupList = new KnJsonGroupListResponse();
        } else {
            groupList = new KnGroupListResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            if (isObjectNull(fetchSize) || fetchSize.equals("")) {
                //added fetchSize as 0, bcoz to skip pagination query if nextToken and fetchSize both are 0
                fetchSize = "0";
            } else {
                inputMap.put(FETCH_SIZE1000, fetchSize);
            }
            if (isObjectNull(nextToken) || nextToken.equals("")) {
                nextToken = DEFAULT_NEXT_TOKEN;
            }
            inputMap.put(NEXT_TOKEN, nextToken);

            //setting custom parameters for validation if it is not null
            // Based on this (customApiCall) int value, Delegator will decide which API to call (custom or product)
            // 0 - Product API call, 1 - Custom API call
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(KnConstants.HIERARCHY_TYPE.HIERARCHY))
                customApiCall = 1;

            String hierarchyId = null;
            boolean isHierarchyIdPassed = false;
            knLogger.debug(methodName, "getGroupList: isHierarchyIdPassed initialized to - ", isHierarchyIdPassed);

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        isHierarchyIdPassed = true;
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            hierarchyId = inContextIdList.getValue()[0];
                            knLogger.debug(methodName, "getGroupList: isHierarchyIdPassed set to - ", isHierarchyIdPassed, ", hierarchyId - ", hierarchyId);
                            inputMap.put(HIERARCHYID, hierarchyId);
                        } else {
                            knLogger.debug(methodName, "idType=3 but inContextIdList is empty, no hierarchyId to validate");
                        }
                    } else {
                        inputMap.put(ID_TYPE, idType);
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                                (inContextIdList.getValue().length) > 0) {
                            String[] inContextlist = inContextIdList.getValue();
                            setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                            String masterListVersionId = txnInfo.getMasterListVersionId();
                            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                            inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
                            //customApiCall = 1;
                        }
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                int fetchSizeI = Integer.parseInt(fetchSize);
                int nextTokenI = Integer.parseInt(nextToken);

                knLogger.debug(methodName, "Before call to the delegator to getGroupList.");
                groupList = groupMgmtDelegator.getGroupList(txnInfo, authInfo, corpId, customApiCall, inContextIdInfo,
                        hierarchyInterfaceType, intfType, fetchSizeI, nextTokenI,hierarchyId);
                knLogger.debug(methodName, "After call to the delegator to getGroupList.",
                        " Result Obtained i.e groupList - ", groupList);
                setServiceError(subErrorMapper, (KnStatusInfo) groupList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocurred in getGroupList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocurred in getGroupList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) groupList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getGroupList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupList, errorMapper);

        } finally {
            if (((KnStatusInfo) groupList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return groupList;
    }

    /**
     * This method is used to fetch all the groups available for the subscriber i.e the subscriber being a part of the
     * group.
     *
     * @param txnInfo       -transaction info holding the application and transaction ID
     * @param authInfo      -Holding the auth info i.e client type and protocol version
     * @param corpId        -Corporate id specifying the corporate under consideration
     * @param subscriberMdn -Subscribers mdn for which the groupList has to be fetched(i.e subscriber being a member of the GRP)
     * @return KnGroupListResponse --List of Group where subscriber is a member
     */
    public ICorpResponseDTO getSubscriberGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                   String subscriberMdn, KnInContextIdInfo inContextIdInfo,
                                                   KnConstants.INTERFACE_TYPE intfType, String fetchSize, String nextToken) {
        final String methodName = "getSubscriberGroupList(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubscriberGroupList";
        // Creating instance of req dto and setting corpId,subscriberMDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getSubscriberGroupList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GRP_LIST_REV_GRPMEM_MDN_REQ);
        ICorpResponseDTO groupListResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            groupListResponse = new KnJsonGroupListResponse();
        } else {
            groupListResponse = new KnGroupListResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!KnCorpServiceCommonUtil.isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

            if (isObjectNull(fetchSize)) {
                fetchSize = DEFAULT_FETCH_SIZE;
            }
            inputMap.put(FETCH_SIZE1000, fetchSize);
            if (!isObjectNull(nextToken)) {
                inputMap.put(NEXT_TOKEN, nextToken);
            }

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for getSubscriberGroupList - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupListResponse, errorMapper);
                    return groupListResponse;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);

                knLogger.debug(methodName, "AuthZ Check: Validating READ permission for subscriber group list - subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), subscriberMdn,
                        READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "AuthZ: User is not authorized to view subscriber group list - subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupListResponse, errorMapper);
                    return groupListResponse;
                }
                knLogger.debug(methodName, "AuthZ Check: User authorized to view subscriber group list");

                Integer fetchSizeI = null;
                Integer nextTokenI = null;
                if (!isObjectNull(fetchSize) && !isObjectNull(nextToken)) {
                    fetchSizeI = Integer.valueOf(fetchSize);
                    nextTokenI = Integer.valueOf(nextToken);
                }
                knLogger.debug(methodName, "Before call to the delegator to getSubscriberGroupList.");
                groupListResponse = groupMgmtDelegator.getSubscriberGroupList(txnInfo, authInfo, corpId, subscriberMdn,
                        inContextIdInfo, hierarchyInterfaceType, intfType, fetchSizeI, nextTokenI);
                knLogger.debug(methodName, "After call to the delegator to selectGroupList.",
                        " Result Ontained i.e groupListResponse - ", groupListResponse);
                setServiceError(subErrorMapper, (KnStatusInfo) groupListResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscriberGroupList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupListResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupListResponse);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscriberGroupList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) groupListResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubscriberGroupList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupListResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) groupListResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GRP_LIST_REV_GRPMEM_MDN_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupListResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Data Validation Performed.");
        }
        return groupListResponse;
    }


    /**
     * This method is used to fetch the gropu details of the group id passed in the request which is under the corp Id
     * passed in request
     *
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id for which the group List has to be fetched
     * @param groupId  -Id which is a primary key to the actual group under consideration
     * @return KnGroupDetailsResponse -Group Details fetched for the group
     */
    public ICorpResponseDTO getGroupDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String groupId,
                                            KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getGroupDetails(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo )";
        knLogger.info(methodName, "Entry point");
        final String operation = "getGroupDetails";
        //creating instance of reqDTO and setting corpid,groupid
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setGroupId(groupId);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getGroupDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO groupDetails;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            groupDetails = new KnJsonGroupDetailsResponse();
        } else {
            groupDetails = new KnGroupDetailsResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "Group Id passed is  - ", groupId);
            inputMap.put(GROUP_ID, groupId);

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            boolean isHierarchyIdPassed = false;
            knLogger.debug(methodName, "getGroupDetails: isHierarchyIdPassed initialized to - ", isHierarchyIdPassed);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        isHierarchyIdPassed = true;
                        knLogger.debug(methodName, "getGroupDetails: isHierarchyIdPassed set to - ", isHierarchyIdPassed);
                    }
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (isHierarchyIdPassed) {
                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for getGroupDetails - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupDetails, errorMapper);
                        return groupDetails;
                    }
                    String userId = authValidationResponse.getUserId();

                    knLogger.debug(methodName, "AuthZ Check: Validating READ permission for group - groupId: ", groupId);
                    String resourceId = "G_" + corpId + "." + groupId;
                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                            userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), resourceId,
                            KnAuthServiceConstants.Operation_Type.READ.value(), null);

                    if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                        knLogger.error(methodName, "AuthZ: User is not authorized to view group details - groupId: ", groupId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupDetails, errorMapper);
                        return groupDetails;
                    }
                    knLogger.debug(methodName, "AuthZ Check: User authorized to view group details");
                }

                knLogger.debug(methodName, "Before call to the delegator to getGroupdetails.");
                groupDetails = groupMgmtDelegator.getGroupDetails(txnInfo, authInfo, corpId, groupId, inContextIdInfo,
                        hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getGroupdetails.",
                        " Result Ontained i.e groupDetails - ", groupDetails);
                setServiceError(subErrorMapper, (KnStatusInfo) groupDetails);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getGroupdetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupDetails, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupDetails);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getGroupdetails :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) groupDetails, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getGroupdetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupDetails, errorMapper);

        } finally {
            if (((KnStatusInfo) groupDetails).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupDetails).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return groupDetails;
    }


    /**
     * This method is used to modify the group details.It adds,deletes subscribers or sublist.
     * Atleast any one of the data has to be passed in request(addedGroupMembers,removedMemberMdns,
     * addedSublistIds,removedSublistIds).
     *
     * @param txnInfo           -transaction info holding the application and transaction ID
     * @param authInfo          -Holding the auth info i.e client type and protocol version
     * @param corpId            -Corporate id for which the group List has to be fetched
     * @param groupId           -Id which is a primary key to the actual group under consideration
     * @param addedGroupMembers -List of Subscribers to be added to the group
     * @param removedMemberMdns -List of Subscribers to be removed from the group
     * @param addedSublistIds   -List od SUbList to be added to the group
     * @param removedSublistIds -List of SubList to be deleted from the group
     * @param modifiedMembers
     * @param grpShared
     * @param grpSharedCopList
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public KnJsonGroupInfoResponse modifyGroupDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String groupId,
                                           String newGroupName, KnContactList addedGroupMembers, KnStringArray removedMemberMdns,
                                           KnStringArray addedSublistIds, KnStringArray removedSublistIds, KnContactList modifiedMembers,
                                           String contactPairing, KnInContextIdInfo inContextIdInfo, String overrideDND,
                                           String avatar, String hangTimeOut, String emergOverrideDND, String emergHangTimeAddOn,
                                           String emergAutoFloorTimer, String OSMListId, String grpShared, List<KnJsonGrpSharedCorpInfo> grpSharedCopList,
                                           List<String> addedOwnerIdList, List<String> removedOwnerIdList, String isPreConfiguredGroup, String ugwInterop,
                                           String authorizedLargeTG, String videoPermission, KnConstants.INTERFACE_TYPE intfType, KnJsonModifyGroupDetailsRequest modifyGroupDetailsRequest) {
        final String methodName = "modifyGroupDetails(KnTransactionInfo, KnAuthInfo, String, String, KnContactList," +
                " KnStringArray, KnStringArray, KnStringArray, KnContactList)";
        knLogger.info(methodName, "Entry point");
        final String operation = "modifyGroupDetails";
        // Creating instance of req dto and setting corpId, groupName, groupType, avatar, overrideDND, osmListId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setGroupId(groupId);
        reqDTO.setNewGroupName(newGroupName);
        reqDTO.setAvatar(avatar);
        reqDTO.setOverrideDND(overrideDND);
        reqDTO.setOSMListId(OSMListId);
        reqDTO.setGrpShared(grpShared);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.modifyGroupDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        //KnStatusInfo statusInfo = new KnStatusInfo();
        KnJsonGroupInfoResponse statusInfo = new KnJsonGroupInfoResponse();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            if (txnInfo != null) {
                String versionId = txnInfo.getVersionId();
                inputMap.put(VERSION_ID, versionId);
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            ArrayList<String> callPermissionList = new ArrayList<>();
            //Duplicate of Sublist id passed to be removed
            knLogger.debug(methodName, "Duplicate check for the removedSublistIds - ", removedSublistIds);
            checkDuplicate(removedSublistIds, DUPLICATE_REMOVED_SUBLIST_IDS, failureList, subErrorMapper);
            //Duplicate of Sublist id passed to be added
            knLogger.debug(methodName, "Duplicate check for the addedSublistIds - ", addedSublistIds);
            checkDuplicate(addedSublistIds, DUPLICATE_ADDED_SUBLIST_IDS, failureList, subErrorMapper);
            Collection<String[]> strSublistList = new ArrayList<String[]>();
            if (!isObjectNull(addedSublistIds) && !isObjectNull(addedSublistIds.getValue())
                    && addedSublistIds.getValue().length > 0) {
                strSublistList.add(addedSublistIds.getValue());
            }
            if (!isObjectNull(removedSublistIds) && !isObjectNull(removedSublistIds.getValue())
                    && removedSublistIds.getValue().length > 0) {
                strSublistList.add(removedSublistIds.getValue());
            }
            knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between",
                    " any SublistId List passed.");
            checkDupilcateBetweenList(DUPLICATE_ACCROSS_SUBLIST, failureList, subErrorMapper, strSublistList);
            knLogger.debug(methodName, "After checkDupilcateBetweenList.");
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            if (!StringUtils.isEmpty(OSMListId)) {
                inputMap.put(OSMLISTID, OSMListId);
            }

            knLogger.debug(methodName, "Group Id passed is  - ", groupId);
            inputMap.put(GROUP_ID, groupId);
            knLogger.debug(methodName, "The ContactList Ids to be added - ", addedGroupMembers);

            String recordingFs = null;
            if (null != modifyGroupDetailsRequest && null != modifyGroupDetailsRequest.getRecordingFS() && !(modifyGroupDetailsRequest.getRecordingFS().isEmpty())) {
                recordingFs = modifyGroupDetailsRequest.getRecordingFS();
                inputMap.put(RECORDING_FS, recordingFs);
            }
            //Duplicate Members Check
            // (Duplicate Check) Contacts to be added to the group
            normalisedMdnListInContactListForValidation(MDN_LIST, addedGroupMembers, inputMap, normalizer, "MODIFYGROUP");

            //Variable to hold the broadcaster values in the request
            Collection<String> broadcasterColl = new ArrayList<String>();
            Collection<String> locWatcherColl = new ArrayList<String>();
            Collection<String> isOsmAuthorizedList = new ArrayList<String>();

            // Adding Added Group Members supervisors in map for validation
            if (!isObjectNull(addedGroupMembers) && !isObjectNull(addedGroupMembers.getContact())
                    && addedGroupMembers.getContact().length > 0) {
                KnContact[] addedGroupMembersContactArr = addedGroupMembers.getContact();
                Collection<String> addedMemSupColl = new ArrayList<String>();
                for (KnContact cont : addedGroupMembersContactArr) {
                    String supervisor = cont.getSupervisor();
                    String brdstr = cont.getBroadcaster();
                    String locWatcher = cont.getLocWatcher();
                    if (!isObjectNull(brdstr)) {
                        broadcasterColl.add(brdstr);
                    }
                    if (!isObjectNull(locWatcher)) {
                        locWatcherColl.add(locWatcher);
                    }
                    if (!isObjectNull(cont.getIsOsmAuthorized())) {
                        isOsmAuthorizedList.add(cont.getIsOsmAuthorized());
                    }

                    if (!isObjectNull(supervisor)) {
                        if ((!supervisor.equalsIgnoreCase(DISPATCHER.value())) &&
                                (!supervisor.equalsIgnoreCase(INTEROP.value()))) {
                            addedMemSupColl.add(supervisor);
                        }
                    }
                    if (!isObjectNull(cont.getCallPermission()))
                        callPermissionList.add(cont.getCallPermission());
                }
                String[] addedGroupMembersSupervisorStrArr = new String[addedMemSupColl.size()];
                int supervisiorIndex = 0;
                for (String supStr : addedMemSupColl) {
                    addedGroupMembersSupervisorStrArr[supervisiorIndex++] = supStr;
                }
                knLogger.debug(methodName, "Calling setSupervisorValuesForValidation,  addedGroupMembersSupervisorStrArr.length - "
                        , addedGroupMembersSupervisorStrArr.length);
                setSupervisorValuesForValidation(ADDED_MEMBER_SUPERVISOR_LIST, addedGroupMembersSupervisorStrArr, inputMap);

                String[] addedGroupMembersLocWatcherStrArr = new String[locWatcherColl.size()];
                int locWatcherIndex = 0;
                for (String locStr : locWatcherColl) {
                    addedGroupMembersLocWatcherStrArr[locWatcherIndex++] = locStr;
                }
                knLogger.debug(methodName, "Calling setLocWatcherValuesForValidation,  addedGroupMembersLocWatcherStrArr.length - "
                        , addedGroupMembersLocWatcherStrArr.length);
                setLocWatcherValuesForValidation(ADDED_MEMBER_LOCWATCHER_LIST, addedGroupMembersLocWatcherStrArr, inputMap);

                knLogger.debug(methodName, "Calling setCallPermissionValuesForValidation,  callPermissionList.size - ", callPermissionList.size());
                setCallPermissionValuesForValidation(CALL_PERMISSION_LIST, callPermissionList, inputMap);
            }

            if ((((isObjectNull(addedGroupMembers) || (isObjectNull(addedGroupMembers.getContact()) || addedGroupMembers.getContact().length <= 0))
                    || (isObjectNull(inputMap.get(MDN_LIST)) || ((List<Map<String, String>>) inputMap.get(MDN_LIST)).size() <= 0))
                    && (isObjectNull(removedMemberMdns) || (isObjectNull(removedMemberMdns.getValue()) || removedMemberMdns.getValue().length <= 0))
                    && (isObjectNull(addedSublistIds) || (isObjectNull(addedSublistIds.getValue()) || addedSublistIds.getValue().length <= 0))
                    && (isObjectNull(removedSublistIds) || (isObjectNull(removedSublistIds.getValue()) || removedSublistIds.getValue().length <= 0)))
                    && (KnCorpServiceCommonUtil.isNullOrEmpty(newGroupName))
                    && (isObjectNull(modifiedMembers) || isObjectNull(modifiedMembers.getContact()) || (modifiedMembers.getContact().length <= 0))
                    && (KnCorpServiceCommonUtil.isNullOrEmpty(overrideDND))
                    && (avatar == null) && (hangTimeOut == null) && (emergOverrideDND == null)
                    && (emergHangTimeAddOn == null) && (emergAutoFloorTimer == null) && (StringUtils.isEmpty(OSMListId))
                    && (KnCorpServiceCommonUtil.isNullOrEmpty(grpShared))
                    && (recordingFs == null)) {

                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(ADDED_GROUP_MEMBERS);
                inputParameters.add(REMOVED_MEMBER_MDNS);
                inputParameters.add(ADDED_SUBLIST_IDS);
                inputParameters.add(REMOVED_SUBLIST_IDS);
                inputParameters.add(NEW_GROUP_NAME);
                inputParameters.add(NEW_GROUP_TYPE);
                inputParameters.add(MODIFIED_MEMBERS);
                inputParameters.add(OVERRIDEDND);
                inputParameters.add(AVATAR);
                inputParameters.add(HANG_TIME_OUT);
                inputParameters.add(EMERGENCY_OVERRIDE_DND);
                inputParameters.add(EMERGENCY_HANG_TIME_ADDON);
                inputParameters.add(EMERGENCY_AUTO_FLOOR_TIMER);
                inputParameters.add(OSMLISTID);
                inputParameters.add(GROUP_SHARED);
                inputParameters.add(RECORDING_FS);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }

            if (newGroupName != null) {
                newGroupName = newGroupName.trim();
                knLogger.debug(methodName, "newGroupName passed is  - ", newGroupName);
                inputMap.put(NEW_GROUP_NAME, newGroupName);
            }

            if (!isObjectNull(avatar)) {
                inputMap.put(AVATAR, avatar);
            } else {
                avatar = AVATAR_DEFAULT_VALUE;
            }

            if(!isObjectNull(grpShared)){
                inputMap.put(GROUP_SHARED, grpShared);
            }

            if(!isObjectNull(grpSharedCopList)){
                Set<String> extCorpIdSet = new HashSet<>();
                Set<String> intCorpIdSet = new HashSet<>();
                for(KnJsonGrpSharedCorpInfo sharedCorpInfo :grpSharedCopList){
                    if(!isObjectNull(sharedCorpInfo.getExtCorpID()))
                        extCorpIdSet.add(sharedCorpInfo.getExtCorpID().trim());

                    if(!isObjectNull(sharedCorpInfo.getIntCorpID()))
                        intCorpIdSet.add(sharedCorpInfo.getIntCorpID());
                }

                if (!isObjectNull(extCorpIdSet)) {
                    String[] sharedExtCorpIdArray = extCorpIdSet.toArray(new String[extCorpIdSet.size()]);
                    getIdsForValidation(EXTCORPID_LIST, EXT_CORPID, sharedExtCorpIdArray, inputMap);

                }

                if (!isObjectNull(intCorpIdSet)) {
                    String[] sharedIntCorpIdArray = intCorpIdSet.toArray(new String[intCorpIdSet.size()]);
                    getIdsForValidation(CORPID_LIST, CORPID, sharedIntCorpIdArray, inputMap);

                }

                //TODO:validate grp properties

            }


            //Check for duplicates values passed in the request.
            knLogger.debug(methodName, "Duplicate check for the addedGroupMembers - ", addedGroupMembers);
            //Duplicate of mdn passed to be added
            String[] contacts = convertContactListToStringToArray(addedGroupMembers);
            checkDuplicate(contacts, DUPLICATE_MDN_MEMBERS, failureList, subErrorMapper);
            knLogger.debug(methodName, "The modification of the group contact list contains the removal contact details - "
                    , removedMemberMdns);
            Collection<String[]> strMdnList = new ArrayList<String[]>();
            if (!isObjectNull(contacts) && contacts.length > 0) {
                strMdnList.add(contacts);
            }
            if (!isObjectNull(removedMemberMdns) && !isObjectNull(removedMemberMdns.getValue())
                    && removedMemberMdns.getValue().length > 0) {
                normalisedMdnListForValidation(REMOVED_MEMBERS, removedMemberMdns.getValue(), inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", inputMap);
                //Duplicate of mdn passed to be removed
                knLogger.debug(methodName, "Duplicate check for the removedMdnList - ", removedMemberMdns.getValue());
                checkDuplicate(removedMemberMdns.getValue(), DULPICATE_REMOVED_MEMBERS, failureList, subErrorMapper);
                strMdnList.add(removedMemberMdns.getValue());
            }
            knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between any Mdn List passed.");
            checkDupilcateBetweenList(DUPLICATES_ACCROSS_MDNS, failureList, subErrorMapper, strMdnList);
            knLogger.debug(methodName, "After checkDupilcateBetweenList.");
            knLogger.debug(methodName, "The modification of groups contact list contains the new  sublists Ids - "
                    + addedSublistIds);
            if (!isObjectNull(addedSublistIds) && !isObjectNull(addedSublistIds.getValue())
                    && addedSublistIds.getValue().length > 0) {
                getIdsForValidation(ADDED_SUBLISTS, addedSublistIds.getValue(), inputMap);
            }
            knLogger.debug(methodName, "The modification of groups contact list contains the remove  sublists Ids - "
                    , removedSublistIds);
            if (!isObjectNull(removedSublistIds) && !isObjectNull(removedSublistIds.getValue())
                    && removedSublistIds.getValue().length > 0) {
                getIdsForValidation(REMOVED_SUBLISTS, removedSublistIds.getValue(), inputMap);
            }

            //normalizing and validatin MDNs in modifiedMembers
            if (!isObjectNull(modifiedMembers) && !isObjectNull(modifiedMembers.getContact())
                    && modifiedMembers.getContact().length > 0) {
                KnContact[] contactArr = modifiedMembers.getContact();
                String[] contactStrArr = new String[contactArr.length];
                Collection<String> supervisorColl = new ArrayList<String>();
                Collection<String> modifedMemberLocWatcherColl = new ArrayList<String>();
                int index = 0;
                for (KnContact cont : contactArr) {
                    contactStrArr[index++] = cont.getMdn();
                    String supervisor = cont.getSupervisor();
                    String brdstr = cont.getBroadcaster();
                    String locWatcher = cont.getLocWatcher();
                    if (!isObjectNull(cont.getIsOsmAuthorized())) {
                        isOsmAuthorizedList.add(cont.getIsOsmAuthorized());
                    }

                    if (!isObjectNull(brdstr)) {
                        broadcasterColl.add(brdstr);
                    }
                    knLogger.debug(methodName, "supervisor1 - ", supervisor);
                    if (!isObjectNull(supervisor)) {
                        if ((!supervisor.equalsIgnoreCase(DISPATCHER.value())) &&
                                (!supervisor.equalsIgnoreCase(INTEROP.value()))) {
                            supervisorColl.add(supervisor);
                        }
                    }
                    if (!isObjectNull(locWatcher)) {
                        modifedMemberLocWatcherColl.add(locWatcher);
                    }
                    if (!isObjectNull(cont.getCallPermission()))
                        callPermissionList.add(cont.getCallPermission());
                }
                String[] supervisorStrArr = new String[supervisorColl.size()];
                int supIndex = 0;
                for (String supStr : supervisorColl) {
                    knLogger.debug(methodName, "supStr - ", supStr);
                    supervisorStrArr[supIndex++] = supStr;
                }

                String[] locWatcherStrArr = new String[modifedMemberLocWatcherColl.size()];
                int locIndex = 0;
                for (String locStr : modifedMemberLocWatcherColl) {
                    knLogger.debug(methodName, "locStr - ", locStr);
                    locWatcherStrArr[locIndex++] = locStr;
                }
                knLogger.debug(methodName, "Normalizing and validatin MDNs in modifiedMembers");
                normalisedMdnListInContactListForValidation(MODIFIED_MEMBERS, modifiedMembers, inputMap, normalizer, "MODIFYGROUP");
                knLogger.debug(methodName, "Duplicate check for the modifyMembers,  contactStr.length - ", contactStrArr.length);
                checkDuplicate(contactStrArr, DUPLICATE_MODIFIED_MEMBERS, failureList, subErrorMapper);
                knLogger.debug(methodName, "Calling setSupervisorValuesForValidation,  supervisorStrArr.length - ", supervisorStrArr.length);
                setSupervisorValuesForValidation(SUPERVISOR_LIST, supervisorStrArr, inputMap);
                knLogger.debug(methodName, "Calling setLocWatcherValuesForValidation,  locWatcherStrArr.length - ", locWatcherStrArr.length);
                setLocWatcherValuesForValidation(LOCWATCHER_LIST, locWatcherStrArr, inputMap);
                knLogger.debug(methodName, "Calling setCallPermissionValuesForValidation,  callPermissionList.size - ", callPermissionList.size());
                setCallPermissionValuesForValidation(CALL_PERMISSION_LIST, callPermissionList, inputMap);
                if (!isOsmAuthorizedList.isEmpty()) {
                    setIsOsmAuthorizeValuesForValidation(KnCorpServiceConstants.OSM_AUTHORIZE_LIST, isOsmAuthorizedList, inputMap);
                }

            }
            //Validating fro the Broadcaster values
            String[] broadcasterArr = broadcasterColl.toArray(new String[broadcasterColl.size()]);
            setBroadcasterValuesForValidation(BROADCASTER_LIST, broadcasterArr, inputMap);

            if (!isObjectNull(contactPairing) && !contactPairing.isEmpty()) {
                knLogger.debug(methodName, "contactPairing passed is  - ", contactPairing);
                inputMap.put(CONTACT_PAIRING, contactPairing);
            }
            if (!isObjectNull(overrideDND)) {
                knLogger.debug(methodName, "overrideDND passed is  - ", overrideDND);
                inputMap.put(OVERRIDEDND, overrideDND);
            }

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            boolean isHierarchyIdPassed = false;
            knLogger.debug(methodName, "modifyGroupDetails: isHierarchyIdPassed initialized to - ", isHierarchyIdPassed);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        isHierarchyIdPassed = true;
                        knLogger.debug(methodName, "modifyGroupDetails: isHierarchyIdPassed set to - ", isHierarchyIdPassed);
                    }
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }

                if (!isObjectNull(addedOwnerIdList)) {
                    String addedOwnerIds[] = addedOwnerIdList.toArray(new String[addedOwnerIdList.size()]);
                    setOwnerFanIdsIntoMapForValidation(ID_LIST_LIST, addedOwnerIds, inputMap, inContextIdInfo.getIdType());
                }

                if (!isObjectNull(removedOwnerIdList)) {
                    String removedOwnerIds[] = removedOwnerIdList.toArray(new String[removedOwnerIdList.size()]);
                    setOwnerFanIdsIntoMapForValidation(ID_LIST_LIST, removedOwnerIds, inputMap, inContextIdInfo.getIdType());
                }
            }
            if (!isObjectNull(hangTimeOut) && !isEmpty(hangTimeOut)) {
                inputMap.put(HANG_TIME_OUT, hangTimeOut);
            }
            if (!isObjectNull(emergOverrideDND) && !isEmpty(emergOverrideDND)) {
                inputMap.put(EMERGENCY_OVERRIDE_DND, emergOverrideDND);
            }
            if (!isObjectNull(emergHangTimeAddOn) && !isEmpty(emergHangTimeAddOn)) {
                inputMap.put(EMERGENCY_HANG_TIME_ADDON, emergHangTimeAddOn);
            }
            if (!isObjectNull(emergAutoFloorTimer) && !isEmpty(emergAutoFloorTimer)) {
                inputMap.put(EMERGENCY_AUTO_FLOOR_TIMER, emergAutoFloorTimer);
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    String resourceId = "G_" + corpId + "." + groupId;
                    String userId;
                    if (isHierarchyIdPassed) {
                        HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                        KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                        if (!authValidationResponse.isSuccess()) {
                            knLogger.error("Authentication failed for modifyGroupDetails - CorpId: " + corpId);
                            setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) statusInfo, errorMapper);
                            return statusInfo;
                        }
                        userId = authValidationResponse.getUserId();
                        knLogger.debug(methodName, "AuthZ Check: Validating MODIFY permission for group - groupId: ", groupId);

                        KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                                userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), resourceId,
                                KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                        if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                            knLogger.error(methodName, "AuthZ: User is not authorized to modify group details - groupId: ", groupId);
                            setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) statusInfo, errorMapper);
                            return statusInfo;
                        }
                    } else {
                        knLogger.debug(methodName, "AuthZ Check: User authorized to create group");
                    }
                    knLogger.debug(methodName, "AuthZ Check: User authorized to modify group details");
                    knLogger.debug(methodName, "Before call to the delegator to modifyGroupDetails.");

                    // P7-1: AuthZ check for group sharing operations
                    List<KnJsonSharedHierarchyInfo> sharedHierarchyList = new ArrayList<>();
                    knLogger.debug(methodName, "isHierarchyIdPassed - ", isHierarchyIdPassed);
                    if(isHierarchyIdPassed) {
                        grpSharedCopList = null;
                        sharedHierarchyList = modifyGroupDetailsRequest != null ? modifyGroupDetailsRequest.getSharedHierarchyList() : null;
                    }
                    List<KnJsonGrpSharedCorpInfo> addedGroupShareList = modifyGroupDetailsRequest != null ? modifyGroupDetailsRequest.getAddedGroupShareList() : null;
                    List<KnJsonGrpSharedCorpInfo> removedGroupShareList = modifyGroupDetailsRequest != null ? modifyGroupDetailsRequest.getRemovedGroupShareList() : null;

                    knLogger.debug(methodName, "addedGroupMembers :: -- ", addedGroupMembers);
                    knLogger.debug(methodName, "addedSublistIds :: -- ", addedSublistIds);
                    knLogger.debug(methodName, "modifiedMembers :: -- ", modifiedMembers);

                    statusInfo = groupMgmtDelegator.modifyGroupDetails(txnInfo, authInfo, corpId, groupId, newGroupName,
                            addedGroupMembers, removedMemberMdns, addedSublistIds, removedSublistIds, modifiedMembers,
                            contactPairing, inContextIdInfo, overrideDND, avatar, hangTimeOut, emergOverrideDND,
                            emergHangTimeAddOn, emergAutoFloorTimer, OSMListId,grpShared,grpSharedCopList,
                            addedOwnerIdList,removedOwnerIdList, hierarchyInterfaceType, isPreConfiguredGroup, ugwInterop,
                            recordingFs, authorizedLargeTG, videoPermission, sharedHierarchyList, addedGroupShareList, removedGroupShareList);
                    knLogger.debug(methodName, "After call to the delegator to modifyGroupDetails.",
                            " Result Ontained i.e statusInfo - ", statusInfo);
                    if (KnCorpServiceConstants.SUCCESS.equals(statusInfo.getCode())) {
                        if (isHierarchyIdPassed) {
                            try {
                                List<KnParent> addedParents = new ArrayList<>();
                                if (addedGroupShareList != null) {
                                    for (KnJsonGrpSharedCorpInfo sharedCorpInfo : addedGroupShareList) {
                                        if (sharedCorpInfo.getHierarchyList() != null) {
                                            for (KnJsonGrpHierarchyInfo hierInfo : sharedCorpInfo.getHierarchyList()) {
                                                if (hierInfo.getSharedHierarchyId() != null && !hierInfo.getSharedHierarchyId().isEmpty()) {
                                                    KnParent parent = new KnParent();
                                                    parent.setParentEntityType(KnAuthServiceConstants.Entity_Type.ORGANIZATION.value());
                                                    parent.setParentEntityId(hierInfo.getSharedHierarchyId());
                                                    addedParents.add(parent);
                                                    knLogger.debug(methodName, "AuthZ: Adding hierarchy parent: ", hierInfo.getSharedHierarchyId());
                                                }
                                            }
                                        }
                                    }
                                }
                                List<KnParent> removedParents = new ArrayList<>();
                                if (removedGroupShareList != null) {
                                    for (KnJsonGrpSharedCorpInfo sharedCorpInfo : removedGroupShareList) {
                                        if (sharedCorpInfo.getHierarchyList() != null) {
                                            for (KnJsonGrpHierarchyInfo hierInfo : sharedCorpInfo.getHierarchyList()) {
                                                if (hierInfo.getSharedHierarchyId() != null && !hierInfo.getSharedHierarchyId().isEmpty()) {
                                                    KnParent parent = new KnParent();
                                                    parent.setParentEntityType(KnAuthServiceConstants.Entity_Type.ORGANIZATION.value());
                                                    parent.setParentEntityId(hierInfo.getSharedHierarchyId());
                                                    removedParents.add(parent);
                                                    knLogger.debug(methodName, "AuthZ: Removing hierarchy parent: ", hierInfo.getSharedHierarchyId());
                                                }
                                            }
                                        }
                                    }
                                }
                                if (!addedParents.isEmpty() || !removedParents.isEmpty()) {
                                    KnEntityAccessInfo entityAccessInfo = new KnEntityAccessInfo();
                                    KnEntity entity = new KnEntity();
                                    entity.setId(resourceId);
                                    entity.setEType(KnAuthServiceConstants.Entity_Type.TALKGROUP.value());
                                    entityAccessInfo.setEntity(entity);
                                    if (!addedParents.isEmpty()) entityAccessInfo.setAddedParentList(addedParents);
                                    if (!removedParents.isEmpty())
                                        entityAccessInfo.setRemovedParentList(removedParents);
                                    KnAuthSdkReq setEntityListReq = new KnAuthSdkReq();
                                    setEntityListReq.setCorpId(corpId);
                                    setEntityListReq.setEntityAccessInfoList(Collections.singletonList(entityAccessInfo));
                                    authZClientUtil.setEntityList(setEntityListReq, txnInfo);
                                    knLogger.debug(methodName, "AuthZ: Successfully updated hierarchy parents for group: ", groupId);
                                }
                            } catch (Exception e) {
                                knLogger.error(methodName, "AuthZ: Failed to update group hierarchy parents (non-blocking): ", e);
                            }
                        }
                    }
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifyGroupDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyGroupDetails :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyGroupDetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);

        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    /**
     * This method is used to delete a group from the corporate
     *
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id for which the group List has to be fetched
     * @param groupId  -Id which is a primary key to the actual group under consideration
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public KnStatusInfo deleteGroup(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String groupId,
                                    String contactPairing, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "deleteGroup(KnTransactionInfo, KnAuthInfo, String, String, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "deleteGroup";
        //creating instance od reqDTO and setting corpid,groupid
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setGroupId(groupId);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.deleteGroup.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            if (txnInfo != null) {
                String versionId = txnInfo.getVersionId();
                inputMap.put(VERSION_ID, versionId);
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "Group Id passed is  - ", groupId);
            inputMap.put(GROUP_ID, groupId);
            if (!isObjectNull(contactPairing)) {
                inputMap.put(CONTACT_PAIRING, contactPairing);
            }
            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            boolean isHierarchyIdPassed = false;
            knLogger.debug(methodName, "deleteGroup: isHierarchyIdPassed initialized to - ", isHierarchyIdPassed);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        isHierarchyIdPassed = true;
                        knLogger.debug(methodName, "deleteGroup: isHierarchyIdPassed set to - ", isHierarchyIdPassed);
                    }
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);

                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = null;
                if (isHierarchyIdPassed) {
                    headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for deleteGroup - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                        return statusInfo;
                    }
                    String userId = authValidationResponse.getUserId();
                    knLogger.debug(methodName," user id fetched from header for authZ - ", userId);

                    knLogger.debug(methodName, "AuthZ Check: Validating DELETE permission for group - groupId: ", groupId);
                    String formattedResourceId = "G_" + corpId + "." + groupId;
                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                            userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), formattedResourceId,
                            KnAuthServiceConstants.Operation_Type.DELETE.value(), null);
                    if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                        knLogger.error(methodName, "AuthZ: User is not authorized to delete group - groupId: ", groupId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                        return statusInfo;
                    }
                    knLogger.debug(methodName, "AuthZ Check: User authorized to delete group");
                }

                knLogger.debug(methodName, "Before call to the delegator to deleteGroup.");
                statusInfo = groupMgmtDelegator.deleteGroup(txnInfo, authInfo, corpId, groupId, contactPairing, inContextIdInfo, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator to deleteGroup.",
                        " Result Ontained i.e statusInfo - ", statusInfo);

                if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) statusInfo).getCode())) {
                    if (isHierarchyIdPassed) {
                        try {
                            knLogger.debug(methodName, "AuthZ: Deleting group entity from AuthZ - groupId: ", groupId);
                            String formattedResourceId = "G_" + corpId + "." + groupId;
                            List<KnResouceInfo> knResouceInfoList = new ArrayList<>();
                            KnResouceInfo resouceInfo = new KnResouceInfo();
                            resouceInfo.setResourceType(KnAuthServiceConstants.Entity_Type.TALKGROUP.value());
                            resouceInfo.setResourceId(formattedResourceId);
                            knResouceInfoList.add(resouceInfo);
                            KnAuthSdkReq authSdkReq = new KnAuthSdkReq();
                            authSdkReq.setCorpId(corpId);
                            authSdkReq.setResouceList(knResouceInfoList);
                            authZClientUtil.deleteEntityList(authSdkReq, txnInfo, headers);
                            knLogger.debug(methodName, "AuthZ: Successfully deleted group entity from AuthZ - groupId: ", groupId);
                        } catch (Exception e) {
                            knLogger.error(methodName, "AuthZ: Failed to delete group entity from AuthZ (non-blocking) - groupId: ", groupId, " - ", e);
                        }
                    }
                }

                setServiceError(subErrorMapper, statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in deleteGroup :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in deleteGroup :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while deleteGroup - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);

        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    public ICorpResponseDTO getSubscSpecificGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                         String corpId, String subscriberMdn, String groupId,
                                                         KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getSubscSpecificGroupDetails(KnTransactionInfo, KnAuthInfo, String, String,String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubscSpecificGroupDetails";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setGroupId(groupId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getSubscSpecificGroupDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        ICorpResponseDTO groupDetails;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            groupDetails = new KnJsonGroupDetailsResponse();
        } else {
            groupDetails = new KnGroupDetailsResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Group Id passed is  - ", groupId);
            inputMap.put(GROUP_ID, groupId);
            //setting custom parameters for validation if it is not null
            String masterListVersionId = transactionInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for getSubscSpecificGroupDetails - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupDetails, errorMapper);
                    return groupDetails;
                }
                String userId = authValidationResponse.getUserId();

                knLogger.debug(methodName, "AuthZ Check: Validating READ permission for specific group details - groupId: ", groupId, ", subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                String groupResourceId = "G_" + corpId + "." + groupId;
                List<KnResouceInfo> resourceList = new ArrayList<>();
                resourceList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                        READ.value(),groupResourceId,null));
                resourceList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.PTT_SUBSCRIBER.value(),
                        READ.value(),subscriberMdn,null));
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId,corpId,resourceList);
                if (!authZClientUtil.checkBulkPermission(checkPermissionReq, transactionInfo, headers)) {
                    knLogger.error(methodName, "AuthZ: User is not authorized to view specific group details - groupId: ", groupId, ", subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupDetails, errorMapper);
                    return groupDetails;
                }
                knLogger.debug(methodName, "AuthZ Check: User authorized to view specific group details");

                knLogger.debug(methodName, "Before call to the delegator to getSubscSpecificGroupDetails.");
                groupDetails = groupMgmtDelegator.getSubscSpecificGroupDetails(transactionInfo, authInfo, corpId,
                        subscriberMdn, groupId, inContextIdInfo, hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getSubscSpecificGroupDetails.",
                        " Result Obtained i.e groupDetails - ", groupDetails);
                setServiceError(subErrorMapper, (KnStatusInfo) groupDetails);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscSpecificGroupDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupDetails, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupDetails);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscSpecificGroupDetails :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) groupDetails, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubscSpecificGroupDetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupDetails, errorMapper);
        } finally {
            if (((KnStatusInfo) groupDetails).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupDetails).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return groupDetails;
    }


    public ICorpResponseDTO getSubsGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                String corpId, String subscriberMdn, String groupId, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getSubsGroupDetails(KnTransactionInfo, KnAuthInfo, String, String,String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubsGroupDetails";
        //creating instance of reqDTO and setting corpid,groupid,subscriberMD
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setGroupId(groupId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getSubsGroupDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO groupDetails;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            groupDetails = new KnJsonGroupDetailsResponse();
        } else {
            groupDetails = new KnGroupDetailsResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Group Id passed is  - ", groupId);
            inputMap.put(GROUP_ID, groupId);
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for getSubsGroupDetails - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupDetails, errorMapper);
                    return groupDetails;
                }
                String userId = authValidationResponse.getUserId();

                knLogger.debug(methodName, "AuthZ Check: Validating READ permission for subscriber group details - groupId: ", groupId, ", subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                String groupResourceId = "G_" + corpId + "." + groupId;
                List<KnResouceInfo> resourceList = new ArrayList<>();
                resourceList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                        READ.value(),groupResourceId,null));
                resourceList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.PTT_SUBSCRIBER.value(),
                        READ.value(),subscriberMdn,null));
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId,corpId,resourceList);
                if (!authZClientUtil.checkBulkPermission(checkPermissionReq, transactionInfo, headers)) {
                    knLogger.error(methodName, "AuthZ: User is not authorized to view subscriber group details - groupId: ", groupId, ", subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupDetails, errorMapper);
                    return groupDetails;
                }
                knLogger.debug(methodName, "AuthZ Check: User authorized to view subscriber group details");

                knLogger.debug(methodName, "Before call to the delegator to getSubsGroupDetails.");
                groupDetails = groupMgmtDelegator.getSubsGroupDetails(transactionInfo, authInfo, corpId,
                        subscriberMdn, groupId, hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getSubsGroupDetails.",
                        " Result Obtained i.e groupDetails - ", groupDetails);
                setServiceError(subErrorMapper, (KnStatusInfo) groupDetails);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubsGroupDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupDetails, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupDetails);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubsGroupDetails :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) groupDetails, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubscSpecificGroupDetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupDetails, errorMapper);
        } finally {
            if (((KnStatusInfo) groupDetails).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupDetails).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return groupDetails;
    }


    public ICorpResponseDTO getSubsGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                             String corpId, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getSubsGroupList(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubsGroupList";
        //creating instance of reqDTO and setting corpid,subscriberMDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getSubsGroupList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO groupListResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            groupListResponse = new KnJsonGroupListResponse();
        } else {
            groupListResponse = new KnGroupListResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!KnCorpServiceCommonUtil.isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for getSubsGroupList - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupListResponse, errorMapper);
                    return groupListResponse;
                }
                String userId = authValidationResponse.getUserId();

                knLogger.debug(methodName, "AuthZ Check: Validating READ permission for subscriber group list - subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), subscriberMdn,
                        READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "AuthZ: User is not authorized to view subscriber group list - subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupListResponse, errorMapper);
                    return groupListResponse;
                }
                knLogger.debug(methodName, "AuthZ Check: User authorized to view subscriber group list");
                knLogger.debug(methodName, "Before call to the delegator to getSubsGroupList.");
                groupListResponse = groupMgmtDelegator.getSubsGroupList(txnInfo, authInfo, corpId, subscriberMdn,
                        hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getSubsGroupList.",
                        " Result Ontained i.e groupListResponse - ", groupListResponse);
                setServiceError(subErrorMapper, (KnStatusInfo) groupListResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubsGroupList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupListResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupListResponse);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubsGroupList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) groupListResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubscriberGroupList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupListResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) groupListResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupListResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Data Validation Performed.");
        }
        return groupListResponse;
    }


    public void initialise() {
    }

    public KnStatusInfo modifySubscriberScanList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                 String corpId, KnInContextIdInfo inContextIdInfo, String mdn, KnCampGroupList addedScanGroupList,
                                                 KnCampGroupList modifiedScanGroupList, KnStringArray removedScanGroupList,
                                                 String mode, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "modifySubscriberScanList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo,String, KnCampGroupList, KnCampGroupList, String mode)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(mdn), "mode", mode);
        final String operation = "modifySubscriberScanList";
        //creating instance of reqDTO and setiing corpid,mdn,mode
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(mdn);
        reqDTO.setMode(mode);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.modifySubscriberScanList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = null;

        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            boolean isEmptyAddedList = false;
            boolean isEmptyModifiedList = false;
            boolean isEmptyRemovedList = false;
            boolean isEmptyMode = false;
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }

            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
            }

            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);

            inputMap.put(SUBSCRIBER_MDN, mdn);
            inputMap.put(CORPID, corpId);

            List<String> grpIdArrayList = new ArrayList<String>();
            List<String> priorityArrayList = new ArrayList<String>();
            List<String> channelArrayList = new ArrayList<String>();

            if (!isObjectNull(addedScanGroupList)) {
                KnCampGroup[] campGroups = addedScanGroupList.getCampGroup();
                if (!isObjectNull(campGroups) && campGroups.length > 0) {
                    String[] grpID = new String[campGroups.length];
                    for (int i = 0; i < campGroups.length; i++) {
                        KnCampGroup campGroup = campGroups[i];
                        grpID[i] = campGroup.getGroupId();
                        grpIdArrayList.add(campGroup.getGroupId());
                        if (campGroup.getPriority() != null && !String.valueOf(NO_PRIORITY).equals(campGroup.getPriority())) {
                            priorityArrayList.add(campGroup.getPriority());
                        }
                        if (campGroup.getChannel() != null) {
                            channelArrayList.add(campGroup.getChannel());
                        }
                    }

                    getIdsForValidation(ADDED_GROUP_ID, GROUP_ID, grpID, inputMap);
                    getIdsForValidation(ADDED_PRIORITY, PRIORITY, priorityArrayList.toArray(new String[priorityArrayList.size()]), inputMap);
                    getIdsForValidation(ADDED_CHANNEL, CHANNEL, channelArrayList.toArray(new String[channelArrayList.size()]), inputMap);

                } else {
                    isEmptyAddedList = true;
                }
            } else {
                isEmptyAddedList = true;
            }

            if (!isObjectNull(modifiedScanGroupList)) {
                KnCampGroup[] campGroups = modifiedScanGroupList.getCampGroup();
                if (!isObjectNull(campGroups) && campGroups.length > 0) {
                    String[] grpID = new String[campGroups.length];
                    int i = 0;
                    for (KnCampGroup campGroup : campGroups) {
                        grpID[i] = campGroup.getGroupId();
                        grpIdArrayList.add(campGroup.getGroupId());
                        if (campGroup.getGroupId() != null && !String.valueOf(NO_PRIORITY).equals(campGroup.getGroupId())) {
                            priorityArrayList.add(campGroup.getGroupId());
                        }
                        if (campGroup.getChannel() != null) {
                            channelArrayList.add(campGroup.getChannel());
                        }
                        i++;
                    }
                    getIdsForValidation(MODIFIED_GROUP_ID, GROUP_ID, grpID, inputMap);
                    getIdsForValidation(MODIFIED_PRIORITY, PRIORITY, priorityArrayList.toArray(new String[priorityArrayList.size()]), inputMap);
                    getIdsForValidation(MODIFIED_CHANNEL, CHANNEL, channelArrayList.toArray(new String[channelArrayList.size()]), inputMap);

                } else {
                    isEmptyModifiedList = true;
                }
            } else {
                isEmptyModifiedList = true;
            }

            if (!isObjectNull(removedScanGroupList)) {
                if (!isObjectNull(removedScanGroupList.getValue())) {
                    getIdsForValidation(REMOVED_GROUP_ID, GROUP_ID, removedScanGroupList.getValue(), inputMap);
                    String[] removedGrpId = removedScanGroupList.getValue();
                    grpIdArrayList.addAll(Arrays.asList(removedGrpId));
                    if (removedGrpId.length == 0) {
                        isEmptyRemovedList = true;
                    }
                }
            } else {
                isEmptyRemovedList = true;
            }


            if (mode != null) {
                inputMap.put(MODE, mode);
            } else {
                isEmptyMode = true;
            }

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();

            String[] grpArray = grpIdArrayList.toArray(new String[grpIdArrayList.size()]);

            checkDuplicate(grpArray, DUPLICATE_ACCROSS_GROUPID, failureList, subErrorMapper);

            String[] priorityArray = priorityArrayList.toArray(new String[priorityArrayList.size()]);

            checkDuplicate(priorityArray, DUPLICATE_ACCROSS_PRIORITY, failureList, subErrorMapper);

            String[] channelArray = channelArrayList.toArray(new String[channelArrayList.size()]);

            checkDuplicate(channelArray, DUPLICATE_ACCROSS_CHANNEL, failureList, subErrorMapper);

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            if (isEmptyAddedList && isEmptyModifiedList && isEmptyRemovedList && isEmptyMode) {
                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                if (isEmptyAddedList) {
                    inputParameters.add(ADDED_SCAN_GROUP_LIST);
                }
                if (isEmptyModifiedList) {
                    inputParameters.add(MODIFIED_SCAN_GROUP_LIST);
                }
                if (isEmptyRemovedList) {
                    inputParameters.add(REMOVED_GROUPIDS);
                }
                if (isEmptyMode) {
                    inputParameters.add(MODE);
                }
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }


            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {

                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                mdn = normalizer.normalizeMdn(mdn);

                knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(mdn));

                if (failureList == null || failureList.isEmpty()) {

//                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
//                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
//                    if (!authValidationResponse.isSuccess()) {
//                        knLogger.error("Authentication failed for modifySubscriberScanList - CorpId: " + corpId);
//                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
//                        return statusInfo;
//                    }
//                    String userId = authValidationResponse.getUserId();
//                    knLogger.debug(methodName, "AuthZ Check: Validating MODIFY permission for scan list - subscriber: ", KnGDPRTemplate.mdn(mdn));
//                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
//                            userId, corpId, KnAuthServiceConstants.Entity_Type.SCANLIST.value(), mdn,
//                            KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
//                    if (!authZClientUtil.checkPermission(checkPermissionReq, transactionInfo, headers)) {
//                        knLogger.error(methodName, "AuthZ: User is not authorized to modify scan list - subscriber: ", KnGDPRTemplate.mdn(mdn));
//                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
//                        return statusInfo;
//                    }
//                    knLogger.debug(methodName, "AuthZ Check: User authorized to modify scan list");

                    knLogger.debug(methodName, "Before call to the delegator to modifySubscFeature.");
                    Integer modeInt = null;
                    if (mode != null) {
                        modeInt = Integer.parseInt(mode);
                    }
                    statusInfo = groupMgmtDelegator.modifySubscriberScanList(transactionInfo, authInfo, inContextIdInfo, corpId, mdn,
                            addedScanGroupList, modifiedScanGroupList, removedScanGroupList, modeInt, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifySubscriberScanList.", " Result Obtained i.e statusInfo - ",
                            statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    statusInfo = new KnStatusInfo();
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifySubscriberScanList :", e);
                statusInfo = new KnStatusInfo();
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifySubscriberScanList :", e);
                statusInfo = new KnStatusInfo();
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifySubscFeature - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            statusInfo = new KnStatusInfo();
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);

        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    public ICorpResponseDTO getSubscriberScanList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                  String corpId, String mdn, KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "getSubscriberScanList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo,String, KnCampGroupList, KnCampGroupList, String mode)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(mdn));
        final String operation = "getSubscriberScanList";
        //creating Instance
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(mdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getSubscriberScanList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO campGroupListResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            campGroupListResponse = new KnJsonCampGroupListResponse();
        } else {
            campGroupListResponse = new KnCampGroupListResponse();
        }

        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }

            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
            }

            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(mdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(mdn)) {
                mdn = normalizer.normalizeMdn(mdn);
            }

            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(mdn));

            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(mdn));
            inputMap.put(SUBSCRIBER_MDN, mdn);
            inputMap.put(CORPID, corpId);

            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

//                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
//                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
//                if (!authValidationResponse.isSuccess()) {
//                    knLogger.error("Authentication failed for getSubscriberScanList - CorpId: " + corpId);
//                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) campGroupListResponse, errorMapper);
//                    return campGroupListResponse;
//                }
//                String userId = authValidationResponse.getUserId();
//
//                knLogger.debug(methodName, "AuthZ Check: Validating READ permission for scan list of subscriber: ", KnGDPRTemplate.mdn(mdn));
//                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
//                        userId, corpId, KnAuthServiceConstants.Entity_Type.SCANLIST.value(), mdn,
//                        READ.value(), null);
//
//                if (!authZClientUtil.checkPermission(checkPermissionReq, transactionInfo, headers)) {
//                    knLogger.error(methodName, "User is not authorized to view scan list for subscriber: ", KnGDPRTemplate.mdn(mdn));
//                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) campGroupListResponse, errorMapper);
//                    return campGroupListResponse;
//                }
//                knLogger.debug(methodName, "AuthZ Check: User authorized to view scan list");

                knLogger.debug(methodName, "Before call to the delegator to getSubscriberScanList.");
                campGroupListResponse = groupMgmtDelegator.getSubscriberScanList(transactionInfo, authInfo, corpId, mdn,
                        hierarchyInterfaceType, intfType, inContextIdInfo);
                knLogger.debug(methodName, "After call to the delegator to getSubscriberScanList.", " Result Obtained i.e statusInfo - ", campGroupListResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifySubscFeature :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) campGroupListResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", campGroupListResponse);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifySubscFeature :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) campGroupListResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifySubscFeature - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) campGroupListResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) campGroupListResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "",latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) campGroupListResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return campGroupListResponse;
    }

    public ICorpResponseDTO getPoCLinkedGroupList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                  String corpId, KnInContextIdInfo inContextIdInfo,
                                                  String eTag, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getPoCLinkedGroupList(KnTransactionInfo, KnAuthInfo, KnLinkedGroupInfoRequest )";
        knLogger.entry(methodName);
        final String operation = "getPoCLinkedGroupList";
        //creating instance of reqDTO and setting corpid
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        knLogger.debug("incontextId : " + inContextIdInfo.getInContextIdList().getValue()[0]);
        reqDTO.setInContextId(inContextIdInfo.getInContextIdList().getValue()[0]);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getPoCLinkedGroupList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO linkedGroupResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            linkedGroupResponse = new KnJsonPoCLinkedGroupListResponse();
        } else {
            linkedGroupResponse = new KnPoCLinkedGroupListResponse();
        }

        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            if (!isNullOrEmpty(corpId))
                inputMap.put(CORPID, corpId);
            if (isNullOrEmpty(corpId) && isObjectNull(inContextIdInfo)) {
                //todo throw validation exception
            }

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            if (!isNullOrEmpty(eTag)) {
                inputMap.put(VERSION_ID, eTag);
            }
            knLogger.debug(methodName, "InputMap to be validated- ", inputMap);

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for getPoCLinkedGroupList - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) linkedGroupResponse, errorMapper);
                    return linkedGroupResponse;
                }
                String userId = authValidationResponse.getUserId();

                // This API lists ALL linked groups for a corporation, so we check CORPORATE_PROFILE permission
                knLogger.debug(methodName, "AuthZ Check: Validating READ permission for corporation linked groups");
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), null,
                        READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, transactionInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to view linked groups for corpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) linkedGroupResponse, errorMapper);
                    return linkedGroupResponse;
                }
                knLogger.debug(methodName, "AuthZ Check: User authorized to view corporation linked groups");

                knLogger.debug(methodName, "Before call to the delegator to getPoCLinkedGroupList.");
                linkedGroupResponse = groupMgmtDelegator.getPoCLinkedGroupList(transactionInfo, authInfo, corpId, inContextIdInfo,
                        eTag, hierarchyInterfaceType, intfType);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getPoCLinkedGroupList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) linkedGroupResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", linkedGroupResponse);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getPoCLinkedGroupList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) linkedGroupResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getPoCLinkedGroupList - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) linkedGroupResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) linkedGroupResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) linkedGroupResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return linkedGroupResponse;
    }


    /**
     * Method to remove him from all the groups private list.
     *
     * @param txnInfo
     * @param authInfo
     * @param subscriberMdn
     * @param inContextIdInfo
     * @return
     */
    public KnStatusInfo removeSubscribersAllGroups(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                   String subscriberMdn, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "removeSubscribersAllGroups(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "removeSubscribersAllGroups";
        //creating instance of reqDTO and setting corpid
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.removeSubscribersAllGroups.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_REMOVE_GRPS_FOR_SUBSCR_REQ);
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);


            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ",  KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);


            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for removeSubscribersAllGroups - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                    return statusInfo;
                }
                String userId = authValidationResponse.getUserId();
                List<KnResouceInfo> resourceList = new ArrayList<>();
                resourceList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.PTT_SUBSCRIBER.value(), KnAuthServiceConstants.Operation_Type.MODIFY.value(),
                        subscriberMdn, null));
                resourceList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), KnAuthServiceConstants.Operation_Type.MODIFY.value(),
                        null,null));
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId, corpId, resourceList);
                if(!authZClientUtil.checkBulkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to modify subscriber group management for subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                    return statusInfo;
                }
                knLogger.debug(methodName, "AuthZ Check: Validating MODIFY permission success for subscriber group management for subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
                //Modification of authz to check for subscriber modification and all groups modifications in which subsriber is part of
                knLogger.debug(methodName, "Before call to the delegator to removeSubscribersAllGroups.");
                statusInfo = groupMgmtDelegator.removeSubscribersAllGroups(txnInfo, authInfo, corpId,
                        subscriberMdn, inContextIdInfo, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator to removeSubscribersAllGroups.",
                        " Result Obtained i.e statusInfo - ", statusInfo);
                setServiceError(subErrorMapper, statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in removeSubscribersAllGroups :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in removeSubscribersAllGroups :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while removeSubscribersAllGroups - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);
        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_REMOVE_GRPS_FOR_SUBSCR_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    @Override
    public KnStatusInfo modifySubscriberTGList(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                               String subscriberMdn, KnAddlTalkGroupList addedAddlTalkGroupList,
                                               KnAddlTalkGroupList modifedAddlTalkGroupList, KnStringArray removedGroupIds,
                                               KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "modifySubscriberTGList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, " +
                "KnJsonAddlTalkGroupList, KnJsonAddlTalkGroupList)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(subscriberMdn));
        final String operation = "modifySubscriberTGList";
        //creating instance of reqDTO and setting corpid,subscriberMDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.modifySubscriberTGList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_MODIFY_PTTRADIOTG_LIST_REQ);
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            boolean isEmptyAddedList = false;
            boolean isEmptyModifiedList = false;
            boolean isEmptyRemovedList = false;
            KnClientInfo clientInfo = auth.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            if (!isObjectNull(txnInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, txnInfo.getMasterListVersionId());
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = auth.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ",KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            inputMap.put(CORPID, corpId);
            List<String> grpIdArrayList = new ArrayList<String>();
            List<String> grpIdArrayListModify = new ArrayList<String>();
            List<String> zoneIdArrayList = new ArrayList<String>();
            List<String> channelIdArrayList = new ArrayList<String>();
            List<String> zoneNameArrayList = new ArrayList<String>();
            List<String> duplicateZoneAndChannel = new ArrayList<>();
            //Added Additional Talk Group List:
            if (!isObjectNull(addedAddlTalkGroupList)) {
                KnAddlTalkGroup[] addlTalkGroupProps = addedAddlTalkGroupList.getAddlTalkGroup();
                if (!isObjectNull(addlTalkGroupProps) && addlTalkGroupProps.length > 0) {

                    for (int i = 0; i < addlTalkGroupProps.length; i++) {
                        KnAddlTalkGroup addlTalkGroupProp = addlTalkGroupProps[i];
                        if (!grpIdArrayList.contains(addlTalkGroupProp.getGroupId())) {
                            grpIdArrayList.add(addlTalkGroupProp.getGroupId());
                        }
                        duplicateZoneAndChannel.add(addlTalkGroupProp.getZoneId() + DELIMITER_COMMA + addlTalkGroupProp.getChannelId());
                        zoneIdArrayList.add(addlTalkGroupProp.getZoneId());
                        channelIdArrayList.add(addlTalkGroupProp.getChannelId());
                        if (addlTalkGroupProp.getZoneName() != null) {
                            zoneNameArrayList.add(addlTalkGroupProp.getZoneName());
                        }
                    }
                    getIdsForValidation(ADDED_GROUP_ID, GROUP_ID, zoneIdArrayList.toArray(new String[grpIdArrayList.size()]), inputMap);
                    getIdsForValidation(ADDED_ZONE, ZONE_ID, zoneIdArrayList.toArray(new String[zoneIdArrayList.size()]), inputMap);
                    getIdsForValidation(ADDED_CHANNEL_ID, CHANNEL_ID, channelIdArrayList.toArray(new String[channelIdArrayList.size()]), inputMap);
                    getIdsForValidation(ADDED_ZONE_NAME, ZONE_NAME, zoneNameArrayList.toArray(new String[zoneNameArrayList.size()]), inputMap);
                } else {
                    isEmptyAddedList = true;
                }
            } else {
                isEmptyAddedList = true;
            }
            //Modified Additional Talk Group List:
            if (!isObjectNull(modifedAddlTalkGroupList)) {
                KnAddlTalkGroup[] addlTalkGroupProps = modifedAddlTalkGroupList.getAddlTalkGroup();
                if (!isObjectNull(addlTalkGroupProps) && addlTalkGroupProps.length > 0) {
                    for (KnAddlTalkGroup addlTalkGroupProp : addlTalkGroupProps) {
                        if (!grpIdArrayListModify.contains(addlTalkGroupProp.getGroupId())) {
                            grpIdArrayListModify.add(addlTalkGroupProp.getGroupId());
                        }
                        duplicateZoneAndChannel.add(addlTalkGroupProp.getZoneId() + DELIMITER_COMMA + addlTalkGroupProp.getChannelId());
                        zoneIdArrayList.add(addlTalkGroupProp.getZoneId());
                        channelIdArrayList.add(addlTalkGroupProp.getChannelId());
                        if (addlTalkGroupProp.getZoneName() != null) {
                            zoneNameArrayList.add(addlTalkGroupProp.getZoneName());
                        }
                    }
                    getIdsForValidation(MODIFIED_GROUP_ID, GROUP_ID, zoneIdArrayList.toArray(new String[grpIdArrayList.size()]), inputMap);
                    getIdsForValidation(MODIFIED_CHANNEL_ID, ZONE_ID, zoneIdArrayList.toArray(new String[zoneIdArrayList.size()]), inputMap);
                    getIdsForValidation(MODIFIED_CHANNEL_ID, CHANNEL_ID, channelIdArrayList.toArray(new String[channelIdArrayList.size()]), inputMap);
                    getIdsForValidation(MODIFIED_ZONE_NAME, ZONE_NAME, zoneNameArrayList.toArray(new String[zoneNameArrayList.size()]), inputMap);
                } else {
                    isEmptyModifiedList = true;
                }
            } else {
                isEmptyModifiedList = true;
            }
            grpIdArrayList.addAll(grpIdArrayListModify);
            //Removed GroupIds:
            if (!isObjectNull(removedGroupIds)) {
                if (!isObjectNull(removedGroupIds.getValue())) {
                    getIdsForValidation(REMOVED_GROUP_ID, GROUP_ID, removedGroupIds.getValue(), inputMap);
                    String[] removedGrpId = removedGroupIds.getValue();
                    grpIdArrayList.addAll(Arrays.asList(removedGrpId));
                    if (removedGrpId.length == 0) {
                        isEmptyRemovedList = true;
                    }
                }
            } else {
                isEmptyRemovedList = true;
            }
            //FailureList:
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            String[] grpArray = grpIdArrayList.toArray(new String[grpIdArrayList.size()]);
            checkDuplicate(grpArray, DUPLICATE_ACCROSS_GROUPID, failureList, subErrorMapper);
            String[] zoneChannelArray = duplicateZoneAndChannel.toArray(new String[duplicateZoneAndChannel.size()]);
            checkDuplicate(zoneChannelArray, DUPLICATE_ACCROSS_ZONE_CHANNEL_ID, failureList, subErrorMapper);

            //InContextId:
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            if (isEmptyAddedList && isEmptyModifiedList && isEmptyRemovedList) {
                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                if (isEmptyAddedList) {
                    inputParameters.add(ADDED_ADDITIONAL_TALK_GROUP_LIST);
                }
                if (isEmptyModifiedList) {
                    inputParameters.add(MODIFIED_ADDITIONAL_TALK_GROUP_LIST);
                }
                if (isEmptyRemovedList) {
                    inputParameters.add(REMOVED_GROUPIDS);
                }
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

//                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
//                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
//                if (!authValidationResponse.isSuccess()) {
//                    knLogger.error("Authentication failed for modifySubscriberTGList - CorpId: " + corpId);
//                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
//                    return statusInfo;
//                }
//                String userId = authValidationResponse.getUserId();

                if (failureList == null || failureList.isEmpty()) {
//                    knLogger.debug(methodName, "AuthZ Check: Validating MODIFY permission for subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
//                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
//                            //TODO :: change TGlist resource type
//                            userId, corpId, KnAuthServiceConstants.Entity_Type.SCANLIST.value(), subscriberMdn,
//                            KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
//                    if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
//                        knLogger.error(methodName, "User is not authorized to modify subscriber TG list for: ", KnGDPRTemplate.mdn(subscriberMdn));
//                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
//                        return statusInfo;
//                    }
//                    knLogger.debug(methodName, "AuthZ Check: User authorized to modify subscriber TG list");

                    knLogger.debug(methodName, "Before call to the delegator to modifySubscriberTGList.");
                    statusInfo = groupMgmtDelegator.modifySubscriberTGList(txnInfo, auth, inContextIdInfo, corpId, subscriberMdn,
                            addedAddlTalkGroupList, modifedAddlTalkGroupList, removedGroupIds, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifySubscriberTGList.",
                            " Result Obtained i.e statusInfo - ", statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    statusInfo = new KnStatusInfo();
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifySubscriberTGList :", e);
                statusInfo = new KnStatusInfo();
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifySubscriberTGList :", e);
                statusInfo = new KnStatusInfo();
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifySubscriberTGList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            statusInfo = new KnStatusInfo();
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);
        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_MODIFY_PTTRADIOTG_LIST_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    @Override
    public ICorpResponseDTO getSubscriberTGList(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap,
                                                String corpId, KnInContextIdInfo inContextIdInfo,
                                                String subscriberMdn, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getSubscriberTGList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(subscriberMdn));
        final String operation = "getSubscriberTGList";
        //creating instance of reqDTO and setting corpid,subscriberMDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getSubscriberTGList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_PTTRADIOTG_LIST_REQ);
        ICorpResponseDTO subscriberTGList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            subscriberTGList = new KnJsonAddlTalkGroupResponse();
        } else {
            subscriberTGList = new KnAddlTalkGroupResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = auth.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            if (!isObjectNull(txnInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, txnInfo.getMasterListVersionId());
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = auth.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            inputMap.put(CORPID, corpId);
            //InContextId:
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

//                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
//                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
//                if (!authValidationResponse.isSuccess()) {
//                    knLogger.error("Authentication failed for getSubscriberTGList - CorpId: " + corpId);
//                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) subscriberTGList, errorMapper);
//                    return subscriberTGList;
//                }
//                String userId = authValidationResponse.getUserId();
//
//                knLogger.debug(methodName, "AuthZ Check: Validating READ permission for subscriber: ", KnGDPRTemplate.mdn(subscriberMdn));
//                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
//                        userId, corpId, KnAuthServiceConstants.Entity_Type.SCANLIST.value(), subscriberMdn,
//                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
//                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
//                    knLogger.error(methodName, "User is not authorized to view subscriber TG list for: ", KnGDPRTemplate.mdn(subscriberMdn));
//                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) subscriberTGList, errorMapper);
//                    return subscriberTGList;
//                }
//                knLogger.debug(methodName, "AuthZ Check: User authorized to view subscriber TG list");

                knLogger.debug(methodName, "Before call to the delegator to getSubscriberTGList.");
                subscriberTGList = groupMgmtDelegator.getSubscriberTGList(txnInfo, auth, inContextIdInfo, corpId, subscriberMdn,
                        hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getSubscriberTGList.",
                        " Result Obtained i.e statusInfo - ", subscriberTGList);
                setServiceError(subErrorMapper, (KnStatusInfo) subscriberTGList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscriberTGList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) subscriberTGList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", subscriberTGList);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscriberTGList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) subscriberTGList, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubscriberTGList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) subscriberTGList, errorMapper);
        } finally {
            if (((KnStatusInfo) subscriberTGList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_PTTRADIOTG_LIST_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) subscriberTGList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return subscriberTGList;
    }

    @Override
    public KnStatusInfo deleteTGList(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap,
                                     String corpId, KnInContextIdInfo inContextIdInfo,
                                     String subscriberMdn, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "deleteTGList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(subscriberMdn));
        final String operation = "deleteTGList";
        //creating instance of reqDTO and setting corpid,subscriberMDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.deleteTGList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_DELETE_PTTRADIOTG_LIST_REQ);
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = auth.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            if (!isObjectNull(txnInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, txnInfo.getMasterListVersionId());
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = auth.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            inputMap.put(CORPID, corpId);
            //InContextId:
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator to deleteTGList.");
                statusInfo = groupMgmtDelegator.deleteTGList(txnInfo, auth, inContextIdInfo, corpId, subscriberMdn, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator to deleteTGList.",
                        " Result Obtained i.e statusInfo - ", statusInfo);
                setServiceError(subErrorMapper, statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in deleteTGList :", e);
                statusInfo = new KnStatusInfo();
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in deleteTGList :", e);
                statusInfo = new KnStatusInfo();
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while deleteTGList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            statusInfo = new KnStatusInfo();
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);
        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_DELETE_PTTRADIOTG_LIST_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    public KnStatusInfo modifyGroupsUGWConfig(KnTransactionInfo txnInfo, KnAuthInfo authInfo
    		,KnInContextIdInfo inContextIdInfo, Map<String, String> headerMap, String corpId,String groupId,String ugwConfig) {
        final String methodName = "service.modifyGroupsUGWConfig()";
        knLogger.info(methodName, "Entry point"," corpId:",corpId," groupId:",groupId);

        final String operation = "modifyGroupsUGWConfig";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setGroupId(groupId);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.modifyGroupsUGWConfig.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_GROUP_UGWCONFIG_REQ);
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        Collection<KnFailure> failureList = new ArrayList<>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            inputMap.put(CORPID, corpId);
            inputMap.put(GROUP_ID, groupId);
            if(ugwConfig==null) {
            	knLogger.error(methodName, "ugwConfig passed as null");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add("ugwConfig");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap,failureList);
            try {

                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (!failureList.isEmpty()) {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                } else {
                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for modifyGroupsUGWConfig - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                        return statusInfo;
                    }
                    String userId = authValidationResponse.getUserId();
                    knLogger.debug(methodName, "AuthZ Check: Validating MODIFY permission for group UGW config - groupId: ", groupId);
                    String resourceId = "G_" + corpId + "." + groupId;
                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                            userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), resourceId,
                            KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                    if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                        knLogger.error(methodName, "AuthZ: User is not authorized to modify group UGW config - groupId: ", groupId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                        return statusInfo;
                    }
                    knLogger.debug(methodName, "AuthZ Check: User authorized to modify group UGW config");

                    statusInfo = groupMgmtDelegator.modifyGroupsUGWConfig(txnInfo, authInfo,inContextIdInfo, corpId, groupId,
                            ugwConfig,hierarchyInterfaceType);
                }

                knLogger.debug(methodName, "After call to the delegator",
                        " Result Ontained i.e groupDetails - ", statusInfo);
                setServiceError(subErrorMapper, (KnStatusInfo) statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) statusInfo, errorMapper);

        } finally {
            if (((KnStatusInfo) statusInfo).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_GROUP_UGWCONFIG_REQ_SUCC);
                 KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_GROUP_UGWCONFIG_REQ_SUCC);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) statusInfo).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point statusInfo:",statusInfo);
        }
        return statusInfo;
    }

    /**
     * This method is used to fetch the groups ugw config details of the group id passed in the request which is under the corp Id
     * passed in request
     *
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id for which the group has to be fetched
     * @param groupId  -Id which is a primary key to the actual group under consideration
     * @return KnJsonGroupUGWConfigDetailsResponse -Group Details fetched for the group
     */
    @Override
    public ICorpResponseDTO getGroupsUGWConfigDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                             String corpId, String groupId,KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getGroupsUGWConfigDetails(KnTransactionInfo, KnAuthInfo, inContextIdInfo,String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getGroupsUGWConfigDetails";
        //creating instance of reqDTO and setting corpid,groupid
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setGroupId(groupId);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.getGroupsUGWConfig.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_UGWCONFIG_REQ);
          KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_UGWCONFIG_REQ);
        ICorpResponseDTO groupDetails;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            groupDetails = new KnJsonGroupUGWConfigDetailsResponse();
        } else {
            groupDetails = new KnGroupDetailsResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "Group Id passed is  - ", groupId);
            inputMap.put(GROUP_ID, groupId);

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for getGroupsUGWConfigDetails - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupDetails, errorMapper);
                    return groupDetails;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName, "AuthZ Check: Validating READ permission for group UGW config - groupId: ", groupId);
                String resourceId = "G_" + corpId + "." + groupId;
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(), resourceId,
                        READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "AuthZ: User is not authorized to view group UGW config - groupId: ", groupId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupDetails, errorMapper);
                    return groupDetails;
                }
                knLogger.debug(methodName, "AuthZ Check: User authorized to view group UGW config");

                knLogger.debug(methodName, "Before call to the delegator to getGroupsUGWConfigDetails.");
                groupDetails = groupMgmtDelegator.getGroupsUGWConfigDetails(txnInfo, authInfo, corpId, groupId,
                        inContextIdInfo,hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getGroupsUGWConfigDetails.",
                        " Result Ontained i.e groupDetails - ", groupDetails);
                setServiceError(subErrorMapper, (KnStatusInfo) groupDetails);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getGroupsUGWConfigDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupDetails, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupDetails);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getGroupsUGWConfigDetails :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) groupDetails, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getGroupsUGWConfigDetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupDetails, errorMapper);

        } finally {
            if (((KnStatusInfo) groupDetails).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_UGWCONFIG_REQ_SUCC);
                 KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_UGWCONFIG_REQ_SUCC);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupDetails).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return groupDetails;
    }

    /**
     * This method is used to modify the group details.It adds,deletes subscribers or sublist.
     * Atleast any one of the data has to be passed in request(addedGroupMembers,removedMemberMdns,
     * addedSublistIds,removedSublistIds).
     *
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id for which the group List has to be fetched
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    @Override
    public KnStatusInfo modifyBulkGroupProperties(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                                  KnConstants.INTERFACE_TYPE intfType, KnJsonModifyGroupPropertyDetailsRequest modifyGroupDetailsRequest) {
        final String methodName = "modifyBulkGroupProperties(KnTransactionInfo, KnAuthInfo, String,)";
        knLogger.info(methodName, "Entry point");
        // Creating instance of req dto and setting corpId, groupId, groupProperties
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);

        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.modifyGroupPropertyDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            String maxModifyBulkGroup = KnGeneralUtil.retrieveMicroSvcCommConfigValue(KnConstants.MAX_MODIFYBULKGROUP_PROPERTYLIST_LIMIT);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            if (txnInfo != null) {
                String versionId = txnInfo.getVersionId();
                inputMap.put(VERSION_ID, versionId);
            }
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            Collection<KnFailure> failureList = new ArrayList<>();

            knLogger.debug(methodName, "After checkDuplicateBetweenList.");
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            String avatar = null;
            if (!isObjectNull(avatar)) {
                inputMap.put(AVATAR, avatar);
            } else {
                avatar = AVATAR_DEFAULT_VALUE;
            }

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if (!isObjectNull(inContextIdList) && !isObjectNull(inContextIdList.getValue()) &&
                            0 < inContextIdList.getValue().length) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for modifyBulkGroupProperties - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                        return statusInfo;
                    }
                    String userId = authValidationResponse.getUserId();
                    knLogger.debug(methodName, "AuthZ Check: Validating MODIFY permission for bulk group properties update");
                    // Extract all group IDs from the request and build resource list
                    List<KnResouceInfo> resourceInfoList = new ArrayList<>();
                    if (modifyGroupDetailsRequest.getGroupPropertyList() != null &&
                        modifyGroupDetailsRequest.getGroupPropertyList().getGroupProperty() != null) {

                        for (KnJsonGrpPropertyInfo groupProp : modifyGroupDetailsRequest.getGroupPropertyList().getGroupProperty()) {
                            String groupId = groupProp.getGroupId();
                            if (groupId != null && !groupId.isEmpty()) {
                                String formattedResourceId = "G_" + corpId + "." + groupId;
                                KnResouceInfo resourceInfo = new KnResouceInfo();
                                resourceInfo.setResourceType(KnAuthServiceConstants.Entity_Type.TALKGROUP.value());
                                resourceInfo.setResourceId(formattedResourceId);
                                resourceInfo.setOperationType(KnAuthServiceConstants.Operation_Type.MODIFY.value());
                                resourceInfoList.add(resourceInfo);
                                knLogger.debug(methodName, "AuthZ: Added group to permission check - ", formattedResourceId);
                            }
                        }
                    }

                    // Check permission for ALL groups in the bulk request
                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(
                            userId,corpId, resourceInfoList
                    );

                    if (!authZClientUtil.checkBulkPermission(checkPermissionReq, txnInfo, headers)) {
                        knLogger.error(methodName, "User is not authorized to modify one or more groups in bulk operation");
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                        return statusInfo;
                    }
                    knLogger.debug(methodName, "AuthZ Check: User authorized to modify all ", resourceInfoList.size(), " groups in bulk operation");

                    knLogger.debug(methodName, "Before call to the delegator to modifyGroupDetails.");

                    statusInfo = groupMgmtDelegator.modifyBulkGroupProperties(txnInfo, authInfo, corpId, avatar, inContextIdInfo, hierarchyInterfaceType, modifyGroupDetailsRequest, maxModifyBulkGroup);
                    knLogger.debug(methodName, "After call to the delegator to modifyGroupDetails.",
                            " Result Obtained i.e statusInfo - ", statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException occurred in modifyGroupDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException occurred in modifyGroupDetails :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred while modifyGroupDetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);
        } finally {
            if (KnCorpServiceConstants.SUCCESS.equals(statusInfo.getCode())) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    /**
     * Rehomes the specified groups to a new PoC Home.
     *
     * @param txnInfo          the transaction information
     * @param authInfo         the authorization information
     * @param headerMap        the HTTP headers map
     * @param extcorpId        the external corporate ID
     * @param groupIds         the list of group IDs to be rehomed
     * @param pocHomeId        the target PoC Home ID
     * @param intfType         the interface type (SOAP/REST)
     * @return KnStatusInfo    the status of the operation
     */
    public KnStatusInfo groupRehome(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                    String extcorpId, KnStringArray groupIds, String pocHomeId,
                                    KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "groupRehome(KnTransactionInfo, KnAuthInfo, String, KnStringArray, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "groupRehome";

        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setExtCorpId(extcorpId);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.modifyGroupDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            if (txnInfo != null) {
                String versionId = txnInfo.getVersionId();
                inputMap.put(VERSION_ID, versionId);
            }

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ",
                    credentialInfo);
            knLogger.debug(methodName, "ExtcorpId passed is  - ", extcorpId);
            inputMap.put(EXT_CORPID, extcorpId);
            knLogger.debug(methodName, "PocHomeId passed is  - ", pocHomeId);

            // setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                knLogger.debug(methodName, "Before call to the delegator to groupRehome.");
                statusInfo = groupMgmtDelegator.groupRehome(txnInfo, authInfo, extcorpId, groupIds, pocHomeId,
                        hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator to groupRehome.",
                        " Result Obtained i.e statusInfo - ", statusInfo);
                setServiceError(subErrorMapper, statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException occurred in groupRehome :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException occurred in groupRehome :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred while groupRehome - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);
        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

}
