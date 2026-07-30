/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpSublistMgmtDelegator.java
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


import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isNullOrEmpty;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

import java.util.*;

import com.kodiak.common.commdto.request.KnXDMCorpCommonContactListRequestDTO;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnDistributionListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.common.commdto.common.KnXDMCorpContactDTO;
import com.kodiak.common.commdto.common.KnXDMCorpGroupDTO;
import com.kodiak.common.commdto.common.KnXDMCorpSublistDTO;
import com.kodiak.common.commdto.common.KnXDMCorpSublistInfoDTO;
import com.kodiak.common.commdto.request.KnXDMCorpInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMCorpSublistInfoRequestDTO;
import com.kodiak.common.commdto.request.KnXDMCorpSubscInfoRequestDTO;
import com.kodiak.common.commdto.response.KnXDMCorpContactListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpDistRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpSublistListRespDTO;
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

public class KnCorpSublistMgmtXDMDelegator {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSublistMgmtXDMDelegator.class);
    KnQueuInfo xdmCORPQueueInfo = null;
    KnQueuInfo xdmCORPWriteQueueInfo = null;
    private KnCorpServiceError errorMapperUtil;
    private KnCorpDelegatorUtil util;
    private KnReqResPopulationUtil resPopulationUtil;


    public KnCorpSublistMgmtXDMDelegator(KnCorpServiceError errorMapper) {
        String methodName = "KnCorpSublistMgmtXDMDelegator()";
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

    public ICorpResponseDTO createSublist(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                          String sublistName, KnStringArray mdnList, KnInContextIdInfo inContextIdInfo, String distribution,
                                          KnConstants.HIERARCHY_TYPE corpHierarchyType, KnConstants.INTERFACE_TYPE intfType, Integer userProfileListType,
                                          Integer listDistribution,String hierarchyId) throws KnCorpDelegationException {

        final String methodName = "createSublist(KnTransactionInfo ,"
                + "KnAuthInfo , String , String , KnStringArray, KnInContextIdInfo, String)";
        knLogger.entry(methodName);

        ICorpResponseDTO resp = new KnSublistInfoResponse();
        KnXDMCorpSublistInfoRequestDTO xdmRequest = new KnXDMCorpSublistInfoRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSublistName(sublistName);
        xdmRequest.setHierarchyType(corpHierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        Collection<String> collMdnList = new ArrayList<String>();
        if (!isObjectNull(mdnList)) {
            String[] listOfMDNs = mdnList.getValue();
            if (listOfMDNs != null && listOfMDNs.length > 0) {
                collMdnList.addAll(Arrays.asList(listOfMDNs));
            }
        }
        xdmRequest.setMdnList(collMdnList);

        if (isNullOrEmpty(distribution)) {
            distribution = DISTRIBUTION_DEFAULT_VALUE;
        }
        xdmRequest.setDistribution(Boolean.valueOf(distribution));
        knLogger.debug(methodName, "--->userProfileListType ", userProfileListType, " listDistribution - ", listDistribution);
        xdmRequest.setUserProfileListType(userProfileListType);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CREATE_SUBLIST));
        xdmRequest.setListDistribution(listDistribution);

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
        xdmRequest.setHierarchyId(hierarchyId);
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

                KnXDMCorpContactListRespDTO xdmResp = (KnXDMCorpContactListRespDTO) obj;
                knLogger.debug(methodName, "Processing XDM Server response - ");
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    transactionInfo.setVersionId(xdmResp.getEtag());
                    KnXDMCorpSublistInfoDTO xdmContactList = xdmResp.getContactListInfo();
                    KnSublistInfo sublistInfo = new KnSublistInfo();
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
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.createSubListResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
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

    public KnStatusInfo modifySublist(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                      String sublistId, String newSublistName, KnStringArray addedMdnList, KnStringArray removedMdnList,
                                      KnInContextIdInfo inContextIdInfo, String distribution, KnConstants.HIERARCHY_TYPE corpHierarchyType)
            throws KnCorpDelegationException {

        final String methodName = "modifySublist(KnTransactionInfo , KnAuthInfo , String , String , String, "
                + "KnStringArray, KnStringArray, KnInContextIdInfo, String)";
        knLogger.debug(methodName);

        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpSublistInfoRequestDTO xdmRequest = new KnXDMCorpSublistInfoRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSublistId(sublistId);
        xdmRequest.setSublistName(newSublistName);
        xdmRequest.setHierarchyType(corpHierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        Collection<String> collAddedMDNlist = new ArrayList<String>();
        if (!isObjectNull(addedMdnList)) {
            String[] listOfAddedMDNs = addedMdnList.getValue();
            if (listOfAddedMDNs != null && listOfAddedMDNs.length > 0) {
                collAddedMDNlist.addAll(Arrays.asList(listOfAddedMDNs));
            }
        }
        xdmRequest.setMdnList(collAddedMDNlist);

        // Added Linked List to maintain the order of the mdns
        LinkedList<String> collRemovedMDNlist = new LinkedList<String>();
        if (!isObjectNull(removedMdnList)) {
            String[] listOfRemovedMDNs = removedMdnList.getValue();
            if (listOfRemovedMDNs != null && listOfRemovedMDNs.length > 0) {
                collRemovedMDNlist.addAll(Arrays.asList(listOfRemovedMDNs));
            }
        }
        xdmRequest.setRemovedMdnList(collRemovedMDNlist);

        xdmRequest.setETag(transactionInfo.getVersionId());
        if (isNullOrEmpty(distribution)) {
            distribution = DISTRIBUTION_DEFAULT_VALUE;
        }
        xdmRequest.setDistribution(Boolean.valueOf(distribution));
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_SUBLIST));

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
                    transactionInfo.setVersionId(xdmResp.getEtag());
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

    public KnStatusInfo deleteSublist(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                      String sublistId, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE corpHierarchyType)
            throws KnCorpDelegationException {

        final String methodName = "deleteSublist(KnTransactionInfo , KnAuthInfo , String , String , String, KnInContextIdInfo)";
        knLogger.entry(methodName);

        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpSublistInfoRequestDTO xdmRequest = new KnXDMCorpSublistInfoRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSublistId(sublistId);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_DELETE_SUBLIST));
        xdmRequest.setHierarchyType(corpHierarchyType);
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
                knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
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

    public ICorpResponseDTO getSublistDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                              String sublistId, KnInContextIdInfo inContextIdInfo,
                                              KnConstants.HIERARCHY_TYPE hierarchyInterfaceType,
                                              KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

        final String methodName = "getSublistDetails(KnTransactionInfo, KnAuthInfo, String, String, String, KnInContextIdInfo)";
        knLogger.entry(methodName);

        ICorpResponseDTO resp = new KnSublistDetailsResponse();
        KnXDMCorpSublistInfoRequestDTO xdmRequest = new KnXDMCorpSublistInfoRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSublistId(sublistId);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBLIST_DETAILS));
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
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
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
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
                    KnSublistInfo sublistInfo = new KnSublistInfo();
                    sublistInfo.setSublistId(xdmContactList.getSublistId());
                    sublistInfo.setSublistName(xdmContactList.getSublistName());
                    sublistInfo.setSublistType(xdmContactList.getSublistType());
                    knLogger.debug(methodName, "--->xdmContactList.getUserProfileListType() ", xdmContactList.getUserProfileListType());
                    if (xdmContactList.getUserProfileListType() != null) {
                        sublistInfo.setUserProfileListType(xdmContactList.getUserProfileListType());
                    }
                    if (null != xdmContactList.getListDistribution()) {
                        sublistInfo.setListDistribution(xdmContactList.getListDistribution());
                    }
                    // sublistInfo.setMemberCount(xdmContactList.getMemberCount());
                    resp.setSublistInfo(sublistInfo);

                    Collection<KnXDMCorpContactDTO> xdmMemberList = xdmContactList.getMemberList();
                    KnContactInfoList contactInfoList = new KnContactInfoList();
                    if (xdmMemberList != null && !xdmMemberList.isEmpty()) {
                        KnContactInfo[] contactArr = new KnContactInfo[xdmMemberList.size()];
                        int i = 0;
                        for (KnXDMCorpContactDTO xdmContact : xdmMemberList) {
                            KnContactInfo contact = new KnContactInfo();
                            contact.setMdn(xdmContact.getMdn());
                            contact.setDisplayName(xdmContact.getName());
                            contact.setContactType(xdmContact.getContactType());
                            contact.setMaxContactsLimitFlag(xdmContact.getMaxContactsLimitFlag());
                            contact.setProtocolVersion(String.valueOf(xdmContact.getClientMajorVersion()));
                            String serviceAuthStatus = xdmContact.getServiceAuthStatus();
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
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getSublistDetailsResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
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

    public ICorpResponseDTO getAllSublists(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                           KnInContextIdInfo inContextIdInfo, int customApiCall, KnConstants.HIERARCHY_TYPE corpHierarchyType,
                                           int nextToken, int fetchSize, KnConstants.INTERFACE_TYPE intfType,String hierarchyId)
            throws KnCorpDelegationException {

        final String methodName = "getAllSublists()";
        knLogger.entry(methodName, transactionInfo, authInfo, corpId, inContextIdInfo, customApiCall, corpHierarchyType, nextToken, fetchSize, intfType);
        knLogger.debug(methodName, "customApiCall passed ", customApiCall);
        ICorpResponseDTO resp = new KnSublistListResponse();
        KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setNextToken(nextToken);
        xdmRequest.setFetchSize(fetchSize);
        xdmRequest.setHierarchyType(corpHierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setHierarchyId(hierarchyId);
        if (customApiCall == 0) {
            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_ALL_SUBLIST));
        } else if (customApiCall == 1) {
            // set operation type for custom API
            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CORP_CUSTOM));
            // setting custom parameters in the Map
            Map<String, Object> customParamMap = new HashMap<String, Object>();
            String masterListVersionId = transactionInfo.getMasterListVersionId();
            customParamMap.put(KnConstants.MASTERLISTVERSIONID, masterListVersionId);
            customParamMap.put(KnConstants.ACTION, KnConstants.ACTION_GET_ALL_SUBLIST);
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
            knLogger.debug(methodName, "Before call to messaging framework processRequest.", xdmRequest);
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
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
                if (!(obj instanceof KnXDMCorpSublistListRespDTO)) {
                    knLogger.error(methodName, "Incompatible Response object from XDM Server - ", obj.getClass());
                    throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Internal Server Error");
                }

                KnXDMCorpSublistListRespDTO xdmResp = (KnXDMCorpSublistListRespDTO) obj;
                knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
                // resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    // Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    Collection<KnXDMCorpSublistDTO> xdmSublistLists = xdmResp.getSublistLists();
                    KnSublistList sublistList = new KnSublistList();
                    KnSublistInfo[] listinfoArr = new KnSublistInfo[xdmSublistLists.size()];
                    int i = 0;
                    for (KnXDMCorpSublistDTO xdmListInfo : xdmSublistLists) {
                        KnSublistInfo list = new KnSublistInfo();
                        list.setSublistId(xdmListInfo.getSublistId());
                        list.setSublistName(xdmListInfo.getSublistName());
                        list.setSublistType(xdmListInfo.getSublistType());
                        list.setMemberCount(xdmListInfo.getMemberCount());
                        knLogger.debug(methodName, "--->xdmListInfo.getUserProfileListType() ", xdmListInfo.getUserProfileListType());
                        if (xdmListInfo.getUserProfileListType() != null) {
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
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getAllSublistResponsePopulation(respMsg.getPayLoad(), util, nextToken, fetchSize);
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
            knLogger.debug(methodName, "Exit point - ",resp);
        }
        return resp;
    }

    public ICorpResponseDTO getDistributionList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                String corpId, String sublistId, String filterType, KnInContextIdInfo inContextIdInfo,
                                                KnConstants.HIERARCHY_TYPE corpHierarchyType, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

        final String methodName = "getDistributionList(KnTransactionInfo, KnAuthInfo, String, String, String, KnInContextIdInfo)";
        knLogger.entry(methodName);
        ICorpResponseDTO resp = new KnDistributionListResponse();
        KnXDMCorpSublistInfoRequestDTO xdmRequest = new KnXDMCorpSublistInfoRequestDTO();

        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSublistId(sublistId);
        if (filterType == null || filterType.equals("")) {
            filterType = KnCorpServiceConstants.DEFAULT_FILTER_TYPE;
        }
        xdmRequest.setFilterType(filterType);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_DISTRIBUTION_LIST));
        xdmRequest.setHierarchyType(corpHierarchyType);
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
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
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
                        KnDistributedContactInfo[] distContactInfoArr = new KnDistributedContactInfo[xdmContactList
                                .size()];
                        KnDistributedContactList distConList = new KnDistributedContactList();
                        int i = 0;
                        for (KnXDMCorpContactDTO xdmConntactDto : xdmContactList) {
                            KnDistributedContactInfo distContactInfo = new KnDistributedContactInfo();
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
                        KnGroupInfo[] grpInfoArr = new KnGroupInfo[xdmGroupList.size()];
                        KnGroupInfoList grpInfoList = new KnGroupInfoList();
                        int j = 0;
                        for (KnXDMCorpGroupDTO grpGrpDto : xdmGroupList) {
                            KnGroupInfo grpInfo = new KnGroupInfo();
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
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getDistributionListResponsePopulation(respMsg.getPayLoad(), util);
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
     * This method returns the list of sublist where the request MDN exist as
     * member.
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param subscriberMdn
     * @param inContextIdInfo
     * @return
     * @throws KnCorpDelegationException
     */
    public ICorpResponseDTO getSubscriberSublists(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                  String corpId, String subscriberMdn, KnInContextIdInfo inContextIdInfo,
                                                  KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getSubscriberSublists()";
        knLogger.entry(methodName);
        knLogger.debug(methodName, "subscriberMdn passed ", KnGDPRTemplate.mdn(subscriberMdn));
        ICorpResponseDTO resp = new KnSublistListResponse();
        KnXDMCorpSubscInfoRequestDTO xdmRequest = new KnXDMCorpSubscInfoRequestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBSCR_SUBLISTS));
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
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
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo, KnMessage.class);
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

                    KnSublistList sublistList = new KnSublistList();
                    KnSublistInfo[] listinfoArr = new KnSublistInfo[xdmSublistLists.size()];
                    int i = 0;
                    for (KnXDMCorpSublistDTO xdmListInfo : xdmSublistLists) {
                        KnSublistInfo list = new KnSublistInfo();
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
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                resp = resPopulationUtil.getSubscriberSublistsResponsePopulation(respMsg.getPayLoad(), util);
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

    public KnStatusInfo removeSubscribersAllSublist(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                    String corpId, String subscriberMdn, KnInContextIdInfo inContextIdInfo,
                                                    KnConstants.HIERARCHY_TYPE hierarchyInterfaceType) throws KnCorpDelegationException {

        final String methodName = "removeSubscribersAllSublist(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpSubscInfoRequestDTO xdmRequest = new KnXDMCorpSubscInfoRequestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_REMOVE_SUBSFROM_ALLSUBLIST));
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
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
                    if (xdmResp.isSublistExists())
                        resp.setIsSublistExists(TRUE_STRING);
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

    public KnStatusInfo unAssignCommonContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo,
                                                  String corpId, String commonSubListId, List<String> mdnList, KnConstants.HIERARCHY_TYPE corpHierarchyType)
            throws KnCorpDelegationException {
        final String methodName = "unAssignCommonContactList";
        knLogger.debug(methodName, "Entry point corpId - ", corpId, " commonSubListId :", commonSubListId);
        knLogger.debug("mdnList :", KnGDPRTemplate.mdnList(mdnList));
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpCommonContactListRequestDTO xdmRequest = new KnXDMCorpCommonContactListRequestDTO();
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
        xdmRequest.setCommonSublistId(commonSubListId);
        xdmRequest.setAddedMdnList(mdnList);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_UNASSIGN_COMMON_CONTACT_LIST_TO_SUBSCRIBERS));
        xdmRequest.setHierarchyType(corpHierarchyType);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest xdmRequest:", xdmRequest);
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

    public KnStatusInfo assignCommonContactListToSubscribers(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId, String commonSubListId, List<String> mdnList, KnInContextIdInfo inContextIdInfo, KnConstants.HIERARCHY_TYPE hierarchyType)
            throws KnCorpDelegationException {
        final String methodName = "assignCommonContactListToSubscribers";
        knLogger.entry(methodName, "Entry point corpId - ", corpId, " commonSubListId :", commonSubListId);
        knLogger.debug("mdnList :", KnGDPRTemplate.mdnList(mdnList));
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpCommonContactListRequestDTO xdmRequest = new KnXDMCorpCommonContactListRequestDTO();
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setEtag(Long.valueOf(transactionInfo.getVersionId()));
        xdmRequest.setAddedMdnList(mdnList);
        xdmRequest.setCommonSublistId(commonSubListId);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_ASSIGN_COMMON_CONTACT_LIST_TO_SUBSCRIBERS));
        xdmRequest.setHierarchyType(hierarchyType);

        //setting custom parameters in the Map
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
                knLogger.debug(methodName, "Processing XDM Server response - ", xdmResp);
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                    //Success - populateXdmResp xdm success
                    util.populateXdmResp(resp, xdmResp);
                    transactionInfo.setVersionId(xdmResp.getEtag());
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
            knLogger.error(methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ");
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
