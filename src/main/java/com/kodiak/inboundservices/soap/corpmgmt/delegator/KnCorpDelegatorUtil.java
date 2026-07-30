/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpDelegatorUtil.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Feb 22, 2011      7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GROUP_CAMPED;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.GROUP_NOT_CAMPED;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ID_TYPE_CONSTANT_TYPE1;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import static com.kodiak.common.resources.KnConstants.*;
import static com.kodiak.common.resources.KnConstants.IDLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

import java.util.*;

import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.KnXDMGetCorpFSResponse;
import com.kodiak.common.commdto.response.KnXDMGroupStatsRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorporateFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsongetGroupStatsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnServiceErrorCode;
import com.kodiak.common.commdto.common.KnIdDetailsDTO;
import com.kodiak.common.commdto.common.KnIdDetailsListDTO;
import com.kodiak.common.commdto.common.KnXDMAddlTalkGroupInfoDTO;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.common.commdto.response.KnXDMFailureRespDTO;
import com.kodiak.common.commdto.response.KnXDMRespDTO;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.common.commdto.common.KnAddedChildRelationDTO;
import com.kodiak.common.commdto.common.KnModifiedIdDetailsListDTO;
import com.kodiak.common.commdto.request.KnModifyHierarchyRequestDTO;


public class KnCorpDelegatorUtil {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpDelegatorUtil.class);


    private KnCorpServiceError errorMapperUtil;

    public KnCorpDelegatorUtil(KnCorpServiceError errorMapperUtil) {
        this.errorMapperUtil = errorMapperUtil;
        knLogger.info("KnCorpDelegatorUtil(errorMapperUtil)", "Initializing Util. ErrorMapper - ",
                errorMapperUtil);
    }



    public void populateXdmResp(KnStatusInfo resp, KnXDMCorpRespDTO xdmResp) {
        String methodName = "populateXdmResp(resp, xdmResp)";
        knLogger.debug(methodName, "Populating response. resp - ", resp, ", xdmResp - ", xdmResp);
        KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmResp.getResponseCode());
        resp.setCode(serviceError.getServiceErrorCode());
        resp.setMessage(serviceError.getErrorMsg());
        // Passing XDM validation error in response.
        if (KnCorpServiceConstants.XDM_VALIDATION_TYPE.isXdmValidation(xdmResp.getResponseCode())){
            resp.setMessage(xdmResp.getResponseMessage());
        }
    }

    public void populateXdmResp(KnStatusInfo resp, KnXDMRespDTO xdmResp) {
        String methodName = "populateXdmResp(resp, xdmResp)";
        knLogger.debug(methodName, "Populating response. resp - ", resp, ", xdmResp - ", xdmResp);
        KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmResp.getResponseCode());
        resp.setCode(serviceError.getServiceErrorCode());
        resp.setMessage(serviceError.getErrorMsg());
    }

    public KnCorpSubsResquestDTO getKnCorpSubsResquestDTO(KnTransactionInfo transactionInfo, String corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn, String userId) {
        KnCorpSubsResquestDTO xdmRequest = new KnCorpSubsResquestDTO();
        xdmRequest.setCorpId(corpId);
        if (subscriberMdn != null) {
            xdmRequest.setSubscriberMdn(subscriberMdn);
        } else if (aliasMdn != null) {
            xdmRequest.setAliasMdn(aliasMdn);
        } else if (userId != null) {
            xdmRequest.setUserId(userId.toLowerCase());
        }
        xdmRequest.setOperationType(String.valueOf(OPERATION_ID_GET_CORP_SUBSCRIBER_DETAILS));
        // setting custom parameters in the Map
        Map<String, Object> customParamMap = new HashMap<String, Object>();
        String masterListVersionId = transactionInfo.getMasterListVersionId();
        customParamMap.put(MASTERLISTVERSIONID, masterListVersionId);
        if (inContextIdInfo != null) {
            customParamMap.put(IDTYPE, inContextIdInfo.getIdType());
            KnStringArray idStrArrList = inContextIdInfo.getInContextIdList();
            if (idStrArrList != null && idStrArrList.getValue() != null && idStrArrList.getValue().length > 0) {
                Collection<String> idListCollection = Arrays.asList(idStrArrList.getValue());
                customParamMap.put(IDLIST, idListCollection);
            }
        }
        // customParamMap.put(KnConstants.INCONTEXTIDINFO, inContextIdInfo);
        xdmRequest.setCustomParamMap(customParamMap);
        xdmRequest.setVersion(CORP_SOAP_VERSION);
        return xdmRequest;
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

    public void populateXDMFailureDetails(KnStatusInfo resp, KnXDMRespDTO xdmResp) {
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
   		knLogger.info(methodName,  "inside multiple validation error scenario");
   		Collection<KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
   		if (failureDetails != null && failureDetails.size() > 0) {
   			KnDetails detaillist = new KnDetails();
   			KnFailure[] failureList = new KnFailure[failureDetails.size()];
   			int i = 0,j = 0;
   			for (KnXDMFailureRespDTO xdmFailure : failureDetails) {
   				KnFailure failure = new KnFailure();
   				if (xdmFailure.getAttribute().equalsIgnoreCase("MasterListEtag")) {
   					knLogger.warn(methodName,"MasterListEtag Mismatch");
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

    public void populateFailureDetails(KnStatusInfo resp, KnXDMRespDTO xdmResp) {
        String methodName = "populateXdmResp(resp, xdmResp)";
        knLogger.debug(methodName, "Populating response. resp - ", resp, ", xdmResp - ", xdmResp);
        KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmResp.getResponseCode());
        resp.setCode(serviceError.getServiceErrorCode());
        resp.setMessage(serviceError.getErrorMsg());
    }

    public KnIdDetailsList prepareIdDetailsList(KnIdDetailsListDTO idDetailsListDTO, KnCorpProfileInfo profileInfo) {
        String methodName = "prepareIdDetailsList(KnIdDetailsListDTO)";
        KnIdDetailsList idDetailsList = null;
        if (idDetailsListDTO != null) {
            KnIdDetailsDTO[] idDetailsListDTOArr = idDetailsListDTO.getIdDetailsDto();
            KnIdDetails[] idDetailsArr = null;
            idDetailsList = new KnIdDetailsList();
            if (idDetailsListDTOArr != null && idDetailsListDTOArr.length > 0) {
                idDetailsArr = new KnIdDetails[idDetailsListDTOArr.length];
                int outerIndex = 0;
                for (KnIdDetailsDTO idDetailsDTO : idDetailsListDTOArr) {
                    knLogger.debug(methodName, "idDetailsDTO - ", idDetailsDTO);
                    KnIdDetails idDetails = new KnIdDetails();
                    idDetails.setExtId(idDetailsDTO.getExtId());
                    idDetails.setIdKey(String.valueOf(idDetailsDTO.getIdKey()));
                    idDetails.setIdName(idDetailsDTO.getIdName());
                    idDetails.setIdType(String.valueOf(idDetailsDTO.getIdType()));
                    if (idDetailsDTO.getIdType() == Integer.valueOf(ID_TYPE_CONSTANT_TYPE1)) {
                        int standAlone = idDetailsDTO.getStandAlone();
                        if (standAlone == 0) {
                            idDetails.setStandAlone(String.valueOf(Boolean.TRUE));
                        } else {
                            idDetails.setStandAlone(String.valueOf(Boolean.FALSE));
                        }
                    }
                    KnIdDetailsListDTO detailsDto = idDetailsDTO.getIdDetailsListDto();
                    //Preparing inner details list
                    KnIdDetailsList idDetailsListInner = null;
                    knLogger.debug(methodName, "detailsDto - ", detailsDto);
                    if (detailsDto != null) {
                        KnIdDetailsDTO[] idDetailsListDTOArrInner = detailsDto.getIdDetailsDto();
                        KnIdDetails[] idDetailsArrInner = null;
                        idDetailsListInner = new KnIdDetailsList();
                        int innerIndex = 0;
                        if (idDetailsListDTOArrInner != null && idDetailsListDTOArrInner.length > 0) {
                            knLogger.debug(methodName, "idDetailsListDTOArrInner.length - ", idDetailsListDTOArrInner.length);
                            idDetailsArrInner = new KnIdDetails[idDetailsListDTOArrInner.length];
                            for (KnIdDetailsDTO innerDto : idDetailsListDTOArrInner) {
                                if (innerDto != null) {
                                    KnIdDetails idDetailsInner = new KnIdDetails();
                                    idDetailsInner.setExtId(innerDto.getExtId());
                                    idDetailsInner.setIdKey(String.valueOf(innerDto.getIdKey()));
                                    idDetailsInner.setIdName(innerDto.getIdName());
                                    idDetailsInner.setIdType(String.valueOf(innerDto.getIdType()));
                                    int innerStandAlone = innerDto.getStandAlone();
                                    if (innerStandAlone == 0) {
                                        idDetailsInner.setStandAlone(String.valueOf(Boolean.TRUE));
                                        if (profileInfo != null) {
                                            profileInfo.setHierarchyEnabled(String.valueOf(Boolean.FALSE));
                                            profileInfo.setStandAlone(String.valueOf(Boolean.TRUE));
                                        }
                                    } else {
                                        idDetailsInner.setStandAlone(String.valueOf(Boolean.FALSE));
                                        if (profileInfo != null) {
                                            profileInfo.setHierarchyEnabled(String.valueOf(Boolean.TRUE));
                                            profileInfo.setStandAlone(String.valueOf(Boolean.FALSE));
                                        }
                                    }
                                    idDetailsArrInner[innerIndex++] = idDetailsInner;
                                }
                            }
                        }
                        idDetailsListInner.setIdDetails(idDetailsArrInner);
                    }
                    // end of preparing Inner details
                    idDetails.setIdDetailsList(idDetailsListInner);
                    idDetailsArr[outerIndex++] = idDetails;
                }
                // end of preparing outer details
                idDetailsList.setIdDetails(idDetailsArr);
            }
        }
        return idDetailsList;
    }

    public KnJsonIdDetailsList prepareIdDetailsListForRest(KnIdDetailsListDTO idDetailsListDTO, KnJsonCorpProfileInfo profileInfo) {
        String methodName = "prepareIdDetailsListForRest(KnIdDetailsListDTO)";
        KnJsonIdDetailsList idDetailsList = null;
        if (idDetailsListDTO != null) {
            KnIdDetailsDTO[] idDetailsListDTOArr = idDetailsListDTO.getIdDetailsDto();
            KnJsonIdDetails[] idDetailsArr = null;
            idDetailsList = new KnJsonIdDetailsList();
            if (idDetailsListDTOArr != null && idDetailsListDTOArr.length > 0) {
                idDetailsArr = new KnJsonIdDetails[idDetailsListDTOArr.length];
                int outerIndex = 0;
                for (KnIdDetailsDTO idDetailsDTO : idDetailsListDTOArr) {
                    knLogger.debug(methodName, "idDetailsDTO - ", idDetailsDTO);
                    KnJsonIdDetails idDetails = new KnJsonIdDetails();
                    idDetails.setExtId(idDetailsDTO.getExtId());
                    if (idDetailsDTO.getHierarchyId() != null) {
                        idDetails.setIdKey(idDetailsDTO.getHierarchyId());
                    } else {
                        idDetails.setIdKey(String.valueOf(idDetailsDTO.getIdKey()));
                    }
                    idDetails.setIdName(idDetailsDTO.getIdName());
                    idDetails.setIdType(String.valueOf(idDetailsDTO.getIdType()));
                   if (idDetailsDTO.getIdType() == Integer.valueOf(ID_TYPE_CONSTANT_TYPE1)) {
                        int standAlone = idDetailsDTO.getStandAlone();
                        if (standAlone == 0) {
                            idDetails.setStandAlone(String.valueOf(Boolean.TRUE));
                        } else {
                            idDetails.setStandAlone(String.valueOf(Boolean.FALSE));
                        }
                    }
                    if(idDetailsDTO.getSegmentIndicator()!=null) {
                        idDetails.setSegmentIndicator(idDetailsDTO.getSegmentIndicator());
                    }
                    idDetails.setGeoCode(idDetailsDTO.getGeoCode());
                    KnIdDetailsListDTO detailsDto = idDetailsDTO.getIdDetailsListDto();
                    //Preparing inner details list
                    KnJsonIdDetailsList idDetailsListInner = null;
                    knLogger.debug(methodName, "detailsDto - ", detailsDto);
                    if (detailsDto != null) {
                        KnIdDetailsDTO[] idDetailsListDTOArrInner = detailsDto.getIdDetailsDto();
                        KnJsonIdDetails[] idDetailsArrInner = null;
                        idDetailsListInner = new KnJsonIdDetailsList();
                        int innerIndex = 0;
                        if (idDetailsListDTOArrInner != null && idDetailsListDTOArrInner.length > 0) {
                            knLogger.debug(methodName, "idDetailsListDTOArrInner.length - ", idDetailsListDTOArrInner.length);
                            idDetailsArrInner = new KnJsonIdDetails[idDetailsListDTOArrInner.length];
                            for (KnIdDetailsDTO innerDto : idDetailsListDTOArrInner) {
                                if (innerDto != null) {
                                    KnJsonIdDetails idDetailsInner = new KnJsonIdDetails();
                                    idDetailsInner.setExtId(innerDto.getExtId());
                                    if (innerDto.getHierarchyId() != null) {
                                        idDetailsInner.setIdKey(idDetailsDTO.getHierarchyId());
                                    } else {
                                        idDetailsInner.setIdKey(String.valueOf(idDetailsDTO.getIdKey()));
                                    }
                                    idDetailsInner.setIdName(innerDto.getIdName());
                                    idDetailsInner.setIdType(String.valueOf(innerDto.getIdType()));
                                    int innerStandAlone = innerDto.getStandAlone();
                                    if (innerStandAlone == 0) {
                                        idDetailsInner.setStandAlone(String.valueOf(Boolean.TRUE));
                                        if (profileInfo != null) {
                                            profileInfo.setHierarchyEnabled(String.valueOf(Boolean.FALSE));
                                            profileInfo.setStandAlone(String.valueOf(Boolean.TRUE));
                                        }
                                    } else {
                                        idDetailsInner.setStandAlone(String.valueOf(Boolean.FALSE));
                                        if (profileInfo != null) {
                                            profileInfo.setHierarchyEnabled(String.valueOf(Boolean.TRUE));
                                            profileInfo.setStandAlone(String.valueOf(Boolean.FALSE));
                                        }
                                    }
                                    idDetailsInner.setGeoCode(innerDto.getGeoCode());
                                    idDetailsArrInner[innerIndex++] = idDetailsInner;
                                }
                            }
                        }
                        idDetailsListInner.setIdDetails(idDetailsArrInner);
                    }
                    // end of preparing Inner details
                    idDetails.setIdDetailsList(idDetailsListInner);
                    idDetailsArr[outerIndex++] = idDetails;
                }
                // end of preparing outer details
                idDetailsList.setIdDetails(idDetailsArr);
            }
        }
        return idDetailsList;
    }

    public KnJsonIdDetailsList prepareIdDetailsListForHierarchy(KnIdDetailsListDTO idDetailsListDTO, KnJsonCorpProfileInfo profileInfo) {
        String methodName = "prepareIdDetailsListForRest(KnIdDetailsListDTO)";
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
            idDetails.setAlias(idDetailsDTO.getAlias());
            idDetails.setStatus(idDetailsDTO.getStatus());
            idDetails.setIdType(String.valueOf(idDetailsDTO.getIdType()));

            if (idDetailsDTO.getIdType() == Integer.valueOf(ID_TYPE_CONSTANT_TYPE1)) {
                idDetails.setStandAlone(String.valueOf(idDetailsDTO.getStandAlone() == 0));
            }

            if (idDetailsDTO.getSegmentIndicator() != null) {
                idDetails.setSegmentIndicator(idDetailsDTO.getSegmentIndicator());
            }
            idDetails.setGeoCode(idDetailsDTO.getGeoCode());
            idDetails.setParentIdName(idDetailsDTO.getParentIdName());

            // Recursive call for children
            KnJsonIdDetailsList childList = prepareIdDetailsListForHierarchy(
                    idDetailsDTO.getIdDetailsListDto(), profileInfo);
            idDetails.setIdDetailsList(childList);

            idDetailsArr[index++] = idDetails;
        }

        idDetailsList.setIdDetails(idDetailsArr);
        return idDetailsList;
    }


    public String getCampedFlag(boolean isCamped) {
        String flag;
        if (isCamped) {
            flag = GROUP_CAMPED;
        } else {
            flag = GROUP_NOT_CAMPED;
        }
        return flag;
    }

    public String formCommaSeperatedList(Collection<String> arrayList) {
        StringBuffer buffer = new StringBuffer(200);
        for (String role : arrayList) {
            buffer = buffer.append(role).append(",");
        }
        int indx = buffer.lastIndexOf(",");
        if (indx > 0) {
            buffer.deleteCharAt(indx);
        }
        return buffer.toString();
    }

    public Collection<KnXDMAddlTalkGroupInfoDTO> getTalkGroupInfoDTOList(KnAddlTalkGroupList tgList) {
        Collection<KnXDMAddlTalkGroupInfoDTO> addlTalkGroupInfoDTOs = new ArrayList<>();
        if (tgList != null) {
            KnAddlTalkGroup[] addlTGArray = tgList.getAddlTalkGroup();
            if (addlTGArray != null) {
                for (KnAddlTalkGroup tg : addlTGArray) {
                    KnXDMAddlTalkGroupInfoDTO addlTalkGroupInfoDTO = new KnXDMAddlTalkGroupInfoDTO();
                    addlTalkGroupInfoDTO.setGroupId(Integer.parseInt(tg.getGroupId()));
                    addlTalkGroupInfoDTO.setZoneId(Integer.parseInt(tg.getZoneId()));
                    addlTalkGroupInfoDTO.setZoneName(tg.getZoneName());
                    addlTalkGroupInfoDTO.setChannelId(Integer.parseInt(tg.getChannelId()));
                    addlTalkGroupInfoDTOs.add(addlTalkGroupInfoDTO);
                }
            }
        }
        return addlTalkGroupInfoDTOs;
    }

    public KnXDMAddlTalkGroupInfoDTO getTalkGroupInfoDTO(KnAddlTalkGroup addlTalkGroup) {
        KnXDMAddlTalkGroupInfoDTO addlTalkGroupInfoDTO = new KnXDMAddlTalkGroupInfoDTO();
        if (addlTalkGroup != null) {
            addlTalkGroupInfoDTO.setGroupId(Integer.parseInt(addlTalkGroup.getGroupId()));
            addlTalkGroupInfoDTO.setZoneId(Integer.parseInt(addlTalkGroup.getZoneId()));
            addlTalkGroupInfoDTO.setZoneName(addlTalkGroup.getZoneName());
            addlTalkGroupInfoDTO.setChannelId(Integer.parseInt(addlTalkGroup.getChannelId()));
            if(addlTalkGroup.getPriority() != null) addlTalkGroupInfoDTO.setPriority(Integer.parseInt(addlTalkGroup.getPriority()));
        }
        return addlTalkGroupInfoDTO;
    }

    public void populateXdmResp(KnJsongetGroupStatsResponse response, KnXDMGroupStatsRespDTO xdmResp) {
            String methodName = "populateXdmResp(resp, xdmResp)";
            knLogger.debug(methodName, "Populating response. resp - ", response, ", xdmResp - ", xdmResp);
            KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmResp.getResponseCode());
            response.setCode(serviceError.getServiceErrorCode());
            response.setMessage(serviceError.getErrorMsg());
        }

    public void populateFailureDetails(KnJsongetGroupStatsResponse response, KnXDMGroupStatsRespDTO xdmResp) {
        String methodName = "populateXDMFailureDetails(response, xdmResp)";
        Collection<KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
        if (failureDetails != null && failureDetails.size() > 0) {
            KnDetails detailist = new KnDetails();
            KnFailure[] failureList = new KnFailure[failureDetails.size()];
            int i = 0;
            for (KnXDMFailureRespDTO xdmFailure : failureDetails) {
                KnFailure failure = new KnFailure();
                failure.setValue(xdmFailure.getValue());
                failureList[i++] = failure;
            }
            detailist.setDetail(failureList);
            response.setDetails(detailist);
        }
        knLogger.debug(methodName, "Exit: response- ", response);
    }

    public void populateXdmResp(KnJsonCorporateFSResponse response, KnXDMGetCorpFSResponse xdmResp) {
        String methodName = "populateXdmResp(resp, xdmResp)";
        knLogger.debug(methodName, "Populating response. resp - ", response, ", xdmResp - ", xdmResp);
        KnServiceErrorCode serviceError = errorMapperUtil.getMappedServerError(xdmResp.getResponseCode());
        response.setCode(serviceError.getServiceErrorCode());
        response.setMessage(serviceError.getErrorMsg());
    }

    public void populateFailureDetails(KnJsonCorporateFSResponse response, KnXDMGetCorpFSResponse xdmResp) {
        String methodName = "populateXDMFailureDetails(response, xdmResp)";
        Collection<KnXDMFailureRespDTO> failureDetails = xdmResp.getFailureDetails();
        if (failureDetails != null && failureDetails.size() > 0) {
            KnDetails detailist = new KnDetails();
            KnFailure[] failureList = new KnFailure[failureDetails.size()];
            int i = 0;
            for (KnXDMFailureRespDTO xdmFailure : failureDetails) {
                KnFailure failure = new KnFailure();
                failure.setValue(xdmFailure.getValue());
                failureList[i++] = failure;
            }
            detailist.setDetail(failureList);
            response.setDetails(detailist);
        }
        knLogger.debug(methodName, "Exit: response- ", response);
    }


    /*public static KnIdDetailsListRequestDTO1 convertToKnIdDetailsListRequestDTO(KnJsonIdDetailsList idDetailsList) {
        KnIdDetailsListRequestDTO1 knIdDetailsListRequestDTO1 = new KnIdDetailsListRequestDTO1();
        knLogger.info("convertToKnIdDetailsListRequestDTO", knJsonIdDetailsListRequest1.toString());
        if (knJsonIdDetailsListRequest1 != null && knJsonIdDetailsListRequest1.getIdDetails() != null) {
            knLogger.info("convertToKnIdDetailsListRequestDTO", "Converting IdDetailsListRequest--->");
            List<KnJsonIdDetailsRequest1> idDetails = knJsonIdDetailsListRequest1.getIdDetails();
            knLogger.info("idDetails--->", idDetails.toString());
            List<KnIdDetailsRequestDTO1> knIdDetailsRequestDTO1s = new ArrayList<>();

            for (KnJsonIdDetailsRequest1 knJsonIdDetailsRequest1 : idDetails) {
                if (knJsonIdDetailsRequest1 != null) {
                    knLogger.info("in f1 --->");
                    KnIdDetailsRequestDTO1 knIdDetailsRequestDTO1 = new KnIdDetailsRequestDTO1();
                    knIdDetailsRequestDTO1.setIdKey(knJsonIdDetailsRequest1.getIdKey());
                    knIdDetailsRequestDTO1.setExtId(knJsonIdDetailsRequest1.getExtId());
                    knIdDetailsRequestDTO1.setIdName(knJsonIdDetailsRequest1.getIdName());
                    knIdDetailsRequestDTO1.setIdType(knJsonIdDetailsRequest1.getIdType());
                    knIdDetailsRequestDTO1.setAlias(knJsonIdDetailsRequest1.getAlias());
                    knIdDetailsRequestDTO1.setStatus(knJsonIdDetailsRequest1.getStatus());
                    knIdDetailsRequestDTO1.setGeoCode(knJsonIdDetailsRequest1.getGeoCode());
                    knLogger.info("in f1 field details --->", knIdDetailsRequestDTO1.toString());
                    KnJsonIdDetailsRequest2 knJsonIdDetailsRequest2 = knJsonIdDetailsRequest1.getIdDetailsList();
                    if (knJsonIdDetailsRequest2 != null && knJsonIdDetailsRequest2.getIdDetails() != null) {
                        knLogger.info("in if2---->");
                        List<KnJsonIdDetailsListRequest2> knJsonIdDetailsListRequest2s = knJsonIdDetailsRequest2.getIdDetails();
                        List<KnIdDetailsRequest2> knIdDetailsRequest2s = new ArrayList<>();

                        for (KnJsonIdDetailsListRequest2 knJsonIdDetailsListRequest2 : knJsonIdDetailsListRequest2s) {
                            if (knJsonIdDetailsListRequest2 != null) {
                                knLogger.info("in for 2---->");
                                KnIdDetailsRequest2 knIdDetailsRequest2 = new KnIdDetailsRequest2();
                                knIdDetailsRequest2.setIdKey(knJsonIdDetailsListRequest2.getIdKey());
                                knIdDetailsRequest2.setExtId(knJsonIdDetailsListRequest2.getExtId());
                                knIdDetailsRequest2.setIdName(knJsonIdDetailsListRequest2.getIdName());
                                knIdDetailsRequest2.setIdType(knJsonIdDetailsListRequest2.getIdType());
                                knIdDetailsRequest2.setIsStandAlone(knJsonIdDetailsListRequest2.getIsStandAlone());
                                knIdDetailsRequest2.setAlias(knJsonIdDetailsListRequest2.getAlias());
                                knIdDetailsRequest2.setStatus(knJsonIdDetailsListRequest2.getStatus());
                                knIdDetailsRequest2.setGeoCode(knJsonIdDetailsListRequest2.getGeoCode());
                                knIdDetailsRequest2s.add(knIdDetailsRequest2);
                                knLogger.info("in for 2 details --->", knIdDetailsRequest2s.toString());
                            }
                        }
                        knIdDetailsRequestDTO1.setIdDetailsList(new KnIdDetailsListRequest2().setIdDetails(knIdDetailsRequest2s));
                        knLogger.info("convertToKnIdDetailsListRequestDTO", "Inner IdDetails converted ", knIdDetailsRequestDTO1.toString());
                    }
                    knIdDetailsRequestDTO1s.add(knIdDetailsRequestDTO1);
                }
            }
            knIdDetailsListRequestDTO1.setIdDetails(knIdDetailsRequestDTO1s);
        }
        knLogger.info("convertToKnIdDetailsListRequestDTO returing ", knIdDetailsListRequestDTO1.toString());
        return knIdDetailsListRequestDTO1;
    }*/


    public static KnIdDetailsListDTO convertToKnIdDetailsListRequestDTO(KnJsonIdDetailsListRequest idDetailsList) {
        String methodName = "convertToKnIdDetailsListRequestDTO(idDetailsList)";

        if (idDetailsList == null || idDetailsList.getIdDetails() == null || idDetailsList.getIdDetails().length == 0) {
            return null;
        }

        KnIdDetailsListDTO dto = new KnIdDetailsListDTO();
        KnJsonIdDetailsRequest[] jsonDetailsArr = idDetailsList.getIdDetails();
        KnIdDetailsDTO[] dtoArr = new KnIdDetailsDTO[jsonDetailsArr.length];

        int outerIndex = 0;
        for (KnJsonIdDetailsRequest json : jsonDetailsArr) {
            if (json == null) {
                continue;
            }

            KnIdDetailsDTO idDto = new KnIdDetailsDTO();

            // idKey / idType are ints in DTO
            if (json.getIdKey() != null && !json.getIdKey().trim().isEmpty()) {
                idDto.setIdKey(Integer.parseInt(json.getIdKey().trim()));
            }
            if (json.getExtId() != null && !json.getExtId().trim().isEmpty()) {
                idDto.setExtId(json.getExtId());
            }
            if (json.getIdName() != null && !json.getIdName().trim().isEmpty()) {
                idDto.setIdName(json.getIdName());
            }
            if (json.getIdType() != null && !json.getIdType().trim().isEmpty()) {
                idDto.setIdType(Integer.parseInt(json.getIdType().trim()));
            }

            if (json.getAlias() != null && !json.getAlias().trim().isEmpty()) {
                idDto.setAlias(json.getAlias());
            }

            if (json.getStatus() != null && !json.getStatus().trim().isEmpty()) {
                idDto.setStatus(json.getStatus());
            }
            List<String> geoCodeList = json.getGeoCode();
            if (geoCodeList != null && !geoCodeList.isEmpty()) {
                idDto.setGeoCode(geoCodeList);
            }
            // nested children
            KnJsonIdDetailsListRequest inner = json.getIdDetailsList();
            KnIdDetailsListDTO innerDto = convertToKnIdDetailsListRequestDTO(inner);
            if (innerDto != null) {
                idDto.setIdDetailsListDto(innerDto);
            }

            dtoArr[outerIndex++] = idDto;
        }

        // Trim null slots if any were skipped
        if (outerIndex != dtoArr.length) {
            KnIdDetailsDTO[] trimmed = new KnIdDetailsDTO[outerIndex];
            System.arraycopy(dtoArr, 0, trimmed, 0, outerIndex);
            dtoArr = trimmed;
        }

        dto.setIdDetailsDto(dtoArr);
        knLogger.debug(methodName, "Converted KnJsonIdDetailsList to KnIdDetailsListDTO. size=", dtoArr.length);
        return dto;
    }

    public static List<KnModifiedIdDetailsListDTO> convertToModifiedDetailsRequestDTO(List<KnJsonModifyIDDetailsRequest> modifiedIdDetails) {
                String methodName = "convertToModifiedDetailsRequestDTO(modifiedIdDetails)";

                if (modifiedIdDetails == null || modifiedIdDetails.isEmpty()) {
                    return null;
                }

                List<KnModifiedIdDetailsListDTO> dtoList = new ArrayList<>();

                for (KnJsonModifyIDDetailsRequest json : modifiedIdDetails) {
                    if (json == null) {
                        continue;
                    }

                    KnModifiedIdDetailsListDTO dto = new KnModifiedIdDetailsListDTO();

                    // Map fields from KnJsonModifyIDDetailsRequest to KnModifiedIdDetailsListDTO
                    if (json.getIdKey() != null && !json.getIdKey().trim().isEmpty()) {
                        dto.setIdKey(json.getIdKey().trim());
                    }
                    if (json.getIdName() != null && !json.getIdName().trim().isEmpty()) {
                        dto.setIdName(json.getIdName());
                    }
                    if (json.getAlias() != null && !json.getAlias().trim().isEmpty()) {
                        dto.setAlias(json.getAlias());
                    }

                    // Map addedChildRelation
                    if (json.getAddedChildRelation() != null && json.getAddedChildRelation().getIdDetailsList() != null) {
                        KnIdDetailsListDTO addedChildRelationDto = convertToKnModifyIdDetailsListRequestDTO(json.getAddedChildRelation().getIdDetailsList());
                        KnAddedChildRelationDTO addedChildRelation = new KnAddedChildRelationDTO();
                        addedChildRelation.setAddedChildDetailsList(addedChildRelationDto);
                        dto.setAddedChildRelation(addedChildRelation);
                    }

                    // Map removedChildRelation
                    if (json.getRemovedChildRelation() != null && !json.getRemovedChildRelation().isEmpty()) {
                        dto.setRemovedChildRelation(json.getRemovedChildRelation());
                    }

                    // Map addedGeoCode
                    if (json.getAddedGeoCode() != null && !json.getAddedGeoCode().isEmpty()) {
                        dto.setAddedGeoCode(json.getAddedGeoCode());
                    }

                    // Map removedGeoCode
                    if (json.getRemovedGeoCode() != null && !json.getRemovedGeoCode().isEmpty()) {
                        dto.setRemovedGeoCode(json.getRemovedGeoCode());
                    }

                    dtoList.add(dto);
                }

                knLogger.debug(methodName, "Converted KnJsonModifyIDDetailsRequest list to KnModifiedIdDetailsListDTO list. size=", dtoList.size());
                knLogger.info(methodName,"KnModifiedIdDetailsListDTO List: "+ dtoList);
                return dtoList;
            }

    public static KnModifyHierarchyRequestDTO convertHierarchyToKnIdDetailsListRequestDTO(KnJsonModifyHierarchyRequest modifyRequest) {
        final String methodName = "convertHierarchyToKnIdDetailsListRequestDTO()";
        knLogger.info(methodName, "Converting KnJsonModifyHierarchyRequest to KnIdDetailsListDTO");

        List<KnJsonModifyIDDetailsRequest> modifiedIdDetails = modifyRequest.getModifiedIdDetails();
        KnModifyHierarchyRequestDTO knModifyHierarchyReqDTO = new KnModifyHierarchyRequestDTO();
        List<KnModifiedIdDetailsListDTO> listOfModifyIDs = new ArrayList<>();
        for (KnJsonModifyIDDetailsRequest request : modifiedIdDetails) {

            KnModifiedIdDetailsListDTO knModifyIdDetailsListDTO = new KnModifiedIdDetailsListDTO();
            knModifyIdDetailsListDTO.setIdKey(request.getIdKey());
            knModifyIdDetailsListDTO.setIdName(request.getIdName());
            knModifyIdDetailsListDTO.setAlias(request.getAlias());
            knModifyIdDetailsListDTO.setRemovedChildRelation(request.getRemovedChildRelation());
            knModifyIdDetailsListDTO.setRemovedGeoCode(request.getRemovedGeoCode());
            knModifyIdDetailsListDTO.setAddedGeoCode(request.getAddedGeoCode());

            KnAddedChildRelationDTO knAddedChildRelationDTO = new KnAddedChildRelationDTO();
            KnAddChildRelationRequest addedChildRelation = request.getAddedChildRelation();
            if (addedChildRelation != null) {
                KnJsonIdDetailsListRequest idDetailsList = addedChildRelation.getIdDetailsList();
                KnIdDetailsListDTO knModifiedIdDetailsListDTO = convertToKnModifyIdDetailsListRequestDTO(idDetailsList);
                knAddedChildRelationDTO.setAddedChildDetailsList(knModifiedIdDetailsListDTO);
            }
            knModifyIdDetailsListDTO.setAddedChildRelation(knAddedChildRelationDTO);
            listOfModifyIDs.add(knModifyIdDetailsListDTO);
        }
        knModifyHierarchyReqDTO.setModifiedIdDetails(listOfModifyIDs);
        knModifyHierarchyReqDTO.setCorpId(modifyRequest.getCorpId());
        return knModifyHierarchyReqDTO;
    }

    public static KnIdDetailsListDTO convertToKnModifyIdDetailsListRequestDTO(KnJsonIdDetailsListRequest idDetailsList) {
        String methodName = "convertToKnIdDetailsListRequestDTO(idDetailsList)";
        knLogger.info(methodName, "Converting KnJsonIdDetailsListRequest to KnIdDetailsListDTO");
        if (idDetailsList == null || idDetailsList.getIdDetails() == null || idDetailsList.getIdDetails().length == 0) {
            return null;
        }
        KnIdDetailsListDTO dto = new KnIdDetailsListDTO();
        KnJsonIdDetailsRequest[] jsonDetailsArr = idDetailsList.getIdDetails();
        KnIdDetailsDTO[] dtoArr = new KnIdDetailsDTO[jsonDetailsArr.length];

        int outerIndex = 0;
        for (KnJsonIdDetailsRequest json : jsonDetailsArr) {
            if (json == null) {
                continue;
            }

            KnIdDetailsDTO idDto = new KnIdDetailsDTO();

            // idKey / idType are ints in DTO
            if (json.getIdKey() != null && !json.getIdKey().trim().isEmpty()) {
                idDto.setHierarchyId(json.getIdKey().trim());
            }
            if (json.getExtId() != null && !json.getExtId().trim().isEmpty()) {
                idDto.setExtId(json.getExtId());
            }
            if (json.getIdName() != null && !json.getIdName().trim().isEmpty()) {
                idDto.setIdName(json.getIdName());
            }
            if (json.getIdType() != null && !json.getIdType().trim().isEmpty()) {
                idDto.setIdType(Integer.parseInt(json.getIdType().trim()));
            }

            if (json.getAlias() != null && !json.getAlias().trim().isEmpty()) {
                idDto.setAlias(json.getAlias());
            }

            if (json.getStatus() != null && !json.getStatus().trim().isEmpty()) {
                idDto.setStatus(json.getStatus());
            }
            List<String> geoCodeList = json.getGeoCode();
            if (geoCodeList != null && !geoCodeList.isEmpty()) {
                idDto.setGeoCode(geoCodeList);
            }
            if (json.getAddedGeoCode() != null && !json.getAddedGeoCode().isEmpty()) {
                idDto.setAddedGeoCode(json.getAddedGeoCode());
            }
            if (json.getRemovedGeoCode() != null && !json.getRemovedGeoCode().isEmpty()) {
                idDto.setRemovedGeoCode(json.getRemovedGeoCode());
            }
            // nested children
            KnJsonIdDetailsListRequest inner = json.getIdDetailsList();
            KnIdDetailsListDTO innerDto = convertToKnModifyIdDetailsListRequestDTO(inner);
            if (innerDto != null) {
                idDto.setIdDetailsListDto(innerDto);
            }

            dtoArr[outerIndex++] = idDto;
        }

        // Trim null slots if any were skipped
        if (outerIndex != dtoArr.length) {
            KnIdDetailsDTO[] trimmed = new KnIdDetailsDTO[outerIndex];
            System.arraycopy(dtoArr, 0, trimmed, 0, outerIndex);
            dtoArr = trimmed;
        }

        dto.setIdDetailsDto(dtoArr);
        knLogger.debug(methodName, "Converted KnJsonIdDetailsList to KnIdDetailsListDTO. size=", dtoArr.length);
        return dto;
    }
}
