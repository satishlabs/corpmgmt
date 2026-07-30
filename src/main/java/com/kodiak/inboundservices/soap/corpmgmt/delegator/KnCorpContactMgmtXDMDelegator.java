/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpContactMgmtXDMDelegator.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        07-01-2011      7.0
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



import static com.kodiak.common.resources.KnConstants.ENABLED;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.common.resources.KnConstants.ACTION_GET_MASTERLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.kodiak.common.commdto.request.*;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.frameworks.messaging.common.dto.KnMessage;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnContactInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnExtSubsListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnReverseContactResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberContactInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnEffectiveContactLimitResolver;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.common.commdto.common.KnExternalSubsDetailsDTO;
import com.kodiak.common.commdto.common.KnIdDetailsListDTO;
import com.kodiak.common.commdto.common.KnXDMCorpContactDTO;
import com.kodiak.common.commdto.common.KnXDMCorpSublistDTO;
import com.kodiak.common.commdto.common.KnXDMMdnInfoDTO;
import com.kodiak.common.commdto.response.KnReverseContactResponseDto;
import com.kodiak.common.commdto.response.KnXDMCorpContactListRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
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

public class KnCorpContactMgmtXDMDelegator {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpContactMgmtXDMDelegator.class);
    KnQueuInfo xdmCORPQueueInfo =null;
    KnQueuInfo xdmCORPWriteQueueInfo =null;
    private KnCorpServiceError errorMapperUtil;
    private KnCorpDelegatorUtil util;
    private KnReqResPopulationUtil resPopulationUtil;

    public KnCorpContactMgmtXDMDelegator(KnCorpServiceError errorMapper) {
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
            KnNormalizeImpl.getInstance();
        } catch (KnNormException e) {
            knLogger.fatal(methodName, "KnNormException occured - ", e);
        } catch (Exception e) {
            knLogger.fatal(methodName, new KnException("", e.getMessage(), e));
        }
    }

    public ICorpResponseDTO getMasterList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                          Integer filterType, Integer nextToken, Integer fetchSize, Integer sortType,
                                          KnStringArray idList, String inContextId, String idType, int customApiCall,
                                          KnConstants.HIERARCHY_TYPE hierarchy_type, KnConstants.INTERFACE_TYPE intfType)
            throws KnCorpDelegationException {

        final String methodName = "getMasterList(KnTransactionInfo, KnAuthInfo, String, String, String )";
        knLogger.entry(methodName);

        ICorpResponseDTO resp = new KnSubscriberInfoListResponse();
        //
        KnXDMCorpInfoRequestDTO xdmRequest = new KnXDMCorpInfoRequestDTO();
        //xdmRequest.setAuthDTO(authInfo);
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setFilterType(filterType);
        xdmRequest.setNextToken(nextToken);
        xdmRequest.setFetchSize(fetchSize);
        xdmRequest.setSortType(sortType);
        xdmRequest.setHierarchyType(hierarchy_type);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        if (customApiCall == 0) {
            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_CORP_MASTERLIST));
        } else if (customApiCall == 1) {
            // set operation id for custom api
            xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_CORP_CUSTOM));
            //setting custom parameters in map
            Map<String, Object> customParamMap = new HashMap<String, Object>();
            if (!isObjectNull(idList) && idList.getValue() != null && idList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idList.getValue());
                customParamMap.put(KnConstants.IDLIST, idListCollection);
            }
            customParamMap.put(KnConstants.INCONTEXTID, inContextId);
            customParamMap.put(KnConstants.IDTYPE, idType);
            customParamMap.put(KnConstants.ACTION, ACTION_GET_MASTERLIST);
            xdmRequest.setCustomParamMap(customParamMap);
        }

        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg =KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            //processing for the response payload
            //1. check for status - failure / success - boolean
            //2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && intfType == KnConstants.INTERFACE_TYPE.CORP_SOAP) {
                knLogger.info(methodName, "Recieved XDM Server Success response");
                Object obj = respMsg.getPayLoad();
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
                        KnSubscriberInfoList contactInfoList = new KnSubscriberInfoList();
                        KnSubscriberInfo[] contactArr = new KnSubscriberInfo[xdmContactList.size()];
                        int i = 0;
                        for (KnXDMCorpContactDTO xdmContact : xdmContactList) {
                            KnSubscriberInfo contact = new KnSubscriberInfo();
                            contact.setMdn(xdmContact.getMdn());
                            contact.setDisplayName(xdmContact.getName());
                            contact.setSubscriberType(xdmContact.getContactType());
                            String serviceAuthStatus = xdmContact.getServiceAuthStatus();
                            contact.setVendorID(xdmContact.getTpAccount());
                            contact.setUserID(xdmContact.getTpUser());
                            if(xdmContact.getUserId() != null) contact.setSubsUserID(xdmContact.getUserId().toLowerCase());
                            if (xdmContact.getDispatchType() == KnConstants.DISPATCH_TYPE) {
                                contact.setDispatchType(String.valueOf(xdmContact.getDispatchType()));
                            }
                            contact.setAliasMdn(xdmContact.getAliasMdn());
                            contact.setLicenseType(String.valueOf(xdmContact.getLicenseType()));
                            if(xdmContact.getCameraTypeExtM()!=null) {
                                contact.setCameraType(String.valueOf(xdmContact.getCameraTypeExtM()));
                            }
                            Map<String, Object> customMap = xdmContact.getCustomMap();
                            KnAddlSubscrInfo addlSubscrInfo = new KnAddlSubscrInfo();
                            List<KnCustomData> customDataList = new ArrayList<>();
                            if (customMap != null) {
                                Set<Map.Entry<String, Object>> customEntrySet = customMap.entrySet();

                                Iterator<Map.Entry<String, Object>> custEntryItr = customEntrySet.iterator();
                                while (custEntryItr.hasNext()) {
                                    Map.Entry<String, Object> custEntry = custEntryItr.next();
                                    KnCustomData data = new KnCustomData();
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
                            if (null != xdmContact.getSubscriberFs2()) {
                                contact.setBroadcaster(String.valueOf(KnGeneralUtil.getFeatureBitValue(xdmContact.getSubscriberFs2(),
                                        KnConstants.FEATURE_SET.BROADCASTGROUPSERVICE.value()) ? KnConstants.ENABLED : KnConstants.DISABLED));
                            }
                       /* if (customApiCall == 1) {
                            contact.setParentId(xdmContact.getParentId());
                        }*/
                            contact.setMaxContactsLimitFlag("-1");
                            contactArr[i++] = contact;
                        }
                        contactInfoList.setSubscriberInfo(contactArr);
                        transactionInfo.setVersionId(xdmResp.getEtag());
                        resp.setSubsInfoList(contactInfoList);
                    }

                    List<KnExternalSubsDetailsDTO> extCntList = xdmResp.getExtSubsList();
                    if (extCntList != null) {
                        KnExtSubsList extSubsList = new KnExtSubsList();
                        KnExtSubs[] extSubs = new KnExtSubs[extCntList.size()];
                        int j = 0;
                        for (KnExternalSubsDetailsDTO extCnt : extCntList) {
                            KnExtSubs contact = new KnExtSubs();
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
                        knLogger.debug(methodName, " count MasterList", count);
                    }
                    if (customApiCall == 1) {
                        // set custom response parameters
                        Map<String, Object> customMap = xdmResp.getCustomParamMap();
                        if (customMap != null) {
                            KnIdDetailsList idDetailsList = new KnIdDetailsList();
                            KnIdDetailsListDTO idDetailsListDTO = null;
                            KnInContextIdInfo inContextIdInfo = new KnInContextIdInfo();
                            idDetailsListDTO = (KnIdDetailsListDTO) customMap.get(KnConstants.IDDETAILSLIST);
                            knLogger.debug(methodName, "idDetailsListDTO - ", idDetailsListDTO);
                            if (idDetailsListDTO != null) {
                                idDetailsList = util.prepareIdDetailsList(idDetailsListDTO, null);
                                knLogger.debug(methodName, "idDetailsList - ", idDetailsList);
                            }
                            String respIdType = (String) customMap.get(KnConstants.IDTYPE);
                            knLogger.debug(methodName, "respIdType - ", respIdType);
                            @SuppressWarnings("unchecked")
                            Collection<String> inContextIdList = (Collection<String>) customMap.get(KnConstants.INCONTEXTIDLIST);
                            knLogger.debug(methodName, "inContextIdList - ", inContextIdList);
                            KnStringArray inContextIdListArray = new KnStringArray();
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
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && intfType == KnConstants.INTERFACE_TYPE.CORP_REST) {
                resp = resPopulationUtil.masterListResponsePopulation(respMsg.getPayLoad(), util, filterType, customApiCall, transactionInfo);
            } else if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else {
                knLogger.error(methodName, "Unexpected Response  status while recieving response from XDM Server");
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
            knLogger.error(methodName, "Exception occurred - ", new KnException("", e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit ");
        }
        return resp;
    }


    public ICorpResponseDTO getSubscriberContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                                        String corpId, String subscriberMdn,
                                                                        KnConstants.HIERARCHY_TYPE hierarchyInterfaceType,
                                                                        KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {
        final String methodName = "getSubscriberContactList(KnTransactionInfo ," +
                "KnAuthInfo , String , String)";
        knLogger.entry(methodName);
        ICorpResponseDTO resp = new KnSubscriberContactInfoListResponse();
        KnXDMCorpSubscInfoRequestDTO xdmRequest = new KnXDMCorpSubscInfoRequestDTO();
        //xdmRequest.setAuthDTO(authInfo);
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBS_CONTACTLIST));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        //setting custom parameters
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
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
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
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    Collection<KnXDMCorpContactDTO> xdmContactList = xdmResp.getContactInfoList();
                    if (xdmContactList != null && !xdmContactList.isEmpty()) {
                        KnContactInfo[] contactArr = new KnContactInfo[xdmContactList.size()];
                        int i = 0;
                        for (KnXDMCorpContactDTO xdmContact : xdmContactList) {
                            KnContactInfo contact = new KnContactInfo();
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
                            contact.setMaxContactsLimitFlag("-1");
                            contact.setProtocolVersion(String.valueOf(xdmContact.getClientMajorVersion()));
                            contactArr[i++] = contact;
                        }
                        KnContactInfoList contactInfoList = new KnContactInfoList();
                        contactInfoList.setContactInfo(contactArr);
                        resp.setContactInfoList(contactInfoList);
                    }
                    Collection<KnXDMCorpSublistDTO> xdmSublistList = xdmResp.getSublistLists();
                    if (xdmSublistList != null && !xdmSublistList.isEmpty()) {
                        KnSublistInfo[] sublistArr = new KnSublistInfo[xdmSublistList.size()];
                        int j = 0;
                        for (KnXDMCorpSublistDTO xdmSublist : xdmSublistList) {
                            KnSublistInfo sublist = new KnSublistInfo();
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
                        KnSublistList sublistList = new KnSublistList();
                        sublistList.setSublist(sublistArr);
                        resp.setSublistList(sublistList);
                    }
                    resp.setTotalContacts(String.valueOf(xdmResp.getTotalContactsCount()));
                    resp.setMaxContactsLimitFlag("-1");
                    resp.setTotalGroups(String.valueOf(xdmResp.getTotalGroups()));
                    resp.setTotalUpms(String.valueOf(xdmResp.getTotalUpms()));
                    transactionInfo.setVersionId(xdmResp.getEtag());
                    util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
                } else {
                    knLogger.error(methodName, "Processing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
                }
            } else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
                resp = resPopulationUtil.getSubscriberContactListResponsePopulation(respMsg.getPayLoad(), util,transactionInfo);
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
            knLogger.error(methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ");
        }
        return resp;
    }

    public KnStatusInfo modifySubscriberContacts(KnTransactionInfo transactionInfo, KnAuthInfo
            authInfo, String corpId, String subscriberMdn, KnStringArray addedMdnList, KnStringArray
                                                         removedMdnList, KnStringArray addedSublistIds, KnStringArray removedSublistIds, KnInContextIdInfo inContextIdInfo,
                                                 KnConstants.HIERARCHY_TYPE hierarchyType)
            throws KnCorpDelegationException {

        final String methodName = "modifySubscriberContacts(KnTransactionInfo ," +
                "KnAuthInfo , String , String, KnStringArray, KnStringArray, KnStringArray, KnStringArray, KnInContextIdInfo)";
        knLogger.entry(methodName);

        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpContactListRequestDTO xdmRequest = new KnXDMCorpContactListRequestDTO();
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setOwnerMdn(subscriberMdn);
        xdmRequest.setEtag(Long.valueOf(transactionInfo.getVersionId()));
        Collection<String> collAddedMDNlist = new ArrayList<String>();
        if (!isObjectNull(addedMdnList)) {
            String[] addmdnList = addedMdnList.getValue();
            if (addmdnList != null && addmdnList.length > 0) {
                collAddedMDNlist.addAll(Arrays.asList(addmdnList));
            }
        }
        xdmRequest.setAddedMdnList(collAddedMDNlist);

        Collection<String> collRemovedMDNlist = new ArrayList<String>();
        if (!isObjectNull(removedMdnList)) {
            String[] remmdnList = removedMdnList.getValue();
            if (remmdnList != null && remmdnList.length > 0) {
                collRemovedMDNlist.addAll(Arrays.asList(remmdnList));
            }
        }
        xdmRequest.setRemovedMdnList(collRemovedMDNlist);

        Collection<Integer> collAddedSublistList = new ArrayList<Integer>();
        if (!isObjectNull(addedSublistIds)) {
            String[] addSublistLists = addedSublistIds.getValue();
            if (addSublistLists != null && addSublistLists.length > 0) {
                for (String str : addSublistLists) {
                    collAddedSublistList.add(Integer.valueOf(str));
                }
            }
        }
        xdmRequest.setAddedSublistIds(collAddedSublistList);

        Collection<Integer> collRemovedSublistLists = new ArrayList<Integer>();
        if (!isObjectNull(removedSublistIds)) {
            String[] remSublistLists = removedSublistIds.getValue();
            if (remSublistLists != null && remSublistLists.length > 0) {
                for (String str : remSublistLists) {
                    collRemovedSublistLists.add(Integer.valueOf(str));
                }
            }
        }
        xdmRequest.setRemovedSublistIds(collRemovedSublistLists);

        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFYSUBSC_CONTACTS));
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
                if (xdmStatus == 0) {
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


    public KnStatusInfo addExternalContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String
            corpId, KnExtSubsList contactList, KnConstants.HIERARCHY_TYPE hierarchy_type) throws KnCorpDelegationException {

        final String methodName = "addExternalContacts(KnTransactionInfo, KnAuthInfo, String, KnContactList)";
        knLogger.entry(methodName);

        KnStatusInfo resp = new KnStatusInfo();

        KnXDMCorpExtContactListRequestDTO xdmRequest = new KnXDMCorpExtContactListRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        Collection<KnXDMMdnInfoDTO> xdmContactList = new ArrayList<KnXDMMdnInfoDTO>();
        Collection<KnXDMMdnInfoDTO> xdmAliasMdnList = new ArrayList<KnXDMMdnInfoDTO>();
        Collection<KnXDMMdnInfoDTO> xdmUserIdList = new ArrayList<KnXDMMdnInfoDTO>();

        KnExtSubs[] contacts = contactList.getExtSubs();
        if (contacts != null && contacts.length > 0) {
            for (KnExtSubs contact : contacts) {
                KnXDMMdnInfoDTO contactInfo = new KnXDMMdnInfoDTO();
                if(contact.getMdn() != null){
                    contactInfo.setMdn(contact.getMdn());
                    contactInfo.setName(contact.getName());
                    contactInfo.setSubsType(Integer.parseInt(contact.getSubsType()));
                    xdmContactList.add(contactInfo);
                } else if(contact.getAliasMdn() != null){
                    contactInfo.setAliasMdn(contact.getAliasMdn());
                    contactInfo.setName(contact.getName());
                    contactInfo.setSubsType(Integer.parseInt(contact.getSubsType()));
                    xdmAliasMdnList.add(contactInfo);
                } else if(contact.getUserId() != null){
                    contactInfo.setUserId(contact.getUserId().toLowerCase());
                    contactInfo.setName(contact.getName());
                    contactInfo.setSubsType(Integer.parseInt(contact.getSubsType()));
                    xdmUserIdList.add(contactInfo);
                }
            }
        }
        xdmRequest.setExternalContactList(xdmContactList);
        xdmRequest.setExternalAliasMdnContactList(xdmAliasMdnList);
        xdmRequest.setExternalUserIdContactList(xdmUserIdList);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_ADD_CORPCONTACT));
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
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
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
            knLogger.error(methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        }
        knLogger.debug(methodName, "Exit point");
        return resp;
    }


    public ICorpResponseDTO getExternalContactDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                      KnStringArray mdnList, KnStringArray aliasMdnList, KnStringArray userIdList,
                                                      KnConstants.HIERARCHY_TYPE hierarchyInterfaceType,
                                                      KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {

        final String methodName = "getExternalContactDetails(KnTransactionInfo, KnAuthInfo, String, KnStringArray)";
        knLogger.entry(methodName);

        ICorpResponseDTO resp = new KnExtSubsListResponse();
        KnXDMCorpExtContactListRequestDTO xdmRequest = new KnXDMCorpExtContactListRequestDTO();
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_CORPCONTACTDETAILS));
        xdmRequest.setCorpId(corpId);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        Collection<KnXDMMdnInfoDTO> extContactList = new ArrayList<KnXDMMdnInfoDTO>();
        Collection<KnXDMMdnInfoDTO> extAliasMdnContactList = new ArrayList<KnXDMMdnInfoDTO>();
        Collection<KnXDMMdnInfoDTO> extUserIdContactList = new ArrayList<KnXDMMdnInfoDTO>();
        if(mdnList != null && mdnList.getValue() != null){
            for (String mdn : mdnList.getValue()) {
                KnXDMMdnInfoDTO mdnInfoDTO = new KnXDMMdnInfoDTO();
                mdnInfoDTO.setMdn(mdn);
                extContactList.add(mdnInfoDTO);
            }
        }
        if(aliasMdnList != null && aliasMdnList.getValue() != null){
            for (String aliasMdn : aliasMdnList.getValue()) {
                KnXDMMdnInfoDTO aliasMdnInfoDTO = new KnXDMMdnInfoDTO();
                aliasMdnInfoDTO.setAliasMdn(aliasMdn);
                extAliasMdnContactList.add(aliasMdnInfoDTO);
            }
        }
        if(userIdList != null && userIdList.getValue() != null){
            for (String userId : userIdList.getValue()) {
                KnXDMMdnInfoDTO userIdInfoDTO = new KnXDMMdnInfoDTO();
                if(userId != null) userIdInfoDTO.setUserId(userId.toLowerCase());
                extUserIdContactList.add(userIdInfoDTO);
            }
        }

        xdmRequest.setExternalContactList(extContactList);
        xdmRequest.setExternalAliasMdnContactList(extAliasMdnContactList);
        xdmRequest.setExternalUserIdContactList(extUserIdContactList);
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
        KnMessage respMsg;
        try {
            knLogger.debug(methodName, "Before call to messaging framework processRequest.");
            respMsg = KnGeneralUtil.constructRmqMessage(xdmRequest, true, xdmCORPQueueInfo,KnMessage.class);
            knLogger.debug(methodName, "After call to messaging framework processRequest. Response - ", respMsg);
            //processing for the response payload
            //1. check for status - failure / success - boolean
            //2. either process for success or failure based on status
            int status = respMsg.getRespStatus().value();
            if (status == KnMessageConstants.RESULT_STATUS.INPROGRESS.value()) {
                // response code INPROGRESS got from Request Response Framework
                knLogger.info(methodName, "Time out: Request Submitted Successfully: ", respMsg);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_REQUEST_TIMED_OUT,
                        "Request Timeout");
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intfType) {
                knLogger.info(methodName, "Received XDM Server Success response");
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
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);

                    Collection<KnXDMCorpContactDTO> xdmContactList = xdmResp.getContactInfoList();
                    KnExtSubsList extSubsList = new KnExtSubsList();
                    KnExtSubs[] contactArr = new KnExtSubs[xdmContactList.size()];
                    int i = 0;
                    for (KnXDMCorpContactDTO xdmContact : xdmContactList) {
                        KnExtSubs contact = new KnExtSubs();
                        contact.setMdn(xdmContact.getMdn());
                        contact.setName(xdmContact.getName());
                        contact.setAliasMdn(xdmContact.getAliasMdn());
                        if(xdmContact.getUserId() != null) contact.setUserId(xdmContact.getUserId().toLowerCase());
                        contact.setSubsType(String.valueOf(xdmContact.getSubsType()));
                        contactArr[i++] = contact;
                    }
                    extSubsList.setExtSubs(contactArr);
                    transactionInfo.setVersionId(xdmResp.getEtag());
                    resp.setExtSubsList(extSubsList);

                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
                }
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
                resp = resPopulationUtil.getExternalContactDetailsResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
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
            knLogger.error(methodName, "Exception occurred - ", new KnException("", e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            knLogger.debug(methodName, "Exit point - ");
        }
        return resp;
    }

    public KnStatusInfo modifyExternalContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                               String mdn, String aliasMdn, String userId, String newContactName,
                                               KnConstants.HIERARCHY_TYPE hierarchyInterfaceType) throws KnCorpDelegationException {
        final String methodName = "modifyExternalContacts(KnTransactionInfo , KnAuthInfo , String , String, String)";
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMContactRequestDTO xdmRequest = new KnXDMContactRequestDTO();
        if(mdn != null){
            xdmRequest.setMdn(mdn);
        } else if(aliasMdn != null){
            xdmRequest.setAliasMdn(aliasMdn);
        } else if(userId != null){
            xdmRequest.setUserId(userId.toLowerCase());
        }
        xdmRequest.setName(newContactName);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setEtag(transactionInfo.getVersionId());
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_MODIFY_CORPCONTACT));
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
                knLogger.debug(methodName, "Processing XDM Server response - ");
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    util.populateXdmResp(resp, xdmResp);
                    util.populateXDMFailureDetails(resp, xdmResp);
                    transactionInfo.setVersionId(xdmResp.getEtag());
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
        }
        knLogger.debug(methodName, "Exit point");
        return resp;
    }

    public KnStatusInfo removeExternalContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                               KnStringArray mdnList, KnStringArray aliasMdnList, KnStringArray userIdList,
                                               KnConstants.HIERARCHY_TYPE hierarchyInterfaceType,
                                               KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "removeExternalContacts(KnTransactionInfo , KnAuthInfo , String , String, String)";
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpExtContactListRequestDTO xdmRequest = new KnXDMCorpExtContactListRequestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setClientType(KnConstants.CLIENT_TYPE_SOAP);
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_REMOVE_CORPCONTACT));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        Collection<KnXDMMdnInfoDTO> extContactList = new ArrayList<KnXDMMdnInfoDTO>();
        Collection<KnXDMMdnInfoDTO> extAliasMdnContactList = new ArrayList<KnXDMMdnInfoDTO>();
        Collection<KnXDMMdnInfoDTO> extUserIdContactList = new ArrayList<KnXDMMdnInfoDTO>();
        if(mdnList != null && mdnList.getValue() != null){
            for (String mdn : mdnList.getValue()) {
                KnXDMMdnInfoDTO mdnInfoDTO = new KnXDMMdnInfoDTO();
                mdnInfoDTO.setMdn(mdn);
                extContactList.add(mdnInfoDTO);
            }
        }
        if(aliasMdnList != null && aliasMdnList.getValue() != null){
            for (String aliasMdn : aliasMdnList.getValue()) {
                KnXDMMdnInfoDTO aliasMdnInfoDTO = new KnXDMMdnInfoDTO();
                aliasMdnInfoDTO.setAliasMdn(aliasMdn);
                extAliasMdnContactList.add(aliasMdnInfoDTO);
            }
        }
        if(userIdList != null && userIdList.getValue() != null){
            for (String userId : userIdList.getValue()) {
                KnXDMMdnInfoDTO userIdInfoDTO = new KnXDMMdnInfoDTO();
                if(userId != null) userIdInfoDTO.setUserId(userId.toLowerCase());
                extUserIdContactList.add(userIdInfoDTO);
            }
        }
        xdmRequest.setExternalContactList(extContactList);
        xdmRequest.setExternalAliasMdnContactList(extAliasMdnContactList);
        xdmRequest.setExternalUserIdContactList(extUserIdContactList);
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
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
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    util.populateXdmResp(resp, xdmResp);
                    util.populateXDMFailureDetails(resp, xdmResp);
                    transactionInfo.setVersionId(xdmResp.getEtag());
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
        knLogger.debug(methodName, "Exit point");
        return resp;
    }

    /**
     * this methis will be called from WCSR  to get the truncated contact list
     */
    public ICorpResponseDTO getSubsContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String
            corpId, String subscriberMdn, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE intf) throws KnCorpDelegationException {
        return getSpecificContactList(transactionInfo, authInfo, corpId, subscriberMdn, KnConstants.CLIENT_TYPE_WCSR, hierarchyInterfaceType, intf, null);
    }

    /**
     * this methis will be called from CATUI  to get the truncated contact list
     */
    public ICorpResponseDTO getSubscSpecificContactList(KnTransactionInfo transactionInfo, KnAuthInfo
            authInfo, String corpId, String subscriberMdn, KnConstants.HIERARCHY_TYPE hierarchyInterfaceType, KnConstants.INTERFACE_TYPE intf, KnInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {
        return getSpecificContactList(transactionInfo, authInfo, corpId, subscriberMdn, KnConstants.CLIENT_TYPE_CAT_UI, hierarchyInterfaceType, intf, inContextIdInfo);
    }

    public ICorpResponseDTO getSpecificContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo,
                                                            String corpId, String subscriberMdn, int clientType,
                                                            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType,
                                                            KnConstants.INTERFACE_TYPE intf, KnInContextIdInfo inContextIdInfo) throws KnCorpDelegationException {

        final String methodName = "getSpecificContactList(KnTransactionInfo , KnAuthInfo , String)";
        knLogger.info(methodName, "Entry point clientType - ", clientType);

        ICorpResponseDTO resp = new KnContactInfoListResponse();
        KnXDMCorpSubscInfoRequestDTO xdmRequest = new KnXDMCorpSubscInfoRequestDTO();
        //xdmRequest.setAuthDTO(authInfo);
        xdmRequest.setClientType(clientType);
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBS_CONTACTLIST));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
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
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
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
            } else if (status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_SOAP == intf) {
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
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
                    util.populateXdmResp((KnStatusInfo) resp, xdmResp);
                    Collection<KnXDMCorpContactDTO> xdmContactList = xdmResp.getContactInfoList();
                    if (xdmContactList != null && !xdmContactList.isEmpty()) {
                        KnContactInfo[] contactArr = new KnContactInfo[xdmContactList.size()];
                        int i = 0;
                        for (KnXDMCorpContactDTO xdmContact : xdmContactList) {
                            KnContactInfo contact = new KnContactInfo();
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
                        KnContactInfoList contactInfoList = new KnContactInfoList();
                        contactInfoList.setContactInfo(contactArr);
                        resp.setContactInfoList(contactInfoList);
                    }
                    transactionInfo.setVersionId(xdmResp.getEtag());
                    util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
                }
            } else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intf){
                resp = resPopulationUtil.getSpecificContactListResponsePopulation(respMsg.getPayLoad(), util, transactionInfo);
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

    /**
     * This method is to prepare the communication dto and send request to XDM and populate back the beans from
     * communication dto received from XDM
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param subscriberMdn
     * @param inContextIdInfo
     * @return
     * @throws KnCorpDelegationException
     */
    public ICorpResponseDTO getSubsrReverseContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                            String subscriberMdn, KnInContextIdInfo inContextIdInfo,
                                                            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType,
                                                            KnConstants.INTERFACE_TYPE intfType) throws KnCorpDelegationException {
        final String methodName = "getSubsrReverseContacts()";
        knLogger.info(methodName, "Entry point subscriberMdn - ", KnGDPRTemplate.mdn(subscriberMdn));

        ICorpResponseDTO resp = new KnReverseContactResponse();
        KnXDMCorpSubscInfoRequestDTO xdmRequest = new KnXDMCorpSubscInfoRequestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_GET_SUBSCR_REVERSE_CONTACTS));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        //setting custom parameters in the Map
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
        xdmRequest.setHierarchyType(hierarchyInterfaceType);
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
                knLogger.info(methodName, "Recieved XDM Server SUccess response");
                Object obj = respMsg.getPayLoad();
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
                        List<KnMDNInfo> mdnInfos = new ArrayList<>(xdmReversContacts.size());
                        for (KnXDMMdnInfoDTO xdmContact : xdmReversContacts) {
                            KnMDNInfo mdnInfo = new KnMDNInfo();
                            mdnInfo.setMdn(xdmContact.getMdn());
                            mdnInfo.setDisplayName(xdmContact.getName());
                            mdnInfos.add(mdnInfo);
                        }
                        KnMDNInfoList mdnInfoList = new KnMDNInfoList();
                        mdnInfoList.setMdnInfo(mdnInfos);
                        resp.setMdnInfoList(mdnInfoList);
                    }
                    util.populateXDMFailureDetails((KnStatusInfo)resp, xdmResp);
                } else {
                    knLogger.error(methodName, "Propcessing Failure response from XDM Server");
                    util.populateFailureDetails((KnStatusInfo)resp, xdmResp);
                }
            } else if(status == KnMessageConstants.RESULT_STATUS.SUCCESS.value() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType){
                resp = resPopulationUtil.getSubsrReverseContactsResponsePopulation(respMsg.getPayLoad(), util);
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
            knLogger.debug(methodName, "Exit point - ", resp);
        }
        return resp;
    }

    /**
     * This method is to prepare the communication dto and send request to XDM and populate back the beans from
     * communication dto received from XDM
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param subscriberMdn
     * @param inContextIdInfo
     * @return
     * @throws KnCorpDelegationException
     */

    public KnStatusInfo removeSubscribersContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String
            corpId, String subscriberMdn, KnInContextIdInfo inContextIdInfo,
                                                  KnConstants.HIERARCHY_TYPE hierarchy_type) throws KnCorpDelegationException {

        final String methodName = "removeSubscribersContacts(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.entry(methodName);
        KnStatusInfo resp = new KnStatusInfo();
        KnXDMCorpSubscInfoRequestDTO xdmRequest = new KnXDMCorpSubscInfoRequestDTO();
        xdmRequest.setCorpId(corpId);
        xdmRequest.setSubscriberMdn(subscriberMdn);
        xdmRequest.setETag(transactionInfo.getVersionId());
        xdmRequest.setOperationType(String.valueOf(KnConstants.OPERATION_ID_REMOVE_SUBSCONTACTS));
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        //setting custom parameters in the Map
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
                //resp.set
                int xdmStatus = xdmResp.getResponseStatus();
                if (xdmStatus == 0) {
                    //Success - populateXdmResp xdm success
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
            knLogger.error(methodName, "Exception occurred - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        }
        knLogger.debug(methodName, "Exit point");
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
