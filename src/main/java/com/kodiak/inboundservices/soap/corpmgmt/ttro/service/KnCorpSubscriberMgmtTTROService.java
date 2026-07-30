/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;


import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROSubscriberInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.*;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

@Service
public class KnCorpSubscriberMgmtTTROService {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpSubscriberMgmtTTROService.class);

    KnReqResPopulationUtil resPopulationUtil;

    @Autowired
    KnCorpRegionInfoUtil corpRegionInfoUtil;

    @Autowired
    KnCorpGeneralUtil corpGeneralUtil;

    public KnCorpSubscriberMgmtTTROService() {
        resPopulationUtil = KnReqResPopulationUtil.getInstance();
    }

    /**
    * Retrieves regions associated with a specific hierarchy ID for a corporation.

    *@param corpId the corporation identifier
    * @param hierarchyId the hierarchy identifier to filter regions
    * @return ICorpResponseDTO containing the list of geo codes for the specified hierarchy
    * @throws KnCorpDelegationException if a database or processing error occurs
    * */
    public ICorpResponseDTO getRegionsByHierarchyId(String corpId, String hierarchyId) throws KnCorpDelegationException{
        final String methodName = "getRegionsByHierarchyId(String, String)";
        Connection secondaryConnection = null;
        
        try {
            knLogger.info(methodName, "Entry point getRegionsByHierarchyId with corpId: " + corpId + " and hierarchyId: " + hierarchyId);
            ICorpResponseDTO resp=null;
            KnCorpGetRegionsRespDTO respDto = new KnCorpGetRegionsRespDTO();

            // TODO 1. create connection
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                secondaryConnection = KnDbManager.getSecondaryConnection();
            }

            // TODO 2. Bussiness validation
            //not needed as of now

            // TODO 3. DAO call via util
            List<String> geoCodeList = corpRegionInfoUtil.getRegionsByHierarchyId(corpId,hierarchyId,secondaryConnection);

            // TODO 4. Prepare response
            respDto.setCorpId(corpId);
            respDto.setHierarchyId(hierarchyId);
            respDto.setGeoCodeList(geoCodeList);
            KnCorpRegionInfoUtil.populate(respDto);
            resp = resPopulationUtil.getRegionsReponsePopulation(respDto, null);
            return resp;

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "Exception in getRegionsByHierarchyId: ", e);
            throw e;
        }catch (KnConnectionException e) {
            knLogger.error(methodName, ", Connection Exception occured in getRegionsByHierarchyId from DAO.", e.getErrorMessage());
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getErrorMessage());
        } catch (SQLException e) {
            knLogger.error(methodName, ", SQL Exception occured in getRegionsByHierarchyId from DAO.", e.getMessage(), e);
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        } catch (Exception e) {
            knLogger.error(methodName, "A unknown error occured in getRegionsByHierarchyId from DAO ", e.getMessage(), e);
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        } finally {
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                KnDbUtil.closeConnection(secondaryConnection);
            }
        }
    }

    /**
     * Retrieves all regions configured.

     *@param corpId the corporation identifier
     * @return ICorpResponseDTO containing the list of geo codes for the specified hierarchy
     * @throws KnCorpDelegationException if a database or processing error occurs
     * */
    public ICorpResponseDTO getAllRegions(String corpId) throws KnCorpDelegationException {
        final String methodName = "getRegionsByHierarchyId(String)";
        Connection primaryConnection = null;

        try {
            knLogger.info(methodName, "Entry point getRegionsByHierarchyId with corpId: " + corpId);
            ICorpResponseDTO resp=null;
            KnCorpGetRegionsRespDTO respDto = new KnCorpGetRegionsRespDTO();

            // TODO 1. create connection
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                primaryConnection = KnDbManager.getPrimaryConnection();
            }

            // TODO 2. Bussiness validation
            //not needed as of now

            // TODO 3. DAO call via util
            List<String> geoCodeList = corpRegionInfoUtil.getAllRegions(corpId,primaryConnection);

            // TODO 4. Prepare response
            respDto.setCorpId(corpId);
            respDto.setGeoCodeList(geoCodeList);
            KnCorpRegionInfoUtil.populate(respDto);
            resp = resPopulationUtil.getRegionsReponsePopulation(respDto, null);
            return resp;

        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "Exception in getAllRegions: ", e);
            throw e;
        }catch (KnConnectionException e) {
            knLogger.error(methodName, ", Connection Exception occured in getAllRegions from DAO.", e.getErrorMessage());
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getErrorMessage());
        } catch (SQLException e) {
            knLogger.error(methodName, ", SQL Exception occured in getAllRegions from DAO.", e.getMessage(), e);
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        } catch (Exception e) {
            knLogger.error(methodName, "A unknown error occured in getAllRegions from DAO ", e.getMessage(), e);
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        } finally {
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                KnDbUtil.closeConnection(primaryConnection);
            }
        }
    }

    /**
     * Retrieves the ExtCorpId for the given corpId from TTRO (DG.POCCORPINFO table).
     *
     * @param corpId the internal corporation ID (numeric string)
     * @return the ExtCorpId associated with the given corpId
     * @throws KnCorpDelegationException if a database or processing error occurs
     */
    public String getExtCorpId(String corpId) throws KnCorpDelegationException {
        final String methodName = "getExtCorpId(String)";
        Connection secondaryConnection = null;
        try {
            knLogger.info(methodName, "Entry point getExtCorpId with corpId: " + corpId);
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                secondaryConnection = KnDbManager.getSecondaryConnection();
            }
            String extCorpId = corpGeneralUtil.getExtCorpId(corpId, secondaryConnection);
            knLogger.info(methodName, "ExtCorpId retrieved: " + extCorpId + " for corpId: " + corpId);
            return extCorpId;
        } catch (KnDAOException e) {
            knLogger.error(methodName, "DAO Exception in getExtCorpId: ", e);
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected error in getExtCorpId for corpId: " + corpId + ", Error: " + e.getMessage(), e);
            throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage());
        } finally {
            if (KnDbManager.shouldUseSingleConnectionPerApi()) {
                KnDbUtil.closeConnection(secondaryConnection);
            }
        }
    }
}