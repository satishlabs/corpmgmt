/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.response.KnXDMDeviceDetailsRespDTO;

import com.kodiak.common.exception.KnException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTRODeviceInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.*;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnDeviceBusinessValidator;
import com.kodiak.microservices.platform.logger.KnLogger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;


@Service
public class KnDeviceManagementService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubsMgmtTTROService.class);
    private static final int MAX_ATTEMPT_TO_DECODE = 10;

    @Autowired
    KnCorpDeviceinfoUtil deviceInfoUtil;

    @Autowired
    KnTTRODeviceInfoDAO KnTTRODeviceInfoDAO;

    public KnJsonDeviceInfoResponse getDeviceDetails(String corpId, String deviceId) throws KnCorpDelegationException {
        String methodName = "getDeviceDetails(KnIPCorpInfoDTO, KnPersisterTxn)";
        KnJsonDeviceInfoResponse knGetDeviceInfoResponse = new KnJsonDeviceInfoResponse();
        KnXDMDeviceDetailsRespDTO knXDMDeviceProvDTO = new KnXDMDeviceDetailsRespDTO();
        try {
            Connection secondaryConnection = null;

            if (com.kodiak.microservices.platform.timesten.KnDbManager.shouldUseSingleConnectionPerApi()) {
                secondaryConnection = com.kodiak.microservices.platform.timesten.KnDbManager.getSecondaryConnection();
            }
            KnTTRODeviceInfoDAO.setConnections(null, secondaryConnection);
            knXDMDeviceProvDTO = deviceInfoUtil.getDeviceInfo(corpId, deviceId);
            if (knXDMDeviceProvDTO.getDeviceAddlInfo() != null && knXDMDeviceProvDTO.getDeviceAddlInfo().getDeviceInfo() != null) {
                String decodedHexDeviceInfo = KnCorpCommonInfoUtil.decodeHexDeviceInfo(knXDMDeviceProvDTO.getDeviceAddlInfo().
                        getDeviceInfo().trim(), MAX_ATTEMPT_TO_DECODE);
                knXDMDeviceProvDTO.getDeviceAddlInfo().setDeviceInfo(decodedHexDeviceInfo);
            }

            if (knXDMDeviceProvDTO != null && knXDMDeviceProvDTO.getDeviceInfo() != null) {
                if (KnDeviceBusinessValidator.lmrInterFlagValidate(knXDMDeviceProvDTO.getDeviceInfo().getSubscriberFs2())) {
                    knXDMDeviceProvDTO.getDeviceInfo().setUgwInterop("1");
                } else if (knXDMDeviceProvDTO.getDeviceInfo().getSubscriberFs2() == null || knXDMDeviceProvDTO.getDeviceInfo().getSubscriberFs2().isEmpty()) {
                    knXDMDeviceProvDTO.getDeviceInfo().setUgwInterop("0");
                } else {
                    knXDMDeviceProvDTO.getDeviceInfo().setUgwInterop("0");
                }
            }
            knXDMDeviceProvDTO.setResponseCode("00000");
            knXDMDeviceProvDTO.setResponseMessage("Success");
            knGetDeviceInfoResponse = deviceInfoUtil.populateDecideDetailsResponse(knXDMDeviceProvDTO);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpBOException occured while retrieving Device Details - ", e);
            knGetDeviceInfoResponse = deviceInfoUtil.populateDecideDetailsResponse(knXDMDeviceProvDTO);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while retrieving Device Details - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            knGetDeviceInfoResponse = deviceInfoUtil.populateDecideDetailsResponse(knXDMDeviceProvDTO);
        }
        return knGetDeviceInfoResponse;
    }
}


