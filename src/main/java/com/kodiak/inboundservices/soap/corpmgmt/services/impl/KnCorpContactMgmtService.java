/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpContactMgmtService.java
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

import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpContactMgmtXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpContactMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpService;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnConstants.HIERARCHY_TYPE;
import com.kodiak.common.resources.KnConstants.SOFTWARE_PKG;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnResouceInfo;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

public class KnCorpContactMgmtService extends KnCorpBaseService implements ICorpContactMgmtService, ICorpService {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpContactMgmtService.class);

    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnNormalizeImpl normalizer;
    private KnCorpContactMgmtXDMDelegator contactMgmtDelegator;
    private KnAuditWriter audit;
    KnAuthZPopulateReqUtil authZPopulateReqUtil;
    KnCorpValidateRequestAuthHeader validateRequestAuthHeader;
    KnAuthZClientUtil authZClientUtil;
    KnEffectiveContactLimitResolver contactLimitResolver;

    public KnCorpContactMgmtService(String validationConfigFile, String errorMapperConfigFile, String subErrorMapperConfigFile, String custErrorConfigFile, String businessErrorConfigFile) {
        validator = KnCorpValidator.getInstance(validationConfigFile);
        errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        subErrorMapper = KnCorpServiceSubError.getInstance(subErrorMapperConfigFile, businessErrorConfigFile);
        contactMgmtDelegator = new KnCorpContactMgmtXDMDelegator(errorMapper);
        authZPopulateReqUtil = new KnAuthZPopulateReqUtil();
        validateRequestAuthHeader = new KnCorpValidateRequestAuthHeader();
        authZClientUtil = com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnAuthZClientUtil.class);
        contactLimitResolver = new KnEffectiveContactLimitResolver();
        try {
            //audit =  KnAuditHelper.getAuditLogger("4041");
            audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
            knLogger.info("KnCorpContactMgmtService()", "Audit initialized - ", audit);
            normalizer = KnNormalizeImpl.getInstance();
            knLogger.info("KnCorpContactMgmtService()", "Initializing Audit");
        } catch (KnNormException e) {
            knLogger.fatal("KnCorpContactMgmtService()", "Normalisation Failure - ", e);
        } catch (Exception e) {
            knLogger.fatal("KnCorpContactMgmtService()", "Unexpected Exception while initializing Service - ",
                    new KnException("", e.getMessage(), e));
        }
    }


    //Need to check if resource tyoe would be Subscriber contact list or corporate profile for authZ check

    /**
     * This method is used to fetch the master list for the corporation based on the corpId passed.
     *
     * @param txnInfo   -transaction info holding the application and transaction ID
     * @param authInfo  -Holding the auth info i.e client type and protocol version
     * @param corpId    -Corporate id for which the master List has to be fetched
     * @param nextToken -This can be considered as the page for the list(currently not implemented)
     * @param fetchSize - This refers to no.of rows to fetched at a time(currently not implemented)
     * @return KnContactListResponse -Complete List of MDN's for the corporate
     */
    @Override
    public ICorpResponseDTO getMasterList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                          String corpId, String filterType, String nextToken, String fetchSize, String sortType,
                                          KnStringArray idList, String inContextId, String idType, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getMasterList(KnTransactionInfo, KnAuthInfo, String, String, String, KnStringArray, " +
                "String, String, KnCorpServiceConstants.INTERFACE_TYPE)";
        knLogger.info(methodName, "Entry point", txnInfo);
        //Creating Instance of KnCorpReqAuditDTO class
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setInContextId(inContextId);
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.getMasterList.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        knLogger.debug(methodName, "Request Received from  - ", intfType, " Interface");
        ICorpResponseDTO contactList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            contactList = new KnJsonSubscriberInfoListResponse();
        } else {
            contactList = new KnSubscriberInfoListResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType =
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
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);

            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "fetch Size passed is  - ", fetchSize);

            if (filterType == null) {
                filterType = DEFAULT_FILTER_TYPE_ALL;
            }
            inputMap.put(FILTER_TYPE, filterType);
            // If filter type is zero/ALL No need to validate nextToken, fetchSize, sortType
            if (!DEFAULT_FILTER_TYPE_ALL.equals(filterType)) {
                if (isObjectNull(nextToken)) {
                    nextToken = DEFAULT_NEXT_TOKEN;
                }
                inputMap.put(NEXT_TOKEN, nextToken);
                if (isObjectNull(fetchSize)) {
                    fetchSize = DEFAULT_FETCH_SIZE;
                }
                inputMap.put(FETCH_SIZE1000, fetchSize);
                if (isObjectNull(sortType)) {
                    sortType = DEFAULT_SORT_TYPE;
                }
                inputMap.put(SORT_TYPE, sortType);
            } else {
                // Ignore all the passed value If filter type is ALL
                nextToken = null;
                fetchSize = null;
                sortType = null;
            }
            //setting the custom parameters for validation.
            //If idType is passed in the request, then only validation the other custom parameters
            // Based on this (customApiCall) int value, Delegator will decide which API to call (custom or product)
            // 0 - Product API call, 1 - Custom API call
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(HIERARCHY_TYPE.HIERARCHY))
                customApiCall = 1;
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (!isObjectNull(idType)) {
                idType = idType.trim();
                inputMap.put(ID_TYPE, idType);

                if (!isObjectNull(inContextId)) {
                    inContextId = inContextId.trim();
                    setExternalInContextIdIntoMapForValidation(inContextId, inputMap, idType);
                    //setInContextIdIntoMapForValidation(inContextId, inputMap, idType);
                }

                if (!isObjectNull(idList) && !isObjectNull(idList.getValue()) && (idList.getValue().length > 0)) {
                    String[] idStrList = idList.getValue();
                    //setIdListIntoMapForValidation(ID_LIST_LIST, idStrList, inputMap, idType);
                    setExternalIdListIntoMapForValidation(EXT_ID_LIST, idStrList, inputMap, idType);
                    checkIncontextIdPresentInIdList(idStrList, inContextId, MISSING_INCONTEXT_IN_IDLIST, failureList, subErrorMapper);
                    //customApiCall = 1;
                }
            }

            try {
                knLogger.debug(methodName, "Before validating data. inputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
                validator.validate(inputMap);
                if (failureList == null || failureList.isEmpty()) {
                    knLogger.debug(methodName, "After validating data.Data provided is valid");
                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error(methodName, "Authentication failed for getMasterList - CorpId: ", corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) contactList, errorMapper);
                        return contactList;
                    }
                    String userId = authValidationResponse.getUserId();
                    knLogger.debug(methodName, " user id fetched from header for authZ - ", userId);
                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                            userId, corpId, KnAuthServiceConstants.Entity_Type.AGENCY_SPAN_OF_CONTROL.value(), null,
                            KnAuthServiceConstants.Operation_Type.READ.value(), null);
//                    if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
//                        knLogger.error(methodName, "User is not authorized to getMasterList - CorpId: ", corpId);
//                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) contactList, errorMapper);
//                        return contactList;
//                    }
//                    knLogger.debug(methodName, " User is authorized to getMasterList with user id -> ", userId);
                    knLogger.debug(methodName, "Calling the delegator to getMasterList.");

                    Integer filterTypeI = Integer.valueOf(filterType);
                    Integer nextTokenI = null;
                    Integer fetchSizeI = null;
                    Integer sortTypeI = null;
                    if (filterTypeI != 0) {
                        nextTokenI = Integer.valueOf(nextToken);
                        fetchSizeI = Integer.valueOf(fetchSize);
                        sortTypeI = Integer.valueOf(sortType);
                    }
                    contactList = contactMgmtDelegator.getMasterList(txnInfo, authInfo, corpId, filterTypeI, nextTokenI, fetchSizeI, sortTypeI,
                            idList, inContextId, idType, customApiCall, hierarchyInterfaceType, intfType);
                    knLogger.debug(methodName, "After call to the delegator to getMasterList.",
                            " Result Ontained i.e contactList - ", contactList);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) contactList);
                    setFailureListInStatus((KnStatusInfo) contactList, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getMasterList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) contactList, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", contactList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getMasterList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) contactList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while retrieving master list - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) contactList, errorMapper);

        } finally {
            if (((KnStatusInfo) contactList).getCode().equals(SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.SUCCESS,
                        "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.FAILURE,
                        "", ((KnStatusInfo) contactList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit");
        }
        return contactList;
    }


    /**
     * This method will fetch the contact List for the subscriber in a particular corporation
     *
     * @param txnInfo       -transaction info holding the application and transaction ID
     * @param authInfo      -Holding the auth info i.e client type and protocol version
     * @param corpId        -Corporate id for which the master List has to be fetched
     * @param subscriberMdn -Mdn for which the contact List has to be fetched
     * @return KnContactListResponse -Complete Contact List of teh Subscriber
     */
    public ICorpResponseDTO getSubscriberContactList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                     String corpId, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo) {
        final String methodName = "getSubscriberContactList(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubscriberContactList";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.getSubscriberContactList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO subscriberContactList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            subscriberContactList = new KnJsonSubscriberContactInfoListResponse();
        } else {
            subscriberContactList = new KnSubscriberContactInfoListResponse();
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

            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, txnInfo.getVersionId());
            }
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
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

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug(methodName, "After Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn is - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getSubscriberContactList - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) subscriberContactList, errorMapper);
                    return subscriberContactList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName, " user id fetched from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.SUBSCRIBER_CONTACT_LIST.value(), subscriberMdn,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getSubscriberContactList - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) subscriberContactList, errorMapper);
                    return subscriberContactList;
                }
                knLogger.debug(methodName, " User is authorized to getSubscriberContactList with user id -> ", userId);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator to getSubscriberContactList.");
                subscriberContactList = contactMgmtDelegator.getSubscriberContactList(txnInfo, authInfo, corpId, subscriberMdn,
                        hierarchyInterfaceType, intfType, inContextIdInfo);
                knLogger.debug(methodName, "After call to the delegator to getSubscriberContactList.",
                        " Result Ontained i.e getSubscriberContactList - ", subscriberContactList);
                setServiceError(subErrorMapper, (KnStatusInfo) subscriberContactList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscriberContactList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) subscriberContactList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ",
                        subscriberContactList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubsContactList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) subscriberContactList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured in getSubsContact - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) subscriberContactList, errorMapper);

        } finally {
            if (((KnStatusInfo) subscriberContactList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);

            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) subscriberContactList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return subscriberContactList;
    }

    /**
     * This method is used to modify the Subscribers contact List.
     *
     * @param txnInfo           -transaction info holding the application and transaction ID
     * @param authInfo          -Holding the auth info i.e client type and protocol version
     * @param corpId            -Corporate id for which the master List has to be fetched
     * @param subscriberMdn     -Mdn for which the contact List has to be modified
     * @param addedMdnList      -Mdn List to be added to the Subscriber
     * @param removedMdnList    -Mdn List to be removed from the Subscriber
     * @param addedSublistIds   -SubList to be added to the Subscribers contact List
     * @param removedSublistIds -SubList to be deleted from the Subscribers contact List
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public KnStatusInfo modifySubscriberContacts(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                 String corpId, String subscriberMdn, KnStringArray addedMdnList, KnStringArray removedMdnList,
                                                 KnStringArray addedSublistIds, KnStringArray removedSublistIds,
                                                 KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "modifySubscriberContacts(KnTransactionInfo, KnAuthInfo, String, String," +
                " KnStringArray, KnStringArray, KnStringArray, KnStringArray, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "modifySubscriberContacts";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.modifySubscriberContacts.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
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
            inputMap.put(VERSION_ID, txnInfo.getVersionId());

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "addedMdnList being passed in request - ", addedMdnList == null ? addedMdnList : KnGDPRTemplate.mdnArray(addedMdnList.getValue()));
            knLogger.debug(methodName, "removedMdnList being passed in request - ", removedMdnList == null ? removedMdnList : KnGDPRTemplate.mdnArray(removedMdnList.getValue()));
            knLogger.debug(methodName, "addedSublistIds being passed in request - ", addedSublistIds);
            knLogger.debug(methodName, "removedSublistIds being passed in request - ", removedSublistIds);
            //Mandatory check for any one list
            if (((isObjectNull(addedMdnList)
                    || (isObjectNull(addedMdnList.getValue()) || addedMdnList.getValue().length <= 0))
                    &&
                    (isObjectNull(removedMdnList)
                            || (isObjectNull(removedMdnList.getValue()) || removedMdnList.getValue().length <= 0))
                    &&
                    (isObjectNull(addedSublistIds)
                            || (isObjectNull(addedSublistIds.getValue()) || addedSublistIds.getValue().length <= 0))
                    &&
                    (isObjectNull(removedSublistIds)
                            || (isObjectNull(removedSublistIds.getValue()) || removedSublistIds.getValue().length <= 0))
            )) {
                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(ADDED_MDN_LIST);
                inputParameters.add(REMOVED_MDN_LIST);
                inputParameters.add(ADDED_SUBLIST_IDS);
                inputParameters.add(REMOVED_SUBLIST_IDS);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            knLogger.debug(methodName, "After the List data check");

            //Duplicate of Sublist id passed to be added
            knLogger.debug(methodName, "Duplicate check for the addedSublistIds - ", addedSublistIds);
            checkDuplicate(addedSublistIds, DUPLICATE_ADDED_SUBLIST_IDS, failureList, subErrorMapper);
            //Duplicate of Sublist id passed to be removed
            knLogger.debug(methodName, "Duplicate check for the removedSublistIds - ", removedSublistIds);
            checkDuplicate(removedSublistIds, DUPLICATE_REMOVED_SUBLIST_IDS, failureList, subErrorMapper);

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug(methodName, "After Normalise the subscriber mdn - ",  KnGDPRTemplate.mdn(subscriberMdn));
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

            knLogger.debug(methodName, "Form the String arrays.");
            String[] addedMdnsStrArr = null;
            if (!isObjectNull(addedMdnList)) {
                addedMdnsStrArr = addedMdnList.getValue();
            }
            String[] removedMdnsStrArr = null;
            if (!isObjectNull(removedMdnList)) {
                removedMdnsStrArr = removedMdnList.getValue();
            }
            String[] addedSubListStrArr = null;
            if (!isObjectNull(addedSublistIds)) {
                addedSubListStrArr = addedSublistIds.getValue();
            }
            String[] removedSubListStrArr = null;
            if (!isObjectNull(removedSublistIds)) {
                removedSubListStrArr = removedSublistIds.getValue();
            }
            knLogger.debug(methodName, "After the form the String arrays.");

            Collection<String[]> strSublistList = new ArrayList<String[]>();
            if (!isObjectNull(addedSubListStrArr) && !isObjectNull(removedSubListStrArr)) {
                strSublistList.add(addedSubListStrArr);
                strSublistList.add(removedSubListStrArr);
                knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between any SublistId List passed.");
                checkDupilcateBetweenList(DUPLICATE_ACCROSS_SUBLIST, failureList, subErrorMapper, strSublistList);
                knLogger.debug(methodName, "After checkDupilcateBetweenList.");
            }

            knLogger.debug(methodName, "The modification of the subscribers contact list contains the new contact details - "
                    ,addedMdnList == null ? addedMdnList : KnGDPRTemplate.mdnArray(addedMdnList.getValue()) );
            normalisedMdnListForValidation(ADDED_MEMBERS, addedMdnsStrArr, inputMap, normalizer);
            knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
            knLogger.debug(methodName, "The modification of the subscribers contact list contains the removal contact details - "
                    + removedMdnList);
            normalisedMdnListForValidation(REMOVED_MEMBERS, removedMdnsStrArr, inputMap, normalizer);
            knLogger.debug(methodName, "After Normalization. InputMap - ",  KnGDPRTemplate.encodeInputMap(inputMap));

            //Check for duplicates values passed in the request.
            knLogger.debug(methodName, "Duplicate check for the addedMdnList - ", KnGDPRTemplate.mdnArray(addedMdnsStrArr));
            //Duplicate of mdn passed to be added
            checkDuplicate(addedMdnsStrArr, DUPLICATE_ADDED_MDN_LIST, failureList, subErrorMapper);
            //Duplicate of mdn passed to be removed
            knLogger.debug(methodName, "Duplicate check for the removedMdnList - ", KnGDPRTemplate.mdnArray(removedMdnsStrArr));
            checkDuplicate(removedMdnsStrArr, DULPICATE_REMOVED_MDN_LIST, failureList, subErrorMapper);

            Collection<String[]> strMdnList = new ArrayList<String[]>();
            if (!isObjectNull(addedMdnsStrArr)) {
                strMdnList.add(addedMdnsStrArr);
            }
            if (!isObjectNull(removedMdnsStrArr)) {
                strMdnList.add(removedMdnsStrArr);
            }
            if (!isObjectNull(strMdnList)) {
                knLogger.debug(methodName, "Before checkStrExistsInList for checking Subscriber is present in any Mdn List passed.");
                checkStrExistsInList(SUBSCRIBER_EXISTS_IN_LIST, failureList, subErrorMapper, subscriberMdn, strMdnList);
                knLogger.debug(methodName, "After checkStrExistsInList.");

                knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between any Mdn List passed.");
                checkDupilcateBetweenList(DUPLICATES_ACCROSS_MDNS, failureList, subErrorMapper, strMdnList);
                knLogger.debug(methodName, "After checkDupilcateBetweenList.");
            }
            //Form data for Validate the sublist ids passed.
            knLogger.debug(methodName, "The modification of the subscribers contact list contains the new  sublists Ids - "
                    + addedSublistIds);
            getIdsForValidation(ADDED_SUBLISTS, addedSubListStrArr, inputMap);
            knLogger.debug(methodName, "The modification of the subscribers contact list contains the removal sublists Ids - "
                    + removedSublistIds);
            getIdsForValidation(REMOVED_SUBLISTS, removedSubListStrArr, inputMap);
            knLogger.debug(methodName, "Data to be validated is - ", KnGDPRTemplate.encodeInputMap(inputMap));

            // Resolve subscriber-specific limit (large-agency dispatchers can go up to 2000).
            int effectiveMaxContacts = contactLimitResolver.resolveEffectiveMax(subscriberMdn, corpId);
            inputMap.put(EFFECTIVE_MAX_CONTACTS, String.valueOf(effectiveMaxContacts));

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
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

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.info(methodName, "After validating data.Data provided is valid");
                if (failureList == null || failureList.isEmpty()) {
                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error(methodName, "Authentication failed for modifySubsContactList - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                        return statusInfo;
                    }
                    String userId = authValidationResponse.getUserId();
                    knLogger.debug(methodName, " user id fetched from header for authZ - ", userId);
                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                            userId, corpId, KnAuthServiceConstants.Entity_Type.SUBSCRIBER_CONTACT_LIST.value(), subscriberMdn,
                            KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                    if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                        knLogger.error(methodName, "User is not authorized to modifySubsContactList - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                        return statusInfo;
                    }
                    knLogger.debug(methodName, " User is authorized to modifySubsContactList with user id -> ", userId);
                    knLogger.debug(methodName, "Before call to the delegator to modifySubscriberContacts.");
                    statusInfo = contactMgmtDelegator.modifySubscriberContacts(txnInfo, authInfo, corpId, subscriberMdn,
                            addedMdnList, removedMdnList, addedSublistIds, removedSublistIds, inContextIdInfo, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifySubscriberContacts.",
                            " Result Ontained i.e statusInfo - ", statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifySubscriberContacts :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifySubscriberContacts :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifySubscriberContacts - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);

        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE,"", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }


    /**
     * This method will add External contact for the corporation.
     *
     * @param txnInfo     -transaction info holding the application and transaction ID
     * @param authInfo    -Holding the auth info i.e client type and protocol version
     * @param corpId      -Corporate id for which the external contact is to be added
     * @param contactList -List of external contacts to be added to the corporate
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public KnStatusInfo addExternalContacts(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                            String corpId, KnExtSubsList contactList, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "addExternalContacts(KnTransactionInfo, KnAuthInfo, String, KnExtSubsList)";
        knLogger.info(methodName, "Entry point");
        final String operation = "addExternalContacts";
        // Creating instance of req dto
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.addExternalContacts.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = null;
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            hierarchyInterfaceType =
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
            inputMap.put(VERSION_ID, txnInfo.getVersionId());

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "The ContactList Ids to be added - ", contactList);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "The members to which are to be added as external contacts - ", contactList);
            normalisedMdnListInContactListForValidation(MDN_LIST, contactList, inputMap, normalizer);
            if (isObjectNull(contactList) ||
                    (isObjectNull(contactList.getExtSubs()) || contactList.getExtSubs().length <= 0)
                    ||
                    isObjectNull(inputMap.get(MDN_LIST)) || ((List<Map<String, String>>) inputMap.get(MDN_LIST)).size() <= 0) {
                KnFailure failure = formSubErrorForIds(EMPTY_CONTACT_LIST, subErrorMapper, null);
                failureList.add(failure);
            }
            //Check for duplicates values passed in the request.
            knLogger.debug(methodName, "Duplicate check for the contactList - ", contactList);
            //Duplicate of mdn passed to be added
            String[] contactMdns = convertContactListToStringToArray(contactList, MDN);
            checkDuplicate(contactMdns, DUPLICATE_MDN_MEMBERS, failureList, subErrorMapper);
            String[] aliasMdns = convertContactListToStringToArray(contactList, ALIAS_MDN);
            checkDuplicate(aliasMdns, DUPLICATE_ALIAS_MDN_MEMBERS, failureList, subErrorMapper);
            String[] userIds = convertContactListToStringToArray(contactList, USER_ID);
            checkDuplicate(userIds, DUPLICATE_USER_ID_MEMBERS, failureList, subErrorMapper);
            if (!isObjectNull(contactList) && (!isObjectNull(contactList.getExtSubs())
                    && contactList.getExtSubs().length > 0)) {
                for (KnExtSubs contact : contactList.getExtSubs()) {
                    if (!isObjectNull(contact)) {
                        if (contact.getMdn() == null && contact.getAliasMdn() == null && contact.getUserId() == null) {
                            knLogger.debug(methodName, "Atleast one input is required");
                            Collection<String> inputParameters = new ArrayList<String>();
                            inputParameters.add(INPUT_MISSING);
                            KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_INPUT, subErrorMapper, inputParameters);
                            failureList.add(failure);
                        }
                    }
                }
            } else if (isObjectNull(contactList)) {
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(INPUT_MISSING);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            knLogger.info(methodName, "InputMap formed - ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    knLogger.debug(methodName, "Before call to the delegator to add External Contacts.");
                    statusInfo = contactMgmtDelegator.addExternalContacts(txnInfo, authInfo, corpId, contactList, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegatorto add External Contacts.",
                            " Result Obtained i.e statusInfo - " + statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in addExternalContacts :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in addExternalContacts :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while addExternalContacts - ",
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
     * This method is used to fetch the external contact details for the corporate.
     *
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id
     * @param mdnList  -The List of external mdns for which details have to be fetched
     * @return KnContactList -List of contacts details
     */
    public ICorpResponseDTO getExternalContactDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                      String corpId, KnStringArray mdnList, KnStringArray aliasMdnList, KnStringArray userIdList,
                                                      KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "getExternalContactDetails(KnTransactionInfo, KnAuthInfo, String, KnStringArray)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getExternalContactDetails";
        //creating instance
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.getExternalContactDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO extSubsrListResp;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            extSubsrListResp = new KnJsonExtSubsListResponse();
        } else {
            extSubsrListResp = new KnExtSubsListResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "The following external contacts details have to be fetched - " + mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()));
            if (!isObjectNull(mdnList)) {
                String[] mdnStrList = mdnList.getValue();
                knLogger.debug(methodName, "The mdnStrList is as follows - ", KnGDPRTemplate.mdnArray(mdnStrList));
                normalisedMdnListForValidation(MDN_LIST, mdnStrList, inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ",KnGDPRTemplate.encodeInputMap(inputMap));
            }
            if (!isObjectNull(aliasMdnList)) {
                String[] aliasMdnStrList = aliasMdnList.getValue();
                knLogger.debug(methodName, "The aliasMdnStrList is as follows - ", KnGDPRTemplate.mdnArray(aliasMdnStrList));
                normalisedMdnListForValidation(ALIAS_MDN_LIST, aliasMdnStrList, inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
            }
            if (!isObjectNull(userIdList)) {
                String[] userIdStrList = userIdList.getValue();
                knLogger.debug(methodName, "The userIdList is as follows - ", userIdList);
                if (userIdStrList != null) {
                    List<Map<String, String>> userIdLists = new ArrayList<Map<String, String>>();
                    for (String userId : userIdStrList) {
                        Map<String, String> mdnMap = new HashMap<String, String>();
                        mdnMap.put(USER_ID, userId);
                        userIdLists.add(mdnMap);
                    }
                    inputMap.put(USER_ID_LIST, userIdLists);
                }
            }
            //checkfor the mandatory value for api i.e list values should not be null
            if ((isObjectNull(mdnList) || (isObjectNull(mdnList.getValue()) || mdnList.getValue().length <= 0))
                    && (isObjectNull(aliasMdnList) || (isObjectNull(aliasMdnList.getValue()) || aliasMdnList.getValue().length <= 0))
                    && (isObjectNull(userIdList) || (isObjectNull(userIdList.getValue()) || userIdList.getValue().length <= 0))) {
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, null);
                failureList.add(failure);
            }
            //Check for duplicates values passed in the request.
			knLogger.debug(methodName, "Duplicate check for the mdnList, aliasMdnList, userIdList - ",
					mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()),
					aliasMdnList == null ? aliasMdnList : KnGDPRTemplate.mdnArray(aliasMdnList.getValue()),
					userIdList == null ? userIdList : KnGDPRTemplate.userIdArray(userIdList.getValue()));
            //Duplicate of mdn passed to be added
            checkDuplicate(mdnList, DUPLICATE_MDN_LIST_IDS, failureList, subErrorMapper);
            checkDuplicate(aliasMdnList, DUPLICATE_ALIAS_MDN_LIST_IDS, failureList, subErrorMapper);
            checkDuplicate(userIdList, DUPLICATE_USER_ID_LIST_IDS, failureList, subErrorMapper);
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error(methodName, "Authentication failed for getExternalContactDetails - CorpId: ", corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) extSubsrListResp, errorMapper);
                        return extSubsrListResp;
                    }
                    String userId = authValidationResponse.getUserId();
                    knLogger.debug(methodName, " user id fetched from header for authZ - ", userId);
                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                            userId, corpId, KnAuthServiceConstants.Entity_Type.EXTERNAL_USERS.value(), null,
                            KnAuthServiceConstants.Operation_Type.READ.value(), null);
                    if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                        knLogger.error(methodName, "User is not authorized to getExternalContactDetails - CorpId: ", corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) extSubsrListResp, errorMapper);
                        return extSubsrListResp;
                    }
                    knLogger.debug(methodName, " User is authorized to getExternalContactDetails with user id -> ", userId);
                    knLogger.debug(methodName, "Before call to the delegator to get External Contacts Details.");
                    extSubsrListResp = contactMgmtDelegator.getExternalContactDetails(txnInfo, authInfo, corpId, mdnList,
                            aliasMdnList, userIdList, hierarchyInterfaceType, intfType);
                    knLogger.debug(methodName, "After call to the delegatorto get External Contacts Details.",
                            " Result Obtained i.e statusInfo - ", extSubsrListResp);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) extSubsrListResp);
                    setFailureListInStatus((KnStatusInfo) extSubsrListResp, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getExternalContactDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) extSubsrListResp, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", extSubsrListResp);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getExternalContactDetails :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) extSubsrListResp, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getExternalContactDetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) extSubsrListResp, errorMapper);

        } finally {
            if (((KnStatusInfo) extSubsrListResp).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) extSubsrListResp).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return extSubsrListResp;
    }


    /**
     * This method to used modify the external contacts for the corporate.
     *
     * @param txnInfo        -transaction info holding the application and transaction ID
     * @param authInfo       -Holding the auth info i.e client type and protocol version
     * @param corpId         -Corporate id
     * @param mdn            -Mdn for which the contact name is to modified
     * @param newContactName -New name for the external Corporate member.
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public KnStatusInfo modifyExternalContacts(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                               String mdn, String aliasMdn, String userId, String newContactName,
                                               KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "modifyExternalContacts(KnTransactionInfo, KnAuthInfo, String, String, String, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "modifyExternalContacts";
        // Creating instance of req dto and setting mdn,aliasMdn,userId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(mdn);
        reqDTO.setAliasMDN(aliasMdn);
        reqDTO.setUserID(userId);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.modifyExternalContacts.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");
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
            inputMap.put(VERSION_ID, txnInfo.getVersionId());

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
            knLogger.debug(methodName, "mdn passed is  - ", KnGDPRTemplate.mdn(mdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(mdn)) {
                mdn = normalizer.normalizeMdn(mdn);
            }
            if (!isObjectNull(normalizer) && !isNullOrEmpty(aliasMdn)) {
                aliasMdn = normalizer.normalizeMdn(aliasMdn);
            }
            if (!isObjectNull(mdn)) inputMap.put(MDN, mdn);
            if (!isObjectNull(aliasMdn)) inputMap.put(ALIAS_MDN, aliasMdn);
            if (!isObjectNull(userId)) inputMap.put(USER_ID, userId);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (mdn == null && aliasMdn == null && userId == null) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(INPUT_MISSING);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_INPUT_MODIFY_EXT, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            if (newContactName != null) {
                newContactName = newContactName.trim();
            }
            knLogger.debug(methodName, "newContactName passed is  - ", KnGDPRTemplate.name(newContactName));
            inputMap.put(NEW_CONTACT_NAME, newContactName);
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                if (failureList.isEmpty()) {
                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error(methodName, "Authentication failed for modifyExternalContacts - CorpId: ", corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                        return statusInfo;
                    }
                    String userIdToken = authValidationResponse.getUserId();
                    knLogger.debug(methodName, " user id fetched from header for authZ - ", userIdToken);
                    KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                            userIdToken, corpId, KnAuthServiceConstants.Entity_Type.EXTERNAL_USERS.value(), null,
                            KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                    if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                        knLogger.error(methodName, "User is not authorized to modifyExternalContacts - CorpId: ", corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                        return statusInfo;
                    }
                    knLogger.debug(methodName, " User is authorized to modifyExternalContacts with user id -> ", userIdToken);
                    knLogger.debug(methodName, "Before call to the delegator to modifyExternalContacts.");
                    statusInfo = contactMgmtDelegator.modifyExternalContacts(txnInfo, authInfo, corpId, mdn, aliasMdn, userId,
                            newContactName, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifyExternalContacts .",
                            " Result Obtained i.e statusInfo - ", statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifyExternalContacts :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyExternalContacts :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyExternalContacts - ",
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
     * This method is used to remove all the external contacts from the corporation.
     *
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id
     * @param mdnList  -List of external mdns to be removed from the corporation
     * @return
     */
    public KnStatusInfo removeExternalContacts(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, KnStringArray mdnList,
                                               KnStringArray aliasMdnList, KnStringArray userIdList, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "removeExternalContacts(KnTransactionInfo, KnAuthInfo, String, KnStringArray)";
        knLogger.info(methodName, "Entry point");
        final String operation = "removeExternalContacts";
        // Creating instance of req dto
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.removeExternalContacts.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO, KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            inputMap.put(VERSION_ID, txnInfo.getVersionId());

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "The following external contacts details have to be fetched - " + mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()));
            if (!isObjectNull(mdnList)) {
                String[] mdnStrList = mdnList.getValue();
                knLogger.debug(methodName, "The mdnStrList is as follows - ", KnGDPRTemplate.mdnArray(mdnStrList));
                normalisedMdnListForValidation(MDN_LIST, mdnStrList, inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
            }
            if (!isObjectNull(aliasMdnList)) {
                String[] aliasMdnStrList = aliasMdnList.getValue();
                knLogger.debug(methodName, "The aliasMdnStrList is as follows - ", KnGDPRTemplate.mdnArray(aliasMdnStrList));
                normalisedMdnListForValidation(ALIAS_MDN_LIST, aliasMdnStrList, inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
            }
            if (!isObjectNull(userIdList)) {
                String[] userIdStrList = userIdList.getValue();
                knLogger.debug(methodName, "The userIdList is as follows - ", KnGDPRTemplate.userIdArray(userIdList.getValue()));
                if (userIdStrList != null) {
                    List<Map<String, String>> userIdLists = new ArrayList<Map<String, String>>();
                    for (String userId : userIdStrList) {
                        Map<String, String> mdnMap = new HashMap<String, String>();
                        mdnMap.put(USER_ID, userId);
                        userIdLists.add(mdnMap);
                    }
                    inputMap.put(USER_ID_LIST, userIdLists);
                }
            }
            //checkfor the mandatory value for api i.e list values should not be null
            if ((isObjectNull(mdnList) || (isObjectNull(mdnList.getValue()) || mdnList.getValue().length <= 0))
                    && (isObjectNull(aliasMdnList) || (isObjectNull(aliasMdnList.getValue()) || aliasMdnList.getValue().length <= 0))
                    && (isObjectNull(userIdList) || (isObjectNull(userIdList.getValue()) || userIdList.getValue().length <= 0))) {
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, null);
                failureList.add(failure);
            }
            //Check for duplicates values passed in the request.
			knLogger.debug(methodName, "Duplicate check for the mdnList, aliasMdnList, userIdList - ",
					mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()),
					aliasMdnList == null ? aliasMdnList : KnGDPRTemplate.mdnArray(aliasMdnList.getValue()),
					userIdList == null ? userIdList : KnGDPRTemplate.userIdArray(userIdList.getValue()));
            //Duplicate of mdn passed to be added
            checkDuplicate(mdnList, DUPLICATE_MDN_LIST_IDS, failureList, subErrorMapper);
            checkDuplicate(aliasMdnList, DUPLICATE_ALIAS_MDN_LIST_IDS, failureList, subErrorMapper);
            checkDuplicate(userIdList, DUPLICATE_USER_ID_LIST_IDS, failureList, subErrorMapper);
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                if (failureList == null || failureList.isEmpty()) {
                    knLogger.debug(methodName, "Before call to the delegator to removeExternalContacts.");
                    statusInfo = contactMgmtDelegator.removeExternalContacts(txnInfo, authInfo, corpId, mdnList, aliasMdnList,
                            userIdList, hierarchyInterfaceType, intfType);
                    knLogger.debug(methodName, "After call to the delegator to removeExternalContacts.",
                            " Result Ontained i.e statusInfo - ", statusInfo);
                    setServiceError(subErrorMapper, statusInfo);

                } else {
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in removeExternalContacts :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in removeExternalContacts :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while removeExternalContacts - ",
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


    public ICorpResponseDTO getSubscSpecificContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                        String corpId, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo) {

        final String methodName = "getSubscSpecificContactList(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubscSpecificContactList";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.getSubscSpecificContactList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO contactInfoList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            contactInfoList = new KnJsonContactInfoListResponse();
        } else {
            contactInfoList = new KnContactInfoListResponse();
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

//            knLogger.debug( methodName, "Corp Id passed is  - " , corpId);
//            inputMap.put(CORPID, corpId);

            knLogger.debug(methodName, "Subscriber Mdn passed is  - ",  KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

            knLogger.debug(methodName, "CorpId passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            //setting custom parameters for validation if it is not null
            String masterListVersionId = transactionInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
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

            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getSubscSpecificContactList - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) contactInfoList, errorMapper);
                    return contactInfoList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName, " user id fetched from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.SUBSCRIBER_CONTACT_LIST.value(), subscriberMdn,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, transactionInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getSubscSpecificContactList - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) contactInfoList, errorMapper);
                    return contactInfoList;
                }
                knLogger.debug(methodName, " User is authorized to getSubscSpecificContactList with user id -> ", userId);
                knLogger.debug(methodName, "Before call to the delegator to getSubscSpecificContactList.");
                contactInfoList = contactMgmtDelegator.getSubscSpecificContactList(transactionInfo, authInfo, corpId,
                        subscriberMdn, hierarchyInterfaceType, intfType, inContextIdInfo);
                knLogger.debug(methodName, "After call to the delegator to getSubscSpecificContactList.",
                        " Result Ontained i.e contactInfoList - ", contactInfoList);
                setServiceError(subErrorMapper, (KnStatusInfo) contactInfoList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscSpecificContactList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) contactInfoList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", contactInfoList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscSpecificContactList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) contactInfoList, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while removeExternalContacts - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) contactInfoList, errorMapper);

        } finally {
            if (((KnStatusInfo) contactInfoList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) contactInfoList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return contactInfoList;
    }


    public ICorpResponseDTO getSubsContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                               String corpId, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "getSubsContactList(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubsContactList";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.getSubsContactList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO contactInfoList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            contactInfoList = new KnJsonContactInfoListResponse();
        } else {
            contactInfoList = new KnContactInfoListResponse();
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

//            knLogger.debug( methodName, "Corp Id passed is  - " , corpId);
//            inputMap.put(CORPID, corpId);

            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getSubsContactList - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) contactInfoList, errorMapper);
                    return contactInfoList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName, " user id fetched from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.SUBSCRIBER_CONTACT_LIST.value(), subscriberMdn,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, transactionInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getSubsContactList - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) contactInfoList, errorMapper);
                    return contactInfoList;
                }
                knLogger.debug(methodName, " User is authorized to getSubsContactList with user id -> ", userId);
                knLogger.debug(methodName, "Before call to the delegator to getSubsContactList.");
                contactInfoList = contactMgmtDelegator.getSubsContactList(transactionInfo, authInfo, corpId,
                        subscriberMdn, hierarchyInterfaceType, intfType );
                knLogger.debug(methodName, "After call to the delegator to getSubsContactList.",
                        " Result Ontained i.e contactInfoList - ", contactInfoList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubsContactList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) contactInfoList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", contactInfoList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscSpecificContactList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) contactInfoList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubsContactList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) contactInfoList, errorMapper);

        } finally {
            if (((KnStatusInfo) contactInfoList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) contactInfoList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return contactInfoList;
    }

    /**
     * Method to get the subscribers reverse contact list
     *
     * @param transactionInfo
     * @param authInfo
     * @param corpId
     * @param subscriberMdn
     * @param inContextIdInfo
     * @return
     */
    @Override
    public ICorpResponseDTO getSubsrReverseContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                    String corpId, String subscriberMdn, KnInContextIdInfo inContextIdInfo,
                                                    KnConstants.INTERFACE_TYPE intfType) {
        final String operation = "getSubsrReverseContacts";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.getSubsrReverseContacts.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_MDN_LIST_REV_CONTACT_MDN_REQ);
        final String methodName = "getSubsrReverseContacts(KnTransactionInfo, KnAuthInfo, KnSubscriberGroupListRequest)";
        knLogger.info(methodName, "Entry point");
        ICorpResponseDTO reverseContactList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            reverseContactList = new KnJsonReverseContactResponse();
        } else {
            reverseContactList = new KnReverseContactResponse();
        }
        Map<String, Object> inputMap = new HashMap<>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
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

            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }

            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));

            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);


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
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getSubsrReverseContacts - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) reverseContactList, errorMapper);
                    return reverseContactList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName, " user id fetched from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.SUBSCRIBER_CONTACT_LIST.value(), subscriberMdn,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, transactionInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getSubsrReverseContacts - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) reverseContactList, errorMapper);
                    return reverseContactList;
                }
                knLogger.debug(methodName, " User is authorized to getSubsrReverseContacts with user id -> ", userId);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                reverseContactList = contactMgmtDelegator.getSubsrReverseContacts(transactionInfo, authInfo, corpId,
                        subscriberMdn, inContextIdInfo, hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getSubsrReverseContacts.",
                        " Result Ontained i.e reverseContactList - ", reverseContactList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException occurred in getSubsrReverseContacts :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) reverseContactList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", reverseContactList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException occurred in getSubsrReverseContacts :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) reverseContactList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred while getSubsrReverseContacts - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) reverseContactList, errorMapper);

        } finally {
            if (((KnStatusInfo) reverseContactList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_MDN_LIST_REV_CONTACT_MDN_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) reverseContactList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return reverseContactList;
    }

    /**
     * Method to remove all the contacts for the subscribers
     *
     * @param txnInfo
     * @param authInfo
     * @param subscriberMdn
     * @param inContextIdInfo
     * @return
     */
    public KnStatusInfo removeSubscribersContacts(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                  String subscriberMdn, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "removeSubscribersContacts(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "removeSubscribersContacts";
        // Creating instance of req dto,setting subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setCorpId(corpId);
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.removeSubscribersContacts.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long requestTime;
        long latency = 0;
        requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_REMOVE_CONTS_FOR_SUBSCR_REQ);
        try {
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
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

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
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for removeSubscribersContacts - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                    return statusInfo;
                }
                String userId = authValidationResponse.getUserId();
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(
                        userId, corpId, KnAuthServiceConstants.Entity_Type.SUBSCRIBER_CONTACT_LIST.value(), subscriberMdn,
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "Authorization failed for removeSubscribersContacts - MDN: ", KnGDPRTemplate.mdn(subscriberMdn));
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) statusInfo, errorMapper);
                    return statusInfo;
                }
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                knLogger.debug(methodName, "Before call to the delegator to removeSubscribersContacts.");
                statusInfo = contactMgmtDelegator.removeSubscribersContacts(txnInfo, authInfo, corpId,
                        subscriberMdn, inContextIdInfo, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator to removeSubscribersContacts.",
                        " Result Obtained i.e statusInfo - ", statusInfo);
                setServiceError(subErrorMapper, statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in removeSubscribersContacts :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in removeSubscribersContacts :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while removeSubscribersContacts - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);
        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_REMOVE_CONTS_FOR_SUBSCR_SUCC_RESP);

            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    public KnStatusInfo assignPttSettingDocToMdns(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                 String corpId, String subscriberMdn, KnStringArray addedMdnList, KnStringArray removedMdnList,
                                                 KnStringArray addedSublistIds, KnStringArray removedSublistIds,
                                                 KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "modifySubscriberContacts(KnTransactionInfo, KnAuthInfo, String, String," +
                " KnStringArray, KnStringArray, KnStringArray, KnStringArray, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "modifySubscriberContacts";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.CONTACT_MGMT_EVENT_TYPE.modifySubscriberContacts.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.CONTACT_MGMT.value());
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
            inputMap.put(VERSION_ID, txnInfo.getVersionId());

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "addedMdnList being passed in request - ", addedMdnList == null ? addedMdnList : KnGDPRTemplate.mdnArray(addedMdnList.getValue()));
            knLogger.debug(methodName, "removedMdnList being passed in request - ", removedMdnList == null ? removedMdnList : KnGDPRTemplate.mdnArray(removedMdnList.getValue()));
            knLogger.debug(methodName, "addedSublistIds being passed in request - ", addedSublistIds);
            knLogger.debug(methodName, "removedSublistIds being passed in request - ", removedSublistIds);
            //Mandatory check for any one list
            if (((isObjectNull(addedMdnList)
                    || (isObjectNull(addedMdnList.getValue()) || addedMdnList.getValue().length <= 0))
                    &&
                    (isObjectNull(removedMdnList)
                            || (isObjectNull(removedMdnList.getValue()) || removedMdnList.getValue().length <= 0))
                    &&
                    (isObjectNull(addedSublistIds)
                            || (isObjectNull(addedSublistIds.getValue()) || addedSublistIds.getValue().length <= 0))
                    &&
                    (isObjectNull(removedSublistIds)
                            || (isObjectNull(removedSublistIds.getValue()) || removedSublistIds.getValue().length <= 0))
            )) {
                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(ADDED_MDN_LIST);
                inputParameters.add(REMOVED_MDN_LIST);
                inputParameters.add(ADDED_SUBLIST_IDS);
                inputParameters.add(REMOVED_SUBLIST_IDS);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            knLogger.debug(methodName, "After the List data check");

            //Duplicate of Sublist id passed to be added
            knLogger.debug(methodName, "Duplicate check for the addedSublistIds - ", addedSublistIds);
            checkDuplicate(addedSublistIds, DUPLICATE_ADDED_SUBLIST_IDS, failureList, subErrorMapper);
            //Duplicate of Sublist id passed to be removed
            knLogger.debug(methodName, "Duplicate check for the removedSublistIds - ", removedSublistIds);
            checkDuplicate(removedSublistIds, DUPLICATE_REMOVED_SUBLIST_IDS, failureList, subErrorMapper);

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug(methodName, "After Normalise the subscriber mdn - ",  KnGDPRTemplate.mdn(subscriberMdn));
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

            knLogger.debug(methodName, "Form the String arrays.");
            String[] addedMdnsStrArr = null;
            if (!isObjectNull(addedMdnList)) {
                addedMdnsStrArr = addedMdnList.getValue();
            }
            String[] removedMdnsStrArr = null;
            if (!isObjectNull(removedMdnList)) {
                removedMdnsStrArr = removedMdnList.getValue();
            }
            String[] addedSubListStrArr = null;
            if (!isObjectNull(addedSublistIds)) {
                addedSubListStrArr = addedSublistIds.getValue();
            }
            String[] removedSubListStrArr = null;
            if (!isObjectNull(removedSublistIds)) {
                removedSubListStrArr = removedSublistIds.getValue();
            }
            knLogger.debug(methodName, "After the form the String arrays.");

            Collection<String[]> strSublistList = new ArrayList<String[]>();
            if (!isObjectNull(addedSubListStrArr) && !isObjectNull(removedSubListStrArr)) {
                strSublistList.add(addedSubListStrArr);
                strSublistList.add(removedSubListStrArr);
                knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between any SublistId List passed.");
                checkDupilcateBetweenList(DUPLICATE_ACCROSS_SUBLIST, failureList, subErrorMapper, strSublistList);
                knLogger.debug(methodName, "After checkDupilcateBetweenList.");
            }

            knLogger.debug(methodName, "The modification of the subscribers contact list contains the new contact details - "
                    ,addedMdnList == null ? addedMdnList : KnGDPRTemplate.mdnArray(addedMdnList.getValue()) );
            normalisedMdnListForValidation(ADDED_MEMBERS, addedMdnsStrArr, inputMap, normalizer);
            knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
            knLogger.debug(methodName, "The modification of the subscribers contact list contains the removal contact details - "
                    + removedMdnList);
            normalisedMdnListForValidation(REMOVED_MEMBERS, removedMdnsStrArr, inputMap, normalizer);
            knLogger.debug(methodName, "After Normalization. InputMap - ",  KnGDPRTemplate.encodeInputMap(inputMap));

            //Check for duplicates values passed in the request.
            knLogger.debug(methodName, "Duplicate check for the addedMdnList - ", KnGDPRTemplate.mdnArray(addedMdnsStrArr));
            //Duplicate of mdn passed to be added
            checkDuplicate(addedMdnsStrArr, DUPLICATE_ADDED_MDN_LIST, failureList, subErrorMapper);
            //Duplicate of mdn passed to be removed
            knLogger.debug(methodName, "Duplicate check for the removedMdnList - ", KnGDPRTemplate.mdnArray(removedMdnsStrArr));
            checkDuplicate(removedMdnsStrArr, DULPICATE_REMOVED_MDN_LIST, failureList, subErrorMapper);

            Collection<String[]> strMdnList = new ArrayList<String[]>();
            if (!isObjectNull(addedMdnsStrArr)) {
                strMdnList.add(addedMdnsStrArr);
            }
            if (!isObjectNull(removedMdnsStrArr)) {
                strMdnList.add(removedMdnsStrArr);
            }
            if (!isObjectNull(strMdnList)) {
                knLogger.debug(methodName, "Before checkStrExistsInList for checking Subscriber is present in any Mdn List passed.");
                checkStrExistsInList(SUBSCRIBER_EXISTS_IN_LIST, failureList, subErrorMapper, subscriberMdn, strMdnList);
                knLogger.debug(methodName, "After checkStrExistsInList.");

                knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between any Mdn List passed.");
                checkDupilcateBetweenList(DUPLICATES_ACCROSS_MDNS, failureList, subErrorMapper, strMdnList);
                knLogger.debug(methodName, "After checkDupilcateBetweenList.");
            }
            //Form data for Validate the sublist ids passed.
            knLogger.debug(methodName, "The modification of the subscribers contact list contains the new  sublists Ids - "
                    + addedSublistIds);
            getIdsForValidation(ADDED_SUBLISTS, addedSubListStrArr, inputMap);
            knLogger.debug(methodName, "The modification of the subscribers contact list contains the removal sublists Ids - "
                    + removedSublistIds);
            getIdsForValidation(REMOVED_SUBLISTS, removedSubListStrArr, inputMap);
            knLogger.debug(methodName, "Data to be validated is - ", KnGDPRTemplate.encodeInputMap(inputMap));

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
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

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.info(methodName, "After validating data.Data provided is valid");
                if (failureList == null || failureList.isEmpty()) {
                    knLogger.debug(methodName, "Before call to the delegator to modifySubscriberContacts.");
                    statusInfo = contactMgmtDelegator.modifySubscriberContacts(txnInfo, authInfo, corpId, subscriberMdn,
                            addedMdnList, removedMdnList, addedSublistIds, removedSublistIds, inContextIdInfo, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifySubscriberContacts.",
                            " Result Ontained i.e statusInfo - ", statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifySubscriberContacts :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifySubscriberContacts :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifySubscriberContacts - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);

        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE,"", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }
    public void initialise() {

    }
}
