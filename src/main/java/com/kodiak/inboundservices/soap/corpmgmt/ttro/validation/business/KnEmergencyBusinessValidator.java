/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;

import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMcpttFeaturePersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnErrorCodes;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.validator.KnActValidationException;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

public class KnEmergencyBusinessValidator{

    private static final KnLogger knLogger = KnLogger.getLogger(KnEmergencyBusinessValidator.class);

    private static final String CORPORATE_SUBSCRIBER_MEMBERSHIP_VALIDATOR = "CorporateSubscriberMembershipValidator";
    private static final int[] allowedMDN = {0, 1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14, 15, 16};

    private KnEmergencyBusinessValidator() {
    }

    /**
     * <b>This method validates the corporate subscriber membership and client type for emergency features.</b>
     *
     * @param persistDTO        The DTO containing subscriber information.
     * @param upmSharingEnabled Flag indicating if UPM sharing is enabled (1 for enabled, 0 for disabled).
     * @param requestCorpId     The corporation ID from the request context.
     * @param requestMDN        The MDN (Mobile Directory Number) from the request context.
     * @throws KnActValidationException if validation fails due to membership or client type issues.
     */
    public static void validate(KnCorpMcpttFeaturePersistDTO persistDTO, int upmSharingEnabled, int requestCorpId,
                                String requestMDN) throws KnActValidationException {
        knLogger.debug("Entering KnEmergencyBusinessValidator.validate()");
        final String methodName = "validate";
        int subscribeCorpId = persistDTO.getCorpId();
        boolean isUPMSharingEnable = upmSharingEnabled == 1;
        int subsClientType = persistDTO.getSubsClientType();
        List<Integer> allAllowedMDN = Arrays.stream(allowedMDN).boxed().toList();
        knLogger.info(methodName,"upmSharingEnabled=", upmSharingEnabled, ", subscribeCorpId=", subscribeCorpId, ", requestCorpId=", requestCorpId, " requestMDN=", requestMDN);

        if (subscribeCorpId != requestCorpId && !isUPMSharingEnable && requestMDN != null) {
            knLogger.warn(methodName,"MDN:",requestMDN," does not belong to CorpId:", requestCorpId);
            throw new KnActValidationException(KnErrorCodes.Validator.SUBSCRIBER_DOES_NOT_BELONG_TO_CORP, "MDN: " + requestMDN + " does not belong to CorpId: " + requestCorpId
                    , CORPORATE_SUBSCRIBER_MEMBERSHIP_VALIDATOR, null, null);
        }
        if (!allAllowedMDN.contains(subsClientType)) {
            knLogger.warn(methodName, "MDN:", requestMDN, " has invalid client type: ", subsClientType);
            throw new KnActValidationException(KnErrorCodes.Validator.MEMBER_MDN_INVALID_CLIENT_TYPE, "MDN: " + requestMDN + " has invalid client type: " + subsClientType
                    , CORPORATE_SUBSCRIBER_MEMBERSHIP_VALIDATOR, null);
        }
        knLogger.debug(methodName,"Exit");
    }
}
