/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpGroupMgmtDelegator.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        18-01-2011      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import java.util.*;


import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.commdto.common.KnXDMHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonSharedHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupMemberProp;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGrpPropertyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGrpPropertyList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyGroupPropertyDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupUGWConfigDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import org.springframework.util.StringUtils;

import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.common.commdto.common.*;
import com.kodiak.common.commdto.common.KnXDMCorpContactDTO;
import com.kodiak.common.commdto.common.KnXDMCorpSublistDTO;
import com.kodiak.common.commdto.request.*;
import com.kodiak.common.commdto.request.KnXDMCorpGroupInfoRequestDTO;
import com.kodiak.common.commdto.response.KnXDMCorpGroupInfoRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpGroupListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMLinkedGroupListRespDTO;
import com.kodiak.common.commdto.response.KnXDMTalkGroupRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;


import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

public class KnCorpGroupMgmtXDMDelegator {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpGroupMgmtXDMDelegator.class);

	KnQueuInfo xdmCORPQueueInfo =null;
	KnQueuInfo xdmCORPWriteQueueInfo = null;
	private KnCorpServiceError errorMapperUtil;
	private KnCorpDelegatorUtil util;
	private KnReqResPopulationUtil resPopulationUtil;

	public KnCorpGroupMgmtXDMDelegator(KnCorpServiceError errorMapper) {
		String methodName = "KnCorpContactMgmtXDMDelegator()";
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
            KnGeneralUtil.init(xdmCORPQueueInfo.getBinding_key(), KnXDMConfigLoader.getBrokerDetails());
			KnGeneralUtil.init(xdmCORPWriteQueueInfo.getBinding_key(), KnXDMConfigLoader.getBrokerDetails());
			this.errorMapperUtil = errorMapper;
			util = new KnCorpDelegatorUtil(errorMapperUtil);
			resPopulationUtil = KnReqResPopulationUtil.getInstance();
		} catch (Exception e) {
			knLogger.fatal(methodName, new KnException("", e.getMessage(), e));
		}
	}

	public ICorpResponseDTO createGroup(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, String groupName,
                                        KnContactList contactList, KnStringArray sublistIds, KnInContextIdInfo inContextIdInfo,
                                        String groupType, KnContactList sublistMemberProperties, String contactPairing,
                                        String overrideDND, String avatar, String hangTimeOut, String emergOverrideDND,
                                        String emergHangTimeAddOn, String emergAutoFloorTimer, String osmListId, String mcxGrpInd,
										String grpShared, List<KnJsonGrpSharedCorpInfo> grpSharedCopList,List<String> ownerIdList,
										KnConstants.HIERARCHY_TYPE hierarchyType,KnConstants.INTERFACE_TYPE intfType, String isPreConfiguredGroup,
										String ugwInterop, String authorizedLargeTG,String hierarchyId, String videoPermission) throws KnCorpDelegationException {

		final String methodName = "createGroup(KnTransactionInfo, KnAuthInfo, String, String, KnContactList, KnStringArray)";
		knLogger.entry(methodName);
		ICorpResponseDTO resp = new KnGroupInfoResponse();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setGroupName(groupName);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		if (contactList != null) {
			KnContact[] contArr = contactList.getContact();
			// Modified for 8.1.1 Release
			xdmRequest.setAddedMdnDTOList(this.getGrpMDNInfoAsList(contArr));
		}

		if (sublistMemberProperties != null) {
			KnContact[] contArrListMember = sublistMemberProperties.getContact();
			// Modified for 8.1.1 Release
			xdmRequest.setGroupSupervisor(this.getGrpMDNInfoAsList(contArrListMember));
		}
		Collection<String> collAddedSublistIds = new ArrayList<String>();
		if (sublistIds != null) {
			String[] sublistsArr = sublistIds.getValue();
			if (sublistsArr != null && sublistsArr.length > 0) {
				collAddedSublistIds.addAll(Arrays.asList(sublistsArr));
				xdmRequest.setAddedSublistIds(collAddedSublistIds);
			}
		}

		if (groupType == null) {
			groupType = GROUP_TYPE_DEFAULT_VALUE;
		}
		if (contactPairing == null || groupType.equalsIgnoreCase(GROUP_TYPE_DEFAULT_VALUE)) {
			contactPairing = CONTACT_PAIRING_DEFAULT_VALUE;
		}
		xdmRequest.setGroupType(Integer.parseInt(groupType));
		xdmRequest.setContactPairing(Boolean.valueOf(contactPairing));
		if (groupType.equals(BROADCAST_GROUP_TYPE_VALUE) && null != overrideDND) {
			xdmRequest.setOverrideDND(Integer.parseInt(overrideDND));
		}
		if (null != hangTimeOut && !hangTimeOut.isEmpty()) {
			xdmRequest.setHangTimeOut(Integer.parseInt(hangTimeOut));
		} else if(null != hangTimeOut && hangTimeOut.equals(EMPTY_STRING)){
			xdmRequest.setHangTimeOut(Integer.parseInt(EMERGENCY_DEFAULT_VALUE));
		}
		if (null != emergOverrideDND && !emergOverrideDND.isEmpty()) {
			xdmRequest.setEmergOverrideDND(Integer.parseInt(emergOverrideDND));
		} else if(null != emergOverrideDND && emergOverrideDND.equals(EMPTY_STRING)){
			xdmRequest.setEmergOverrideDND(Integer.parseInt(EMERGENCY_DEFAULT_VALUE));
		}
		if (null != emergHangTimeAddOn && !emergHangTimeAddOn.isEmpty()) {
			xdmRequest.setEmergHangTimeAddOn(Integer.parseInt(emergHangTimeAddOn));
		} else if(null != emergHangTimeAddOn && emergHangTimeAddOn.equals(EMPTY_STRING)){
			xdmRequest.setEmergHangTimeAddOn(Integer.parseInt(EMERGENCY_DEFAULT_VALUE));
		}
		if (null != emergAutoFloorTimer && !emergAutoFloorTimer.isEmpty()) {
			xdmRequest.setEmergAutoFloorTimer(Integer.parseInt(emergAutoFloorTimer));
		} else if(null != emergAutoFloorTimer && emergAutoFloorTimer.equals(EMPTY_STRING)){
			xdmRequest.setEmergAutoFloorTimer(Integer.parseInt(EMERGENCY_DEFAULT_VALUE));
		}
		xdmRequest.setAvatar(Integer.parseInt(avatar));
        if (videoPermission != null && !videoPermission.isEmpty()) {
            xdmRequest.setVideoPermission(Integer.parseInt(videoPermission));
        }
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_CORP_GROUP));

		// setting custom parameters in the Map
		Map<String, Object> customParamMap = new HashMap<String, Object>();
		String masterListVersionId = transactionInfo.getMasterListVersionId();
		knLogger.debug(methodName, "masterListVersionId - ", masterListVersionId);
		customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
		if (inContextIdInfo != null) {
			customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
			KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
			if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
				Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
				customParamMap.put(KnConstants.IDLIST, idListCollection);
			}
			if(ownerIdList!=null && !ownerIdList.isEmpty()) {
				xdmRequest.setOwnerIdList(ownerIdList);
			}
		}
		// customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setOSMListId(osmListId);
		if (null != mcxGrpInd && !mcxGrpInd.isEmpty()) {
			xdmRequest.setMcxGrpInd(Integer.parseInt(mcxGrpInd));
		} else if (null == mcxGrpInd || mcxGrpInd.equals(EMPTY_STRING)) {
			xdmRequest.setMcxGrpInd(Integer.parseInt(DEFAULT_MCX_GRP_VALUE));
		}
		if(grpShared!=null) {
			xdmRequest.setGrpShared(Integer.parseInt(grpShared));
		}
		if(isPreConfiguredGroup!=null) {
			xdmRequest.setIsPreConfiguredGroup(Integer.parseInt(isPreConfiguredGroup));
		}
		if(ugwInterop != null) {
			xdmRequest.setUgwInterop(Integer.parseInt(ugwInterop));
		}
		if (authorizedLargeTG == null) {
			authorizedLargeTG = AUTHORIZED_LARGE_TG_DEFAULT_VALUE;
		}
		xdmRequest.setAuthorizedLargeTG(Integer.parseInt(authorizedLargeTG));
		if(grpSharedCopList!=null){
			List<KnXDMCorpGrpSharedCorpListDTO> xdmCorpGrpSharedCorpList = new ArrayList<>();
			for(KnJsonGrpSharedCorpInfo knJsonGrpSharedCorp : grpSharedCopList) {
				KnXDMCorpGrpSharedCorpListDTO xdmCorpGrpSharedCorpListDTO = new KnXDMCorpGrpSharedCorpListDTO();
				xdmCorpGrpSharedCorpListDTO.setExtCorpID(knJsonGrpSharedCorp.getExtCorpID());
				if(knJsonGrpSharedCorp.getIntCorpID()!=null)
					xdmCorpGrpSharedCorpListDTO.setIntCorpID(Integer.parseInt(knJsonGrpSharedCorp.getIntCorpID()));
				if(knJsonGrpSharedCorp.getGroupMemberProps()!=null){
					KnCorpGroupMemberProp memberProp = knJsonGrpSharedCorp.getGroupMemberProps();
					KnXDMGroupMdnInfoDTO xdmGroupMemInfo = new KnXDMGroupMdnInfoDTO();
					if(memberProp.getSupervisor()!=null)
						xdmGroupMemInfo.setSupervisor(Integer.parseInt(memberProp.getSupervisor()));
					if(memberProp.getIsBroadcaster()!=null)
						xdmGroupMemInfo.setBroadcaster(Integer.parseInt(memberProp.getIsBroadcaster()));
					if (memberProp.getCallPermission() != null && !memberProp.getCallPermission().trim().isEmpty()) {
						String[] callPermissionArr = memberProp.getCallPermission().split(",");
						if(callPermissionArr[0]!=null)
							xdmGroupMemInfo.setCallInitiatePermission(Integer.parseInt(callPermissionArr[0]));
						if(callPermissionArr[1]!=null)
							xdmGroupMemInfo.setCallReceivePermission(Integer.parseInt(callPermissionArr[1]));
						if(callPermissionArr[2]!=null)
							xdmGroupMemInfo.setInCallPermission(Integer.parseInt(callPermissionArr[2]));
					} if (memberProp.getVideoCallPermission() != null && !memberProp.getVideoCallPermission().trim().isEmpty()) {
                        String[] videoCallPermissionArr = memberProp.getVideoCallPermission().split(",");
                        if(videoCallPermissionArr[0]!=null)
                            xdmGroupMemInfo.setVideoCallInitiatePermission(Integer.parseInt(videoCallPermissionArr[0]));
                        if(videoCallPermissionArr[1]!=null)
                            xdmGroupMemInfo.setVideoCallReceivePermission(Integer.parseInt(videoCallPermissionArr[1]));
                        if(videoCallPermissionArr[2]!=null)
                            xdmGroupMemInfo.setVideoInCallPermission(Integer.parseInt(videoCallPermissionArr[2]));
                    }
					if(memberProp.getIsLocWatcher()!=null)
						xdmGroupMemInfo.setLocWatcher(Integer.parseInt(memberProp.getIsLocWatcher()));
					if(memberProp.getIsOsmAuthorized()!=null)
						xdmGroupMemInfo.setIsOSMAuthorize(Integer.parseInt(memberProp.getIsOsmAuthorized()));

					xdmCorpGrpSharedCorpListDTO.setGroupMemberProps(xdmGroupMemInfo);
				}
				// Process hierarchyList from within each shared corp entry
				if (knJsonGrpSharedCorp.getHierarchyList() != null && !knJsonGrpSharedCorp.getHierarchyList().isEmpty()) {
					List<KnXDMHierarchyInfo> xdmHierarchyList = new ArrayList<>();
					for (KnJsonGrpHierarchyInfo hierEntry : knJsonGrpSharedCorp.getHierarchyList()) {
						KnXDMHierarchyInfo xdmHierInfo = new KnXDMHierarchyInfo();
						if (hierEntry.getOwnerHierarchyId() != null)
							xdmHierInfo.setOwnerHierarchyId(hierEntry.getOwnerHierarchyId());
						if (hierEntry.getSharedHierarchyId() != null)
							xdmHierInfo.setSharedHierarchyId(hierEntry.getSharedHierarchyId());
						if (hierEntry.getSharedHierarchyName() != null)
							xdmHierInfo.setSharedHierarchyName(hierEntry.getSharedHierarchyName());
						xdmHierarchyList.add(xdmHierInfo);
					}
					xdmCorpGrpSharedCorpListDTO.setHierarchyList(xdmHierarchyList);
				}
				xdmCorpGrpSharedCorpList.add(xdmCorpGrpSharedCorpListDTO);
			}
			xdmRequest.setGrpSharedCopList(xdmCorpGrpSharedCorpList);
		}


        if (hierarchyId != null) {
            xdmRequest.setHierarchyId(hierarchyId);
        }

		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			knLogger.debug(methodName, "XDM REQUEST - ", xdmRequest);
			respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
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

					KnGroupInfo groupInfo = new KnGroupInfo();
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
                    knLogger.debug(methodName, "After zone and position assignment, resp ",resp);

                    util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
					// set group info
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
				}
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.createGroupResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
                knLogger.debug(methodName, "After zone and position assignment, resp ",resp);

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
			knLogger.debug(methodName, "Exit point - ", resp);
		}
		return resp;
	}

	/**
	 *
	 * @param contacts
	 * @return
	 */
	private Collection<KnXDMGroupMdnInfoDTO> getGrpMDNInfoAsList(KnContact[] contacts) {
		String methodName = "getGrpMDNInfoAsList(KnContact [] contacts)";
		knLogger.debug(methodName, " List of Contacts : - ", contacts);
		Collection<KnXDMGroupMdnInfoDTO> grpMdnList = new ArrayList<>();
		if (contacts != null) {
			for (KnContact contact : contacts) {
				KnXDMGroupMdnInfoDTO groupMemDto = new KnXDMGroupMdnInfoDTO();
				knLogger.debug(methodName, "contactList - mdn - ", KnGDPRTemplate.mdn(contact.getMdn()));
				groupMemDto.setMdn(contact.getMdn());
				String supervisor = contact.getSupervisor();
				String broadcaster = contact.getBroadcaster();
				String locWatcher = contact.getLocWatcher();
				String isOsmAuthorized = contact.getIsOsmAuthorized();

				if (supervisor == null || supervisor.isEmpty()) {
					supervisor = SUPERVISOR_DEFAULT_VALUE;
				}
				if (null == broadcaster || broadcaster.isEmpty()) {
					broadcaster = BROADCASTER_DEFAULT_VALUE;
				}
				if (null == locWatcher || locWatcher.isEmpty()) {
					locWatcher = LOCWATCHER_DEFAULT_VALUE;
				}
				if (null == isOsmAuthorized || isOsmAuthorized.isEmpty()) {
					isOsmAuthorized = IS_OSM_AUTHORIZED_DEFAULT_VALUE;
				}
				groupMemDto.setSupervisor(Integer.parseInt(supervisor));
				groupMemDto.setBroadcaster(Integer.parseInt(broadcaster));
				groupMemDto.setLocWatcher(Integer.parseInt(locWatcher));
				groupMemDto.setIsOSMAuthorize(Integer.parseInt(isOsmAuthorized));
				
				// Modified for 8.1.1 Changes
				if (contact.getCallPermission() != null && !contact.getCallPermission().trim().isEmpty()) {
					String[] callPermissionArr = contact.getCallPermission().split(",");
					groupMemDto.setCallInitiatePermission(Integer.parseInt(callPermissionArr[0]));
					groupMemDto.setCallReceivePermission(Integer.parseInt(callPermissionArr[1]));
					groupMemDto.setInCallPermission(Integer.parseInt(callPermissionArr[2]));
				}
				if (contact.getVideoCallPermission() != null && !contact.getVideoCallPermission().trim().isEmpty()) {
					String[] videoCallPermissionArr = contact.getVideoCallPermission().split(",");
					groupMemDto.setVideoCallInitiatePermission(Integer.parseInt(videoCallPermissionArr[0]));
					groupMemDto.setVideoCallReceivePermission(Integer.parseInt(videoCallPermissionArr[1]));
					groupMemDto.setVideoInCallPermission(Integer.parseInt(videoCallPermissionArr[2]));
				}
				grpMdnList.add(groupMemDto);
			}
		}
		knLogger.debug(methodName, " List of Group MDN List : - ", grpMdnList);
		return grpMdnList;
	}
	public KnJsonGroupInfoResponse modifyGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, String groupId,
										   String newGroupName, KnContactList addedMdnList, KnStringArray removedMdnList,
										   KnStringArray addedSublistIds, KnStringArray removedSublistIds, KnContactList modifiedMembers,
										   String contactPairing, KnInContextIdInfo inContextIdInfo, String overrideDND, String avatar,
										   String hangTimeOut, String emergOverrideDND, String emergHangTimeAddOn,
										   String emergAutoFloorTimer, String OSMListId, String grpShared, List<KnJsonGrpSharedCorpInfo> grpSharedCopList,
										   List<String> addedOwnerIdList,List<String> removedOwnerIdList,
										   KnConstants.HIERARCHY_TYPE hierarchy_type, String isPreConfiguredGroup, String ugwInterop, String recordingFs, String authorizedLargeTG,String videoPermission,
                                           List<KnJsonSharedHierarchyInfo> sharedHierarchyList,
                                           List<KnJsonGrpSharedCorpInfo> addedGroupShareList,
                                           List<KnJsonGrpSharedCorpInfo> removedGroupShareList) throws KnCorpDelegationException {

		final String methodName = "modifyGroupDetails(KnTransactionInfo, KnAuthInfo, String, String, KnContactList, KnStringArray, KnContactList)";
		knLogger.entry(methodName);
        KnJsonGroupInfoResponse resp = new KnJsonGroupInfoResponse();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setGroupId(groupId);
		xdmRequest.setGroupName(newGroupName);
		xdmRequest.setOSMListId(OSMListId);
		xdmRequest.setHierarchyType(hierarchy_type);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		if (contactPairing == null || contactPairing.isEmpty()) {
			contactPairing = CONTACT_PAIRING_DEFAULT_VALUE;
		}
		if (null == overrideDND) {
			overrideDND = OVERRIDEDND_NOT_MODIFIED_VALUE;
		}
		xdmRequest.setOverrideDND(Integer.parseInt(overrideDND));
		xdmRequest.setContactPairing(Boolean.valueOf(contactPairing));
		if (addedMdnList != null) {
			KnContact[] contArr = addedMdnList.getContact();
			Collection<KnXDMGroupMdnInfoDTO> collxdmCorpConDto = new ArrayList<KnXDMGroupMdnInfoDTO>();
			if (contArr != null && contArr.length > 0) {
				for (KnContact contact : contArr) {
					KnXDMGroupMdnInfoDTO xdmCorpConDto = new KnXDMGroupMdnInfoDTO();
					xdmCorpConDto.setMdn(contact.getMdn());
					// xdmCorpConDto.setName(contact.getDisplayName());
					// xdmCorpConDto.setContactType(contact.getContactType());
					// xdmCorpConDto.setServiceAuthStatus(contact.getServiceAuthStatus());
					String supervisor = contact.getSupervisor();
					if (supervisor == null) {
						supervisor = SUPERVISOR_DEFAULT_VALUE;
					}
					String broadcaster = contact.getBroadcaster();
					if (null == broadcaster) {
						broadcaster = BROADCASTER_DEFAULT_VALUE;
					}
					String locWatcher = contact.getLocWatcher();
					if (locWatcher == null) {
						locWatcher = LOCWATCHER_DEFAULT_VALUE;
					}
					
					xdmCorpConDto.setSupervisor(Integer.parseInt(supervisor));
					xdmCorpConDto.setBroadcaster(Integer.parseInt(broadcaster));
					xdmCorpConDto.setLocWatcher(Integer.parseInt(locWatcher));
					if(!StringUtils.isEmpty(contact.getIsOsmAuthorized())) {
						xdmCorpConDto.setIsOSMAuthorize(Integer.parseInt(contact.getIsOsmAuthorized()));
					}
					
					// Modified for 8.1.1 Changes
					if (contact.getCallPermission() != null && !contact.getCallPermission().trim().isEmpty()) {
						String[] callPermissionArr = contact.getCallPermission().split(",");
						xdmCorpConDto.setCallInitiatePermission(Integer.parseInt(callPermissionArr[0]));
						xdmCorpConDto.setCallReceivePermission(Integer.parseInt(callPermissionArr[1]));
						xdmCorpConDto.setInCallPermission(Integer.parseInt(callPermissionArr[2]));
					}// Video call permissions
                    if (contact.getVideoCallPermission() != null && !contact.getVideoCallPermission().trim().isEmpty()) {
                        String[] videoCallPermissionArr = contact.getVideoCallPermission().split(",");
                        xdmCorpConDto.setVideoCallInitiatePermission(Integer.parseInt(videoCallPermissionArr[0]));
                        xdmCorpConDto.setVideoCallReceivePermission(Integer.parseInt(videoCallPermissionArr[1]));
                        xdmCorpConDto.setVideoInCallPermission(Integer.parseInt(videoCallPermissionArr[2]));
                    }

					collxdmCorpConDto.add(xdmCorpConDto);
				}
			}
			xdmRequest.setGroupMembers(collxdmCorpConDto);
		}
		// setting modified members
		if (modifiedMembers != null) {
			KnContact[] modifiedMemContacts = modifiedMembers.getContact();
			Collection<KnXDMGroupMdnInfoDTO> collxdmCorpModifiedMemConDto = new ArrayList<KnXDMGroupMdnInfoDTO>();
			if (modifiedMemContacts != null && modifiedMemContacts.length > 0) {
				for (KnContact contact : modifiedMemContacts) {
					KnXDMGroupMdnInfoDTO xdmCorpConDto = new KnXDMGroupMdnInfoDTO();
					xdmCorpConDto.setMdn(contact.getMdn());
					String supervisor = contact.getSupervisor();
					if (supervisor == null) {
						supervisor = SUPERVISOR_DEFAULT_VALUE;
					}
					String broadcaster = contact.getBroadcaster();
					if (null == broadcaster) {
						broadcaster = BROADCASTER_DEFAULT_VALUE;
					}
					String locWatcher = contact.getLocWatcher();
					if (locWatcher == null) {
						locWatcher = LOCWATCHER_DEFAULT_VALUE;
					}
					
					
					xdmCorpConDto.setSupervisor(Integer.parseInt(supervisor));
					xdmCorpConDto.setBroadcaster(Integer.parseInt(broadcaster));
					xdmCorpConDto.setLocWatcher(Integer.parseInt(locWatcher));
					if(!StringUtils.isEmpty(contact.getIsOsmAuthorized())) {
						xdmCorpConDto.setIsOSMAuthorize(Integer.parseInt(contact.getIsOsmAuthorized()));
					}
					
					// Modified for 8.1.1 Changes
					if (contact.getCallPermission() != null && !contact.getCallPermission().trim().isEmpty()) {
						String[] callPermissionArr = contact.getCallPermission().split(",");
						xdmCorpConDto.setCallInitiatePermission(Integer.parseInt(callPermissionArr[0]));
						xdmCorpConDto.setCallReceivePermission(Integer.parseInt(callPermissionArr[1]));
						xdmCorpConDto.setInCallPermission(Integer.parseInt(callPermissionArr[2]));
					}
                    // Video call permissions
                    if (contact.getVideoCallPermission() != null && !contact.getVideoCallPermission().trim().isEmpty()) {
                        String[] videoCallPermissionArr = contact.getVideoCallPermission().split(",");
                        xdmCorpConDto.setVideoCallInitiatePermission(Integer.parseInt(videoCallPermissionArr[0]));
                        xdmCorpConDto.setVideoCallReceivePermission(Integer.parseInt(videoCallPermissionArr[1]));
                        xdmCorpConDto.setVideoInCallPermission(Integer.parseInt(videoCallPermissionArr[2]));
                    }
					collxdmCorpModifiedMemConDto.add(xdmCorpConDto);
				}
			}
			xdmRequest.setModifiedMembers(collxdmCorpModifiedMemConDto);
		}

		if (removedMdnList != null) {
			String[] remMdnListArr = removedMdnList.getValue();
			// added LinkedList to maintain the order of the mdn passed
			LinkedList<String> collRemovedMdns = new LinkedList<String>();
			if (remMdnListArr != null && remMdnListArr.length > 0) {
				collRemovedMdns.addAll(Arrays.asList(remMdnListArr));
				xdmRequest.setRemovedMdnList(collRemovedMdns);
			}
		}
		if (addedSublistIds != null) {
			String[] addedSublistIdArr = addedSublistIds.getValue();
			Collection<String> collAddedSublistIds = new ArrayList<String>();
			if (addedSublistIdArr != null && addedSublistIdArr.length > 0) {
				collAddedSublistIds.addAll(Arrays.asList(addedSublistIdArr));
				xdmRequest.setAddedSublistIds(collAddedSublistIds);
			}
		}
		if (removedSublistIds != null) {
			String[] removedSublistIdArr = removedSublistIds.getValue();
			Collection<String> collRemovedSublistIds = new ArrayList<String>();
			if (removedSublistIdArr != null && removedSublistIdArr.length > 0) {
				collRemovedSublistIds.addAll(Arrays.asList(removedSublistIdArr));
				xdmRequest.setRemovedSublistIds(collRemovedSublistIds);
			}
		}
		xdmRequest.setETag(transactionInfo.getVersionId());
		xdmRequest.setAvatar(Integer.parseInt(avatar));
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_CORPGROUP));
		if (null != hangTimeOut && !hangTimeOut.isEmpty()) {
			xdmRequest.setHangTimeOut(Integer.parseInt(hangTimeOut));
		} else if(null != hangTimeOut && hangTimeOut.equals(EMPTY_STRING)){
			xdmRequest.setHangTimeOut(Integer.parseInt(EMERGENCY_EMPTY_VALUE));
		}
		if (null != emergOverrideDND && !emergOverrideDND.isEmpty()) {
			xdmRequest.setEmergOverrideDND(Integer.parseInt(emergOverrideDND));
		} else if(null != emergOverrideDND && emergOverrideDND.equals(EMPTY_STRING)){
			xdmRequest.setEmergOverrideDND(Integer.parseInt(EMERGENCY_EMPTY_VALUE));
		}
		if (null != emergHangTimeAddOn && !emergHangTimeAddOn.isEmpty()) {
			xdmRequest.setEmergHangTimeAddOn(Integer.parseInt(emergHangTimeAddOn));
		} else if(null != emergHangTimeAddOn && emergHangTimeAddOn.equals(EMPTY_STRING)){
			xdmRequest.setEmergHangTimeAddOn(Integer.parseInt(EMERGENCY_EMPTY_VALUE));
		}
		if (null != emergAutoFloorTimer && !emergAutoFloorTimer.isEmpty()) {
			xdmRequest.setEmergAutoFloorTimer(Integer.parseInt(emergAutoFloorTimer));
		} else if(null != emergAutoFloorTimer && emergAutoFloorTimer.equals(EMPTY_STRING)){
			xdmRequest.setEmergAutoFloorTimer(Integer.parseInt(EMERGENCY_EMPTY_VALUE));
		}
		if(grpShared!=null) {
			xdmRequest.setGrpShared(Integer.parseInt(grpShared));
		}
		knLogger.debug(methodName, "isPreConfiguredGroup:- " + isPreConfiguredGroup);
		if(isPreConfiguredGroup!=null) {
			xdmRequest.setIsPreConfiguredGroup(Integer.parseInt(isPreConfiguredGroup));
		}
		if(ugwInterop != null) {
			xdmRequest.setUgwInterop(Integer.parseInt(ugwInterop));
		}
		if(null != recordingFs) {
			xdmRequest.setRecordingFS(recordingFs);
		}if(null != videoPermission && !videoPermission.isEmpty()) {
            xdmRequest.setVideoPermission(Integer.parseInt(videoPermission));
        }
		if (grpSharedCopList != null) {
			List<KnXDMCorpGrpSharedCorpListDTO> xdmCorpGrpSharedCorpList = new ArrayList<>();
			for(KnJsonGrpSharedCorpInfo knJsonGrpSharedCorp : grpSharedCopList) {
				KnXDMCorpGrpSharedCorpListDTO xdmCorpGrpSharedCorpListDTO = new KnXDMCorpGrpSharedCorpListDTO();
				xdmCorpGrpSharedCorpListDTO.setExtCorpID(knJsonGrpSharedCorp.getExtCorpID());
				if(knJsonGrpSharedCorp.getIntCorpID()!=null)
					xdmCorpGrpSharedCorpListDTO.setIntCorpID(Integer.parseInt(knJsonGrpSharedCorp.getIntCorpID()));
				if(knJsonGrpSharedCorp.getGroupMemberProps()!=null){
					KnCorpGroupMemberProp memberProp = knJsonGrpSharedCorp.getGroupMemberProps();
					KnXDMGroupMdnInfoDTO xdmGroupMemInfo = new KnXDMGroupMdnInfoDTO();
					if(memberProp.getSupervisor()!=null)
						xdmGroupMemInfo.setSupervisor(Integer.parseInt(memberProp.getSupervisor()));
					if(memberProp.getIsBroadcaster()!=null)
						xdmGroupMemInfo.setBroadcaster(Integer.parseInt(memberProp.getIsBroadcaster()));
					if (memberProp.getCallPermission() != null && !memberProp.getCallPermission().trim().isEmpty()) {
						String[] callPermissionArr = memberProp.getCallPermission().split(",");
						if(callPermissionArr[0]!=null)
							xdmGroupMemInfo.setCallInitiatePermission(Integer.parseInt(callPermissionArr[0]));
						if(callPermissionArr[1]!=null)
							xdmGroupMemInfo.setCallReceivePermission(Integer.parseInt(callPermissionArr[1]));
						if(callPermissionArr[2]!=null)
							xdmGroupMemInfo.setInCallPermission(Integer.parseInt(callPermissionArr[2]));
					}
                    // Video call permissions
                    if (memberProp.getVideoCallPermission() != null && !memberProp.getVideoCallPermission().trim().isEmpty()) {
                        String[] videoCallPermissionArr = memberProp.getVideoCallPermission().split(",");
                        if(videoCallPermissionArr[0]!=null)
                            xdmGroupMemInfo.setVideoCallInitiatePermission(Integer.parseInt(videoCallPermissionArr[0]));
                        if(videoCallPermissionArr[1]!=null)
                            xdmGroupMemInfo.setVideoCallReceivePermission(Integer.parseInt(videoCallPermissionArr[1]));
                        if(videoCallPermissionArr[2]!=null)
                            xdmGroupMemInfo.setVideoInCallPermission(Integer.parseInt(videoCallPermissionArr[2]));
                    }
					if(memberProp.getIsLocWatcher()!=null)
						xdmGroupMemInfo.setLocWatcher(Integer.parseInt(memberProp.getIsLocWatcher()));
					if(memberProp.getIsOsmAuthorized()!=null)
						xdmGroupMemInfo.setIsOSMAuthorize(Integer.parseInt(memberProp.getIsOsmAuthorized()));

					xdmCorpGrpSharedCorpListDTO.setGroupMemberProps(xdmGroupMemInfo);
				}
				xdmCorpGrpSharedCorpList.add(xdmCorpGrpSharedCorpListDTO);
			}
			xdmRequest.setGrpSharedCopList(xdmCorpGrpSharedCorpList);
		}

        // Phase 6: add hierarchy-scoped entries from sharedHierarchyList
        if (sharedHierarchyList != null && !sharedHierarchyList.isEmpty()) {
            List<KnXDMCorpGrpSharedCorpListDTO> existingList = xdmRequest.getGrpSharedCopList();
            if (existingList == null) {
                existingList = new ArrayList<>();
                xdmRequest.setGrpSharedCopList(existingList);
            }
            for (KnJsonSharedHierarchyInfo hierEntry : sharedHierarchyList) {
                KnXDMCorpGrpSharedCorpListDTO xdmHierEntry = new KnXDMCorpGrpSharedCorpListDTO();
                xdmHierEntry.setExtCorpID(hierEntry.getTargetCorpId());
                xdmHierEntry.setTargetHierarchyId(hierEntry.getTargetHierarchyId());
                existingList.add(xdmHierEntry);
            }
        }

        // P7-2: Map addedGroupShareList and removedGroupShareList to XDM request
        if (addedGroupShareList != null && !addedGroupShareList.isEmpty()) {
            List<KnXDMCorpGrpSharedCorpListDTO> xdmAddedList = new ArrayList<>();
            for (KnJsonGrpSharedCorpInfo entry : addedGroupShareList) {
                KnXDMCorpGrpSharedCorpListDTO xdmEntry = buildXdmSharedCorpDTO(entry);
                xdmAddedList.add(xdmEntry);
            }
            xdmRequest.setAddedGrpSharedCorpList(xdmAddedList);
        }
        if (removedGroupShareList != null && !removedGroupShareList.isEmpty()) {
            List<KnXDMCorpGrpSharedCorpListDTO> xdmRemovedList = new ArrayList<>();
            for (KnJsonGrpSharedCorpInfo entry : removedGroupShareList) {
                KnXDMCorpGrpSharedCorpListDTO xdmEntry = buildXdmSharedCorpDTO(entry);
                xdmRemovedList.add(xdmEntry);
            }
            xdmRequest.setRemovedGrpSharedCorpList(xdmRemovedList);
        }

		if(addedOwnerIdList!=null && !addedOwnerIdList.isEmpty())
			xdmRequest.setAddedOwnerIdList(addedOwnerIdList);

		if(removedOwnerIdList!=null && !removedOwnerIdList.isEmpty())
			xdmRequest.setRemovedOwnerIdList(removedOwnerIdList);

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
		if(authorizedLargeTG != null) {
			xdmRequest.setAuthorizedLargeTG(Integer.parseInt(authorizedLargeTG));
		}
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				// response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
				if (obj == null) {
					knLogger.error(methodName, "Resp Payload is null - ");
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
							"Internal Server error. Resp Payload is null");
				}
				if (!(obj instanceof KnXDMCorpRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}

				KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
				knLogger.debug(methodName, "Processing XDM Server response - ");
				// resp.set
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
					// Success - populateXdmResp xdm success
					util.populateXdmResp(resp, xdmResp);
					transactionInfo.setVersionId(xdmResp.getEtag());
					util.populateXDMFailureDetails(resp, xdmResp);
                    resp.setZonePositionAssignmentStatus(xdmResp.getZonePositionAssignmentStatus());
					resp.setUnassignedMdns(xdmResp.getUnassignedMdns());
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails(resp, xdmResp);
				}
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
			knLogger.debug(methodName, "KnCorpDelegationException occurred - ", e);
			throw e;
		} catch (Exception e) {
			knLogger.debug(methodName, "Exception occurred - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
		} finally {
			knLogger.debug(methodName, "Exit point - ", resp);
		}
		return resp;
	}

	public KnStatusInfo deleteGroup(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
			String groupId, String contactPairing, KnInContextIdInfo inContextIdInfo,
			KnConstants.HIERARCHY_TYPE hierarchy_type) throws KnCorpDelegationException {

		final String methodName = "deleteGroup(KnTransactionInfo, KnAuthInfo, String, String )";
		knLogger.entry(methodName);
		KnStatusInfo resp = new KnStatusInfo();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setGroupId(groupId);
		xdmRequest.setETag(transactionInfo.getVersionId());
		xdmRequest.setHierarchyType(hierarchy_type);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		if (contactPairing == null) {
			contactPairing = CONTACT_PAIRING_DEFAULT_VALUE;
		}
		xdmRequest.setContactPairing(Boolean.valueOf(contactPairing));
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_CORPGROUP));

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
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				// response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
				if (obj == null) {
					knLogger.error(methodName, "Resp Payload is null - ");
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
							"Internal Server error. Resp Payload is null");
				}
				if (!(obj instanceof KnXDMCorpRespDTO)) {
					knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}

				KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
				knLogger.debug(methodName, "Processing XDM Server response - ");
				// resp.set
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
					// Success - populateXdmResp xdm success
					util.populateXdmResp(resp, xdmResp);
					util.populateXDMFailureDetails(resp, xdmResp);
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails(resp, xdmResp);
				}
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
			knLogger.debug(methodName, "Exit point - ", resp);
		}
		return resp;
	}

	public ICorpResponseDTO getGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, String groupId,
											KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchy_type,
											KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

		final String methodName = "getGroupDetails(KnTransactionInfo, KnAuthInfo, String, String, String, KnInContextIdInfo)";
		knLogger.entry(methodName);
		ICorpResponseDTO resp = new KnGroupDetailsResponse();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setGroupId(groupId);
		xdmRequest.setETag(transactionInfo.getVersionId());
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_GROUPDETAILS));
		xdmRequest.setVersion(CORP_SOAP_VERSION);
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
		xdmRequest.setHierarchyType(hierarchy_type);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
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
				if (!(obj instanceof KnXDMCorpGroupInfoRespDTO)) {
					knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}

				KnXDMCorpGroupInfoRespDTO xdmResp = (KnXDMCorpGroupInfoRespDTO) obj;
				knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
				// resp.set
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
					// Success - populateXdmResp xdm success
					util.populateXdmResp((KnStatusInfo)resp, xdmResp);
					resp.setGroupName(xdmResp.getGroupName());
					resp.setOwnerAgencyName(xdmResp.getOwnerAgencyName());
					resp.setOwnerOrganizationName(xdmResp.getOwnerOrganizationName());
					String grpType = String.valueOf(xdmResp.getGroupType());

					resp.setGroupType(grpType);
					if(xdmResp.getAvatar() != null) resp.setAvatar(String.valueOf(xdmResp.getAvatar()));
					if(xdmResp.getHangTimeOut() != null) resp.setHangTimeOut(String.valueOf(xdmResp.getHangTimeOut()));
					if(xdmResp.getEmergHangTimeAddOn() != null) resp.setEmergHangTimeAddOn(String.valueOf(xdmResp.getEmergHangTimeAddOn()));
					if(xdmResp.getEmergOverrideDND() != null) resp.setEmergOverrideDND(String.valueOf(xdmResp.getEmergOverrideDND()));
					if(xdmResp.getEmergAutoFloorTimer() != null) resp.setEmergAutoFloorTimer(String.valueOf(xdmResp.getEmergAutoFloorTimer()));
					if (BROADCAST_GROUP_TYPE_VALUE.equalsIgnoreCase(grpType)) {
						resp.setOverrideDND(String.valueOf(xdmResp.getOverrideDND()));
					}
					resp.setGroupMemberCount(String.valueOf(xdmResp.getGroupMemberCount()));
					Collection<KnXDMCorpContactDTO> xdmContactDto = xdmResp.getGroupMembers();
					KnContactInfoList contactInfoList = new KnContactInfoList();
					if (xdmContactDto != null && !xdmContactDto.isEmpty()) {
						KnContactInfo[] contactArr = new KnContactInfo[xdmContactDto.size()];
						int i = 0;
						for (KnXDMCorpContactDTO xdmContact : xdmContactDto) {
							KnContactInfo contact = new KnContactInfo();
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
					KnContactList supervisorContactInfoList = new KnContactList();
					if (xdmSupervisorContactDto != null && !xdmSupervisorContactDto.isEmpty()) {
						KnContactInfo[] contactArr = new KnContactInfo[xdmSupervisorContactDto.size()];
						int i = 0;
						for (KnXDMCorpContactDTO xdmContact : xdmSupervisorContactDto) {
							KnContactInfo contact = new KnContactInfo();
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
							contactArr[i++] = contact;
						}
						supervisorContactInfoList.setContact(contactArr);
						resp.setMemberProperties(supervisorContactInfoList);
					}
					transactionInfo.setVersionId(xdmResp.getEtag());
					Collection<KnXDMCorpSublistDTO> xdmSublistDto = xdmResp.getSublistList();
					KnSublistList sublistList = new KnSublistList();
					if (xdmSublistDto != null && !xdmSublistDto.isEmpty()) {
						KnSublistInfo[] sublistInfoArr = new KnSublistInfo[xdmSublistDto.size()];
						int j = 0;
						for (KnXDMCorpSublistDTO xdmSublist : xdmSublistDto) {
							KnSublistInfo list = new KnSublistInfo();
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
					String mcxGrpInd  = String.valueOf(xdmResp.getMcxGrpInd());
					if(null!=mcxGrpInd && !mcxGrpInd.isEmpty()) {
						if(mcxGrpInd.equals("1")) {
							resp.setMcxGrpInd(mcxGrpInd);
						}
					}
					resp.setAudioCutIn(xdmResp.getAudioCutIn()==null?null:String.valueOf(xdmResp.getAudioCutIn()));
					resp.setGrpProfileId(xdmResp.getGroupProfileId());
					resp.setGrpServiceType(xdmResp.getGroupServiceType()==null?null:String.valueOf(xdmResp.getGroupServiceType()));
                    if (xdmResp.getVideoPermission() != null) {
                        resp.setVideoPermission(String.valueOf(xdmResp.getVideoPermission()));
                    }
                    util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);

				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
				}
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getGroupDetailsResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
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

	public ICorpResponseDTO getGroupList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
										 int customApiCall, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchy_type,
										 KnConstants.INTERFACE_TYPE intfType, int fetchSize, int nextToken,String hierarchyId)
			throws KnCorpDelegationException {

		final String methodName = "getGroupList(KnTransactionInfo, KnAuthInfo, String, int)";
		knLogger.entry(methodName);
		ICorpResponseDTO resp = new KnGroupListResponse();
		KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setNextToken(nextToken);
		xdmRequest.setFetchSize(fetchSize);
		if (customApiCall == 0) {
			xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_GROUPLIST));
		} else if (customApiCall == 1) {
			// setting custom parameters in the Map
			xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CORP_CUSTOM));
			Map<String, Object> customParamMap = new HashMap<>();
			String masterListVersionId = transactionInfo.getMasterListVersionId();
			customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
			customParamMap.put(KnConstants.ACTION, KnConstants.ACTION_GET_GROUP_LIST);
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
		}
		xdmRequest.setHierarchyType(hierarchy_type);
        xdmRequest.setHierarchyId(hierarchyId);
        KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            knLogger.debug(methodName, "XDM REQUEST - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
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
				if (!(obj instanceof KnXDMCorpGroupListRespDTO)) {
					knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}

				KnXDMCorpGroupListRespDTO xdmResp = (KnXDMCorpGroupListRespDTO) obj;
				knLogger.debug(methodName, "Processing XDM Server response - ",xdmResp);
				// resp.set
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
					// Success - populateXdmResp xdm success
					util.populateXdmResp((KnStatusInfo) resp, xdmResp);
					Collection<KnXDMCorpGroupDTO> xdmCorpGrpDto = xdmResp.getGroupList();
					KnGroupInfoList grpInfoList = new KnGroupInfoList();
					KnGroupInfo[] grpInfoArr = new KnGroupInfo[xdmCorpGrpDto.size()];
					int i = 0;
					for (KnXDMCorpGroupDTO corpGrp : xdmCorpGrpDto) {
						KnGroupInfo grpInfo = new KnGroupInfo();
						grpInfo.setGroupId(corpGrp.getGroupId());
						grpInfo.setGroupName(corpGrp.getGroupName());
						grpInfo.setGroupType(String.valueOf(corpGrp.getGroupType()));
						if (corpGrp.getAvatar() != null) {
							grpInfo.setAvatar(String.valueOf(corpGrp.getAvatar()));
						}
						grpInfo.setMemberCount(String.valueOf(corpGrp.getMemberCount()));
						grpInfo.setMaxGroupMemberLimitFlag(String.valueOf(corpGrp.getMaxGroupMemberLimitFlag()));
						grpInfo.setIsLargeGrp(String.valueOf(corpGrp.isLargeGrp()));
						if (corpGrp.getMcxGrpInd() != null) {
							grpInfo.setMcxGrpInd(String.valueOf(corpGrp.getMcxGrpInd()));
						}if (corpGrp.getVideoPermission() != null) {
                            grpInfo.setVideoPermission(String.valueOf(corpGrp.getVideoPermission()));
                        }
						List<String> ownerList = corpGrp.getOwnerIdList();
						String[] ownerListArray = ownerList.toArray(new String[0]);
						grpInfo.setOwnerIdList(ownerListArray);

						KnContactList finalContactList = new KnContactList();
						Collection<KnXDMCorpContactDTO> contactList = corpGrp.getSupervisorList();
						if (contactList != null && !contactList.isEmpty()) {
							KnContact[] contacts = new KnContact[contactList.size()];
							int j = 0;
							for (KnXDMCorpContactDTO contactDTO : corpGrp.getSupervisorList()) {
								KnContact contact = new KnContact();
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
						grpInfo.setGroupUri(corpGrp.getGroupUri());
						if (corpGrp.getGrpProfileId() != null) {
							grpInfo.setGrpProfileId(String.valueOf(corpGrp.getGrpProfileId()));
						}
						if (corpGrp.getRecordingFS() != null) {
							knLogger.debug(methodName, "corpGrp object-", corpGrp);
							grpInfo.setRecordingFS((corpGrp.getRecordingFS()));
							knLogger.debug(methodName, "valeu setting- ", grpInfo);
						}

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
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getGroupListResponsePopulationWithCount(respMsg.getPayLoad(), util, nextToken, fetchSize);
			} else {
				knLogger.error(methodName, "Unexpected Response status while receiving response from XDM Server");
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
	 * This method will be call from WCSR.
	 *
	 * @param transactionInfo
	 * @param authInfo
	 * @param corpId
	 * @param subscriberMdn
	 * @param groupId
	 * @return
	 * @throws KnCorpDelegationException
	 */
	public ICorpResponseDTO getSubsGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
			String corpId, String subscriberMdn, String groupId, KnConstants.HIERARCHY_TYPE hierarchy_type, KnConstants.INTERFACE_TYPE intfType)
			throws KnCorpDelegationException {
		return getSpecificGroupDetails(transactionInfo, authInfo, corpId, subscriberMdn, groupId,
				KnConstants.CLIENT_TYPE_WCSR, null, hierarchy_type, intfType);
	}

	/**
	 * This method will be call from CATUI.
	 *
	 * @param transactionInfo
	 * @param authInfo
	 * @param corpId
	 * @param subscriberMdn
	 * @param groupId
	 * @return
	 * @throws KnCorpDelegationException
	 */
	public ICorpResponseDTO getSubscSpecificGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
			String corpId, String subscriberMdn, String groupId, KnInContextIdInfo inContextIdInfo,
			KnConstants.HIERARCHY_TYPE corpHierarchyType, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
		return getSpecificGroupDetails(transactionInfo, authInfo, corpId, subscriberMdn, groupId,
				KnConstants.CLIENT_TYPE_CAT_UI, inContextIdInfo, corpHierarchyType, intfType);
	}

	public ICorpResponseDTO getSpecificGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
			String corpId, String subscriberMdn, String groupId, int clientType, KnInContextIdInfo inContextIdInfo,
			KnConstants.HIERARCHY_TYPE corpHierarchyType, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

		final String methodName = "getSpecificGroupDetails(KnTransactionInfo , KnAuthInfo , String, String, KnInContextIdInfo)";
		knLogger.info(methodName, "Entry point clientType - ", clientType);

		ICorpResponseDTO resp = new KnGroupDetailsResponse();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setClientType(clientType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setGroupId(groupId);
		xdmRequest.setOwnerMdn(subscriberMdn);
		xdmRequest.setETag(transactionInfo.getVersionId());
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_GROUPDETAILS));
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
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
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
					if(xdmResp.getHangTimeOut() != null) resp.setHangTimeOut(String.valueOf(xdmResp.getHangTimeOut()));
					if(xdmResp.getEmergHangTimeAddOn() != null) resp.setEmergHangTimeAddOn(String.valueOf(xdmResp.getEmergHangTimeAddOn()));
					if(xdmResp.getEmergOverrideDND() != null) resp.setEmergOverrideDND(String.valueOf(xdmResp.getEmergOverrideDND()));
					if(xdmResp.getEmergAutoFloorTimer() != null) resp.setEmergAutoFloorTimer(String.valueOf(xdmResp.getEmergAutoFloorTimer()));
					if (BROADCAST_GROUP_TYPE_VALUE.equalsIgnoreCase(grpType)) {
						resp.setOverrideDND(String.valueOf(xdmResp.getOverrideDND()));
					}
					if(xdmResp.getGroupOwner() != null) resp.setGroupOwner(xdmResp.getGroupOwner());
					if(xdmResp.getGroupCreatedBy() != null) resp.setGroupCreatedBy(String.valueOf(xdmResp.getGroupCreatedBy()));
					int i = 0;
					Collection<KnXDMCorpContactDTO> xdmContactDto = xdmResp.getGroupMembers();
					if (xdmContactDto != null && !xdmContactDto.isEmpty()) {
						KnContactInfoList contactInfoList = new KnContactInfoList();
						KnContactInfo[] contactArr = new KnContactInfo[xdmContactDto.size()];
						for (KnXDMCorpContactDTO xdmContact : xdmContactDto) {
							KnContactInfo contact = new KnContactInfo();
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
                            contact.setVideoCallPermission(xdmContact.getVideoCallInitiatePermission() + ","
                                    + xdmContact.getVideoCallReceivePermission() + "," + xdmContact.getVideoInCallPermission());

                            contactArr[i++] = contact;
						}
						contactInfoList.setContactInfo(contactArr);
						resp.setGroupMembers(contactInfoList);
						resp.setIsEmergGrp(String.valueOf(xdmResp.isEmergGrp()));
						resp.setIsLargeGrp(String.valueOf(xdmResp.isLargeGroup()));
						resp.setOSMListDetails(xdmResp.getOSMListDetails());
						if(xdmResp.getGroupProfileId()!=null) {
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
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getSpecificGroupDetailsResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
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
	 * This method will be invoked by CAT API while requesting for subscribers
	 * group list
	 *
	 * @param transactionInfo
	 * @param authInfo
	 * @param corpId
	 * @param mdn
	 * @param inContextIdInfo
	 * @return
	 * @throws KnCorpDelegationException
	 */
	public ICorpResponseDTO getSubscriberGroupList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
													  String mdn, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchy_type,
													  KnConstants.INTERFACE_TYPE intfType,
												      Integer fetchSize, Integer nextToken) throws KnCorpDelegationException {
		return getSubscriberSpecificGroupList(transactionInfo, authInfo, corpId, mdn, KnConstants.CLIENT_TYPE_SOAP,
				inContextIdInfo, hierarchy_type, intfType, fetchSize, nextToken);
	}

	/**
	 * This method will be invoked by WCSR API while requesting for subscribers
	 * group list
	 *
	 * @param transactionInfo
	 * @param authInfo
	 * @param corpId
	 * @param mdn
	 * @return
	 * @throws KnCorpDelegationException
	 */
	public ICorpResponseDTO getSubsGroupList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
			String mdn, KnConstants.HIERARCHY_TYPE hierarchy_type, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
		return getSubscriberSpecificGroupList(transactionInfo, authInfo, corpId, mdn, KnConstants.CLIENT_TYPE_WCSR,
				null, hierarchy_type, intfType,null, null);
	}

	public ICorpResponseDTO getSubscriberSpecificGroupList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
														   String mdn, int clientType, KnInContextIdInfo inContextIdInfo,
														   KnConstants.HIERARCHY_TYPE hierarchy_type, KnConstants.INTERFACE_TYPE intfType,
														   Integer fetchSize, Integer nextToken)
			throws KnCorpDelegationException {

		final String methodName = "getSubscriberSpecificGroupList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo )";
		knLogger.info(methodName, "Entry point clientType - ", clientType);
		ICorpResponseDTO resp = new KnGroupListResponse();
		KnXDMCorpSubscInfoRequestDTO xdmRequest = new KnXDMCorpSubscInfoRequestDTO();
		xdmRequest.setClientType(clientType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setSubscriberMdn(mdn);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBSCRIBERS_GRPLIST));
		xdmRequest.setHierarchyType(hierarchy_type);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setNextToken(nextToken);
		xdmRequest.setFetchSize(fetchSize);
		// setting custom parameters in the Map
		Map<String, Object> customParamMap = new HashMap<String, Object>();
		String masterListVersionId = transactionInfo.getMasterListVersionId();
		customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
		if (inContextIdInfo != null) {
			customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
			KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
			if (idStrArrList != null && idStrArrList.getValue().length > 0) {
				Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
				customParamMap.put(KnConstants.IDLIST, idListCollection);
			}
		}
		// customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
		xdmRequest.setCustomParamMap(customParamMap);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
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
					util.populateXdmResp((KnStatusInfo)resp, xdmResp);

					Collection<KnXDMCorpGroupDTO> xdmCorpGrpDto = xdmResp.getGroupList();
					KnGroupInfoList grpInfoList = new KnGroupInfoList();
					KnGroupInfo[] grpInfoArr = new KnGroupInfo[xdmCorpGrpDto.size()];
					int i = 0;
					for (KnXDMCorpGroupDTO corpGrp : xdmCorpGrpDto) {
						KnGroupInfo grpInfo = new KnGroupInfo();
						grpInfo.setGroupId(corpGrp.getGroupId());
						grpInfo.setGroupName(corpGrp.getGroupName());
						grpInfo.setGroupType(String.valueOf(corpGrp.getGroupType()));
						grpInfo.setAvatar(String.valueOf(corpGrp.getAvatar()));

						grpInfo.setMaxGroupMemberLimitFlag(String.valueOf(corpGrp.getMaxGroupMemberLimitFlag()));
						grpInfo.setMemberCount(String.valueOf(corpGrp.getMemberCount()));
						grpInfo.setIsLargeGrp(String.valueOf(corpGrp.isLargeGrp()));
						if (corpGrp.getMcxGrpInd() != null) {
							grpInfo.setMcxGrpInd(String.valueOf(corpGrp.getMcxGrpInd()));
						}
						KnContactList contactList = new KnContactList();
						Collection<KnXDMCorpContactDTO> privMem = corpGrp.getSupervisorList();
						if (privMem != null && !privMem.isEmpty()) {
							KnContact contactArr[] = new KnContact[privMem.size()];
							int j = 0;
							for (KnXDMCorpContactDTO contact : privMem) {
								KnContact knContact = new KnContact();
								knContact.setMdn(contact.getMdn());
								knContact.setDisplayName(contact.getName());
								if (contact.getSupervisor() != 0) {
									knContact.setSupervisor(String.valueOf(contact.getSupervisor()));
								}
								if (contact.getClientType() != 0) {
									knContact.setClientType(String.valueOf(contact.getClientType()));
								}
								if (contact.getBroadcaster() != 0) {
									knContact.setBroadcaster(String.valueOf(contact.getBroadcaster()));
								}
								if (contact.getLocWatcher() != 0) {
									knContact.setLocWatcher(String.valueOf(contact.getLocWatcher()));
								}
								knContact.setCallPermission(contact.getCallInitiatePermission() + ","
										+ contact.getCallReceivePermission() + "," + contact.getInCallPermission());
								contactArr[j++] = knContact;
							}
							contactList.setContact(contactArr);
							grpInfo.setPrivilegeMembers(contactList);
						}
						if(corpGrp.getGrpProfileId()!=null) {
							grpInfo.setGrpProfileId(String.valueOf(corpGrp.getGrpProfileId()));
						}
						grpInfoArr[i++] = grpInfo;
					}
					grpInfoList.setGroupInfo(grpInfoArr);
					resp.setGroupInfoList(grpInfoList);
					resp.setCount(xdmResp.getCount());
					util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);

				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
				}
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getGroupListResponsePopulation(respMsg.getPayLoad(), util);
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

	public KnStatusInfo modifySubscriberScanList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
			KnInContextIdInfo inContextIdInfo, String corpId, String mdn, KnCampGroupList addedScanGroupList,
			KnCampGroupList modifiedScanGroupList, KnStringArray removedScanGroupList, Integer mode,
			KnConstants.HIERARCHY_TYPE corpHierarchyType) throws KnCorpDelegationException {
		final String methodName = "modifySubscriberScanList(KnTransactionInfo , KnAuthInfo , String)";
		knLogger.info(methodName, "Entry point corpId - ", corpId);

		KnStatusInfo resp = new KnStatusInfo();
		KnXDMTalkGroupRequestDTO xdmRequest = new KnXDMTalkGroupRequestDTO();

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

		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setMode(mode);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_SUBSCRIBER_SCAN_LIST));
		xdmRequest.setMdn(mdn);
		xdmRequest.setETag(transactionInfo.getVersionId());
		xdmRequest.setAddedCampGrpList(getTalkGroupInfoDTOList(addedScanGroupList));
		xdmRequest.setModifiedCampGrpList(getTalkGroupInfoDTOList(modifiedScanGroupList));
		xdmRequest.setHierarchyType(corpHierarchyType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		List<KnXDMTalkGroupInfoDTO> removedCampGrpList = new ArrayList<KnXDMTalkGroupInfoDTO>();
		if (removedScanGroupList != null) {
			String[] grpIdArray = removedScanGroupList.getValue();
			if (grpIdArray != null) {
				for (String grpId : grpIdArray) {
					KnXDMTalkGroupInfoDTO campGroup = new KnXDMTalkGroupInfoDTO();
					campGroup.setGroupId(Integer.parseInt(grpId));
					removedCampGrpList.add(campGroup);
				}
			}
		}
		xdmRequest.setRemovedCampGrpList(removedCampGrpList);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				// response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server Success response");
				Object obj = respMsg.getPayLoad();
				if (obj == null) {
					knLogger.error(methodName, "Resp Payload is null - ");
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
							"Internal Server error. Resp Payload is null");
				}
				if (!(obj instanceof KnXDMCorpRespDTO)) {
					knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}

				KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
				knLogger.debug(methodName, "Processing XDM Server response - ");
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
					util.populateXdmResp(resp, xdmResp);
					util.populateXDMFailureDetails(resp, xdmResp);
					if (xdmResp.getEtag() != null) {
						transactionInfo.setVersionId(xdmResp.getEtag());
					}
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails(resp, xdmResp);
				}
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
			throw e;
		} catch (Exception e) {
			throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
		} finally {
			knLogger.debug(methodName, "Exit point - ");
		}
		return resp;
	}

	private List<KnXDMTalkGroupInfoDTO> getTalkGroupInfoDTOList(KnCampGroupList campGroupList) {
		List<KnXDMTalkGroupInfoDTO> talkGroupInfoDTOs = new ArrayList<KnXDMTalkGroupInfoDTO>();
		if (campGroupList != null) {
			KnCampGroup[] campGroupArray = campGroupList.getCampGroup();
			if (campGroupArray != null) {
				for (KnCampGroup campGroup : campGroupArray) {
					KnXDMTalkGroupInfoDTO talkGroupInfoDTO = new KnXDMTalkGroupInfoDTO();
					talkGroupInfoDTO.setGroupId(Integer.parseInt(campGroup.getGroupId()));
					talkGroupInfoDTO.setGroupName(String.valueOf(campGroup.getGroupName()));
					if (campGroup.getPriority() != null) {
						talkGroupInfoDTO.setPriority(Integer.parseInt(campGroup.getPriority()));
					}
					// else {
					// talkGroupInfoDTO.setPriority(KnCorpServiceConstants.NO_PRIORITY);
					// }
					if (campGroup.getChannel() != null) {
						talkGroupInfoDTO.setChannel(Integer.parseInt(campGroup.getChannel()));
					}
					talkGroupInfoDTOs.add(talkGroupInfoDTO);
				}
			}
		}
		return talkGroupInfoDTOs;
	}

	public ICorpResponseDTO getSubscriberScanList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
			String corpId, String mdn, KnConstants.HIERARCHY_TYPE hierarchy_type,  KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {
		final String methodName = "getSubscriberScanList(KnTransactionInfo , KnAuthInfo , String)";
		knLogger.info(methodName, "Entry point corpId - ", corpId);

		ICorpResponseDTO resp = new KnCampGroupListResponse();
		KnXDMTalkGroupRequestDTO xdmRequest = new KnXDMTalkGroupRequestDTO();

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
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBSCRIBER_SCAN_LIST));
		xdmRequest.setCorpId(corpId);
		xdmRequest.setMdn(mdn);
		xdmRequest.setHierarchyType(hierarchy_type);
		xdmRequest.setClientType(Integer.valueOf(authInfo.getClientInfo().getClientType()));
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		if (transactionInfo.getVersionId() != null) {
			xdmRequest.setETag(transactionInfo.getVersionId());
		} else {
			xdmRequest.setETag("-1");
		}
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				// response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
				knLogger.info(methodName, "Recieved XDM Server Success response");
				Object obj = respMsg.getPayLoad();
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
					KnCampGroup[] campGroup = new KnCampGroup[xdmTalkGroupInfoDTOs.size()];
					for (int i = 0; i < xdmTalkGroupInfoDTOs.size(); i++) {
						KnXDMTalkGroupInfoDTO xdmTalkGroupInfoDTO = xdmTalkGroupInfoDTOs.get(i);
						KnCampGroup group = new KnCampGroup();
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
					KnCampGroupList campGroupList = new KnCampGroupList();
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
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getSubscriberScanListResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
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
			throw e;
		} catch (Exception e) {
			throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
		} finally {
			knLogger.debug(methodName, "Exit point - ");
		}
		return resp;
	}

	public ICorpResponseDTO getPoCLinkedGroupList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
															  String corpId, KnInContextIdInfo inContextIdInfo,
															  String eTag, KnConstants.HIERARCHY_TYPE hierarchy_type,
															  KnConstants.INTERFACE_TYPE intfType)
			throws KnCorpDelegationException {
		final String methodName = "getPoCLinkedGroupList(KnTransactionInfo , KnAuthInfo , KnLinkedGroupInfoRequest)";
		knLogger.info(methodName, "Entry");

		ICorpResponseDTO resp = new KnPoCLinkedGroupListResponse();
		KnXDMLinkedGroupInfoRequestDTO xdmRequest = new KnXDMLinkedGroupInfoRequestDTO();

		// setting custom parameters in the Map
		Map<String, Object> customParamMap = new HashMap<String, Object>();
		if (inContextIdInfo != null) {
			customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
			KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
			if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
				Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
				customParamMap.put(KnConstants.IDLIST, idListCollection);
			}
		}

		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_POC_LINKED_GROUP_LIST));
		xdmRequest.setCorpId(corpId);
		xdmRequest.setETag(eTag);
		xdmRequest.setHierarchyType(hierarchy_type);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				// response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
				knLogger.info(methodName, "Recieved XDM Server Success response");
				Object obj = respMsg.getPayLoad();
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
					KnLinkedGroupInfo[] subsGrpArr = new KnLinkedGroupInfo[subscGroupList.size()];
					int i = 0;
					for (KnXDMCorpGroupDTO subscGroup : subscGroupList) {
						KnLinkedGroupInfo group = new KnLinkedGroupInfo();
						knLogger.debug(methodName, "subscGroup groupid  ", (String.valueOf(subscGroup.getGroupId())));
						group.setGroupId(String.valueOf(subscGroup.getGroupId()));
						knLogger.debug(methodName, "GroupNameSK3 ", (String.valueOf(subscGroup.getGroupName())));
						group.setGroupName(String.valueOf(subscGroup.getGroupName()));
						group.setGroupMdn(subscGroup.getOwnerMdn());
						group.setGroupType(String.valueOf(subscGroup.getGroupType()));

						subsGrpArr[i] = group;
						i++;
					}
					KnLinkedGroupInfoList linkedGroupInfoList = new KnLinkedGroupInfoList();
					linkedGroupInfoList.setLinkedGroupInfo(subsGrpArr);

					resp.setLinkedGroupInfoList(linkedGroupInfoList);
					util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
					if (xdmResp.getEtag() != null) {
						transactionInfo.setVersionId(xdmResp.getEtag());
					}
				} else {
					util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
				}
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getPoCLinkedGroupListResponsePopulation(respMsg.getPayLoad(), util);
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
			throw e;
		} catch (Exception e) {
			throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
		} finally {
			knLogger.debug(methodName, "Exit point - ");
		}
		return resp;
	}

	/**
	 * This method is to prepare the communication dto and send request to XDM
	 * and populate back the beans from communication dto received from XDM
	 * 
	 * @param transactionInfo
	 * @param authInfo
	 * @param corpId
	 * @param subscriberMdn
	 * @param inContextIdInfo
	 * @return
	 * @throws KnCorpDelegationException
	 */

	public KnStatusInfo removeSubscribersAllGroups(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
			String corpId, String subscriberMdn, KnInContextIdInfo inContextIdInfo,
			KnConstants.HIERARCHY_TYPE hierarchy_type) throws KnCorpDelegationException {

		final String methodName = "removeSubscribersAllGroups(KnTransactionInfo, KnAuthInfo, String, String)";
		knLogger.entry(methodName);
		KnStatusInfo resp = new KnStatusInfo();
		KnXDMCorpSubscInfoRequestDTO xdmRequest = new KnXDMCorpSubscInfoRequestDTO();
		xdmRequest.setCorpId(corpId);
		xdmRequest.setSubscriberMdn(subscriberMdn);
		xdmRequest.setETag(transactionInfo.getVersionId());
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_REMOVE_SUB_FROM_ALLGROUPS));
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		// setting custom parameters in the Map
		Map<String, Object> customParamMap = new HashMap<>();
		String masterListVersionId = transactionInfo.getMasterListVersionId();
		customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
		if (inContextIdInfo != null) {
			customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
			KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
			if (idStrArrList != null && idStrArrList.getValue().length > 0) {
				Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
				customParamMap.put(KnConstants.IDLIST, idListCollection);
			}
		}
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setHierarchyType(hierarchy_type);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				// response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
				if (obj == null) {
					knLogger.error(methodName, "Resp Payload is null - ");
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
							"Internal Server error. Resp Payload is null");
				}
				if (!(obj instanceof KnXDMCorpRespDTO)) {
					knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}

				KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
				knLogger.debug(methodName, "Processing XDM Server response - ");
				// resp.set
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
					// Success - populateXdmResp xdm success
					transactionInfo.setVersionId(xdmResp.getEtag());
					util.populateXdmResp(resp, xdmResp);
					util.populateXDMFailureDetails(resp, xdmResp);
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails(resp, xdmResp);
				}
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
		}
		knLogger.debug(methodName, "Exit point");
		return resp;
	}

    public KnStatusInfo modifySubscriberTGList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
                                               String corpId, String subscriberMdn, KnAddlTalkGroupList addedAddlTalkGroupList,
                                               KnAddlTalkGroupList modifedAddlTalkGroupList, KnStringArray removedGroupIds,
                                               KnConstants.HIERARCHY_TYPE corpHierarchyType) throws KnCorpDelegationException {
        final String methodName = "modifySubscriberTGList(KnTransactionInfo , KnAuthInfo , String)";
        knLogger.info(methodName, "Entry point corpId - ", corpId);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMAddlTalkGroupRequestDTO xdmRequest = new KnXDMAddlTalkGroupRequestDTO();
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
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_SUBSCRIBER_TG_LIST));
        xdmRequest.setMdn(subscriberMdn);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setAddedAddlTgList(util.getTalkGroupInfoDTOList(addedAddlTalkGroupList));
        xdmRequest.setModifiedAddlTgList(util.getTalkGroupInfoDTOList(modifedAddlTalkGroupList));
        xdmRequest.setHierarchyType(corpHierarchyType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
        List<KnXDMAddlTalkGroupInfoDTO> removedTGList = new ArrayList<>();
        if (removedGroupIds != null) {
            String[] grpIdArray = removedGroupIds.getValue();
            if (grpIdArray != null) {
                for (String grpId : grpIdArray) {
                    KnXDMAddlTalkGroupInfoDTO tgList = new KnXDMAddlTalkGroupInfoDTO();
                    tgList.setGroupId(Integer.valueOf(grpId));
                    removedTGList.add(tgList);
                }
            }
        }
        xdmRequest.setRemovedAddlTgList(removedTGList);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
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

    public ICorpResponseDTO getSubscriberTGList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
                                                String corpId, String subscriberMdn, KnConstants.HIERARCHY_TYPE corpHierarchyType,
                                                KnConstants.INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {
        final String methodName = "getSubscriberTGList(KnTransactionInfo , KnAuthInfo , String)";
        knLogger.info(methodName, "Entry point corpId - ", corpId);
        ICorpResponseDTO resp = new KnAddlTalkGroupResponse();
        KnXDMAddlTalkGroupRequestDTO xdmRequest = new KnXDMAddlTalkGroupRequestDTO();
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
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBSCRIBER_TG_LIST));
        xdmRequest.setMdn(subscriberMdn);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setHierarchyType(corpHierarchyType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
				if (obj instanceof KnXDMTalkGroupRespDTO) {
					KnXDMTalkGroupRespDTO xdmResp = (KnXDMTalkGroupRespDTO) obj;
					knLogger.debug(methodName, "Processing XDM Server response - ");
					// resp.set
					int xdmStatus = xdmResp.getResponseStatus();
					if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
						Collection<KnXDMAddlTalkGroupInfoDTO> addlTalkGroupInfoDTOS = xdmResp.getAddlTalkGroupInfo();
						knLogger.debug(methodName, "addlTalkGroupInfoDTOS ", addlTalkGroupInfoDTOS);
						if(addlTalkGroupInfoDTOS != null){
							KnAddlTalkGroup[] addlTalkGroupsArr = new KnAddlTalkGroup[addlTalkGroupInfoDTOS.size()];
							int i = 0;
							for (KnXDMAddlTalkGroupInfoDTO addlTalkGroupInfoDTO : addlTalkGroupInfoDTOS) {
								KnAddlTalkGroup addlTalkGroup = new KnAddlTalkGroup();
								addlTalkGroup.setGroupId(String.valueOf(addlTalkGroupInfoDTO.getGroupId()));
								addlTalkGroup.setZoneId(String.valueOf(addlTalkGroupInfoDTO.getZoneId()));
								addlTalkGroup.setZoneName(addlTalkGroupInfoDTO.getZoneName());
								addlTalkGroup.setChannelId(String.valueOf(addlTalkGroupInfoDTO.getChannelId()));
								addlTalkGroupsArr[i] = addlTalkGroup;
								i++;
							}
							KnAddlTalkGroupList addlTalkGroupList = new KnAddlTalkGroupList();
							addlTalkGroupList.setAddlTalkGroup(addlTalkGroupsArr);
							resp.setAddlTGList(addlTalkGroupList);
						}
						util.populateXdmResp((KnStatusInfo) resp, xdmResp);
						util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
					} else {
						knLogger.error(methodName, "Propcessing Failure response from XDM Server");
						util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
					}
				} else {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }
            } else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getSubscriberTGListResponsePopulation(respMsg.getPayLoad(), util);
            }else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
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

    public KnStatusInfo deleteTGList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
                                     String corpId, String subscriberMdn, KnConstants.HIERARCHY_TYPE corpHierarchyType)
            throws KnCorpDelegationException {
        final String methodName = "deleteTGList(KnTransactionInfo , KnAuthInfo , String)";
        knLogger.info(methodName, "Entry point corpId - ", corpId);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMAddlTalkGroupRequestDTO xdmRequest = new KnXDMAddlTalkGroupRequestDTO();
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
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_SUBSCRIBER_TG_LIST));
        xdmRequest.setMdn(subscriberMdn);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setHierarchyType(corpHierarchyType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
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

	public KnStatusInfo modifyGroupsUGWConfig(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
									 String corpId, String groupId,String ugwConfig, KnConstants.HIERARCHY_TYPE corpHierarchyType)
			throws KnCorpDelegationException {
		final String methodName = "delegator.modifyGroupsUGWConfig()";
		knLogger.info(methodName, "Entry point corpId - ", corpId," groupId :",groupId);
		knLogger.debug("ugwConfig :",ugwConfig);
		KnStatusInfo resp = new KnStatusInfo();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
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
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setGroupId(groupId);
		xdmRequest.setUgwConfig(ugwConfig);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_GROUP_UGW_CONFIG));
		//xdmRequest.setETag(transactionInfo.getVersionId());
		xdmRequest.setHierarchyType(corpHierarchyType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest xdmRequest:",xdmRequest);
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

	public ICorpResponseDTO getGroupsUGWConfigDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, String groupId,KnInContextIdInfo inContextIdInfo,
													  KnConstants.HIERARCHY_TYPE hierarchy_type, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

		final String methodName = "getGroupsUGWConfigDetails(KnTransactionInfo, KnAuthInfo, String, String, String)";
		knLogger.entry(methodName);
		ICorpResponseDTO resp = new KnJsonGroupUGWConfigDetailsResponse();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setGroupId(groupId);
		xdmRequest.setETag(transactionInfo.getVersionId());
		//TODO: create new operationTye in XDM for GetGroupsUGWConfigDetails
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_GROUPS_UGW_CONFIG));
		xdmRequest.setVersion(CORP_SOAP_VERSION);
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
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setHierarchyType(hierarchy_type);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				// response code INPROGRESS got from Request Response Framework
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getGroupUgwConfigDetailsResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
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

	public KnStatusInfo modifyBulkGroupProperties(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, String avatar, KnInContextIdInfo inContextIdInfo
			, KnConstants.HIERARCHY_TYPE hierarchy_type, KnJsonModifyGroupPropertyDetailsRequest modifyGroupPropertyDetailsRequest, String maxModifyBulkGroup) throws KnCorpDelegationException {

		final String methodName = "modifyBulkGroupProperties(KnTransactionInfo, KnAuthInfo, String, String, KnContactList, KnStringArray, KnContactList)";
		knLogger.entry(methodName);
		KnStatusInfo resp = new KnStatusInfo();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setETag(transactionInfo.getVersionId());
		//TODO: create new operationTye in XDM for modifyBulkGroupProperties
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_CORPGROUP_PROPERTIES));
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		// setting custom parameters in the Map
		Map<String, Object> customParamMap = new HashMap<>();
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
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setHierarchyType(hierarchy_type);
		KnMessage respMsg;
		KnJsonGrpPropertyList groupPropertyList = modifyGroupPropertyDetailsRequest.getGroupPropertyList();
		if (Objects.nonNull(groupPropertyList) && Objects.nonNull(groupPropertyList.getGroupProperty())) {
			if (null != maxModifyBulkGroup && groupPropertyList.getGroupProperty().size() > Integer.parseInt(maxModifyBulkGroup)) {
				knLogger.debug(methodName, "Group property list received in the request exceeds the configured value -", maxModifyBulkGroup);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INVALID_REQ_LIST, KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE);
			}
		} else {
			knLogger.debug(methodName, "Group property list or group property is null or empty -");
			throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT, KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE);
		}

		List<KnXDMGroupPropertyInfoDTO> propertyInfoDTOS = new ArrayList<>();
		for (KnJsonGrpPropertyInfo knJsonGrpPropertyInfo : groupPropertyList.getGroupProperty()) {
			KnXDMGroupPropertyInfoDTO propertyInfoDTO = new KnXDMGroupPropertyInfoDTO();
			propertyInfoDTO.setGroupId(knJsonGrpPropertyInfo.getGroupId());
			propertyInfoDTO.setRecordingFS(knJsonGrpPropertyInfo.getRecordingFS());
			propertyInfoDTO.setUgwInterop(knJsonGrpPropertyInfo.getUgwInterop());
			propertyInfoDTOS.add(propertyInfoDTO);
		}

		xdmRequest.setGroupPropertyList(propertyInfoDTOS);
		knLogger.info(methodName, "request to XDM Server ", xdmRequest);

		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest xdmRequest:", xdmRequest);
			respMsg = getRespMsg(xdmRequest, true);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);

			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Received XDM Server Success response");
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
				knLogger.error(methodName, "Unexpected Response status while receiving response from XDM Server");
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
	 * Delegates the groupRehome operation to the XDM Server.
	 * This method rehomes the specified groups to a new PoC Home.
	 *
	 * @param transactionInfo  the transaction information
	 * @param authInfo         the authorization information
	 * @param extcorpId        the external corporate ID
	 * @param groupIds         the list of group IDs to be rehomed
	 * @param pocHomeId        the target PoC Home ID
	 * @param hierarchy_type   the hierarchy type
	 * @return KnStatusInfo    the status of the operation
	 * @throws KnCorpDelegationException if delegation fails
	 */
	public KnStatusInfo groupRehome(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String extcorpId,
			KnStringArray groupIds, String pocHomeId,
			KnConstants.HIERARCHY_TYPE hierarchy_type) throws KnCorpDelegationException {

		final String methodName = "groupRehome(KnTransactionInfo, KnAuthInfo, String, KnStringArray, String)";
		knLogger.entry(methodName);
		KnStatusInfo resp = new KnStatusInfo();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setCorpId(extcorpId);
		xdmRequest.setETag(transactionInfo.getVersionId());
		xdmRequest.setHierarchyType(hierarchy_type);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GROUP_REHOME));

		// setting custom parameters in the Map
		Map<String, Object> customParamMap = new HashMap<>();
		String masterListVersionId = transactionInfo.getMasterListVersionId();
		customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);

		// Set groupIds for rehome
		if (groupIds != null && groupIds.getValue() != null && groupIds.getValue().length > 0) {
			Collection<String> groupIdCollection = Arrays.asList(groupIds.getValue());
			customParamMap.put("GROUP_IDS", groupIdCollection);
		}
		// Set pocHomeId for rehome
		customParamMap.put("POC_HOME_ID", pocHomeId);

		xdmRequest.setCustomParamMap(customParamMap);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Received XDM Server Success response");
				Object obj = respMsg.getPayLoad();
				if (obj == null) {
					knLogger.error(methodName, "Resp Payload is null - ");
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
							"Internal Server error. Resp Payload is null");
				}
				if (!(obj instanceof KnXDMCorpRespDTO)) {
					knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}

				KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
				knLogger.debug(methodName, "Processing XDM Server response - ");
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
					util.populateXdmResp(resp, xdmResp);
					util.populateXDMFailureDetails(resp, xdmResp);
				} else {
					knLogger.error(methodName, "Processing Failure response from XDM Server");
					util.populateFailureDetails(resp, xdmResp);
				}
			} else {
				knLogger.error(methodName, "Unexpected Response status while receiving response from XDM Server");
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
			knLogger.debug(methodName, "Exit point - ", resp);
		}
		return resp;
	}

	private KnMessage getRespMsg(Object object, Boolean sync) throws KnMessageException {
		knLogger.debug("getRespMsg", "Entered into getRespMsg", KnCorpSoapPropConf.getInstance().isUpgradeCompleted());
		if (KnCorpSoapPropConf .getInstance().isUpgradeCompleted()) {
			return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPWriteQueueInfo, KnMessage.class);
		} else {
			return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPQueueInfo, KnMessage.class);
		}
	}

    /**
     * Converts a KnJsonGrpSharedCorpInfo to KnXDMCorpGrpSharedCorpListDTO.
     * Used for addedGroupShareList and removedGroupShareList mapping.
     */
    private KnXDMCorpGrpSharedCorpListDTO buildXdmSharedCorpDTO(KnJsonGrpSharedCorpInfo src) {
        KnXDMCorpGrpSharedCorpListDTO dto = new KnXDMCorpGrpSharedCorpListDTO();
        dto.setExtCorpID(src.getExtCorpID());
        if (src.getIntCorpID() != null)
            dto.setIntCorpID(Integer.parseInt(src.getIntCorpID()));
        if (src.getGroupMemberProps() != null) {
            KnCorpGroupMemberProp memberProp = src.getGroupMemberProps();
            KnXDMGroupMdnInfoDTO xdmGroupMemInfo = new KnXDMGroupMdnInfoDTO();
            if (memberProp.getSupervisor() != null)
                xdmGroupMemInfo.setSupervisor(Integer.parseInt(memberProp.getSupervisor()));
            if (memberProp.getIsBroadcaster() != null)
                xdmGroupMemInfo.setBroadcaster(Integer.parseInt(memberProp.getIsBroadcaster()));
            if (memberProp.getCallPermission() != null && !memberProp.getCallPermission().trim().isEmpty()) {
                String[] callPermissionArr = memberProp.getCallPermission().split(",");
                if (callPermissionArr[0] != null)
                    xdmGroupMemInfo.setCallInitiatePermission(Integer.parseInt(callPermissionArr[0]));
                if (callPermissionArr[1] != null)
                    xdmGroupMemInfo.setCallReceivePermission(Integer.parseInt(callPermissionArr[1]));
                if (callPermissionArr[2] != null)
                    xdmGroupMemInfo.setInCallPermission(Integer.parseInt(callPermissionArr[2]));
            }
            if (memberProp.getIsLocWatcher() != null)
                xdmGroupMemInfo.setLocWatcher(Integer.parseInt(memberProp.getIsLocWatcher()));
            if (memberProp.getIsOsmAuthorized() != null)
                xdmGroupMemInfo.setIsOSMAuthorize(Integer.parseInt(memberProp.getIsOsmAuthorized()));
            dto.setGroupMemberProps(xdmGroupMemInfo);
        }
        if (src.getHierarchyList() != null && !src.getHierarchyList().isEmpty()) {
            List<KnXDMHierarchyInfo> xdmHierarchyList = new ArrayList<>();
            for (KnJsonGrpHierarchyInfo hierEntry : src.getHierarchyList()) {
                KnXDMHierarchyInfo xdmHierInfo = new KnXDMHierarchyInfo();
                if (hierEntry.getOwnerHierarchyId() != null)
                    xdmHierInfo.setOwnerHierarchyId(hierEntry.getOwnerHierarchyId());
                if (hierEntry.getSharedHierarchyId() != null)
                    xdmHierInfo.setSharedHierarchyId(hierEntry.getSharedHierarchyId());
                if (hierEntry.getSharedHierarchyName() != null)
                    xdmHierInfo.setSharedHierarchyName(hierEntry.getSharedHierarchyName());
                xdmHierarchyList.add(xdmHierInfo);
            }
            dto.setHierarchyList(xdmHierarchyList);
        }
        return dto;
    }}
