/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import com.kodiak.common.commdto.common.KnIdDetailsDTO;
import com.kodiak.common.commdto.common.KnIdDetailsListDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnDetails;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnFailure;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetails;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyIDDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;

import java.util.*;

import lombok.NonNull;
import org.springframework.stereotype.Component;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

@Component
public class KnCorpCreateHierarchyUtil {
    private static final com.kodiak.microservices.platform.logger.KnLogger knLogger = com.kodiak.microservices.platform.logger.KnLogger.getLogger(KnReqResPopulationUtil.class);
    private final KnCorpServiceError errorMapperUtil;
    String kodiakWebAppsPath = System.getProperty("kodiakWebDir");
    String webAppPath = "";//"F:\\src\\PoC7.0\\PoCXDM\\inboundservices\\soap\\corpmgmt\\";
    KnCorpConfigInitialiser initializer = KnCorpConfigInitialiser.getInstance();
    String validatorConfigFile = webAppPath + initializer.getConfigValue(KnCorpServiceConstants.VALIDATOR_CONFIG_FILE);
    String errorConfigFile = webAppPath + initializer.getConfigValue(KnCorpServiceConstants.ERROR_CONFIG_FILE);
    String custErrorConfigFile = kodiakWebAppsPath + initializer.getConfigValue(KnCorpServiceConstants.CUST_ERROR_CONFIG_FILE);
    String businessErrorConfigFile = webAppPath + initializer.getConfigValue(KnCorpServiceConstants.BUSINESS_ERROR_CODE_CONFIG_FILE);
    String subErrorConfigFile = webAppPath + initializer.getConfigValue(KnCorpServiceConstants.SUB_ERROR_CODE_CONFIG_FILE);
    public KnCorpServiceError errorMapper;
    public KnCorpServiceSubError subErrorMapper;
    public KnCorpValidator validator;

    public KnCorpCreateHierarchyUtil() {
        knLogger.info("KnCorpDelegatorTTROUtil", "Initializing KnCorpDelegatorTTROUtil");
        errorMapperUtil = com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnCorpServiceError.class);
        this.errorMapper = KnCorpServiceError.getInstance(errorConfigFile, custErrorConfigFile);
        this.subErrorMapper = KnCorpServiceSubError.getInstance(subErrorConfigFile, businessErrorConfigFile);
        validator = KnCorpValidator.getInstance(validatorConfigFile);
    }

    public void validate(List<Map<String, Object>> inputMap) throws KnCorpValidationException {
        String methodName = "validate(inputMap)";
        knLogger.debug(methodName, "Validating input map: ", inputMap);

        try {
            for (Map<String, Object> map : inputMap) {
                try {
                    validator.validate(map);
                } catch (KnCorpValidationException e) {
                    knLogger.error(methodName, "Validation failed for map: ", map, " with exception: ", e);
                    throw e;
                }
            }
        } catch (KnCorpValidationException e) {
            knLogger.error(methodName, "Validation process terminated due to exception: ", e);
            throw e;
        }

        knLogger.debug(methodName, "Validation successful for input map: ", inputMap);
    }

    public void populateXdmResp(KnStatusInfo resp, com.kodiak.common.commdto.response.KnXDMCorpRespDTO xdmResp) {
        String methodName = "populateXdmResp(resp, xdmResp)";
        knLogger.debug(methodName, "Populating response. resp - ", resp, ", xdmResp - ", xdmResp);
        KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmResp.getResponseCode());
        resp.setCode(serviceError.getServiceErrorCode());
        resp.setMessage(serviceError.getErrorMsg());
        // In case of XDM validation failure, we want to pass the message.
        if (KnCorpServiceConstants.XDM_VALIDATION_TYPE.isXdmValidation(xdmResp.getResponseCode())){
            resp.setMessage(xdmResp.getResponseMessage());
        }
        if (xdmResp.getAdditionalInfo() != null && !xdmResp.getAdditionalInfo().isEmpty()){
            Map<String, Object> additionalInfo = xdmResp.getAdditionalInfo();
            resp.setAdditionalInfo(additionalInfo);
        }
    }

    public void populateXDMFailureDetails(KnStatusInfo resp, com.kodiak.common.commdto.response.KnXDMCorpRespDTO xdmResp) {
        String methodName = "populateXDMFailureDetails(resp, xdmResp)";
        Collection<com.kodiak.common.commdto.response.KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
        if (failureDetails != null && failureDetails.size() > 0) {
            KnDetails detailist = new KnDetails();
            KnFailure[] failureList = new KnFailure[failureDetails.size()];
            int i = 0;
            for (com.kodiak.common.commdto.response.KnXDMFailureRespDTO xdmFailure : failureDetails) {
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

    public void populateFailureDetails(KnStatusInfo resp, com.kodiak.common.commdto.response.KnXDMCorpRespDTO xdmResp) {
        String methodName = "populateFailureDetails(resp, xdmResp)";
        // checking for multiple error code scenario
        if (com.kodiak.common.resources.KnConstants.CONSOL_VAL_ERROR_CODE.equalsIgnoreCase(xdmResp.getResponseCode())) {
            knLogger.info(methodName, "inside multiple validation error scenario");
            Collection<com.kodiak.common.commdto.response.KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
            if (failureDetails != null && failureDetails.size() > 0) {
                KnDetails detaillist = new KnDetails();
                KnFailure[] failureList = new KnFailure[failureDetails.size()];
                int i = 0, j = 0;
                for (com.kodiak.common.commdto.response.KnXDMFailureRespDTO xdmFailure : failureDetails) {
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
            Collection<com.kodiak.common.commdto.response.KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
            if (failureDetails != null && failureDetails.size() > 0) {
                KnDetails detaillist = new KnDetails();
                KnFailure[] failureList = new KnFailure[failureDetails.size()];
                int i = 0;
                for (com.kodiak.common.commdto.response.KnXDMFailureRespDTO xdmFailure : failureDetails) {
                    KnFailure failure = new KnFailure();
                    KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmFailure.getFcode());
                    failure.setFcode(serviceError.getServiceErrorCode());
                    failure.setMsg(serviceError.getErrorMsg());
                    //failure.setAttribute(xdmFailure.getAttribute());
                    // In case of XDM validation failure, we want to pass the message.
                    if (KnCorpServiceConstants.XDM_VALIDATION_TYPE.isXdmValidation(xdmFailure.getFcode())){
                        failure.setMsg(xdmFailure.getMsg());
                    }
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

    private static void collectDataRecursively(KnJsonIdDetailsListRequest idDetailsList, Map<String, Object> commonDetailsMap, List<Map<String, Object>> collectedData, Set<String> processedIds) {
        if (idDetailsList != null && idDetailsList.getIdDetails() != null) {
            for (KnJsonIdDetailsRequest idDetails : idDetailsList.getIdDetails()) {
                if (processedIds.contains(idDetails.getIdKey())) {
                    continue;
                }
                processedIds.add(idDetails.getIdKey());
                Map<String, Object> detailsMap = new HashMap<>(commonDetailsMap);
                if(idDetails.getIdKey() != null && !idDetails.getIdKey().isBlank()) {
                    detailsMap.put(ID_KEY, idDetails.getIdKey());
                }
                if(idDetails.getExtId() !=null && !idDetails.getExtId().isBlank()) {
                    detailsMap.put(EXT_ID, idDetails.getExtId());
                }
                if(idDetails.getIdType() != null && !idDetails.getIdType().isBlank()) {
                    detailsMap.put(ID_TYPE, idDetails.getIdType());
                }
                if (idDetails.getStatus() != null && !idDetails.getStatus().isEmpty()) {
                    detailsMap.put(STATUS, idDetails.getStatus());
                }
                if (idDetails.getAlias() != null && !idDetails.getAlias().isEmpty()) {
                    detailsMap.put(ALIAS_NAME, idDetails.getAlias());
                }
                if (idDetails.getIdName() != null && !idDetails.getIdName().isEmpty()) {
                    detailsMap.put(ID_NAME, idDetails.getIdName());
                }
                if (idDetails.getAddedGeoCode() != null && !idDetails.getAddedGeoCode().isEmpty()) {
                    detailsMap.put(GEO_CODE, idDetails.getAddedGeoCode());
                }
                if (idDetails.getRemovedGeoCode() != null && !idDetails.getRemovedGeoCode().isEmpty()) {
                    detailsMap.put(GEO_CODE, idDetails.getRemovedGeoCode());
                }
                collectedData.add(detailsMap);
                collectDataRecursively(idDetails.getIdDetailsList(), commonDetailsMap, collectedData, processedIds);
            }
        }
    }

    public static List<Map<String, Object>> collectData(KnJsonIdDetailsListRequest idDetailsList, Map<String, Object> commonDetailsMap) {
        List<Map<String, Object>> collectedData = new ArrayList<>();
        Set<String> processedIds = new HashSet<>();
        collectDataRecursively(idDetailsList, commonDetailsMap, collectedData, processedIds);
        return collectedData;
    }

    public static void validateNoDuplicates(List<Map<String, Object>> inputMaps) throws IllegalArgumentException, KnCorpValidationException, KnCorpDelegationException {
        Set<Object> extIdSet = new HashSet<>();
        for (Map<String, Object> map : inputMaps) {
            Object extId = map.get(EXT_ID);
            if (extId != null && !extIdSet.add(extId)) {
                throw new KnCorpDelegationException(DUPLICATE_EXT_IDS, "Duplicate extIds not allowed: " + extId);
            }
        }
    }

    public static List<Map<String,Object>> collectModifiedData(List<KnJsonModifyIDDetailsRequest> modifiedIdDetailsList, Map<String, Object> commonDetailsMap) {
        List<Map<String, Object>> collectedData = new ArrayList<>();
        Set<String> processedIds = new HashSet<>();
        if (modifiedIdDetailsList != null && !modifiedIdDetailsList.isEmpty()) {
            for (KnJsonModifyIDDetailsRequest modifiedIdDetails : modifiedIdDetailsList) {
                Map<String, Object> detailsMap = getStringObjectMap(modifiedIdDetails);
                collectedData.add(detailsMap);
                if (modifiedIdDetails.getAddedChildRelation() != null &&
                        modifiedIdDetails.getAddedChildRelation().getIdDetailsList().getIdDetails().length != 0) {
                    KnJsonIdDetailsListRequest idDetailsList = modifiedIdDetails.getAddedChildRelation().getIdDetailsList();
                    collectDataRecursively(idDetailsList, commonDetailsMap, collectedData, processedIds);

                }
            }
        }
        return collectedData;
    }

    private static @NonNull Map<String, Object> getStringObjectMap(KnJsonModifyIDDetailsRequest modifiedIdDetails) {
        Map<String, Object> detailsMap = new HashMap<>();
        detailsMap.put(ID_KEY, modifiedIdDetails.getIdKey());
        if (modifiedIdDetails.getAlias() != null && !modifiedIdDetails.getAlias().isEmpty()) {
            detailsMap.put(ALIAS_NAME, modifiedIdDetails.getAlias());
        }
        if (modifiedIdDetails.getIdName() != null && !modifiedIdDetails.getIdName().isEmpty()) {
            detailsMap.put(ID_NAME, modifiedIdDetails.getIdName());
        }
        if (modifiedIdDetails.getAddedGeoCode() != null && !modifiedIdDetails.getAddedGeoCode().isEmpty()) {
            detailsMap.put(GEO_CODE, modifiedIdDetails.getAddedGeoCode());
        }
        if (modifiedIdDetails.getRemovedGeoCode() != null && !modifiedIdDetails.getRemovedGeoCode().isEmpty()) {
            detailsMap.put(GEO_CODE, modifiedIdDetails.getRemovedGeoCode());
        }
        return detailsMap;
    }

    public KnJsonIdDetailsList createHierarchyResponsePopulation(KnIdDetailsListDTO idDetailsListDTO) {
        String methodName = "createHierarchyResponsePopulation(KnIdDetailsListDTO)";
        if (idDetailsListDTO == null) {
            return null;
        }

        KnIdDetailsDTO[] idDetailsListDTOArr = idDetailsListDTO.getIdDetailsDto();
        if (idDetailsListDTOArr == null || idDetailsListDTOArr.length == 0) {
            return null;
        }

        KnJsonIdDetailsList idDetailsList = new KnJsonIdDetailsList();
        KnJsonIdDetails[] idDetailsArr = new KnJsonIdDetails[idDetailsListDTOArr.length];
        int index = 0;

        for (KnIdDetailsDTO idDetailsDTO : idDetailsListDTOArr) {
            if (idDetailsDTO == null) continue;

            KnJsonIdDetails idDetails = new KnJsonIdDetails();
            idDetails.setExtId(idDetailsDTO.getExtId());
            idDetails.setIdKey(idDetailsDTO.getHierarchyId() != null ?
                    idDetailsDTO.getHierarchyId() : String.valueOf(idDetailsDTO.getIdKey()));
            idDetails.setIdName(idDetailsDTO.getIdName());
            idDetails.setIdType(String.valueOf(idDetailsDTO.getIdType()));

            if (idDetailsDTO.getIdType() == Integer.valueOf(ID_TYPE_CONSTANT_TYPE1)) {
                idDetails.setStandAlone(String.valueOf(idDetailsDTO.getStandAlone() == 0));
            }

            if (idDetailsDTO.getSegmentIndicator() != null) {
                idDetails.setSegmentIndicator(idDetailsDTO.getSegmentIndicator());
            }
            idDetails.setGeoCode(idDetailsDTO.getGeoCode());

            // Recursive call for children
            KnJsonIdDetailsList childList = createHierarchyResponsePopulation(
                    idDetailsDTO.getIdDetailsListDto());
            idDetails.setIdDetailsList(childList);

            idDetailsArr[index++] = idDetails;
        }

        idDetailsList.setIdDetails(idDetailsArr);
        return idDetailsList;
    }
}
