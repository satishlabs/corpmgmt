/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import com.kodiak.common.commdto.common.KnPTTSettingDocInfoDTO;
import com.kodiak.common.commdto.common.KnXDMMdnInfoDTO;
import com.kodiak.common.commdto.common.KnXDMPTTSettingHierarchyListDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonMDN;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonPTTSettingDocDetail;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonPTTSettingDocIds;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonPttSettingHierarchyList;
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
import com.kodiak.common.commdto.request.KnXDMCorpPTTSettingRequestDTO;
import com.kodiak.common.commdto.response.KnXDMPTTSettingRespDTO;

import java.util.*;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

public class KnCorpPttSettingDelegator {

	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpPttSettingDelegator.class);

	KnQueuInfo xdmCORPQueueInfo =null;
	KnQueuInfo xdmCORPWriteQueueInfo =null;
	private KnCorpServiceError errorMapperUtil;
	private KnCorpDelegatorUtil util;
	private KnReqResPopulationUtil resPopulationUtil;

	public KnCorpPttSettingDelegator() {
	}

	public KnCorpPttSettingDelegator(KnCorpServiceError errorMapper) {
		String methodName = "KnCorpPttSettingDelegator()";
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


	public KnStatusInfo assignPttSettingDocToMdns(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
			String corpId, String hierarchyId, List<String> assignMdnList, String pttSettingDocId )
			throws KnCorpDelegationException {

		final String methodName = "assignPttSettingDocToMdns()";

		KnStatusInfo resp = new KnStatusInfo();
		Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpPTTSettingRequestDTO xdmRequest = new KnXDMCorpPTTSettingRequestDTO();
		xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_ASSIGN_PTT_SETTING_TO_MDN_LIST));
		xdmRequest.setMdnList(assignMdnList);
        xdmRequest.setHierarchyId(hierarchyId);
        xdmRequest.setPttSettingId(pttSettingDocId);
		xdmRequest.setCorpId(corpId);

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

    public ICorpResponseDTO getAllPttSettingDocIDList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String hierarchyId, KnInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {
        final String methodName = "getAllPttSettingDocIDList()";
        knLogger.info(methodName, "Entry point corpId - ",corpId);
        KnJsonPttSettingDocIDResponse response = new KnJsonPttSettingDocIDResponse();
        KnXDMCorpPTTSettingRequestDTO xdmRequest = new KnXDMCorpPTTSettingRequestDTO();

        xdmRequest.setCorpId(corpId);
        xdmRequest.setHierarchyId(hierarchyId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_PTT_SETTING_TEMPLATE_LIST));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = txnInfo.getMasterListVersionId();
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
        knLogger.debug(methodName, "Before call to messaging framework xdmRequest.", xdmRequest);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value()) {
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
                if (obj instanceof KnXDMPTTSettingRespDTO) {
                    KnXDMPTTSettingRespDTO  xdmResp = (KnXDMPTTSettingRespDTO ) obj;
                    knLogger.debug(methodName, "Processing XDM Server response - ");
                    // resp.set
                    int xdmStatus = xdmResp.getResponseStatus();
                    if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                        util.populateXdmResp((KnStatusInfo) response, xdmResp);
                        List<KnJsonPTTSettingDocIds> pttSettingDocList = new ArrayList<>();
                        for(KnPTTSettingDocInfoDTO docList:xdmResp.getPttSettingDocList()){
                            KnJsonPTTSettingDocIds  pTTSettingDoc= new KnJsonPTTSettingDocIds();
                            pTTSettingDoc.setDocId(docList.getDocId());
                            pTTSettingDoc.setDocName(docList.getDocName());
                            pTTSettingDoc.setIsDefault(docList.getIsDefault());
                            pTTSettingDoc.setMdnCount(docList.getMdnCount());
                            pTTSettingDoc.setIsSystemDefault(docList.getIsSystemDefault());
                            pttSettingDocList.add(pTTSettingDoc);
                        }
                        response.setPttSettingDocList(pttSettingDocList);
                    } else {
                        knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                        util.populateFailureDetails((KnJsonPttSettingDocIDResponse) response, xdmResp);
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
        knLogger.debug(methodName, "Sending resp ", response);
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

    public KnStatusInfo assignPttSettingDocToHierarchy(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
                                                       String corpId,List<KnJsonPttSettingHierarchyList> assignPttSettingDocList )
            throws KnCorpDelegationException {

        final String methodName = "assignPttSettingDocToMdns()";

        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> customParamMap = new HashMap<>();

        KnXDMCorpPTTSettingRequestDTO xdmRequest = new KnXDMCorpPTTSettingRequestDTO();
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_ASSIGN_PTT_SETTING_TO_HIERARCHY));
        xdmRequest.setCorpId(corpId);
        List<KnXDMPTTSettingHierarchyListDTO> pttSettingHierarchyListDTOS = new ArrayList<>();
        for(KnJsonPttSettingHierarchyList assignPttSettingDoc: assignPttSettingDocList){
            KnXDMPTTSettingHierarchyListDTO pttSettingHierarchyListDTO = new KnXDMPTTSettingHierarchyListDTO();
            pttSettingHierarchyListDTO.setHierarchyId(assignPttSettingDoc.getHierarchyId());
            pttSettingHierarchyListDTO.setPttSettingDocList(List.of(assignPttSettingDoc.getPttSettingDocList()));
            pttSettingHierarchyListDTOS.add(pttSettingHierarchyListDTO);
        }
        xdmRequest.setPttSettingDocList(pttSettingHierarchyListDTOS);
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

    public KnStatusInfo unAssignPttSettingToHierarchy(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
                                                       String corpId, List<KnJsonPttSettingHierarchyList> unAssignPttSettingDocList)
            throws KnCorpDelegationException {

        final String methodName = "unAssignPttSettingToHierarchy()";

        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpPTTSettingRequestDTO xdmRequest = new KnXDMCorpPTTSettingRequestDTO();
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UNASSIGN_PTT_SETTING_TO_HIERARCHY));
        List<KnXDMPTTSettingHierarchyListDTO> pttSettingHierarchyListDTOS = new ArrayList<>();
        for(KnJsonPttSettingHierarchyList  assignPttSettingDoc: unAssignPttSettingDocList){
            KnXDMPTTSettingHierarchyListDTO pttSettingHierarchyListDTO = new KnXDMPTTSettingHierarchyListDTO();
            pttSettingHierarchyListDTO.setHierarchyId(assignPttSettingDoc.getHierarchyId());
            pttSettingHierarchyListDTO.setPttSettingDocList(List.of(assignPttSettingDoc.getPttSettingDocList()));
            pttSettingHierarchyListDTOS.add(pttSettingHierarchyListDTO);
        }
        xdmRequest.setPttSettingDocList(pttSettingHierarchyListDTOS);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setCorpId(corpId);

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

    public ICorpResponseDTO getPttSettingDocMdnList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId, String hierarchyId, String pttSettingDocId, KnInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {
        final String methodName = "getPttSettingDocMdnList(KnTransactionInfo, KnAuthInfo, corpId, hierarchyId, pttSettingDocId, inContextIdInfo)";
        knLogger.info(methodName, "Entry point : corpId - ", corpId);
        KnJsonGetPttSettingDocMdnListResponse response = new KnJsonGetPttSettingDocMdnListResponse();
        KnXDMCorpPTTSettingRequestDTO xdmRequest = new KnXDMCorpPTTSettingRequestDTO();

        xdmRequest.setCorpId(corpId);
        xdmRequest.setHierarchyId(hierarchyId);
        xdmRequest.setPttSettingId(pttSettingDocId);
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_PTT_SETTING_MDN_LIST));

        Map<String, Object> customParamMap = new HashMap<String, Object>();
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        //customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            knLogger.info(methodName, "Recieved XDM Server SUccess response");
            Object obj = respMsg.getPayLoad();
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }

            knLogger.debug("obj recieved from xdm is -->", obj);
            if(obj instanceof KnXDMPTTSettingRespDTO)
            {
                KnXDMPTTSettingRespDTO xdmResp = (KnXDMPTTSettingRespDTO) obj;
                knLogger.info(methodName, "Processing XDM Server response - ", xdmResp);
                //setting the xdm response
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    util.populateXdmResp((KnStatusInfo) response, xdmResp);
                    List<KnJsonMDN> mdnList = new ArrayList<>();
                    for (KnXDMMdnInfoDTO list : xdmResp.getMdnList()) {
                        KnJsonMDN mdn = new KnJsonMDN();
                        mdn.setMdn(list.getMdn());
                        mdn.setName(list.getName());
                        mdnList.add(mdn);
                    }
                    response.setMdnList(mdnList);
                    response.setCorpid(corpId);
                } else {
                    knLogger.error(methodName, "Processing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo) response, xdmResp);
                }

            } else {
                knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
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
        }
        return response;
    }


    public ICorpResponseDTO getPttSettingDocList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId, String pttSettingDocId, KnInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {
        final String methodName = "getPttSettingDocList(KnTransactionInfo, KnAuthInfo, corpId, pttSettingDocId, inContextIdInfo)";
        knLogger.info(methodName, "Entry point : corpId - ", corpId);
        KnJsonGetPttSettingDocResponse response = new KnJsonGetPttSettingDocResponse();
        KnXDMCorpPTTSettingRequestDTO xdmRequest = new KnXDMCorpPTTSettingRequestDTO();

        xdmRequest.setCorpId(corpId);
        xdmRequest.setPttSettingId(pttSettingDocId);
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_PTT_SETTING_DOC));

        Map<String, Object> customParamMap = new HashMap<String, Object>();
        if (inContextIdInfo != null) {
            customParamMap.put(KnConstants.IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
        }
        //customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        KnMessage respMsg;
        try {
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            // processing for the response payload
            // 1. check for status - failure / success - boolean
            // 2. either process for success or failure based on status
            knLogger.info(methodName, "Recieved XDM Server SUccess response");
            Object obj = respMsg.getPayLoad();
            if (obj == null) {
                knLogger.error(methodName, "Resp Payload is null - ");
                throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                        "Internal Server error. Resp Payload is null");
            }

            knLogger.debug("obj recieved from xdm is -->", obj);
            KnXDMPTTSettingRespDTO xdmResp = (KnXDMPTTSettingRespDTO) obj;
            knLogger.info(methodName, "Processing XDM Server response - ", xdmResp);
            //setting the xdm response
            int xdmStatus = xdmResp.getResponseStatus();
            if (xdmStatus == 0) {
                util.populateXdmResp((KnStatusInfo) response, xdmResp);
                KnJsonPTTSettingDocDetail pttSettingDocDetail = new KnJsonPTTSettingDocDetail();
                pttSettingDocDetail.setPttSettingDocId(xdmResp.getPttTemplateId());
                pttSettingDocDetail.setPttSettingInfo(xdmResp.getPttSettingDocInfo());
                pttSettingDocDetail.setTemplateName(xdmResp.getTemplateName());
                pttSettingDocDetail.setTemplateVer(xdmResp.getTemplateVer());
                response.setPttSettingDocDetail(pttSettingDocDetail);
                response.setCorpid(corpId);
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

    public KnStatusInfo setDefaultPttSettingDoc(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
                                                String corpId, String hierarchyId, String pttSettingDocId )
            throws KnCorpDelegationException {

        final String methodName = "assignPttSettingDocToMdns()";

        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpPTTSettingRequestDTO xdmRequest = new KnXDMCorpPTTSettingRequestDTO();
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_SET_DEFAULT_PTT_SETTING_DOC));
        xdmRequest.setHierarchyId(hierarchyId);
        xdmRequest.setPttSettingId(pttSettingDocId);
        xdmRequest.setCorpId(corpId);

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


    public KnStatusInfo unAssignPttSettingDocToMdns(KnTransactionInfo txnInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
                                                  String corpId, String hierarchyId, List<String> unAssignMdnList, String pttSettingDocId )
            throws KnCorpDelegationException {

        final String methodName = "unAssignPttSettingDocToMdns()";

        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> customParamMap = new HashMap<>();
        KnXDMCorpPTTSettingRequestDTO xdmRequest = new KnXDMCorpPTTSettingRequestDTO();
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UNASSIGN_PTT_SETTING_TO_MDN_LIST));
        xdmRequest.setMdnList(unAssignMdnList);
        xdmRequest.setHierarchyId(hierarchyId);
        xdmRequest.setPttSettingId(pttSettingDocId);
        xdmRequest.setCorpId(corpId);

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








}
