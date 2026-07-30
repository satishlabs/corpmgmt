/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpCommonXDMDelegator.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Feb 24, 2011      7.0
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

import com.kodiak.common.commdto.common.KnCorpTrustMatrixInfo;
import com.kodiak.common.commdto.common.KnHierarchyMappingInfo;
import com.kodiak.common.commdto.common.KnSourceHierarchyMapInfo;
import com.kodiak.common.commdto.common.KnTargetHierarchyInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonDeleteHierarchyEntry;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonHierarchyMapEntry;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTargetHierarchy;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonDeleteCorpTrustMatrixRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonUpdateTrustMatrixRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeleteCorpTrustMatrixResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonUpdateTrustMatrixResponse;
import com.kodiak.common.commdto.common.KnIdDetailsDTO;
import com.kodiak.common.commdto.response.*;
import com.kodiak.common.commdto.response.KnCorpSubscrFeatureSetRespDto;
import com.kodiak.common.commdto.response.KnDialPlanDTO;
import com.kodiak.common.commdto.response.KnXDMCorpContactListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpProfileInfoRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMRespDTO;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnAuthResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGetSubscFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCorpGroupMemberProp;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnSharedMatrixResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.common.commdto.common.KnIdDetailsListDTO;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.common.commdto.common.KnSubscriberFeatureBitInfo;
import com.kodiak.common.commdto.request.KnCorpSubbscrFeatureInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMCorpInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMSubsProvInfoDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.rabbitmq.common.KnAsyncErrorConstants;
import com.kodiak.microservices.platform.rabbitmq.common.KnMessageException;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

public class KnCorpCommonXDMDelegator {

	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpCommonXDMDelegator.class);
	KnQueuInfo xdmCORPQueueInfo =null;
	KnQueuInfo xdmCORPWriteQueueInfo =null;
	private KnCorpServiceError errorMapperUtil;
	private KnCorpDelegatorUtil util;
	private KnReqResPopulationUtil resPopulationUtil;


	public KnCorpCommonXDMDelegator(KnCorpServiceError errorMapper) {
		String methodName = "KnCorpCommonXDMDelegator()";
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
			KnNormalizeImpl.getInstance();
		} catch (KnNormException e) {
			knLogger.fatal(methodName, "KnNormException occured - ", e);
		} catch (Exception e) {
			knLogger.fatal(methodName, new KnException("", e.getMessage(), e));
		}
	}

	public ICorpResponseDTO authenticate(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String extCorpId, String inContextId,
										 String idType, KnStringArray idList, KnConstants.HIERARCHY_TYPE hierarchy_type,
										 KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

		final String methodName = "authenticate(KnTransactionInfo, KnAuthInfo, String, String, String)";
		knLogger.info(methodName, "Entry point : extCorpId - ", extCorpId, ", inContextId - ", inContextId,
				", idType - ", idType);

		ICorpResponseDTO resp = new KnAuthResponse();
		//
		KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
		// xdmRequest.setAuthDTO(authInfo);
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setExtCorpId(extCorpId);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_AUTHENTICATE));
		xdmRequest.setHierarchyType(hierarchy_type);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		// setting custom parameters
		// if (inContextId != null) {
		Map<String, Object> customParamMap = new HashMap<String, Object>();
		customParamMap.put(KnConstants.INCONTEXTID, inContextId);
		customParamMap.put(KnConstants.IDTYPE, idType);
		if (idList != null && idList.getValue() != null && idList.getValue().length > 0) {
			Collection<String> idListColl = Arrays.asList(idList.getValue());
			customParamMap.put(KnConstants.IDLIST, idListColl);
		}
		xdmRequest.setCustomParamMap(customParamMap);
		KnMessage respMsg;
		try {
			respMsg = getRespMsg(xdmRequest, true);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
			knLogger.info(methodName, "Recieved XDM Server SUccess response");
			Object obj = respMsg.getPayLoad();
			if(KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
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
					KnCorpProfileInfo profileInfo = new KnCorpProfileInfo();
					profileInfo.setCorpId(xdmResp.getCorpId());
					profileInfo.setExtCorpId(xdmResp.getExtCorpId());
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
						KnDialPlanList dialPlanList = new KnDialPlanList();
						KnDialPlanInfo[] dialPlanInfoArray = new KnDialPlanInfo[dialPlanInfoList.size()];
						int i = 0;
						for (KnDialPlanDTO dialPlanDTO : dialPlanInfoList) {
							KnDialPlanInfo dialPlanInfo = new KnDialPlanInfo();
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

					profileInfo.setHierarchyEnabled(String.valueOf(Boolean.FALSE));
					profileInfo.setStandAlone(String.valueOf(Boolean.FALSE));

					resp.setProfileInfo(profileInfo);
					KnIdDetailsList idDetailsList = new KnIdDetailsList();
					// KnIdDetailsListDTO idDetailsListDTO = new
					// KnIdDetailsListDTO();
					Map<String, Object> customMap = xdmResp.getCustomParamMap();
					if (customMap != null) {
						KnIdDetailsListDTO idDetailsListDTO = (KnIdDetailsListDTO) customMap.get(KnConstants.IDDETAILSLIST);
						if (idDetailsListDTO != null) {
							idDetailsList = util.prepareIdDetailsList(idDetailsListDTO, profileInfo);
							for (KnIdDetailsDTO idDetails : idDetailsListDTO.getIdDetailsDto()) {
								if (idDetails.getSegmentIndicator() != null && idDetails.getSegmentIndicator().equals("1")) {
									profileInfo.setHierarchyEnabled(String.valueOf(Boolean.TRUE));
									break;
								}
							}
						}
						resp.setIdDetailsList(idDetailsList);
					}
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
					profileInfo.setSelfDnDPrivilege(xdmResp.getSelfDnDPrivilege());
					profileInfo.setCatAccessPermSet(xdmResp.getCatAccessPermSet());
					profileInfo.setCatAccessPermUpdateTS(xdmResp.getCatAccessPermUpdateTS());
					profileInfo.setLargeAgencyDispatch(xdmResp.getLargeAgencyDispatch());
					profileInfo.setEmergConfigTimerFeature(xdmResp.getEmergConfigTimerFeature());
				} else {
					knLogger.error(methodName, "Processing Failure response from XDM Server");
					util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
				}
			} else if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.authenticateResponsePopulation(obj, util);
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
		}
		return resp;
	}

	public ICorpResponseDTO getCorpHierarchy(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
			String extCorpId, String idKey, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

		final String methodName = "getCorpHierarchy(KnTransactionInfo, KnAuthInfo, String)";
		knLogger.info(methodName, "Entry point : corpId - ", extCorpId);

		ICorpResponseDTO resp = new KnCorpHierarchyResponse();
		//
		KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
		Map<String, Object> customParamMap = new HashMap<String, Object>();
		customParamMap.put(KnConstants.ACTION, KnConstants.ACTION_GET_CORP_HIERARCHY);
		// xdmRequest.setAuthDTO(authInfo);
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setExtCorpId(extCorpId);
		xdmRequest.setIdKey(idKey);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CORP_CUSTOM));
		xdmRequest.setCustomParamMap(customParamMap);
		xdmRequest.setHierarchyType(hierarchyInterfaceType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		KnMessage respMsg;
		try {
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
						util.populateXdmResp((KnStatusInfo)resp, xdmResp);
						// setting the custom response
						resp.setCorpId(xdmResp.getCorpId());
						KnIdDetailsList idDetailsList = new KnIdDetailsList();
						// KnIdDetailsListDTO idDetailsListDTO = new
						// KnIdDetailsListDTO();
						Map<String, Object> customMap = xdmResp.getCustomParamMap();
						if (customMap != null) {
							KnIdDetailsListDTO idDetailsListDTO = (KnIdDetailsListDTO) customMap
									.get(KnConstants.IDDETAILSLIST);
							if (idDetailsListDTO != null) {
								idDetailsList = util.prepareIdDetailsList(idDetailsListDTO, null);
							}
							resp.setIdDetailsList(idDetailsList);
						}

					} else {
						knLogger.error(methodName, "Propcessing Failure response from XDM Server");
						util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
					}
				}
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getCorpHierarchyResponsePopulation(respMsg.getPayLoad(), util);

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
			knLogger.info(methodName, "Exit point - ", resp);
		}
		return resp;
	}

	public KnStatusInfo modifySubscFeature(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
			String mdn, KnSubsFeatureInfo subsFeatureInfo, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnInContextIdInfo inContextIdInfo)
			throws KnCorpDelegationException {
		final String methodName = "modifySubscFeature(KnTransactionInfo , KnAuthInfo , String)";
		knLogger.info(methodName, "Entry point corpId - ", corpId, "mdn", KnGDPRTemplate.mdn(mdn));

		KnStatusInfo resp = new KnStatusInfo();

		KnXDMSubsProvInfoDTO xdmRequest = new KnXDMSubsProvInfoDTO();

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

		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_SUBSC_FEATURE_BIT));

		int tgsBit = Integer.parseInt(subsFeatureInfo.getTgScanningClientFeaturebit());
		long tgsBitLong = 0;
		if (tgsBit == 1) {
			tgsBitLong = 1 << 28;
		}
		xdmRequest.setSubsFS2(KnGeneralUtil.convertLongToHexString(tgsBitLong));
		xdmRequest.setCorpId(corpId);
		xdmRequest.setMdn(mdn);
		xdmRequest.setHierarchyType(hierarchyInterfaceType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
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
				knLogger.info(methodName, "Processing XDM Server response - ");
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == 0) {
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
			throw e;
		} catch (Exception e) {
			throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
		}
		knLogger.exit(methodName);
		return resp;
	}

	public ICorpResponseDTO getAllCorpSubscrFeatureSets(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
															KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType,
															KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

		final String methodName = "getAllCorpSubscrFeatureSets()";
		knLogger.entry(methodName);
		ICorpResponseDTO resp = new KnGetSubscFSResponse();
		KnCorpSubbscrFeatureInfoRequestDTO xdmRequest = new KnCorpSubbscrFeatureInfoRequestDTO();
		xdmRequest.setCorpId(corpId);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBSCRIBER_FEATURE_SETS));
		xdmRequest.setHierarchyType(hierarchyInterfaceType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		if (null != inContextIdInfo) {
			Map<String, Object> customParamMap = new HashMap<String, Object>();
			String masterListVersionId = txnInfo.getMasterListVersionId();
			customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
			customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
			KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
			if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
				Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
				customParamMap.put(KnConstants.IDLIST, idListCollection);
			}
			xdmRequest.setCustomParamMap(customParamMap);
		}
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
				knLogger.info(methodName, "Recieved XDM Server Success response");
				Object obj = respMsg.getPayLoad();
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
					KnSubscriberFSDetailList subscrInfoList = new KnSubscriberFSDetailList();
					List<KnSubscriberFSDetails> subsFeatureInfoList = new ArrayList<>();
					if (null != subscriberFeatureBitInfos) {
						for (KnSubscriberFeatureBitInfo subsFeatureInfo : subscriberFeatureBitInfos) {
							KnSubscriberFSDetails subscriberFSDetails = new KnSubscriberFSDetails();
							subscriberFSDetails.setMdn(subsFeatureInfo.getMdn());
							KnCorpAdminFS cAdminFS = new KnCorpAdminFS();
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
							cAdminFS.setLocPublish(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value()) ? 1 : 0));
							cAdminFS.setMcVideoTx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCVIDEOTX.value()) ? 1 : 0));
							cAdminFS.setMcVideoRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCVIDEORX.value()) ? 1 : 0));
							cAdminFS.setMcVideoGroupRx(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCVIDEOGROUPRX.value()) ? 1 : 0));
							cAdminFS.setMcVideoConfirmedPull(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCVIDEOCONFIRMEDPULL.value()) ? 1 : 0));
							cAdminFS.setMcDevice(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.MCDEVICE.value()) ? 1 : 0));
							cAdminFS.setWdsPatching(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.WDSPATCHING.value()) ? 1 : 0));
							cAdminFS.setWdsRecording(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.WDSRECORDING.value()) ? 1 : 0));
							cAdminFS.setSelfDnDPrivilege(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.SELF_DND_PRIVILEGE.value()) ? 1 : 0));
							cAdminFS.setLargeAgencyDispatch(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmCorpAdminFS, KnConstants.FEATURE_SET.LARGE_AGENCY_DISPATCH.value()) ? 1 : 0));

							subscriberFSDetails.setcAdminFS(cAdminFS);

							KnClientFeatureSet clientFS = new KnClientFeatureSet();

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
							clientFS.setLocPublish(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmClientFS, KnConstants.FEATURE_SET.ONDEMLOCATION.value()) ? 1 : 0));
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
					util.populateXdmResp((KnStatusInfo) resp, xdmResp);
					util.populateXDMFailureDetails((KnStatusInfo) resp, xdmResp);
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails((KnStatusInfo) resp, xdmResp);
				}
			} else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
				resp = resPopulationUtil.getAllCorpSubscrFeatureSetsResponsePopulation(respMsg.getPayLoad(), util);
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
		return resp;
	}

	public KnStatusInfo updateCorpAdminFS(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
			KnSubscrCorpAdminFSList subscrCorpAdminFSDetails, KnInContextIdInfo inContextIdInfo,
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType) throws KnCorpDelegationException {
		final String methodName = "updateCorpAdminFS()";
		knLogger.entry(methodName);
		KnStatusInfo resp = new KnStatusInfo();
		KnCorpSubbscrFeatureInfoRequestDTO xdmRequest = new KnCorpSubbscrFeatureInfoRequestDTO();
		xdmRequest.setCorpId(corpId);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPDATE_SUBSCRIBER_CORPADMINFS));
		xdmRequest.setHierarchyType(hierarchyInterfaceType);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		if (null != inContextIdInfo) {
			Map<String, Object> customParamMap = new HashMap<String, Object>();
			String masterListVersionId = txnInfo.getMasterListVersionId();
			customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
			customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
			KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
			if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
				Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
				customParamMap.put(KnConstants.IDLIST, idListCollection);
			}
			xdmRequest.setCustomParamMap(customParamMap);
		}

		List<KnSubscrCorpAdminFS> subsFeatureInfo = subscrCorpAdminFSDetails.getSubsFeatureInfo();
		knLogger.debug(methodName, "subsFeatureInfo - ", subsFeatureInfo);
		List<KnSubscriberFeatureBitInfo> subsFeatureInfoList = new ArrayList<>();
		if (subsFeatureInfo != null) {
			for (KnSubscrCorpAdminFS corpAdminFS : subsFeatureInfo) {
				KnSubscriberFeatureBitInfo featureBitInfo = new KnSubscriberFeatureBitInfo();
				featureBitInfo.setMdn(corpAdminFS.getMdn());
				if (corpAdminFS.getcAdminFS().getPtx() != null && !corpAdminFS.getcAdminFS().getPtx().isEmpty()) {
					featureBitInfo.setPtxCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getPtx()));
				}
				if (corpAdminFS.getcAdminFS().getPtmd() != null && !corpAdminFS.getcAdminFS().getPtmd().isEmpty()) {
					featureBitInfo.setPtmdCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getPtmd()));
				}
				if (corpAdminFS.getcAdminFS().getPtloc() != null && !corpAdminFS.getcAdminFS().getPtloc().isEmpty()) {
					featureBitInfo.setPtlocCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getPtloc()));
				}
				if (corpAdminFS.getcAdminFS().getTgsclnt() != null
						&& !corpAdminFS.getcAdminFS().getTgsclnt().isEmpty()) {
					featureBitInfo.setTgsclntCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getTgsclnt()));
				}
				if (corpAdminFS.getcAdminFS().getBrdcrmb() != null
						&& !corpAdminFS.getcAdminFS().getBrdcrmb().isEmpty()) {
					featureBitInfo.setBrdcrmbCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getBrdcrmb()));
				}
				if (corpAdminFS.getcAdminFS().getGeofnc() != null && !corpAdminFS.getcAdminFS().getGeofnc().isEmpty()) {
					featureBitInfo.setGeofncCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getGeofnc()));
				}
				if (corpAdminFS.getcAdminFS().getAmbientListening() != null && !corpAdminFS.getcAdminFS().getAmbientListening().isEmpty()) {
					featureBitInfo.setAmbientListeningCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getAmbientListening()));
				}
				if (corpAdminFS.getcAdminFS().getDiscreteListening() != null && !corpAdminFS.getcAdminFS().getDiscreteListening().isEmpty()) {
					featureBitInfo.setDiscreteListeningCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getDiscreteListening()));
				}
				if (corpAdminFS.getcAdminFS().getUserCheck() != null && !corpAdminFS.getcAdminFS().getUserCheck().isEmpty()) {
					featureBitInfo.setUserCheckCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getUserCheck()));
				}
				if (corpAdminFS.getcAdminFS().getUserEnable() != null && !corpAdminFS.getcAdminFS().getUserEnable().isEmpty()) {
					featureBitInfo.setUserEnableCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getUserEnable()));
				}
				if (corpAdminFS.getcAdminFS().getLocPublish() != null && !corpAdminFS.getcAdminFS().getLocPublish().isEmpty()) {
					featureBitInfo.setLocPublishCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getLocPublish()));
				}
				if (corpAdminFS.getcAdminFS().getMcVideoTx() != null && !corpAdminFS.getcAdminFS().getMcVideoTx().isEmpty()) {
					featureBitInfo.setMcVideoTxCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getMcVideoTx()));
				}
				if (corpAdminFS.getcAdminFS().getMcVideoRx() != null && !corpAdminFS.getcAdminFS().getMcVideoRx().isEmpty()) {
					featureBitInfo.setMcVideoRxCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getMcVideoRx()));
				}
				if (corpAdminFS.getcAdminFS().getMcVideoGroupRx() != null && !corpAdminFS.getcAdminFS().getMcVideoGroupRx().isEmpty()) {
					featureBitInfo.setMcVideoGroupRxCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getMcVideoGroupRx()));
				}
				if (corpAdminFS.getcAdminFS().getMcVideoConfirmedPull() != null && !corpAdminFS.getcAdminFS().getMcVideoConfirmedPull().isEmpty()) {
					featureBitInfo.setMcVideoConfirmedPullCorpAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getMcVideoConfirmedPull()));
				}
				if (corpAdminFS.getcAdminFS().getMcDevice() != null && !corpAdminFS.getcAdminFS().getMcDevice().isEmpty()) {
					featureBitInfo.setMcDeviceAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getMcDevice()));
				}
				if (corpAdminFS.getcAdminFS().getWdsPatching() != null && !corpAdminFS.getcAdminFS().getWdsPatching().isEmpty()) {
					featureBitInfo.setWdsPatchingAdminS(Integer.parseInt(corpAdminFS.getcAdminFS().getWdsPatching()));
				}
				if (corpAdminFS.getcAdminFS().getWdsRecording() != null && !corpAdminFS.getcAdminFS().getWdsRecording().isEmpty()) {
					featureBitInfo.setWdsRecordingAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getWdsRecording()));
				}
				if (corpAdminFS.getcAdminFS().getPttRecording() != null && !corpAdminFS.getcAdminFS().getPttRecording().isEmpty()) {
					featureBitInfo.setPttRecordingAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getPttRecording()));
				}
				if (corpAdminFS.getcAdminFS().getDataRecording() != null && !corpAdminFS.getcAdminFS().getDataRecording().isEmpty()) {
					featureBitInfo.setDataRecordingAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getDataRecording()));
				}
				if (corpAdminFS.getcAdminFS().getVideoRecording() != null && !corpAdminFS.getcAdminFS().getVideoRecording().isEmpty()) {
					featureBitInfo.setVideoRecordingAdminFS(Integer.parseInt(corpAdminFS.getcAdminFS().getVideoRecording()));
				}
				if (corpAdminFS.getcAdminFS().getSelfDnDPrivilege() != null && !corpAdminFS.getcAdminFS().getSelfDnDPrivilege().isEmpty()) {
					featureBitInfo.setSelfDnDPrivilegeFS(Integer.parseInt(corpAdminFS.getcAdminFS().getSelfDnDPrivilege()));
				}
				if (corpAdminFS.getcAdminFS().getLargeAgencyDispatch() != null && !corpAdminFS.getcAdminFS().getLargeAgencyDispatch().isEmpty()) {
					featureBitInfo.setLargeAgencyDispatchFS(Integer.parseInt(corpAdminFS.getcAdminFS().getLargeAgencyDispatch()));
				}
				subsFeatureInfoList.add(featureBitInfo);
			}
		}
		xdmRequest.setSubsFeatureInfoList(subsFeatureInfoList);
		KnMessage respMsg;
		try {
			knLogger.debug(methodName, "Before call to messaging framework processRequest.");
			respMsg = getRespMsg(xdmRequest, true);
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
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				knLogger.info(methodName, "Recieved XDM Server SUccess response");
				Object obj = respMsg.getPayLoad();
				if (!(obj instanceof KnXDMCorpRespDTO)) {
					knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
					throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
				}

				KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
				knLogger.debug(methodName, "Processing XDM Server response - ");
				// resp.set
				int xdmStatus = xdmResp.getResponseStatus();
				if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
					// Success - populateXdmResp xdm success
					util.populateXdmResp(resp, xdmResp);
					util.populateXDMFailureDetails(resp, xdmResp);
				} else {
					knLogger.error(methodName, "Propcessing Failure response from XDM Server");
					util.populateFailureDetails(resp, xdmResp);
					if (Objects.equals(xdmResp.getResponseCode(), "Validator.KNEC-CP16306")) {
						resp.setMessage(xdmResp.getResponseMessage());
					}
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
		return resp;
	}
	public ICorpResponseDTO getSharedTrustMatrix(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String extCorpId, String sourceHierarchy) throws KnCorpDelegationException {
		final String methodName = "getSharedTrustMatrix(KnTransactionInfo, KnAuthInfo, String, String)";
		knLogger.debug(methodName, "Entry point : extCorpId - ", extCorpId, " sourceHierarchy - ", sourceHierarchy);
		KnSharedMatrixResponse response = new KnSharedMatrixResponse();
		KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
		xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
		xdmRequest.setExtCorpId(extCorpId);
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_CORP_SHARED_TRUST_MATRIX));
		// UCSPROVCONFIG-3193: Pass sourceHierarchy to XDM via customParamMap for server-side filtering
		if (sourceHierarchy != null && !sourceHierarchy.trim().isEmpty()) {
			Map<String, Object> customParamMap = new HashMap<>();
			customParamMap.put("sourceHierarchy", sourceHierarchy);
			xdmRequest.setCustomParamMap(customParamMap);
			knLogger.debug(methodName, "Set sourceHierarchy in customParamMap: ", sourceHierarchy);
		}
		KnMessage respMsg;
		try {
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			// processing for the response payload
			// 1. check for status - failure / success - boolean
			// 2. either process for success or failure based on status
			knLogger.debug(methodName, "Recieved XDM Server SUccess response");
			Object obj = respMsg.getPayLoad();
			if (obj == null) {
				knLogger.error(methodName, "Resp Payload is null - ");
				throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
						"Internal Server error. Resp Payload is null");
			}
			/*if (!(obj instanceof KnXDMCorpProfileInfoRespDTO)) {
				knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
				throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
			}*/
			knLogger.debug("obj recieved from xdm is -->",obj);
			KnXDMCorpTrustMatrixRespDTO xdmResp = (KnXDMCorpTrustMatrixRespDTO) obj;
			knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
			//setting the xdm response
			int xdmStatus = xdmResp.getResponseStatus();
			if (xdmStatus == 0) {
				util.populateXdmResp((KnStatusInfo) response, xdmResp);
				List<KnJsonGrpSharedCorpInfo> shareList = new ArrayList<>();
				for ( KnCorpTrustMatrixInfo trustMatrixInfo:xdmResp.getSharedList()){
					KnJsonGrpSharedCorpInfo info = new KnJsonGrpSharedCorpInfo();
					KnCorpGroupMemberProp memberProp=new KnCorpGroupMemberProp(); //properties inside the response
					info.setExtCorpID(trustMatrixInfo.getExtCorpId());
					info.setIntCorpID(trustMatrixInfo.getSharedExtCorpId());
					info.setSharingFeatureAllowed(String.valueOf(trustMatrixInfo.getSharingFeatureAllowed()));
					Long props=trustMatrixInfo.getMemFeaturesAllowed();
						memberProp.setSupervisor(KnGeneralUtil.getFeatureBitValue(props,0)?"1":"0");
						memberProp.setIsBroadcaster(KnGeneralUtil.getFeatureBitValue(props,1)?"1":"0");
						memberProp.setCallPermission(
								(KnGeneralUtil.getFeatureBitValue(props,2)?"1":"0")
								+","+(KnGeneralUtil.getFeatureBitValue(props,3)?"1":"0")
								+","+(KnGeneralUtil.getFeatureBitValue(props,4)?"1":"0")
						);
						memberProp.setIsLocWatcher(KnGeneralUtil.getFeatureBitValue(props,5)?"1":"0");
						memberProp.setIsOsmAuthorized(KnGeneralUtil.getFeatureBitValue(props,6)?"1":"0");
					info.setGroupMemberProps(memberProp);
					// P8-TM: Populate recId
					info.setRecId(trustMatrixInfo.getRecId());
					// UCSPROVCONFIG-3193: Read hierarchyMap directly from XDM response (already grouped)
					List<KnJsonHierarchyMapEntry> hierarchyMapList = new ArrayList<>();
					if (trustMatrixInfo.getHierarchyMap() != null && !trustMatrixInfo.getHierarchyMap().isEmpty()) {
						for (KnSourceHierarchyMapInfo srcMap : trustMatrixInfo.getHierarchyMap()) {
							KnJsonHierarchyMapEntry mapEntry = new KnJsonHierarchyMapEntry();
							mapEntry.setSourceHieracy(srcMap.getSourceHieracy() != null ? srcMap.getSourceHieracy() : "");
							List<KnJsonTargetHierarchy> targetList = new ArrayList<>();
							if (srcMap.getTargetHierachylist() != null) {
								for (KnTargetHierarchyInfo tgt : srcMap.getTargetHierachylist()) {
									KnJsonTargetHierarchy target = new KnJsonTargetHierarchy();
									target.setHierarchyId(tgt.getHierarchyId() != null ? tgt.getHierarchyId() : "");
									target.setHierarchyName(tgt.getHierarchyName() != null ? tgt.getHierarchyName() : "");
									targetList.add(target);
								}
							}
							mapEntry.setTargetHierachylist(targetList);
							hierarchyMapList.add(mapEntry);
						}
					}
					info.setHierarchyMap(hierarchyMapList);
					shareList.add(info);
				}
				response.setShareList(shareList);
			} else {
				knLogger.error(methodName, "Processing Failure response from XDM Server");
				util.populateFailureDetails((KnStatusInfo) response, xdmResp);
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
		}
		return response;
	}

	public ICorpResponseDTO updateTrustMatrix(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnJsonUpdateTrustMatrixRequest request) throws KnCorpDelegationException {
    final String methodName = "updateTrustMatrix(txnInfo, authInfo, request)";
    knLogger.info(methodName, "Entry : sourceCorpId - ", request.getSourceCorpId(), " targetCorpId - ", request.getTargetCorpId());
    KnJsonUpdateTrustMatrixResponse response = new KnJsonUpdateTrustMatrixResponse();
    KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
    xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
    xdmRequest.setExtCorpId(request.getSourceCorpId());
    xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPDATE_CORP_TRUST_MATRIX));
    Map<String, Object> customParamMap = new HashMap<>();
    customParamMap.put("TARGET_EXT_CORP_ID", request.getTargetCorpId());
    customParamMap.put("MEM_FEATURES_ALLOWED", request.getMemFeaturesAllowed());
    customParamMap.put("SHARING_FEATURE_ALLOWED", request.getSharingFeatureAllowed());
    if (request.getHierarchyMap() != null && !request.getHierarchyMap().isEmpty()) {
        customParamMap.put("HIERARCHY_MAPPINGS", request.getHierarchyMap());
    }
    if (request.getRecId() != null) {
        customParamMap.put("REC_ID", request.getRecId());
    }
    xdmRequest.setCustomParamMap(customParamMap);
    KnMessage respMsg;
    try {
        respMsg = getRespMsg(xdmRequest, true);
        knLogger.debug(methodName, "Response from XDM - ", respMsg);
        Object obj = respMsg.getPayLoad();
        if (obj == null) {
            knLogger.error(methodName, "Resp Payload is null");
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server error. Resp Payload is null");
        }
        KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
        knLogger.info(methodName, "XDM response status - ", xdmResp.getResponseStatus());
        if (xdmResp.getResponseStatus() == 0) {
            util.populateXdmResp((KnStatusInfo) response, xdmResp);
            // TC-RESP-001/005: extract recId from customParamMap if present
            Map<String, Object> cpm = xdmResp.getCustomParamMap();
            if (cpm != null && cpm.get("GENERATED_REC_ID") != null) {
                response.setRecId(String.valueOf(cpm.get("GENERATED_REC_ID")));
                knLogger.debug(methodName, "updateTrustMatrix recId=", response.getRecId());
            }
        } else {
            knLogger.error(methodName, "Failure response from XDM");
            util.populateFailureDetails((KnStatusInfo) response, xdmResp);
        }
    } catch (KnMessageException msgEx) {
        if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
            knLogger.error(methodName, "Timeout: Request Submitted Successfully");
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT, "Request Timeout");
        } else {
            knLogger.error(methodName, "Exception from Messaging framework", msgEx);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
        }
    } catch (KnCorpDelegationException e) {
        throw e;
    } catch (Exception e) {
        throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
    }
    return response;
}

public ICorpResponseDTO deleteCorpTrustMatrix(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnJsonDeleteCorpTrustMatrixRequest request) throws KnCorpDelegationException {
    final String methodName = "deleteCorpTrustMatrix(txnInfo, authInfo, request)";
    knLogger.info(methodName, "Entry : sourceCorpId - ", request.getSourceCorpId(), " targetCorpId - ", request.getTargetCorpId());
    KnJsonDeleteCorpTrustMatrixResponse response = new KnJsonDeleteCorpTrustMatrixResponse();
    List<KnJsonDeleteHierarchyEntry> deleteHierarchy = request.getDeleteHierarchy();
    try {
        if (deleteHierarchy == null || deleteHierarchy.isEmpty()) {
            // CASE 1: full delete
            KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
            xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
            xdmRequest.setExtCorpId(request.getSourceCorpId());
            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_CORP_TRUST_MATRIX));
            Map<String, Object> customParamMap = new HashMap<>();
            customParamMap.put("TARGET_EXT_CORP_ID", request.getTargetCorpId());
            customParamMap.put("DELETE_MODE", 1);
            xdmRequest.setCustomParamMap(customParamMap);
            KnMessage respMsg = getRespMsg(xdmRequest, true);
            Object obj = respMsg.getPayLoad();
            if (obj == null) {
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server error. Resp Payload is null");
            }
            KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
            knLogger.info(methodName, "CASE 1 XDM response status - ", xdmResp.getResponseStatus());
            if (xdmResp.getResponseStatus() == 0) {
                util.populateXdmResp((KnStatusInfo) response, xdmResp);
            } else {
                util.populateFailureDetails((KnStatusInfo) response, xdmResp);
            }
        } else {
            // CASE 2: loop per deleteHierarchy entry
            KnXDMCorpRespDTO lastXdmResp = null;
            for (KnJsonDeleteHierarchyEntry entry : deleteHierarchy) {
                KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
                xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
                xdmRequest.setExtCorpId(request.getSourceCorpId());
                xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_CORP_TRUST_MATRIX));
                Map<String, Object> customParamMap = new HashMap<>();
                customParamMap.put("TARGET_EXT_CORP_ID", request.getTargetCorpId());
                customParamMap.put("DELETE_MODE", 2);
                customParamMap.put("OWNER_HIERARCHY_ID", entry.getSourceHierarchyId());
                if (entry.getTargetHierarchyIdList() != null && !entry.getTargetHierarchyIdList().isEmpty()) {
                    customParamMap.put("TARGET_HIERARCHY_IDS", entry.getTargetHierarchyIdList());
                }
                xdmRequest.setCustomParamMap(customParamMap);
                KnMessage respMsg = getRespMsg(xdmRequest, true);
                Object obj = respMsg.getPayLoad();
                if (obj == null) {
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server error. Resp Payload is null");
                }
                KnXDMCorpRespDTO xdmResp = (KnXDMCorpRespDTO) obj;
                lastXdmResp = xdmResp;
                knLogger.info(methodName, "CASE 2 entry XDM response status - ", xdmResp.getResponseStatus(), " for ownerHierarchyId=", entry.getSourceHierarchyId());
                if (xdmResp.getResponseStatus() != 0) {
                    util.populateFailureDetails((KnStatusInfo) response, xdmResp);
                    return response;
                }
            }
            // All entries succeeded - use last response to populate success
            if (lastXdmResp != null) {
                util.populateXdmResp((KnStatusInfo) response, lastXdmResp);
            }
        }
    } catch (KnMessageException msgEx) {
        if (KnAsyncErrorConstants.TIMEOUT_EXCEPTION.equals(msgEx.getErrorCode())) {
            knLogger.error(methodName, "Timeout");
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT, "Request Timeout");
        } else {
            knLogger.error(methodName, "Exception from Messaging framework", msgEx);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", msgEx);
        }
    } catch (KnCorpDelegationException e) {
        throw e;
    } catch (Exception e) {
        throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
    }
    return response;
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
