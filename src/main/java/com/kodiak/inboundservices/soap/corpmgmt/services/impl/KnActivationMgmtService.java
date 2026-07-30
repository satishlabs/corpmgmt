/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.checkDuplicate;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.checkForNullOrEmpty;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formInputValidationErrorStatusInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formSubErrorForIds;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isNullOrEmpty;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.normalisedMdnListForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setFailureListInStatus;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setInContextIdListIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setServiceError;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.APPLICATION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CLIENT_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CORPID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DELIMITER_COMMA;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DUPLICATE_MDN_LIST_IDS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_BCC;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_BCC_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_CC;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_CC_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_FROM;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_TO;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_MDN_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_LIST_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.INVALID_ACTIVATION_CODE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.INVALID_EMAIL_BODY;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.INVALID_EMAIL_SUBJECT;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MASTERLIST_VERSIONID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MDN_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MULTIPLE_MDN_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.PROTOCOL_VERSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.TRANSACTION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SUBS_TYPE;

import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnActCodeResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnMailInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpActivationMgmtXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonActCodeResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonMailInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpActivationMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpService;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSaveActCodeRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnConstants.HIERARCHY_TYPE;
import com.kodiak.common.resources.KnConstants.SOFTWARE_PKG;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnActivationMgmtService.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      10/19/11      7.0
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

public class KnActivationMgmtService extends KnCorpBaseService implements ICorpActivationMgmtService, ICorpService {
    private static final KnLogger knLogger = KnLogger.getLogger(KnActivationMgmtService.class);

    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnNormalizeImpl normalizer;
    private KnCorpActivationMgmtXDMDelegator activationMgmtDelegator;
    private KnAuditWriter audit;

    public KnActivationMgmtService(String validationConfigFile, String errorMapperConfigFile, String subErrorConfigFile,
                                   String custErrorConfigFile, String businessErrorConfigFile) {
        validator = KnCorpValidator.getInstance(validationConfigFile);
        errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        subErrorMapper = KnCorpServiceSubError.getInstance(subErrorConfigFile, businessErrorConfigFile);
        activationMgmtDelegator = new KnCorpActivationMgmtXDMDelegator(errorMapper);
        try {
            audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
            normalizer = KnNormalizeImpl.getInstance();
            knLogger.info("KnActivationMgmtService()", "Audit initialized - ", audit);
        } catch (KnNormException e) {
            knLogger.debug("KnActivationMgmtService()", "Normalisation Failure - ", e);
            //todo
        } catch (Exception e) {
            knLogger.fatal("KnActivationMgmtService()", "Unexpected Exception while initializing Service - ",
                    new KnException("", e.getMessage(), e));
        }
    }

    public void initialise() {
        //To change body of implemented methods use File | Settings | File Templates.
    }

    public ICorpResponseDTO generateActCode(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                            String corpId, String mdn, String lang, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "generateActCode(KnTransactionInfo, KnAuthInfo, String, String, String, KnInContextIdInfo)";
        knLogger.entry(methodName);
        knLogger.entry(transactionInfo.getTxnId());
        final String operation = "generateActCode";
        // Creating instance of req dto and setting subscriberMDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(mdn);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.generateActCode.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO actCodeResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            actCodeResponse = new KnJsonActCodeResponse();
        } else {
            actCodeResponse = new KnActCodeResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType =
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
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    + credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "mdn passed is  - ", KnGDPRTemplate.mdn(mdn));
            mdn = normalizer.normalizeMdn(mdn);
            knLogger.debug(methodName, "MDN after normalization - ", KnGDPRTemplate.mdn(mdn));
            inputMap.put(MDN, mdn);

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
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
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

                knLogger.debug(methodName, "Before call to the delegator to generateActCode.");
                actCodeResponse = activationMgmtDelegator.generateActCode(transactionInfo, authInfo, corpId, mdn, lang,
                        inContextIdInfo, hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to generateActCode.",
                        " Result Ontained i.e statusInfo - " + actCodeResponse);
                setServiceError(subErrorMapper, (KnStatusInfo) actCodeResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in generateActCode :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) actCodeResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", actCodeResponse);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in generateActCode :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) actCodeResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while generateActCode - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) actCodeResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) actCodeResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) actCodeResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return actCodeResponse;
    }

    public KnStatusInfo sendActivationMail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                           String corpId, String mdn, String firstName, String lastName, String activationCode,
                                           KnMailInfo mailInfo, KnInContextIdInfo inContextIdInfo, String parentId,
                                           String subsClientType, KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "sendActivationMail(KnTransactionInfo, KnAuthInfo, String, String, String, KnMailInfo, " +
                "KnInContextIdInfo, String, String)";
        knLogger.entry(methodName);
        final String operation = "sendActivationMail";
        // Creating instance of req dto and setting subscriberMDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(mdn);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.sendActivationMail.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatusInfo statusInfo = new KnStatusInfo();
        KnSaveActCodeRespDTO saveActCodeRespDTO = null;
        Map<String, Object> inputMap = new HashMap<String, Object>();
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
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    + credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "mdn passed is  - ", KnGDPRTemplate.mdn(mdn));
            if (mdn != null) {
                mdn = normalizer.normalizeMdn(mdn);
            }
            knLogger.debug(methodName, "MDN after normalization - ", KnGDPRTemplate.mdn(mdn));
            inputMap.put(MDN, mdn);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (isNullOrEmpty(activationCode)) {
                checkForNullOrEmpty(activationCode, INVALID_ACTIVATION_CODE, failureList, subErrorMapper);
            }
            if (isObjectNull(mailInfo)) {
                inputMap.put(EMAIL_TO, KnCorpServiceConstants.NULL);
            } else {
                inputMap.put(EMAIL_TO, mailInfo.getTo());
                if (mailInfo.getCc() != null && !mailInfo.getCc().isEmpty()) {
                    String[] cclist = mailInfo.getCc().split(DELIMITER_COMMA);
                    Collection<Map<String, String>> ccColl = new ArrayList<Map<String, String>>();
                    for (String email : cclist) {
                        Map<String, String> ccMap = new HashMap<String, String>();
                        ccMap.put(EMAIL_CC, email);
                        ccColl.add(ccMap);
                    }
                    inputMap.put(EMAIL_CC_LIST, ccColl);
                }
                if (mailInfo.getBcc() != null && !mailInfo.getBcc().isEmpty()) {
                    String[] bcclist = mailInfo.getBcc().split(DELIMITER_COMMA);
                    Collection<Map<String, String>> bccColl = new ArrayList<Map<String, String>>();
                    for (String email : bcclist) {
                        Map<String, String> bccMap = new HashMap<String, String>();
                        bccMap.put(EMAIL_BCC, email);
                        bccColl.add(bccMap);
                    }
                    inputMap.put(EMAIL_BCC_LIST, bccColl);
                }
                if (mailInfo.getFrom() != null) {
                    inputMap.put(EMAIL_FROM, mailInfo.getFrom());
                }
                /*inputMap.put(EMAIL_SUBJECT, mailInfo.getSubject());
                inputMap.put(EMAIL_BODY, mailInfo.getBody());*/
                if (mailInfo.getSubject() != null) {
                    checkForNullOrEmpty(mailInfo.getSubject(), INVALID_EMAIL_SUBJECT, failureList, subErrorMapper);
                }
                if (mailInfo.getBody() != null) {
                    checkForNullOrEmpty(mailInfo.getBody(), INVALID_EMAIL_BODY, failureList, subErrorMapper);
                }
                //inputMap.put("SUBJECT", mailInfo.getSubject());
                //inputMap.put("BODY", mailInfo.getBody());
            }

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
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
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
                    knLogger.debug(methodName, "Before call to the delegator to sendActivationMail.");
                    saveActCodeRespDTO = activationMgmtDelegator.sendActivationMail(transactionInfo, authInfo, corpId, mdn, mailInfo,
                            activationCode, inContextIdInfo, firstName, lastName, parentId, subsClientType, hierarchyInterfaceType);
                    statusInfo.setCode(saveActCodeRespDTO.getCode());
                    statusInfo.setMessage(saveActCodeRespDTO.getMessage());
                    statusInfo.setDetails(saveActCodeRespDTO.getDetails());
                    knLogger.debug(methodName, "After call to the delegator to sendActivationMail.",
                            " Result Ontained i.e statusInfo - " + statusInfo);
                    setServiceError(subErrorMapper, statusInfo);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                    setFailureListInStatus(statusInfo, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in sendActivationMail :", e);
                setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in sendActivationMail :", e);
                setServiceError(e.getErrorCode(), statusInfo, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while sendActivationMail - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, statusInfo, errorMapper);

        } finally {
            if (KnCorpServiceConstants.SUCCESS.equals(statusInfo.getCode())) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", statusInfo.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return statusInfo;
    }

    public ICorpResponseDTO getMailInfo(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                        KnStringArray mdnList, String countryCode, String lang, KnInContextIdInfo
                                                inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {

        final String methodName = "getMailInfo(KnTransactionInfo, KnAuthInfo, Collection<String>,KnInContextIdInfo)";
        knLogger.entry(methodName);
        final String operation = "getMailInfo";
        // Creating instance of req dto and setting subscriberMDN
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.getMailInfo.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO mailInfoResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            mailInfoResponse = new KnJsonMailInfoResponse();
        } else {
            mailInfoResponse = new KnMailInfoResponse();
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
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    + credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
			knLogger.debug(methodName, "mdnList passed is  - ",
					mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()));

            if (isObjectNull(mdnList) || isObjectNull(mdnList.getValue()) || mdnList.getValue().length <= 0) {
                KnFailure failure = formSubErrorForIds(EMPTY_MDN_LIST, subErrorMapper, null);
                failureList.add(failure);
            } else if (mdnList.getValue().length >= 2) {
                KnFailure failure = formSubErrorForIds(MULTIPLE_MDN_LIST, subErrorMapper, null);
                failureList.add(failure);
            }

            if (!isObjectNull(mdnList)) {
                knLogger.debug(methodName, "The modification of the subscribers contact list contains the new contact details - "
                        , KnGDPRTemplate.mdnArray(mdnList.getValue()));
                normalisedMdnListForValidation(MDN_LIST, mdnList.getValue(), inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
            }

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
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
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
                    mailInfoResponse = activationMgmtDelegator.getMailInfo(transactionInfo, authInfo, corpId, mdnList,
                            countryCode, lang, inContextIdInfo, hierarchyInterfaceType, intfType);

                    knLogger.debug(methodName, "After call to the delegator to getMailInfo.",
                            " Result Ontained i.e mailInfoResponse - " + mailInfoResponse);
                    setServiceError(subErrorMapper, (KnStatusInfo) mailInfoResponse);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) mailInfoResponse);
                    setFailureListInStatus((KnStatusInfo) mailInfoResponse, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getMailInfo :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) mailInfoResponse, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", mailInfoResponse);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getMailInfo :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) mailInfoResponse, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getMailInfo - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) mailInfoResponse, errorMapper);

        } finally {
            if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) mailInfoResponse).getCode())) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) mailInfoResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }

        return mailInfoResponse;
    }


    public ICorpResponseDTO generateActivationCodes(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                    KnStringArray mdnList, String countryCode, String lang,
                                                    KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "generateActivationCodes(KnTransactionInfo, KnAuthInfo, String, String, String, KnInContextIdInfo)";
        knLogger.entry(methodName);
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.generateActivationCodes.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO actCodeResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            actCodeResponse = new KnJsonActCodeListResponse();
        } else {
            actCodeResponse = new KnActCodeListResponse();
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
            String clientType = null;
            String protocolVersion = null;
            if (clientInfo != null) {
                clientType = clientInfo.getClientType();
                protocolVersion = clientInfo.getProtocolVersion();
            }
            inputMap.put(CLIENT_TYPE, clientType);
            inputMap.put(PROTOCOL_VERSION, protocolVersion);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    + credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            knLogger.debug(methodName, "mdnList passed is  - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()));

            if (isObjectNull(mdnList) || isObjectNull(mdnList.getValue()) || mdnList.getValue().length <= 0) {
                KnFailure failure = formSubErrorForIds(EMPTY_MDN_LIST, subErrorMapper, null);
                failureList.add(failure);
            }

            if (!isObjectNull(mdnList)) {
                knLogger.debug(methodName, "The modification of the subscribers contact list contains the new contact details - "
                        , KnGDPRTemplate.mdnArray(mdnList.getValue()));
                normalisedMdnListForValidation(MDN_LIST, mdnList.getValue(), inputMap, normalizer);
                knLogger.debug(methodName, "After Normalization. InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
                knLogger.debug(methodName, "Duplicate check for the mdnList - ", KnGDPRTemplate.mdnArray(mdnList.getValue()));
                checkDuplicate(mdnList.getValue(), DUPLICATE_MDN_LIST_IDS, failureList, subErrorMapper);
            }
            knLogger.debug(methodName, "MDN after normalization - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnArray(mdnList.getValue()));
//            inputMap.put(MDN_LIST, mdnList);
            knLogger.debug(methodName, "After Normalization.---- InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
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
                    if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue())) &&
                            (inContextIdList.getValue().length) > 0) {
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
                    knLogger.debug(methodName, "Before call to the delegator to generateActivationCodes.");
                    actCodeResponse = activationMgmtDelegator.generateActivationCodes(transactionInfo, authInfo, corpId,
                            mdnList, countryCode, lang, inContextIdInfo, hierarchyInterfaceType, intfType);
                    knLogger.debug(methodName, "After call to the delegator to generateActivationCodes.",
                            " Result Ontained i.e statusInfo - " + actCodeResponse);

                    setServiceError(subErrorMapper, (KnStatusInfo) actCodeResponse);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) actCodeResponse);
                    setFailureListInStatus((KnStatusInfo) actCodeResponse, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in generateActivationCodes :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) actCodeResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", actCodeResponse);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in generateActivationCodes :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) actCodeResponse, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while generateActivationCodes - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) actCodeResponse, errorMapper);

        } finally {
            if (((KnStatusInfo) actCodeResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) actCodeResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return actCodeResponse;
    }
}
