/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.response.KnXDMSubsProfileRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnPOCSubscrAddlInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnOPSubsProfileInfoDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

@Component
public class KnProvInfoUtil {

    private static final KnLogger knLogger = KnLogger.getLogger(KnProvInfoUtil.class);

    @Autowired
    private KnPOCSubscrAddlInfoDAO provXDMServerDAO;

    public KnXDMSubsProfileRespDTO getSubscrClientSettings(String mdn, Connection secondaryConnection) throws KnCorpDelegationException {
        String methodName = "getSubscrClientSettings(mdn , boolean, KnPersisterTxn)";
        KnXDMSubsProfileRespDTO respDTO = new KnXDMSubsProfileRespDTO();
        knLogger.debug(methodName, "ENTRY : mdn ", KnGDPRTemplate.mdn(mdn));
        KnOPSubsProfileInfoDTO subsProfileInfoDTO;
        try {
            provXDMServerDAO.setConnections(null, secondaryConnection);
            subsProfileInfoDTO = provXDMServerDAO.getSubscrClientSettings(mdn);
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        respDTO.setMdn(mdn);
        respDTO.setRecordingStatus(subsProfileInfoDTO.getRecordingStatus());
        knLogger.debug(methodName, "EXIT : retrieve Recording Status -> ", respDTO);
        return respDTO;
    }
}
