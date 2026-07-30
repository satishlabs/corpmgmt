/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;


import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.KnCorpSubsInfoRespDTO;
import com.kodiak.common.commdto.response.KnXDMCorpClientActResponseDTO;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnOPSubsProfileInfoDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Component;

@Component
public class KnCorpSubsProvRespUtil {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubsProvRespUtil.class);

    public KnCorpSubsInfoRespDTO populateRespSubscriberProfile(KnCorpSubsInfoRespDTO responseDTO, KnOPSubsProfileInfoDTO subsProfileInfoDTO) {
        String methodName = "populateRespSubscriberProfile(KnCorpSubsInfoRespDTO, KnOPSubsProfileInfoDTO)";
        knLogger.debug(methodName, "populating the XDM Response DTO ");
        if (subsProfileInfoDTO != null) {
            if (subsProfileInfoDTO.getCameraType() != null) {
                responseDTO.setCameraType(subsProfileInfoDTO.getCameraType());
            }
            responseDTO.setCameraInfo(subsProfileInfoDTO.getCameraInfo());
            responseDTO.setMdn(subsProfileInfoDTO.getMdn());
            responseDTO.setIMEI(subsProfileInfoDTO.getIMEI());
            responseDTO.setPoCHome(subsProfileInfoDTO.getPoCHome());
            responseDTO.setPresenceHome(subsProfileInfoDTO.getPresenceHome());
            responseDTO.setXDMSHome(subsProfileInfoDTO.getXDMSHome());
            responseDTO.setNetworkName(subsProfileInfoDTO.getNetworkName());
            responseDTO.setServiceAuthStatus(subsProfileInfoDTO.getServiceAuthStatus());
            responseDTO.setPublicSubscriptionType(subsProfileInfoDTO.getPublicSubscriptionType());
            responseDTO.setCorporateSubscriptionType(subsProfileInfoDTO.getCorporateSubscriptionType());
            responseDTO.setPairingInd(subsProfileInfoDTO.getPairingInd());
            responseDTO.setExtCorpId(subsProfileInfoDTO.getExtCorpId());
            responseDTO.setPayType(subsProfileInfoDTO.getPayType());
            responseDTO.setAffiliateId(subsProfileInfoDTO.getAffiliateId());
            responseDTO.setRoamingType(subsProfileInfoDTO.getRoamingTypes());
            responseDTO.setEmailAddress(subsProfileInfoDTO.getEmailAddress());
            responseDTO.setSubscriberClientType(subsProfileInfoDTO.getSubsClientType());
            responseDTO.setDispatchGroupMember(subsProfileInfoDTO.getDispatchGroupMember());
            responseDTO.setCorpId(String.valueOf(subsProfileInfoDTO.getCorpId()));
            responseDTO.setCorporateName(subsProfileInfoDTO.getCorporateName());
            responseDTO.setAccountId(subsProfileInfoDTO.getAccountId());
            responseDTO.setUserAgent(subsProfileInfoDTO.getUserAgent());
            responseDTO.setSubsCreationTime(subsProfileInfoDTO.getSubsCreationTime());
            responseDTO.setLastActivationTime(subsProfileInfoDTO.getLastActivationTime());
            responseDTO.setRoamingAllowed(subsProfileInfoDTO.getRoamingAllowed());
            responseDTO.setTpUser(subsProfileInfoDTO.getTpUser());
            responseDTO.setTpAccount(subsProfileInfoDTO.getTpAccount());
            responseDTO.setDispatchType(subsProfileInfoDTO.getDispatchType());
            responseDTO.setUserId(subsProfileInfoDTO.getUserId());
            responseDTO.setPoCStatusAU(subsProfileInfoDTO.getPoCStatusAU());
            responseDTO.setPoCStatusOP(subsProfileInfoDTO.getPoCStatusOP());
            responseDTO.setAliasMdn(subsProfileInfoDTO.getAliasMdn());
            responseDTO.setLicenseType(subsProfileInfoDTO.getLicenseType());
            responseDTO.setSegmtIndc(subsProfileInfoDTO.getFirstNetIndicator());
            responseDTO.setActiveFS(KnGeneralUtil.convertHexStringToLong(subsProfileInfoDTO.getActiveFS2()));
            responseDTO.setActiveFS2(subsProfileInfoDTO.getActiveFS2());
            responseDTO.setCorpAdminFS(KnGeneralUtil.convertHexStringToLong(subsProfileInfoDTO.getCorpAdminFS2()));
            responseDTO.setCorpAdminFS2(subsProfileInfoDTO.getCorpAdminFS2());
            responseDTO.setClientFS1(KnGeneralUtil.convertHexStringToLong(subsProfileInfoDTO.getClientFS2()));
            responseDTO.setClientFS2(subsProfileInfoDTO.getClientFS2());
            responseDTO.setSubsFeatureSet(KnGeneralUtil.convertHexStringToLong(subsProfileInfoDTO.getSubsFS2()));
            responseDTO.setSubsFeatureSet2(subsProfileInfoDTO.getSubsFS2());
            responseDTO.setMcId(subsProfileInfoDTO.getMcId());
            responseDTO.setMcpttId(subsProfileInfoDTO.getMcpttId());
            responseDTO.setMcVideoId(subsProfileInfoDTO.getMcVideoId());
            responseDTO.setMcDataId(subsProfileInfoDTO.getMcDataId());
            responseDTO.setMcpttCompliance(subsProfileInfoDTO.getMcpttCompliance());
            responseDTO.setIsDefaultProfile(subsProfileInfoDTO.getIsDefaultProfile());
            responseDTO.setUserProfileIndex(subsProfileInfoDTO.getUserProfileIndex());
            responseDTO.setUserProfileName(subsProfileInfoDTO.getUserProfileName());
            responseDTO.setDeviceId(subsProfileInfoDTO.getDeviceId());
            responseDTO.setExtGatewayId(subsProfileInfoDTO.getExtGatewayId());

        }
        knLogger.debug(methodName, "subs profile ", responseDTO);
        return responseDTO;
    }

    public KnCorpSubsInfoRespDTO populateSuccess(KnCorpSubsInfoRespDTO respDTO) {

        respDTO.setResponseStatus(KnConstants.SUCCESS);
        respDTO.setResponseMessage("Success");
        respDTO.setResponseCode("00000");
        return respDTO;
    }
}
