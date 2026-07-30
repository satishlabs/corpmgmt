/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import java.util.*;
import java.util.stream.Collectors;

import com.kodiak.common.commdto.common.KnXDMCorpGroupDTO;
import com.kodiak.common.commdto.common.KnXDMCorpGroupProfileDTO;
import com.kodiak.common.commdto.common.KnXDMCorpGrpSharedCorpListDTO;
import com.kodiak.common.commdto.common.KnXDMGroupMdnInfoDTO;
import com.kodiak.common.commdto.common.KnXDMHierarchyInfo;
import com.kodiak.common.commdto.request.KnXDMCorpGroupInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMCorpGroupProfileRequestDTO;
import com.kodiak.common.commdto.request.KnXDMCreateBulkGroupReqDTO;
import com.kodiak.common.commdto.request.KnXDMDeleteBulkGroupReqDTO;
import com.kodiak.common.commdto.response.KnXDMCorpGroupInfoRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpGroupListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpGroupProfileResponseDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnConstants.HIERARCHY_TYPE;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGroup;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGroupList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupMemberProp;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGroupProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyGroupProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

public class KnCorpGroupProfileMgmtXDMDelegator {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpGroupProfileMgmtXDMDelegator.class);

	KnQueuInfo xdmCORPQueueInfo = null;
	KnQueuInfo xdmCORPWriteQueueInfo = null;
	private KnCorpServiceError errorMapperUtil;
	private KnCorpDelegatorUtil util;
	private KnReqResPopulationUtil resPopulationUtil;

	public KnCorpGroupProfileMgmtXDMDelegator(KnCorpServiceError errorMapper) {
		String methodName = "KnCorpGroupProfileMgmtXDMDelegator()";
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

	public KnStatusInfo createGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
			KnJsonGroupProfileInfo grpProfileInfo, KnConstants.HIERARCHY_TYPE hierarchyType,String hierarchyId)
			throws KnCorpDelegationException {

		final String methodName = "createUserProfile()";
		knLogger.debug(methodName, "corpId -", corpId, "grpProfileInfo -", grpProfileInfo);
		// Changed from KnStatusInfo to KnJsonGroupProfileDetailsResponse to capture groupProfileId
		KnJsonGroupProfileDetailsResponse resp = new KnJsonGroupProfileDetailsResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpGroupProfileRequestDTO xdmRequest = new KnXDMCorpGroupProfileRequestDTO();
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_GROUP_PROFILE));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		// xdmRequest.setClientType(Integer.valueOf(authInfo.getClientInfo().getClientType()));
		xdmRequest.setETag(txnInfo.getVersionId());
		customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
		xdmRequest.setCustomParamMap(customParamMap);

		xdmRequest.setGrpProfileName(grpProfileInfo.getGrpProfileName());

		if (grpProfileInfo.getGrpType() != null)
			xdmRequest.setGrpType(Integer.valueOf(grpProfileInfo.getGrpType()));

		if (grpProfileInfo.getGrpAvatar() != null)
			xdmRequest.setGrpAvatar(Integer.valueOf(grpProfileInfo.getGrpAvatar()));

		if (grpProfileInfo.getGrpServiceType() != null)
			xdmRequest.setGrpServiceType(Integer.valueOf(grpProfileInfo.getGrpServiceType()));

		xdmRequest.setGrpOSMListId(grpProfileInfo.getGrpOSMListId());

		if (grpProfileInfo.getAudioCutIn() != null)
			xdmRequest.setAudioCutIn(Integer.valueOf(grpProfileInfo.getAudioCutIn()));

		if (grpProfileInfo.getMcxGroup() != null)
			xdmRequest.setMcxGroup(Integer.valueOf(grpProfileInfo.getMcxGroup()));

		if (grpProfileInfo.getGrpType()!=null && grpProfileInfo.getGrpType().equals(BROADCAST_GROUP_TYPE_VALUE) && null != grpProfileInfo.getOverrideDND()) {
			xdmRequest.setOverrideDND(Integer.parseInt(grpProfileInfo.getOverrideDND()));
		}

		if(grpProfileInfo.getGrpShared()!=null){
			xdmRequest.setGrpShared(Integer.parseInt(grpProfileInfo.getGrpShared()));
		}
		if (null != grpProfileInfo.getUgwInterop()) {
			xdmRequest.setUgwInterop(grpProfileInfo.getUgwInterop());
		}
        if(hierarchyId!=null){
            xdmRequest.setHierarchyId(hierarchyId);
        }

		if(grpProfileInfo.getGrpSharedCopList()!=null){
			List<KnXDMCorpGrpSharedCorpListDTO> xdmCorpGrpSharedCorpList = new ArrayList<>();
			for(KnJsonGrpSharedCorpInfo knJsonGrpSharedCorp : grpProfileInfo.getGrpSharedCopList()) {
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
					if(memberProp.getIsLocWatcher()!=null)
						xdmGroupMemInfo.setLocWatcher(Integer.parseInt(memberProp.getIsLocWatcher()));
					if(memberProp.getIsOsmAuthorized()!=null)
					xdmGroupMemInfo.setIsOSMAuthorize(Integer.parseInt(memberProp.getIsOsmAuthorized()));

					xdmCorpGrpSharedCorpListDTO.setGroupMemberProps(xdmGroupMemInfo);
				}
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
			xdmRequest.setSharedCorpList(xdmCorpGrpSharedCorpList);
		}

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
				// Changed from KnXDMCorpRespDTO to KnXDMCorpGroupProfileResponseDTO to extract groupProfileId
				if (obj instanceof KnXDMCorpGroupProfileResponseDTO) {
					KnXDMCorpGroupProfileResponseDTO xdmResp = (KnXDMCorpGroupProfileResponseDTO) obj;
					knLogger.debug(methodName, "Processing XDM Server response - ");
					// resp.set
					int xdmStatus = xdmResp.getResponseStatus();
					if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        // NEW: Extract groupProfileId from XDM response and set in Corp response
                        KnJsonGroupProfile groupProfile = new KnJsonGroupProfile();
                        knLogger.info(methodName,"xdmResp.getGroupProfile() - "+xdmResp.getGroupProfile());
                        if (xdmResp.getGroupProfile() != null && !xdmResp.getGroupProfile().isEmpty()) {
                            KnXDMCorpGroupProfileDTO xdmGroupProfileDTO = xdmResp.getGroupProfile().get(0);
                            if (xdmGroupProfileDTO != null && xdmGroupProfileDTO.getGrpProfileId() != null) {
                                groupProfile.setGrpProfileId(String.valueOf(xdmGroupProfileDTO.getGrpProfileId()));
                                knLogger.info(methodName, "Extracted groupProfileId from XDM response: " +
                                        xdmGroupProfileDTO.getGrpProfileId());
                            }
                        }
                        resp.setGrpProfileDetails(groupProfile);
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

	public KnJsonGroupProfileListResponse getGroupProfileList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			String corpId, String startIndex, String fetchSize, HIERARCHY_TYPE hierarchyType, String hierarchyId)
			throws KnCorpDelegationException {
		final String methodName = "getGroupProfileList()";
		knLogger.debug(methodName, "corpId -", corpId, " startIndex -", startIndex," fetchSize -", fetchSize);
		KnJsonGroupProfileListResponse resp = new KnJsonGroupProfileListResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpGroupProfileRequestDTO xdmRequest = new KnXDMCorpGroupProfileRequestDTO();
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_GROUP_PROFILE_LIST));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		// xdmRequest.setClientType(Integer.valueOf(authInfo.getClientInfo().getClientType()));
		xdmRequest.setETag(txnInfo.getVersionId());
		customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
		xdmRequest.setCustomParamMap(customParamMap);
		if (startIndex != null)
		xdmRequest.setStartIndex(Integer.valueOf(startIndex));
		if (fetchSize != null)
		xdmRequest.setFetchSize(Integer.valueOf(fetchSize));
        if(hierarchyId!=null){
            xdmRequest.setHierarchyId(hierarchyId);
        }
		KnMessage respMsg;

		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			knLogger.debug(methodName, "xdmRequest -", xdmRequest);
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
				if (obj instanceof KnXDMCorpGroupProfileResponseDTO) {
					KnXDMCorpGroupProfileResponseDTO xdmResp = (KnXDMCorpGroupProfileResponseDTO) obj;
					knLogger.debug(methodName, "Processing XDM Server response - ");
					// resp.set
					int xdmStatus = xdmResp.getResponseStatus();
					if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
						util.populateXdmResp(resp, xdmResp);
						if(xdmResp.getGroupProfile()!=null) {
							knLogger.debug(methodName, "XDM group profile response -  ",xdmResp.getGroupProfile());
							KnJsonGroupProfileList groupProfileList = new KnJsonGroupProfileList();
							List<KnJsonGroupProfile> groupProfiles=new ArrayList<KnJsonGroupProfile>();
							for (KnXDMCorpGroupProfileDTO groupProfile : xdmResp.getGroupProfile()) {
								KnJsonGroupProfile profile= new KnJsonGroupProfile();
								profile.setGrpProfileId(String.valueOf(groupProfile.getGrpProfileId()));
								if(groupProfile.getGrpCount() != null){
									profile.setGrpCount(String.valueOf(groupProfile.getGrpCount()));
								}
								profile.setGrpProfileName(groupProfile.getGrpProfileName());
								profile.setGrpType(String.valueOf(groupProfile.getGrpType()));
								profile.setGrpServiceType(String.valueOf(groupProfile.getGrpServiceType()));
								if(groupProfile.getOverrideDND() != null) {
									profile.setOverrideDND(String.valueOf(groupProfile.getOverrideDND()));
								}
								if(groupProfile.getGrpShared()!=null)
									profile.setGrpShared(String.valueOf(groupProfile.getGrpShared()));
								if (groupProfile.getGrpShared() != null) {
									profile.setGrpShared(String.valueOf(groupProfile.getGrpShared()));
									List<KnXDMCorpGrpSharedCorpListDTO> xdmsharedCorpList = groupProfile.getSharedCorpList();
									if (xdmsharedCorpList != null && !xdmsharedCorpList.isEmpty()) {
										List<KnJsonGrpSharedCorpInfo> grpSharedCopList = new ArrayList<>();
										xdmsharedCorpList.forEach(xdmsharedCorp -> {
													KnJsonGrpSharedCorpInfo sharedCorpInfo = new KnJsonGrpSharedCorpInfo();
													if (xdmsharedCorp.getExtCorpID() != null)
														sharedCorpInfo.setExtCorpID(xdmsharedCorp.getExtCorpID());
													if (xdmsharedCorp.getIntCorpID() != null)
														sharedCorpInfo.setIntCorpID(String.valueOf(xdmsharedCorp.getIntCorpID()));

												grpSharedCopList.add(sharedCorpInfo);
												}
										);
										profile.setGrpSharedCopList(grpSharedCopList);
									}
								}
								if(groupProfile.getUgwInterop()!=null) {
									profile.setUgwInterop(String.valueOf(groupProfile.getUgwInterop())); }
								groupProfiles.add(profile);
							}
							groupProfileList.setGrpProfileDetails(groupProfiles);
							resp.setGrpProfileList(groupProfileList);
							resp.setTotalGrpProfilesCount(String.valueOf(xdmResp.getTotalGroupProfilesCount()));
						}
						
					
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
	
	public KnJsonGroupProfileDetailsResponse getGroupProfileDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			String corpId, String grpProfileId, String grpProfileName, KnInContextIdInfo inContextIdInfo, HIERARCHY_TYPE hierarchyType)
			throws KnCorpDelegationException {
		
		final String methodName = "getGroupProfileDetails()";
		knLogger.debug(methodName, "corpId -", corpId, " grpProfileId -", grpProfileId," grpProfileName -", grpProfileName);
		KnJsonGroupProfileDetailsResponse resp = new KnJsonGroupProfileDetailsResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpGroupProfileRequestDTO xdmRequest = new KnXDMCorpGroupProfileRequestDTO();
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_GROUP_PROFILE_DETAILS));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		// xdmRequest.setClientType(Integer.valueOf(authInfo.getClientInfo().getClientType()));
		xdmRequest.setETag(txnInfo.getVersionId());
		customParamMap.put(KnConstants.MASTERLISTVERSIONID, txnInfo.getMasterListVersionId());
		xdmRequest.setCustomParamMap(customParamMap);
		if (grpProfileName != null)
		xdmRequest.setGrpProfileName(grpProfileName);
		if (grpProfileId != null)
		xdmRequest.setGrpProfileId(Integer.valueOf(grpProfileId));
        String hierarchyId = null;
        if (inContextIdInfo != null) {
            String idType = inContextIdInfo.getIdType();
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                if (KnCorpServiceConstants.ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
                    hierarchyId = idStrArrList.getValue()[0];
                    knLogger.debug(methodName, "getGroupDetails: idType is 3, setting hierarchyId: ", hierarchyId);
                }
            }
        }
        if (hierarchyId != null) {
            xdmRequest.setHierarchyId(hierarchyId);
            knLogger.debug(methodName, "getGroupDetails: hierarchyId set on xdmRequest along with corpId: ", corpId);
        }

		KnMessage respMsg;

		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			knLogger.debug(methodName, "xdmRequest -", xdmRequest);
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
				if (obj instanceof KnXDMCorpGroupProfileResponseDTO) {
					KnXDMCorpGroupProfileResponseDTO xdmResp = (KnXDMCorpGroupProfileResponseDTO) obj;
					knLogger.debug(methodName, "Processing XDM Server response - ");
					// resp.set
					int xdmStatus = xdmResp.getResponseStatus();
					if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
						util.populateXdmResp(resp, xdmResp);
						if (xdmResp.getGroupProfile() != null) {
							knLogger.debug(methodName, "XDM group profile response -  ", xdmResp.getGroupProfile());
							KnJsonGroupProfile grpProfileDetails = new KnJsonGroupProfile();
							for (KnXDMCorpGroupProfileDTO groupProfile : xdmResp.getGroupProfile()) {
								grpProfileDetails.setGrpProfileId(String.valueOf(groupProfile.getGrpProfileId()));
								if (null != groupProfile.getGrpCount()) {
									grpProfileDetails.setGrpCount(String.valueOf(groupProfile.getGrpCount()));
								}
								grpProfileDetails.setGrpProfileName(groupProfile.getGrpProfileName());
								grpProfileDetails.setGrpType(String.valueOf(groupProfile.getGrpType()));
								grpProfileDetails.setGrpAvatar(String.valueOf(groupProfile.getGrpAvatar()));
								grpProfileDetails.setGrpServiceType(String.valueOf(groupProfile.getGrpServiceType()));
								grpProfileDetails.setGrpOSMListId(groupProfile.getGrpOSMListId());
								if (null != groupProfile.getAudioCutIn()) {
									grpProfileDetails.setAudioCutIn(String.valueOf(groupProfile.getAudioCutIn()));
								}
								grpProfileDetails.setMcxGroup(String.valueOf(groupProfile.getMcxGroup()));
								if (groupProfile.getOverrideDND() != null) {
									grpProfileDetails.setOverrideDND(String.valueOf(groupProfile.getOverrideDND()));
								}
								if (groupProfile.getGrpShared() != null) {
									grpProfileDetails.setGrpShared(String.valueOf(groupProfile.getGrpShared()));
									List<KnXDMCorpGrpSharedCorpListDTO> xdmsharedCorpList = groupProfile.getSharedCorpList();
									if (xdmsharedCorpList != null && !xdmsharedCorpList.isEmpty()) {
										List<KnJsonGrpSharedCorpInfo> grpSharedCopList = new ArrayList<>();
										xdmsharedCorpList.forEach(xdmsharedCorp -> {
													KnJsonGrpSharedCorpInfo sharedCorpInfo = new KnJsonGrpSharedCorpInfo();
													if (xdmsharedCorp.getExtCorpID() != null)
														sharedCorpInfo.setExtCorpID(xdmsharedCorp.getExtCorpID());
													if (xdmsharedCorp.getIntCorpID() != null)
														sharedCorpInfo.setIntCorpID(String.valueOf(xdmsharedCorp.getIntCorpID()));
													KnXDMGroupMdnInfoDTO xdmMemProps = xdmsharedCorp.getGroupMemberProps();
													if (xdmMemProps != null) {
														KnCorpGroupMemberProp memberProps = new KnCorpGroupMemberProp();
														memberProps.setIsBroadcaster(String.valueOf(xdmMemProps.getBroadcaster()));
														memberProps.setIsLocWatcher(String.valueOf(xdmMemProps.getLocWatcher()));
														memberProps.setIsOsmAuthorized(String.valueOf(xdmMemProps.getIsOSMAuthorize()));
														memberProps.setSupervisor(String.valueOf(xdmMemProps.getSupervisor()));
														memberProps.setCallPermission(xdmMemProps.getCallInitiatePermission() + ","
																+ xdmMemProps.getCallReceivePermission() + "," + xdmMemProps.getInCallPermission());

														sharedCorpInfo.setGroupMemberProps(memberProps);
													}
													grpSharedCopList.add(sharedCorpInfo);
												}
										);
										grpProfileDetails.setGrpSharedCopList(grpSharedCopList);
									}
								}
								if (groupProfile.getGrpOwnerCorpId() != null) {
									grpProfileDetails.setGrpOwnerCorpId(String.valueOf(groupProfile.getGrpOwnerCorpId()));
								}
								if (groupProfile.getGrpOwnerExtCorpId() != null) {
									grpProfileDetails.setGrpOwnerExtCorpId(String.valueOf(groupProfile.getGrpOwnerExtCorpId()));
								}
								if (groupProfile.getUgwInterop() != null) {
									grpProfileDetails.setUgwInterop(String.valueOf(groupProfile.getUgwInterop()));
								}

							}

							resp.setGrpProfileDetails(grpProfileDetails);
						}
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
	
	public KnStatusInfo createBulkGroups(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
										 String corpId, List<String> groupNameList, String grpProfileId, String grpProfileName,
										 KnConstants.HIERARCHY_TYPE hierarchyInterfaceType,String hierarchyId)
			throws KnCorpDelegationException {

		final String methodName = "createBulkGroups()";
		KnStatusInfo resp = new KnGroupListResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCreateBulkGroupReqDTO xdmRequest = new KnXDMCreateBulkGroupReqDTO();
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setHierarchyType(hierarchyInterfaceType);

		if(grpProfileId != null ){
            xdmRequest.setProfileId(Integer.parseInt(grpProfileId));
        }
		xdmRequest.setProfileName(grpProfileName);
		xdmRequest.setGroupNameList(groupNameList);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
        if(hierarchyId!=null && !hierarchyId.isEmpty()){
            xdmRequest.setHierarchyId(hierarchyId);
        }

		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_BULK_GROUP_WITH_PROFILE));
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
		//}

		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
				if (obj instanceof KnXDMCorpGroupListRespDTO) {
                    KnXDMCorpGroupListRespDTO xdmResp = (KnXDMCorpGroupListRespDTO) obj;
					knLogger.debug(methodName, "Processing XDM Server response - ");
					// resp.set
					int xdmStatus = xdmResp.getResponseStatus();
					if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        if(xdmResp.getGroupList() != null && xdmResp.getGroupList().size() > 0) {
                            KnGroupInfo[] groupInfoArr = new KnGroupInfo[xdmResp.getGroupList().size()];
                            int index = 0;
                            for(KnXDMCorpGroupDTO xdmCorpGroupDTO : xdmResp.getGroupList()) {
                                KnGroupInfo groupInfo = new KnGroupInfo();
                                groupInfo.setGroupId(xdmCorpGroupDTO.getGroupId());
                                groupInfoArr[index] = groupInfo;
                                index++;
                            }
                            KnGroupInfoList groupInfoList = new KnGroupInfoList();
                            groupInfoList.setGroupInfo(groupInfoArr);
                            resp.setGroupInfoList(groupInfoList);
                        }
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
	 * @param grpProfileId
	 * @param grpProfileName
	 * @param startIndex
	 * @param fetchSize
	 * @param hierarchyInterfaceType
	 * @return
	 * @throws KnCorpDelegationException
	 */
	public ICorpResponseDTO getProfileGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,KnInContextIdInfo inContextIdInfo,  String corpId, String grpProfileId,
													String grpProfileName, String startIndex, String fetchSize, HIERARCHY_TYPE hierarchyInterfaceType)
			throws KnCorpDelegationException {
		final String methodName = "getProfileGroupList()";
		knLogger.info(methodName, "corpId -", corpId, "grpProfileId - ", grpProfileId, "grpProfileName -  ", grpProfileName, " startIndex -", startIndex, " fetchSize -", fetchSize);
		ICorpResponseDTO resp = new KnJsonGrpListResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpGroupProfileRequestDTO xdmRequest = new KnXDMCorpGroupProfileRequestDTO();
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_GROUP_LIST_FOR_GROUP_PROFILE));
		xdmRequest.setHierarchyType(hierarchyInterfaceType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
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
		if (grpProfileName != null)
			xdmRequest.setGrpProfileName(grpProfileName);
		if (grpProfileId != null)
			xdmRequest.setGrpProfileId(Integer.valueOf(grpProfileId));
		xdmRequest.setStartIndex(Integer.valueOf(startIndex));
		xdmRequest.setFetchSize(Integer.valueOf(fetchSize));

		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			knLogger.debug(methodName, "xdmRequest -", xdmRequest);
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server Sccess response");
				Object obj = respMsg.getPayLoad();
				if (obj instanceof KnXDMCorpGroupListRespDTO) {
					KnXDMCorpGroupListRespDTO xdmResp = (KnXDMCorpGroupListRespDTO) obj;
					knLogger.debug(methodName, "Processing XDM Server response - ");
					// resp.set
					int xdmStatus = xdmResp.getResponseStatus();
					if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {

						// Success - populateXdmResp xdm success
						util.populateXdmResp((KnStatusInfo) resp, xdmResp);
						Collection<KnXDMCorpGroupDTO> xdmCorpGrpDto = xdmResp.getGroupList();
						KnJsonGroupList grpInfoList = new KnJsonGroupList();
						KnJsonGroup[] grpInfoArr = new KnJsonGroup[xdmCorpGrpDto.size()];
						int i = 0;
						for (KnXDMCorpGroupDTO corpGrp : xdmCorpGrpDto) {
							KnJsonGroup grpInfo = new KnJsonGroup();
							grpInfo.setGroupId(corpGrp.getGroupId());
							grpInfo.setGroupName(corpGrp.getGroupName());
							grpInfo.setGroupType(String.valueOf(corpGrp.getGroupType()));
							if (null != corpGrp.getAvatar()) {
								grpInfo.setAvatar(String.valueOf(corpGrp.getAvatar()));
							}
							grpInfo.setLargeGrp(String.valueOf(corpGrp.isLargeGrp()));
							grpInfo.setGroupUri(String.valueOf(corpGrp.getGroupUri()));
							if (corpGrp.getMcxGrpInd() != null) {
								grpInfo.setMcxGrpInd(String.valueOf(corpGrp.getMcxGrpInd()));
							} else {
								grpInfo.setMcxGrpInd(DEFAULT_MCX_GRP_VALUE);
							}
							grpInfo.setGrpProfileId(String.valueOf(corpGrp.getGrpProfileId()));
							if (corpGrp.getGrpShared() != null) {
								grpInfo.setGrpShared(String.valueOf(corpGrp.getGrpShared()));
								if (corpGrp.getGrpOwnerCorpId() != null)
									grpInfo.setGrpOwnerCorpId(corpGrp.getGrpOwnerCorpId());
								if (corpGrp.getGrpOwnerExtCorpId() != null)
									grpInfo.setGrpOwnerCorpId(corpGrp.getGrpOwnerExtCorpId());
								List<KnXDMCorpGrpSharedCorpListDTO> xdmsharedCorpList = corpGrp.getGrpSharedCopList();
								if (xdmsharedCorpList != null && !xdmsharedCorpList.isEmpty()) {
									List<KnJsonGrpSharedCorpInfo> grpSharedCopList = new ArrayList<>();
									xdmsharedCorpList.forEach(xdmsharedCorp -> {
												KnJsonGrpSharedCorpInfo sharedCorpInfo = new KnJsonGrpSharedCorpInfo();
												if (xdmsharedCorp.getExtCorpID() != null)
													sharedCorpInfo.setExtCorpID(xdmsharedCorp.getExtCorpID());
												if (xdmsharedCorp.getIntCorpID() != null)
													sharedCorpInfo.setIntCorpID(String.valueOf(xdmsharedCorp.getIntCorpID()));
												KnXDMGroupMdnInfoDTO xdmMemProps = xdmsharedCorp.getGroupMemberProps();
												if (xdmMemProps != null) {
													KnCorpGroupMemberProp memberProps = new KnCorpGroupMemberProp();
													memberProps.setIsBroadcaster(String.valueOf(xdmMemProps.getBroadcaster()));
													memberProps.setIsLocWatcher(String.valueOf(xdmMemProps.getLocWatcher()));
													memberProps.setIsOsmAuthorized(String.valueOf(xdmMemProps.getIsOSMAuthorize()));
													memberProps.setSupervisor(String.valueOf(xdmMemProps.getSupervisor()));
													memberProps.setCallPermission(xdmMemProps.getCallInitiatePermission() + ","
															+ xdmMemProps.getCallReceivePermission() + "," + xdmMemProps.getInCallPermission());

													sharedCorpInfo.setGroupMemberProps(memberProps);
												}
												grpSharedCopList.add(sharedCorpInfo);
											}
									);
									grpInfo.setGrpSharedCopList(grpSharedCopList);
								}
								grpInfo.setGrpOwnerCorpId(corpGrp.getGrpOwnerCorpId());
								grpInfo.setGrpOwnerExtCorpId(corpGrp.getGrpOwnerExtCorpId());
							}


							grpInfoArr[i++] = grpInfo;
						}
						grpInfoList.setGroup(grpInfoArr);
						resp.setGroupList(grpInfoList);
						resp.setTotalGrpCount(String.valueOf(xdmResp.getTotalGrpCount()));
						util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);

					} else {
						knLogger.error(methodName, "Propcessing Failure response from XDM Server");
						util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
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
	 * @param grpType
	 * @param grpProfileName
	 * @param startIndex
	 * @param fetchSize
	 * @param hierarchyInterfaceType
	 * @return
	 * @throws KnCorpDelegationException
	 */
    public ICorpResponseDTO searchgroupprofile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
											   String corpId, String grpType, String grpProfileName, String startIndex, String fetchSize,
											   HIERARCHY_TYPE hierarchyInterfaceType) throws KnCorpDelegationException {
		final String methodName = "searchgroupprofile()";
		knLogger.info(methodName, " corpId", corpId, " startIndex ", startIndex, " fetchSize ", fetchSize, " grpProfileName", grpProfileName, " grpType ", grpType);
		ICorpResponseDTO resp = new KnJsonGroupProfileListResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpGroupProfileRequestDTO xdmRequest = new KnXDMCorpGroupProfileRequestDTO();
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_SEARCH_GROUP_PROFILE));
		xdmRequest.setHierarchyType(hierarchyInterfaceType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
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
		xdmRequest.setStartIndex(Integer.valueOf(startIndex));
		xdmRequest.setFetchSize(Integer.valueOf(fetchSize));
		if(grpType!=null) {
			xdmRequest.setGrpType(Integer.valueOf(grpType));
		}
		xdmRequest.setGrpProfileName(grpProfileName);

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
				if (obj instanceof KnXDMCorpGroupProfileResponseDTO) {
					KnXDMCorpGroupProfileResponseDTO xdmResp = (KnXDMCorpGroupProfileResponseDTO) obj;
					knLogger.debug(methodName, "Processing XDM Server response - ");
					// resp.set
					int xdmStatus = xdmResp.getResponseStatus();
					if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
						util.populateXdmResp((KnStatusInfo) resp, xdmResp);
						if (xdmResp.getGroupProfile() != null) {
							knLogger.debug(methodName, "XDM group profile response -  ", xdmResp.getGroupProfile());
							KnJsonGroupProfileList groupProfileList = new KnJsonGroupProfileList();
							List<KnJsonGroupProfile> groupProfiles = new ArrayList<KnJsonGroupProfile>();
							for (KnXDMCorpGroupProfileDTO groupProfile : xdmResp.getGroupProfile()) {
								KnJsonGroupProfile profile = new KnJsonGroupProfile();
								profile.setGrpProfileId(String.valueOf(groupProfile.getGrpProfileId()));
								if(null!=groupProfile.getGrpCount()) {
									profile.setGrpCount(String.valueOf(groupProfile.getGrpCount()));
								}
								profile.setGrpProfileName(groupProfile.getGrpProfileName());
								profile.setGrpType(String.valueOf(groupProfile.getGrpType()));
								profile.setGrpServiceType(String.valueOf(groupProfile.getGrpServiceType()));
								profile.setOverrideDND(String.valueOf(groupProfile.getOverrideDND()));
								if (groupProfile.getGrpShared() != null) {
									profile.setGrpShared(String.valueOf(groupProfile.getGrpShared()));
									List<KnXDMCorpGrpSharedCorpListDTO> xdmsharedCorpList = groupProfile.getSharedCorpList();
									if (xdmsharedCorpList != null && !xdmsharedCorpList.isEmpty()) {
										List<KnJsonGrpSharedCorpInfo> grpSharedCopList = new ArrayList<>();
										xdmsharedCorpList.forEach(xdmsharedCorp -> {
													KnJsonGrpSharedCorpInfo sharedCorpInfo = new KnJsonGrpSharedCorpInfo();
													if (xdmsharedCorp.getExtCorpID() != null)
														sharedCorpInfo.setExtCorpID(xdmsharedCorp.getExtCorpID());
													if (xdmsharedCorp.getIntCorpID() != null)
														sharedCorpInfo.setIntCorpID(String.valueOf(xdmsharedCorp.getIntCorpID()));

													grpSharedCopList.add(sharedCorpInfo);
												}
										);
										profile.setGrpSharedCopList(grpSharedCopList);
									}
								}
								groupProfiles.add(profile);
							}
							groupProfileList.setGrpProfileDetails(groupProfiles);
							resp.setGrpProfileList(groupProfileList);
							resp.setTotalGrpProfilesCount(String.valueOf(xdmResp.getTotalGroupProfilesCount()));
							resp.setTotalGrpProfilesUnfilteredCount(String.valueOf(xdmResp.getTotalGroupProfilesUnfilteredCount()));
						}
						util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
					} else {
						knLogger.error(methodName, "Propcessing Failure response from XDM Server");
						util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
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
	 * @param corpId
	 * @param groupName
	 * @param groupMembers
	 * @param sublistIds
	 * @param inContextIdInfo
	 * @param sublistMemberProperties
	 * @param grpProfileName
	 * @param grpProfileId
	 * @param hierarchyInterfaceType
	 * @return
	 * @throws KnCorpDelegationException
	 */
	public KnStatusInfo createGroupWithProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId, String
			groupName, KnContactList groupMembers, KnStringArray sublistIds, KnInContextIdInfo inContextIdInfo, KnContactList
			sublistMemberProperties, String grpProfileName, String grpProfileId, HIERARCHY_TYPE
			hierarchyInterfaceType, String hierarchyId, String grpShared,
			List<KnJsonGrpSharedCorpInfo> grpSharedCopList) throws KnCorpDelegationException{

		final String methodName = "createGroupWithProfile()";
		knLogger.entry(methodName);
        KnStatusInfo resp = new KnGroupInfoResponse();
		KnXDMCorpGroupInfoRequestDTO xdmRequest = new KnXDMCorpGroupInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_CAT_UI);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setGroupName(groupName);
		if(grpProfileId != null){
			xdmRequest.setGrpProfileId(Integer.parseInt(grpProfileId));
		}
		xdmRequest.setGrpProfileName(grpProfileName);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		if (groupMembers != null) {
			KnContact[] contArr = groupMembers.getContact();
			xdmRequest.setAddedMdnDTOList(this.getGrpMDNInfoAsList(contArr));
		}

		if (sublistMemberProperties != null) {
			KnContact[] contArrListMember = sublistMemberProperties.getContact();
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

		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_CORP_GROUP_WITH_PROFILE));

		// setting custom parameters in the Map
		Map<String, Object> customParamMap = new HashMap<String, Object>();
		String masterListVersionId = txnInfo.getMasterListVersionId();
		knLogger.debug(methodName, "masterListVersionId - ", masterListVersionId);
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
		xdmRequest.setHierarchyType(hierarchyInterfaceType);
        xdmRequest.setHierarchyId(hierarchyId);

		if (grpShared != null) {
			xdmRequest.setGrpShared(Integer.parseInt(grpShared));
		}
		if (grpSharedCopList != null && !grpSharedCopList.isEmpty()) {
			List<KnXDMCorpGrpSharedCorpListDTO> xdmCorpGrpSharedCorpList = new ArrayList<>();
			for (KnJsonGrpSharedCorpInfo knJsonGrpSharedCorp : grpSharedCopList) {
				KnXDMCorpGrpSharedCorpListDTO xdmCorpGrpSharedCorpListDTO = new KnXDMCorpGrpSharedCorpListDTO();
				xdmCorpGrpSharedCorpListDTO.setExtCorpID(knJsonGrpSharedCorp.getExtCorpID());
				if (knJsonGrpSharedCorp.getIntCorpID() != null)
					xdmCorpGrpSharedCorpListDTO.setIntCorpID(Integer.parseInt(knJsonGrpSharedCorp.getIntCorpID()));
				if (knJsonGrpSharedCorp.getGroupMemberProps() != null) {
					KnCorpGroupMemberProp memberProp = knJsonGrpSharedCorp.getGroupMemberProps();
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
					xdmCorpGrpSharedCorpListDTO.setGroupMemberProps(xdmGroupMemInfo);
				}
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
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()){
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
                    KnGroupInfo knGroup = new KnGroupInfo();
                    knGroup.setGroupId(xdmResp.getGroupId());
                    resp.setGroupInfo(knGroup);
					util.populateXdmResp(resp, xdmResp);
					util.populateXDMFailureDetails(resp, xdmResp);
					// set group info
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
				if (contact.getCallPermission() != null && !contact.getCallPermission().trim().isEmpty()) {
					String[] callPermissionArr = contact.getCallPermission().split(",");
					groupMemDto.setCallInitiatePermission(Integer.parseInt(callPermissionArr[0]));
					groupMemDto.setCallReceivePermission(Integer.parseInt(callPermissionArr[1]));
					groupMemDto.setInCallPermission(Integer.parseInt(callPermissionArr[2]));
				}
				grpMdnList.add(groupMemDto);
			}
		}
		knLogger.debug(methodName, " List of Group MDN List : - ", grpMdnList);
		return grpMdnList;
	}

	public KnStatusInfo modifyGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
			KnJsonModifyGroupProfileInfo grpProfileInfo, HIERARCHY_TYPE hierarchyType,
			KnInContextIdInfo inContextIdInfo, String hierarchyId) throws KnCorpDelegationException {

		final String methodName = "modifyGroupProfile()";
		knLogger.debug(methodName, "corpId -", corpId, "grpProfileInfo -", grpProfileInfo);
		KnStatusInfo resp = new KnStatusInfo();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpGroupProfileRequestDTO xdmRequest = new KnXDMCorpGroupProfileRequestDTO();
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_GROUP_PROFILE));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		// xdmRequest.setClientType(Integer.valueOf(authInfo.getClientInfo().getClientType()));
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
		xdmRequest.setHierarchyId(hierarchyId);
		xdmRequest.setCustomParamMap(customParamMap);

		if (grpProfileInfo.getGrpProfileName() != null) {
			xdmRequest.setGrpProfileName(grpProfileInfo.getGrpProfileName());
		}

		if (grpProfileInfo.getGrpProfileId() != null) {
			xdmRequest.setGrpProfileId(Integer.valueOf(grpProfileInfo.getGrpProfileId()));
		}

		if (grpProfileInfo.getNewGrpProfileName() != null) {
			xdmRequest.setNewGrpProfileName(grpProfileInfo.getNewGrpProfileName());
		}

		if (grpProfileInfo.getGrpType() != null) {
			xdmRequest.setGrpType(Integer.valueOf(grpProfileInfo.getGrpType()));
		}
		if (grpProfileInfo.getGrpAvatar() != null) {
			xdmRequest.setGrpAvatar(Integer.valueOf(grpProfileInfo.getGrpAvatar()));
		}
		if (grpProfileInfo.getGrpServiceType() != null) {
			xdmRequest.setGrpServiceType(Integer.valueOf(grpProfileInfo.getGrpServiceType()));
		}
		xdmRequest.setGrpOSMListId(grpProfileInfo.getGrpOSMListId());

		if (grpProfileInfo.getAudioCutIn() != null) {
			xdmRequest.setAudioCutIn(Integer.valueOf(grpProfileInfo.getAudioCutIn()));
		}
		if (grpProfileInfo.getMcxGroup() != null) {
			xdmRequest.setMcxGroup(Integer.valueOf(grpProfileInfo.getMcxGroup()));
		}
		if (grpProfileInfo.getOverrideDND() != null) {
			xdmRequest.setOverrideDND(Integer.parseInt(grpProfileInfo.getOverrideDND()));
		}
		if (grpProfileInfo.getGrpShared() != null) {
			xdmRequest.setGrpShared(Integer.parseInt(grpProfileInfo.getGrpShared()));
		}
		if (null != grpProfileInfo.getUgwInterop()) {
			xdmRequest.setUgwInterop(grpProfileInfo.getUgwInterop());
		}

		if(grpProfileInfo.getGrpSharedCopList()!=null) {
			List<KnXDMCorpGrpSharedCorpListDTO> xdmCorpGrpSharedCorpList = new ArrayList<>();
			for (KnJsonGrpSharedCorpInfo knJsonGrpSharedCorp : grpProfileInfo.getGrpSharedCopList()) {
				KnXDMCorpGrpSharedCorpListDTO xdmCorpGrpSharedCorpListDTO = new KnXDMCorpGrpSharedCorpListDTO();
				xdmCorpGrpSharedCorpListDTO.setExtCorpID(knJsonGrpSharedCorp.getExtCorpID());
				if (knJsonGrpSharedCorp.getIntCorpID() != null)
					xdmCorpGrpSharedCorpListDTO.setIntCorpID(Integer.parseInt(knJsonGrpSharedCorp.getIntCorpID()));
				if (knJsonGrpSharedCorp.getGroupMemberProps() != null) {
					KnCorpGroupMemberProp memberProp = knJsonGrpSharedCorp.getGroupMemberProps();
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

					xdmCorpGrpSharedCorpListDTO.setGroupMemberProps(xdmGroupMemInfo);
				}
				xdmCorpGrpSharedCorpList.add(xdmCorpGrpSharedCorpListDTO);
			}
			xdmRequest.setSharedCorpList(xdmCorpGrpSharedCorpList);
		   }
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
	 * @param groupIdList
	 * @param grpProfileId
	 * @param grpProfileName
	 * @param hierarchyInterfaceType
	 * @return
	 * @throws KnCorpDelegationException
	 */

    public KnStatusInfo deleteBulkGroups(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo, String corpId,
										 List<String> groupIdList, String grpProfileId, String grpProfileName, HIERARCHY_TYPE hierarchyInterfaceType)
			                             throws KnCorpDelegationException{

		final String methodName = "deleteBulkGroups()";
		KnStatusInfo resp = new KnStatusInfo();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMDeleteBulkGroupReqDTO xdmRequest = new KnXDMDeleteBulkGroupReqDTO();
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setHierarchyType(hierarchyInterfaceType);

		if(grpProfileId != null ){
			xdmRequest.setProfileId(Integer.parseInt(grpProfileId));
		}
		if(grpProfileName!=null) {
			xdmRequest.setProfileName(grpProfileName);
		}
		knLogger.debug(methodName, "groupIdList -", groupIdList);
		if(groupIdList != null && !groupIdList.isEmpty()) {
			List<Integer> grpIds = groupIdList.stream().map(Integer::parseInt).collect(Collectors.toList());
			knLogger.debug(methodName, "grpIds -", grpIds);
			xdmRequest.setGroupIdList(grpIds);
		}
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);


		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_BULK_GROUP_WITH_PROFILE));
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
		//}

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
	 * @param txnInfo
	 * @param authInfo
	 * @param inContextIdInfo
	 * @param corpId
	 * @param grpProfileName
	 * @param grpProfileID
	 * @param hierarchyInterfaceType
	 * @return
	 * @throws KnCorpDelegationException
	 */
	public KnStatusInfo deleteGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo, String corpId,
										   String grpProfileName, String grpProfileID, HIERARCHY_TYPE hierarchyInterfaceType) throws KnCorpDelegationException{
		final String methodName = "deleteGroupProfile()";
		KnStatusInfo resp = new KnStatusInfo();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpGroupProfileRequestDTO xdmRequest = new KnXDMCorpGroupProfileRequestDTO();
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setHierarchyType(hierarchyInterfaceType);

		if(grpProfileID != null ){
			xdmRequest.setGrpProfileId(Integer.parseInt(grpProfileID));
		}
		if(grpProfileName!=null) {
			xdmRequest.setGrpProfileName(grpProfileName);
		}
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_GROUP_PROFILE));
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
		//}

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

	private KnMessage getRespMsg(Object object, Boolean sync) throws KnMessageException {
		knLogger.debug("getRespMsg", "Entered into getRespMsg", KnCorpSoapPropConf.getInstance().isUpgradeCompleted());
		if (KnCorpSoapPropConf .getInstance().isUpgradeCompleted()) {
			return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPWriteQueueInfo, KnMessage.class);
		} else {
			return KnGeneralUtil.constructRmqMessage(object, sync, xdmCORPQueueInfo, KnMessage.class);
		}
	}
}
