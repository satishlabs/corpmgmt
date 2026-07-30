/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnConstants.INTERFACE_TYPE;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberUserProfileListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnUserProfileDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnUserProfileList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnUserProfileSubscriberListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpUserProfileXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnEmergencyDestinationAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupListInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonCorpGetAsyncOpStatusRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnModifyUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpUserProfileService;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnResouceInfo;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

public class KnCorpUserProfileService implements ICorpUserProfileService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpUserProfileService.class);

    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnAuditWriter audit;
    private KnCorpUserProfileXDMDelegator userProfileXDMDelegator;
    private KnNormalizeImpl normalizer;
    private KnReqResPopulationUtil resPopulationUtil;
    private KnAuthZPopulateReqUtil authZPopulateReqUtil;
    private KnAuthZClientUtil authZClientUtil;
    private KnCorpValidateRequestAuthHeader validateRequestAuthHeader;

    public KnCorpUserProfileService() {
    }

    public KnCorpUserProfileService(String validationConfigFile, String errorMapperConfigFile, String subErrorMapperConfigFile,
                                    String custErrorConfigFile, String businessErrorConfigFile) {
        this.validator = KnCorpValidator.getInstance(validationConfigFile);
        this.errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        this.subErrorMapper = KnCorpServiceSubError.getInstance(subErrorMapperConfigFile, businessErrorConfigFile);
        this.userProfileXDMDelegator = new KnCorpUserProfileXDMDelegator(errorMapper);
        resPopulationUtil = KnReqResPopulationUtil.getInstance();
        audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
        authZPopulateReqUtil = new KnAuthZPopulateReqUtil();
        authZClientUtil = com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnAuthZClientUtil.class);
        validateRequestAuthHeader = new KnCorpValidateRequestAuthHeader();
        knLogger.debug("KnCorpUserProfileService()", "Audit initialized - ", audit);
        try {
            normalizer = KnNormalizeImpl.getInstance();
        } catch (KnNormException e) {
            knLogger.fatal("KnCorpSubsMgmtService()", "Normalisation Failure - ", e);
        }
    }

    @Override
    public KnStatusInfo createUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,Map<String, String> headerMap
            , KnInContextIdInfo inContextIdInfo, String corpId, KnUserProfileInfo userProfieInfo,List<String> ownerIdList
    ,String sharingEnabled,List<String> userProfileSharedCorpList) {
        final String methodName = "createUserProfile()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
       // reqDTO.setProfileId(profileId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.createUserProfile.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_USER_PROFILE_REQ);
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);

            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);

            // Track hierarchyId if idType=3 so the delegator can pass it to XDM
            String hierarchyId = null;
            boolean isHierarchyIdPassed = false;
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        // idType=3: inContextIdList[0] is hierarchyId
                        // Validate hierarchyId, skip ID_TYPE and inContextIdList validation
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            hierarchyId = inContextIdList.getValue()[0];
                            isHierarchyIdPassed = true;
                            knLogger.debug(methodName, "idType=3: hierarchyId extracted for validation - ", hierarchyId);
                            inputMap.put(HIERARCHYID, hierarchyId);
                            // No ID_TYPE or inContextIdList validation for idType=3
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
                            if (ownerIdList == null) {
                                ownerIdList = new ArrayList<>();
                                ownerIdList.add("0");
                            }
                            String[] ownerIds = ownerIdList.toArray(new String[0]);
                            setOwnerFanIdsIntoMapForValidation(ID_LIST_LIST, ownerIds, inputMap, idType);
                        }
                    }
                }
            }
            inputMap.put(CORPID, corpId);

            knLogger.debug(methodName,"userProfieInfo :",userProfieInfo);
            if (userProfieInfo!=null) {

                List<String> supervisorList = new ArrayList<>();
                List<String> locWatcherList = new ArrayList<>();
                List<String> broadcasterList = new ArrayList<>();
                List<String> callPermissionList = new ArrayList<>();
                List<String> isOsmAuthorizedList = new ArrayList<>();
                List<String> videoCallPermissionList = new ArrayList<>();

                inputMap.put(PROFILE_NAME, userProfieInfo.getProfileName());
                if(!StringUtils.isEmpty(userProfieInfo.getContactListId())){
                    inputMap.put(CONTACT_LIST_ID, userProfieInfo.getContactListId());
                }
                //User profile fs validation
                if(userProfieInfo.getUserProfileFS()!=null){
                    KnUserProfileFS upmFS = userProfieInfo.getUserProfileFS();
                    userProfileFsValidation(inputMap, upmFS);
                }

                List<String> nullableFileds=new ArrayList<>();
                nullableFileds.add("zoneId");
                nullableFileds.add("channelId");
                nullableFileds.add("priority");
                nullableFileds.add("groupName");
                nullableFileds.add("groupType");
                if(!StringUtils.isEmpty(userProfieInfo.getGroupListInfo())){
                    Set<KnCorpGroupListInfo> groupInfo = userProfieInfo.getGroupListInfo();
                    validator.validateCollectionValueWithNull(groupInfo, "", "groupMemberProp",nullableFileds);
                    for (KnCorpGroupListInfo groupMem : groupInfo) {
                        if (!isObjectNull(groupMem.getGroupMemberProp().getSupervisor())) {
                            supervisorList.add(groupMem.getGroupMemberProp().getSupervisor());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getCallPermission())) {
                            callPermissionList.add(groupMem.getGroupMemberProp().getCallPermission());
                        }if (!isObjectNull(groupMem.getGroupMemberProp().getVideoCallPermission())) {
                            videoCallPermissionList.add(groupMem.getGroupMemberProp().getVideoCallPermission());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsBroadcaster())) {
                            broadcasterList.add(groupMem.getGroupMemberProp().getIsBroadcaster());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsLocWatcher())) {
                            locWatcherList.add(groupMem.getGroupMemberProp().getIsLocWatcher());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsOsmAuthorized())) {
                            isOsmAuthorizedList.add(groupMem.getGroupMemberProp().getIsOsmAuthorized());
                        }
                    }
                }
                if(!supervisorList.isEmpty()){
                    setSupervisorValuesForValidation(ADDED_MEMBER_SUPERVISOR_LIST, supervisorList.toArray(new String[0]), inputMap);
                }
                if(!broadcasterList.isEmpty()){
                    setBroadcasterValuesForValidation(BROADCASTER_LIST, broadcasterList.toArray(new String[0]), inputMap);
                }
                if(!locWatcherList.isEmpty()){
                    setLocWatcherValuesForValidation(ADDED_MEMBER_LOCWATCHER_LIST, locWatcherList.toArray(new String[0]), inputMap);
                }
                if(!callPermissionList.isEmpty()){
                    setCallPermissionValuesForValidation(CALL_PERMISSION_LIST, callPermissionList, inputMap);
                }if(!videoCallPermissionList.isEmpty()){
                    setVideoCallPermissionValuesForValidation(VIDEO_CALL_PERMISSION_LIST, videoCallPermissionList, inputMap);
                }
                if(!isOsmAuthorizedList.isEmpty()) {
                    setIsOsmAuthorizeValuesForValidation(KnCorpServiceConstants.OSM_AUTHORIZE_LIST,isOsmAuthorizedList,inputMap);
                }
                //emergency config validation
                KnEmergencyConfig subsEmergencyAttributes = userProfieInfo.getEmergencyConfig();
                if (!isObjectNull(subsEmergencyAttributes) && !StringUtils.isEmpty(subsEmergencyAttributes.getEmergInitPermission())) {
                    upmEmergencyConfigValidation(inputMap, failureList, subsEmergencyAttributes);
                }
                if (null != subsEmergencyAttributes && null != subsEmergencyAttributes.getEmergConfigTimer()) {
                    inputMap.put(EMERGENCY_CONFIG_TIMER, subsEmergencyAttributes.getEmergConfigTimer());
                }
                if(userProfieInfo.getTgscMode() != null){
                    inputMap.put(MODE,userProfieInfo.getTgscMode());
                }
                //targetPermissions validation
                KnTargetMdnPermList targetMdnPermList = null;
                if(!isObjectNull(userProfieInfo.getTargetMdnPerms())) {
                    targetMdnPermList = new KnTargetMdnPermList();
                    targetMdnPermList.setTargetMdnPerms(resPopulationUtil.targetMdnPermArray(userProfieInfo.getTargetMdnPerms()));


                    knLogger.debug(methodName, "Target Member MCPTT Permission list: ", targetMdnPermList);
                    normaliseTargetMdnsForUPM(MDN_LIST, userProfieInfo,null, inputMap, normalizer, failureList, subErrorMapper);
                    //noinspection unchecked
                    if (isObjectNull(targetMdnPermList) || (isObjectNull(targetMdnPermList.getTargetMdnPerms()) || targetMdnPermList.getTargetMdnPerms().length <= 0)) {
                        KnFailure failure = formSubErrorForIds(EMPTY_TARGET_LIST, subErrorMapper, null);
                        failureList.add(failure);
                    }
                    //Check for duplicates values passed in the request.
                    knLogger.debug(methodName, "Duplicate check for the targetList - ", targetMdnPermList);
                    //Duplicate of mdn passed to be added
                    String[] contacts = convertTargetListToStringToArray(targetMdnPermList);
                    checkDuplicate(contacts, DULPICATE_TARGET_MDN_LIST, failureList, subErrorMapper);
                }

            } else {
                knLogger.error(methodName, "userProfieInfo field in the request is NUll");
                List<String> inputParameters = new ArrayList<>();
                inputParameters.add("userProfieInfo");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            if(sharingEnabled!=null) {
            	inputMap.put(UPM_SHARING_ENABLED, sharingEnabled);
            }
            if (!isObjectNull(userProfileSharedCorpList)) {
				String[] sharedCorpIds = userProfileSharedCorpList.toArray(new String[userProfileSharedCorpList.size()]);
				getIdsForValidation(CROP_IDS, CORPID, sharedCorpIds, inputMap);
				knLogger.debug(methodName, "Duplicate check for the sharedCorpIds - ", sharedCorpIds);
				checkDuplicate(sharedCorpIds, DUPLICATE_CORP_IDS, failureList, subErrorMapper);
			}
            
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for createUserProfile - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), null,
                        KnAuthServiceConstants.Operation_Type.CREATE.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to create user profile.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName," User is authorized to create user profile with userId: ",userId);
                KnStatusInfo delegatorResponse = userProfileXDMDelegator.createUserProfile(txnInfo, authInfo, inContextIdInfo,
                        corpId, userProfieInfo, hierarchyInterfaceType,ownerIdList,sharingEnabled,userProfileSharedCorpList, hierarchyId);

                if (!(delegatorResponse instanceof KnUserProfileDetailsResponse)) {
                    knLogger.error(methodName, "Unexpected response type from delegator: " +
                            delegatorResponse.getClass().getName());
                    setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
                    return response;
                }
                KnUserProfileDetailsResponse userProfileDetailsResponse = (KnUserProfileDetailsResponse) delegatorResponse;
                response.setCode(userProfileDetailsResponse.getCode());
                response.setMessage(userProfileDetailsResponse.getMessage());
                response.setDetails(userProfileDetailsResponse.getDetails());
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_USER_PROFILE_REQ_SUCC);
                    String userProfileId = userProfileDetailsResponse.getUserProfileInfo() != null ?
                            userProfileDetailsResponse.getUserProfileInfo().getUserProfileId() : null;
                    knLogger.debug(methodName, "AuthZ: Registering created user profile with ID: ", userProfileId);
                    // Use utility method to create setEntityList request
                    List<String> adminList = new ArrayList<>();
                    adminList.add(userId);
                    KnAuthSdkReq setEntityListReq = null;
                    if(userProfileId != null){
                        if(isHierarchyIdPassed) {
                            knLogger.debug(methodName, "Hierarchy ID is passed in request. Using ORGANIZATION as parent entity type and hierarchyId as parent entity id for AuthZ registration.");
                            setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(),
                                    userProfileId,KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),hierarchyId,null,adminList);
                        }else{
                            setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(),
                                    userProfileId,KnAuthServiceConstants.Entity_Type.AGENCY.value(),corpId,null,adminList);
                        }
                        try {
                            authZClientUtil.setEntityList(setEntityListReq, txnInfo);
                            knLogger.debug(methodName, "AuthZ: Successfully registered user profile ", userProfileId, " with AuthZ");
                        } catch (Exception e) {
                            knLogger.error(methodName, "AuthZ: Failed to register user profile with AuthZ (non-blocking): ", e);
                        }
                    }
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public KnStatusInfo updateUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                          String corpId,String userProfieId, KnModifyUserProfileInfo modifyUserProfieInfo
                                        ,ArrayList<String> addedOwnerIdList,ArrayList<String> removedOwnerIdList,String sharingEnabled
    ,ArrayList<String> addedSharedCorpList,ArrayList<String> removedSharedCorpList, String videoPermission) {

        final String methodName = "updateUserProfile()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setProfileId(userProfieId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.updateUserProfile.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_USER_PROFILE_REQ);
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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
                        if(addedOwnerIdList!=null&&!addedOwnerIdList.isEmpty()){
                            String addedOwnerIdLists[]=addedOwnerIdList.toArray(new String[0]);
                            setOwnerFanIdsIntoMapForValidation(ID_LIST_LIST, addedOwnerIdLists, inputMap, idType);
                        }
                        if(removedOwnerIdList!=null&&!removedOwnerIdList.isEmpty()){
                            String removedOwnerIdLists[]=removedOwnerIdList.toArray(new String[0]);
                            setOwnerFanIdsIntoMapForValidation(ID_LIST_LIST, removedOwnerIdLists, inputMap, idType);
                        }
                    }
                }
            }

            //setting var for validation
            inputMap.put(CORPID, corpId);
            inputMap.put(PROFILE_ID, userProfieId);
            if (modifyUserProfieInfo!=null) {

                List<String> supervisorList = new ArrayList<>();
                List<String> locWatcherList = new ArrayList<>();
                List<String> broadcasterList = new ArrayList<>();
                List<String> callPermissionList = new ArrayList<>();
                List<String> isOsmAuthorizedList = new ArrayList<>();
                List<String> videoCallPermissionList = new ArrayList<>();

                if(modifyUserProfieInfo.getTgscMode() != null){
                    inputMap.put(MODE,modifyUserProfieInfo.getTgscMode());
                }
                if(modifyUserProfieInfo.getProfileName()!=null)
                    inputMap.put(PROFILE_NAME, modifyUserProfieInfo.getProfileName());

                if(!StringUtils.isEmpty(modifyUserProfieInfo.getContactListId())){
                    inputMap.put(CONTACT_LIST_ID, modifyUserProfieInfo.getContactListId());
                }
                //User profile fs validation
                if(modifyUserProfieInfo.getUserProfileFS()!=null){
                    KnUserProfileFS upmFS = modifyUserProfieInfo.getUserProfileFS();
                    userProfileFsValidation(inputMap, upmFS);
                }
                //validating group
                List<String> nullableFileds=new ArrayList<>();
                nullableFileds.add("zoneId");
                nullableFileds.add("channelId");
                nullableFileds.add("priority");
                nullableFileds.add("groupName");
                nullableFileds.add("groupType");
                if(!StringUtils.isEmpty(modifyUserProfieInfo.getAddGroupListInfo())){
                    Set<KnCorpGroupListInfo> groupInfo = modifyUserProfieInfo.getAddGroupListInfo();
                    validator.validateCollectionValueWithNull(groupInfo, "", "groupMemberProp",nullableFileds);
                    for (KnCorpGroupListInfo groupMem : groupInfo) {
                        if (!isObjectNull(groupMem.getGroupMemberProp().getSupervisor())) {
                            supervisorList.add(groupMem.getGroupMemberProp().getSupervisor());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getCallPermission())) {
                            callPermissionList.add(groupMem.getGroupMemberProp().getCallPermission());
                        }if (!isObjectNull(groupMem.getGroupMemberProp().getVideoCallPermission())) {
                            videoCallPermissionList.add(groupMem.getGroupMemberProp().getVideoCallPermission());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsBroadcaster())) {
                            broadcasterList.add(groupMem.getGroupMemberProp().getIsBroadcaster());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsLocWatcher())) {
                            locWatcherList.add(groupMem.getGroupMemberProp().getIsLocWatcher());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsOsmAuthorized())) {
                            isOsmAuthorizedList.add(groupMem.getGroupMemberProp().getIsOsmAuthorized());
                        }
                    }
                }
                if(!StringUtils.isEmpty(modifyUserProfieInfo.getModifyGroupListInfo())){
                    Set<KnCorpGroupListInfo> groupInfo = modifyUserProfieInfo.getModifyGroupListInfo();
                    validator.validateCollectionValueWithNull(groupInfo, "", "groupMemberProp",nullableFileds);
                    for (KnCorpGroupListInfo groupMem : groupInfo) {
                        if (!isObjectNull(groupMem.getGroupMemberProp().getSupervisor())) {
                            supervisorList.add(groupMem.getGroupMemberProp().getSupervisor());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getCallPermission())) {
                            callPermissionList.add(groupMem.getGroupMemberProp().getCallPermission());
                        }if (!isObjectNull(groupMem.getGroupMemberProp().getVideoCallPermission())) {
                            videoCallPermissionList.add(groupMem.getGroupMemberProp().getVideoCallPermission());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsBroadcaster())) {
                            broadcasterList.add(groupMem.getGroupMemberProp().getIsBroadcaster());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsLocWatcher())) {
                            locWatcherList.add(groupMem.getGroupMemberProp().getIsLocWatcher());
                        }
                        if (!isObjectNull(groupMem.getGroupMemberProp().getIsOsmAuthorized())) {
                            isOsmAuthorizedList.add(groupMem.getGroupMemberProp().getIsOsmAuthorized());
                        }
                    }
                }
                if (!isObjectNull(modifyUserProfieInfo.getRemoveGroupListInfo())) {
                    getIdsForValidation(GROUP_IDS, GROUP_ID,(String[]) modifyUserProfieInfo.getRemoveGroupListInfo().getGroupId(), inputMap);
                    knLogger.debug(methodName, "Duplicate check for the groupIds - ", modifyUserProfieInfo.getRemoveGroupListInfo());
                    checkDuplicate((String[])modifyUserProfieInfo.getRemoveGroupListInfo().getGroupId(), DUPLICATE_GROUP_IDS, failureList, subErrorMapper);
                }

                if(!supervisorList.isEmpty()){
                    setSupervisorValuesForValidation(ADDED_MEMBER_SUPERVISOR_LIST, supervisorList.toArray(new String[0]), inputMap);
                }
                if(!broadcasterList.isEmpty()){
                    setBroadcasterValuesForValidation(BROADCASTER_LIST, broadcasterList.toArray(new String[0]), inputMap);
                }
                if(!locWatcherList.isEmpty()){
                    setLocWatcherValuesForValidation(ADDED_MEMBER_LOCWATCHER_LIST, locWatcherList.toArray(new String[0]), inputMap);
                }
                if(!callPermissionList.isEmpty()){
                    setCallPermissionValuesForValidation(CALL_PERMISSION_LIST, callPermissionList, inputMap);
                }if(!videoCallPermissionList.isEmpty()){
                    setVideoCallPermissionValuesForValidation("videoCallPermissionList", videoCallPermissionList, inputMap);
                }
                if(!isOsmAuthorizedList.isEmpty()) {
                    setIsOsmAuthorizeValuesForValidation(KnCorpServiceConstants.OSM_AUTHORIZE_LIST,isOsmAuthorizedList,inputMap);
                }
                //emergency config validation
                KnEmergencyConfig subsEmergencyAttributes = modifyUserProfieInfo.getEmergencyConfig();
                if (!isObjectNull(subsEmergencyAttributes)) {
                    upmEmergencyConfigValidation(inputMap, failureList, subsEmergencyAttributes);
                }
                if (null != subsEmergencyAttributes && null != subsEmergencyAttributes.getEmergConfigTimer()) {
                    inputMap.put(EMERGENCY_CONFIG_TIMER, subsEmergencyAttributes.getEmergConfigTimer());
                }

                KnTargetMdnPermList targetMdnPermList = null;
                if(!isObjectNull(modifyUserProfieInfo.getAddTargetMdnPerms())
                        ||!isObjectNull(modifyUserProfieInfo.getModifyTargetMdnPerms())
                        ||!isObjectNull(modifyUserProfieInfo.getRemoveTargetMdnPerms())) {
                    targetMdnPermList = new KnTargetMdnPermList();
                    targetMdnPermList.setTargetMdnPerms(resPopulationUtil.targetMdnPermArray(modifyUserProfieInfo.getAddTargetMdnPerms()));
                    targetMdnPermList.setTargetMdnPerms(resPopulationUtil.targetMdnPermArray(modifyUserProfieInfo.getModifyTargetMdnPerms()));
                    targetMdnPermList.setTargetMdnPerms(resPopulationUtil.targetMdnPermArray(modifyUserProfieInfo.getRemoveTargetMdnPerms()));

                    knLogger.debug(methodName, "Target Member MCPTT Permission list: ", targetMdnPermList);
                    normaliseTargetMdnsForUPM(MDN_LIST, null,modifyUserProfieInfo, inputMap, normalizer, failureList, subErrorMapper);
                    //noinspection unchecked
                    if (isObjectNull(targetMdnPermList) || (isObjectNull(targetMdnPermList.getTargetMdnPerms()) || targetMdnPermList.getTargetMdnPerms().length <= 0)) {
                        KnFailure failure = formSubErrorForIds(EMPTY_TARGET_LIST, subErrorMapper, null);
                        failureList.add(failure);
                    }
                    //Check for duplicates values passed in the request.
                    knLogger.debug(methodName, "Duplicate check for the targetList - ", targetMdnPermList);
                    //Duplicate of mdn passed to be added
                    String[] contacts = convertTargetListToStringToArray(targetMdnPermList);
                    checkDuplicate(contacts, DULPICATE_TARGET_MDN_LIST, failureList, subErrorMapper);
                }
            } else {
                knLogger.error(methodName, "userProfieInfo field in the request is NUll");
                List<String> inputParameters = new ArrayList<>();
                inputParameters.add("modifyUserProfileInfo");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            if (sharingEnabled != null) {
                inputMap.put(UPM_SHARING_ENABLED, sharingEnabled);
            }
            if (!isObjectNull(addedSharedCorpList) || !isObjectNull(removedSharedCorpList)) {
                ArrayList<String> corpids = new ArrayList<>();
                if(addedSharedCorpList!=null)corpids.addAll(addedSharedCorpList);
                if(removedSharedCorpList!=null)corpids.addAll(removedSharedCorpList);
                String[] sharedCorpIds = corpids.toArray(new String[corpids.size()]);
                getIdsForValidation(CROP_IDS, CORPID, sharedCorpIds, inputMap);
                knLogger.debug(methodName, "Duplicate check for the sharedCorpIds - ", sharedCorpIds);
                checkDuplicate(sharedCorpIds, DUPLICATE_CORP_IDS, failureList, subErrorMapper);
            }



            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for updateUserProfile - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), userProfieId,
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to modify user profile.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName," User is authorized to modify user profile with userId: ",userId);
                response = userProfileXDMDelegator.updateUserProfile(txnInfo, authInfo, inContextIdInfo,
                        corpId,userProfieId ,modifyUserProfieInfo, hierarchyInterfaceType
                        ,addedOwnerIdList,removedOwnerIdList,sharingEnabled,addedSharedCorpList,removedSharedCorpList, videoPermission);
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_USER_PROFILE_REQ_SUCC);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if ((response.getCode().equals(KnCorpServiceConstants.SUCCESS))||(response.getCode().equals(KnCorpServiceConstants.REQUEST_ACCEPTED))) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    private void upmEmergencyConfigValidation(Map<String, Object> inputMap, Collection<KnFailure> failureList, KnEmergencyConfig subsEmergencyAttributes) throws KnCorpValidationException {
        if (!EMERGENCY_INITIATE_DISABLED.equals(subsEmergencyAttributes.getEmergInitPermission())) {
            if (!isObjectNull(subsEmergencyAttributes.getEmergDestAttributes())&&
                    !StringUtils.isEmpty(subsEmergencyAttributes.getEmergDestAttributes())) {
                Set<KnEmergencyDestinationAttributes> emergencyDestAttributes = subsEmergencyAttributes.getEmergDestAttributes();
                List<String> destAttributeCategoryList = new ArrayList<>();
                List<String> destAttributeTypeList = new ArrayList<>();
                List<String> destAttributeUriList = new ArrayList<>();

                String[] destinations = new String[2];
                int i=0;
                for(KnEmergencyDestinationAttributes emgDestAttr:emergencyDestAttributes){
                    if (!isObjectNull(emgDestAttr.getDestAttributeCategory())) {
                        destAttributeCategoryList.add(emgDestAttr.getDestAttributeCategory());
                    }
                    if (!isObjectNull(emgDestAttr.getDestAttributeType())) {
                        destAttributeTypeList.add(emgDestAttr.getDestAttributeType());
                    }
                    if (!isObjectNull(emgDestAttr.getDestAttributeUri())) {
                        destAttributeUriList.add(emgDestAttr.getDestAttributeUri());
                    }
                    destinations[i]=emgDestAttr.getDestAttributeUri();
                    i++;

                }
                if(!destAttributeUriList.isEmpty()){
                    listValuesForValidation(DEST_ATTRIBUTE_URI_LIST, destAttributeUriList.toArray(new String[0]), inputMap,DEST_ATTRIBUTE_URI);
                }
                if(!destAttributeCategoryList.isEmpty()){
                    listValuesForValidation(DEST_ATTRIBUTE_CATEGORY_LIST, destAttributeCategoryList.toArray(new String[0]), inputMap,DEST_ATTRIBUTE_CATEGORY);
                }
                if(!destAttributeTypeList.isEmpty()){
                    listValuesForValidation(DEST_ATTRIBUTE_TYPE_LIST, destAttributeTypeList.toArray(new String[0]), inputMap,DEST_ATTRIBUTE_TYPE);
                }
                checkDuplicate(destinations, DUPLICATE_DESTINATIONS_ATTRIBUTE_URI, failureList, subErrorMapper);
            } else {
                Collection<String> inputParameters = new ArrayList<>();
                inputParameters.add(EMPTY_EMERGENCY_DEST_ATTRIBUTES);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
        }
        if (!isObjectNull(subsEmergencyAttributes.getEmergDestType())) {
            inputMap.put(EMERGENCY_DESTINATION_TYPE, subsEmergencyAttributes.getEmergDestType());
        }
        if (!isObjectNull(subsEmergencyAttributes.getEmergInitPermission())) {
            inputMap.put(EMERGENCY_INITIATE_PERMISSION, subsEmergencyAttributes.getEmergInitPermission());
        }
        if (!isObjectNull(subsEmergencyAttributes.getEmergOriginBitSet())) {
            inputMap.put(EMERGENCY_ORIGINATOR_BITSET, subsEmergencyAttributes.getEmergOriginBitSet());
        }
        if (!isObjectNull(subsEmergencyAttributes.getEmergTermBitSet())) {
            inputMap.put(EMERGENCY_TERMINATOR_BITSET, subsEmergencyAttributes.getEmergTermBitSet());
        }
        if (!isObjectNull(subsEmergencyAttributes.getEmergLMRBehavior())) {
            inputMap.put(EMERGENCY_LMR_BEHAVUOR, subsEmergencyAttributes.getEmergLMRBehavior());
        }
        if (!EMERGENCY_INITIATE_DISABLED.equals(subsEmergencyAttributes.getEmergInitPermission())) {
            inputMap.put(EMERGENCY_CALL_TYPE, subsEmergencyAttributes.getEmergCallType());
            inputMap.put(EMERGENCY_CANCEL_PERMISSION, subsEmergencyAttributes.getEmergCancelPermission());
        }
    }

    @Override
    public KnStatusInfo deleteUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                          String corpId, String userProfieId) {
        final String methodName = "deleteUserProfile()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setProfileId(userProfieId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.updateUserProfile.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_DELETE_USER_PROFILE_REQ);
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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
            //setting var for validation
            inputMap.put(CORPID, corpId);
            inputMap.put(PROFILE_ID, userProfieId);
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for deleteUserProfile - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), userProfieId,
                        KnAuthServiceConstants.Operation_Type.DELETE.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to delete user profile.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName," User is authorized to delete user profile with userId: ",userId);
                response = userProfileXDMDelegator.deleteUserProfile(txnInfo, authInfo, inContextIdInfo,
                        corpId, userProfieId, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_DELETE_USER_PROFILE_REQ_SUCC);
                    // Use utility method to create deleteEntityList request
                    List<KnResouceInfo> knResouceInfoList = new ArrayList<>();
                    KnResouceInfo resouceInfo = new KnResouceInfo();
                    resouceInfo.setResourceType(KnAuthServiceConstants.Entity_Type.USER_PROFILE.value());
                    resouceInfo.setResourceId(userProfieId);
                    knResouceInfoList.add(resouceInfo);
                    KnAuthSdkReq authSdkReq = new KnAuthSdkReq();
                    authSdkReq.setCorpId(corpId);
                    authSdkReq.setResouceList(knResouceInfoList);
                    try {
                        authZClientUtil.deleteEntityList(authSdkReq, txnInfo, headers);
                        knLogger.debug(methodName, "AuthZ: Successfully removed user profile ", userProfieId, " from AuthZ");
                    } catch (Exception e) {
                        knLogger.error(methodName, "AuthZ: Failed to remove user profile from AuthZ (non-blocking): ", e);
                    }
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

     @Override
	 public ICorpResponseDTO getUserProfileDetails(KnTransactionInfo txnInfo,KnAuthInfo authInfo,Map<String, String> headerMap, String corpId, String profileId,
                                            KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getUserProfileDetails(Map<String, String>,String, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getUserProfileDetails";
        //creating instance of reqDTO and setting corpid,groupid
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setProfileId(profileId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.getUserProfileDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
         knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
         KnGeneralUtil.headerPopulate(reqDTO, headerMap);
         long latency = 0;
         long requestTime = System.currentTimeMillis();
         audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                 KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO userProfileDetails;

        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            userProfileDetails = new KnJsonUserProfileDetailsResponse();
        } else {
            userProfileDetails = new KnUserProfileDetailsResponse();
        }
         knLogger.debug(methodName, "--->userProfileDetails - ", userProfileDetails);
        Map<String, Object> inputMap = new HashMap<String, Object>();
         KnStatisticsManagerImpl.getInstance()
                 .increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILE_REQ1);
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "Profile Id passed is  - ", profileId);
            inputMap.put(PROFILE_ID, profileId);

            //setting custom parameters for validation if it is not null
            /*String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }*/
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

            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getUserProfileDetails - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) userProfileDetails, errorMapper);
                    return userProfileDetails;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), profileId,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to get user profile details.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) userProfileDetails, errorMapper);
                    return userProfileDetails;
                }
                knLogger.debug(methodName," User is authorized to get user profile details with userId: ",userId);

                knLogger.debug(methodName, "Before call to the delegator to getGroupdetails.");
                userProfileDetails = userProfileXDMDelegator.getUserProfileDetails(txnInfo, authInfo, corpId, profileId, inContextIdInfo,
                        hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getUserProfileDetails.",
                        " Result Ontained i.e userProfileDetails - ", userProfileDetails);
                setServiceError(subErrorMapper, (KnStatusInfo) userProfileDetails);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getUserProfileDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) userProfileDetails, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", userProfileDetails);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getUserProfileDetails :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) userProfileDetails, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getUserProfileDetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) userProfileDetails, errorMapper);

        } finally {
            if (((KnStatusInfo) userProfileDetails).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance()
                        .increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILE_REQ1_SUCC);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);

            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) userProfileDetails).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return userProfileDetails;
    }

	@Override
    public ICorpResponseDTO getUserProfileList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                           KnInContextIdInfo inContextIdInfo, String startIndex,String fetchSize,KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getUserProfileList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getUserProfileList";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.getUserProfileList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
               KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO userProfileList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            userProfileList = new KnJsonUserProfileList();
        } else {
            userProfileList = new KnUserProfileList();
        }
        knLogger.debug(methodName, "--->userProfileList - ", userProfileList);
        Map<String, Object> inputMap = new HashMap<String, Object>();
        //KnStatusInfo statusInfo;

        try {
            KnStatisticsManagerImpl.getInstance()
                    .increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILE_LIST_REQ);
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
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

            if(startIndex==null)
            {
                startIndex=ZERO;
            }
            if(fetchSize==null)
            {
                fetchSize=FIFTY;
            }
            inputMap.put(START_INDEX, startIndex);
            inputMap.put(CORPID, corpId);
            inputMap.put(FETCH_SIZE_200, fetchSize);

            //setting custom parameters for validation if it is not null

            // Based on this (customApiCall) int value, Delegator will decide which API to call (custom or product)
            // 0 - Product API call, 1 - Custom API call
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(KnConstants.HIERARCHY_TYPE.HIERARCHY))
                customApiCall = 1;

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        // customApiCall = 1;
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        /*String masterListVersionId = txnInfo.getMasterListVersionId();
                        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                        inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);*/
                    }
                }
            }

            // Track hierarchyId if idType=3 so the delegator can pass it to XDM
            String hierarchyId = null;
            boolean isHierarchyIdPassed = false;
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                        // idType=3: inContextIdList[0] is hierarchyId
                        // Validate hierarchyId, skip ID_TYPE and inContextIdList validation
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            hierarchyId = inContextIdList.getValue()[0];
                            isHierarchyIdPassed = true;
                            knLogger.debug(methodName, "idType=3: hierarchyId extracted for validation - ", hierarchyId);
                            inputMap.put(HIERARCHYID, hierarchyId);
                            // No ID_TYPE or inContextIdList validation for idType=3
                        } else {
                            knLogger.debug(methodName, "idType=3 but inContextIdList is empty, no hierarchyId to validate");
                        }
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
                    knLogger.error(methodName, "Authentication failed for getUserProfileList - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) userProfileList, errorMapper);
                    return userProfileList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), null,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to get user profile list.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) userProfileList, errorMapper);
                    return userProfileList;
                }
                knLogger.debug(methodName," User is authorized to get user profile list with userId: ",userId);

                knLogger.debug(methodName, "Before call to the delegator to getUserProfileList.");
                userProfileList = userProfileXDMDelegator.getUserProfileList(txnInfo, authInfo, corpId, inContextIdInfo, customApiCall,startIndex,fetchSize,
                        hierarchyInterfaceType, intfType, hierarchyId);
                knLogger.debug(methodName, "After call to the delegator to getUserProfileList.",
                        " Result Ontained i.e userProfileList - ", userProfileList);
                setServiceError(subErrorMapper, (KnStatusInfo) userProfileList);
                KnStatisticsManagerImpl.getInstance()
                        .increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILE_LIST_REQ_SUCC);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getUserProfileList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) userProfileList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", userProfileList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getUserProfileList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) userProfileList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getUserProfileList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) userProfileList, errorMapper);

        } finally {
            if (((KnStatusInfo) userProfileList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) userProfileList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return userProfileList;
    }

    @Override
    public KnStatusInfo assignUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,KnInContextIdInfo inContextIdInfo, String corpId,String mdn,String isDefaultProfile,String callBackUri,String userProfileId) {
        final String methodName = "assignUserProfile()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.assignUserProfile.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_ASSIGN_USER_PROFILE_REQ);
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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
            //setting var for validation
            inputMap.put(CORPID, corpId);
            inputMap.put(MDN,mdn);
            inputMap.put(PROFILE_ID,userProfileId);
            if(isDefaultProfile!=null)
            inputMap.put(IS_DEFAULT_PROFILE,isDefaultProfile);

            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for assignUserProfile - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                List<KnResouceInfo> resouceInfoList = new ArrayList<>();
                resouceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(),
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(),userProfileId,null));
                resouceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.PTT_SUBSCRIBER.value(),
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(),mdn,null));
                KnAuthSdkReq checkBulkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId,
                        corpId,resouceInfoList);
                if (!authZClientUtil.checkBulkPermission(checkBulkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized for assignUserProfile.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName," User is authorized for assignUserProfile with userId: ",userId);

                response = userProfileXDMDelegator.assignUserProfile(txnInfo,authInfo,inContextIdInfo,corpId,
                        mdn,isDefaultProfile,callBackUri,userProfileId, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_ASSIGN_USER_PROFILE_REQ_SUCC);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if ((response.getCode().equals(KnCorpServiceConstants.SUCCESS))
                    || (response.getCode().equals(KnCorpServiceConstants.REQUEST_ACCEPTED))) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point ",response);
        }
        return response;
    }


    @Override
    public KnStatusInfo unassignUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                            String corpId,String mdn,String isDefaultProfile,String callBackUri,String userProfileId) {
        final String methodName = "unassignUserProfile()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.getUserProfileList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_UNASSIGN_USER_PROFILE_REQ);
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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
            //setting var for validation
            inputMap.put(CORPID, corpId);
            inputMap.put(MDN,mdn);
            inputMap.put(PROFILE_ID,userProfileId);
            inputMap.put(IS_DEFAULT_PROFILE,isDefaultProfile);

            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for unAssignUserProfile - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                List<KnResouceInfo> resouceInfoList = new ArrayList<>();
                resouceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(),
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(),userProfileId,null));
                resouceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.PTT_SUBSCRIBER.value(),
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(),mdn,null));
                KnAuthSdkReq checkBulkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId,
                        corpId,resouceInfoList);
                if (!authZClientUtil.checkBulkPermission(checkBulkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized for unAssignUserProfile.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName," User is authorized for unAssignUserProfile with userId: ",userId);

                response = userProfileXDMDelegator.unassignUserProfile(txnInfo,authInfo,inContextIdInfo,corpId,
                        mdn,isDefaultProfile,callBackUri,userProfileId, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_UNASSIGN_USER_PROFILE_REQ_SUCC);
                }
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        }catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }
	
	@Override
    public ICorpResponseDTO getUserProfileListByName(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
                                                     Map<String, String> headerMap, String corpId, String userProfileName, KnInContextIdInfo inContextIdInfo,
                                                     String startIndex, String fetchSize, String isCaseSensitiveSearch, INTERFACE_TYPE intfType) {
        final String methodName = "getUserProfileListByName(KnTransactionInfo, KnAuthInfo, String, String, String,String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getUserProfileListByName";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setProfileName(userProfileName);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.getUserProfileListByName.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUB_USER_PROFILE_LIST_REQ);
        ICorpResponseDTO userProfileListByName;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
        	userProfileListByName = new KnJsonUserProfileList();
        } else {
        	userProfileListByName = new KnUserProfileList();
        }
        knLogger.debug(methodName, "--->userProfileListByName - ", userProfileListByName);
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            if(startIndex==null)
            {
            	startIndex=ZERO;
            }
            if(fetchSize==null)
            {
            	fetchSize=FIFTY;
            }
            inputMap.put(CORPID, corpId);
            inputMap.put(USER_PROFILE_NAME, userProfileName);
            inputMap.put(START_INDEX, startIndex);
            inputMap.put(FETCH_SIZE_200, fetchSize);

            //setting custom parameters for validation if it is not null

            // Based on this (customApiCall) int value, Delegator will decide which API to call (custom or product)
            // 0 - Product API call, 1 - Custom API call
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(KnConstants.HIERARCHY_TYPE.HIERARCHY))
                customApiCall = 1;

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        // customApiCall = 1;
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        /*String masterListVersionId = txnInfo.getMasterListVersionId();
                        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                        inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);*/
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
                    knLogger.error(methodName, "Authentication failed for getUserProfileListByName - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) userProfileListByName, errorMapper);
                    return userProfileListByName;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), null,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getUserProfileListByName.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) userProfileListByName, errorMapper);
                    return userProfileListByName;
                }
                knLogger.debug(methodName," User is authorized to getUserProfileListByName with userId: ",userId);

                knLogger.debug(methodName, "Before call to the delegator to userProfileListByName.");
                userProfileListByName = userProfileXDMDelegator.getUserProfileListByName(txnInfo, authInfo, corpId,
                        userProfileName, inContextIdInfo, customApiCall, startIndex, fetchSize, hierarchyInterfaceType, isCaseSensitiveSearch, intfType);
                knLogger.debug(methodName, "After call to the delegator to getUserProfileListByName.",
                        " Result Ontained i.e userProfileListByName - ", userProfileListByName);
                setServiceError(subErrorMapper, (KnStatusInfo) userProfileListByName);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getUserProfileListByName :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) userProfileListByName, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", userProfileListByName);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getUserProfileListByName :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) userProfileListByName, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getUserProfileListByName - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) userProfileListByName, errorMapper);

        } finally {
            if (((KnStatusInfo) userProfileListByName).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance()
                        .increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUB_USER_PROFILE_LIST_SUCC);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) userProfileListByName).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return userProfileListByName;
    }
	@Override
	public ICorpResponseDTO getSubscriberUserProfileList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headerMap, String corpId, String mdn, KnInContextIdInfo inContextIdInfo,
			INTERFACE_TYPE intfType) {
        final String methodName = "getSubscriberUserProfileList(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubscriberUserProfileList";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.getSubscriberUserProfileList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUB_USER_PROFILE_LIST_REQ);
        ICorpResponseDTO subscriberUserProfileList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
        	subscriberUserProfileList = new KnJsonSubscriberUserProfileListResponse();
        } else {
        	subscriberUserProfileList = new KnSubscriberUserProfileListResponse();
        }
        knLogger.debug(methodName, "--->subscriberUserProfileList - ", subscriberUserProfileList);
        Map<String, Object> inputMap = new HashMap<String, Object>();
        //KnStatusInfo statusInfo;

        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "MDN passed is  - ", KnGDPRTemplate.mdn(mdn));
            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(mdn));
                if (!isNullOrEmpty(mdn)) {
                    mdn = normalizer.normalizeMdn(mdn);
                }
            }

            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(mdn));
            inputMap.put(CORPID, corpId);
            inputMap.put(MDN, mdn);

            //setting custom parameters for validation if it is not null

            // Based on this (customApiCall) int value, Delegator will decide which API to call (custom or product)
            // 0 - Product API call, 1 - Custom API call
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(KnConstants.HIERARCHY_TYPE.HIERARCHY))
                customApiCall = 1;

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        // customApiCall = 1;
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        /*String masterListVersionId = txnInfo.getMasterListVersionId();
                        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                        inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);*/
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getSubscriberUserProfileList - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) subscriberUserProfileList, errorMapper);
                    return subscriberUserProfileList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), mdn,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getSubscriberUserProfileList.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) subscriberUserProfileList, errorMapper);
                    return subscriberUserProfileList;
                }
                knLogger.debug(methodName," User is authorized to getSubscriberUserProfileList with userId: ",userId);

                knLogger.debug(methodName, "After validating data.Data provided is valid");

                knLogger.debug(methodName, "Before call to the delegator to getSubscriberUserProfileList.");
                subscriberUserProfileList = userProfileXDMDelegator.getSubscriberUserProfileList(txnInfo, authInfo, corpId,
						mdn, inContextIdInfo, customApiCall,hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getSubscriberUserProfileList.",
                        " Result Ontained i.e userProfileListByName - ", subscriberUserProfileList);
                setServiceError(subErrorMapper, (KnStatusInfo) subscriberUserProfileList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscriberUserProfileList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) subscriberUserProfileList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", subscriberUserProfileList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscriberUserProfileList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) subscriberUserProfileList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubscriberUserProfileList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) subscriberUserProfileList, errorMapper);

        } finally {
            if (((KnStatusInfo) subscriberUserProfileList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance()
                        .increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUB_USER_PROFILE_LIST_SUCC);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) subscriberUserProfileList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return subscriberUserProfileList;
    }

    @Override
    public ICorpResponseDTO getUserProfileSubscriberList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                         String userProfileId,  String startIndex, String fetchSize,KnInContextIdInfo inContextIdInfo, INTERFACE_TYPE intfType) {
        final String methodName = "getUserProfileSubscriberList(KnTransactionInfo, KnAuthInfo, String, String,int,int, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getUserProfileSubscriberList";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.getUserProfileSubscriberList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
               KnAuditHelper.STATUS.REQUEST, "", "");
         KnStatisticsManagerImpl.getInstance()
               .increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILES_MDNS_REQ);
        ICorpResponseDTO userProfileSubscriberList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            userProfileSubscriberList = new KnJsonUserProfileSubscriberListResponse();
        } else {
            userProfileSubscriberList = new KnUserProfileSubscriberListResponse();
        }
        knLogger.debug(methodName, "--->userProfilesubScriberList - ", userProfileSubscriberList);
        Map<String, Object> inputMap = new HashMap<String, Object>();
        //KnStatusInfo statusInfo;

        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                    KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "UserProfileId passed is  - ", userProfileId);

            if(startIndex==null)
            {
                startIndex=ONE;
            }
            if(fetchSize==null)
            {
                fetchSize=HUNDRED;
            }

            inputMap.put(START_INDEX, startIndex);
            inputMap.put(FETCH_SIZE_200, fetchSize);

            inputMap.put(CORPID, corpId);
            inputMap.put(PROFILE_ID, userProfileId);

            //setting custom parameters for validation if it is not null

            // Based on this (customApiCall) int value, Delegator will decide which API to call (custom or product)
            // 0 - Product API call, 1 - Custom API call
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(KnConstants.HIERARCHY_TYPE.HIERARCHY))
                customApiCall = 1;

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        // customApiCall = 1;
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        /*String masterListVersionId = txnInfo.getMasterListVersionId();
                        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                        inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);*/
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getUserProfileSubscriberList - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) userProfileSubscriberList, errorMapper);
                    return userProfileSubscriberList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," User id fetched from header for AuthZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), userProfileId,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getUserProfileSubscriberList.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) userProfileSubscriberList, errorMapper);
                    return userProfileSubscriberList;
                }
                knLogger.debug(methodName," User is authorized to getUserProfileSubscriberList with userId: ",userId);

                knLogger.debug(methodName, "After validating data.Data provided is valid");

                knLogger.debug(methodName, "Before call to the delegator to getUserProfileSubscriberList.");
                userProfileSubscriberList = userProfileXDMDelegator.getUserProfileSubscriberList(txnInfo, authInfo, corpId,
                        userProfileId,startIndex,fetchSize,inContextIdInfo, customApiCall, hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getUserProfileSubscriberList.",
                        " Result Obtained  - ", userProfileSubscriberList);
                setServiceError(subErrorMapper, (KnStatusInfo) userProfileSubscriberList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getUserProfileSubscriberList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) userProfileSubscriberList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", userProfileSubscriberList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException occurred in getUserProfileSubscriberList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) userProfileSubscriberList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred while getUserProfileSubscriberList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) userProfileSubscriberList, errorMapper);

        } finally {
            if (((KnStatusInfo) userProfileSubscriberList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                 audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                         KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance()
                       .increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILES_MDNS_SUCC);
            } else {
                 audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                         KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) userProfileSubscriberList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return userProfileSubscriberList;
    }

    @Override
    public KnStatusInfo updateDefaultProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo, String corpId, String userProfileId, String mdn, String isDefaultProfile, INTERFACE_TYPE intfType) {
        final String methodName = "updateDefaultProfile()";

        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.updateDefaultUserProfile.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);

        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
       // KnStatisticsManagerImpl.getInstance()
         //       .increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILES_MDNS_REQ);
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(KnConstants.HIERARCHY_TYPE.HIERARCHY))
                customApiCall = 1;

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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
            //setting var for validation
            knLogger.debug(methodName, "MDN passed is  - ", KnGDPRTemplate.mdn(mdn));
            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(mdn));
                if (!isNullOrEmpty(mdn)) {
                    mdn = normalizer.normalizeMdn(mdn);
                }
            }

            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(mdn));
            inputMap.put(CORPID, corpId);
            inputMap.put(PROFILE_ID, userProfileId);
            inputMap.put(MDN, mdn);

            inputMap.put(IS_DEFAULT_PROFILE,isDefaultProfile);

            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");


            if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for updateDefaultProfile - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName, " user id fetched from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.USER_PROFILE.value(), userProfileId,
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to update default profile for profileId: ", userProfileId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName, " User is authorized to update default profile with user id -> ", userId);
                response = userProfileXDMDelegator.updateDefaultProfile(txnInfo,authInfo,inContextIdInfo,corpId,
                        userProfileId,mdn,isDefaultProfile,customApiCall,hierarchyInterfaceType,intfType);
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + response);
                //if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                  //  KnStatisticsManagerImpl.getInstance()
                    //        .increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILES_MDNS_SUCC);
                //}
                setServiceError(subErrorMapper, response);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public KnStatusInfo getAsyncOpStatusRequest(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, KnJsonInContextIdInfo inContextIdInfo, String corpId, KnJsonCorpGetAsyncOpStatusRequest getAsyncOpStatusRequest) {
        String methodName="getAsyncOpStatusRequest";
        knLogger.info(methodName, "ENTRY");
        KnAssyncOpStatus response = new KnAssyncOpStatus();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        // reqDTO.setProfileId(profileId);
        reqDTO.setEventType(KnAuditConstant.USER_PROFILE_MGMT_TYPE.getAsyncOpStatus.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.USER_PROFILE_MGMT.value());
        knLogger.debug(methodName, "ENTRY--->   reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance()
                .increment(KnOMConstants.WPT_POCCORP_NUM_GET_ASYNC_OPERATION_STATUS_REQ);
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);

            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    inputMap.put(ID_TYPE, idType);
                    KnJsonStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                            && (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }
            inputMap.put(CORPID,getAsyncOpStatusRequest.getCorpId());

            List<String> upmTxnInputList = getAsyncOpStatusRequest.getTxnList();
            if(upmTxnInputList!=null && !upmTxnInputList.isEmpty()){
                //Duplicate check for txnId list
                if(upmTxnInputList.size()>TXNID_MAX_LIST) {
                    knLogger.error(methodName, "Input TxnList Exceeding limit");
                    List<String> inputParameters = new ArrayList<>();
                    inputParameters.add("txnList");
                    KnFailure failure = formSubErrorForIds(TXNID_MAX_LIST_EXCEEDED, subErrorMapper, inputParameters);
                    failureList.add(failure);

                }else{
                    String[] tnxIds = upmTxnInputList.toArray(new String[upmTxnInputList.size()]);
                    checkDuplicate(tnxIds, DULPICATES_TXNID, failureList, subErrorMapper);
                    List<Map<String, String>> txnIdListMap = new ArrayList<>();
                    for (String txnId : upmTxnInputList) {
                        Map<String, String> txnIdMap = new HashMap<>();
                        txnIdMap.put(TXN_ID, txnId);
                        txnIdListMap.add(txnIdMap);
                    }
                    inputMap.put(ADDED_TXN_LIST, txnIdListMap);
                }
            }else {
                knLogger.error(methodName, "Input TxnList is Empty");
                List<String> inputParameters = new ArrayList<>();
                inputParameters.add("txnList");
                KnFailure failure = formSubErrorForIds(EMPTY_TXNID_LIST, subErrorMapper, inputParameters);
                failureList.add(failure);
            }


            knLogger.debug(methodName, "Before validating data.Validator Object - ", inputMap);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");

            if (failureList.isEmpty()) {
                response = userProfileXDMDelegator.getAsyncOpStatusRequest(txnInfo, authInfo, inContextIdInfo,
                        corpId,getAsyncOpStatusRequest);
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    KnStatisticsManagerImpl.getInstance()
                            .increment(KnOMConstants.WPT_POCCORP_NUM_GET_ASYNC_OPERATION_STATUS_REQ_SUCCESS);
                }
                setServiceError(subErrorMapper, response);

            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, response);
                setFailureListInStatus(response, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
            setServiceError(e.getErrorCode(), response, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }


}
