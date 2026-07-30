/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.common.KnXDMCorpActivationDTO;
import com.kodiak.common.commdto.response.KnXDMCorpClientActResponseDTO;
import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.dto.KnXDMSServiceConfigDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGetActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegatorUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.*;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnCorpActCodeBusinessValidator;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnActivationUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.Connection;
import java.sql.Timestamp;
import java.util.*;

import static com.kodiak.common.resources.KnConstants.*;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil.*;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;


@Service
public class KnCorpActivationService {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpActivationService.class);

    private final KnCorpActivationUtil corpActivationUtil;
    private final KnCorpActCodeBusinessValidator knCorpActCodeBusinessValidator;
    private final KnReqResPopulationUtil resPopulationUtil = KnReqResPopulationUtil.getInstance();
    private final KnCorpActivationUtil knCorpActivationUtil;
    private final KnCorpSubsProvInfoUtil corpSubsProvInfoUtil;

    @Autowired
    public KnCorpActivationService(KnCorpActivationUtil corpActivationUtil, KnCorpActCodeBusinessValidator knCorpActCodeBusinessValidator,
                                   KnCorpActivationUtil knCorpActivationUtil, KnCorpSubsProvInfoUtil corpSubsProvInfoUtil) {
        this.corpActivationUtil = corpActivationUtil;
        this.knCorpActCodeBusinessValidator = knCorpActCodeBusinessValidator;
        this.knCorpActivationUtil = knCorpActivationUtil;
        this.corpSubsProvInfoUtil = corpSubsProvInfoUtil;
    }

    public ICorpResponseDTO getActivationCode(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                              KnInContextIdInfo inContextIdInfo, KnStringArray listOfMdns, KnCorpDelegatorUtil util) throws KnCorpDelegationException {
        final String methodName = "getActivationCode(KnTransactionInfo , KnAuthInfo , String, KnStringArray, String, KnInContextIdInfo)";
        knLogger.info(methodName, "Entry point mdnList - ", listOfMdns == null ? listOfMdns : KnGDPRTemplate.mdnArray(listOfMdns.getValue()));
        Connection primaryConnection = null;
        Connection secondaryConnection = null;
        KnXDMCorpClientActResponseDTO result = new KnXDMCorpClientActResponseDTO();
        ICorpResponseDTO responseDTO = new KnGetActCodeListResponse();
        try {
            Collection<String> mdnList = new ArrayList<String>();
            String[] listOfMDNs = listOfMdns.getValue();
            if (listOfMDNs != null && listOfMDNs.length > 0) {
                mdnList.addAll(Arrays.asList(listOfMDNs));
            }

            if(com.kodiak.microservices.platform.timesten.KnDbManager.shouldUseSingleConnectionPerApi()) {
                primaryConnection = com.kodiak.microservices.platform.timesten.KnDbManager.getPrimaryConnection();
                secondaryConnection = com.kodiak.microservices.platform.timesten.KnDbManager.getSecondaryConnection();
            }

            KnCorpProfileDTO corpProfile = knCorpActivationUtil.getProfileDetails(Integer.parseInt(corpId), secondaryConnection);
            knLogger.debug( methodName, "Retrieved Corp Profile details - ", corpProfile);

            KnXDMSServiceConfigDTO xdmsServiceConfigDTO = knCorpActivationUtil.retrieveXDMSServiceConfig(primaryConnection);
            int maxContactPerRequest = xdmsServiceConfigDTO.getMaxContactPerRequest();
            knLogger.debug(methodName, "maxContactPerRequest - ", maxContactPerRequest);

            Collection<KnCorpSubscriberDTO> subscProfile = corpSubsProvInfoUtil.getSubscriberProfileInfo(mdnList, Integer.parseInt(corpId), secondaryConnection);
            knLogger.debug(methodName, "subscProfile - ", subscProfile.size());


            int clusterId = Integer.parseInt(System.getenv(CLUSTERID_ENV_NAME));

            String deviceSharingFlag = knCorpActivationUtil.retriveDeviceSharingFlag(clusterId, primaryConnection);

            Collection<String> pocMdnList = subscProfile.stream().map(KnCorpSubscriberDTO::getMdn).toList();
            knCorpActCodeBusinessValidator.getSubsActCodeBusinessValidation(result, pocMdnList,mdnList,maxContactPerRequest,mdnList.size(), subscProfile,
                    null, Integer.parseInt(deviceSharingFlag));

            knLogger.debug( methodName, "Validation completed Successfully.");


            //variable to hold the distinct client types.
            Set<Integer> clientTypes = new HashSet<Integer>();
            List<String> filteredMdns = new ArrayList<String>();
            for (KnCorpSubscriberDTO subscriberDTO : subscProfile) {
                if(subscriberDTO.getClientType() != SUBSCRIBERS_CLIENT_TYPE.SG_CLIENT.value() &&
                        subscriberDTO.getClientType() != SUBSCRIBERS_CLIENT_TYPE.SU_CLIENT.value())
                    filteredMdns.add(subscriberDTO.getMdn());
            }


            knLogger.info(methodName, "after filtering SU and SG mdns",filteredMdns );

            Collection<KnXDMCorpActivationDTO> activationCodeList = new ArrayList<KnXDMCorpActivationDTO>();
            Map<String, KnIPCorpActivationDTO> activationCodeDetailsMap = knCorpActivationUtil.getActivationCodeForCorpoateSubscriber(filteredMdns,primaryConnection);

            for (String mdn : filteredMdns) {
                knLogger.debug(methodName, "Processing MDN - ", KnGDPRTemplate.mdn(mdn));
                KnIPCorpActivationDTO actDTO = activationCodeDetailsMap.get(mdn);
                KnXDMCorpActivationDTO corpActivationDTO = new KnXDMCorpActivationDTO();
                corpActivationDTO.setMdn(mdn);
                if (actDTO != null) {
                    knLogger.debug("methodName", "Activation details found for MDN - ", KnGDPRTemplate.mdn(mdn));
                    String actCode = actDTO.getActivationCode();
                    if (actCode != null) {
                        corpActivationDTO.setActivationCode(actCode);
                    }

                    Timestamp exTime = actDTO.getExpiryTimestamp();
                    if (exTime != null) {
                        exTime.getTime();
                        corpActivationDTO.setExpiryTimestamp(String.valueOf(exTime.getTime()));
                    }
                    Timestamp activationTime = actDTO.getActivationTimestamp();
                    if (activationTime != null) {
                        corpActivationDTO.setActivationTimestamp(String.valueOf(activationTime.getTime()));
                    }
                }
                activationCodeList.add(corpActivationDTO);
            }
            result.setActCodeList(activationCodeList);
            populateSuccess(result);
        }catch (KnCorpDelegationException e) {
            knLogger.error( methodName, "KnCorpDelegationException occured while generating activation code - ", e);
            KnCorpActivationUtil.getFailureResponse(result,e);
        }
        catch (Exception e) {
            knLogger.error( methodName, "Unexpected Exception occured while generating activation code - ");
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Unexpected Error", e);
        } finally {
            if (com.kodiak.microservices.platform.timesten.KnDbManager.shouldUseSingleConnectionPerApi()) {
                KnDbUtil.closeConnection(primaryConnection);
                KnDbUtil.closeConnection(secondaryConnection);
            }
        }
        responseDTO = resPopulationUtil.getActivationCodeResponsePopulation(result, null);
        return responseDTO;
    }


}
