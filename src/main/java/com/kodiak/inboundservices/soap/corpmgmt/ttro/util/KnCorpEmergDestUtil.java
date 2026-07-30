/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpMcpttInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpGroupDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.kodiak.common.resources.KnConstants.BULK_UPDATE_SIZE;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_GROUP_DOES_NOT_EXIST;

@Component
public class KnCorpEmergDestUtil {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubsProvInfoUtil.class);

    @Autowired
    private KnTTROCorpMcpttInfoDAO corpXdmDao;

    @Autowired
    private KnTTROCorpDAO KnTTROCorpDAO;

    public static KnCorpResponseDTO populate(KnCorpResponseDTO respDTO) {

        respDTO.setStatus(KnConstants.SUCCESS);
        respDTO.setMessage("Success");
        respDTO.setStatusCode("00000");
        return respDTO;
    }

    public static <T> T populate(com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.ICorpResponseDTO respDto, Exception e) {
        String methodName = "populate(ICorpResponseDTO, Exception)";
        if (!(respDto instanceof KnCorpResponseDTO)) {
            // fallback: cannot set error details
            return (T) respDto;
        }
        knLogger.info(methodName, "Populating error response for exception: ", e);
        KnCorpResponseDTO dto = (KnCorpResponseDTO) respDto;

        if (e instanceof KnException) {
            // If you have custom validation exception classes, import and handle them here
            // Otherwise, just set error code/message from KnException
            KnException ke = (KnException) e;
            dto.setStatusCode(ke.getErrorCode());
            dto.setMessage(ke.getErrorMessage());
        } else {
            dto.setStatusCode(com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnErrorCodes.BOEntity.INTERNAL_ERROR);
            dto.setMessage("Internal Server Error");
        }
        return (T) dto;
    }

    public void validateCorpAndGroupParams(List<String> groupIdList, String corpId, String xdmsHome, Connection secondaryConnection) throws Exception {
        String methodName = "validateCorpAndGroupParams(List<String>,String,List<Integer>,String,int,KnPersisterTxn)";
        knLogger.info(methodName, " Validating the Group params ", "groupIdList-->", groupIdList, "corpId-->", corpId);
        KnTTROCorpDAO.setPttServerId(xdmsHome);

        KnTTROCorpDAO.setConnections(null, secondaryConnection);

        for (String groupId : groupIdList) {
            //Getting the group details to verify if the group belongs to the same corporate.
            KnCorpGroupDTO ifGroupExistsForCorpId = KnTTROCorpDAO.ifGroupExistsForCorpId(groupId, corpId);
            String dbCorpid = String.valueOf(ifGroupExistsForCorpId.getCorpId());

            //If the Group doesnot belong to either shared or owned corp then throw error.
            if (!corpId.equals(dbCorpid)) {
                knLogger.info(methodName, "Checking if the corporate is a shared corporate or not: ");
                String sharedCorpId = corpId;
                String ownerCorpId = dbCorpid;
                boolean isSharedCorp = KnTTROCorpDAO.sharedCorpCheck(groupId, sharedCorpId, ownerCorpId);
                if (!isSharedCorp) {
                    knLogger.error(methodName, "Group doesn't belong to the corporate", "groupId::", groupId, "corpId::", corpId);
                    throw new KnCorpDelegationException(ERROR_CODE_GROUP_DOES_NOT_EXIST, "Group doesn't belong to the corporate");
                }
            }
        }
    }

    public Collection<KnSubsDestEmergencyAttributes> getEmergDestAttributesForDestination(String destination, String xdmsHome, Connection secondaryConnection) throws KnCorpDelegationException, com.kodiak.common.dao.KnConnectionException {
        // 1. Set the dynamic xdmsHome on the autowired DAO instance
        corpXdmDao.setPttServerId(xdmsHome);
        corpXdmDao.setConnections(null, secondaryConnection);
        try {
            return corpXdmDao.getEmergDestAttributesForDestination(destination);
        } catch (KnDAOException e) {
            knLogger.error("getEmergDestAttributesForDestination", "Error while fetching emergency destination attributes for destination: ", destination, e);
            throw new KnCorpDelegationException(e.getErrorCode(), e.getErrorMessage(), e);
        }
    }

    public Set<String> getBaseMdnByProfileMdns(List<String> profileMdns, String xdmsHome, Connection secondaryConnection) throws KnCorpDelegationException {
        Set<String> profileMdn = new HashSet<>();
        try {
            KnTTROCorpDAO.setPttServerId(xdmsHome);
            KnTTROCorpDAO.setConnections(null, secondaryConnection);
            var mdnListArray = new ArrayList<>(profileMdns);
            var mdnSplitList = KnGeneralUtil.splitList(mdnListArray, BULK_UPDATE_SIZE);
            for (var mdnBatchList : mdnSplitList) {
                var profileMdnResponse = KnTTROCorpDAO.getBaseMdnByProfileMdns(mdnBatchList);
                if (null != profileMdnResponse && !profileMdnResponse.isEmpty()) {
                    profileMdn.addAll(profileMdnResponse);
                }
            }
        } catch (KnDAOException e) {
            knLogger.error("getBaseMdnByProfileMdns", "Error while fetching base mdn by profile mdns: ", profileMdns, e);
            throw new KnCorpDelegationException(e.getErrorCode(), e.getErrorMessage(), e);
        }
        return profileMdn;
    }
}
