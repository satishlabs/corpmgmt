/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;

import com.kodiak.common.commdto.response.IXDMResponseDTO;
import com.kodiak.common.commdto.response.KnXDMCorpClientActResponseDTO;
import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegatorUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil;
import com.kodiak.microservices.platform.logger.KnLogger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import static com.kodiak.common.resources.KnConstants.ENABLED;

@Component
public class KnCorpActCodeBusinessValidator {
    private final static String licenseEnabled = "1";
    private static final int CLIENT_MAJOR_VERSION = 13;
    private static final int PROVISIONED = 0;
    private static final List<String> clientTypeList = List.of("5", "10", "15", "16");


    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpActCodeBusinessValidator.class);

        public void  getSubsActCodeBusinessValidation(KnXDMCorpClientActResponseDTO result, Collection<String> dbMdnList, Collection<String> inputMdnList, int maxAllowedContactsPerRequest,
                                                      int currentContactLimit, Collection<KnCorpSubscriberDTO> subscProfile,
                                                      String tempPwd, int deviceSharingFlag) throws KnCorpDelegationException{
            final String methodName = "getSubsActivationCodeBusinessValidation";
            knLogger.debug("printing all the input params : dbMdnList - ", dbMdnList,
                    " inputMdnList - ", inputMdnList,
                    " maxAllowedContactsPerRequest - ", maxAllowedContactsPerRequest,
                    " currentContactLimit - ", currentContactLimit,
                    " subscProfile - ", subscProfile,
                    " tempPwd - ", tempPwd);
            Collection<String> notFoundMDNList = new ArrayList<String>();
            Collection<KnXDMFailureRespDTO> failureRespDTOList = result.getFailureDetails();
            if(null == failureRespDTOList){
                failureRespDTOList = new ArrayList<KnXDMFailureRespDTO>();
                result.setFailureDetails(failureRespDTOList);
            }
            /*
            Business Validation 1  : KnPoCMemshipValidationRule
             */
            for (String mdn : inputMdnList) {
                if (!dbMdnList.contains(mdn)) {
                    knLogger.debug(methodName, "Mdn - ", mdn, " does not exist in the DB.");
                    notFoundMDNList.add(mdn);
                }
            }
            if (!notFoundMDNList.isEmpty()) {
                knLogger.error(methodName, "Invalid PoC Subscribers in request - ", notFoundMDNList);
                populateFailure(KnCorpActivationUtil.INVALID_POC_SUBSCRIBERS,"Invalid PoCSubscriber",notFoundMDNList.toString(), failureRespDTOList);
                throw new KnCorpDelegationException(KnCorpActivationUtil.INVALID_POC_SUBSCRIBERS,
                    "Invalid PoCSubscriber");
            }

            /*
            Business Validation 2 : KnMaxContPerReqValidationRule
             */

            if (currentContactLimit > maxAllowedContactsPerRequest) {
                knLogger.error(methodName, "Contacts/Members in the request exceeds the maximum contacts allowed per request...");
                populateFailure(KnCorpActivationUtil.MAX_CONTACT_PER_REQUEST_EXCEEDED,"Invalid PoCSubscriber",null, failureRespDTOList);
                throw new KnCorpDelegationException(KnCorpActivationUtil.MAX_CONTACT_PER_REQUEST_EXCEEDED,
                        "Invalid PoCSubscriber");
            }

            /*
            Business Validation 3: KnSubsActLicenseValidationRule //
             */

            Collection<String> licensedMdnsList = new ArrayList<>();
            Collection<String> wifiAndCCMdnList = new ArrayList<>();
            licensedMdnsList.addAll(subscProfile.stream().filter(getLicenseMdns(licenseEnabled))
                    .map(KnCorpSubscriberDTO::getMdn).collect(Collectors.toList()));
            wifiAndCCMdnList.addAll(subscProfile.stream().filter(getWifiAndCCMdns(clientTypeList, licenseEnabled))
                    .map(KnCorpSubscriberDTO::getMdn).collect(Collectors.toList()));

            if (deviceSharingFlag == ENABLED && !wifiAndCCMdnList.isEmpty() && tempPwd == null) {
                knLogger.debug(methodName, "Invalid ClientType");
                populateFailure(KnCorpActivationUtil.INVALID_CLIENT_TYPE,"InvalidClientType and PV version",licensedMdnsList.toString(), failureRespDTOList);
                throw new KnCorpDelegationException(KnCorpActivationUtil.INVALID_CLIENT_TYPE,
                        "InvalidClientType and PV version");
            }
            if (deviceSharingFlag == ENABLED && !licensedMdnsList.isEmpty() && tempPwd == null) {
                knLogger.debug(methodName, "Requested Mdn belongs to User License Type");
                populateFailure(KnCorpActivationUtil.SUBSCRIBER_IS_USER_LICENSE_TYPE,"Requested Mdn belongs to User License Type",licensedMdnsList.toString(), failureRespDTOList);
                throw new KnCorpDelegationException(KnCorpActivationUtil.SUBSCRIBER_IS_USER_LICENSE_TYPE,
                        "Requested Mdn belongs to User License Type");

            }

        }

    private static Predicate<KnCorpSubscriberDTO> getWifiAndCCMdns(List<String> clientTypeList, String licenseEnabled) {
        return subscriberDTO -> (licenseEnabled.equals(String.valueOf(subscriberDTO.getLicenseType())) && clientTypeList.contains(String.valueOf(subscriberDTO.getClientType()))
                && (subscriberDTO.getClientPVmajorVer() > CLIENT_MAJOR_VERSION || subscriberDTO.getServiceAuthStatus() == PROVISIONED));
    }

    private static Predicate<KnCorpSubscriberDTO> getLicenseMdns(String licenseEnabled) {
        return subscriberDTO -> (licenseEnabled.equals(String.valueOf(subscriberDTO.getLicenseType())))
                && (subscriberDTO.getClientPVmajorVer() > CLIENT_MAJOR_VERSION || subscriberDTO.getServiceAuthStatus() == PROVISIONED);
    }

    private void populateFailure(String fCode, String msg, String value, Collection<KnXDMFailureRespDTO> failureRespDTOList) {
            String methodName = "populateFailure";
            knLogger.debug(methodName," Entering method ");
        KnXDMFailureRespDTO knXDMFailureRespDTO = new KnXDMFailureRespDTO();
        knXDMFailureRespDTO.setFcode(fCode);
        knXDMFailureRespDTO.setMsg(msg);
        knXDMFailureRespDTO.setValue(value);
        failureRespDTOList.add(knXDMFailureRespDTO);
        knLogger.debug("methodName"," Exiting method ", knXDMFailureRespDTO);
    }

}
