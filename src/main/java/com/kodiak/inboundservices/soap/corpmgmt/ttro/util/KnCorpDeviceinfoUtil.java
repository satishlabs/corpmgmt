/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.common.KnXDMDeviceAddlInfoDTO;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.KnDeviceDetailsDTO;
import com.kodiak.common.commdto.response.KnXDMDeviceDetailsRespDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.exception.KnException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceAddlInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTRODeviceInfoDAO;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.CORP_SOAP_VERSION;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

@Component
public class KnCorpDeviceinfoUtil {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpDeviceinfoUtil.class);
    private KnCorpDelegatorTTROUtil corpDelegatorTTROUtil;

    public KnCorpDeviceinfoUtil() {
        this.corpDelegatorTTROUtil = ApplicationContextProvider.getApplicationContext().getBean(KnCorpDelegatorTTROUtil.class);
    }


    @Autowired
    private KnTTRODeviceInfoDAO ttroDeviceInfoDAO;
    KnQueuInfo xdmCORPQueueInfo = null;

    public KnXDMDeviceDetailsRespDTO getDeviceInfo(String corpId, String deviceId) throws KnDAOException {
        String methodName = "getDeviceInfo(KnIPDeviceInfoDTO)";
        KnXDMDeviceDetailsRespDTO response = ttroDeviceInfoDAO.getDeviceInfo(corpId, deviceId);
        knLogger.debug(methodName, "Output response: ", response.toString());
        return response;
    }

    public KnJsonDeviceInfoResponse populateDecideDetailsResponse(KnXDMDeviceDetailsRespDTO xdmResp) throws KnCorpDelegationException {
        String methodName = "getDeviceDetails(KnJsonDeviceInfoResponse)";
        KnDeviceInfoResponse resp = new KnDeviceInfoResponse();
        KnJsonDeviceInfoResponse response = new KnJsonDeviceInfoResponse();
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        try {

            if (xdmResp.getResponseCode() == "00000") {
                com.kodiak.common.commdto.response.KnXDMCorpRespDTO baseResp = new com.kodiak.common.commdto.response.KnXDMCorpRespDTO();
                baseResp.setResponseCode(xdmResp.getResponseCode());
                corpDelegatorTTROUtil.populateXdmResp(response, baseResp);
                KnDeviceDetailsDTO deviceInfo = xdmResp.getDeviceInfo();
                if (deviceInfo != null && deviceInfo.getDeviceId() != null) {
                    knLogger.info(methodName, "XDM Server returned device info for deviceId: ", deviceInfo.getDeviceId());
                    knLogger.debug(methodName, "Processing XDM Server response deviceInfo- ", deviceInfo.toString());
                    resp.setDeviceId(deviceInfo.getDeviceId());
                    resp.setDeviceType(deviceInfo.getDeviceType());
                    if (deviceInfo.getDeviceName() != null)
                        resp.setDeviceName(deviceInfo.getDeviceName());
                    if (deviceInfo.getDeviceSubscrMdn() != null)
                        resp.setDeviceSubscrMdn(deviceInfo.getDeviceSubscrMdn());
                    resp.setUgwInterop(deviceInfo.getUgwInterop());
                }
                knLogger.info(methodName, "XDM Server returned additional device info");
                KnXDMDeviceAddlInfoDTO deviceAddlnInfo = xdmResp.getDeviceAddlInfo();
                KnJsonDeviceAddlInfoResponse deviceAddlInfoResponse = new KnJsonDeviceAddlInfoResponse();
                knLogger.info(methodName, "additional device info: ", deviceAddlnInfo);
                knLogger.info(methodName, "Populating additional device info in response", deviceAddlInfoResponse);
                if (deviceAddlnInfo != null) {
                    knLogger.debug(methodName, "Processing XDM Server response deviceAddlnInfo- ", deviceAddlnInfo.toString());
                    if (deviceAddlnInfo.getDeviceIMEI1() != null)
                        deviceAddlInfoResponse.setDeviceIMEI1(deviceAddlnInfo.getDeviceIMEI1());
                    if (deviceAddlnInfo.getDeviceIMEI2() != null)
                        deviceAddlInfoResponse.setDeviceIMEI2(deviceAddlnInfo.getDeviceIMEI2());
                    if (deviceAddlnInfo.getDeviceInfo() != null)
                        deviceAddlInfoResponse.setDeviceInfo(deviceAddlnInfo.getDeviceInfo());
                    if (deviceAddlnInfo.getDeviceSerialNo() != null)
                        deviceAddlInfoResponse.setDeviceSerialNo(deviceAddlnInfo.getDeviceSerialNo());
                    if (deviceAddlnInfo.getDeviceVersion() != null)
                        deviceAddlInfoResponse.setDeviceVersion(deviceAddlnInfo.getDeviceVersion());
                }
                resp.setDeviceAddlInfo(deviceAddlInfoResponse);
                response.setDeviceInfo(resp);
                if (deviceInfo == null) {
                    response.setMessage("Requested DeviceId Information not found");
                }
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        knLogger.debug(methodName, "Sending resp ", resp);
        return response;
    }

}