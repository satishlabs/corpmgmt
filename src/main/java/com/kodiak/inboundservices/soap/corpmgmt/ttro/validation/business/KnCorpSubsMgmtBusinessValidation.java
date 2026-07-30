/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;


import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.KnCorpSubsUserDetailsRespDTO;
import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.api.KnCorpManagementServiceRestWS;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnContactDetailsPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnErrorCodes;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpContactInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.validator.KnActValidationException;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.util.*;
import java.util.stream.Collectors;


@Component
public class KnCorpSubsMgmtBusinessValidation {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpManagementServiceRestWS.class);

    @Autowired
    private KnCorpSubsProvInfoUtil corpSubsProvInfoUtil;


    @Autowired
    private KnCorpContactInfoUtil contactInfoUtil;

    public void validateSubscriberInput(KnCorpSubsResquestDTO xdmRequest, Connection primaryConnection, Connection secondaryConnection) throws KnDAOException {
        if (xdmRequest.getOperationType() != null && !xdmRequest.getOperationType().isEmpty()) {
            corpSubsProvInfoUtil.validateSubAuthStatus(Collections.singletonList(xdmRequest.getSubscriberMdn()), primaryConnection, secondaryConnection);
        }
    }

    public void getSubscriberDetailsBusinessValidation(KnCorpSubsResquestDTO xdmRequest) throws KnActValidationException, KnDAOException {
        final String methodName = "getSubscriberDetailsBusinessValidation";
        //TODO validation 1. AliasMdnChecker
        if (null != xdmRequest.getAliasMdn()) {
            List<String> aliasMdnList = new ArrayList<>();
            aliasMdnList.add(xdmRequest.getAliasMdn());
            Map<String, String> aliasMdnMap = contactInfoUtil.getMdnByUsingAliasMdn(aliasMdnList);

            knLogger.debug(methodName, "aliasMdnList: - ", KnGDPRTemplate.mdnList(aliasMdnList), "aliasMdnMap: ", KnGDPRTemplate.mdnMap(aliasMdnMap));
            if (aliasMdnMap == null) aliasMdnMap = new HashMap<>();
            Map<String, String> finalAliasMdnMap = aliasMdnMap;
            Collection<String> notExistsAliasMdn = new ArrayList<>();
            if (!aliasMdnList.isEmpty()) {
                notExistsAliasMdn.addAll(aliasMdnList.stream().filter(aliasMdn ->
                        !finalAliasMdnMap.containsKey(aliasMdn)).toList());
            }
            knLogger.debug(methodName, "notExistsAliasMdn: ", notExistsAliasMdn);
            if (!notExistsAliasMdn.isEmpty()) {
                knLogger.debug(methodName, "Requested alias MDN does not exists in DB");
                throw new KnActValidationException(KnErrorCodes.Validator.CONS_DATA_VAL_ERRORS,
                        "Requested alias MDN does not exists in DB", "", "");
            }
        }

        //TODO validation 2. UserIdChecker
        if (xdmRequest.getUserId() != null) {
            List<String> userIds = new ArrayList<>();
            userIds.add(xdmRequest.getUserId());
            Map<String, String> userIdMap = contactInfoUtil.getMdnByUsingUserId(userIds);
            if (userIdMap == null) userIdMap = new HashMap<>();
            Map<String, String> finaluserIdMap = userIdMap;
            Collection<String> notExistsuserId = new ArrayList<>();
            if (!userIds.isEmpty()) {
                notExistsuserId.addAll(userIds.stream().filter(userId ->
                        !finaluserIdMap.containsKey(userId)).toList());
            }
            knLogger.debug(methodName, "notExistsuserId: ", notExistsuserId);
            if (!notExistsuserId.isEmpty()) {
                knLogger.debug(methodName, "Requested UserId does not exists in DB");
                throw new KnActValidationException(KnErrorCodes.Validator.CONS_DATA_VAL_ERRORS,
                        "Requested UserId does not exists in DB", "", "");
            }
        }
    }

    public void getCorpSubsUserProfileBusinessValidation(KnContactDetailsPersistDTO persistDTO,String mdn, KnCorpSubsUserDetailsRespDTO respDTO) throws KnCorpDelegationException {
        String methodName = "getCorpSubsUserProfileBusinessValidation(KnContactDetailsPersistDTO, String, KnCorpSubsUserDetailsRespDTO)";
        List<Integer> clientTypeList = Arrays.asList(5,10,15,16); //dispatcher client types
        String licenseEnabled = "1"; //Enabled by default

        Collection<KnXDMFailureRespDTO> failureRespDTOList = respDTO.getFailureDetails();
        if(null == failureRespDTOList){
            failureRespDTOList = new ArrayList<KnXDMFailureRespDTO>();
            respDTO.setFailureDetails(failureRespDTOList);
        }
        /*
        1. KnPoCMemshipValidationRule --> This is not used we are throwing invalid subscriber from the controller itself durin dao call
         */

        /*
        2. KnSubsMemShipValidationRule
         */
        int subsCorpId = persistDTO.getSubsCorpId();
        int reqCorpId = persistDTO.getReqCorpId();
        knLogger.debug(methodName, "subsCorpId: ", subsCorpId, " reqCorpId: ", reqCorpId);
        if (subsCorpId != reqCorpId /*!isUPMSharingEnable*/) {
            knLogger.debug(methodName, "Request CorpID: ", reqCorpId);
            knLogger.debug(methodName, "Database CorpID: ", subsCorpId);
            knLogger.error(methodName, "mdn is not mapped to the requested corporate");
            populateFailure(KnErrorCodes.Validator.SUBSCRIBER_DOES_NOT_BELONG_TO_CORP, "mdn is not mapped to the requested corporate", mdn, failureRespDTOList);
            throw new KnCorpDelegationException(KnErrorCodes.Validator.SUBSCRIBER_DOES_NOT_BELONG_TO_CORP,
                    "mdn is not mapped to the requested corporate");
        }

        /*
        3. KnSubsAliasMdnValidationRule
         */
        Collection<String> aliasMdnList = persistDTO.getAliasMdnList();
        Map<String, String> aliasMdnMap = persistDTO.getAliasMdnMap();
        if(aliasMdnMap == null){
            aliasMdnMap = new HashMap<>();
        }
        Map<String, String> finalAliasMdnMap = aliasMdnMap;
        Collection<String> notExistsAliasMdn = new ArrayList<>();
        if(aliasMdnList != null && !aliasMdnList.isEmpty()){
            notExistsAliasMdn.addAll(aliasMdnList.stream().filter(aliasMdn ->
                    !finalAliasMdnMap.containsKey(aliasMdn)).toList());
        }
        knLogger.debug(methodName, "notExistsAliasMdn: ", notExistsAliasMdn);
        if (!notExistsAliasMdn.isEmpty()) {
            knLogger.error(methodName, "Requested alias MDN does not exists in DB");
            populateFailure(KnErrorCodes.Validator.ALIAS_MDN_DOES_NOT_EXISTS, "Requested alias MDN does not exists in DB", notExistsAliasMdn.toString(), failureRespDTOList);
            throw new KnCorpDelegationException(KnErrorCodes.Validator.ALIAS_MDN_DOES_NOT_EXISTS,
                    "Requested alias MDN does not exists in DB");
        }

        /*
         4. KnSubsUserIdValidationRule
         */

        Collection<String> userIdList = persistDTO.getUserIdList();
        Map<String, String> userIdMap = persistDTO.getUserIdMap();
        if(userIdMap == null){
            userIdMap = new HashMap<>();
        }
        Map<String, String> finalUserIdMap = userIdMap;
        Collection<String> notExistsUserId = new ArrayList<>();
        if(userIdList != null && !userIdList.isEmpty()){
            notExistsUserId.addAll(userIdList.stream().filter(userId ->
                    !finalUserIdMap.containsKey(userId)).collect(Collectors.toList()));
        }
        knLogger.debug(methodName, "notExistsUserId: ", notExistsUserId);
        if (!notExistsUserId.isEmpty()) {
            knLogger.debug(methodName, "Requested userId does not exists in DB");
            populateFailure(KnErrorCodes.Validator.USER_ID_DOES_NOT_EXISTS, "Invalid userId", notExistsUserId.toString(), failureRespDTOList);
            throw new KnCorpDelegationException(KnErrorCodes.Validator.USER_ID_DOES_NOT_EXISTS,
                    "Requested userId does not exists in DB");
        }
        /*
        5. KnWebDispatcherSystemValidationRule -- This validation is not valid for this API as per code.
         */

        /*
        6. KnSubsEntityLicenseValidationRule
         */

        int licenseType = persistDTO.getLicenseType();
        if (persistDTO.getAliasMdn() != null) {
            if (!clientTypeList.contains(persistDTO.getAllowedClientTypes())) {
                if (!licenseEnabled.equals(String.valueOf(licenseType))) {
                    knLogger.debug(methodName, "Subscriber is not user license type");
                    populateFailure(KnErrorCodes.Validator.SUBSCRIBER_IS_NOT_USER_LICENSE_TYPE, "Subscriber is not user license type", mdn, failureRespDTOList);
                    throw new KnCorpDelegationException(KnErrorCodes.Validator.SUBSCRIBER_IS_NOT_USER_LICENSE_TYPE,
                            "Subscriber is not user license type");
                }
            }
        }
    }

    private void populateFailure(String fCode, String msg, String value, Collection<KnXDMFailureRespDTO> failureRespDTOList) {
        String methodName = "populateFailure";
        KnXDMFailureRespDTO knXDMFailureRespDTO = new KnXDMFailureRespDTO();
        knXDMFailureRespDTO.setFcode(fCode);
        knXDMFailureRespDTO.setMsg(msg);
        knXDMFailureRespDTO.setValue(value);
        failureRespDTOList.add(knXDMFailureRespDTO);
    }

}