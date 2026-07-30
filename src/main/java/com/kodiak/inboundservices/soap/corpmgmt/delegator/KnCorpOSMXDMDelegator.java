/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.kodiak.common.commdto.request.KnXDMCorpOSMRequestDTO;
import com.kodiak.common.commdto.request.KnXDMOSMInfoRequestDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnOSMGroupMap;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnOSMInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMInfoListDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMInfoListResponse;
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

public class KnCorpOSMXDMDelegator {

	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpOSMXDMDelegator.class);

	KnQueuInfo xdmCORPQueueInfo =null;
	KnQueuInfo xdmCORPWriteQueueInfo =null;
	private KnCorpServiceError errorMapperUtil;
	private KnCorpDelegatorUtil util;
	private KnReqResPopulationUtil resPopulationUtil;

	public KnCorpOSMXDMDelegator() {
	}

	public KnCorpOSMXDMDelegator(KnCorpServiceError errorMapper) {
		String methodName = "KnCorpOSMXDMDelegator()";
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

	public KnStatusInfo createOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
			String corpId, String OSMListName, Set<KnOSMInfoDTO> addedOSMMsgList, String isDefault,
			KnConstants.HIERARCHY_TYPE hierarchyType, String hierarchyId) throws KnCorpDelegationException {
		final String methodName = "createOSMList()";

		KnStatusInfo resp = new KnStatusInfo();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpOSMRequestDTO xdmRequest = new KnXDMCorpOSMRequestDTO();

		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_OSM_LIST));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
        xdmRequest.setHierarchyId(hierarchyId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setIsDefault((isDefault!=null&&!isDefault.isEmpty())?isDefault:"0");

		Set<KnXDMOSMInfoRequestDTO> addedOSMMsgListReq = new HashSet<>();
		for (KnOSMInfoDTO osmDto : addedOSMMsgList) {
			addedOSMMsgListReq.add(new KnXDMOSMInfoRequestDTO(osmDto.getMsgId(), osmDto.getMsgOrderId(),
					osmDto.getMsgType(), osmDto.getMsgShortText(), osmDto.getMsg()));
		}
		xdmRequest.setAddedOSMMsgList(addedOSMMsgListReq);

		xdmRequest.setOSMListName(OSMListName);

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
                        if (xdmResp.getOSMListID() != null && !xdmResp.getOSMListID().isEmpty()) {
                            resp.setOsmListId(xdmResp.getOSMListID());
                        }else {
                            knLogger.warn(methodName, "OSM List Id is not returned in the response from XDM Server");
                        }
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

	public KnStatusInfo updateOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
			String corpId, String OSMListId, String OSMListName, String isDefault, Set<KnOSMInfoDTO> addedOSMMsgList,
			Set<KnOSMInfoDTO> modifiedOSMMsgList, Set<KnOSMInfoDTO> removedOSMMsgList,
			KnConstants.HIERARCHY_TYPE hierarchyType,String hierarchyId) throws KnCorpDelegationException {
		final String methodName = "updateOSMList()";

		KnStatusInfo resp = new KnStatusInfo();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpOSMRequestDTO xdmRequest = new KnXDMCorpOSMRequestDTO();

		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UPDATE_OSM_LIST));
		xdmRequest.setHierarchyType(hierarchyType);

		if (addedOSMMsgList != null) {
			Set<KnXDMOSMInfoRequestDTO> addedOSMMsgListReq = new HashSet<>();
			for (KnOSMInfoDTO osmDto : addedOSMMsgList) {
				addedOSMMsgListReq.add(new KnXDMOSMInfoRequestDTO(osmDto.getMsgId(), osmDto.getMsgOrderId(),
						osmDto.getMsgType(), osmDto.getMsgShortText(), osmDto.getMsg()));
			}
			xdmRequest.setAddedOSMMsgList(addedOSMMsgListReq);
		}

		if (modifiedOSMMsgList != null) {
			Set<KnXDMOSMInfoRequestDTO> modifiedOSMMsgListReq = new HashSet<>();
			for (KnOSMInfoDTO osmDto : modifiedOSMMsgList) {

				modifiedOSMMsgListReq.add(new KnXDMOSMInfoRequestDTO(osmDto.getMsgId(), osmDto.getMsgOrderId(),
						osmDto.getMsgType(), osmDto.getMsgShortText(), osmDto.getMsg()));
			}
			xdmRequest.setModifiedOSMMsgList(modifiedOSMMsgListReq);
		}

		if (removedOSMMsgList != null) {
			Set<KnXDMOSMInfoRequestDTO> removedOSMMsgListReq = new HashSet<>();
			for (KnOSMInfoDTO osmDto : removedOSMMsgList) {
				removedOSMMsgListReq.add(new KnXDMOSMInfoRequestDTO(osmDto.getMsgId(), osmDto.getMsgOrderId(),
						osmDto.getMsgType(), osmDto.getMsgShortText(), osmDto.getMsg()));
			}
			xdmRequest.setRemovedOSMMsgList(removedOSMMsgListReq);
		}

		xdmRequest.setOSMListName(OSMListName);
		xdmRequest.setOSMListId(OSMListId);
		xdmRequest.setIsDefault((isDefault!=null&&!isDefault.isEmpty())?isDefault:"0");
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
        if(hierarchyId!=null && !hierarchyId.isEmpty()){
            xdmRequest.setHierarchyId(hierarchyId);
        }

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

	public KnStatusInfo deleteOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
			String corpId, String OSMListId, KnConstants.HIERARCHY_TYPE hierarchyType)
			throws KnCorpDelegationException {

		final String methodName = "deleteOSMList()";

		KnStatusInfo resp = new KnStatusInfo();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpOSMRequestDTO xdmRequest = new KnXDMCorpOSMRequestDTO();

		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_OSM_LIST));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setOSMListId(OSMListId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);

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

	public KnCorpOSMInfoListResponse getOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			KnInContextIdInfo inContextIdInfo, String corpId, KnConstants.HIERARCHY_TYPE hierarchyType,String hierarchyId)
			throws KnCorpDelegationException {

		final String methodName = "getOSMList()";
		KnCorpOSMInfoListResponse resp = new KnCorpOSMInfoListResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpOSMRequestDTO xdmRequest = new KnXDMCorpOSMRequestDTO();

            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_OSM_LIST));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
        xdmRequest.setHierarchyId(hierarchyId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);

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
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				resp = resPopulationUtil.corpOSMListResponsePopulation(respMsg.getPayLoad(), util);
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
	
	public KnCorpOSMGroupListResponse getOSMGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			KnInContextIdInfo inContextIdInfo, String corpId,KnStringArray OSMListIds, KnConstants.HIERARCHY_TYPE hierarchyType)
			throws KnCorpDelegationException {

		final String methodName = "getOSMList()";
		KnCorpOSMGroupListResponse resp = new KnCorpOSMGroupListResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpOSMRequestDTO xdmRequest = new KnXDMCorpOSMRequestDTO();
		List<String> OSMList=new ArrayList<>();
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_OSM_GROUP_LIST));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
		
		for(String osmId:OSMListIds.getValue()) {
			OSMList.add(osmId);
		}
		xdmRequest.setOSMListIds(OSMList);
		xdmRequest.setVersion(CORP_SOAP_VERSION);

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
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				resp = resPopulationUtil.corpOSMGroupListResponsePopulation(respMsg.getPayLoad(), util);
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

	public KnCorpOSMInfoListDetailsResponse getOSMListDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			KnInContextIdInfo inContextIdInfo, String corpId, String OSMListId,
			KnConstants.HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException {
		final String methodName = "getOSMListDetails()";

		KnCorpOSMInfoListDetailsResponse resp = new KnCorpOSMInfoListDetailsResponse();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpOSMRequestDTO xdmRequest = new KnXDMCorpOSMRequestDTO();

		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_OSM_LIST_DETAILS));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setOSMListId(OSMListId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);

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
			respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
			knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
			int status = respMsg.getRespStatus().value();
			if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
				knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
				throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
						"Request Timeout");
			} else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
				resp = resPopulationUtil.corpOSMListDetailsResponsePopulation(respMsg.getPayLoad(), util);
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

	public KnStatusInfo assigningBulkOSMIdToGroup(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			KnInContextIdInfo inContextIdInfo, String corpId, KnOSMGroupMap OSMIdMap,
			KnConstants.HIERARCHY_TYPE hierarchyType) throws KnCorpDelegationException {
		final String methodName = "assigningBulkOSMIdToGroup()";

		KnStatusInfo resp = new KnStatusInfo();
		Map<String, Object> customParamMap = new HashMap<>();
		KnXDMCorpOSMRequestDTO xdmRequest = new KnXDMCorpOSMRequestDTO();
		KnStringArray addedGroup = OSMIdMap.getAddedGroupIds();
		KnStringArray removedGroup = OSMIdMap.getRemovedGroupIds();

		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ASSIGN_OSMLISTID_TO_GROUP));
		xdmRequest.setHierarchyType(hierarchyType);
		xdmRequest.setCorpId(corpId);
		xdmRequest.setVersion(CORP_SOAP_VERSION);
		xdmRequest.setOSMListId(OSMIdMap.getOSMListId());

		if (addedGroup != null) {
			List<String> addedGroupsList = new ArrayList<>();
			for (String addGroup : addedGroup.getValue()) {

				addedGroupsList.add(addGroup);
			}
			xdmRequest.setAssignedOSMIdToGroupIds(addedGroupsList);
		}
		if (removedGroup != null) {
			List<String> removedGroupsList = new ArrayList<>();
			for (String removeGroup : removedGroup.getValue()) {
				removedGroupsList.add(removeGroup);
			}
			xdmRequest.setRemovedOSMIdFromGroupIds(removedGroupsList);
		}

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
