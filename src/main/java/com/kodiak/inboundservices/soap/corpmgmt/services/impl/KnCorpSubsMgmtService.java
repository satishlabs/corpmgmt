/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.commdto.common.KnJsonClientSettings;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnConstants.HIERARCHY_TYPE;
import com.kodiak.common.resources.KnConstants.SOFTWARE_PKG;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAddlTalkGroup;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAddlTalkGroups;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnClientInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCredentialInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnEmergencyDestination;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnEmergencyDestinationAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnFailure;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnMcsIds;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSubsEmergencyAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSubsProperty;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnSwitchSubsDetails;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTargetMdnPermList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnAuthorizedMdnListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnCorpSubsUserProfileResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnEmergencyAttributesResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGetActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubsDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnTargetPermissionsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnTempPasswordResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnUserEmergDestReponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegatorUtil;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpSubsMgmtXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonAuthorizedMdnListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorpSubsUserProfileResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonEmergencyAttributesResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetSubscrClientSettingsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSubsDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonTargetPermissionsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonTempPasswordResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonUserEmergDestReponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpService;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpSubsMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnCorpActivationService;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnCorpSubsMgmtTTROService;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnCorpSubscrProfileTTROService;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceSubError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpValidationException;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpValidator;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.microservices.platform.normalization.KnNormException;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.checkDupilcateBetweenList;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.checkDuplicate;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.checkForNullOrEmpty;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.checkStrExistsInList;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.convertTargetListToStringToArray;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formInputValidationErrorStatusInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.formSubErrorForIds;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.getIdsForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isNullOrEmpty;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.normalisedMdnListForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.normalisedMdnListInTargetListForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setFailureListInStatus;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setInContextIdListIntoMapForValidation;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.setServiceError;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ADDED_ADDITIONAL_TALK_GROUPS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ADDED_CHANNEL_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ADDED_GROUP_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ADDED_ZONE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ADDED_ZONE_NAME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ALIAS_MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.APPLICATION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.APP_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CHANNEL_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CLIENT_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CLONING_BITSET;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CORPID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DELIMITER_COMMA;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DISPATCH_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DULPICATE_TARGET_MDN_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DUPLICATES_ACCROSS_MDNS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DUPLICATE_ACCROSS_ZONE_CHANNEL_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DUPLICATE_DESTINATIONS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DUPLICATE_GROUP_IDS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DUPLICATE_MDN_LIST_IDS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.DUPLICATE_PRIORITY_ACCROSS_GROUP;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_ADDRESS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_BCC;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_BCC_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_CC;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_CC_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_FROM;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMAIL_TO;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_CALL_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_CANCEL_PERMISSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_CONFIG_TIMER;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_DESTINATIONS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_DESTINATION_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_INITIATE_DISABLED;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_INITIATE_PERMISSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_LMR_BEHAVUOR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_ORIGINATOR_BITSET;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_PRIMARY_DESTINATION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_SECONDARY_DESTINATION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMERGENCY_TERMINATOR_BITSET;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_EMERGENCY_DEST_ATTRIBUTES;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_EMERGENCY_MDN_ATTRIBUTES;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_MDN_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_REQUEST_INPUT_MODIFY_EXT;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_REQUEST_PARAMS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_SUBSCRIBER_PROPERTIES;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.EMPTY_TARGET_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ENABLE_PTT_RADIO;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_INVALID_REQUEST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.FROM_MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GROUP_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GROUP_IDS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_LIST_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.INPUT_MISSING;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.INVALID_EMAIL_BODY;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.INVALID_EMAIL_SUBJECT;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MARK_LIST_SIZE_EXCEEDED;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MASTERLIST_VERSIONID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MCDATA_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MCPTT_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MCS_IDS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MCVIDEO_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MC_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MDN_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.MODE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ONE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.PROTOCOL_VERSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.RECORDING_STATUS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SEND_ACCOUNT_MAIL;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SERVICE_AUTH_STATUS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SUBSCRIBER_EXISTS_IN_DEST_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SUBSCRIBER_EXISTS_IN_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SUBSCRIBER_MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SUBSCRIBER_PROPERTIES;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SUBSCRIPTION_TYPE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SUBS_NAME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.SWITCH_SUBS_DETAILS;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.TMP_PWD;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.TMP_PWD_MODE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.TO_MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.TRANSACTION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.USER_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.VERSION_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ZONE_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ZONE_NAME;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.service.KnCorpSubClientSettingsService;


/**
 * Created by schandra on 08-11-2016.
 */
public class KnCorpSubsMgmtService extends KnCorpBaseService implements ICorpSubsMgmtService, ICorpService{

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubsMgmtService.class);

    private KnCorpValidator validator;
    private KnCorpServiceError errorMapper;
    private KnCorpServiceSubError subErrorMapper;
    private KnAuditWriter audit;
    private static String REQUEST_TIME_OUT = "-24003";
    private KnNormalizeImpl normalizer;
    private KnCorpSubsMgmtXDMDelegator subsMgmtDelegator;

    private KnCorpSubsMgmtService corpSubsMgmtService;

    private final KnCorpSubsMgmtTTROService corpSubsMgmtTTROService;

    @Autowired
    private KnCorpActivationService knCorpActivationService;

    @Autowired
    private KnCorpSubClientSettingsService knCorpSubClientSettingsService;

    private KnCorpSubscrProfileTTROService knCorpSubProfileTTROService;

    private KnCorpDelegatorUtil util;

    public static int counter = 0;

    public KnCorpSubsMgmtService(String validationConfigFile, String errorMapperConfigFile, String subErrorMapperConfigFile,
                                 String custErrorConfigFile, String businessErrorConfigFile) {
        validator = KnCorpValidator.getInstance(validationConfigFile);
        errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
        subErrorMapper = KnCorpServiceSubError.getInstance(subErrorMapperConfigFile, businessErrorConfigFile);
        subsMgmtDelegator = new KnCorpSubsMgmtXDMDelegator(errorMapper);
        util = new KnCorpDelegatorUtil(errorMapper);
        //audit = KnAuditHelper.getAuditLogger("4041");
        audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
        try {
            corpSubsMgmtTTROService = ApplicationContextProvider.getApplicationContext().getBean(KnCorpSubsMgmtTTROService.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get KnCorpSubsMgmtTTROService bean", e);
        }
        try {
            normalizer = KnNormalizeImpl.getInstance();
        } catch (KnNormException e) {
            knLogger.fatal("KnCorpSubsMgmtService()", "Normalisation Failure - ", e);
        }
        knLogger.debug("KnCorpSubsMgmtService()", "Audit initialized - ", audit);
    }

    @Override
    public void initialise() {

    }

    @Override
    public ICorpResponseDTO getActivationCode(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                              String corpId, KnInContextIdInfo inContextIdInfo, KnStringArray mdnList,
                                              KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getActivationCode(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, KnStringArray)";
        knLogger.info(methodName);
        final String operation = "getActivationCodes";
        // Creating instance of req dto and setting corpId.
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getActivationCode.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUBSCR_ACT_CODE_REQ);
        ICorpResponseDTO actCodeResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            actCodeResponse = new KnJsonGetActCodeListResponse();
        } else {
            actCodeResponse = new KnGetActCodeListResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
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
                    if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) && KnDbManager.isDbAccessible()) {
                        try {
                            knCorpActivationService = ApplicationContextProvider.getApplicationContext().getBean(KnCorpActivationService.class);
                        } catch (Exception e) {
                            throw new RuntimeException("Failed to get KnCorpActivationService bean", e);
                        }
                        actCodeResponse = knCorpActivationService.getActivationCode(transactionInfo, authInfo, corpId, inContextIdInfo,
                                mdnList, util);
                    } else {
                        actCodeResponse = subsMgmtDelegator.getActivationCode(transactionInfo, authInfo, corpId, inContextIdInfo,
                                mdnList, intfType);
                    }
                    knLogger.debug(methodName, "After call to the delegator to generateActivationCodes.",
                            " Result Ontained i.e statusInfo - " + actCodeResponse);
                    if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) actCodeResponse).getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUBSCR_ACT_CODE_SUCC_RESP);
                    }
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

    @Override
    public ICorpResponseDTO getSubscriberDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                                 String userId, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getSubscriberDetails(KnTransactionInfo, KnAuthInfo, String,String, String, KnInContextIdInfo, String)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(subscriberMdn));
        final String operation = "getSubscriberDetails";
        // Creating instance of req dto and setting corpId, subscriberMdn,aliasMdn,userId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setAliasMDN(aliasMdn);
        reqDTO.setUserID(userId);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getSubscriberDetails.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUBSCR_DETAILS_REQ);
        ICorpResponseDTO subsDetailsResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            subsDetailsResponse = new KnJsonSubsDetailsResponse();
        } else {
            subsDetailsResponse = new KnSubsDetailsResponse();
        }

        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }

            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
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

            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                if (!isNullOrEmpty(subscriberMdn)) {
                    subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                }
                knLogger.debug(methodName, "Normalise the Alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
                if (!isNullOrEmpty(aliasMdn)) {
                    aliasMdn = normalizer.normalizeMdn(aliasMdn);
                }
            }

            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Normalized the alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
            if (!isObjectNull(subscriberMdn)) inputMap.put(MDN, subscriberMdn);
            if (!isObjectNull(aliasMdn)) inputMap.put(ALIAS_MDN, aliasMdn);
            if (!isObjectNull(userId)) inputMap.put(USER_ID, userId);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (subscriberMdn == null && aliasMdn == null && userId == null) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(INPUT_MISSING);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_INPUT_MODIFY_EXT, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            inputMap.put(CORPID, corpId);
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
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                if (failureList.isEmpty()) {
                    // TODO AUthzed call to util method
                    knLogger.debug(methodName, "Before call to the delegator to getSubscriberDetails.");
                    if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) &&
                            KnDbManager.isDbAccessible() &&
                            KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                        //TTRO path
                        knLogger.info(methodName, "Calling TTRO Service to get Subscriber Details");
                        subsDetailsResponse = corpSubsMgmtTTROService.getSubscriberDetail(transactionInfo, authInfo, corpId, inContextIdInfo,
                                subscriberMdn, aliasMdn, userId, intfType);
                    } else {
                        //XDM path
                        knLogger.info(methodName, "Calling XDM Service to get Subscriber Details");
                        subsDetailsResponse = subsMgmtDelegator.getSubscriberDetails(transactionInfo, authInfo, corpId, inContextIdInfo,
                                subscriberMdn, aliasMdn, userId, intfType);
                    }
                    knLogger.info(methodName, "After call to the delegator to getSubscriberDetails.", "" +
                            " Result Obtained i.e statusInfo - ", subsDetailsResponse);
                    if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) subsDetailsResponse).getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_SUBSCR_DETAILS_SUCC_RESP);
                    }
                    setServiceError(subErrorMapper, (KnStatusInfo) subsDetailsResponse);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) subsDetailsResponse);
                    setFailureListInStatus((KnStatusInfo) subsDetailsResponse, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubscriberDetails :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) subsDetailsResponse, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", subsDetailsResponse);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubscriberDetails :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) subsDetailsResponse, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifySubscFeature - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) subsDetailsResponse, errorMapper);
        } finally {
            if (((KnStatusInfo) subsDetailsResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) subsDetailsResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return subsDetailsResponse;
    }

    public KnStatusInfo switchConvergedClient(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                              KnInContextIdInfo inContextIdInfo, KnSwitchSubsDetails subsDetails, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "switchConvergedClient()";
        knLogger.info(methodName, "Entry point");
        final String operation = "switchConvergedClient";
        // Creating instance of req dto and setting corpId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setSubscriberMDN(subsDetails.getMdn());
        reqDTO.setEnablePttRadio(subsDetails.getEnablePttRadio());
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.switchConvergedClient.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_CLIENTTYPE_REQ);
        KnStatusInfo resp = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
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
            knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - ", credentialInfo);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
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
                        String masterListVersionId = txnInfo.getMasterListVersionId();
                        knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
                        inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
                    }
                }
            }
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (!isObjectNull(subsDetails)) {
                String radioPTT = subsDetails.getEnablePttRadio();
                String subscriberMdn = subsDetails.getMdn();
                knLogger.debug(methodName, "subsDetails - ", subsDetails);
                if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                    subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                }
                knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
                inputMap.put(ENABLE_PTT_RADIO, radioPTT);
                subsDetails.setMdn(subscriberMdn);
            } else {
                knLogger.debug(methodName, "Subscriber Details in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(SWITCH_SUBS_DETAILS);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));

            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");
            if (failureList.isEmpty()) {
                knLogger.debug(methodName, "Before call to the delegator.");
                resp = subsMgmtDelegator.switchConvergedClient(txnInfo, corpId, inContextIdInfo, subsDetails, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator.", " Result Ontained i.e groupList - ", resp);
                setServiceError(subErrorMapper, resp);
            } else {
                formInputValidationErrorStatusInfo(errorMapper, resp);
                setFailureListInStatus(resp, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured :", e);
            setServiceError(e, errorMapper, subErrorMapper, resp, null);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", resp);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured :", e);
            setServiceError(e.getErrorCode(), resp, errorMapper);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, resp, errorMapper);
        } finally {
            if (KnCorpServiceConstants.SUCCESS.equals(resp.getCode())) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_CLIENTTYPE_SUCC_RESP);

            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", resp.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return resp;
    }

    @Override
    public KnStatusInfo updateCorpSubscriber(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                             String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                             KnSubsProperty subsProperty, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "updateCorpSubscriber(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, KnSubsProperty)";
        knLogger.info(methodName);
        // Creating instance of req dto and setting corpId, subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        KnCorpServiceCommonUtil.auditRequest(reqDTO, null, subsProperty);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.updateCorpSubscriber.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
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

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug(methodName, "After Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            boolean subscriberProperties = false;
            if (!isObjectNull(subsProperty)) {
                String subscriptionType = subsProperty.getSubscriptionType();
                String subscriptionName = subsProperty.getSubscriberName();
                String subscriptionEmail = subsProperty.getEmail();
                String dispatchType = subsProperty.getDispatchType();
                String userId = subsProperty.getUserId();
                String serviceAuthStatus = subsProperty.getServiceAuthStatus();
                String aliasMdn = subsProperty.getAliasMdn();
                String tmpPwdMode = subsProperty.getTmpPwdMode();
                String sendAccountMail = null;
                if (null != subsProperty.getSendAccountMail()) {
                    sendAccountMail = subsProperty.getSendAccountMail();
                } else {
                    //setting the default value as 1
                    sendAccountMail = ONE;
                    subsProperty.setSendAccountMail(sendAccountMail);
                }
                if (!isObjectNull(subscriptionType)) {
                    subscriberProperties = true;
                    inputMap.put(SUBSCRIPTION_TYPE, subscriptionType);
                }
                if (!isObjectNull(subscriptionName)) {
                    subscriberProperties = true;
                    inputMap.put(SUBS_NAME, subscriptionName);
                }
                if (!isNullOrEmpty(subscriptionEmail)) {
                    inputMap.put(EMAIL_ADDRESS, subscriptionEmail);
                }
                if (!isObjectNull(dispatchType)) {
                    subscriberProperties = true;
                    inputMap.put(DISPATCH_TYPE, dispatchType);
                }
                if (!isNullOrEmpty(userId)) {
                    subscriberProperties = true;
                    inputMap.put(USER_ID, userId);
                }
                if (!isObjectNull(serviceAuthStatus)) {
                    subscriberProperties = true;
                    inputMap.put(SERVICE_AUTH_STATUS, serviceAuthStatus);
                }

                if (!isObjectNull(normalizer) && !isNullOrEmpty(aliasMdn)) {
                    knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(aliasMdn));
                    aliasMdn = normalizer.normalizeMdn(aliasMdn);
                    subsProperty.setAliasMdn(aliasMdn);
                    knLogger.debug(methodName, "After Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(aliasMdn));
                    inputMap.put(ALIAS_MDN, aliasMdn);
                }
                knLogger.debug(methodName, "Normalized the aliasMdn mdn - ", KnGDPRTemplate.mdn(aliasMdn));
                if (tmpPwdMode != null) inputMap.put(TMP_PWD_MODE, tmpPwdMode);
                if (sendAccountMail != null) inputMap.put(SEND_ACCOUNT_MAIL, sendAccountMail);

                if (!subscriberProperties && isObjectNull(subscriptionEmail) && isObjectNull(aliasMdn) && isObjectNull(userId)) {
                    knLogger.debug(methodName, "Subscriber property in the request is empty");
                    Collection<String> inputParameters = new ArrayList<String>();
                    inputParameters.add(SUBSCRIBER_PROPERTIES);
                    KnFailure failure = formSubErrorForIds(EMPTY_SUBSCRIBER_PROPERTIES, subErrorMapper, inputParameters);
                    failureList.add(failure);
                }
            } else {
                knLogger.debug(methodName, "Subscriber property in the request is NUll");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(SUBSCRIBER_PROPERTIES);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }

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
                knLogger.debug(methodName, "Before call to the delegator to modifyCorpSubscription.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.updateCorpSubscriber(transactionInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, subsProperty, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                            " Result Ontained i.e statusInfo - " + response);
                    if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_SUCC_RESP);
                    }
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifyCorpSubscription :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyCorpSubscription :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyCorpSubscription - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public ICorpResponseDTO getCorpSubsUserProfile(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                   String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                   String userId, String aliasMdn, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getCorpSubsUserProfile(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, String)";
        knLogger.info(methodName);
        final String operation = "getCorpSubsUserProfile";
        // Creating instance of req dto and setting corpId,subscriberMdn,userId,aliasMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setAliasMDN(aliasMdn);
        reqDTO.setUserID(userId);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getCorpSubsUserProfile.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILE_REQ);
        ICorpResponseDTO response;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            response = new KnJsonCorpSubsUserProfileResponse();
        } else {
            response = new KnCorpSubsUserProfileResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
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
            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                if (!isNullOrEmpty(subscriberMdn)) {
                    subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                }
                knLogger.debug(methodName, "Normalise the Alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
                if (!isNullOrEmpty(aliasMdn)) {
                    aliasMdn = normalizer.normalizeMdn(aliasMdn);
                }
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Normalized the alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
            if (!isObjectNull(subscriberMdn)) inputMap.put(MDN, subscriberMdn);
            if (!isObjectNull(aliasMdn)) inputMap.put(ALIAS_MDN, aliasMdn);
            if (!isObjectNull(userId)) inputMap.put(USER_ID, userId);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (subscriberMdn == null && aliasMdn == null && userId == null) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(INPUT_MISSING);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_INPUT_MODIFY_EXT, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            inputMap.put(CORPID, corpId);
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
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator to getCorpSubsUserProfile.");
                if (failureList.isEmpty()) {
                    counter++;
                    if (/*KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) &&
                            KnDbManager.isDbAccessible() &&
                            KnConstants.INTERFACE_TYPE.CORP_REST == intfType*/ counter % 2 == 0) {
                        //TTRO path
                        knLogger.info(methodName, "Calling TTRO Service for getCorpSubsUserProfile");
                        response = corpSubsMgmtTTROService.getCorpSubsUserProfile(transactionInfo, authInfo, corpId, inContextIdInfo,
                                subscriberMdn, userId, aliasMdn, hierarchyInterfaceType, intfType);
                    } else {
                        //XDM path
                        knLogger.info(methodName, "Calling XDM Service to get getCorpSubsUserProfile");
                        response = subsMgmtDelegator.getCorpSubsUserProfile(transactionInfo, authInfo, corpId, inContextIdInfo,
                                subscriberMdn, userId, aliasMdn, hierarchyInterfaceType, intfType);
                        knLogger.debug(methodName, "After call to the delegator to getCorpSubsUserProfile.",
                                " Result Ontained i.e statusInfo - " + response);
                    }

                    if (KnCorpServiceConstants.SUCCESS.equals(((KnStatusInfo) response).getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_USER_PROFILE_SUCC_RESP);
                    }
                    setServiceError(subErrorMapper, (KnStatusInfo) response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                    setFailureListInStatus((KnStatusInfo) response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getCorpSubsUserProfile :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getCorpSubsUserProfile :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getCorpSubsUserProfile - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) response, errorMapper);

        } finally {
            if (((KnStatusInfo) response).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) response).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public KnStatusInfo resetCorpSubsUserPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                  String corpId, KnInContextIdInfo inContextIdInfo, String appId, String userId,
                                                  KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "resetCorpSubsUserPassword(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, String)";
        knLogger.info(methodName);
        final String operation = "resetCorpSubsUserPassword";
        // Creating instance of req dto and setting corpId,appId,userId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setAppId(appId);
        reqDTO.setUserID(userId);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.resetCorpSubsUserPassword.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_RESET_USER_PASSWORD_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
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
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            inputMap.put(APP_ID, appId);
            inputMap.put(USER_ID, userId);
            knLogger.debug(methodName, "---- InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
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
                knLogger.debug(methodName, "Before call to the delegator to resetCorpSubsUserPassword.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.resetCorpSubsUserPassword(transactionInfo, authInfo, corpId, inContextIdInfo,
                            appId, userId, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to resetCorpSubsUserPassword.",
                            " Result Ontained i.e statusInfo - " + response);
                    if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_RESET_USER_PASSWORD_SUCC_RESP);
                    }
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in resetCorpSubsUserPassword :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in resetCorpSubsUserPassword :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while resetCorpSubsUserPassword - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public KnStatusInfo resendCorpSubsVerificationEmail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                        String corpId, KnInContextIdInfo inContextIdInfo, String appId,
                                                        String userId, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "resendCorpSubsVerificationEmail(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, String)";
        knLogger.info(methodName);
        final String operation = "resendCorpSubsVerificationEmail";
        // Creating instance of req dto and setting corpId,appId,userId
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setAppId(appId);
        reqDTO.setUserID(userId);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.resendCorpSubsVerificationEmail.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_RESEND_ACT_MAIL_LINK_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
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
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            inputMap.put(APP_ID, appId);
            inputMap.put(USER_ID, userId);
            knLogger.debug(methodName, "---- InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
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
                knLogger.debug(methodName, "Before call to the delegator to resendCorpSubsVerificationEmail.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.resendCorpSubsVerificationEmail(transactionInfo, authInfo, corpId, inContextIdInfo,
                            appId, userId, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to resendCorpSubsVerificationEmail.",
                            " Result Ontained i.e statusInfo - " + response);
                    if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_RESEND_ACT_MAIL_LINK_SUCC_RESP);
                    }
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in resendCorpSubsVerificationEmail :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in resendCorpSubsVerificationEmail :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while resendCorpSubsVerificationEmail - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public KnStatusInfo forceSync(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                  KnInContextIdInfo inContextIdInfo,
                                  String subscriberMdn, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "forceSync(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, String, String)";
        knLogger.info(methodName);
        final String operation = "forceSync";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.forceSync.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_WS_CSR_NUMB_OF_FORCESYNC_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug(methodName, "After Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "---- InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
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
                knLogger.debug(methodName, "Before call to the delegator to resendCorpSubsVerificationEmail.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.forceSync(transactionInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to resendCorpSubsVerificationEmail.",
                            " Result Ontained i.e statusInfo - " + response);
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in resendCorpSubsVerificationEmail :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in resendCorpSubsVerificationEmail :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while resendCorpSubsVerificationEmail - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_WS_CSR_NUMB_OF_SUCCESSFUL_FORCESYNC);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_WS_CSR_NUMB_OF_FAILED_FORCESYNC);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    //@SuppressWarnings("unchecked")
    public KnStatusInfo setTargetPermissions(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                             String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                             KnTargetMdnPermList targetMdnPermList, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "setTargetPermissions(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, KnTargetMdnPermissionsList, String)";
        knLogger.info(methodName);
        final String operation = "setTargetPermissions";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.setTargetPermissions.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_SET_MCPTT_PERMISSION_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug(methodName, "After Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            knLogger.debug(methodName, "Target Member MCPTT Permission list: ", targetMdnPermList);
            normalisedMdnListInTargetListForValidation(MDN_LIST, targetMdnPermList, inputMap, normalizer, failureList, subErrorMapper);
            //noinspection unchecked
            if (isObjectNull(targetMdnPermList) || (isObjectNull(targetMdnPermList.getTargetMdnPerms()) || targetMdnPermList.getTargetMdnPerms().length <= 0)) {
                KnFailure failure = formSubErrorForIds(EMPTY_TARGET_LIST, subErrorMapper, null);
                failureList.add(failure);
            }
            //Check for duplicates values passed in the request.
            knLogger.debug(methodName, "Duplicate check for the targetList - ", targetMdnPermList);
            //Duplicate of mdn passed to be added
            String[] contacts = convertTargetListToStringToArray(targetMdnPermList);
            checkDuplicate(contacts, DULPICATE_TARGET_MDN_LIST, failureList, subErrorMapper);
            Collection<String[]> strMdnList = new ArrayList<String[]>();
            strMdnList.add(contacts);
            if (!isObjectNull(strMdnList)) {
                knLogger.debug(methodName, "Before checkStrExistsInList for checking Subscriber is present in any Mdn List passed.");
                checkStrExistsInList(SUBSCRIBER_EXISTS_IN_LIST, failureList, subErrorMapper, subscriberMdn, strMdnList);
                knLogger.debug(methodName, "After checkStrExistsInList.");

                knLogger.debug(methodName, "Before checkDupilcateBetweenList for checking Duplicates between any Mdn List passed.");
                checkDupilcateBetweenList(DUPLICATES_ACCROSS_MDNS, failureList, subErrorMapper, strMdnList);
                knLogger.debug(methodName, "After checkDupilcateBetweenList.");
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
                knLogger.debug(methodName, "Before call to the delegator to setTargetPermissions.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.setTargetPermissions(transactionInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, targetMdnPermList, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to setTargetPermissions.",
                            " Result Ontained i.e statusInfo - " + response);
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in setTargetPermissions :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in setTargetPermissions :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while setTargetPermissions - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_SET_MCPTT_PERMISSION_REQ_SUCC);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public ICorpResponseDTO getTargetPermissions(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                 String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                 KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getTargetPermissions(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo,String)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(subscriberMdn));
        final String operation = "getTargetPermissions";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getTargetPermissions.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_MCPTT_PERMISSION_REQ);
        ICorpResponseDTO authUserPermList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            authUserPermList = new KnJsonTargetPermissionsResponse();
        } else {
            authUserPermList = new KnTargetPermissionsResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }

            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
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

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));

            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            inputMap.put(CORPID, corpId);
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
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));

            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");

                knLogger.debug(methodName, "Before call to the delegator to getTargetPermissions.");
                authUserPermList = subsMgmtDelegator.getTargetPermissions(transactionInfo, authInfo, corpId, inContextIdInfo,
                        subscriberMdn, hierarchyInterfaceType, intfType);
                knLogger.info(methodName, "After call to the delegator to getTargetPermissions.", " Result Obtained i.e statusInfo - ", authUserPermList);
                setServiceError(subErrorMapper, (KnStatusInfo) authUserPermList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getTargetPermissions :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) authUserPermList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", authUserPermList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getTargetPermissions :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) authUserPermList, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getTargetPermissions - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) authUserPermList, errorMapper);

        } finally {
            if (((KnStatusInfo) authUserPermList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_MCPTT_PERMISSION_REQ_SUCC);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) authUserPermList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return authUserPermList;
    }

    @Override
    public ICorpResponseDTO getAuthorizedMdnList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getAuthorizedMdnList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo,String)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(subscriberMdn));
        final String operation = "getAuthorizedMdnList";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getAuthorizedMdnList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_AUTHORIZED_USER_LIST_REQ);
        ICorpResponseDTO authMdnList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            authMdnList = new KnJsonAuthorizedMdnListResponse();
        } else {
            authMdnList = new KnAuthorizedMdnListResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }

            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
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

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            inputMap.put(CORPID, corpId);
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
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator to getAuthorizedMdnList.");
                authMdnList = subsMgmtDelegator.getAuthorizedMdnList(transactionInfo, authInfo, corpId, inContextIdInfo,
                        subscriberMdn, hierarchyInterfaceType, intfType);
                knLogger.info(methodName, "After call to the delegator to getAuthorizedMdnList.", " Result Obtained i.e statusInfo - ", authMdnList);
                setServiceError(subErrorMapper, (KnStatusInfo) authMdnList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getAuthorizedMdnList :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) authMdnList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", authMdnList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getAuthorizedMdnList :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) authMdnList, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getAuthorizedMdnList - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) authMdnList, errorMapper);

        } finally {
            if (((KnStatusInfo) authMdnList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_AUTHORIZED_USER_LIST_REQ_SUCC);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) authMdnList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return authMdnList;
    }

    @Override
    public KnStatusInfo setEmergencyAttributes(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                               KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                               KnSubsEmergencyAttributes subsEmergencyAttributes, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "setEmergencyAttributes(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, KnSubsEmergencyAttributesDTO, String)";
        knLogger.info(methodName);
        final String operation = "setEmergencyAttributes";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.setEmergencyAttributes.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_SET_EMERGENCY_ATTRIBUTES_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug(methodName, "After Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (isObjectNull(subsEmergencyAttributes)) {
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(EMPTY_EMERGENCY_MDN_ATTRIBUTES);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            } else {
                if (!EMERGENCY_INITIATE_DISABLED.equals(subsEmergencyAttributes.getEmergInitPermission())) {
                    if (!isObjectNull(subsEmergencyAttributes.getEmergDestAttributes())) {
                        KnEmergencyDestinationAttributes emergencyDestinationAttributes = subsEmergencyAttributes.getEmergDestAttributes();
                        inputMap.put(EMERGENCY_DESTINATION_TYPE, emergencyDestinationAttributes.getEmergDestType());
                        if (!isObjectNull(emergencyDestinationAttributes.getEmergDestination())) {
                            String[] destinations = new String[2];
                            int i = 0;
                            KnEmergencyDestination emergencyDestination = emergencyDestinationAttributes.getEmergDestination();
                            if (!isObjectNull(emergencyDestination.getPriDestination())) {
                                inputMap.put(EMERGENCY_PRIMARY_DESTINATION, emergencyDestination.getPriDestination());
                                if (!emergencyDestination.getPriDestination().isEmpty()) {
                                    destinations[i] = emergencyDestination.getPriDestination().trim();
                                }
                                i++;
                            }
                            if (!isObjectNull(emergencyDestination.getSecDestination())) {
                                inputMap.put(EMERGENCY_SECONDARY_DESTINATION, emergencyDestination.getSecDestination());
                                if (!emergencyDestination.getSecDestination().isEmpty()) {
                                    destinations[i] = emergencyDestination.getSecDestination().trim();
                                }
                            }
                            Collection<String[]> strMdnList = new ArrayList<String[]>();
                            if (!isObjectNull(destinations)) {
                                strMdnList.add(destinations);
                            }
                            checkDuplicate(destinations, DUPLICATE_DESTINATIONS, failureList, subErrorMapper);
                            checkStrExistsInList(SUBSCRIBER_EXISTS_IN_DEST_LIST, failureList, subErrorMapper, subscriberMdn, strMdnList);
                        }
                    } else {
                        Collection<String> inputParameters = new ArrayList<String>();
                        inputParameters.add(EMPTY_EMERGENCY_DEST_ATTRIBUTES);
                        KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                        failureList.add(failure);
                    }
                }
                if (!isObjectNull(subsEmergencyAttributes.getEmergInitPermission())) {
                    inputMap.put(EMERGENCY_INITIATE_PERMISSION, subsEmergencyAttributes.getEmergInitPermission());
                }
                if (!isObjectNull(subsEmergencyAttributes.getEmergOriginBitSet())) {
                    inputMap.put(EMERGENCY_ORIGINATOR_BITSET, subsEmergencyAttributes.getEmergOriginBitSet());
                }
                if (!isObjectNull(subsEmergencyAttributes.getEmergTermBitSet())) {
                    inputMap.put(EMERGENCY_TERMINATOR_BITSET, subsEmergencyAttributes.getEmergTermBitSet());
                }
                if (!isObjectNull(subsEmergencyAttributes.getEmergLMRBehavior())) {
                    inputMap.put(EMERGENCY_LMR_BEHAVUOR, subsEmergencyAttributes.getEmergLMRBehavior());
                }
                if (!isObjectNull(subsEmergencyAttributes.getEmergConfigTimer())) {
                    inputMap.put(EMERGENCY_CONFIG_TIMER, subsEmergencyAttributes.getEmergConfigTimer());
                }
                if (!EMERGENCY_INITIATE_DISABLED.equals(subsEmergencyAttributes.getEmergInitPermission())) {
                    inputMap.put(EMERGENCY_CALL_TYPE, subsEmergencyAttributes.getEmergCallType());
                    inputMap.put(EMERGENCY_CANCEL_PERMISSION, subsEmergencyAttributes.getEmergCancelPermission());
                }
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
                knLogger.debug(methodName, "Before call to the delegator to setEmergencyAttributes.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.setEmergencyAttributes(transactionInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, subsEmergencyAttributes, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to setEmergencyAttributes.",
                            " Result Ontained i.e statusInfo - " + response);
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in setEmergencyAttributes :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in setEmergencyAttributes :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while setEmergencyAttributes - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_SET_EMERGENCY_ATTRIBUTES_REQ_SUCC);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public ICorpResponseDTO getEmergencyAttributes(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                   KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getEmergencyAttributes(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo,String)";
        knLogger.entry(methodName, "corpId", corpId, "subscriberMdn", KnGDPRTemplate.mdn(subscriberMdn));
        final String operation = "getEmergencyAttributes";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getEmergencyAttributes.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_EMERGENCY_ATTRIBUTES_REQ);
        ICorpResponseDTO emergencyAttributes;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            emergencyAttributes = new KnJsonEmergencyAttributesResponse();
        } else {
            emergencyAttributes = new KnEmergencyAttributesResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }

            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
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

            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            inputMap.put(CORPID, corpId);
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
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator to getEmergencyAttributes.");
                if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) &&
                        KnDbManager.isDbAccessible() && KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
                    knLogger.info(methodName, "calling TTRO method as CorpSoapGetApiOptimization is enabled");
                    knCorpSubProfileTTROService = ApplicationContextProvider.getApplicationContext().getBean(KnCorpSubscrProfileTTROService.class);
                    emergencyAttributes = knCorpSubProfileTTROService.getSubsEmergencyAttributes(corpId, subscriberMdn);
                } else {
                    knLogger.info(methodName, "CorpSoapGetApiOptimization is not enabled so calling XDM method");
                    emergencyAttributes = subsMgmtDelegator.getEmergencyAttributes(transactionInfo, authInfo, corpId, inContextIdInfo, subscriberMdn, hierarchyInterfaceType, intfType);
                }
                knLogger.info(methodName, "After call to the delegator to getEmergencyAttributes.", " Result Obtained i.e statusInfo - ", emergencyAttributes);
                setServiceError(subErrorMapper, (KnStatusInfo) emergencyAttributes);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getEmergencyAttributes :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) emergencyAttributes, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", emergencyAttributes);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getEmergencyAttributes :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) emergencyAttributes, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getEmergencyAttributes - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) emergencyAttributes, errorMapper);
        } finally {
            if (((KnStatusInfo) emergencyAttributes).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_GET_EMERGENCY_ATTRIBUTES_REQ_SUCC);
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) emergencyAttributes).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return emergencyAttributes;
    }

/*    @Override
    public KnStatusInfo updateSubsAliasEntities(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                KnSubsAliasEntities subsAliasEntities, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "updateSubsAliasEntities(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, KnSubsAliasEntities)";
        knLogger.info( methodName );
        final String operation = "updateSubsAliasEntities";
        audit.writeAuditMessage(transactionInfo.getTxnId(), operation, KnAuditHelper.STATUS.REQUEST, "Request received for CorpId=" + corpId
                + " subscriberMdn=" + subscriberMdn);
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug( methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                    + credentialInfo);

            knLogger.debug( methodName, "Normalise the subscriber mdn - ", subscriberMdn);
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug( methodName, "Before Normalise the subscriber mdn - ", subscriberMdn);
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug( methodName, "After Normalise the subscriber mdn - ", subscriberMdn);
            }
            knLogger.debug( methodName, "Normalized the subscriber mdn - ", subscriberMdn);
            knLogger.debug( methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug( methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (!isObjectNull(subsAliasEntities)) {
                String aliasMdn = subsAliasEntities.getAliasMdn();
                String userId = subsAliasEntities.getUserId();
                if (!isNullOrEmpty(aliasMdn)) {
                    if (!isObjectNull(normalizer) && !isNullOrEmpty(aliasMdn)) {
                        knLogger.debug( methodName, "Before Normalise the aliasMdn - ", aliasMdn);
                        aliasMdn = normalizer.normalizeMdn(aliasMdn);
                        knLogger.debug( methodName, "After Normalise the aliasMdn - ", aliasMdn);
                    }
                    inputMap.put(ALIAS_MDN, aliasMdn);
                }
                if (!isNullOrEmpty(userId)) {
                    inputMap.put(USER_ID, userId);
                }
            } else {
                knLogger.debug(methodName, "Subscriber aliasEntities in the request is Null");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(SUBSCRIBER_ALIAS_ENTITIES);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }

            knLogger.debug( methodName, "After Normalization.---- InputMap - ", inputMap);
            //setting custom parameters for validation if it is not null
            String masterListVersionId = transactionInfo.getMasterListVersionId();
            knLogger.debug( methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            knLogger.debug( methodName, "inContextIdInfo passed is  - ", inContextIdInfo);
            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug( methodName, "idType passed is  - ", idType);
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
            knLogger.debug( methodName, "Input Map passed for validation is  - ", inputMap);
            try {
                knLogger.debug( methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug( methodName, "After validating data.Data provided is valid");
                knLogger.debug( methodName, "Before call to the delegator to updateSubsAliasEntities.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.updateSubsAliasEntities(transactionInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, subsAliasEntities, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to updateSubsAliasEntities.",
                            " Result Ontained i.e statusInfo - " + response);
                    if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_SUBSCR_SUCC_RESP);
                    }
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error( methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
            } catch (KnCorpValidationException e) {
                knLogger.error( methodName, "KnCorpValidationException ocuured in updateSubsAliasEntities :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error( methodName, "Data sent by the client is not valid. Result : ", response);

            } catch (KnCorpDelegationException e) {
                knLogger.error( methodName, "KnCorpDelegationException ocuured in updateSubsAliasEntities :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected Exception occured while updateSubsAliasEntities - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessage(transactionInfo.getTxnId(), operation, KnAuditHelper.STATUS.SUCCESS,
                        "Operation Successfull for - " + corpId);
            } else {
                audit.writeAuditMessage(transactionInfo.getTxnId(), operation, KnAuditHelper.STATUS.FAILURE,
                        "Operation Failed for - " + corpId, response.getCode());
            }
            knLogger.debug( methodName, "Exit point");
        }
        return response;
    }*/

    @Override
    public ICorpResponseDTO generateTempPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "generateTempPassword(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, String, String)";
        knLogger.info(methodName);
        final String operation = "generateTempPassword";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.generateTempPassword.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO tempPwdResponse;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            tempPwdResponse = new KnJsonTempPasswordResponse();
        } else {
            tempPwdResponse = new KnTempPasswordResponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer) && !isNullOrEmpty(subscriberMdn)) {
                knLogger.debug(methodName, "Before Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                knLogger.debug(methodName, "After Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", corpId);
            inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            inputMap.put(CORPID, corpId);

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
                knLogger.debug(methodName, "Before call to the delegator to generateTempPassword.");
                tempPwdResponse = subsMgmtDelegator.generateTempPassword(transactionInfo, authInfo, corpId, inContextIdInfo,
                        subscriberMdn, hierarchyInterfaceType, intfType);
                knLogger.debug(methodName, "After call to the delegator to generateTempPassword.",
                        " Result Ontained i.e statusInfo - " + tempPwdResponse);
                setServiceError(subErrorMapper, (KnStatusInfo) tempPwdResponse);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in generateTempPassword :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) tempPwdResponse, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", tempPwdResponse);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in generateTempPassword :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) tempPwdResponse, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while generateTempPassword - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) tempPwdResponse, errorMapper);
        } finally {
            if (((KnStatusInfo) tempPwdResponse).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) tempPwdResponse).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return tempPwdResponse;
    }

    @Override
    public KnStatusInfo sendTempPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                         KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                         String tmpPwdMode, String tmpPwd, String tmpPwdExpiry,
                                         KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "sendTempPassword(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String)";
        knLogger.info(methodName);
        final String operation = "sendTempPassword";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.sendTempPassword.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                if (!isNullOrEmpty(subscriberMdn)) {
                    subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                }
                knLogger.debug(methodName, "Normalise the Alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
                if (!isNullOrEmpty(aliasMdn)) {
                    aliasMdn = normalizer.normalizeMdn(aliasMdn);
                }
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Normalized the alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
            if (!isObjectNull(subscriberMdn)) inputMap.put(MDN, subscriberMdn);
            if (!isObjectNull(aliasMdn)) inputMap.put(ALIAS_MDN, aliasMdn);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (subscriberMdn == null && aliasMdn == null) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(INPUT_MISSING);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_INPUT_MODIFY_EXT, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            inputMap.put(CORPID, corpId);
            String masterListVersionId = transactionInfo.getMasterListVersionId();
            knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
            if (!isObjectNull(masterListVersionId)) {
                inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
            }
            if (!isObjectNull(tmpPwdMode)) {
                inputMap.put(TMP_PWD_MODE, tmpPwdMode);
            }
            if (!isObjectNull(tmpPwd)) {
                inputMap.put(TMP_PWD, tmpPwd);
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
                if (failureList.isEmpty()) {
                    knLogger.debug(methodName, "Before call to the delegator to sendTempPassword.");
                    response = subsMgmtDelegator.sendTempPassword(transactionInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, aliasMdn, tmpPwdMode, tmpPwd, tmpPwdExpiry, hierarchyInterfaceType, intfType);
                    knLogger.info(methodName, "After call to the delegator to sendTempPassword.", "" +
                            " Result Obtained i.e statusInfo - ", response);
                    setServiceError(subErrorMapper, (KnStatusInfo) response);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                    setFailureListInStatus((KnStatusInfo) response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in sendTempPassword :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in sendTempPassword :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while sendTempPassword - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public ICorpResponseDTO getUserEmergDest(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                             KnInContextIdInfo inContextIdInfo, String emergDestType, String emergDest,
                                             KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "getUserEmergDest(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo,String)";
        knLogger.entry(methodName, "corpId", corpId, "emergDest", emergDest, "emergDestType", emergDestType);
        final String operation = "getEmergencyAttributes";
        // Creating instance of req dto and setting corpId,emergDestType,emergDest
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEmergDestType(emergDestType);
        reqDTO.setEmergDest(emergDest);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getUserEmergDest.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO emergUserList;
        if (KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {
            emergUserList = new KnJsonUserEmergDestReponse();
        } else {
            emergUserList = new KnUserEmergDestReponse();
        }
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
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
            inputMap.put(EMERGENCY_DESTINATION_TYPE, emergDestType);
            inputMap.put(EMERGENCY_DESTINATIONS, emergDest);
            inputMap.put(CORPID, corpId);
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
            knLogger.debug(methodName, "InputMap to be validated- ", inputMap);
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) &&
                        KnDbManager.isDbAccessible() &&
                        KnConstants.INTERFACE_TYPE.CORP_REST == intfType) {

                    //TTRO path
                    knLogger.info(methodName, "Calling TTRO Service to get Emergency Destination");
                    emergUserList = corpSubsMgmtTTROService.getUserEmergDest( corpId,
                            emergDestType, emergDest);
                } else {
                    //XDM path
                    knLogger.info(methodName, "Calling XDM Service to get Emergency Destination");
                    emergUserList = subsMgmtDelegator.getUserEmergDest(transactionInfo, authInfo, corpId, inContextIdInfo,
                            emergDestType, emergDest, hierarchyInterfaceType, intfType);
                }
                knLogger.info(methodName, "After call to the delegator to getUserEmergDest.", " Result Obtained i.e statusInfo - ", emergUserList);
                setServiceError(subErrorMapper, (KnStatusInfo) emergUserList);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getUserEmergDest :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) emergUserList, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", emergUserList);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getUserEmergDest :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) emergUserList, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getUserEmergDest - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) emergUserList, errorMapper);
        } finally {
            if (((KnStatusInfo) emergUserList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) emergUserList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return emergUserList;
    }

    @Override
    public KnStatusInfo addBulkGroupsToSubscriber(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                  KnInContextIdInfo inContextIdInfo, String toMdn, String fromMdn, KnStringArray groupIds,
                                                  KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "addBulkGroupsToSubscriber(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, String, KnStringArray)";
        knLogger.info(methodName);
        final String operation = "addBulkGroupsToSubscriber";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(toMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.addBulkGroupsToSubscriber.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_MODIFY_BULK_GROUPS_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the toMdn - ", KnGDPRTemplate.mdn(toMdn));
                if (!isNullOrEmpty(toMdn)) {
                    toMdn = normalizer.normalizeMdn(toMdn);
                }
                knLogger.debug(methodName, "Normalise the fromMdn - ", KnGDPRTemplate.mdn(fromMdn));
                if (!isNullOrEmpty(fromMdn)) {
                    fromMdn = normalizer.normalizeMdn(fromMdn);
                }
            }
            knLogger.debug(methodName, "Normalized the toMdn and fromMdn - ", KnGDPRTemplate.mdn(toMdn), KnGDPRTemplate.mdn(fromMdn));
            inputMap.put(TO_MDN, toMdn);
            if (!isObjectNull(fromMdn)) inputMap.put(FROM_MDN, fromMdn);
            knLogger.debug(methodName, "The groupIds - ", groupIds);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (!isObjectNull(groupIds)) {
                getIdsForValidation(GROUP_IDS, GROUP_ID, groupIds.getValue(), inputMap);
                knLogger.debug(methodName, "Duplicate check for the groupIds - ", groupIds);
                checkDuplicate(groupIds, DUPLICATE_GROUP_IDS, failureList, subErrorMapper);
            }
            if (isNullOrEmpty(fromMdn) && (isObjectNull(groupIds) || isObjectNull(groupIds.getValue()) || groupIds.getValue().length <= 0)) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(FROM_MDN);
                inputParameters.add(GROUP_IDS);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            inputMap.put(CORPID, corpId);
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
                if (failureList.isEmpty()) {
                    knLogger.debug(methodName, "Before call to the delegator to addBulkGroupsToSubscriber.");
                    response = subsMgmtDelegator.addBulkGroupsToSubscriber(transactionInfo, authInfo, corpId, inContextIdInfo,
                            toMdn, fromMdn, groupIds, hierarchyInterfaceType, intfType);
                    knLogger.info(methodName, "After call to the delegator to addBulkGroupsToSubscriber.", "" +
                            " Result Obtained i.e statusInfo - ", response);
                    setServiceError(subErrorMapper, (KnStatusInfo) response);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                    setFailureListInStatus((KnStatusInfo) response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in addBulkGroupsToSubscriber :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in addBulkGroupsToSubscriber :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while addBulkGroupsToSubscriber - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
        } finally {
            if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_MODIFY_BULK_GROUPS_REQ_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public KnStatusInfo createSubsATGScanList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                              KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnAddlTalkGroups addlTalkGroups,
                                              String mode, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "createSubsATGScanList(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, List<KnAddlTalkGroup>)";
        knLogger.info(methodName);
        final String operation = "createSubsATGScanList";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.createSubsATGScanList.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_CREATE_ADDL_TG_SCAN_LIST_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            boolean isEmptyAddedList = false;
            boolean isEmptyMode = false;
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            knLogger.debug(methodName, "Normalise the subscriberMdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            if (!isObjectNull(normalizer)) {
                if (!isNullOrEmpty(subscriberMdn)) {
                    subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                }
            }
            knLogger.debug(methodName, "Normalized the toMdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            inputMap.put(MDN, subscriberMdn);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if ((isObjectNull(addlTalkGroups) || isObjectNull(addlTalkGroups.getAddlTalkGroup())
                    || addlTalkGroups.getAddlTalkGroup().length <= 0)) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(INPUT_MISSING);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            inputMap.put(CORPID, corpId);
            List<String> grpIdArrayList = new ArrayList<String>();
            List<String> zoneIdArrayList = new ArrayList<String>();
            List<String> channelIdArrayList = new ArrayList<String>();
            List<String> zoneNameArrayList = new ArrayList<String>();
            List<String> duplicateZoneAndChannel = new ArrayList<>();
            Map<String, String> duplicatePrioMap = new HashMap<>();
            //Added Additional Talk Group List:
            if (addlTalkGroups != null) {
                KnAddlTalkGroup[] addlTalkGroupProps = addlTalkGroups.getAddlTalkGroup();
                if (!isObjectNull(addlTalkGroupProps) && addlTalkGroupProps.length > 0) {
                    for (KnAddlTalkGroup addlTalkGroupProp : addlTalkGroupProps) {
                        grpIdArrayList.add(addlTalkGroupProp.getGroupId());
                        duplicateZoneAndChannel.add(addlTalkGroupProp.getZoneId() + DELIMITER_COMMA + addlTalkGroupProp.getChannelId());
                        zoneIdArrayList.add(addlTalkGroupProp.getZoneId());
                        channelIdArrayList.add(addlTalkGroupProp.getChannelId());
                        if (addlTalkGroupProp.getZoneName() != null) {
                            zoneNameArrayList.add(addlTalkGroupProp.getZoneName());
                        }
                        for (KnAddlTalkGroup addCmpGprReq : addlTalkGroupProps) {
                            if (addlTalkGroupProp.getGroupId().equals(addCmpGprReq.getGroupId())
                                    && addlTalkGroupProp.getPriority() != null
                                    && !addlTalkGroupProp.getPriority().equals(addCmpGprReq.getPriority())) {
                                duplicatePrioMap.put(addCmpGprReq.getPriority(), addCmpGprReq.getGroupId());

                            }
                        }
                    }
                    knLogger.debug("duplicatePrioMap :", duplicatePrioMap);
                    if (duplicatePrioMap != null && !duplicatePrioMap.isEmpty()) {
                        KnFailure failure = formSubErrorForIds(DUPLICATE_PRIORITY_ACCROSS_GROUP
                                , subErrorMapper, duplicatePrioMap.keySet());
                        failureList.add(failure);
                    }
                    getIdsForValidation(ADDED_GROUP_ID, GROUP_ID, zoneIdArrayList.toArray(new String[grpIdArrayList.size()]), inputMap);
                    getIdsForValidation(ADDED_ZONE, ZONE_ID, zoneIdArrayList.toArray(new String[zoneIdArrayList.size()]), inputMap);
                    getIdsForValidation(ADDED_CHANNEL_ID, CHANNEL_ID, channelIdArrayList.toArray(new String[channelIdArrayList.size()]), inputMap);
                    getIdsForValidation(ADDED_ZONE_NAME, ZONE_NAME, zoneNameArrayList.toArray(new String[zoneNameArrayList.size()]), inputMap);
                } else {
                    isEmptyAddedList = true;
                }
            } else {
                isEmptyAddedList = true;
            }
            if (mode != null) {
                inputMap.put(MODE, mode);
            } else {
                isEmptyMode = true;
            }
            //FailureList:
            String[] zoneChannelArray = duplicateZoneAndChannel.toArray(new String[duplicateZoneAndChannel.size()]);
            checkDuplicate(zoneChannelArray, DUPLICATE_ACCROSS_ZONE_CHANNEL_ID, failureList, subErrorMapper);
            //InContextId:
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
            if (isEmptyAddedList && isEmptyMode) {
                knLogger.debug(methodName, "All the list in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                if (isEmptyAddedList) {
                    inputParameters.add(ADDED_ADDITIONAL_TALK_GROUPS);
                }
                if (isEmptyMode) {
                    inputParameters.add(MODE);
                }
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                if (failureList.isEmpty()) {
                    Integer modeInt = null;
                    if (mode != null) {
                        modeInt = Integer.parseInt(mode);
                    }
                    knLogger.debug(methodName, "Before call to the delegator to createSubsATGScanList.");
                    response = subsMgmtDelegator.createSubsATGScanList(transactionInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, addlTalkGroups, modeInt, hierarchyInterfaceType, intfType);
                    knLogger.info(methodName, "After call to the delegator to createSubsATGScanList.", "" +
                            " Result Obtained i.e statusInfo - ", response);
                    setServiceError(subErrorMapper, (KnStatusInfo) response);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) response);
                    setFailureListInStatus((KnStatusInfo) response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in createSubsATGScanList :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in createSubsATGScanList :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while createSubsATGScanList - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
        } finally {
            if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POC_NUM_CREATE_ADDL_TG_SCAN_LIST_REQ_SUCC_RESP);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public KnStatusInfo updateCorpSubscriberMCSIds(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                   KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn, String userId,
                                                   KnMcsIds mcsIds, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "updateCorpSubscriberMCSIds(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, String, String, KnMcsIds)";
        knLogger.info(methodName);
        final String operation = "updateCorpSubscriberMCSIds";
        // Creating instance of req dto and setting corpId, subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        KnCorpServiceCommonUtil.auditRequest(reqDTO, mcsIds, null);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.updateCorpSubscriberMCSIds.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_WS_CSR_NUMB_OF_ASSIGN_MCXIDS_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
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

            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                if (!isNullOrEmpty(subscriberMdn)) {
                    subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                }
                knLogger.debug(methodName, "Normalise the Alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
                if (!isNullOrEmpty(aliasMdn)) {
                    aliasMdn = normalizer.normalizeMdn(aliasMdn);
                }
            }

            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Normalized the alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
            if (!isObjectNull(subscriberMdn)) inputMap.put(MDN, subscriberMdn);
            if (!isObjectNull(aliasMdn)) inputMap.put(ALIAS_MDN, aliasMdn);
            if (!isObjectNull(userId)) inputMap.put(USER_ID, userId);
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (subscriberMdn == null && aliasMdn == null && userId == null) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(INPUT_MISSING);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_INPUT_MODIFY_EXT, subErrorMapper, inputParameters);
                failureList.add(failure);
            }

            if (mcsIds != null) {
                if (!isNullOrEmpty(mcsIds.getMcId())) inputMap.put(MC_ID, mcsIds.getMcId());
                if (!isNullOrEmpty(mcsIds.getMcPttId())) inputMap.put(MCPTT_ID, mcsIds.getMcPttId());
                if (!isNullOrEmpty(mcsIds.getMcVideoId())) inputMap.put(MCVIDEO_ID, mcsIds.getMcVideoId());
                if (!isNullOrEmpty(mcsIds.getMcDataId())) inputMap.put(MCDATA_ID, mcsIds.getMcDataId());
            } else {
                knLogger.debug(methodName, "MCSIds in the request is empty");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(MCS_IDS);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            inputMap.put(CORPID, corpId);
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
                knLogger.debug(methodName, "Before call to the delegator to updateCorpSubscriberMCSIds.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.updateCorpSubscriberMCSIds(transactionInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, aliasMdn, userId, mcsIds, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to updateCorpSubscriberMCSIds.",
                            " Result Ontained i.e statusInfo - " + response);
                    if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_WS_CSR_NUMB_OF_ASSIGN_MCXIDS_REQ_SUCC);
                    }
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in updateCorpSubscriberMCSIds :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in updateCorpSubscriberMCSIds :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while updateCorpSubscriberMCSIds - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public KnStatusInfo sendTrkMaterialMail(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap,
                                            String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                            String aliasMdn, KnConstants.INTERFACE_TYPE corpRest) {
        final String methodName = "sendTrkMaterialMail(KnTransactionInfo, KnAuthInfo,headersMap, String, KnInContextIdInfo, String, String)";
        knLogger.info(methodName);
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setAliasMDN(aliasMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.sendTrkMaterialMail.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_SEND_TRK_MATERIAL_MAIL_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            String versionId = txnInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }
            if (!isObjectNull(txnInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, txnInfo.getMasterListVersionId());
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

            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
                if (!isNullOrEmpty(subscriberMdn)) {
                    subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
                }
                knLogger.debug(methodName, "Normalise the Alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
                if (!isNullOrEmpty(aliasMdn)) {
                    aliasMdn = normalizer.normalizeMdn(aliasMdn);
                }
            }

            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(subscriberMdn));
            knLogger.debug(methodName, "Normalized the alias mdn - ", KnGDPRTemplate.mdn(aliasMdn));
            if (!isObjectNull(subscriberMdn)) inputMap.put(SUBSCRIBER_MDN, subscriberMdn);
            if (!isObjectNull(aliasMdn)) inputMap.put(ALIAS_MDN, aliasMdn);

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            if (subscriberMdn == null && aliasMdn == null) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(SUBSCRIBER_MDN);
                inputParameters.add(ALIAS_MDN);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }

            inputMap.put(CORPID, corpId);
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
                knLogger.debug(methodName, "Before call to the delegator to sendTrkMaterialMail.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.sendTrkMaterialMail(txnInfo, authInfo, corpId, inContextIdInfo,
                            subscriberMdn, aliasMdn, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to sendTrkMaterialMail.",
                            " Result Ontained i.e statusInfo - " + response);
                    if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_SEND_TRK_MATERIAL_MAIL_REQ_SUCC);
                    }
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in sendTrkMaterialMail :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in sendTrkMaterialMail :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while updateCorpSubscriberMCSIds - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    @Override
    public ICorpResponseDTO getSubscrClientSettings(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headersMap,
                                                    String corpId, KnInContextIdInfo inContextIdInfo, String mdn,
                                                    KnConstants.INTERFACE_TYPE corpRest) {
        final String methodName = "getSubscrClientSettings(KnTransactionInfo, KnAuthInfo,headersMap, String, KnInContextIdInfo, String, String)";
        knLogger.info(methodName, "Corp Id :" + corpId + "Mdn :" + KnGDPRTemplate.mdn(mdn));
        final String operation = "getSubscrClientSettings";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(mdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.getSubscrClientSettings.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        ICorpResponseDTO getSubClientSettings = null;
        getSubClientSettings = new KnJsonGetSubscrClientSettingsResponse();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
            knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);
            KnClientInfo clientInfo = authInfo.getClientInfo();
            inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
            inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
            String versionId = transactionInfo.getVersionId();
            if (!isNullOrEmpty(versionId)) {
                inputMap.put(VERSION_ID, versionId);
            }

            if (!isObjectNull(transactionInfo.getMasterListVersionId())) {
                inputMap.put(MASTERLIST_VERSIONID, transactionInfo.getMasterListVersionId());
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

            if (!isObjectNull(normalizer) && !isNullOrEmpty(mdn)) {
                mdn = normalizer.normalizeMdn(mdn);
            }
            knLogger.debug(methodName, "Normalized the subscriber mdn - ", KnGDPRTemplate.mdn(mdn));
            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", KnGDPRTemplate.mdn(mdn));
            inputMap.put(SUBSCRIBER_MDN, mdn);
            inputMap.put(CORPID, corpId);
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
            knLogger.debug(methodName, "InputMap to be validated- ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator to getSubClientSettings.");
                if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE) &&
                        KnDbManager.isDbAccessible() &&
                        KnConstants.INTERFACE_TYPE.CORP_REST == corpRest) {
                    try {
                        knCorpSubClientSettingsService = ApplicationContextProvider.getApplicationContext().getBean(KnCorpSubClientSettingsService.class);
                    } catch (Exception e) {
                        throw new RuntimeException("Failed to get KnCorpSubClientSettingsService bean from application context", e);
                    }
                    //TTRO path
                    getSubClientSettings = knCorpSubClientSettingsService.getSubscrClientSettings(transactionInfo, corpId,
                            mdn);
                    knLogger.info(methodName, "After call to the knCorpSubClientSettingsService to getSubClientSettingsFromCache.", " Result Obtained i.e statusInfo - ", getSubClientSettings);
                } else {
                    //XDM path
                    getSubClientSettings = subsMgmtDelegator.getSubscrClientSettings(transactionInfo, authInfo, corpId, inContextIdInfo,
                            mdn, hierarchyInterfaceType, corpRest);
                }
                knLogger.info(methodName, "After call to the delegator to getSubClientSettings.", " Result Obtained i.e statusInfo - ", getSubClientSettings);
                setServiceError(subErrorMapper, (KnStatusInfo) getSubClientSettings);
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in getSubClientSettings :", e);
                setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) getSubClientSettings, null);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", getSubClientSettings);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in getSubClientSettings :", e);
                setServiceError(e.getErrorCode(), (KnStatusInfo) getSubClientSettings, errorMapper);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getSubClientSettings - ", new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR,
                    e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) getSubClientSettings, errorMapper);
        } finally {
            if (((KnStatusInfo) getSubClientSettings).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) getSubClientSettings).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit Point");
        }
        return getSubClientSettings;
    }

    @Override
    public KnStatusInfo cloneContactsGroupsAndFeatures(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo, String toMdn, String fromMdn, String cloningBitset, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "cloneContactsGroupsAndFeatures(KnTransactionInfo, KnAuthInfo, Map<String, String>, String, KnInContextIdInfo, String, String, String)";
        knLogger.info(methodName);
        final String operation = "cloneContactsGroupsAndFeatures";
        // Creating instance of req dto and setting corpId,subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(toMdn);
        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.cloneContactsGroupsAndFeatures.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_CLONE_CONTACTS_GROUP_FEATURE_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
            // if the corporate SOAP services are installed then fetch the hierarchy flag
            HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
            if (!isObjectNull(normalizer)) {
                knLogger.debug(methodName, "Normalise the toMdn - ", KnGDPRTemplate.mdn(toMdn));
                if (!isNullOrEmpty(toMdn)) {
                    toMdn = normalizer.normalizeMdn(toMdn);
                }
                knLogger.debug(methodName, "Normalise the fromMdn - ", KnGDPRTemplate.mdn(fromMdn));
                if (!isNullOrEmpty(fromMdn)) {
                    fromMdn = normalizer.normalizeMdn(fromMdn);
                }
            }
            knLogger.debug(methodName, "Normalized the toMdn and fromMdn - ", KnGDPRTemplate.mdn(toMdn), KnGDPRTemplate.mdn(fromMdn));
            if (!isObjectNull(fromMdn)) {
                inputMap.put(FROM_MDN, fromMdn);
            }
            if (!isObjectNull(toMdn)) {
                inputMap.put(TO_MDN, toMdn);
            }
            Collection<KnFailure> failureList = new ArrayList<KnFailure>();

            if (!isObjectNull(cloningBitset)) {
                inputMap.put(CLONING_BITSET, cloningBitset);
            } else {
                knLogger.debug(methodName, "Cloning Bitset is not provided. Setting default value");
                cloningBitset = "127";
            }

            if (isNullOrEmpty(fromMdn) || isNullOrEmpty(toMdn) || isNullOrEmpty(corpId)) {
                knLogger.debug(methodName, "Atleast one input is required");
                Collection<String> inputParameters = new ArrayList<String>();
                inputParameters.add(INPUT_MISSING);
                KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
                failureList.add(failure);
            }
            inputMap.put(CORPID, corpId);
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
                if (failureList.isEmpty()) {
                    knLogger.debug(methodName, "Before call to the delegator to addBulkGroupsToSubscriber.");
                    response = subsMgmtDelegator.cloneContactsGroupsAndFeatures(transactionInfo, authInfo, corpId, inContextIdInfo,
                            toMdn, fromMdn, cloningBitset, hierarchyInterfaceType, intfType);
                    knLogger.info(methodName, "After call to the delegator to cloneContactsGroupsAndFeatures.", "" +
                            " Result Obtained i.e statusInfo - ", response);
                    setServiceError(subErrorMapper, response);
                } else {
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                Instant finish = Instant.now();
                long spentTime = Duration.between(Instant.ofEpochMilli(requestTime), finish).toMillis();
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_CLONE_CONTACTS_GROUP_FEATURE_AVG_LATENCY, (int) spentTime);
            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in cloneContactsGroupsAndFeatures :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, failureList);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_CLONE_CONTACTS_GROUP_FEATURE_FAILURE);
            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in cloneContactsGroupsAndFeatures :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_CLONE_CONTACTS_GROUP_FEATURE_FAILURE);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while cloneContactsGroupsAndFeatures - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
            KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_CLONE_CONTACTS_GROUP_FEATURE_FAILURE);
        } finally {
            if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.NUM_CLONE_CONTACTS_GROUP_FEATURE_SUCCESS);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");

        }
        return response;
    }

    @Override
    public KnStatusInfo setSubscrClientSettings(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                String corpId, KnInContextIdInfo inContextIdInfo, List<String> mdnList,
                                                KnJsonClientSettings clientSettings, KnConstants.INTERFACE_TYPE intfType) {
        final String methodName = "setSubscrClientSettings(KnTransactionInfo, KnAuthInfo, String, KnInContextIdInfo, String, KnSubsProperty)";
        knLogger.info(methodName);
        // Creating instance of req dto and setting corpId, subscriberMdn
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);


        if (mdnList != null) {
            if ((mdnList.size() > KnCorpServiceConstants.TXNID_MAX_LIST)) {
                knLogger.debug(methodName, "more than 100 mdnList id not allowed");
                KnStatusInfo response = new KnStatusInfo();
                setServiceError(MARK_LIST_SIZE_EXCEEDED, response, errorMapper);
            }
        }

        reqDTO.setMdnList(mdnList);

        if ("".equals(clientSettings.getRecordingStatus())) {
            clientSettings.setRecordingStatus("0");
        }

        reqDTO.setEventType(KnAuditConstant.SUBSPROFILE_MGMT_EVENT_TYPE.setSubscrClientSettings.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.SUBS_PROFILE_MGMT.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_SET_SUBSCRIBER_CLIENT_SETTINGS_REQ);
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<String, Object>();
        try {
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


            knLogger.debug(methodName, "Subscriber Mdn passed is  - ", clientSettings.getRecordingStatus());
            if (null != clientSettings.getRecordingStatus() && clientSettings.getRecordingStatus() != "0") {
                inputMap.put(RECORDING_STATUS, clientSettings.getRecordingStatus());

            }
            knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
            knLogger.info(methodName, "ENTRY : ", "recordingstatus:-", clientSettings.getRecordingStatus());
            inputMap.put(CORPID, corpId);

            Collection<KnFailure> failureList = new ArrayList<KnFailure>();
            boolean subscriberProperties = false;

            //knLogger.debug(methodName, "After Normalization.---- InputMap - ", KnGDPRTemplate.encodeInputMap(inputMap));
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
            // knLogger.debug(methodName, "Input Map passed for validation is  - ", KnGDPRTemplate.encodeInputMap(inputMap));
            try {
                knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
                validator.validate(inputMap);
                knLogger.debug(methodName, "After validating data.Data provided is valid");
                knLogger.debug(methodName, "Before call to the delegator to modifyCorpSubscription.");
                if (failureList.isEmpty()) {
                    response = subsMgmtDelegator.setSubscrClientSettings(transactionInfo, authInfo, corpId, inContextIdInfo,
                            mdnList, clientSettings, hierarchyInterfaceType);
                    knLogger.debug(methodName, "After call to the delegator to modifyCorpSubscription.",
                            " Result Ontained i.e statusInfo - " + response);
                    if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_SET_SUBSCRIBER_CLIENT_SETTINGS_REQ_SUCC);
                    }
                    setServiceError(subErrorMapper, response);
                } else {
                    knLogger.error(methodName, "failureList - ", failureList);
                    formInputValidationErrorStatusInfo(errorMapper, response);
                    setFailureListInStatus(response, failureList);
                }
                latency = KnCorpServiceCommonUtil.getLatency(requestTime);

            } catch (KnCorpValidationException e) {
                knLogger.error(methodName, "KnCorpValidationException ocuured in modifyCorpSubscription :", e);
                setServiceError(e, errorMapper, subErrorMapper, response, null);
                //setServiceError(subErrorMapper, response);
                knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

            } catch (KnCorpDelegationException e) {
                knLogger.error(methodName, "KnCorpDelegationException ocuured in modifyCorpSubscription :", e);
                setServiceError(e.getErrorCode(), response, errorMapper);

            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while modifyCorpSubscription - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

        } finally {
            if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                        KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return response;
    }

    public KnStatusInfo sendMail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                 String corpId, String subscriberMdn, KnMailInfo mailInfo, KnInContextIdInfo inContextIdInfo)
            throws KnDAOException, KnNormException, KnCorpValidationException {

        final String methodName = "sendMail(KnTransactionInfo, KnAuthInfo, String, String, KnMailInfo,KnInContextIdInfo)";
        knLogger.entry(methodName);
        final String operation = "sendMail";
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setSubscriberMDN(subscriberMdn);
        reqDTO.setEventType(KnAuditConstant.GENERIC_EVENT_TYPE.sendMail_API.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GENERIC.value());
        KnGeneralUtil.headerPopulate(reqDTO, headerMap);
        long latency = 0;
        long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(transactionInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatusInfo statusInfo = new KnStatusInfo();
        KnStatusInfo response = new KnStatusInfo();
        Map<String, Object> inputMap = new HashMap<>();
        KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
                KnGeneralUtil.getHierarchyInterfaceType(SOFTWARE_PKG.POC_CORPORATE_SOAP);
        knLogger.debug(methodName, "hierarchyInterfaceType:", hierarchyInterfaceType);

        KnClientInfo clientInfo = authInfo.getClientInfo();
        inputMap.put(APPLICATION_ID, transactionInfo.getAppId());
        inputMap.put(TRANSACTION_ID, transactionInfo.getTxnId());
        String protocolVersion = null;
        if (clientInfo != null) {
            protocolVersion = clientInfo.getProtocolVersion();
        }
        inputMap.put(PROTOCOL_VERSION, protocolVersion);
        KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
        knLogger.debug(methodName, "Check for the KnCredentialInfo Object being passed credentialInfo - "
                + credentialInfo);
        knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
        inputMap.put(CORPID, corpId);
        knLogger.debug(methodName, "mdn passed is  - ", KnGDPRTemplate.mdn(subscriberMdn));
        if (subscriberMdn != null) {
            subscriberMdn = normalizer.normalizeMdn(subscriberMdn);
        }
        knLogger.debug(methodName, "MDN after normalization - ", KnGDPRTemplate.mdn(subscriberMdn));
        inputMap.put(MDN, subscriberMdn);
        Collection<KnFailure> failureList = new ArrayList<KnFailure>();
        if (isNullOrEmpty(corpId)) {
            checkForNullOrEmpty(corpId, ERROR_INVALID_REQUEST, failureList, subErrorMapper);
        }
        if (isObjectNull(mailInfo)) {
            inputMap.put(EMAIL_TO, KnCorpServiceConstants.NULL);
        } else {
            inputMap.put(EMAIL_TO, mailInfo.getTo());
            if (mailInfo.getCc() != null && !mailInfo.getCc().isEmpty()) {
                String[] cclist = mailInfo.getCc().split(DELIMITER_COMMA);
                Collection<Map<String, String>> ccColl = new ArrayList<>();
                for (String email : cclist) {
                    Map<String, String> ccMap = new HashMap<>();
                    ccMap.put(EMAIL_CC, email);
                    ccColl.add(ccMap);
                }
                inputMap.put(EMAIL_CC_LIST, ccColl);
            }
            if (mailInfo.getBcc() != null && !mailInfo.getBcc().isEmpty()) {
                String[] bcclist = mailInfo.getBcc().split(DELIMITER_COMMA);
                Collection<Map<String, String>> bccColl = new ArrayList<>();
                for (String email : bcclist) {
                    Map<String, String> bccMap = new HashMap<>();
                    bccMap.put(EMAIL_BCC, email);
                    bccColl.add(bccMap);
                }
                inputMap.put(EMAIL_BCC_LIST, bccColl);
            }
            if (mailInfo.getFrom() != null) {
                inputMap.put(EMAIL_FROM, mailInfo.getFrom());
            }
            if (mailInfo.getSubject() != null) {
                checkForNullOrEmpty(mailInfo.getSubject(), INVALID_EMAIL_SUBJECT, failureList, subErrorMapper);
            }
            if (mailInfo.getBody() != null) {
                checkForNullOrEmpty(mailInfo.getBody(), INVALID_EMAIL_BODY, failureList, subErrorMapper);
            }
        }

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
                knLogger.debug(methodName, "Going to Delegator");
                response = subsMgmtDelegator.sendMail(transactionInfo, authInfo, corpId, subscriberMdn, mailInfo, inContextIdInfo, hierarchyInterfaceType);
                statusInfo.setCode(response.getCode());
                statusInfo.setMessage(response.getMessage());
                statusInfo.setDetails(response.getDetails());
                knLogger.debug(methodName, "After call to the delegator to sendMail.",
                        " Result Ontained i.e statusInfo - " + statusInfo);
                setServiceError(subErrorMapper, statusInfo);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, statusInfo);
                setFailureListInStatus(statusInfo, failureList);
            }
            latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured in sendMail :", e);
            setServiceError(e, errorMapper, subErrorMapper, statusInfo, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", statusInfo);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured in sendMail :", e);
            setServiceError(e.getErrorCode(), statusInfo, errorMapper);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while sendMail - ",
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
            knLogger.debug(methodName, "Exit for sendMail");
        }
        return statusInfo;
    }
}

