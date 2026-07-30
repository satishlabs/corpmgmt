/**************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 *************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.common.KnJsonClientSettings;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.IXDMResponseDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMSubsProfileRespDTO;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetSubscrClientSettingsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPSubsProvInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpDelegatorTTROUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnSubsProvUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnCorpGetSubscrClientValidator;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

@Service
public class KnCorpSubClientSettingsService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubClientSettingsService.class);

    @Autowired
    private KnCorpGetSubscrClientValidator corpMediator;

    @Autowired
    private KnSubsProvUtil knSubsProvUtil;

    @Autowired
    private KnCorpDelegatorTTROUtil util;

    public ICorpResponseDTO getSubscrClientSettings(KnTransactionInfo transactionInfo,
                                                    String corpId, String subscriberMdn) throws KnCorpDelegationException, KnConnectionException {

        Connection secondaryConnection = null;
        ICorpResponseDTO response = new KnJsonGetSubscrClientSettingsResponse();
        final String methodName = "getSubscrClientSettings(KnTransactionInfo, KnAuthInfo, ...)";
        knLogger.info(methodName, "Entry point subscriberMdn - ", KnGDPRTemplate.mdn(subscriberMdn));
        KnCorpSubsResquestDTO infoDTO;
        IXDMResponseDTO subsProvInputDTO;
        KnXDMCorpRespDTO responseDTO = new KnXDMCorpRespDTO();
        KnXDMSubsProfileRespDTO provRespDTO;
        List<String> mdnList = new ArrayList<>();

        try {
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                secondaryConnection = KnDbManager.getSecondaryConnection();
            }

            // Request DTO
            infoDTO = new KnCorpSubsResquestDTO();
            mdnList.add(subscriberMdn);

            infoDTO.setCorpId(corpId);
            infoDTO.setSubscriberMdn(subscriberMdn);
            infoDTO.setMdnList(mdnList);
            knLogger.debug(methodName, "Prepared input DTO - ", infoDTO);

            //  Business Validation
            subsProvInputDTO = corpMediator.validateGetSubscrClient(infoDTO, secondaryConnection);

            if (subsProvInputDTO.getResponseStatus() != KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                handleFailureResponse(subsProvInputDTO, methodName, subsProvInputDTO, response, responseDTO, false);
                return response;
            }

            // Provisioning/DAO Call via util
            KnIPSubsProvInfoDTO subsProvInfoDTO = new KnIPSubsProvInfoDTO();
            subsProvInfoDTO.setMdn(infoDTO.getSubscriberMdn());
            subsProvInfoDTO.setCorpId(Integer.parseInt(infoDTO.getCorpId()));

            // This simulates the internal provisioning call (knSubsProvUtil)
            knLogger.debug(methodName, "Before knSubsProvUtil.getSubscrClientSettings()");

            provRespDTO = knSubsProvUtil.getSubscrClientSettings(subsProvInfoDTO, secondaryConnection);

            knLogger.debug(methodName, "After knSubsProvUtil.getSubscrClientSettings()", provRespDTO);

            if (provRespDTO.getResponseStatus() != KnConstants.RESPONSE_STATUS.SUCCESS.value()) {
                handleFailureResponse(provRespDTO, methodName, provRespDTO, response, responseDTO, true);
            }

            // Prepare and Process Success Response
            // Map success details from Provisioning DTO (provRespDTO) to Corporate Response DTO (response)
            // Populate the KnXDMCorpRespDTO (responseDTO) from the provisioning DTO (provRespDTO)
            responseDTO.setResponseStatus(provRespDTO.getResponseStatus());
            responseDTO.setResponseCode(provRespDTO.getResponseCode());
            responseDTO.setResponseMessage(provRespDTO.getResponseMessage());
            responseDTO.setMdn(provRespDTO.getMdn());

            if (provRespDTO.getRecordingStatus() != null) {
                responseDTO.setRecordingStatus(provRespDTO.getRecordingStatus().toString());
            }

            // Populate the final ICorpResponseDTO (response)
            KnJsonClientSettings clientSettings = new KnJsonClientSettings();

            // Set Etag (Version ID) in Transaction Info
            if (responseDTO.getEtag() != null) {
                transactionInfo.setVersionId(responseDTO.getEtag());
            }

            // Set Recording Status in Client Settings
            if (responseDTO.getRecordingStatus() != null) {
                String recordingStatus = responseDTO.getRecordingStatus();
                clientSettings.setRecordingStatus(recordingStatus);
                response.setSubscrClientSettings(clientSettings);
            }

            response.setMdn(responseDTO.getMdn());

            // Populate general status info using the corporate DTO
            util.populateXdmResp((KnStatusInfo) response, responseDTO);
            util.populateXDMFailureDetails((KnStatusInfo) response, responseDTO);

        } catch (KnConnectionException e) {
            knLogger.error(methodName, "Database Connection Exception occurred - ", e);
            throw e;
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                KnDbUtil.closeConnection(secondaryConnection);
            }
            knLogger.info(methodName, "Exit.");
        }
        return response;
    }

    private boolean handleFailureResponse(Object dto, String methodName, IXDMResponseDTO source, ICorpResponseDTO response, KnXDMCorpRespDTO responseDTO, boolean throwException) throws KnCorpDelegationException {
        knLogger.error(methodName, "Failure: ", source);
        responseDTO.setResponseMessage(source.getResponseMessage());
        responseDTO.setResponseCode(source.getResponseCode());
        responseDTO.setResponseStatus(source.getResponseStatus());
        util.populateFailureDetails((KnStatusInfo) response, responseDTO);
        if (throwException) {
            throw new KnCorpDelegationException(responseDTO.getResponseCode(), responseDTO.getResponseMessage());
        }
        return true;
    }
}

