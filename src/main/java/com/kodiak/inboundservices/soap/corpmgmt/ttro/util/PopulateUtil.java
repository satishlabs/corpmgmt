/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class PopulateUtil{

    private static final KnLogger knLogger = KnLogger.getLogger(PopulateUtil.class);

    private PopulateUtil() {
    }

    /**
     * <b>Populates a failure response object with the provided failure code, message, and value,
     * adds it to the given collection, and logs the entry and exit of the method.</b>
     *
     * @param fCode              the failure code to set in the response DTO
     * @param msg                the failure message to set in the response DTO
     * @param value              the value to set in the response DTO
     * @param failureRespDTOList the collection to which the populated failure response DTO will be added
     */
    public static void populateFailureResponse(String fCode, String msg, String value, Collection<KnXDMFailureRespDTO> failureRespDTOList) {
        String methodName = "populateFailure";
        knLogger.debug("{}:- Entering method ", methodName);
        KnXDMFailureRespDTO knXDMFailureRespDTO = new KnXDMFailureRespDTO();
        knXDMFailureRespDTO.setFcode(fCode);
        knXDMFailureRespDTO.setMsg(msg);
        knXDMFailureRespDTO.setValue(value);
        failureRespDTOList.add(knXDMFailureRespDTO);
        knLogger.debug("{}: Exiting method ,{}", methodName, knXDMFailureRespDTO);
    }
}
