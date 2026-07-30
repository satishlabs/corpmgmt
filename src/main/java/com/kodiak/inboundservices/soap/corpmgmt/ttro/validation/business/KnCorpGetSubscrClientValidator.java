/**************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 *************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;

import com.kodiak.common.commdto.request.IXDMRequestDTO;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.IXDMResponseDTO;
import com.kodiak.common.commdto.response.KnXDMCorpClientActResponseDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnContactDetailsPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMdnListPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPSubscriberInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnMdnDetailsPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnErrorCodes;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpContactInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.validator.KnActValidationException;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class KnCorpGetSubscrClientValidator {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpGetSubscrClientValidator.class);

    @Autowired
    private KnCorpSubsProvInfoUtil corpSubsProvInfoUtil;

    @Autowired
    private KnCorpContactInfoUtil contactInfoUtil;

    public IXDMResponseDTO validateGetSubscrClient(IXDMRequestDTO requestDTO, Connection SecConnection) {
        final String methodName = "validateGetSubscrClient(IXDMRequestDTO, KnPersisterTxn)";
        KnXDMCorpClientActResponseDTO resp = new KnXDMCorpClientActResponseDTO();
        IXDMResponseDTO responseDTO = new KnXDMCorpRespDTO();

        if (!(requestDTO instanceof KnCorpSubsResquestDTO)) {
            knLogger.error(methodName, "requestDTO not of type KnCorpSubsResquestDTO, requestDTO ", requestDTO.getClass());
            throw new RuntimeException("Invalid DTO");
        }
        knLogger.debug("input to  the validator" + (requestDTO instanceof KnCorpSubsResquestDTO));
        KnCorpSubsResquestDTO subsResquestDTO = (KnCorpSubsResquestDTO) requestDTO;
        KnIPSubscriberInfoDTO ipSubscriberInfoDTO = new KnIPSubscriberInfoDTO();
        ipSubscriberInfoDTO.setCorpId(Integer.valueOf(subsResquestDTO.getCorpId()));
        ipSubscriberInfoDTO.setMdnList(subsResquestDTO.getMdnList());

        knLogger.debug(methodName, "subsResquestDTO.getServiceAuthStatus()", subsResquestDTO.getServiceAuthStatus());
        knLogger.debug(methodName, "Calling corp library for validateGetSubscrClient");

        KnCorpResponseDTO respDTO = validateGetSubscrClient(ipSubscriberInfoDTO, SecConnection);

        knLogger.debug(methodName, "Calling corp library for validateGetSubscrClient" + respDTO);
        if (respDTO != null) {
            responseDTO.setResponseCode(respDTO.getStatusCode());
            responseDTO.setResponseStatus(respDTO.getStatus());
            responseDTO.setResponseDetails(respDTO.getFailureDetails());
        }
        return responseDTO;
    }

    public KnCorpResponseDTO validateGetSubscrClient(KnIPSubscriberInfoDTO ipSubscriberInfoDTO, Connection secondaryConnection) {
        String methodName = "validateGetSubscrClient(KnIPSubscriberInfoDTO, KnPersisterTxn)";
        knLogger.debug(methodName, "Fetch the corpProfile profile if cached or fetch from the DB the details" + ipSubscriberInfoDTO);
        KnCorpResponseDTO respDTO = new KnCorpResponseDTO();
        KnContactDetailsPersistDTO persistDTO = new KnContactDetailsPersistDTO();
        try {
            KnCorpProfileDTO corpProfile = corpSubsProvInfoUtil.getProfileDetails(ipSubscriberInfoDTO.getCorpId(), secondaryConnection);

            knLogger.debug(methodName, "Retrieved Corp Profile details - ", corpProfile);
            String xdmsHomePttId = corpProfile.getXdmsHome();

            KnCorpMdnListPersistDTO corpMdnListPersistDto = new KnCorpMdnListPersistDTO();
            corpMdnListPersistDto.setCorpId(ipSubscriberInfoDTO.getCorpId());
            corpMdnListPersistDto.setAddedMdnList(ipSubscriberInfoDTO.getMdnList());

            KnMdnDetailsPersistDTO pocMdnPersistDto = contactInfoUtil.getPoCSubscriberInfo(corpMdnListPersistDto, xdmsHomePttId, true, secondaryConnection);

            Collection<String> pocMdnList = pocMdnPersistDto.getMdnList();
            Collection<KnCorpSubscriberDTO> extMdnList = pocMdnPersistDto.getExternalMdnList();
            knLogger.debug(methodName, "pocMdnList- ", pocMdnList);

            pocMdnPersistDto = contactInfoUtil.getPoCSubscriberDetails(ipSubscriberInfoDTO.getMdnList(), xdmsHomePttId, true, secondaryConnection);

            persistDTO.setPocSubscMdnList(pocMdnList);
            persistDTO.setMdnClientTypeMap(pocMdnPersistDto.getMdnClientTypeMap());
            persistDTO.setContactCountInRequest(ipSubscriberInfoDTO.getMdnList().size());
            persistDTO.setSubsCorpId((ipSubscriberInfoDTO.getCorpId()));

            knLogger.debug(methodName, "Invoking ValidationFW. DTO - ", persistDTO);

            // Call the validate method to perform business validations
            validate(persistDTO, ipSubscriberInfoDTO.getMdnList(), ipSubscriberInfoDTO.getCorpId());

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while setting subscriber client settings - ", new KnException(KnErrorCodes.BOEntity.INTERNAL_ERROR, e.getMessage(), e));
            knLogger.error(methodName, "KnEX Exception occured while setting subscriber client settings - " + respDTO);
        }
        knLogger.debug(methodName, "After FW validate " + respDTO);
        return respDTO;
    }

    private void validate(KnContactDetailsPersistDTO persistDTO, List<String> mdnList, int requestedCorpId) throws KnActValidationException {
        final String methodName = "validate(KnContactDetailsPersistDTO, List<String>)";
        knLogger.info(methodName, "START:");
        Collection<String> pocSubscMdnList = persistDTO.getPocSubscMdnList();
        int subsCorpId = persistDTO.getSubsCorpId();

        // PoCMembershipValidator
        if (mdnList != null && !mdnList.isEmpty()) {
            knLogger.debug(methodName, "sublistMemberlist/AddedMdnList passed in request inputDTO is not empty");
            List<String> collect = mdnList.stream().filter(mdn -> !pocSubscMdnList.contains(mdn)).collect(Collectors.toList());
            if (!collect.isEmpty()) {
                knLogger.error(methodName, "MDN(s) not found in PoC subscriber list: ", collect);
                throw new KnActValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_POC_SUBSCRIBER, "Invalid PoCSubscriber: " + collect.toString(), null, null);
            }
        }

        if (subsCorpId != requestedCorpId) {
            knLogger.error(methodName, "CorpId in request does not match with subscriber corpId. Requested CorpId: ", requestedCorpId, " Subscriber CorpId: ", subsCorpId);
            throw new KnActValidationException(KnCorpServiceConstants.SUBSCRIBER_DOES_NOT_BELONG_TO_CORP, "Contacts not found in DB for the Corporate corpID: " + requestedCorpId, null, null);
        }
        knLogger.info(methodName, "EXIT:");
    }
}
