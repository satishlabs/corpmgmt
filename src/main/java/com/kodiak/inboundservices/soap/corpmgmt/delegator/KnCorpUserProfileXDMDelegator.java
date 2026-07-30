/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.delegator;
import com.kodiak.common.commdto.common.KnUserEmergencyAttributes;
import com.kodiak.common.commdto.common.KnXDMCorpUserProfileDTO;
import com.kodiak.common.commdto.common.KnXDMGroupListInfoDTO;
import com.kodiak.common.commdto.common.KnXDMGroupMdnInfoDTO;
import com.kodiak.common.commdto.common.KnXDMUserProfileInfoDTO;
import com.kodiak.common.commdto.common.*;
import com.kodiak.common.commdto.request.KnXDMCorpInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMCorpUserProfileRequestDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpSublistListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpUserProfileListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpUserProfileRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnEmergencyDestinationAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnAssyncOpStatus;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnTransactioInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import com.kodiak.common.commdto.common.KnCorpAsyncJobStatusInfo;

import java.util.*;
import java.util.function.Function;

import static com.kodiak.common.resources.KnConstants.EMERGENCY_INIT_NOT_MODIFIED;
import static com.kodiak.common.resources.KnConstants.ENABLED;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

public class KnCorpUserProfileXDMDelegator {


    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpUserProfileXDMDelegator.class);

    private KnCorpServiceError errorMapperUtil;
    private KnCorpDelegatorUtil util;
    private KnReqResPopulationUtil resPopulationUtil;
    KnQueuInfo xdmCORPQueueInfo = null;
    KnQueuInfo xdmCORPWriteQueueInfo = null;

    public KnCorpUserProfileXDMDelegator() {
    }

    public KnCorpUserProfileXDMDelegator(KnCorpServiceError errorMapper) {
        String methodName = "KnCorpUserProfileXDMDelegator()";
        try {
            xdmCORPQueueInfo = KnMicroServiceUtil.getRmqQDetails(KnXDMConfigLoader.getXDM_CORP_1_QUEUE_INFO())
                    .getQueueInfo()
                    .stream()
                    .filter(e -> e.getQueuename().equalsIgnoreCase(XDMCORPQ))
                    .findFirst()
                    .orElse(null);
            xdmCORPWriteQueueInfo = KnMicroServiceUtil.getRmqQDetails(KnXDMConfigLoader.getXDM_CORP_1_QUEUE_INFO())
                    .getQueueInfo()
                    .stream()
                    .filter(e -> e.getQueuename().equalsIgnoreCase(XDMCORPWriteQ))
                    .findFirst()
                    .orElse(null);
            KnGeneralUtil.init(xdmCORPQueueInfo.getBinding_key(), com.kodiak.common.util.KnXDMConfigLoader.getBrokerDetails());
            KnGeneralUtil.init(xdmCORPWriteQueueInfo.getBinding_key(), com.kodiak.common.util.KnXDMConfigLoader.getBrokerDetails());
            this.errorMapperUtil = errorMapper;
            util = new KnCorpDelegatorUtil(errorMapperUtil);
            resPopulationUtil = KnReqResPopulationUtil.getInstance();
        } catch (Exception e) {
            knLogger.fatal(methodName, new com.kodiak.common.exception.KnException("", e.getMessage(), e));
        }
    }

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param userProfieInfo
     * @param hierarchyType
     * @return
     * @throws KnCorpDelegationException
     */
    public KnStatusInfo createUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo
            inContextIdInfo, String corpId, KnUserProfileInfo userProfieInfo
            , KnConstants.HIERARCHY_TYPE hierarchyType,List<String> ownerIdList
    ,String sharingEnabled,List<String> userProfileSharedCorpList, String hierarchyId)throws KnCorpDelegationException {

        final String methodName = "createUserProfile()";
        knLogger.debug(methodName,"corpId -",corpId,"userProfieInfo -",userProfieInfo);
        KnUserProfileDetailsResponse resp = new KnUserProfileDetailsResponse();
        Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();
        KnXDMUserProfileInfoDTO xdmReqUserProfileInfo=new KnXDMUserProfileInfoDTO();
        KnXDMEmergencyConfig xdmEmergencyConfig=new KnXDMEmergencyConfig();
        Set<KnXDMEmergencyDestAttributes> xdmEmergDestAttributes=new HashSet<>();
        Set<KnXDMGroupListInfoDTO> xdmReqGroupListInfo=new HashSet<>();

        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_USER_PROFILE));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        //xdmRequest.setClientType(Integer.valueOf(authInfo.getClientInfo().getClientType()));
        xdmRequest.setETag(txnInfo.getVersionId());

        customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        //setting Userprofile in XDM req.
        xdmReqUserProfileInfo.setProfileName(userProfieInfo.getProfileName());
        if(!StringUtils.isEmpty(userProfieInfo.getContactListId())){
            xdmReqUserProfileInfo.setContactListId(userProfieInfo.getContactListId());
        }
        //setting emergency in XDM req
        KnEmergencyConfig emergencyConfig = userProfieInfo.getEmergencyConfig();
        if (emergencyConfig != null){
                //&&userProfieInfo.getEmergencyConfig().getEmergDestAttributes()!=null) {
            if (emergencyConfig.getEmergDestType() != null) {
                xdmEmergencyConfig.setEmergDestType(emergencyConfig.getEmergDestType());
            } else {
                xdmEmergencyConfig.setEmergDestType(String.valueOf(CAT_SELECTED));
            }
            if (emergencyConfig.getEmergCallType() != null) {
                xdmEmergencyConfig.setEmergCallType(emergencyConfig.getEmergCallType());
            } else {
                xdmEmergencyConfig.setEmergCallType(String.valueOf(ENABLED)); //Dummy value
            }
            if (emergencyConfig.getEmergCancelPermission() != null) {
                xdmEmergencyConfig.setEmergCancelPermission(emergencyConfig.getEmergCancelPermission());
            } else {
                xdmEmergencyConfig.setEmergCancelPermission(String.valueOf(ENABLED)); //Dummy value
            }
            if (emergencyConfig.getEmergInitPermission() != null) {
                xdmEmergencyConfig.setEmergInitPermission(emergencyConfig.getEmergInitPermission());
            } else {
                xdmEmergencyConfig.setEmergInitPermission(String.valueOf(EMERGENCY_INIT_NOT_MODIFIED));
            }
            if (emergencyConfig.getEmergOriginBitSet() != null) {
                xdmEmergencyConfig.setEmergOriginBitSet(emergencyConfig.getEmergOriginBitSet());
            }
            if (emergencyConfig.getEmergTermBitSet() != null) {
                xdmEmergencyConfig.setEmergTermBitSet(emergencyConfig.getEmergTermBitSet());
            }
            if (emergencyConfig.getEmergLMRBehavior() != null) {
                xdmEmergencyConfig.setEmergLMRBehavior(emergencyConfig.getEmergLMRBehavior());
            }
            if(emergencyConfig.getEmergDestAttributes()!=null){
                for(KnEmergencyDestinationAttributes destAttr:emergencyConfig.getEmergDestAttributes()){
                    xdmEmergDestAttributes.add(new KnXDMEmergencyDestAttributes(destAttr.getDestAttributeType()
                            ,destAttr.getDestAttributeUri(),destAttr.getDestAttributeCategory()));
                }
                xdmEmergencyConfig.setEmergDestAttributes(xdmEmergDestAttributes);
            }
            if (null != emergencyConfig.getEmergConfigTimer()) {
                xdmEmergencyConfig.setEmergConfigTimer(emergencyConfig.getEmergConfigTimer());
            }
        }
        xdmReqUserProfileInfo.setEmergencyAttributes(xdmEmergencyConfig);
        //setting groupInfo in XDM req
        if(!StringUtils.isEmpty(userProfieInfo.getGroupListInfo())){
            for(KnCorpGroupListInfo groupList:userProfieInfo.getGroupListInfo()){
                xdmReqGroupListInfo.add(new KnXDMGroupListInfoDTO()
                        .setGroupId(groupList.getGroupId())
                        .setZoneId(groupList.getZoneId())
                        .setPriority(groupList.getPriority())
                        .setChannelId(groupList.getChannelId())
                        .setGroupMemProp(transformGroupMemProp.apply(groupList.getGroupMemberProp())));
            }
        }
        xdmReqUserProfileInfo.setGroupListInfo(xdmReqGroupListInfo);
        //UPMFS
        if(userProfieInfo.getUserProfileFS()!=null){
            xdmReqUserProfileInfo.setUserProfileFS(resPopulationUtil.upmFsCommDtoConverter(userProfieInfo.getUserProfileFS()));
        }

        Collection<KnTargetMdnPermissionBitInfo> targetMdnPermissionBitInfos = new ArrayList<KnTargetMdnPermissionBitInfo>();
        KnMdnPerm[] targetMdnPerms = resPopulationUtil.targetMdnPermArray(userProfieInfo.getTargetMdnPerms());
        if (targetMdnPerms != null) {
            for (KnMdnPerm targetMdn : targetMdnPerms) {
                KnTargetMdnPermissionBitInfo targetMdnPermissionBitInfo = new KnTargetMdnPermissionBitInfo();
                targetMdnPermissionBitInfo.setMdn(targetMdn.getMdn());
                if (targetMdn.getAmbientListening() != null && !targetMdn.getAmbientListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setAmbientListening(Integer.valueOf(targetMdn.getAmbientListening()));
                }
                if (targetMdn.getDiscreteListening() != null && !targetMdn.getDiscreteListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setDiscreteListening(Integer.valueOf(targetMdn.getDiscreteListening()));
                }
                if (targetMdn.getUserCheck() != null && !targetMdn.getUserCheck().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserCheck(Integer.valueOf(targetMdn.getUserCheck()));
                }
                if (targetMdn.getUserEnable() != null && !targetMdn.getUserEnable().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserEnable(Integer.valueOf(targetMdn.getUserEnable()));
                }
                if (targetMdn.getRemoteEmergencyPermission() != null && !targetMdn.getRemoteEmergencyPermission().isEmpty()) {
                    targetMdnPermissionBitInfo.setEmergPermission(Integer.valueOf(targetMdn.getRemoteEmergencyPermission()));
                }
                if (targetMdn.getMcVideoUnConfirmedPull() != null && !targetMdn.getMcVideoUnConfirmedPull().isEmpty()) {
                    targetMdnPermissionBitInfo.setMcVideoUnConfirmedPull(Integer.valueOf(targetMdn.getMcVideoUnConfirmedPull()));
                }
                targetMdnPermissionBitInfos.add(targetMdnPermissionBitInfo);
            }
        }

        xdmReqUserProfileInfo.setTargetMdnPermissionBitInfoList(targetMdnPermissionBitInfos);
        if(userProfieInfo.getTgscMode() != null){
            xdmReqUserProfileInfo.setTgscMode(userProfieInfo.getTgscMode());
        }
        xdmRequest.setOwnerIdList(ownerIdList);
        xdmRequest.setSharingEnabled(sharingEnabled);
        xdmRequest.setUserProfileSharedCorpList(userProfileSharedCorpList);
        xdmRequest.setUserProfileInfo(xdmReqUserProfileInfo);
        xdmRequest.setHierarchyId(hierarchyId);
        KnMessage respMsg;

        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            knLogger.debug(methodName,"xdmRequest -",xdmRequest);
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpUserProfileRespDTO) {
                    KnXDMCorpUserProfileRespDTO xdmResp = (KnXDMCorpUserProfileRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        KnUserProfileInfo userProfile = new KnUserProfileInfo();
                        userProfile.setUserProfileId(xdmResp.getUserProfileInfo() != null ?
                                xdmResp.getUserProfileInfo().getProfileId() : null);
                        knLogger.info(methodName,"userProfileId came in corpmgmt is : "+userProfile.getUserProfileId());
                        resp.setUserProfileInfo(userProfile);
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param userProfieId
     * @param modifyUserProfieInfo
     * @param hierarchyType
     * @return
     * @throws KnCorpDelegationException
     */
    public KnStatusInfo updateUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo
            inContextIdInfo, String corpId,String userProfieId,
                                          KnModifyUserProfileInfo modifyUserProfieInfo,
                                          KnConstants.HIERARCHY_TYPE hierarchyType,
                                          ArrayList<String> addedOwnerIdList,ArrayList<String> removedOwnerIdList,
            String sharingEnabled,ArrayList<String> addedSharedCorpList,ArrayList<String> removedSharedCorpList, String videoPermission)throws KnCorpDelegationException {

        final String methodName = "updateUserProfile()";

        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();
        KnXDMUserProfileInfoDTO xdmReqUserProfileInfo=new KnXDMUserProfileInfoDTO();
        KnXDMEmergencyConfig xdmEmergencyConfig=new KnXDMEmergencyConfig();
        Set<KnXDMEmergencyDestAttributes> xdmEmergDestAttributes=new HashSet<>();
        Set<KnXDMGroupListInfoDTO> addedXDMReqGroupListInfo=new HashSet<>();
        Set<KnXDMGroupListInfoDTO> modifedXDMReqGroupListInfo=new HashSet<>();
        Set<String> removedGroupIds=new HashSet<>();
        Collection<KnTargetMdnPermissionBitInfo> addedMdnPerms = new ArrayList<>();
        Collection<KnTargetMdnPermissionBitInfo> modifiedMdnPerms = new ArrayList<>();
        Collection<KnTargetMdnPermissionBitInfo> removedMdnPerms = new ArrayList<>();

        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPDATE_USER_PROFILE));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setUserProfileId(userProfieId);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setETag(txnInfo.getVersionId());
        xdmRequest.setTransactionId(txnInfo.getTxnId());

        customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        //setting Userprofile in XDM req.
        xdmReqUserProfileInfo.setProfileName(modifyUserProfieInfo.getProfileName());
        if(modifyUserProfieInfo.getTgscMode() != null){
            xdmReqUserProfileInfo.setTgscMode(modifyUserProfieInfo.getTgscMode());
        }
        if(modifyUserProfieInfo.getContactListId()!=null){
            xdmReqUserProfileInfo.setContactListId(modifyUserProfieInfo.getContactListId());
        }
        //setting emergency in XDM req
        KnEmergencyConfig emergencyConfig = modifyUserProfieInfo.getEmergencyConfig();
        if (emergencyConfig != null){
            //&&userProfieInfo.getEmergencyConfig().getEmergDestAttributes()!=null) {
            if (emergencyConfig.getEmergDestType() != null) {
                xdmEmergencyConfig.setEmergDestType(emergencyConfig.getEmergDestType());
            } else {
                xdmEmergencyConfig.setEmergDestType(String.valueOf(CAT_SELECTED));
            }
            if (emergencyConfig.getEmergCallType() != null) {
                xdmEmergencyConfig.setEmergCallType(emergencyConfig.getEmergCallType());
            } else {
                xdmEmergencyConfig.setEmergCallType(String.valueOf(ENABLED)); //Dummy value
            }
            if (emergencyConfig.getEmergCancelPermission() != null) {
                xdmEmergencyConfig.setEmergCancelPermission(emergencyConfig.getEmergCancelPermission());
            } else {
                xdmEmergencyConfig.setEmergCancelPermission(String.valueOf(ENABLED)); //Dummy value
            }
            if (emergencyConfig.getEmergInitPermission() != null) {
                xdmEmergencyConfig.setEmergInitPermission(emergencyConfig.getEmergInitPermission());
            } else {
                xdmEmergencyConfig.setEmergInitPermission(String.valueOf(EMERGENCY_INIT_NOT_MODIFIED));
            }
            if (emergencyConfig.getEmergOriginBitSet() != null) {
                xdmEmergencyConfig.setEmergOriginBitSet(emergencyConfig.getEmergOriginBitSet());
            }
            if (emergencyConfig.getEmergTermBitSet() != null) {
                xdmEmergencyConfig.setEmergTermBitSet(emergencyConfig.getEmergTermBitSet());
            }
            if (emergencyConfig.getEmergLMRBehavior() != null) {
                xdmEmergencyConfig.setEmergLMRBehavior(emergencyConfig.getEmergLMRBehavior());
            }
            if(emergencyConfig.getEmergDestAttributes()!=null){
                for(KnEmergencyDestinationAttributes destAttr:emergencyConfig.getEmergDestAttributes()){
                    xdmEmergDestAttributes.add(new KnXDMEmergencyDestAttributes(destAttr.getDestAttributeType()
                            ,destAttr.getDestAttributeUri(),destAttr.getDestAttributeCategory()));
                }
                xdmEmergencyConfig.setEmergDestAttributes(xdmEmergDestAttributes);
            }
            if(null != emergencyConfig.getEmergConfigTimer()){
                xdmEmergencyConfig.setEmergConfigTimer(emergencyConfig.getEmergConfigTimer());
            }
        }
        xdmReqUserProfileInfo.setEmergencyAttributes(xdmEmergencyConfig);
        //setting groupInfo in XDM req
        if(!StringUtils.isEmpty(modifyUserProfieInfo.getAddGroupListInfo())){
            for(KnCorpGroupListInfo groupList:modifyUserProfieInfo.getAddGroupListInfo()){
                addedXDMReqGroupListInfo.add(new KnXDMGroupListInfoDTO()
                        .setGroupId(groupList.getGroupId())
                        .setZoneId(groupList.getZoneId())
                        .setPriority(groupList.getPriority())
                        .setChannelId(groupList.getChannelId())
                        .setGroupMemProp(transformGroupMemProp.apply(groupList.getGroupMemberProp())));
            }
        }
        xdmReqUserProfileInfo.setAddedGroupListInfo(addedXDMReqGroupListInfo);
        if(!StringUtils.isEmpty(modifyUserProfieInfo.getModifyGroupListInfo())){
            for(KnCorpGroupListInfo groupList:modifyUserProfieInfo.getModifyGroupListInfo()){
                modifedXDMReqGroupListInfo.add(new KnXDMGroupListInfoDTO()
                        .setGroupId(groupList.getGroupId())
                        .setZoneId(groupList.getZoneId())
                        .setPriority(groupList.getPriority())
                        .setChannelId(groupList.getChannelId())
                        .setGroupMemProp(transformGroupMemProp.apply(groupList.getGroupMemberProp())));
            }
        }
        xdmReqUserProfileInfo.setModifiedGroupListInfo(modifedXDMReqGroupListInfo);
        if(modifyUserProfieInfo.getRemoveGroupListInfo()!=null){
            for(String removedGroups:modifyUserProfieInfo.getRemoveGroupListInfo().getGroupId()){
                removedGroupIds.add(removedGroups);
            }
            xdmReqUserProfileInfo.setRemovedGroupIds(removedGroupIds);
        }
        //setting UPMFS
        if(modifyUserProfieInfo.getUserProfileFS()!=null){
            xdmReqUserProfileInfo.setUserProfileFS(resPopulationUtil.upmFsCommDtoConverter(modifyUserProfieInfo.getUserProfileFS()));
        }
        //Setting target permission
        KnMdnPerm[] addedTargetMdnPerms = resPopulationUtil.targetMdnPermArray(modifyUserProfieInfo.getAddTargetMdnPerms());
        if (addedTargetMdnPerms != null) {
            for (KnMdnPerm targetMdn : addedTargetMdnPerms) {
                KnTargetMdnPermissionBitInfo targetMdnPermissionBitInfo = new KnTargetMdnPermissionBitInfo();
                targetMdnPermissionBitInfo.setMdn(targetMdn.getMdn());
                if (targetMdn.getAmbientListening() != null && !targetMdn.getAmbientListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setAmbientListening(Integer.valueOf(targetMdn.getAmbientListening()));
                }
                if (targetMdn.getDiscreteListening() != null && !targetMdn.getDiscreteListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setDiscreteListening(Integer.valueOf(targetMdn.getDiscreteListening()));
                }
                if (targetMdn.getUserCheck() != null && !targetMdn.getUserCheck().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserCheck(Integer.valueOf(targetMdn.getUserCheck()));
                }
                if (targetMdn.getUserEnable() != null && !targetMdn.getUserEnable().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserEnable(Integer.valueOf(targetMdn.getUserEnable()));
                }
                if (targetMdn.getRemoteEmergencyPermission() != null && !targetMdn.getRemoteEmergencyPermission().isEmpty()) {
                    targetMdnPermissionBitInfo.setEmergPermission(Integer.valueOf(targetMdn.getRemoteEmergencyPermission()));
                }
                if (targetMdn.getMcVideoUnConfirmedPull() != null && !targetMdn.getMcVideoUnConfirmedPull().isEmpty()) {
                    targetMdnPermissionBitInfo.setMcVideoUnConfirmedPull(Integer.valueOf(targetMdn.getMcVideoUnConfirmedPull()));
                }
                addedMdnPerms.add(targetMdnPermissionBitInfo);
            }
        }
        xdmReqUserProfileInfo.setAddedMdnPerms(addedMdnPerms);

        KnMdnPerm[] modifiedTargetMdnPerms = resPopulationUtil.targetMdnPermArray(modifyUserProfieInfo.getModifyTargetMdnPerms());
        if (modifiedTargetMdnPerms != null) {
            for (KnMdnPerm targetMdn : modifiedTargetMdnPerms) {
                KnTargetMdnPermissionBitInfo targetMdnPermissionBitInfo = new KnTargetMdnPermissionBitInfo();
                targetMdnPermissionBitInfo.setMdn(targetMdn.getMdn());
                if (targetMdn.getAmbientListening() != null && !targetMdn.getAmbientListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setAmbientListening(Integer.valueOf(targetMdn.getAmbientListening()));
                }
                if (targetMdn.getDiscreteListening() != null && !targetMdn.getDiscreteListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setDiscreteListening(Integer.valueOf(targetMdn.getDiscreteListening()));
                }
                if (targetMdn.getUserCheck() != null && !targetMdn.getUserCheck().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserCheck(Integer.valueOf(targetMdn.getUserCheck()));
                }
                if (targetMdn.getUserEnable() != null && !targetMdn.getUserEnable().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserEnable(Integer.valueOf(targetMdn.getUserEnable()));
                }
                if (targetMdn.getRemoteEmergencyPermission() != null && !targetMdn.getRemoteEmergencyPermission().isEmpty()) {
                    targetMdnPermissionBitInfo.setEmergPermission(Integer.valueOf(targetMdn.getRemoteEmergencyPermission()));
                }
                if (targetMdn.getMcVideoUnConfirmedPull() != null && !targetMdn.getMcVideoUnConfirmedPull().isEmpty()) {
                    targetMdnPermissionBitInfo.setMcVideoUnConfirmedPull(Integer.valueOf(targetMdn.getMcVideoUnConfirmedPull()));
                }
                modifiedMdnPerms.add(targetMdnPermissionBitInfo);
            }
        }
        xdmReqUserProfileInfo.setModifiedMdnPerms(modifiedMdnPerms);

        KnMdnPerm[] removedTargetMdnPerms = resPopulationUtil.targetMdnPermArray(modifyUserProfieInfo.getRemoveTargetMdnPerms());
        if (removedTargetMdnPerms != null) {
            for (KnMdnPerm targetMdn : removedTargetMdnPerms) {
                KnTargetMdnPermissionBitInfo targetMdnPermissionBitInfo = new KnTargetMdnPermissionBitInfo();
                targetMdnPermissionBitInfo.setMdn(targetMdn.getMdn());
                if (targetMdn.getAmbientListening() != null && !targetMdn.getAmbientListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setAmbientListening(Integer.valueOf(targetMdn.getAmbientListening()));
                }
                if (targetMdn.getDiscreteListening() != null && !targetMdn.getDiscreteListening().isEmpty()) {
                    targetMdnPermissionBitInfo.setDiscreteListening(Integer.valueOf(targetMdn.getDiscreteListening()));
                }
                if (targetMdn.getUserCheck() != null && !targetMdn.getUserCheck().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserCheck(Integer.valueOf(targetMdn.getUserCheck()));
                }
                if (targetMdn.getUserEnable() != null && !targetMdn.getUserEnable().isEmpty()) {
                    targetMdnPermissionBitInfo.setUserEnable(Integer.valueOf(targetMdn.getUserEnable()));
                }
                if (targetMdn.getRemoteEmergencyPermission() != null && !targetMdn.getRemoteEmergencyPermission().isEmpty()) {
                    targetMdnPermissionBitInfo.setEmergPermission(Integer.valueOf(targetMdn.getRemoteEmergencyPermission()));
                }
                if (targetMdn.getMcVideoUnConfirmedPull() != null && !targetMdn.getMcVideoUnConfirmedPull().isEmpty()) {
                    targetMdnPermissionBitInfo.setMcVideoUnConfirmedPull(Integer.valueOf(targetMdn.getMcVideoUnConfirmedPull()));
                }
                removedMdnPerms.add(targetMdnPermissionBitInfo);
            }
        }
        xdmReqUserProfileInfo.setRemovedMdnPerms(removedMdnPerms);
        xdmReqUserProfileInfo.setSharingEnabled(sharingEnabled);
        xdmReqUserProfileInfo.setAddUserProfileSharedCorpList(addedSharedCorpList);
        xdmReqUserProfileInfo.setRemoveUserProfileSharedCorpList(removedSharedCorpList);

        xdmRequest.setUserProfileInfo(xdmReqUserProfileInfo);
        xdmRequest.setAddedOwnerIdList(addedOwnerIdList);
        xdmRequest.setRemovedOwnerIdList(removedOwnerIdList);
        xdmRequest.setSharingEnabled(sharingEnabled);
// Set video permission if provided
        if(null != videoPermission && !videoPermission.isEmpty()) {
            xdmRequest.setVideoPermission(Integer.parseInt(videoPermission));
        }

        KnMessage respMsg;

        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest. xdmRequest ",xdmRequest);

            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        xdmResp.setResponseCode(String.valueOf(HttpStatus.ACCEPTED.value()));
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param userProfieId
     * @param hierarchyType
     * @return
     * @throws KnCorpDelegationException
     */
    public KnStatusInfo deleteUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo
            inContextIdInfo, String corpId,String userProfieId, KnConstants.HIERARCHY_TYPE hierarchyType)throws KnCorpDelegationException {

        final String methodName = "deleteUserProfile()";
        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();

        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_USER_PROFILE));
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setETag(txnInfo.getVersionId());

        customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setUserProfileId(userProfieId);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    /**
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param profileId
     * @param inContextIdInfo
     * @param corpHierarchyType
     * @param intfType
     * @return
     * @throws KnCorpDelegationException
     */
    public ICorpResponseDTO getUserProfileDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                              String profileId, KnInContextIdInfo inContextIdInfo,
                                              KnConstants.HIERARCHY_TYPE corpHierarchyType,
                                              KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

        final String methodName = "getUserProfileDetails(KnTransactionInfo, KnAuthInfo, String, String, String, KnInContextIdInfo)";
        knLogger.entry(methodName);

        ICorpResponseDTO resp = new KnUserProfileDetailsResponse();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setUserProfileId(profileId);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_USER_PROFILE_DETAILS));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setHierarchyType(corpHierarchyType);

        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = transactionInfo.getMasterListVersionId();
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        // customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        knLogger.debug(methodName, "--->xdmRequest - ", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            knLogger.debug(methodName, "--->respMsg - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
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
                knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    //KnXDMUserProfileInfoDTO userProfileDetails = xdmResp.getUserProfileInfo();
                    KnXDMCorpUserProfileDTO xdmuserProfileDetails = xdmResp.getUserProfileInfo();
                    knLogger.debug(methodName, "--->xdmuserProfileDetails - ", xdmuserProfileDetails);

                    KnUserProfileInfo userProfileInfo = new KnUserProfileInfo();
                    //  userProfileInfo.setUserProfileId(xdmContactList.getProfileId());
                    if (xdmuserProfileDetails.getProfileName() != null)
                        userProfileInfo.setProfileName(xdmuserProfileDetails.getProfileName());
                    if (xdmuserProfileDetails.getContactListId() != null)
                        userProfileInfo.setContactListId(xdmuserProfileDetails.getContactListId());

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

                    KnEmergencyConfig emergencyConfig = new KnEmergencyConfig();

                    KnSubsEmergencyAttributes knSubsEmergencyConfigDTO = new KnSubsEmergencyAttributes();
                    KnXDMEmergencyConfig xdmEmergencyConfig = xdmuserProfileDetails.getEmergencyAttributes();
                    if (xdmEmergencyConfig != null) {

                        knSubsEmergencyConfigDTO.setEmergCallType(xdmEmergencyConfig.getEmergCallType());
                        knSubsEmergencyConfigDTO.setEmergCancelPermission(xdmEmergencyConfig.getEmergCancelPermission());
                        knSubsEmergencyConfigDTO.setEmergInitPermission(xdmEmergencyConfig.getEmergInitPermission());
                        knSubsEmergencyConfigDTO.setEmergLMRBehavior(xdmEmergencyConfig.getEmergLMRBehavior());
                        knSubsEmergencyConfigDTO.setEmergOriginBitSet(xdmEmergencyConfig.getEmergOriginBitSet());
                        knSubsEmergencyConfigDTO.setEmergTermBitSet(xdmEmergencyConfig.getEmergTermBitSet());

                        Set<KnEmergencyDestinationAttributes> emergDestAttributes = null;
                        Set<KnXDMEmergencyDestAttributes> xdmdestAttributes = xdmuserProfileDetails.getEmergencyAttributes().getEmergDestAttributes();
                        if (xdmdestAttributes != null) {
                            emergDestAttributes = new HashSet<>();
                            for (KnXDMEmergencyDestAttributes xdmdestAttribute : xdmdestAttributes) {
                                KnEmergencyDestinationAttributes emergencyDestAttribute = new KnEmergencyDestinationAttributes();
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
                    //--->upm grouplistinfo parsing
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
                            //groupmemberprops.setCallPermission(String.valueOf(xdmgrpMemProps.getCallInitiatePermission()));
                            groupmemberprops.setCallPermission(xdmgrpMemProps.getCallInitiatePermission() + ","
                                    + xdmgrpMemProps.getCallReceivePermission() + "," + xdmgrpMemProps.getInCallPermission());
                            groupmemberprops.setVideoCallPermission(xdmgrpMemProps.getVideoCallInitiatePermission() + ","
                                    + xdmgrpMemProps.getVideoCallReceivePermission() + "," + xdmgrpMemProps.getVideoInCallPermission());
                            //  groupmemberprops.set(xdmgrpMemProps.getIncallAllowed());
                            // groupmemberprops.setCallReceivePermission(xdmgrpMemProps.getCallTerminateAllowed());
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
                    knLogger.debug(methodName, "--> xdmtargetMdnPermissionBitInfoList", targetMdnPermissionBitInfoList);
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
                    userProfileInfo.setUserProfileStatus(xdmuserProfileDetails.getUserProfileStatus());
                    knLogger.debug(methodName, "--->userProfileInfo - ", userProfileInfo);
                    resp.setUserProfileInfo(userProfileInfo);
                    knLogger.debug(methodName, "--->resp - ", resp);

                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getUserProfileDetailsResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ");
        }
        return resp;
    }

    /**
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param inContextIdInfo
     * @param customApiCall
     * @param startIndex
     * @param fetchSize
     * @param corpHierarchyType
     * @param intfType
     * @return
     * @throws KnCorpDelegationException
     */
    public ICorpResponseDTO getUserProfileList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                           KnInContextIdInfo inContextIdInfo, int customApiCall, String startIndex,String fetchSize,KnConstants.HIERARCHY_TYPE corpHierarchyType, KnConstants.INTERFACE_TYPE intfType, String hierarchyId)
            throws KnCorpDelegationException {

        final String methodName = "getUserProfileList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, int, String, String)";
        knLogger.entry(methodName);
        knLogger.debug(methodName, "customApiCall passed ", customApiCall);
        ICorpResponseDTO resp = new KnUserProfileList();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setHierarchyType(corpHierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setFetchSize(fetchSize);
        xdmRequest.setStartIndex(startIndex);
        xdmRequest.setHierarchyId(hierarchyId);
        if (customApiCall == 0) {
            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_USER_PROFILE_LIST));
        } else if (customApiCall == 1) {
            // set operation type for custom API
            // xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CORP_CUSTOM));
        	  xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_USER_PROFILE_LIST));
            // setting custom parameters in the Map
            Map<String, Object> customParamMap = new HashMap<String, Object>();
            String masterListVersionId = transactionInfo.getMasterListVersionId();
            customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
            customParamMap.put(KnConstants.ACTION, KnConstants.ACTION_GET_USERPROFILE_SUBSCRIBERLIST);
            if (inContextIdInfo != null) {
                customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
                KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
                if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                    Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                    customParamMap.put(KnConstants.IDLIST, idListCollection);
                }
            }
            // customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
            // set operation type
            xdmRequest.setCustomParamMap(customParamMap);
        }
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "--->xdmRequest - ", xdmRequest);
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            knLogger.debug(methodName, "--->respMsg - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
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
                knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    Collection<KnXDMCorpUserProfileDTO> xdmUserProfileLists = xdmResp.getUserProfilelistLists();
                    knLogger.debug(methodName, "--->xdmUserProfileLists - ", xdmUserProfileLists);
                    KnUserProfileList userProfileList = new KnUserProfileList();
                    KnUserProfileInfo[] listinfoArr = new KnUserProfileInfo[xdmUserProfileLists.size()];
                    int i = 0;
                    for (KnXDMCorpUserProfileDTO xdmListInfo : xdmUserProfileLists) {
                        KnUserProfileInfo list = new KnUserProfileInfo();
                        list.setProfileName(xdmListInfo.getProfileName());
                        list.setUserProfileIndex(xdmListInfo.getUserProfileIndex());
                        list.setUserProfileId(xdmListInfo.getProfileId());
                        list.setSubscribersCnt(xdmListInfo.getMaxCountPerProfileIndex());
                        listinfoArr[i++] = list;
                    }
                    userProfileList.setUserProfile(listinfoArr);
                    resp.setUserProfile(listinfoArr);

                    resp.setMaxTotalCount(xdmResp.getMaxTotalCount());
                    knLogger.debug(methodName, "--->userProfileList - ", userProfileList);
                    //resp.setUserProfileList(userProfileList);
                    knLogger.debug(methodName, "--->resp - ", resp);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            } else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
                resp = resPopulationUtil.getUserProfileListResponsePopulation(respMsg.getPayLoad(), util);
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

        } catch (KnMessageException msgEx){
            if(KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())){
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            }else{
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ");
        }
        return resp;
    }


    Function<KnCorpGroupMemberProp, KnXDMGroupMdnInfoDTO> transformGroupMemProp
            = new Function<KnCorpGroupMemberProp, KnXDMGroupMdnInfoDTO>() {

        public KnXDMGroupMdnInfoDTO apply(KnCorpGroupMemberProp type) {
            KnXDMGroupMdnInfoDTO xdmGroupMemInfo = new KnXDMGroupMdnInfoDTO();
            xdmGroupMemInfo.setSupervisor(Integer.parseInt(type.getSupervisor()));
            xdmGroupMemInfo.setBroadcaster(Integer.parseInt(type.getIsBroadcaster()));
            if (type.getCallPermission() != null && !type.getCallPermission().trim().isEmpty()) {
                String[] callPermissionArr = type.getCallPermission().split(",");
                xdmGroupMemInfo.setCallInitiatePermission(Integer.parseInt(callPermissionArr[0]));
                xdmGroupMemInfo.setCallReceivePermission(Integer.parseInt(callPermissionArr[1]));
                xdmGroupMemInfo.setInCallPermission(Integer.parseInt(callPermissionArr[2]));
            } if (type.getVideoCallPermission() != null && !type.getVideoCallPermission().trim().isEmpty()) {
                String[] videoCallPermissionArr = type.getVideoCallPermission().split(",");
                xdmGroupMemInfo.setVideoCallInitiatePermission(Integer.parseInt(videoCallPermissionArr[0]));
                xdmGroupMemInfo.setVideoCallReceivePermission(Integer.parseInt(videoCallPermissionArr[1]));
                xdmGroupMemInfo.setVideoInCallPermission(Integer.parseInt(videoCallPermissionArr[2]));
            }
            xdmGroupMemInfo.setLocWatcher(Integer.parseInt(type.getIsLocWatcher()));
            xdmGroupMemInfo.setIsOSMAuthorize(Integer.parseInt(type.getIsOsmAuthorized()));
            return xdmGroupMemInfo;
        }
    };

    /**
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param userProfileName
     * @param inContextIdInfo
     * @param customApiCall
     * @param startIndex
     * @param fetchSize
     * @param corpHierarchyType
     * @param intfType
     * @return
     * @throws KnCorpDelegationException
     */
    public ICorpResponseDTO getUserProfileListByName(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, String userProfileName,
                                                     KnInContextIdInfo inContextIdInfo, int customApiCall, String startIndex, String fetchSize,
                                                     KnConstants.HIERARCHY_TYPE corpHierarchyType, String isCaseSensitiveSearch, KnConstants.INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {

		final String methodName = "getUserProfileListByName(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo, int, String, String)";
		knLogger.entry(methodName);
		knLogger.debug(methodName, "customApiCall passed ", customApiCall);
		ICorpResponseDTO resp = new KnUserProfileList();
		KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setUserProfileName(userProfileName);
		xdmRequest.setHierarchyType(corpHierarchyType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setFetchSize(fetchSize);
		xdmRequest.setStartIndex(startIndex);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_USER_PROFILE_LIST_BY_NAME));
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setIsCaseSensitiveSearch(isCaseSensitiveSearch);
        String masterListVersionId = transactionInfo.getMasterListVersionId();
        Map<String, Object> customParamMap = new HashMap<>();
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);

		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "--->xdmRequest - ", xdmRequest);
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
			knLogger.debug(methodName, "--->respMsg - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
            // response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()
					&& KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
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
				knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success
					util.populateXdmResp((KnStatusInfo) resp, xdmResp);
					Collection<KnXDMCorpUserProfileDTO> xdmUserProfileListsByName = xdmResp.getUserProfilelistLists();
					knLogger.debug(methodName, "--->xdmUserProfileListsByName - ", xdmUserProfileListsByName);
					KnUserProfileList userProfileList = new KnUserProfileList();
					KnUserProfileInfo[] listinfoArr = new KnUserProfileInfo[xdmUserProfileListsByName.size()];
					int i = 0;
					for (KnXDMCorpUserProfileDTO xdmListInfo : xdmUserProfileListsByName) {
						KnUserProfileInfo list = new KnUserProfileInfo();
						list.setProfileName(xdmListInfo.getProfileName());
						list.setUserProfileIndex(xdmListInfo.getUserProfileIndex());
						list.setUserProfileId(xdmListInfo.getProfileId());
						list.setSubscribersCnt(xdmListInfo.getMaxCountPerProfileIndex());
						listinfoArr[i++] = list;
					}
					userProfileList.setUserProfile(listinfoArr);
					resp.setUserProfile(listinfoArr);
					resp.setMaxTotalCount(xdmResp.getMaxTotalCount());
					knLogger.debug(methodName, "--->userProfileList - ", userProfileList);
                    //resp.setUserProfileList(userProfileList);
					knLogger.debug(methodName, "--->resp - ", resp);
					util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
				}
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()
					&& KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
				resp = resPopulationUtil.getUserProfileListResponsePopulation(respMsg.getPayLoad(), util);
			} else {
				knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
				throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
			}

		} catch (KnMessageException msgEx) {
			if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
				knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else {
				knLogger.error(methodName, "Exception from Messaging framework", msgEx);
				throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
			}
		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
			throw e;
		} catch (Exception e) {
			knLogger.error(methodName, "Exception occurred - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
		} finally {
			knLogger.debug(methodName, "Exit point - ");
		}
		return resp;
	}

    /**
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param mdn
     * @param inContextIdInfo
     * @param customApiCall
     * @param corpHierarchyType
     * @param intfType
     * @return
     * @throws KnCorpDelegationException
     */
	public ICorpResponseDTO getSubscriberUserProfileList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
			String corpId, String mdn, KnInContextIdInfo inContextIdInfo, int customApiCall,
			KnConstants.HIERARCHY_TYPE corpHierarchyType, KnConstants.INTERFACE_TYPE intfType)
			throws KnCorpDelegationException {

		final String methodName = "getSubscriberUserProfileList(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo, int, String, String)";
		knLogger.entry(methodName);
		knLogger.debug(methodName, "customApiCall passed ", customApiCall);
		ICorpResponseDTO resp = new KnSubscriberUserProfileListResponse();
		KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setMdn(mdn);
		xdmRequest.setHierarchyType(corpHierarchyType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBSCRIBER_USER_PROFILE_LIST));
        xdmRequest.setETag(transactionInfo.getVersionId());

        // set operation type for custom API
			// setting custom parameters in the Map
			Map<String, Object> customParamMap = new HashMap<String, Object>();
			String masterListVersionId = transactionInfo.getMasterListVersionId();
			customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
			customParamMap.put(KnConstants.ACTION, KnConstants.ACTION_GET_SUBSCRIBER_USER_PROFILE_LIST);
			if (inContextIdInfo != null) {
				customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
				KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
				if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
					Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
					customParamMap.put(KnConstants.IDLIST, idListCollection);
				}
			}
			// customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
			// set operation type
			xdmRequest.setCustomParamMap(customParamMap);

		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "--->xdmRequest - ", xdmRequest);
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
			knLogger.debug(methodName, "--->respMsg - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				// response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()
					&& KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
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
				knLogger.debug(methodName, "Processing XDM Server response - ");
				// resp.set
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
					// Success - populateXdmResp xdm success
					util.populateXdmResp((KnStatusInfo) resp, xdmResp);
					Collection<KnXDMCorpUserProfileDTO> xdmSubscriberUserProfileLists = xdmResp.getUserProfilelistLists();
					knLogger.debug(methodName, "--->xdmUserProfileListsByName - ", xdmSubscriberUserProfileLists);
					KnSubscriberUserProfileListResponse userProfileList = new KnSubscriberUserProfileListResponse();
					KnUserProfileInfo[] listinfoArr = new KnUserProfileInfo[xdmSubscriberUserProfileLists.size()];
					int i = 0;
					for (KnXDMCorpUserProfileDTO xdmListInfo : xdmSubscriberUserProfileLists) {
						KnUserProfileInfo list = new KnUserProfileInfo();
						list.setProfileName(xdmListInfo.getProfileName());
						list.setUserProfileIndex(xdmListInfo.getUserProfileIndex());
						list.setUserProfileId(xdmListInfo.getProfileId());
						list.setIsDefaultProfile(xdmListInfo.getIsDefaultProfile());
						listinfoArr[i++] = list;
					}
					userProfileList.setUserProfile(listinfoArr);
					resp.setUserProfile(listinfoArr);
					resp.setMdn(mdn);
					knLogger.debug(methodName, "--->userProfileList - ", userProfileList);
					// resp.setUserProfileList(userProfileList);
					knLogger.debug(methodName, "--->resp - ", resp);
					util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
				}
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()
					&& KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
				resp = resPopulationUtil.getSubscriberUserProfileListResponsePopulation(respMsg.getPayLoad(), util);
				resp.setMdn(mdn);
			} else {
				knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
				throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
			}

		} catch (KnMessageException msgEx) {
			if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
				knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else {
				knLogger.error(methodName, "Exception from Messaging framework", msgEx);
				throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
			}
		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
			throw e;
		} catch (Exception e) {
			knLogger.error(methodName, "Exception occurred - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
		} finally {
			knLogger.debug(methodName, "Exit point - ");
		}
		return resp;
	}

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param mdn
     * @param isDefaultProfile
     * @param callBackUri
     * @param userProfileId
     * @param hierarchyType
     * @return
     * @throws KnCorpDelegationException
     */
    public KnStatusInfo assignUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo, String corpId, String mdn,
                                          String isDefaultProfile, String callBackUri, String userProfileId, KnConstants.HIERARCHY_TYPE hierarchyType)
                                           throws KnCorpDelegationException {

        final String methodName = "assignUserProfile(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, int, String, String)";
        knLogger.entry(methodName);
        knLogger.debug(methodName, "userProfileId passed ", userProfileId);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();

        xdmRequest.setCorpId(corpId);
        xdmRequest.setMdn(mdn);
        xdmRequest.setUserProfileId(userProfileId);
        xdmRequest.setIsDefaultProfile(isDefaultProfile);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setETag(txnInfo.getVersionId());
        xdmRequest.setTransactionId(txnInfo.getTxnId());

        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_ASSIGN_USER_PROFILE));
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            knLogger.debug(methodName, "xdmRequest -", xdmRequest);
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        xdmResp.setResponseCode(String.valueOf(HttpStatus.ACCEPTED.value()));
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Processing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    /***
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param mdn
     * @param isDefaultProfile
     * @param callBackUri
     * @param userProfileId
     * @param hierarchyType
     * @return
     * @throws KnCorpDelegationException
     */

    public KnStatusInfo unassignUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo, String corpId,String mdn,
                                            String isDefaultProfile,String callBackUri,String userProfileId, KnConstants.HIERARCHY_TYPE hierarchyType)
                                            throws KnCorpDelegationException {

        final String methodName = "unassignUserProfile(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, int, String, String)";
        knLogger.entry(methodName);
        knLogger.debug(methodName, "userProfileId passed ", userProfileId);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();

        xdmRequest.setCorpId(corpId);
        xdmRequest.setMdn(mdn);
        xdmRequest.setUserProfileId(userProfileId);
        xdmRequest.setIsDefaultProfile(isDefaultProfile);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setHierarchyType(hierarchyType);
        xdmRequest.setETag(txnInfo.getVersionId());

        // set operation type for custom API
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UNASSIGN_USER_PROFILE));
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);

        KnMessage respMsg;

        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            knLogger.debug(methodName,"xdmRequest -",xdmRequest);
            respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp(resp, xdmResp);
                        util.populateXDMFailureDetails(resp, xdmResp);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(resp, xdmResp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return resp;
    }

    /**
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param userProfileId
     * @param inContextIdInfo
     * @param customApiCall
     * @param corpHierarchyType
     * @param intfType
     * @return
     * @throws KnCorpDelegationException
     */
    public ICorpResponseDTO getUserProfileSubscriberList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                         String corpId, String userProfileId,String startIndex,String fetchSize, KnInContextIdInfo inContextIdInfo,
                                                         int customApiCall,KnConstants.HIERARCHY_TYPE corpHierarchyType, KnConstants.INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {

        final String methodName = "getUserProfileSubscriberList(KnTransactionInfo, KnAuthInfo, String, String,String,String, KnInContextIdInfo, int)";
        knLogger.entry(methodName);
        knLogger.debug(methodName, "customApiCall passed ", customApiCall);
        ICorpResponseDTO resp = new KnUserProfileSubscriberListResponse();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setUserProfileId(userProfileId);
        xdmRequest.setStartIndex(startIndex);
        xdmRequest.setFetchSize(fetchSize);
        xdmRequest.setHierarchyType(corpHierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
      //  if (customApiCall == 0) {
            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_USER_PROFILE_SUBSCRIBERLIST));
       // } else if (customApiCall == 1) {
            // set operation type for custom API
         //   xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CORP_CUSTOM));
            // setting custom parameters in the Map
            Map<String, Object> customParamMap = new HashMap<String, Object>();
            String masterListVersionId = transactionInfo.getMasterListVersionId();
            customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
            customParamMap.put(KnConstants.ACTION, KnConstants.ACTION_GET_SUBSCRIBER_USER_PROFILE_LIST);
            if (inContextIdInfo != null) {
                customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
                KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
                if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                    Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                    customParamMap.put(KnConstants.IDLIST, idListCollection);
                }
            }
            // customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
            // set operation type
            xdmRequest.setCustomParamMap(customParamMap);
      //  }
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "--->xdmRequest - ", xdmRequest);
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            knLogger.debug(methodName, "--->respMsg - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()
                    && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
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
                knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    List<KnXDMMdnInfoDTO> xdmUserProfileSubscriberList = xdmResp.getMdnList();
                    knLogger.debug(methodName, "--->xdmUserProfileSubscriberList - ", xdmUserProfileSubscriberList);
                    if (xdmUserProfileSubscriberList != null) {
                        List<KnMDNInfo> mdnInfos = new ArrayList<>(xdmUserProfileSubscriberList.size());
                        for (KnXDMMdnInfoDTO xdmMdnInfoDTO : xdmUserProfileSubscriberList) {
                            KnMDNInfo mdnInfo = new KnMDNInfo();
                            mdnInfo.setMdn(xdmMdnInfoDTO.getMdn());
                            mdnInfo.setDisplayName(xdmMdnInfoDTO.getName());
                            mdnInfos.add(mdnInfo);
                        }
                        KnMDNInfoList mdnInfoList = new KnMDNInfoList();
                        mdnInfoList.setMdnInfo(mdnInfos);
                        resp.setMdnInfoList(mdnInfoList);
                        knLogger.debug(methodName, "--->mdnInfoList - ", mdnInfoList);

                    }

                    knLogger.debug(methodName, "--->resp - ", resp);
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()
                    && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getUserProfileSubscriberListResponsePopulation(respMsg.getPayLoad(), util);
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }

        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ");
        }
        return resp;
    }

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param userProfileId
     * @param mdn
     * @param isDefaultProfile
     * @param customApiCall
     * @param corpHierarchyType
     * @param interfaceType
     * @return
     * @throws KnCorpDelegationException
     */
    public KnStatusInfo updateDefaultProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo, String corpId, String userProfileId,
                                             String mdn, String isDefaultProfile,int customApiCall,KnConstants.HIERARCHY_TYPE corpHierarchyType,
                                             KnConstants.INTERFACE_TYPE interfaceType)  throws  KnCorpDelegationException {
        final String methodName = "updateDefaultProfile()";
        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();

        xdmRequest.setUserProfileId(userProfileId);
        xdmRequest.setIsDefaultProfile(isDefaultProfile);
        xdmRequest.setMdn(mdn);
        xdmRequest.setHierarchyType(corpHierarchyType);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPDATE_DEFAULT_USERPROFILE));
        xdmRequest.setETag(txnInfo.getVersionId());

        customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
            //Needed any custom param add here
            if (inContextIdInfo != null) {
                customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
                KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
                if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                    Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                    customParamMap.put(KnConstants.IDLIST, idListCollection);
                }
            }
            xdmRequest.setCustomParamMap(customParamMap);
            KnMessage respMsg;
            try {
                knLogger.debug(methodName, "Before call to messaging framework processRequest.");
                respMsg = getRespMsg(xdmRequest, true);
                knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
                int status = respMsg.getRespStatus().value();
                if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                    knLogger.info(methodName, "Recieved XDM Server SUccess response");
                    Object obj = respMsg.getPayLoad();
                    if (obj instanceof KnXDMCorpRespDTO) {
                        KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                        knLogger.debug(methodName, "Processing XDM Server response - ");
                        // resp.set
                        int xdmStatus = xdmResp.getResponseStatus();
                        if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                            util.populateXdmResp(resp, xdmResp);
                            util.populateXDMFailureDetails(resp, xdmResp);
                        } else {
                            knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                            util.populateFailureDetails(resp, xdmResp);
                        }
                    } else {
                        knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                        throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                    }
                } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                    knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                    throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                            "Request Timeout");
                } else {
                    knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } catch (KnMessageException msgEx) {
                if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                    knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                    throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                            "Request Timeout");
                } else {
                    knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
                }
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
                throw e;
            } catch (Exception e) {
                knLogger.error(methodName, "Exception occurred - ",
                        new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
            }
        return resp;

    }
    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @return
     * @throws KnCorpDelegationException
     */
    public KnAssyncOpStatus getAsyncOpStatusRequest(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnJsonInContextIdInfo inContextIdInfo, String corpId, KnJsonCorpGetAsyncOpStatusRequest getAsyncOpStatusRequest) throws com.kodiak.common.dao.KnDAOException,KnCorpDelegationException {
        String methodName="getAsyncOpStatusRequest";
        knLogger.debug("getAsyncOpStatusRequest"+getAsyncOpStatusRequest.getTxnList());
        Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpUserProfileRequestDTO xdmRequest = new KnXDMCorpUserProfileRequestDTO();
        KnAssyncOpStatus responseDTO= new KnAssyncOpStatus();
        com.kodiak.common.commdto.common.KnXDMEmergencyConfig xdmEmergencyConfig=new com.kodiak.common.commdto.common.KnXDMEmergencyConfig();
        Set<com.kodiak.common.commdto.common.KnXDMEmergencyDestAttributes> xdmEmergDestAttributes=new HashSet<>();
        KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
        //xdmRequest.setCorpId(corpId);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        //xdmRequest.setClientType(Integer.valueOf(authInfo.getClientInfo().getClientType()));
        xdmRequest.setETag(txnInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_ASYNC_OP_STATUS));
        customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
        xdmRequest.setCorpId(corpId);
        xdmRequest.setTxnList(getAsyncOpStatusRequest.getTxnList());
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnJsonStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setCorpId(getAsyncOpStatusRequest.getCorpId());
        KnMessage respMsg;

        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest."+xdmRequest);
            knLogger.debug(methodName,"xdmRequest -",xdmRequest);
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    knLogger.error(methodName, "Resp Payload is null - ");
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                            "Internal Server error. Resp Payload is null");
                }
                    if (obj instanceof KnXDMCorpRespDTO) {
                    KnXDMCorpRespDTO resp = (KnXDMCorpRespDTO) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                        util.populateXdmResp(responseDTO, resp);
                        KnXDMCorpUserProfileRespDTO XDMResp = (KnXDMCorpUserProfileRespDTO) obj;
                        if(XDMResp.getJobStatus() != null){
                            List<KnTransactioInfo> jobStatus= new ArrayList<>();
                            for(KnCorpAsyncJobStatusInfo object : XDMResp.getJobStatus())
                            {
                                KnTransactioInfo info = new KnTransactioInfo();
                                info.setTxnId(object.getTxnId());
                                info.setCreateTS(object.getCreateTS());
                                info.setUpdateTS(object.getUpdateTS());
                                info.setOperationType(String.valueOf(object.getOperationType()));
                                info.setTxnStatus(String.valueOf(object.getTxnStatus()));
                                jobStatus.add(info);
                            }
                            responseDTO.setTxnListInfo(jobStatus);
                        }

                     else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails(responseDTO, resp);
                    }
                } else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response status while recieving response from XDM Server");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
            }
        } catch (KnMessageException msgEx) {
            if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
                knLogger.error(methodName, "Time out: Request Submitted Successfully: ");
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Exception from Messaging framework", msgEx);
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        return responseDTO;

    }

    private KnMessage getRespMsg(Object object, Boolean sync) throws KnMessageException {
        knLogger.debug("getRespMsg", "Entered into getRespMsg", KnCorpSoapPropConf.getInstance().isUpgradeCompleted());
        if (KnCorpSoapPropConf .getInstance().isUpgradeCompleted()) {
            return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPWriteQueueInfo, KnMessage.class);
        } else {
            return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPQueueInfo, KnMessage.class);
        }
    }
}
