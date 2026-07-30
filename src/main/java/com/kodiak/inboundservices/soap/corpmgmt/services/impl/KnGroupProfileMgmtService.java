/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.common.commdto.common.KnCorpReqAuditDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnAuditConstant;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnConstants.INTERFACE_TYPE;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.resources.KnOMConstants;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpGroupProfileMgmtXDMDelegator;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGroupInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGroupProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyGroupProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupProfileDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupProfileListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGrpListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.ICorpGroupProfileMgmtService;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.*;
import com.kodiak.microservices.platform.logger.KnAuditHelper;
import com.kodiak.microservices.platform.logger.KnAuditWriter;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.normalization.clientIntf.impl.KnNormalizeImpl;
import com.kodiak.microservices.platform.statsfw.KnStatisticsManagerImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

import java.util.*;

import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ALLOWEDSUPERVISORLIST.DISPATCHER;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ALLOWEDSUPERVISORLIST.INTEROP;

public class KnGroupProfileMgmtService implements ICorpGroupProfileMgmtService {
	private static final KnLogger knLogger = KnLogger.getLogger(KnGroupProfileMgmtService.class);

	private KnCorpValidator validator;
	private KnCorpServiceError errorMapper;
	private KnCorpServiceSubError subErrorMapper;
	private KnCorpGroupProfileMgmtXDMDelegator groupProfileMgmtDelegator;
	private KnAuditWriter audit;
	private KnNormalizeImpl normalizer;
    private KnAuthZPopulateReqUtil authZPopulateReqUtil;
    private KnAuthZClientUtil authZClientUtil;
    private KnCorpValidateRequestAuthHeader validateRequestAuthHeader;

	public KnGroupProfileMgmtService(String validationConfigFile, String errorMapperConfigFile,
			String subErrorConfigFile, String custErrorConfigFile, String businessErrorConfigFile) {
		validator = KnCorpValidator.getInstance(validationConfigFile);
		errorMapper = KnCorpServiceError.getInstance(errorMapperConfigFile, custErrorConfigFile);
		subErrorMapper = KnCorpServiceSubError.getInstance(subErrorConfigFile, businessErrorConfigFile);
		groupProfileMgmtDelegator = new KnCorpGroupProfileMgmtXDMDelegator(errorMapper);
        authZPopulateReqUtil = new KnAuthZPopulateReqUtil();
        authZClientUtil = com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnAuthZClientUtil.class);
        validateRequestAuthHeader = new KnCorpValidateRequestAuthHeader();
		try {
			audit = KnAuditWriter.getInstance(KnXDMConfigLoader.getAuditFeatureId());
			normalizer = KnNormalizeImpl.getInstance();
			knLogger.info("KnGroupProfileMgmtService()", "Audit initialized - ", audit);
		} catch (Exception e) {
			knLogger.fatal("KnGroupProfileMgmtService()", "Unexpected Exception while initializing Service - ",
					new KnException("", e.getMessage(), e));
		}
	}

	@Override
	public KnStatusInfo createGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headersMap, String corpId, KnJsonGroupProfileInfo grpProfileInfo,KnInContextIdInfo inContextIdInfo) {
		final String methodName = "createGroupProfile()";
		knLogger.debug(methodName, "grpProfileInfo :", grpProfileInfo);
		KnStatusInfo response = new KnStatusInfo();
		Map<String, Object> inputMap = new HashMap<>();
		Collection<KnFailure> failureList = new ArrayList<>();
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.createGroupProfile.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		if (grpProfileInfo != null) {
            reqDTO.setProfileName(grpProfileInfo.getGrpProfileName());
			reqDTO.setGrpShared(grpProfileInfo.getGrpShared());
        }
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headersMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");

        String hierarchyId =null;
        boolean isHierarchyIdPassed=false;
		KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_GROUP_PROFILE_REQ);
		try {
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
					.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);

			inputMap.put(APPLICATION_ID, txnInfo.getAppId());
			inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
			KnClientInfo clientInfo = authInfo.getClientInfo();
			if (clientInfo != null) {
				inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
				inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
			}
			KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
			knLogger.debug(methodName,
					"Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
			inputMap.put(CORPID, corpId);

			if (grpProfileInfo != null) {
				inputMap.put(GROUP_PROFILE_NAME, grpProfileInfo.getGrpProfileName());

				if (!StringUtils.isEmpty(grpProfileInfo.getGrpAvatar())) {
					inputMap.put(AVATAR, grpProfileInfo.getGrpAvatar());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpType())) {
					String grpType = grpProfileInfo.getGrpType();
					inputMap.put(GROUP_TYPE, grpType);
					if (BROADCAST_GROUP_TYPE_VALUE.equalsIgnoreCase(grpType)) {
						if (!isObjectNull(grpProfileInfo.getOverrideDND())) {
							inputMap.put(OVERRIDEDND, grpProfileInfo.getOverrideDND());
						}
					}
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpServiceType())) {
					inputMap.put(GROUP_SERVIEC_TYPE, grpProfileInfo.getGrpServiceType());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpOSMListId())) {
					inputMap.put(OSMLISTID, grpProfileInfo.getGrpOSMListId());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getAudioCutIn())) {
					inputMap.put(AUDIO_CUT_IN, grpProfileInfo.getAudioCutIn());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getMcxGroup())) {
					inputMap.put(MCX_GROUP, grpProfileInfo.getMcxGroup());
				}
				if (!isObjectNull(grpProfileInfo.getGrpShared())) {
					inputMap.put(GROUP_SHARED, grpProfileInfo.getGrpShared());
				}
				if (!isObjectNull(grpProfileInfo.getUgwInterop())) {
					inputMap.put(UGW_INTEROP, grpProfileInfo.getUgwInterop());
				}

				if(!isObjectNull(grpProfileInfo.getGrpSharedCopList())){
					Set<String> extCorpIdSet = new HashSet<>();
					Set<String> intCorpIdSet = new HashSet<>();
					for(KnJsonGrpSharedCorpInfo sharedCorpInfo :grpProfileInfo.getGrpSharedCopList()){
						if(!isObjectNull(sharedCorpInfo.getExtCorpID()))
							extCorpIdSet.add(sharedCorpInfo.getExtCorpID().trim());

						if(!isObjectNull(sharedCorpInfo.getIntCorpID()))
							intCorpIdSet.add(sharedCorpInfo.getIntCorpID());
					}

					if (!isObjectNull(extCorpIdSet)) {
						String[] sharedExtCorpIdArray = extCorpIdSet.toArray(new String[extCorpIdSet.size()]);
						getIdsForValidation(EXTCORPID_LIST, EXT_CORPID, sharedExtCorpIdArray, inputMap);

					}

					if (!isObjectNull(intCorpIdSet)) {
						String[] sharedIntCorpIdArray = intCorpIdSet.toArray(new String[intCorpIdSet.size()]);
						getIdsForValidation(CORPID_LIST, CORPID, sharedIntCorpIdArray, inputMap);

					}
					//TODO:validate grp properties

				}
			} else {
				knLogger.error(methodName, "grpProfileInfo field in the request is NUll");
				List<String> inputParameters = new ArrayList<>();
				inputParameters.add("grpProfileInfo");
				KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
				failureList.add(failure);
			}

            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equals(idType)) {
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
                    }
                }
            }

			knLogger.debug(methodName, "Before validating data. Validator Object - ", validator);
			validator.validate(inputMap);
			knLogger.debug(methodName, "After validating data. Data provided is valid");

			if (failureList.isEmpty()) {
                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for createGroupProfile - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(), null,
                        KnAuthServiceConstants.Operation_Type.CREATE.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to create group profile.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName," User is authorized to create group with user id -> ",userId);
				//Call delegator and receive specialized response type
				KnStatusInfo delegatorResponse = groupProfileMgmtDelegator.createGroupProfile(txnInfo, authInfo, corpId, grpProfileInfo, hierarchyInterfaceType, hierarchyId);

				//Cast to KnJsonGroupProfileDetailsResponse to extract groupProfileId (type-safe check)
				if (!(delegatorResponse instanceof KnJsonGroupProfileDetailsResponse)) {
					knLogger.error(methodName, "Unexpected response type from delegator: " +
							delegatorResponse.getClass().getName());
					setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
					return response;
				}

				KnJsonGroupProfileDetailsResponse groupProfileDetailsResponse = (KnJsonGroupProfileDetailsResponse) delegatorResponse;
				response.setCode(groupProfileDetailsResponse.getCode());
				response.setMessage(groupProfileDetailsResponse.getMessage());
				response.setDetails(groupProfileDetailsResponse.getDetails());

				knLogger.debug(methodName, "After call to the delegator.",
						" Result Ontained i.e statusInfo - " + response);
				if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
					KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_GROUP_PROFILE_REQ_SUCC);

					//NEW: Extract groupProfileId from delegator response
					String groupProfileId = groupProfileDetailsResponse.getGrpProfileDetails() != null ?
							groupProfileDetailsResponse.getGrpProfileDetails().getGrpProfileId() : null;

					knLogger.debug(methodName, "AuthZ: Registering created group profile with ID: ", groupProfileId);

					//Use utility method to create setEntityList request (only if groupProfileId is available)
					if (groupProfileId != null && !groupProfileId.isEmpty()) {
						String formattedResourceId = "GP_"+corpId+"."+groupProfileId;
						List<String> adminList = new ArrayList<>();
						adminList.add(userId);
						KnAuthSdkReq setEntityListReq = null;
						if(isHierarchyIdPassed) {
							knLogger.debug(methodName, "Hierarchy ID is passed in request. Using ORGANIZATION as parent entity type and hierarchyId as parent entity id for AuthZ registration.");
							setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(),
									formattedResourceId,KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),hierarchyId,null,adminList);
						} else {
							setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(),
									formattedResourceId,KnAuthServiceConstants.Entity_Type.AGENCY.value(),corpId,null,adminList);
						}
						try {
						authZClientUtil.setEntityList(setEntityListReq, txnInfo);
						knLogger.debug(methodName, "AuthZ: Successfully registered group profile ", formattedResourceId, " with AuthZ");
					} catch (Exception e) {
						knLogger.error(methodName, "AuthZ: Failed to register group profile with AuthZ (non-blocking): ", e);
					}
					} else {
						knLogger.warn(methodName, "  GroupProfileId not available from XDM - skipping AuthZ registration");
					}
				}
				setServiceError(subErrorMapper, response);
			} else {
				knLogger.error(methodName, "failureList - ", failureList);
				formInputValidationErrorStatusInfo(errorMapper, response);
				setFailureListInStatus(response, failureList);
			}
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

		} catch (KnCorpValidationException e) {
			knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
			setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
			knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
			setServiceError(e.getErrorCode(), response, errorMapper);

		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured - ",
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
	
	public KnJsonGroupProfileListResponse getGroupProfileList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headersMap, String corpId, String startIndex, String fetchSize, KnInContextIdInfo inContextIdInfo) {
		final String methodName = "getGroupProfileList()";
		knLogger.debug(methodName, "corpId :", corpId, " startIndex :", startIndex, " fetchSize :", fetchSize);
		KnJsonGroupProfileListResponse response = new KnJsonGroupProfileListResponse();
		Map<String, Object> inputMap = new HashMap<>();
		Collection<KnFailure> failureList = new ArrayList<>();
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.getGroupProfileList.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headersMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
        String hierarchyId=null;
        boolean isHierarchyIdPassed=false;
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");

		KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_PROFILE_LIST_REQ);
		try {
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
					.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);

			inputMap.put(APPLICATION_ID, txnInfo.getAppId());
			inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
			KnClientInfo clientInfo = authInfo.getClientInfo();
			if (clientInfo != null) {
				inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
				inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
			}
			KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
			knLogger.debug(methodName,
					"Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
			inputMap.put(CORPID, corpId);
			if (startIndex != null) {
				inputMap.put(START_INDEX, startIndex);
			}
			if (fetchSize != null) {
				inputMap.put(FETCH_SIZE100, fetchSize);
			}

            if (!isObjectNull(inContextIdInfo)) {
                String idType = inContextIdInfo.getIdType();
                knLogger.debug(methodName, "idType passed is  - ", idType);
                if (!isObjectNull(idType)) {
                    if (ID_TYPE_CONSTANT_TYPE3.equals(idType)) {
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
                    }
                }
            }
			knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
			validator.validate(inputMap);
			knLogger.debug(methodName, "After validating data.Data provided is valid");

			if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getGroupProfileList - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(), null,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getGroupProfileList");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }

				response = groupProfileMgmtDelegator.getGroupProfileList(txnInfo, authInfo, corpId, startIndex,fetchSize,hierarchyInterfaceType, hierarchyId);
				knLogger.debug(methodName, "After call to the delegator.",
						" Result Ontained i.e statusInfo - " + response);
				if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
					KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_PROFILE_LIST_REQ_SUCC);
				}
				setServiceError(subErrorMapper, response);
			} else {
				knLogger.error(methodName, "failureList - ", failureList);
				formInputValidationErrorStatusInfo(errorMapper, response);
				setFailureListInStatus(response, failureList);
			}
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

		} catch (KnCorpValidationException e) {
			knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
			setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
			knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
			setServiceError(e.getErrorCode(), response, errorMapper);

		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured - ",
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

	public KnJsonGroupProfileDetailsResponse getGroupProfileDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headersMap, String corpId, String grpProfileId, String grpProfileName, KnInContextIdInfo inContextIdInfo) {
		final String methodName = "getGroupProfileDetails()";
		knLogger.debug(methodName, "corpId :", corpId, " grpProfileId :", grpProfileId, " grpProfileName :", grpProfileName);
		KnJsonGroupProfileDetailsResponse response = new KnJsonGroupProfileDetailsResponse();
		Map<String, Object> inputMap = new HashMap<>();
		Collection<KnFailure> failureList = new ArrayList<>();
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.getGroupProfileDetails.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		if (grpProfileName != null) {
            reqDTO.setProfileName(grpProfileName);
        }
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headersMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");

		KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_PROFILE_REQ);
		try {
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
					.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);

			inputMap.put(APPLICATION_ID, txnInfo.getAppId());
			inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
			KnClientInfo clientInfo = authInfo.getClientInfo();
			if (clientInfo != null) {
				inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
				inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
			}
			KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
			knLogger.debug(methodName,
					"Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
			inputMap.put(CORPID, corpId);
			Boolean isProfileIdPresent=false;
			
			if (grpProfileId != null) {
				inputMap.put(GROUP_PROFILE_ID, grpProfileId);
				isProfileIdPresent=true;
			} 
			
			if (grpProfileName != null) {
				inputMap.put(GROUP_PROFILE_NAME, grpProfileName);
				isProfileIdPresent=true;
			} 
			
			if(!isProfileIdPresent)
			 {
				knLogger.error(methodName, "grpProfileName field in the request is NUll");
				List<String> inputParameters = new ArrayList<>();
				inputParameters.add("grpProfileName");
				inputParameters.add("grpProfileId");
				KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
				failureList.add(failure);
			}

			knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
			validator.validate(inputMap);
			knLogger.debug(methodName, "After validating data.Data provided is valid");

			if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getGroupProfileDetails - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                String formattedResourceId = "GP_"+corpId+"."+grpProfileId;
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(),
                        formattedResourceId, KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getGroupProfileDetails.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                knLogger.debug(methodName," User is authorized to get group profile details with user id -> ",userId);
				response = groupProfileMgmtDelegator.getGroupProfileDetails(txnInfo, authInfo, corpId, grpProfileId,grpProfileName,inContextIdInfo,hierarchyInterfaceType);
				knLogger.debug(methodName, "After call to the delegator.",
						" Result Ontained i.e statusInfo - " + response);
				if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
					KnStatisticsManagerImpl.getInstance()
							.increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_PROFILE_REQ_SUCC);
				}
				setServiceError(subErrorMapper, response);
			} else {
				knLogger.error(methodName, "failureList - ", failureList);
				formInputValidationErrorStatusInfo(errorMapper, response);
				setFailureListInStatus(response, failureList);
			}
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

		} catch (KnCorpValidationException e) {
			knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
			setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
			knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
			setServiceError(e.getErrorCode(), response, errorMapper);

		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured - ",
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

	/**
	 *
	 * @param txnInfo
	 * @param authInfo
	 * @param headerMap
	 * @param inContextIdInfo
	 * @param corpId
	 * @param groupNameList
	 * @param grpProfileId
	 * @param grpProfileName
	 * @param intfType
	 * @return
	 */
	@Override
	public KnStatusInfo createBulkGroups(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
										 KnInContextIdInfo inContextIdInfo, String corpId, List<String> groupNameList,
										 String grpProfileId, String grpProfileName, INTERFACE_TYPE intfType) {
		final String methodName = "createBulkGroups()";

		KnStatusInfo response = new KnStatusInfo();
		Map<String, Object> inputMap = new HashMap<>();
		Collection<KnFailure> failureList = new ArrayList<>();
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.createBulkGroups.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		if(groupNameList!=null && !groupNameList.isEmpty()) {
            reqDTO.setGroupNamesList(groupNameList);
        }
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headerMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");
        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_BULK_GROUPS_GROUP_PROFILE_REQ);

        try {
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
					.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
			inputMap.put(APPLICATION_ID, txnInfo.getAppId());
			inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
			KnClientInfo clientInfo = authInfo.getClientInfo();
			if (clientInfo != null) {
				inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
				inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
			}

            String hierarchyId = null;
            boolean isHierarchyIdPassed = false;
			KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
			knLogger.debug(methodName,
					"Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
			if (!isObjectNull(inContextIdInfo)) {
				String idType = inContextIdInfo.getIdType();
				knLogger.debug(methodName, "idType passed is  - ", idType);
				if (!isObjectNull(idType)) {
                    if(ID_TYPE_CONSTANT_TYPE3.equals(idType)){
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
                    }else{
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
			inputMap.put(CORPID, corpId);
			knLogger.debug(methodName, "11 - ", inputMap);
			if(null == grpProfileId && null == grpProfileName){
				knLogger.error(methodName, "ProfileId and Profile name both are not passed");
				KnFailure failure = formSubErrorForIds(EMPTY_GROUP_PROFILE_ID_NAME, subErrorMapper, null);
				failureList.add(failure);
			}
			if(null != grpProfileId){
				inputMap.put(GROUP_PROFILE_ID, grpProfileId);
			}
			if(null != grpProfileName){
				inputMap.put(GROUP_PROFILE_NAME, grpProfileName);
			}
			knLogger.debug(methodName, "22 - ", inputMap);
			if (groupNameList != null && !groupNameList.isEmpty()) {
				//Duplicate check for group name list
				String[] names = groupNameList.toArray(new String[groupNameList.size()]);
				checkDuplicate(names, DULPICATE_GROUP_NAME, failureList, subErrorMapper);
				List<Map<String, String>> grpNameListMap = new ArrayList<>();
				for(String name : groupNameList){
					Map<String, String> grpNameMap = new HashMap<>();
					grpNameMap.put(GROUP_NAME, name);
					grpNameListMap.add(grpNameMap);
				}
				inputMap.put(ADDED_GROUP_NAME_LIST, grpNameListMap);
			} else {
				knLogger.error(methodName, "Group name list not passed");
				KnFailure failure = formSubErrorForIds(EMPTY_GROUP_PROFILE_NAME_LIST, subErrorMapper, null);
				failureList.add(failure);
			}
			knLogger.debug(methodName, "Before validating data. - ", inputMap);
			validator.validate(inputMap);
			knLogger.debug(methodName, "After validating data.Data provided is valid");

			if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for createBulkGroups - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                String formattedGrpProfileId = (grpProfileId != null) ? "GP_"+corpId+"."+grpProfileId : null;
                List<KnResouceInfo> resourceInfoList = new ArrayList<>();
                resourceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(),
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(),
                        formattedGrpProfileId,null));
                resourceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                        KnAuthServiceConstants.Operation_Type.CREATE.value(),
                        null,null));
                KnAuthSdkReq checkBulkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId, corpId,resourceInfoList);
                if (!authZClientUtil.checkBulkPermission(checkBulkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to createBulkGroups.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }

				KnStatusInfo delegatorResponse = groupProfileMgmtDelegator.createBulkGroups(txnInfo, authInfo, inContextIdInfo, corpId,
						groupNameList, grpProfileId, grpProfileName, hierarchyInterfaceType, hierarchyId);

                if (!(delegatorResponse instanceof KnGroupListResponse)) {
                    knLogger.error(methodName, "Unexpected response type from delegator: " +
                            delegatorResponse.getClass().getName());
                    setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);
                    return response;
                }

                KnGroupListResponse groupListResponse = (KnGroupListResponse) delegatorResponse;
                response.setCode(groupListResponse.getCode());
                response.setMessage(groupListResponse.getMessage());
                response.setDetails(groupListResponse.getDetails());

                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + response);
                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    List<KnEntityAccessInfo> entityAccessInfoList = null;
                    if(groupListResponse.getGroupInfoList() != null && groupListResponse.getGroupInfoList().getGroupInfo() != null &&
                            groupListResponse.getGroupInfoList().getGroupInfo().length > 0){
                        entityAccessInfoList = new ArrayList<>();
                        KnGroupInfo[] groupInfos = groupListResponse.getGroupInfoList().getGroupInfo();
                        List<String> adminList = new ArrayList<>();
                        adminList.add(userId);
                        for(KnGroupInfo groupInfo : groupInfos){
                            if(groupInfo.getGroupId() != null){
                                String formattedGroupId = "G_"+corpId+"."+groupInfo.getGroupId();
                                KnEntityAccessInfo entityAccessInfo = new KnEntityAccessInfo();
                                List<KnParent> parentList = new ArrayList<>();
                                KnEntity entity = new KnEntity();
                                KnParent parent = new KnParent();
                                if(isHierarchyIdPassed) {
                                    parent.setParentEntityId(hierarchyId);
                                    parent.setParentEntityType(KnAuthServiceConstants.Entity_Type.ORGANIZATION.value());
                                } else {
                                    parent.setParentEntityId(corpId);
                                    parent.setParentEntityType(KnAuthServiceConstants.Entity_Type.AGENCY.value());
                                }
                                parentList.add(parent);
                                entity.setId(formattedGroupId);
                                entity.setEType(KnAuthServiceConstants.Entity_Type.TALKGROUP.value());
                                entityAccessInfo.setEntity(entity);
                                entityAccessInfo.setAddedParentList(parentList);
                                entityAccessInfo.setAdminList(adminList);
                                entityAccessInfoList.add(entityAccessInfo);
                            }
                        }
                        if(entityAccessInfoList != null && !entityAccessInfoList.isEmpty()) {
                            KnAuthSdkReq setEntityListReq = authZPopulateReqUtil.populateBulkSetEntityListReq(corpId,
                                    entityAccessInfoList);
                            try {
                                authZClientUtil.setEntityList(setEntityListReq, txnInfo);
                                knLogger.debug(methodName, "AuthZ: Successfully registered bulk groups with AuthZ");
                            } catch (Exception e) {
                                knLogger.error(methodName, "AuthZ: Failed to register bulk groups with AuthZ (non-blocking): ", e);
                            }
                        }
                    }
                }
				setServiceError(subErrorMapper, response);
			} else {
				knLogger.error(methodName, "failureList - ", failureList);
				formInputValidationErrorStatusInfo(errorMapper, response);
				setFailureListInStatus(response, failureList);
			}
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

		} catch (KnCorpValidationException e) {
			knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
			setServiceError(e, errorMapper, subErrorMapper, response, failureList);
			knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
			setServiceError(e.getErrorCode(), response, errorMapper);

		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

		} finally {
			if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_BULK_GROUPS_PROFILE_REQ_SUCC);
			} else {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
			}
			knLogger.debug(methodName, "Exit point");
		}
		return response;
	}

	/**
	 *
	 * @param txnInfo
	 * @param authInfo
	 * @param headersMap
	 * @param inContextIdInfo
	 * @param corpId
	 * @param grpProfileId
	 * @param grpProfileName
	 * @param startIndex
	 * @param fetchSize
	 * @param intfType
	 * @return
	 */

	public ICorpResponseDTO getProfileGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
													Map<String, String> headersMap, KnInContextIdInfo inContextIdInfo ,String corpId, String grpProfileId,
													String grpProfileName, String startIndex, String fetchSize, INTERFACE_TYPE intfType) {
		final String methodName = "getProfileGroupList()";
		knLogger.debug(methodName, "corpId :", corpId, "grpProfileId :", grpProfileId, "grpProfileName : ", grpProfileName, " startIndex :", startIndex, " fetchSize :", fetchSize);
		ICorpResponseDTO groupList = new KnJsonGrpListResponse();
		Map<String, Object> inputMap = new HashMap<>();
		Collection<KnFailure> failureList = new ArrayList<>();
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.getProfileGroupList.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		if(!StringUtils.isEmpty(grpProfileName)) {
			reqDTO.setProfileName(grpProfileName);
		}
		if(!StringUtils.isEmpty(grpProfileId)) {
			reqDTO.setProfileName(grpProfileId);
		}
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headersMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");

		KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_PROFILE_ASSOCIATED_GROUPS_REQ);
		try {
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
					.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);

			inputMap.put(APPLICATION_ID, txnInfo.getAppId());
			inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
			KnClientInfo clientInfo = authInfo.getClientInfo();
			if (clientInfo != null) {
				inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
				inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
			}
			KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
			knLogger.debug(methodName,
					"Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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

			inputMap.put(CORPID, corpId);

			if(null == grpProfileId && null == grpProfileName){
				knLogger.error(methodName, "ProfileId and Profile name both are not passed in the request");
				KnFailure failure = formSubErrorForIds(EMPTY_GROUP_PROFILE_ID_NAME, subErrorMapper, null);
				failureList.add(failure);
			}

			if (null != grpProfileId) {
				inputMap.put(GROUP_PROFILE_ID, grpProfileId);
			}
			if (null != grpProfileName) {
				inputMap.put(GROUP_PROFILE_NAME, grpProfileName);
			}
			if(null!=startIndex) {
				inputMap.put(START_INDEX, startIndex);
			}else {
				//populate default value if start index is empty or null
				startIndex = ONE;
			}
			if(null!=fetchSize) {
				inputMap.put(FETCH_SIZE100, fetchSize);
			}else {
				//populate default value if fetchsize is empty or null
				fetchSize = HUNDRED;
			}
			knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
			validator.validate(inputMap);
			knLogger.debug(methodName, "After validating data.Data provided is valid");
			if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getProfileGroupList - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupList, errorMapper);
                    return groupList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                String formattedResourceId = (grpProfileId != null) ? "GP_"+corpId+"."+grpProfileId : null;
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(), formattedResourceId,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getProfileGroupList.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupList, errorMapper);
                    return groupList;
                }
                knLogger.debug(methodName," User is authorized to get profile group list with user id -> ",userId);
				groupList = groupProfileMgmtDelegator.getProfileGroupList(txnInfo, authInfo,inContextIdInfo, corpId, grpProfileId, grpProfileName,
						startIndex, fetchSize, hierarchyInterfaceType);
				knLogger.debug(methodName, "After call to the delegator.",
						" Result Ontained i.e statusInfo - " + groupList);
				setServiceError(subErrorMapper, (KnStatusInfo) groupList);
			}else{
				knLogger.error(methodName, "failureList - ", failureList);
				formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) groupList);
				setFailureListInStatus((KnStatusInfo) groupList, failureList);
			}
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

		} catch (KnCorpValidationException e) {
			knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
			setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupList, failureList);
			knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupList);

		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
			setServiceError(e.getErrorCode(), (KnStatusInfo) groupList, errorMapper);

		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupList, errorMapper);

		} finally {
			if (((KnStatusInfo) groupList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.SUCCESS, "", "", latency);
                KnStatisticsManagerImpl.getInstance()
                        .increment(KnOMConstants.WPT_POCCORP_NUM_GET_GROUP_PROFILE_ASSOCIATED_GROUPS_REQ_SUCC);
			} else {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupList).getCode(), latency);
			}
			knLogger.debug(methodName, "Exit point");
		}
		return groupList;
	}

	/**
	 * Service implementation for create corp group with profile API.
	 *
	 * @param txnInfo
	 * @param authInfo
	 * @param headerMap
	 * @param corpId
	 * @param groupName
	 * @param groupMembers
	 * @param sublistIds
	 * @param inContextIdInfo
	 * @param sublistMemberProperties
	 * @param intfType
	 * @return
	 */
	@Override
	public KnStatusInfo createGroupWithProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String>
			headerMap, String corpId, String groupName, KnContactList groupMembers, KnStringArray
			sublistIds, KnInContextIdInfo inContextIdInfo, KnContactList sublistMemberProperties, INTERFACE_TYPE
			intfType, String grpProfileName, String grpProfileId, String grpShared,
			List<KnJsonGrpSharedCorpInfo> grpSharedCopList) {

		final String methodName = "createGroupWithProfile()";
		knLogger.info(methodName, "Entry point");
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setGroupName(groupName);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.createGroupWithMembers.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		if(!StringUtils.isEmpty(grpProfileName)) {
			reqDTO.setProfileName(grpProfileName);
		}
		if(!StringUtils.isEmpty(grpProfileId)) {
			reqDTO.setProfileName(grpProfileId);
		}
		if(!StringUtils.isEmpty(groupName)){
			List<String> groupNameList = new ArrayList<String>();
			groupNameList.add(groupName);
			reqDTO.setGroupNamesList(groupNameList);
		}
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headerMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");
		KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_GROUP_WITH_MEM_GROUP_PROFILE_REQ);
		KnStatusInfo groupInfo = new KnStatusInfo();

		Map<String, Object> inputMap = new HashMap<String, Object>();
		try {
			// if the corporate SOAP services are installed then fetch the hierarchy flag
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType =
					KnGeneralUtil.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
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
			knLogger.debug(methodName, "The createion of groups contact list contains the new  sublists Ids - "
					, sublistIds);
			if (!isObjectNull(sublistIds)) {
				getIdsForValidation(ADDED_SUBLISTS, sublistIds.getValue(), inputMap);
				//Duplicate of Sublist id passed to be added
				knLogger.debug(methodName, "Duplicate check for the addedSublistIds - ", sublistIds);
				checkDuplicate(sublistIds, DUPLICATE_SUBLIST_IDS, failureList, subErrorMapper);
			}
			knLogger.debug(methodName, "Corp Id passed is  - ", corpId);
			inputMap.put(CORPID, corpId);

			knLogger.debug(methodName, "Group Name passed in request - ", groupName);
			if (!KnCorpServiceCommonUtil.isNullOrEmpty(groupName)) {
				groupName = groupName.trim();
			}
			inputMap.put(GROUP_NAME, groupName);

			knLogger.debug(methodName, "grpProfileName - ", grpProfileName);
			if (!KnCorpServiceCommonUtil.isNullOrEmpty(grpProfileName)) {
				grpProfileName = grpProfileName.trim();
				inputMap.put(GROUP_PROFILE_NAME, grpProfileName);
			}

			knLogger.debug(methodName, "grpProfileId - ", grpProfileId);
			if (!KnCorpServiceCommonUtil.isNullOrEmpty(grpProfileId)) {
				grpProfileId = grpProfileId.trim();
				inputMap.put(GROUP_PROFILE_ID, grpProfileId);
			}

			if(null == grpProfileId && null == grpProfileName){
				knLogger.error(methodName, "ProfileId and Profile name both are not passed in the request");
				KnFailure failure = formSubErrorForIds(EMPTY_GROUP_PROFILE_ID_NAME, subErrorMapper, null);
				failureList.add(failure);
			}

			knLogger.debug(methodName, "The ContactList Ids to be added - ", groupMembers);
			KnContactList allMemberList = new KnContactList();
			Collection<KnContact> allMemberListColl = new ArrayList<KnContact>();
			Collection<String> supervisorColl = new ArrayList<String>();
			Collection<String> locWatcherColl = new ArrayList<>();
			List<String> broadcasterColl = new ArrayList<String>();
			List<String> callPermissionList = new ArrayList<>();
			List<String> isOsmAuthorizedList = new ArrayList<>();
			if (!isObjectNull(groupMembers)) {
				KnContact[] groupMemContactList = groupMembers.getContact();
				if (!isObjectNull(groupMemContactList)) {
					for (KnContact contact : groupMemContactList) {
						allMemberListColl.add(contact);
						String supervisor = contact.getSupervisor();
						String broadcaster = contact.getBroadcaster();
						String locWatcher = contact.getLocWatcher();
						if (!isObjectNull(broadcaster)) {
							broadcasterColl.add(broadcaster);
						}
						if (!isObjectNull(locWatcher)) {
							locWatcherColl.add(locWatcher);
						}
						if (!isObjectNull(contact.getIsOsmAuthorized())) {
							isOsmAuthorizedList.add(contact.getIsOsmAuthorized());
						}
						// If surevisor is null don't set for validation and also if supervisor value equal to
						// SUPERVISOR_EXCEPTIONAL_ALLOWED_VALUE don't set for validation because 2 is allowed
						// for dispatch group
						if (supervisor != null) {
							if (supervisor.equalsIgnoreCase(DISPATCHER.value()) || supervisor.equalsIgnoreCase(INTEROP.value())) {
								knLogger.debug(methodName,"supervisor is of of exceptional allowed type");
							}else {
                                supervisorColl.add(contact.getSupervisor());
                            }
						}
						if (!isObjectNull(contact.getCallPermission()))
							callPermissionList.add(contact.getCallPermission());
					}
				}
			}


			knLogger.debug(methodName, "sublistMemberProperties - ", sublistMemberProperties);
			if (!isObjectNull(sublistMemberProperties)) {
				KnContact[] listMemContactList = sublistMemberProperties.getContact();
				if (!isObjectNull(listMemContactList)) {
					for (KnContact contact : listMemContactList) {
						allMemberListColl.add(contact);
						knLogger.debug(methodName, "contact.getSupervisor() - ", contact.getSupervisor());
						String sup = contact.getSupervisor();
						String broadcaster = contact.getBroadcaster();
						String locWatcher = contact.getLocWatcher();
						if (!isObjectNull(broadcaster)) {
							broadcasterColl.add(broadcaster);
						}
						if (!isObjectNull(sup)) {
							supervisorColl.add(sup);
						}
						if (!isObjectNull(locWatcher)) {
							locWatcherColl.add(locWatcher);
						}
						String callPermossion = contact.getCallPermission();
						if (!isObjectNull(callPermossion))
							callPermissionList.add(callPermossion);
					}
				}
			}


			String[] broadcasterArr = broadcasterColl.toArray(new String[broadcasterColl.size()]);
			setBroadcasterValuesForValidation(BROADCASTER_LIST, broadcasterArr, inputMap);

			//Check for supervisors if it has values other than 1 or 2.
			String[] supervisorArr = new String[supervisorColl.size()];
			int supervisiorIndex = 0;
			for (String str : supervisorColl) {
				knLogger.debug(methodName, "supervisorArr value - ", str);
				supervisorArr[supervisiorIndex] = str;
				supervisiorIndex = supervisiorIndex + 1;
			}
			setSupervisorValuesForValidation(SUPERVISOR_LIST, supervisorArr, inputMap);
			// LocWatcher validation: it should be 0 or 1; otherwise error will popup.
			String[] locWatcherArr = new String[locWatcherColl.size()];
			int locWatcherIndex = 0;
			for (String locStr : locWatcherColl) {
				knLogger.debug(methodName, "locWatcherArr value - ", locStr);
				locWatcherArr[locWatcherIndex] = locStr;
				locWatcherIndex = locWatcherIndex + 1;
			}
			setLocWatcherValuesForValidation(LOCWATCHER_LIST, locWatcherArr, inputMap);

			if (!callPermissionList.isEmpty())
				setCallPermissionValuesForValidation(CALL_PERMISSION_LIST, callPermissionList, inputMap);
			if (!isOsmAuthorizedList.isEmpty()) {
				setIsOsmAuthorizeValuesForValidation(OSM_AUTHORIZE_LIST, isOsmAuthorizedList, inputMap);
			}

			KnContact[] allMemberListArr = new KnContact[allMemberListColl.size()];
			int i = 0;
			for (KnContact contact : allMemberListColl) {
				allMemberListArr[i] = contact;
				i = i + 1;
			}

			allMemberList.setContact(allMemberListArr);
			normalisedMdnListInContactListForValidation(MDN_LIST, allMemberList, inputMap, normalizer, KnCorpServiceConstants.CREATE_GROUP);

			Collection<String[]> strMdnList = new ArrayList<String[]>();
			//Check for duplicates values passed in the request.
			//Duplicate of mdn passed to be added
			if (groupMembers != null) {
				String[] contacts = convertContactListToStringToArray(groupMembers);
				knLogger.debug(methodName, "Duplicate check for the contacts - ", KnGDPRTemplate.mdnArray(contacts));
				checkDuplicate(contacts, DUPLICATE_GROUP_MEMBERS, failureList, subErrorMapper);
				if (!isObjectNull(contacts) && contacts.length > 0) {
					strMdnList.add(contacts);
				}
			}
			knLogger.debug(methodName, "After check Dpulicates failurelist - ", failureList);


			//Diuplicate check in sublistMemberProperties
			if (!isObjectNull(sublistMemberProperties)) {
				String[] sublistMembersProps = convertContactListToStringToArray(sublistMemberProperties);
				knLogger.debug(methodName, "Duplicate check for the sublistMembersProps - ", KnGDPRTemplate.mdnArray(sublistMembersProps));
				checkDuplicate(sublistMembersProps, DUPLICATE_SUBLIST_MEMBERS_PROPS, failureList, subErrorMapper);
				if (!isObjectNull(sublistMembersProps) && sublistMembersProps.length > 0) {
					strMdnList.add(sublistMembersProps);
				}
			}

			//setting custom parameters for validation if it is not null
			String masterListVersionId = txnInfo.getMasterListVersionId();
			knLogger.debug(methodName, "Master List VersionId passed is  - ", masterListVersionId);
			if (!isObjectNull(masterListVersionId)) {
				inputMap.put(MASTERLIST_VERSIONID, masterListVersionId);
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
                    }else {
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
				knLogger.debug(methodName, "Before validating data.Validator Object - ", KnGDPRTemplate.encodeInputMap(inputMap));
				validator.validate(inputMap);
				knLogger.debug(methodName, "After validating data.Data provided is valid");

				if (failureList == null || failureList.isEmpty()) {

                    HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headerMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headerMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error(methodName, "Authentication failed for createGroupWithProfile - CorpId: ", corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupInfo, errorMapper);
                        return groupInfo;
                    }
                    String userId = authValidationResponse.getUserId();
                    knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                    String formattedGrpProfileId = (grpProfileId != null) ? "GP_"+corpId+"."+grpProfileId : null;
                    List<KnResouceInfo> resourceInfoList = new ArrayList<>();
                    resourceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(),
                            KnAuthServiceConstants.Operation_Type.MODIFY.value(),
                            formattedGrpProfileId,null));
                    resourceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                            KnAuthServiceConstants.Operation_Type.CREATE.value(),
                            null,null));
                    KnAuthSdkReq checkBulkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId, corpId,resourceInfoList);
                    if (!authZClientUtil.checkBulkPermission(checkBulkPermissionReq, txnInfo, headers)) {
                        knLogger.error(methodName, "User is not authorized to createGroupWithProfile.");
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupInfo, errorMapper);
                        return groupInfo;
                    }

					knLogger.debug(methodName, "Calling the delegator to createGroup.");
					KnStatusInfo delegatorResponse = groupProfileMgmtDelegator.createGroupWithProfile(txnInfo, authInfo, corpId, groupName, groupMembers, sublistIds,
							inContextIdInfo, sublistMemberProperties, grpProfileName, grpProfileId, hierarchyInterfaceType, hierarchyId,
							grpShared, grpSharedCopList);

                    //Cast to KnJsonGroupProfileDetailsResponse to extract groupProfileId (type-safe check)
                    if (!(delegatorResponse instanceof KnGroupInfoResponse)) {
                        knLogger.error(methodName, "Unexpected response type from delegator: " +
                                delegatorResponse.getClass().getName());
                        setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, groupInfo, errorMapper);
                        return groupInfo;
                    }

                    KnGroupInfoResponse groupInfoResponse = (KnGroupInfoResponse) delegatorResponse;
                    groupInfo.setCode(groupInfoResponse.getCode());
                    groupInfo.setMessage(groupInfoResponse.getMessage());
                    groupInfo.setDetails(groupInfoResponse.getDetails());

                    knLogger.debug(methodName, "After call to the delegator to createGroup.",
                            " Result Ontained i.e statusInfo - ", groupInfo);

					if (KnCorpServiceConstants.SUCCESS.equals(groupInfo.getCode())) {
						KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_TOTAL_NUM_CREATE_BROADCAST_GRP_REQ_SUCC);

                        //Use utility method to create setEntityList request (only if groupProfileId is available)
                        String groupId = groupInfoResponse.getGroupInfo() != null ?
                                groupInfoResponse.getGroupInfo().getGroupId() : null;
                        if (groupId != null && !groupId.isEmpty()) {
                            String formattedResourceId = "G_"+corpId+"."+groupId;
                            List<String> adminList = new ArrayList<>();
                            adminList.add(userId);
                            KnAuthSdkReq setEntityListReq = null;
                            if(isHierarchyIdPassed) {
                                knLogger.debug(methodName, "Hierarchy ID is passed in request. Using ORGANIZATION as parent entity type and hierarchyId as parent entity id for AuthZ registration.");
                                setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                                        formattedResourceId,KnAuthServiceConstants.Entity_Type.ORGANIZATION.value(),hierarchyId,null,adminList);
                            } else {
                                setEntityListReq = authZPopulateReqUtil.populateSetEntityListReq(corpId, KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                                        formattedResourceId,KnAuthServiceConstants.Entity_Type.AGENCY.value(),corpId,null,adminList);
                            }
                            try {
                                authZClientUtil.setEntityList(setEntityListReq, txnInfo);
                                knLogger.debug(methodName, "AuthZ: Successfully registered group ", formattedResourceId, " with AuthZ");
                            } catch (Exception e) {
                                knLogger.error(methodName, "AuthZ: Failed to register group with AuthZ (non-blocking): ", e);
                            }
                        } else {
                            knLogger.warn(methodName, "  GroupId not available from XDM - skipping AuthZ registration");
                        }
					}
					setServiceError(subErrorMapper, groupInfo);
				} else {
					formInputValidationErrorStatusInfo(errorMapper, groupInfo);
					setFailureListInStatus(groupInfo, failureList);
				}
				latency = KnCorpServiceCommonUtil.getLatency(requestTime);

			} catch (KnCorpValidationException e) {
				knLogger.error(methodName, "KnCorpValidationException ocuured in createGroup :", e);
				setServiceError(e, errorMapper, subErrorMapper, groupInfo, failureList);
				knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupInfo);

			} catch (KnCorpDelegationException e) {
				knLogger.error(methodName, "KnCorpDelegationException ocuured in createGroup :", e);
				setServiceError(e.getErrorCode(), groupInfo, errorMapper);

			}
		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured while createGroup - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, groupInfo, errorMapper);

		} finally {
			if (groupInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.SUCCESS, "", "", latency);
				KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_CREATE_GROUP_WITH_MEM_GROUP_PROFILE_REQ_SUCC);
			} else {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.FAILURE, "", groupInfo.getCode(), latency);
			}
			knLogger.debug(methodName, "Exit point");
		}
		return groupInfo;
	}

	@Override
	public ICorpResponseDTO searchgroupprofile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap,
															 KnInContextIdInfo inContextIdInfo, String corpId, String startIndex, String fetchSize,
															 String grpProfileName, String grpType, INTERFACE_TYPE corpRest) {
        final String methodName = "searchgroupprofile()";
        knLogger.debug(methodName, "ENTRY :", " corpId", corpId, " startIndex ", startIndex, " fetchSize ", fetchSize, " grpProfileName ",
                grpProfileName, " grpType ", grpType);
        ICorpResponseDTO groupList = new KnJsonGroupProfileListResponse();
        Map<String, Object> inputMap = new HashMap<>();
        Collection<KnFailure> failureList = new ArrayList<>();
        KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
        reqDTO.setCorpId(corpId);
        reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.searchGroupProfile.value());
        reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
        if(!StringUtils.isEmpty(grpProfileName)) {
			reqDTO.setProfileName(grpProfileName);
		}
		if(!StringUtils.isEmpty(grpType)) {
			reqDTO.setGroupType(grpType);
		}
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
        KnGeneralUtil.headerPopulate(reqDTO, headersMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
        audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
                KnAuditHelper.STATUS.REQUEST, "", "");

        KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_GET_SEARCH_GROUP_PROFILES_REQ);
        try {
            KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
                    .getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);

            inputMap.put(APPLICATION_ID, txnInfo.getAppId());
            inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (clientInfo != null) {
                inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
                inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
            }
            KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
            knLogger.debug(methodName,
                    "Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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

            inputMap.put(CORPID, corpId);

            if (StringUtils.isEmpty(grpType) && StringUtils.isEmpty(grpProfileName)) {
                knLogger.error(methodName, "grpType and Profile name both are not passed");
                KnFailure failure = formSubErrorForIds(EMPTY_GROUP_PROFILE_TYPE_NAME, subErrorMapper, null);
                failureList.add(failure);
            }

            if (!StringUtils.isEmpty(grpType)) {
                inputMap.put(GROUP_TYPE, grpType);
            }
            if (!StringUtils.isEmpty(grpProfileName)) {
                inputMap.put(SEARCH_GROUP_PROFILE_NAME, grpProfileName);
            }
            if (!StringUtils.isEmpty(startIndex)) {
                inputMap.put(START_INDEX, startIndex);
            } else {
                //populate default value if start index is empty or null
                startIndex = ONE;
            }
            if (!StringUtils.isEmpty(fetchSize)) {
                inputMap.put(FETCH_SIZE100, fetchSize);
            } else {
                //populate default value if fetchsize is empty or null
                fetchSize = HUNDRED;
            }
            knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
            validator.validate(inputMap);
            knLogger.debug(methodName, "After validating data.Data provided is valid");
            if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for getUserProfileListByName - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupList, errorMapper);
                    return groupList;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId,
                        KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(), null,
                        KnAuthServiceConstants.Operation_Type.READ.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to getUserProfileListByName.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) groupList, errorMapper);
                    return groupList;
                }
                knLogger.debug(methodName," User is authorized to searchGroupProfile with user id -> ",userId);
                groupList = groupProfileMgmtDelegator.searchgroupprofile(txnInfo, authInfo, inContextIdInfo, corpId, grpType, grpProfileName,
                        startIndex, fetchSize, hierarchyInterfaceType);
                knLogger.debug(methodName, "After call to the delegator.",
                        " Result Ontained i.e statusInfo - " + groupList);
                setServiceError(subErrorMapper, (KnStatusInfo) groupList);
            } else {
                knLogger.error(methodName, "failureList - ", failureList);
                formInputValidationErrorStatusInfo(errorMapper, (KnStatusInfo) groupList);
                setFailureListInStatus((KnStatusInfo) groupList, failureList);
            }
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
            setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) groupList, failureList);
            knLogger.error(methodName, "Data sent by the client is not valid. Result : ", groupList);

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
            setServiceError(e.getErrorCode(), (KnStatusInfo) groupList, errorMapper);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, (KnStatusInfo) groupList, errorMapper);

        } finally {
            if (((KnStatusInfo) groupList).getCode().equals(KnCorpServiceConstants.SUCCESS)) {
                KnStatisticsManagerImpl.getInstance()
                        .increment(KnOMConstants.WPT_POCCORP_NUM_GET_SEARCH_GROUP_PROFILES_REQ_SUCC);
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.SUCCESS, "", "", latency);
            } else {
                audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.FAILURE, "", ((KnStatusInfo) groupList).getCode(), latency);
            }
            knLogger.debug(methodName, "Exit point");
        }
        return groupList;
    }

	public KnStatusInfo modifyGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headersMap, String corpId, KnJsonModifyGroupProfileInfo grpProfileInfo,
			KnInContextIdInfo inContextIdInfo) {
		final String methodName = "modifyGroupProfile()";
		knLogger.debug(methodName, "grpProfileInfo :", grpProfileInfo);
		KnStatusInfo response = new KnStatusInfo();
		Map<String, Object> inputMap = new HashMap<>();
		Collection<KnFailure> failureList = new ArrayList<>();
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.modifyGroupProfile.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		if (grpProfileInfo != null) {
			reqDTO.setProfileName(grpProfileInfo.getGrpProfileName());
			reqDTO.setGrpShared(grpProfileInfo.getGrpShared());
		}
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headersMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");

		KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_GROUP_PROFILE_REQ);
		try {
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
					.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);

			inputMap.put(APPLICATION_ID, txnInfo.getAppId());
			inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
			KnClientInfo clientInfo = authInfo.getClientInfo();
			if (clientInfo != null) {
				inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
				inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
			}
			KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
			knLogger.debug(methodName,
					"Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
			inputMap.put(CORPID, corpId);

			if (grpProfileInfo != null) {
				
				if (grpProfileInfo.getGrpProfileId() == null && grpProfileInfo.getGrpProfileName() == null) {
					knLogger.error(methodName, "grpProfileId and grpProfileName field in the request is NUll");
					List<String> inputParameters = new ArrayList<>();
					inputParameters.add("grpProfileId");
					inputParameters.add("grpProfileName");
					KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
					failureList.add(failure);
				}
				
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpProfileId())) {
					inputMap.put(GROUP_PROFILE_ID, grpProfileInfo.getGrpProfileId());
				}
				
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpProfileName())) {
					inputMap.put(GROUP_PROFILE_NAME, grpProfileInfo.getGrpProfileName());
				}
				
				if (!StringUtils.isEmpty(grpProfileInfo.getNewGrpProfileName())) {
					inputMap.put(NEW_GROUP_PROFILE_NAME, grpProfileInfo.getNewGrpProfileName());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpAvatar())) {
					inputMap.put(AVATAR, grpProfileInfo.getGrpAvatar());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpType())) {
					inputMap.put(GROUP_TYPE, grpProfileInfo.getGrpType());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpServiceType())) {
					inputMap.put(GROUP_SERVIEC_TYPE, grpProfileInfo.getGrpServiceType());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getGrpOSMListId())) {
					inputMap.put(OSMLISTID, grpProfileInfo.getGrpOSMListId());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getAudioCutIn())) {
					inputMap.put(AUDIO_CUT_IN, grpProfileInfo.getAudioCutIn());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getMcxGroup())) {
					inputMap.put(MCX_GROUP, grpProfileInfo.getMcxGroup());
				}
				if (!StringUtils.isEmpty(grpProfileInfo.getOverrideDND())) {
					inputMap.put(OVERRIDEDND, grpProfileInfo.getOverrideDND());
				}
				if (!isObjectNull(grpProfileInfo.getGrpShared())) {
					inputMap.put(GROUP_SHARED, grpProfileInfo.getGrpShared());
				}
				if (!isObjectNull(grpProfileInfo.getUgwInterop())) {
					inputMap.put(UGW_INTEROP, grpProfileInfo.getUgwInterop());
				}

				if(!isObjectNull(grpProfileInfo.getGrpSharedCopList())){
					Set<String> extCorpIdSet = new HashSet<>();
					Set<String> intCorpIdSet = new HashSet<>();
					for(KnJsonGrpSharedCorpInfo sharedCorpInfo :grpProfileInfo.getGrpSharedCopList()){
						if(!isObjectNull(sharedCorpInfo.getExtCorpID()))
							extCorpIdSet.add(sharedCorpInfo.getExtCorpID().trim());

						if(!isObjectNull(sharedCorpInfo.getIntCorpID()))
							intCorpIdSet.add(sharedCorpInfo.getIntCorpID());
					}

					if (!isObjectNull(extCorpIdSet)) {
						String[] sharedExtCorpIdArray = extCorpIdSet.toArray(new String[extCorpIdSet.size()]);
						getIdsForValidation(EXTCORPID_LIST, EXT_CORPID, sharedExtCorpIdArray, inputMap);

					}

					if (!isObjectNull(intCorpIdSet)) {
						String[] sharedIntCorpIdArray = intCorpIdSet.toArray(new String[intCorpIdSet.size()]);
						getIdsForValidation(CORPID_LIST, CORPID, sharedIntCorpIdArray, inputMap);

					}

					//TODO:validate grp properties

				}
			} else {
				knLogger.error(methodName, "grpProfileInfo field in the request is NUll");
				List<String> inputParameters = new ArrayList<>();
				inputParameters.add("grpProfileInfo");
				KnFailure failure = formSubErrorForIds(EMPTY_REQUEST_PARAMS, subErrorMapper, inputParameters);
				failureList.add(failure);
			}

			knLogger.debug(methodName, "Before validating data.Validator Object - ", validator);
				knLogger.info(methodName, "inContextIdInfo passed is  - ", inContextIdInfo);

				String hierarchyId = null;
				if (!isObjectNull(inContextIdInfo)) {
					String idType = inContextIdInfo.getIdType();
					if (!isObjectNull(idType)) {
						inputMap.put(ID_TYPE, idType);
						KnStringArray inContextIdList = inContextIdInfo.getInContextIdList();
						if ((!isObjectNull(inContextIdList)) && (!isObjectNull(inContextIdList.getValue()))
								&& (inContextIdList.getValue().length) > 0) {
							String[] inContextlist = inContextIdList.getValue();
							setInContextIdListIntoMapForValidation(ID_LIST_LIST, inContextlist, inputMap, idType);
							if (ID_TYPE_CONSTANT_TYPE3.equalsIgnoreCase(idType)) {
								hierarchyId = inContextlist[0];
								inputMap.put(HIERARCHYID, hierarchyId);
							}
						}
					}
				}

				validator.validate(inputMap);
				knLogger.debug(methodName, "After validating data.Data provided is valid");

				if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for modifyGroupProfile - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                String formattedGrpProfileId = "GP_"+corpId+"."+grpProfileInfo.getGrpProfileId();
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId, KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(),
                        formattedGrpProfileId, KnAuthServiceConstants.Operation_Type.MODIFY.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to modifygroupprofile");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }

					response = groupProfileMgmtDelegator.modifyGroupProfile(txnInfo, authInfo, corpId, grpProfileInfo,
							hierarchyInterfaceType, inContextIdInfo, hierarchyId);
				knLogger.debug(methodName, "After call to the delegator.",
						" Result Ontained i.e statusInfo - " + response);
				if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
					KnStatisticsManagerImpl.getInstance()
							.increment(KnOMConstants.WPT_POCCORP_NUM_MODIFY_GROUP_PROFILE_REQ_SUCC);
				}
				setServiceError(subErrorMapper, response);
			} else {
				knLogger.error(methodName, "failureList - ", failureList);
				formInputValidationErrorStatusInfo(errorMapper, response);
				setFailureListInStatus(response, failureList);
			}
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

		} catch (KnCorpValidationException e) {
			knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
			setServiceError(e, errorMapper, subErrorMapper, (KnStatusInfo) response, failureList);
			knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
			setServiceError(e.getErrorCode(), response, errorMapper);

		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured - ",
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

	/**
	 *
	 * @param txnInfo
	 * @param authInfo
	 * @param headersMap
	 * @param inContextIdInfo
	 * @param corpId
	 * @param groupIdList
	 * @param grpProfileId
	 * @param grpProfileName
	 * @param corpRest
	 * @return
	 */
	@Override
	public KnStatusInfo deleteBulkGroups(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, KnInContextIdInfo inContextIdInfo,
										 String corpId, List<String> groupIdList, String grpProfileId, String grpProfileName, INTERFACE_TYPE corpRest) {
		final String methodName = "deleteBulkGroups()";

		KnStatusInfo response = new KnStatusInfo();
		Map<String, Object> inputMap = new HashMap<>();
		Collection<KnFailure> failureList = new ArrayList<>();
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.deleteBulkGroups.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		if(groupIdList!=null && !groupIdList.isEmpty()) {
			reqDTO.setGroupIdList(groupIdList);
		}
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headersMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");
		KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_DELETE_BULK_GROUPS_GROUP_PROFILE_REQ);

		try {
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
					.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
			inputMap.put(APPLICATION_ID, txnInfo.getAppId());
			inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
			KnClientInfo clientInfo = authInfo.getClientInfo();
			if (clientInfo != null) {
				inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
				inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
			}


			KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
			knLogger.debug(methodName,
					"Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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
			inputMap.put(CORPID, corpId);
			if(null == grpProfileId && null == grpProfileName){
				knLogger.error(methodName, "ProfileId and Profile name both are not passed");
				KnFailure failure = formSubErrorForIds(EMPTY_GROUP_PROFILE_ID_NAME, subErrorMapper, null);
				failureList.add(failure);
			}
			if(null != grpProfileId){
				inputMap.put(GROUP_PROFILE_ID, grpProfileId);
			}
			if(null != grpProfileName){
				inputMap.put(GROUP_PROFILE_NAME, grpProfileName);
			}

			if (!isObjectNull(groupIdList)) {
				String[] grpIds = groupIdList.toArray(new String[groupIdList.size()]);
				getIdsForValidation(GROUP_IDS, GROUP_ID, grpIds, inputMap);
				knLogger.debug(methodName, "Duplicate check for the groupIds - ", grpIds);
				checkDuplicate(grpIds, DUPLICATE_GROUP_IDS, failureList, subErrorMapper);
			}

			knLogger.debug(methodName, "Before validating data. - ", inputMap);
			validator.validate(inputMap);
			knLogger.debug(methodName, "After validating data.Data provided is valid");

			if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                    KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(CAT_ACCESS_TOKEN));
                    if (!authValidationResponse.isSuccess()) {
                        knLogger.error(methodName, "Authentication failed for deleteBulkGroups - CorpId: ", corpId);
                        setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                        return response;
                    }
                    String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                String formattedGrpProfileId = "GP_"+corpId+"."+grpProfileId;
                List<KnResouceInfo> resourceInfoList = new ArrayList<>();
                for(String groupId : groupIdList) {
                    String formattedGroupId = "G_"+corpId+"."+groupId;
                    resourceInfoList.add(authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.TALKGROUP.value(),
                            KnAuthServiceConstants.Operation_Type.DELETE.value(),
                            formattedGroupId,null));
                }
                KnResouceInfo groupProfilePermit = authZPopulateReqUtil.populateKnResouceInfoReq(KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(),
                        KnAuthServiceConstants.Operation_Type.MODIFY.value(),
                        formattedGrpProfileId,null);
                resourceInfoList.add(groupProfilePermit);
                KnAuthSdkReq checkBulkPermissionReq = authZPopulateReqUtil.populateCheckBulkPermissionReq(userId, corpId,resourceInfoList);
                if (!authZClientUtil.checkBulkPermission(checkBulkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to deleteBulkGroups.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }

				response = groupProfileMgmtDelegator.deleteBulkGroups(txnInfo, authInfo, inContextIdInfo, corpId,
						groupIdList, grpProfileId, grpProfileName, hierarchyInterfaceType);
				knLogger.debug(methodName, "After call to the delegator.",
						" Result Ontained i.e statusInfo - " + response);


                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    try {
                        // Use utility method to create deleteEntityList request
                        List<KnResouceInfo> knResouceInfoList = new ArrayList<>();
                        for (String groupId : groupIdList) {
                            String formattedGroupId = "G_" + corpId + "." + groupId;
                            KnResouceInfo resouceInfo = new KnResouceInfo();
                            resouceInfo.setResourceType(KnAuthServiceConstants.Entity_Type.TALKGROUP.value());
                            resouceInfo.setResourceId(formattedGroupId);
                            knResouceInfoList.add(resouceInfo);
                        }
                        KnAuthSdkReq authSdkReq = new KnAuthSdkReq();
                        authSdkReq.setCorpId(corpId);
                        authSdkReq.setResouceList(knResouceInfoList);
                        authZClientUtil.deleteEntityList(authSdkReq, txnInfo,headers);
                    } catch (Exception e) {
                        knLogger.error(methodName, "AuthZ: Failed to register group with AuthZ (non-blocking): ", e);
                    }
                }

				setServiceError(subErrorMapper, response);
			} else {
				knLogger.error(methodName, "failureList - ", failureList);
				formInputValidationErrorStatusInfo(errorMapper, response);
				setFailureListInStatus(response, failureList);
			}
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

		} catch (KnCorpValidationException e) {
			knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
			setServiceError(e, errorMapper, subErrorMapper, response, failureList);
			knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
			setServiceError(e.getErrorCode(), response, errorMapper);

		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

		} finally {
			if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.SUCCESS, "", "", latency);
				KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_DELETE_BULK_GROUPS_PROFILE_REQ_SUCC);
			} else {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
			}
			knLogger.debug(methodName, "Exit point");
		}
		return response;
	}

	@Override
	public KnStatusInfo deleteGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, KnInContextIdInfo inContextIdInfo, String corpId,
										   String grpProfileID, String grpProfileName, INTERFACE_TYPE corpRest) {
		final String methodName = "deleteGroupProfile()";

		KnStatusInfo response = new KnStatusInfo();
		Map<String, Object> inputMap = new HashMap<>();
		Collection<KnFailure> failureList = new ArrayList<>();
		KnCorpReqAuditDTO reqDTO = new KnCorpReqAuditDTO();
		reqDTO.setCorpId(corpId);
		reqDTO.setEventType(KnAuditConstant.GROUP_PROFILE_MGMT_TYPE.deleteGroupProfile.value());
		reqDTO.setEventId(KnAuditConstant.CORPSOAP_MGMT_EVENT_ID.GROUP_PROFILE_MGMT.value());
		if(grpProfileID!=null) {
			reqDTO.setProfileId(grpProfileID);
		}
		if(grpProfileName!=null){
			reqDTO.setGroupName(grpProfileName);
		}
		knLogger.debug(methodName, "--->reqDTO - ", reqDTO);
		KnGeneralUtil.headerPopulate(reqDTO, headersMap);
		long latency = 0;
		long requestTime = System.currentTimeMillis();
		audit.writeAuditMessage(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
				KnAuditHelper.STATUS.REQUEST, "", "");
		KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_DELETE_GROUP_PROFILE_REQ);

		try {
			KnConstants.HIERARCHY_TYPE hierarchyInterfaceType = KnGeneralUtil
					.getHierarchyInterfaceType(KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP);
			inputMap.put(APPLICATION_ID, txnInfo.getAppId());
			inputMap.put(TRANSACTION_ID, txnInfo.getTxnId());
			KnClientInfo clientInfo = authInfo.getClientInfo();
			if (clientInfo != null) {
				inputMap.put(CLIENT_TYPE, clientInfo.getClientType());
				inputMap.put(PROTOCOL_VERSION, clientInfo.getProtocolVersion());
			}


			KnCredentialInfo credentialInfo = authInfo.getCredentialInfo();
			knLogger.debug(methodName,
					"Check for the KnCredentialInfo Object being passed credentialInfo - " + credentialInfo);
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
			inputMap.put(CORPID, corpId);

			if(null == grpProfileID && null == grpProfileName){
				knLogger.error(methodName, "ProfileId and Profile name both are not passed");
				KnFailure failure = formSubErrorForIds(EMPTY_GROUP_PROFILE_ID_NAME, subErrorMapper, null);
				failureList.add(failure);
			}
			if(grpProfileID!=null){
				inputMap.put(GROUP_PROFILE_ID, grpProfileID);
			}
			if(grpProfileName!=null){
				inputMap.put(GROUP_PROFILE_NAME, grpProfileName);
			}

			knLogger.debug(methodName, "Before validating data. - ", inputMap);
			validator.validate(inputMap);
			knLogger.debug(methodName, "After validating data.Data provided is valid");

			if (failureList.isEmpty()) {

                HttpHeaders headers = authZPopulateReqUtil.populateAuthZHeaders(headersMap);
                KnCorpAuthValidationResponse authValidationResponse = validateRequestAuthHeader.validateRequestAuthHeader(headersMap.get(CAT_ACCESS_TOKEN));
                if (!authValidationResponse.isSuccess()) {
                    knLogger.error(methodName, "Authentication failed for deleteGroupProfile - CorpId: ", corpId);
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }
                String userId = authValidationResponse.getUserId();
                knLogger.debug(methodName," user id fetched from header for authZ - ", userId);
                String formattedGrpProfileId = "GP_"+corpId+"."+grpProfileID;
                KnAuthSdkReq checkPermissionReq = authZPopulateReqUtil.populateCheckPermissionReq(userId, corpId, KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value(),
                        formattedGrpProfileId, KnAuthServiceConstants.Operation_Type.DELETE.value(), null);
                if (!authZClientUtil.checkPermission(checkPermissionReq, txnInfo, headers)) {
                    knLogger.error(methodName, "User is not authorized to delete group profile.");
                    setServiceError(KnCorpServiceConstants.ERROR_CODE_AUTHZ_ACCESS_ERROR,(KnStatusInfo) response, errorMapper);
                    return response;
                }

				response = groupProfileMgmtDelegator.deleteGroupProfile(txnInfo, authInfo, inContextIdInfo, corpId,
						grpProfileName, grpProfileID, hierarchyInterfaceType);
				knLogger.debug(methodName, "After call to the delegator.",
						" Result Ontained i.e statusInfo - " + response);

                if (KnCorpServiceConstants.SUCCESS.equals(response.getCode())) {
                    try {
                        // Use utility method to create deleteEntityList request
                        List<KnResouceInfo> knResouceInfoList = new ArrayList<>();
                        KnResouceInfo resouceInfo = new KnResouceInfo();
                        resouceInfo.setResourceType(KnAuthServiceConstants.Entity_Type.GROUP_PROFILE.value());
                        resouceInfo.setResourceId(formattedGrpProfileId);
                        knResouceInfoList.add(resouceInfo);
                        KnAuthSdkReq authSdkReq = new KnAuthSdkReq();
                        authSdkReq.setCorpId(corpId);
                        authSdkReq.setResouceList(knResouceInfoList);
                        authZClientUtil.deleteEntityList(authSdkReq, txnInfo,headers);
                    } catch (Exception e) {
                        knLogger.error(methodName, "AuthZ: Failed to register group with AuthZ (non-blocking): ", e);
                    }
                }

				setServiceError(subErrorMapper, response);
			} else {
				knLogger.error(methodName, "failureList - ", failureList);
				formInputValidationErrorStatusInfo(errorMapper, response);
				setFailureListInStatus(response, failureList);
			}
			latency = KnCorpServiceCommonUtil.getLatency(requestTime);

		} catch (KnCorpValidationException e) {
			knLogger.error(methodName, "KnCorpValidationException ocuured:", e);
			setServiceError(e, errorMapper, subErrorMapper, response, failureList);
			knLogger.error(methodName, "Data sent by the client is not valid. Result : ", response);

		} catch (KnCorpDelegationException e) {
			knLogger.error(methodName, "KnCorpDelegationException ocuured:", e);
			setServiceError(e.getErrorCode(), response, errorMapper);

		} catch (Exception e) {
			knLogger.error(methodName, "Unexpected Exception occured - ",
					new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
			setServiceError(ERROR_CODE_INTERNAL_SERVER_ERROR, response, errorMapper);

		} finally {
			if (response.getCode().equals(KnCorpServiceConstants.SUCCESS)) {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.SUCCESS, "", "", latency);
				KnStatisticsManagerImpl.getInstance().increment(KnOMConstants.WPT_POCCORP_NUM_DELETE_GROUP_PROFILE_REQ_SUCC);
			} else {
				audit.writeAuditMessageLatency(txnInfo.getTxnId(), KnAuditConstant.SUBSYSTEM_ID.CORPORATE.value(), reqDTO,
						KnAuditHelper.STATUS.FAILURE, "", response.getCode(), latency);
			}
			knLogger.debug(methodName, "Exit point");
		}
		return response;
	}
}
