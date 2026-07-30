/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.common.KnUserEmergencyAttributes;
import com.kodiak.common.commdto.response.KnXDMCorpEmergencyRespDTO;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMcpttFeaturePersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributesDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsEmergencyAttributesDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpContactInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnGenInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.validator.KnActValidationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnEmergencyBusinessValidator;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.kodiak.common.resources.KnConstants.EMERGENCY_CONF_TIMER_FEATURE;

@Service
public class KnCorpSubscrProfileTTROService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubscrProfileTTROService.class);

    private final KnCorpCommonInfoUtil commonInfoUtil;
    private final KnCorpContactInfoUtil contactInfoUtil;
    private final KnCorpSubsProvInfoUtil corpSubsProvInfoUtil;
    private final KnGenInfoUtil genInfoUtil;
    private final KnReqResPopulationUtil resPopulationUtil;


    public KnCorpSubscrProfileTTROService(KnCorpCommonInfoUtil commonInfoUtil, KnCorpContactInfoUtil contactInfoUtil, KnCorpSubsProvInfoUtil corpSubsProvInfoUtil, KnGenInfoUtil genInfoUtil) {
        this.commonInfoUtil = commonInfoUtil;
        this.contactInfoUtil = contactInfoUtil;
        this.corpSubsProvInfoUtil = corpSubsProvInfoUtil;
        this.genInfoUtil = genInfoUtil;
        this.resPopulationUtil = KnReqResPopulationUtil.getInstance();
    }

    /**
     * <b>Retrieves the emergency attributes for a subscriber based on the provided corporate ID.</b>
     * <p>
     * This method performs the following steps:
     * <ul>
     *   <li>Parses the corporate ID and establishes database connections if required.</li>
     *   <li>Fetches the corporate profile and retrieves the associated MDN.</li>
     *   <li>Fetches the subscriber profile using the MDN and validates the corporate ID.</li>
     *   <li>Retrieves emergency attributes and destination priorities for the subscriber.</li>
     *   <li>Constructs and populates the response DTO with the subscriber's emergency attributes.</li>
     *   <li>Handles feature flags and configuration for emergency timers.</li>
     * </ul>
     * Exception handling is present but currently commented out for custom exceptions.
     *
     * @param requestCorpId the corporate ID as a String
     * @param requestMDN    the MDN of the subscriber
     * @return an {@link ICorpResponseDTO} containing the subscriber's emergency attributes
     */
    public ICorpResponseDTO getSubsEmergencyAttributes(String requestCorpId, String requestMDN) throws KnCorpDelegationException {
        String methodName = "getSubsEmergencyAttributes(KnIPEmergencyInfoDTO, KnPersisterTxn)";
        knLogger.info(methodName,":-ENTRY : Input CorpID Passed -", requestCorpId);
        Connection primaryConnection = null;
        Connection secondaryConnection = null;
        KnXDMCorpEmergencyRespDTO respDTO = new KnXDMCorpEmergencyRespDTO();
        try {
            int corpId = Integer.parseInt(requestCorpId);

            // Establish database connections if required
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                primaryConnection = KnDbManager.getPrimaryConnection();
                secondaryConnection = KnDbManager.getSecondaryConnection();
            }

            // Fetch the Corporate Profile
            KnCorpProfileDTO corpProfile = commonInfoUtil.getProfileDetails(corpId, secondaryConnection);

            // Fetch the Subscriber Profile
            KnSubsProfileDTO subsProfile = commonInfoUtil.getSubsProfileDetails(requestMDN, secondaryConnection);
            int upmSharingEnabled = corpProfile.getUpmSharingEnabled();

            KnCorpMcpttFeaturePersistDTO emergencyMcpttFeaturePersistDTO = new KnCorpMcpttFeaturePersistDTO();
            emergencyMcpttFeaturePersistDTO.setCorpId(subsProfile.getCorpId());
            emergencyMcpttFeaturePersistDTO.setMdn(subsProfile.getMdn());
            emergencyMcpttFeaturePersistDTO.setActiveFS2(subsProfile.getActiveFS2());
            int subsClientType = subsProfile.getSubsClientType() != null
                    ? subsProfile.getSubsClientType()
                    : subsProfile.getClientType();
            emergencyMcpttFeaturePersistDTO.setSubsClientType(subsClientType);

            // Emergency Business Validation
            KnEmergencyBusinessValidator.validate(emergencyMcpttFeaturePersistDTO,upmSharingEnabled,corpId,requestMDN);

            knLogger.debug(methodName,"-Validation completed Successfully.");
            Collection<KnSubsDestEmergencyAttributesDTO> mdnEmergAttributes = corpSubsProvInfoUtil.getEmergAttributes(requestMDN, secondaryConnection);
            knLogger.debug(methodName, "-mdnEmergAttributes -", mdnEmergAttributes);
            KnSubsEmergencyAttributesDTO subsEmergencyAttributes = corpSubsProvInfoUtil.getSubsEmergencyAttributes(requestMDN, corpId, secondaryConnection);
            knLogger.debug(methodName,"-subsEmergencyAttributes - ", subsEmergencyAttributes);
            Map<String, Integer> destPriority = new HashMap<>();
            if (null != mdnEmergAttributes && !mdnEmergAttributes.isEmpty()) {
                destPriority = mdnEmergAttributes.stream().collect(Collectors.toMap(KnSubsDestEmergencyAttributesDTO::getEmergDest, KnSubsDestEmergencyAttributesDTO::getEmergDestPriority));
            }

            KnUserEmergencyAttributes knUserEmergencyAttributes = new KnUserEmergencyAttributes();
            if (null != subsEmergencyAttributes) {
                // Constructing Response DTO
                knUserEmergencyAttributes.setEmergInitPermission(subsEmergencyAttributes.getEmergInitPermission());
                knUserEmergencyAttributes.setEmergCancelPermission(subsEmergencyAttributes.getEmergCnclPermission());
                knUserEmergencyAttributes.setEmergCallType(subsEmergencyAttributes.getEmergCallType());
                knUserEmergencyAttributes.setEmergOriginBitSet(subsEmergencyAttributes.getEmergOriginBitSet());
                knUserEmergencyAttributes.setEmergTermBitSet(subsEmergencyAttributes.getEmergTermBitSet());
                knUserEmergencyAttributes.setEmergLMRBehavior(subsEmergencyAttributes.getEmergLmrBehaviour());
                knUserEmergencyAttributes.setEmergDestType(subsEmergencyAttributes.getEmergDestTypeIntf());
                knUserEmergencyAttributes.setEmergLMRBehavior(subsEmergencyAttributes.getEmergLmrBehaviour());
            }

            destPriority.forEach((dest, priority) -> {
                if (priority == com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.DESTINATION_PRIORITY.FIRST_PRIORITY.value()) {
                    knUserEmergencyAttributes.setPriDestination(dest);
                } else if (priority == com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.DESTINATION_PRIORITY.SECOND_PRIORITY.value()) {
                    knUserEmergencyAttributes.setSecDestination(dest);
                }
            });

            respDTO.setMdn(requestMDN);

            int clusterId = Integer.parseInt(System.getenv(KnConstants.CLUSTERID_ENV_NAME));
            Map<String, String> microServicesParamNameValueMap = genInfoUtil.retrieveMSSvcsCommonConfig(clusterId, primaryConnection);
            String emergencyFeatureFlag = microServicesParamNameValueMap.get(EMERGENCY_CONF_TIMER_FEATURE);

            boolean emergencyBit = Optional.ofNullable(corpProfile.getXdmCorpFS2Set())
                    .map(set -> KnGeneralUtil.getFeatureBitValue(set, KnConstants.XDMCORPFS2_SET.EMERGENCY_CONF_TIMER_FEATURE.value()))
                    .orElse(false);
            if (emergencyFeatureFlag.equals(com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.ENABLED_STRING) && emergencyBit) {
                String emergConfTimer = subsEmergencyAttributes.getEmergConfigTimer() != null ? subsEmergencyAttributes.getEmergConfigTimer() : microServicesParamNameValueMap.get(KnConstants.DEFAULT_EMERGENCY_TIMER);
                knUserEmergencyAttributes.setEmergConfigTimer(emergConfTimer);
            }
            knLogger.debug(methodName, ",emergencyFeatureFlag is :-", emergencyFeatureFlag, " emergencyBit is :-", emergencyBit);
            respDTO.setUserEmergencyAttributes(knUserEmergencyAttributes);
            respDTO.setResponseStatus(KnConstants.SUCCESS);
            respDTO.setResponseMessage("Success");
            respDTO.setResponseCode(KnCorpServiceConstants.SUCCESS);
            // Populate and return the response DTO
            return resPopulationUtil.getEmergencyAttributesResponsePopulation(respDTO,null);
        } catch (KnActValidationException e) {
            knLogger.error(methodName, ", Validation Exception occurred in getSubsEmergencyAttributes from DAO ", e.getErrorMessage());
            throw new KnCorpDelegationException(e.getErrorCode(), e.getErrorMessage());
        } catch (KnConnectionException e){
            knLogger.error(methodName, ", Connection Exception occured in getSubsEmergencyAttributes from DAO.", e.getErrorMessage());
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getErrorMessage());
        } catch (SQLException e){
            knLogger.error(methodName,", SQL Exception occured in getSubsEmergencyAttributes from DAO.", e.getMessage(), e);
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }catch (KnCorpDelegationException e){
            knLogger.error(methodName, ", KnCorpDelegationException occured in getSubsEmergencyAttributes from DAO.", e.getErrorMessage());
            throw new KnCorpDelegationException(e.getErrorCode(), e.getErrorMessage());
        } catch (Exception e) {
            knLogger.error(methodName, "A unknown error occured in getSubsEmergencyAttributes from DAO ", e.getMessage(), e);
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }finally {
            KnDbUtil.closeConnection(primaryConnection);
            KnDbUtil.closeConnection(secondaryConnection);
            knLogger.info(methodName,":-EXIT : getSubsEmergencyAttributes and closed connections successfully.");
        }
    }
}
