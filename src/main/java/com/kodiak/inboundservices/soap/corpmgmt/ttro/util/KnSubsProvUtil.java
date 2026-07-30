/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.response.KnXDMSubsProfileRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPSubsProvInfoDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

@Component
public class KnSubsProvUtil {

    private static final KnLogger knLogger = KnLogger.getLogger(KnSubsProvUtil.class);

    @Autowired
    private KnProvInfoUtil provInfoUtil;

    public KnXDMSubsProfileRespDTO getSubscrClientSettings(KnIPSubsProvInfoDTO subClientSettingsDTO, Connection secondaryConnection) throws KnCorpDelegationException {
        String methodName = "getSubscrClientSettings(subClientSettingsDTO, KnPersisterTxn)";
        knLogger.debug(methodName, "ENTRY: InputDTO ", subClientSettingsDTO);
        KnXDMSubsProfileRespDTO respDTO = null;

        try {
            if (subClientSettingsDTO.getMdn() != null && !subClientSettingsDTO.getMdn().isEmpty()) {
                respDTO = provInfoUtil.getSubscrClientSettings(subClientSettingsDTO.getMdn(), secondaryConnection);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new com.kodiak.common.exception.KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        knLogger.debug(methodName, "EXIT:  getSubscrClientSettings - ", respDTO);
        return respDTO;
    }
}


