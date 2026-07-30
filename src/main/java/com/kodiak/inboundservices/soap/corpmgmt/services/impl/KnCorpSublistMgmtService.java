/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpSubListMgmtService.java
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

import static com.kodiak.authZService.util.KnAuthServiceConstants.Entity_Type.PTT_SUBSCRIBER;
import static com.kodiak.authZService.util.KnAuthServiceConstants.Entity_Type.USER_SET;
import static com.kodiak.authZService.util.KnAuthServiceConstants.Operation_Type.MODIFY;
import static com.kodiak.authZService.util.KnAuthServiceConstants.Operation_Type.READ;
import static com.kodiak.authZService.util.KnAuthServiceConstants.Operation_Type.DELETE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;


import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.*;
import static com.kodiak.microservices.platform.cronutil.KnCronConstants.CRON_REQUEST.CREATE;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkResp;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnResouceInfo;
import org.springframework.http.HttpHeaders;
import java.util.*;

import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnDistributionListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpSublistMgmtXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDistributionListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSublistDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSublistInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSublistListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpService;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpSublistMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnConstants.HIERARCHY_TYPE;
import com.kodiak.common.resources.KnConstants.SOFTWARE_PKG;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import com.kodiak.microservices.platform.logger.KnAuditWriter;


public class KnCorpSublistMgmtService extends KnCorpBaseService implements ICorpSublistMgmtService, ICorpService {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSublistMgmtService.class);

    private static final String CLASS = KnCorpGroupMgmtService.class.getName();
    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnNormalizeImpl normalizer;
    private KnCorpSublistMgmtXDMDelegator sublistMgmtDelegator;
    private KnAuditWriter audit;
    private KnCorpValidateRequestAuthHeader validateRequestAuthHeader;
    private KnAuthZPopulateReqUtil knAuthZPopulateReqUtil;
    private KnAuthZClientUtil authZClientUtil;

    public KnCorpSublistMgmtService(String validationConfigFile, String errorMapperConfigFile, String subErrorConfigFile, String custErrorConfigFile, String businessErrorConfigFile) {
        validator = KnCorpValidator.getInstance(validationConfigFile);
        errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        subErrorMapper = KnCorpServiceSubError.getInstance(subErrorConfigFile, businessErrorConfigFile);
        sublistMgmtDelegator = new KnCorpSublistMgmtXDMDelegator(errorMapper);
        validateRequestAuthHeader=new KnCorpValidateRequestAuthHeader();
        knAuthZPopulateReqUtil=new KnAuthZPopulateReqUtil();
        authZClientUtil= com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnAuthZClientUtil.class);
        try {
            // audit =  KnAuditHelper.getAuditLogger("4041");
            audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
            normalizer = KnNormalizeImpl.getInstance();
            knLogger.info("KnCorpSublistMgmtService()", "Audit initialized - ", audit);
        } catch (KnNormException e) {
            knLogger.debug("KnCorpSublistMgmtService()", "Normalisation Failure - ", e);
        } catch (Exception e) {
            knLogger.fatal("KnCorpSublistMgmtService()", "Unexpected Exception while initializing Service - ",
                    new KnException("", e.getMessage(), e));
        }
    }


    /**
     * This method will add a sublist to the corporate with the specified List of members passed
     *
     * @param txnInfo     -transaction info holding the application and transaction ID
     * @param authInfo    -Holding the auth info i.e client type and protocol version
     * @param corpId      -Corporate id for which the sublist List has to be created
     * @param sublistName -Name of the subList to be added
     * @param mdnList     -List of MDNs to be added for the SubList
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public ICorpResponseDTO createSublist(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                          String corpId, String sublistName, KnStringArray mdnList, KnInContextIdInfo inContextIdInfo,
                                          String distribution, KnConstants.INTERFACE_TYPE intfType, Integer userProfileListType, Integer listDistribution) {
        final String methodName = "createSublist(KnTransactionInfo, KnAuthInfo, String, String, KnStringArray, KnInContextIdInfo, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "createSublist";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSublistName(sublistName);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.createSublist.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO sublistInfoResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            sublistInfoResponse = new KnJsonSublistInfoResponse();
        } else {
            sublistInfoResponse = new KnSublistInfoResponse();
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
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            /*if ((isObjectNull(sublistIds) || (isObjectNull(sublistIds.getValue()) || sublistIds.getValue().length <= 0))
                    &&
                    (isObjectNull(mdnList) || (isObjectNull(mdnList.getValue()) || mdnList.getValue().length <= 0))
                    ) {
                knLogger.debug( methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(MDN_LIST);
                inputParameters.add(SUBLIST_IDS);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }*/

            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            if (!isObjectNull(mdnList)) {
                knLogger.debug(methodName, "The modification of the subscribers contact list contains the new contact details - "
                        , KnGDPRTemplate.mdnArray(mdnList.getValue()));
                normalisedMdnListForValidation(MDN_LIST, mdnList.getValue(), inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));

                //Duplicate of mdn passed to be removed
                knLogger.debug(methodName, "Duplicate check for the mdnList - ", KnGDPRTemplate.mdnArray(mdnList.getValue()));
                checkDuplicate(mdnList.getValue(), DUPLICATE_MDN_LIST_IDS, failureList, subErrorMapper);
            }

            knLogger.debug(methodName, "SubList Name passed in request - ", sublistName);
            if (!KnCorpServiceCommonUtil.isNullOrEmpty(sublistName)) {
                sublistName = sublistName.trim();
            }
            inputMap.put(SUBLIST_NAME, sublistName);
            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            // new parameter added "distribution"
            if (!isNullOrEmpty(distribution)) {
                inputMap.put(DISTRIBUTION, distribution);
            }

            //setting custom parameters for validation if it is not null
            String masterListVersionId = txnInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            if (!isObjectNull(userProfileListType)) {
                inputMap.put(LIST_TYPE, userProfileListType);
            }
            if (!isObjectNull(listDistribution)) {
                inputMap.put(LIST_DISTRIBUTION, listDistribution);
            }
            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);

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
                        inputMap.put(ID_TYPE, idType);
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            String[] inContextlist = inContextIdList.getValue();
                            setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                        }
                    }
                }
            }

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                if (failureList == null || failureList.isEmpty()) {
                    //Check permission method

                    HttpHeaders headers = knAuthZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));

                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for create sub list - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) sublistInfoResponse, errorMapper);
                        return sublistInfoResponse;
                    }

                    String userId = authValidationResponse.getUserId();
//                    String userId = headerMap.get(CAT_ACCESS_TOKEN);

                    KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                    KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, USER_SET.value(), null, CREATE.value(), null);

                    if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                        knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) sublistInfoResponse, errorMapper);
                        return sublistInfoResponse;
                    }

                    //Check permission call ends

                    knLogger.debug(methodName, "Before call to the delegator to createSublist.");
                    sublistInfoResponse = sublistMgmtDelegator.createSublist(txnInfo, authInfo, corpId, sublistName,
                            mdnList, inContextIdInfo, distribution, hierarchyInterfaceType, intfType, userProfileListType, listDistribution, hierarchyId);
                    setServiceError(subErrorMapper, (KnStatusInfo) sublistInfoResponse);

                    KnStatusInfo response;
                    if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                        response = (KnJsonSublistInfoResponse) sublistInfoResponse;
                    } else {
                        response = (KnSublistInfoResponse) sublistInfoResponse;
                    }

                    if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_NUM_CREATE_BROADCAST_GRP_REQ_SUCC);
                        String sublistId;
                        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                            sublistId = ((KnJsonSublistInfoResponse) response).getSublistInfo().getSublistId();
                        } else {
                            sublistId = ((KnSublistInfoResponse) response).getSublistInfo().getSublistId();
                        }
                        String sublistResourceId = "S_" + corpId + "." + sublistId;
                        knLogger.debug(methodName, "AuthZ: Registering created sublist with ID: ", sublistId);
                        List<String> adminList = new ArrayList<>();
                        adminList.add(userId);
                        KnAuthSdkReq setEntityListReq = null;
                        if(isHierarchyIdPassed){
                            setEntityListReq = knAuthZPopulateReqUtil.populateSetEntityListReq(corpId, USER_SET.value(),
                                    sublistResourceId,
                                    KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),
                                    hierarchyId, null, adminList);
                        }else{
                            setEntityListReq=knAuthZPopulateReqUtil.populateSetEntityListReq(corpId, USER_SET.value(),
                                    sublistResourceId,
                                    KnAuthServiceConstants.Entity_Type.AGENCY.value(),
                                    corpId,null,adminList);
                        }
                        KnAuthSdkResp authSdkResp= authZClientUtil.setEntityList(setEntityListReq, txnInfo);
                    }

                    knLogger.debug(methodName, "After call to the delegator to createSublist.",
                            " Result Ontained i.e contactInfoList - ", sublistInfoResponse);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) sublistInfoResponse);
                    setFailureListInStatus((KnStatusInfo) sublistInfoResponse, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in createSublist :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) sublistInfoResponse, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", sublistInfoResponse);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in createSublist :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) sublistInfoResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while createSublist - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) sublistInfoResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) sublistInfoResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) sublistInfoResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return sublistInfoResponse;
    }

    /**
     * This method will fetch all the subList under the corporation.
     *
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id for which the subList list has to be fetched
     * @return KnSublistListResponse -List of the subList under the corporation
     */
    public ICorpResponseDTO getAllSublists(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                           KnInContextIdInfo inContextIdInfo, String nextToken, String fetchSize, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getAllSublists(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo,nextToken,fetchSize)";
        knLogger.info(methodName, "Entry point", txnInfo, authInfo, headerMap, corpId, inContextIdInfo, nextToken, fetchSize);
        final String operation = "getAllSublists";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.getAllSublists.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO sublistList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            sublistList = new KnJsonSublistListResponse();
        } else {
            sublistList = new KnSublistListResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        //KnStatusInfo statusInfo;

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
            if (isObjectNull(fetchSize) || fetchSize.equals("")) {
                //added fetchSize as 0, bcoz to skip pagination query if nextToken and fetchSize both are 0
                fetchSize = "0";
            } else {
                inputMap.put(FETCH_SIZE1000, fetchSize);
            }
            if (isObjectNull(nextToken) || nextToken.equals("")) {
                nextToken = DEFAULT_NEXT_TOKEN;
            }
            inputMap.put(NEXT_TOKEN, nextToken);

            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            //setting custom parameters for validation if it is not null

            // Based on this (customApiCall) int value, Delegator will decide which API to call (custom or product)
            // 0 - Product API call, 1 - Custom API call
            int customApiCall = 0;
            if (hierarchyInterfaceType.equals(HIERARCHY_TYPE.HIERARCHY))
                customApiCall = 1;

            String hierarchyId=null;
            boolean isHierarchyIdPassed=false;

            knLogger.debug(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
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
                        inputMap.put(ID_TYPE, idType);
                        KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
                        if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
                                && (inContextIdList.getValue().length) > 0) {
                            // customApiCall = 1;
                            String[] inContextlist = inContextIdList.getValue();
                            setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                            String masterListVersionId = txnInfo.getMasterListVersionId();
                            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                            inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
                        }
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                int fetchSizeI = Integer.parseInt(fetchSize);
                int nextTokenI = Integer.parseInt(nextToken);

                //AuthZ validation
                HttpHeaders headers = knAuthZPopulateReqUtil.populateAuthZHeaders(headerMap);

                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for get All sub lists - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) sublistList, errorMapper);
                    return sublistList;
                }


                String userId = authValidationResponse.getUserId();

                KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, USER_SET.value(), null, READ.value(), null);

                if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                    knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) sublistList, errorMapper);
                    return sublistList;
                }

                knLogger.debug(methodName, "Before call to the delegator to getAllSublists.");
                sublistList = sublistMgmtDelegator.getAllSublists(txnInfo, authInfo, corpId, inContextIdInfo, customApiCall,
                        hierarchyInterfaceType, nextTokenI, fetchSizeI, intfType,hierarchyId);
                knLogger.debug(methodName, "After call to the delegator to getAllSublists.",
                        " Result Ontained i.e contactInfoList - ", sublistList);
                setServiceError(subErrorMapper, (KnStatusInfo) sublistList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getAllSublists :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) sublistList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", sublistList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getAllSublists :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) sublistList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getAllSublists - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) sublistList, errorMapper);

        } finally {
            if (((KnStatusInfo) sublistList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) sublistList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return sublistList;
    }

    /**
     * This method will fetch the details of the subList id passed in request for the corporation
     *
     * @param txnInfo   -transaction info holding the application and transaction ID
     * @param authInfo  -Holding the auth info i.e client type and protocol version
     * @param corpId    -Corporate id for which the subList list details has to be fetched
     * @param sublistId -id to the subList to be fetched
     * @return KnSublistDetailsResponse -The SubList Details for the SubList Id passed
     */

    public ICorpResponseDTO getSublistDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String sublistId,
                                              KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getSublistDetails(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSublistDetails";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSublistId(sublistId);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.getSublistDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO sublistDetails;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            sublistDetails = new KnJsonSublistDetailsResponse();
        } else {
            sublistDetails = new KnSublistDetailsResponse();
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
                inputMap.put(VERSION_ID, txnInfo.getVersionId());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "SubList Id passed is  - ", sublistId);
            inputMap.put(SUBLIST_ID, sublistId);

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

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");


                //AuthZ validation and check permission
                HttpHeaders headers = knAuthZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for get sub list details - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) sublistDetails, errorMapper);
                    return sublistDetails;
                }


                String userId = authValidationResponse.getUserId();

                KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                String sublistResourceId = "S_" + corpId + "." + sublistId;
                KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, USER_SET.value(), sublistResourceId, READ.value(), null);

                if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                    knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) sublistDetails, errorMapper);
                    return sublistDetails;
                }


                knLogger.debug(methodName, "Before call to the delegator to getSublistDetails.");
                sublistDetails = sublistMgmtDelegator.getSublistDetails(txnInfo, authInfo, corpId, sublistId, inContextIdInfo,
                        hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getSublistDetails.",
                        " Result Ontained i.e contactInfoList - ", sublistDetails);
                setServiceError(subErrorMapper, (KnStatusInfo) sublistDetails);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSublistDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) sublistDetails, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", sublistDetails);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSublistDetails :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) sublistDetails, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSublistDetails - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) sublistDetails, errorMapper);

        } finally {
            if (((KnStatusInfo) sublistDetails).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) sublistDetails).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return sublistDetails;
    }


    /**
     * @param txnInfo  -transaction info holding the application and transaction ID
     * @param authInfo -Holding the auth info i.e client type and protocol version
     * @param corpId   -Corporate id for which the subList list details has to be fetched
     * @return
     */
    public ICorpResponseDTO getDistributionList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                String sublistId, String filterType, KnInContextIdInfo inContextIdInfo,
                                                KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "getDistributionList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "getDistributionList";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSublistId(sublistId);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.getDistributionList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO distributionListResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            distributionListResponse = new KnJsonDistributionListResponse();
        } else {
            distributionListResponse = new KnDistributionListResponse();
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

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);

            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "SubList Id passed is  - ", sublistId);
            inputMap.put(SUBLIST_ID, sublistId);
            knLogger.debug(methodName, "Filter Type passed is  - ", filterType);
            if (!isNullOrEmpty(filterType)) {
                inputMap.put(FILTER_TYPE, filterType);
            }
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

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                //AuthZ validation and check permission
                HttpHeaders headers = knAuthZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for get distribution list - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) distributionListResponse, errorMapper);
                    return distributionListResponse;
                }

                String userId=authValidationResponse.getUserId();

                KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                String sublistResourceId = "S_" + corpId + "." + sublistId;
                KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, USER_SET.value(), sublistResourceId, READ.value(), null);

                if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                    knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) distributionListResponse , errorMapper);
                    return distributionListResponse;
                }

                knLogger.debug(methodName, "Before call to the delegator to getDistributionList.");
                distributionListResponse =
                        sublistMgmtDelegator.getDistributionList(txnInfo, authInfo, corpId, sublistId, filterType, inContextIdInfo,
                                hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getDistributionList.",
                        " Result Ontained i.e contactInfoList - ", distributionListResponse);
                setServiceError(subErrorMapper, (KnStatusInfo) distributionListResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getDistributionList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) distributionListResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", distributionListResponse);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getDistributionList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) distributionListResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getDistributionList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) distributionListResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) distributionListResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) distributionListResponse).getCode(), latency);
            }

            knLogger.debug(methodName, "Exit point");
        }
        return distributionListResponse;
    }


    /**
     * This method will modify the subList details i.e name , members present in the sublist can be changed
     *
     * @param txnInfo        -transaction info holding the application and transaction ID
     * @param authInfo       -Holding the auth info i.e client type and protocol version
     * @param corpId         -Corporate id for which the subList list details is to be modified
     * @param sublistId      -id to the subList to be modified
     * @param newSublistName -New Name for the Sublist
     * @param addedMdnList   - List of mdns to be added in subList
     * @param removedMdnList - List of mdns to be removed from subList
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public KnStatusInfo modifySublist(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                      String sublistId, String newSublistName, KnStringArray addedMdnList,
                                      KnStringArray removedMdnList, KnInContextIdInfo inContextIdInfo,
                                      String distribution, KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "modifySublist(KnTransactionInfo, KnAuthInfo, String, String, String, KnStringArray" +
                ", KnStringArray, KnInContextIdInfo, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "modifySublist";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSublistId(sublistId);
        reqDTO.setNewSublistName(newSublistName);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.modifySublist.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = new KnStatusInfo();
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
            inputMap.put(VERSION_ID, txnInfo.getVersionId());

            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();

            if (((isObjectNull(addedMdnList) || (isObjectNull(addedMdnList.getValue()) || addedMdnList.getValue().length <= 0))
                    &&
                    (isObjectNull(removedMdnList) || (isObjectNull(removedMdnList.getValue()) || removedMdnList.getValue().length <= 0))
            )
                    &&
                    KnCorpServiceCommonUtil.isNullOrEmpty(newSublistName)
            ) {
                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(ADDED_MDN_LIST);
                inputParameters.add(REMOVED_MDN_LIST);
                inputParameters.add(ADDED_SUBLIST_IDS);
                inputParameters.add(NEW_SUBLIST_NAME);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "SubList Id passed is  - ", sublistId);
            inputMap.put(SUBLIST_ID, sublistId);
            if (!KnCorpServiceCommonUtil.isNullOrEmpty(newSublistName)) {
                newSublistName = newSublistName.trim();
                knLogger.debug(methodName, "SubListName passed is  - ", newSublistName);
                inputMap.put(NEW_SUBLIST_NAME, newSublistName);
            }

            knLogger.debug(methodName, "The modification of the sublist contact list contains the new contact details - "
                    , addedMdnList == null ? addedMdnList : KnGDPRTemplate.mdnArray(addedMdnList.getValue()));
            if (!isObjectNull(addedMdnList)) {
                normalisedMdnListForValidation(ADDED_MEMBERS, addedMdnList.getValue(), inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));

                //Duplicate of mdn passed to be added
                //Check for duplicates values passed in the request.
                knLogger.debug(methodName, "Duplicate check for the addedMdnList - ", KnGDPRTemplate.mdnArray(addedMdnList.getValue()));
                //Duplicate of mdn passed to be added
                checkDuplicate(addedMdnList.getValue(), DUPLICATE_ADDED_MDN_LIST, failureList, subErrorMapper);
            }

            knLogger.debug(methodName, "The modification of the subscribers contact list contains the removal contact details - "
                    , removedMdnList == null ? removedMdnList : KnGDPRTemplate.mdnArray(removedMdnList.getValue()));
            if (!isObjectNull(removedMdnList)) {
                normalisedMdnListForValidation(REMOVED_MEMBERS, removedMdnList.getValue(), inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));

                //Duplicate of mdn passed to be removed
                knLogger.debug(methodName, "Duplicate check for the removedMdnList - ", KnGDPRTemplate.mdnArray(removedMdnList.getValue()));
                checkDuplicate(removedMdnList.getValue(), DULPICATE_REMOVED_MDN_LIST, failureList, subErrorMapper);
            }

            if (!isObjectNull(addedMdnList) && !isObjectNull(removedMdnList)) {
                Collection<String[]> strMdnList = new ArrayList<String[]>();
                strMdnList.add(addedMdnList.getValue());
                strMdnList.add(removedMdnList.getValue());
                knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between any Mdn List passed.");
                checkDupilcateBetweenList(DUPLICATES_ACCROSS_MDNS, failureList, subErrorMapper, strMdnList);
                knLogger.debug(methodName, "After checkDupilcateBetweenList.");
            }

            if (!isNullOrEmpty(distribution)) {
                inputMap.put(DISTRIBUTION, distribution);
            }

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

            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (failureList == null || failureList.isEmpty()) {
                    //AuthZ validation and check permission
                    HttpHeaders headers = knAuthZPopulateReqUtil.populateAuthZHeaders(headerMap);

                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error("Authentication failed for modify sub list - CorpId: " + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                        return statusInfo;
                    }

                    String userId = authValidationResponse.getUserId();

                    KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                    String sublistResourceId = "S_" + corpId + "." + sublistId;
                    KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, USER_SET.value(), sublistResourceId, MODIFY.value(), null);

                    if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                        knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                        return statusInfo;
                    }

                    knLogger.debug(methodName, "Before call to the delegator to modifySublist.");
                    statusInfo = sublistMgmtDelegator.modifySublist(txnInfo, authInfo, corpId, sublistId, newSublistName,
                            addedMdnList, removedMdnList, inContextIdInfo, distribution, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifySublist.",
                            " Result Ontained i.e contactInfoList - ", statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifySublist :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifySublist :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifySublist - ",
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
     * This method is used to delete a sublits for the corporate
     *
     * @param txnInfo   -transaction info holding the application and transaction ID
     * @param authInfo  -Holding the auth info i.e client type and protocol version
     * @param corpId    -Corporate id for which the subList list is to be delete
     * @param sublistId -id to the subList to be deleted
     * @return KnStatusInfo -Object specifying the status of th operation Success or failure
     */
    public KnStatusInfo deleteSublist(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String sublistId,
                                      KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "deleteSublist(KnTransactionInfo, KnAuthInfo, String, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point");
        final String operation = "deleteSublist";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSublistId(sublistId);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.deleteSublist.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatusInfo statusInfo = new KnStatusInfo();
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
            inputMap.put(VERSION_ID, txnInfo.getVersionId());
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "SubList Id passed is  - ", sublistId);
            inputMap.put(SUBLIST_ID, sublistId);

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
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())
                            && (inContextIdList.getValue().length) > 0)) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                KnStatusInfo resp = new KnStatusInfo();

                //AuthZ validation and check permission
                HttpHeaders headers = knAuthZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for delete sub list - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                    return statusInfo;
                }

                String userId = authValidationResponse.getUserId();

                KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                String sublistResourceId = "S_" + corpId + "." + sublistId;
                KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId, corpId, USER_SET.value(), sublistResourceId, DELETE.value(), null);

                if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                    knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                    return statusInfo;
                }

                knLogger.debug(methodName, "Before call to the delegator to deleteSublist.");
                statusInfo = sublistMgmtDelegator.deleteSublist(txnInfo, authInfo, corpId, sublistId, inContextIdInfo, hierarchyInterfaceType);

                if (KnCorpServiceConstants.SUCCESS.equals(statusInfo.getCode())) {
                    KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_NUM_CREATE_BROADCAST_GRP_REQ_SUCC);
                    KnAuthSdkReq knAuthSdkReq=knAuthZPopulateReqUtil.populateDeleteEntityReq(userId,corpId,USER_SET.value(),sublistResourceId,DELETE.value(),null);
                    authZClientUtil.deleteEntityList(knAuthSdkReq,txnInfo,headers);
                }

                knLogger.debug(methodName, "After call to the delegator to deleteSublist.",
                        " Result Ontained i.e contactInfoList - ", statusInfo);
                setServiceError(subErrorMapper, statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in deleteSublist :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in deleteSublist :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while deleteSublist - ",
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
     * Method to retrieve the list of sublists where subscriber MDN exist as member.
     *
     * @param txnInfo
     * @param authInfo
     * @param corpId
     * @param subscriberMdn
     * @param inContextIdInfo
     * @return
     */
    @Override
    public ICorpResponseDTO getSubscriberSublists(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String subscriberMdn,
                                                  KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getSubscriberSublists()";
        knLogger.info(methodName, "Entry point");
        final String operation = "getSubscriberSublists";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.getSubscriberSublists.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUBLIST_LIST_REV_SUBLISTMEM_MDN_REQ);
        ICorpResponseDTO sublistList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            sublistList = new KnJsonSublistListResponse();
        } else {
            sublistList = new KnSublistListResponse();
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
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    , credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

            //setting custom parameters for validation if it is not null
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
                        String masterListVersionId = txnInfo.getMasterListVersionId();
                        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                        inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);

                KnStatusInfo resp=new KnStatusInfo();

                //AuthZ validation and check permission
                HttpHeaders headers = knAuthZPopulateReqUtil.populateAuthZHeaders(headerMap);

                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed get subscribers sub list - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, (KnStatusInfo) sublistList, errorMapper);
                    return sublistList;
                }

                String userId = authValidationResponse.getUserId();

                KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                KnAuthSdkReq authSdkReq = populateUtil.populateCheckPermissionReq(userId,corpId,USER_SET.value(),subscriberMdn,READ.value(),null);

                if (!authZClientUtil.checkPermission(authSdkReq, txnInfo, headers)) {
                    knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, resp, errorMapper);
                    return resp;
                }
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                sublistList = sublistMgmtDelegator.getSubscriberSublists(txnInfo, authInfo, corpId, subscriberMdn, inContextIdInfo,
                        hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to getSubscriberSublists.",
                        " Result Ontained i.e contactInfoList - ", sublistList);
                setServiceError(subErrorMapper, (KnStatusInfo) sublistList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscriberSublists :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) sublistList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", sublistList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscriberSublists :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) sublistList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubscriberSublists - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) sublistList, errorMapper);

        } finally {
            if (((KnStatusInfo) sublistList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUBLIST_LIST_REV_SUBLISTMEM_MDN_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) sublistList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point", sublistList);
        }
        return sublistList;
    }


    /**
     * Method to remove the subscriber from all the shared sublist where he is a member.
     *
     * @param txnInfo
     * @param authInfo
     * @param subscriberMdn
     * @param inContextIdInfo
     * @return
     */
    public KnStatusInfo removeSubscribersAllSublist(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                    String subscriberMdn, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "removeSubscribersAllSublist(KnTransactionInfo, KnAuthInfo, String, String)";
        knLogger.info(methodName, "Entry point");
        final String operation = "removeSubscribersAllSublist";
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.removeSubscribersAllSublist.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_REMOVE_SUBLISTS_FOR_SUBSCR_REQ);
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType =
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
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);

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
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                knLogger.debug(methodName, "Before call to the delegator to removeSubscribersAllSublist.");

                //AuthZ validation and check permission
                HttpHeaders headers = knAuthZPopulateReqUtil.populateAuthZHeaders(headerMap);

                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error("Authentication failed for remove subscribers all sub list - CorpId: " + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                    return statusInfo;
                }


                String userId = authValidationResponse.getUserId();

                KnAuthZPopulateReqUtil populateUtil = new KnAuthZPopulateReqUtil();
                List<KnResouceInfo> resourceList = new ArrayList<>();
                resourceList.add(populateUtil.populateKnResouceInfoReq(PTT_SUBSCRIBER.value(), KnAuthServiceConstants.Operation_Type.MODIFY.value(),
                        subscriberMdn, null));
                resourceList.add(populateUtil.populateKnResouceInfoReq(USER_SET.value(), KnAuthServiceConstants.Operation_Type.MODIFY.value(),
                        null,null));
                KnAuthSdkReq checkPermissionReq = populateUtil.populateCheckBulkPermissionReq(userId, corpId, resourceList);

                if (!authZClientUtil.checkBulkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error("Permission failed in AuthZ for corpId :" + corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR, statusInfo, errorMapper);
                    return statusInfo;
                }
                statusInfo = sublistMgmtDelegator.removeSubscribersAllSublist(txnInfo, authInfo, corpId,
                        subscriberMdn, inContextIdInfo, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator to removeSubscribersAllSublist.",
                        " Result Obtained i.e statusInfo - ", statusInfo);
                setServiceError(subErrorMapper, statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in removeSubscribersAllSublist :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in removeSubscribersAllSublist :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while removeSubscribersAllSublist - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);
        } finally {
            if (statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_REMOVE_SUBLISTS_FOR_SUBSCR_SUCC_RESP);

            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    public void initialise() {
    }

    public KnStatusInfo unAssignCommonContactList(KnTransactionInfo txnInfo, KnAuthInfo authInfo
            , KnInContextIdInfo inContextIdInfo, Map<String, String> headerMap, String corpId
            , String commonSubListId, List<String> mdnList) {
        final String methodName = "unAssignCommonContactList()";
        knLogger.info(methodName, "Entry point", " corpId:", corpId
                , " commonSubListId:", commonSubListId, KnGDPRTemplate.mdnList(mdnList));

        final String operation = "unAssignCommonContactList";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.GROUP_MGMT_EVENT_TYPE.unAssignCommonContactList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.UNASSIGN_COMMON_SUBLIST_TO_SUBSCRIBER_REQ);
        KnStatusInfo statusInfo = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        Collection<KnFailure> failureList = new ArrayList<>();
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
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            inputMap.put(CORPID, corpId);
            inputMap.put(SUBLIST_ID, commonSubListId);

            if (mdnList == null) {
                knLogger.error(methodName, "mdnList passed as null");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add("mdnList");
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            } else {
                checkDuplicate(mdnList.toArray(new String[0]), DUPLICATE_MDN_LIST_IDS, failureList, subErrorMapper);
                listValuesForValidation(MDN_LIST, mdnList.toArray(new String[0]), inputMap, SUBSCRIBER_MDN);
            }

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
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
                        String[] inContextlist = inContextIdList.getValue();
                        setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
                    }
                }
            }

            knLogger.debug(methodName, "Input Map passed for validation is  - ", inputMap, failureList);
            try {

                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                if (!failureList.isEmpty()) {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                } else {
                    KnStatusInfo resp=new KnStatusInfo();
                    statusInfo = sublistMgmtDelegator.unAssignCommonContactList(txnInfo, authInfo, inContextIdInfo, corpId
                            , commonSubListId, mdnList, hierarchyInterfaceType);
                }

                knLogger.debug(methodName, "After call to the delegator",
                        " Result Ontained i.e groupDetails - ", statusInfo);
                setServiceError(subErrorMapper, (KnStatusInfo) statusInfo);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) statusInfo, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) statusInfo, errorMapper);

        } finally {
            if (((KnStatusInfo) statusInfo).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.UNASSIGN_COMMON_SUBLIST_TO_SUBSCRIBER_REQ_SUCCESS);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                // KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.UNASSIGN_COMMON_SUBLIST_TO_SUBSCRIBER_REQ_FAILURE);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) statusInfo).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point statusInfo:", statusInfo);
        }
        return statusInfo;
    }

    /**
     * Method to Assign Common Contact List to Subscribers.
     *
     * @param txnInfo
     * @param authInfo
     * @param headersMap
     * @param corpId
     * @param commonSubListId
     * @param mdnList
     * @param inContextIdInfo
     * @param intfType
     * @return
     */
    @Override
    public KnStatusInfo assignCommonContactListToSubscribers(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String corpId, String commonSubListId, List<String> mdnList, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "assignCommonContactListToSubscribers(KnTransactionInfo, KnAuthInfo, String, String," +
                " KnStringArray, KnInContextIdInfo, String)";
        knLogger.info(methodName, "Entry point");
        //TODO: Implement Audit
        // Creating instance of req dto and setting subscriber MDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.SUBLIST_MGMT_EVENT_TYPE.assignCommonContactListToSubscribers.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBLIST_MGMT.value());
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.ASSIGN_COMMON_SUBLIST_TO_SUBSCRIBER_REQ);
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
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

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "mdnList being passed in request - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnList(mdnList));

            //Mandatory check for mdnList
            if (isObjectNull(mdnList) || (mdnList == null || mdnList.isEmpty())) {
                knLogger.debug(methodName, "mdnList in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(EMPTY_MDN_LIST);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            } else {
                checkDuplicate(mdnList.toArray(new String[0]), DUPLICATE_MDN_LIST_IDS, failureList, subErrorMapper);
                listValuesForValidation(MDN_LIST, mdnList.toArray(new String[0]), inputMap, SUBSCRIBER_MDN);
            }

            if (!isObjectNull(mdnList)) {
                knLogger.debug(methodName, "If mdnList size is greater than 20, rejecting the request");
                if (mdnList != null && !mdnList.isEmpty() && mdnList.size() > TWENTY) {
                    knLogger.debug(methodName, "mdnList size is:", mdnList.size());
                    Collection<String> inputParameters = new ArrayList<String>();
                    inputParameters.add(ADDED_MDN_LIST);
                    KnFailure failure = formSubErrorForIds(ASSIGN_COMMON_CONTACT_LIST_TO_SUBSCRIBERS_LIMIT_EXCEEDED_PER_REQ, subErrorMapper, inputParameters);
                    failureList.add(failure);
                }
            }
            knLogger.debug(methodName, "After the mdnList data check");

            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "commonSubListId passed is  - ", commonSubListId);
            inputMap.put(SUBLIST_ID, commonSubListId);

            knLogger.debug(methodName, "Form the String arrays.");
            String[] addedMdnsStrArr = null;
            if (!isObjectNull(mdnList)) {
                addedMdnsStrArr = mdnList.toArray(new String[0]);
            }
            knLogger.debug(methodName, "After forming to String arrays.");

            listValuesForValidation(MDN_LIST, addedMdnsStrArr, inputMap, SUBSCRIBER_MDN);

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
                    KnStatusInfo resp=new KnStatusInfo();
                    knLogger.debug(methodName, "Before call to the delegator to assignCommonContactListToSubscribers.");
                    statusInfo = sublistMgmtDelegator.assignCommonContactListToSubscribers(txnInfo, authInfo, corpId, commonSubListId,
                            mdnList, inContextIdInfo, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to assignCommonContactListToSubscribers.",
                            " Result Ontained i.e statusInfo - ", statusInfo);
                    if (KnCorpServiceConstants.SUCCESS.equals(statusInfo.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.ASSIGN_COMMON_SUBLIST_TO_SUBSCRIBER_REQ_SUCCESS);
                    }
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in assignCommonContactListToSubscribers :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in assignCommonContactListToSubscribers :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while assignCommonContactListToSubscribers - ",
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
}
