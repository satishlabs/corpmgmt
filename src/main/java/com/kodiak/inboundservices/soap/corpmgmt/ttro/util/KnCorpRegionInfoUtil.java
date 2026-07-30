/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.common.KnXDMDeviceAddlInfoDTO;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.KnDeviceDetailsDTO;
import com.kodiak.common.commdto.response.KnXDMDeviceDetailsRespDTO;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.exception.KnException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceAddlInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTRODeviceInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTRORegionsInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.microservices.platform.common.dto.KnQueuInfo;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

@Component
public class KnCorpRegionInfoUtil {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpRegionInfoUtil.class);

    @Autowired
    private KnTTRORegionsInfoDAO ttroRegionsInfoDAO;

    public KnCorpRegionInfoUtil() {}

    public List<String> getRegionsByHierarchyId(String corpId, String hierarchyId, Connection secondaryConnection) throws SQLException, KnConnectionException {
        String methodName = "getRegionsByHierarchyId(String,String,Connection)";
        knLogger.debug(methodName, "Input corpId: ", corpId, ", hierarchyId: ", hierarchyId);
        ttroRegionsInfoDAO.setConnections(null, secondaryConnection);
        List<String> regionsList = ttroRegionsInfoDAO.getRegionsByHierarchyId(corpId, hierarchyId);
        knLogger.debug(methodName, "Output response: ", regionsList.toString());
        return regionsList;
    }

    public List<String> getAllRegions(String corpId, Connection primaryConnection) throws SQLException, KnConnectionException {
        String methodName = "getAllRegions(String,Connection)";
        knLogger.debug(methodName, "Input corpId: ", corpId);
        ttroRegionsInfoDAO.setConnections(primaryConnection,null);
        List<String> regionsList = ttroRegionsInfoDAO.getAllRegions(corpId);
        knLogger.debug(methodName, "Output response: ", regionsList.toString());
        return regionsList;
    }

    public static KnCorpResponseDTO populate(KnCorpResponseDTO respDTO) {
        respDTO.setStatus(KnConstants.SUCCESS);
        respDTO.setMessage("Success");
        respDTO.setStatusCode(KnCorpServiceConstants.SUCCESS);
        return respDTO;
    }

}