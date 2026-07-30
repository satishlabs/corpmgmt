/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnDetails;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnFailure;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnServiceErrorCode;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class KnCorpDelegatorTTROUtil {

    private static final KnLogger knLogger = KnLogger.getLogger(KnReqResPopulationUtil.class);

    private final KnCorpServiceError errorMapperUtil;

    public KnCorpDelegatorTTROUtil() {
        knLogger.info("KnCorpDelegatorTTROUtil", "Initializing KnCorpDelegatorTTROUtil");
        errorMapperUtil = KnCorpServiceError.getInstance("conf/service-error-code.xml", "conf/custom-service-error-code.xml");
    }


    public void populateXdmResp(KnStatusInfo resp, KnXDMCorpRespDTO xdmResp) {
        String methodName = "populateXdmResp(resp, xdmResp)";
        knLogger.debug(methodName, "Populating response. resp - ", resp, ", xdmResp - ", xdmResp);
        KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmResp.getResponseCode());
        resp.setCode(serviceError.getServiceErrorCode());
        resp.setMessage(serviceError.getErrorMsg());
    }

    public void populateTTROResp(KnStatusInfo resp, KnCorpResponseDTO respDto) {
        String methodName = "populateTTROResp(resp, respDto)";
        knLogger.debug(methodName, "Populating response. resp - ", resp, ", respDTO - ", respDto);
        KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(respDto.getStatusCode());
        resp.setCode(serviceError.getServiceErrorCode());
        resp.setMessage(serviceError.getErrorMsg());
    }

    public void populateXDMFailureDetails(KnStatusInfo resp, KnXDMCorpRespDTO xdmResp) {
        String methodName = "populateXDMFailureDetails(resp, xdmResp)";
        Collection<KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
        if (failureDetails != null && failureDetails.size() > 0) {
            KnDetails detailist = new KnDetails();
            KnFailure[] failureList = new KnFailure[failureDetails.size()];
            int i = 0;
            for (KnXDMFailureRespDTO xdmFailure : failureDetails) {
                KnFailure failure = new KnFailure();
                failure.setFcode(xdmFailure.getFcode());
                failure.setMsg(xdmFailure.getMsg());
                failure.setAttribute(xdmFailure.getAttribute());
//                failure.setValue(xdmFailure.getValue());
                failureList[i++] = failure;
            }
            detailist.setDetail(failureList);
            resp.setDetails(detailist);
        }
        knLogger.debug(methodName, "Exit: response- ", resp);
    }

    public void populateFailureDetails(KnStatusInfo resp, KnXDMCorpRespDTO xdmResp) {
        String methodName = "populateFailureDetails(resp, xdmResp)";
        // checking for multiple error code scenario
        if (KnConstants.CONSOL_VAL_ERROR_CODE.equalsIgnoreCase(xdmResp.getResponseCode())) {
            knLogger.info(methodName, "inside multiple validation error scenario");
            Collection<KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
            if (failureDetails != null && failureDetails.size() > 0) {
                KnDetails detaillist = new KnDetails();
                KnFailure[] failureList = new KnFailure[failureDetails.size()];
                int i = 0, j = 0;
                for (KnXDMFailureRespDTO xdmFailure : failureDetails) {
                    KnFailure failure = new KnFailure();
                    if (xdmFailure.getAttribute().equalsIgnoreCase("MasterListEtag")) {
                        knLogger.warn(methodName, "MasterListEtag Mismatch");
                        failure.setFcode(xdmFailure.getFcode());
                        failure.setMsg(xdmFailure.getMsg());
                        failure.setAttribute(xdmFailure.getAttribute());
                        failure.setValue(xdmFailure.getValue());
                    } else {
                        KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmFailure.getFcode());
                        //setting first error code as major code
                        if (j == 0) {
                            resp.setCode(serviceError.getServiceErrorCode());
                            resp.setMessage(serviceError.getErrorMsg());
                        }
                        failure.setFcode(serviceError.getServiceErrorCode());
                        failure.setMsg(serviceError.getErrorMsg());
                        //failure.setAttribute(xdmFailure.getAttribute());
                        if (xdmFailure.getValue() != null) {
                            failure.setValue(xdmFailure.getValue());
                        }
                        j++;
                    }

                    failureList[i++] = failure;
                }
                detaillist.setDetail(failureList);
                resp.setDetails(detaillist);
            }

        } else {
            populateXdmResp(resp, xdmResp);
            Collection<KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
            if (failureDetails != null && failureDetails.size() > 0) {
                KnDetails detaillist = new KnDetails();
                KnFailure[] failureList = new KnFailure[failureDetails.size()];
                int i = 0;
                for (KnXDMFailureRespDTO xdmFailure : failureDetails) {
                    KnFailure failure = new KnFailure();
                    KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmFailure.getFcode());
                    failure.setFcode(serviceError.getServiceErrorCode());
                    failure.setMsg(serviceError.getErrorMsg());
                    //failure.setAttribute(xdmFailure.getAttribute());
                    if (xdmFailure.getValue() != null) {
                        failure.setValue(xdmFailure.getValue());
                    }
                    failureList[i++] = failure;
                }
                detaillist.setDetail(failureList);
                resp.setDetails(detaillist);
            }
        }
    }
}
