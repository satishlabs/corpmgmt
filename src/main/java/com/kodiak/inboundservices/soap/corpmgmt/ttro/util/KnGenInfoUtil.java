/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dto.KnMicroSvcsCommonConfig;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class KnGenInfoUtil{

    private static final KnLogger knLogger = KnLogger.getLogger(KnGenInfoUtil.class);

    private final KnTTROCorpInfoDAO   knTTROCorpInfoDAO;

    public KnGenInfoUtil(KnTTROCorpInfoDAO knTTROCorpInfoDAO) {
        this.knTTROCorpInfoDAO = knTTROCorpInfoDAO;
    }

    /**
     * <b>This method retrieves Microservice common configuration parameters from the database for a given cluster ID.</b>
     *
     * @param clusterId          The cluster ID for which to retrieve the configuration.
     * @param primeryConnection  The primary database connection.
     * @return A map containing configuration parameter names and their corresponding values.
     * @throws SQLException           If a database access error occurs.
     * @throws KnConnectionException  If there is an issue with the database connection.
     */
    public Map<String, String> retrieveMSSvcsCommonConfig(int clusterId, Connection primeryConnection) throws SQLException, KnConnectionException {
        String methodName = "retrieveMSCommonConfig";
        knLogger.debug(methodName,":-ENTRY: Retrieve Microservice  Config");
        List<KnMicroSvcsCommonConfig> msSvcConfigList;
        Map<String, String> msSvcConfigDocMap = new HashMap<>();
        knLogger.debug(methodName,":-reading from Cache");
        msSvcConfigList = retrieveMSCommonConfigFromDB(clusterId, primeryConnection);
        for(KnMicroSvcsCommonConfig commonConfigDto : msSvcConfigList){
            if(clusterId == commonConfigDto.getClusterId()) {
                msSvcConfigDocMap.put(commonConfigDto.getParamName(), commonConfigDto.getParamValue());
            }
        }
        knLogger.debug("Exit - : {}",methodName);
        return msSvcConfigDocMap;
    }

    private List<KnMicroSvcsCommonConfig> retrieveMSCommonConfigFromDB(int clusterId,Connection primaryConnection) throws  KnConnectionException, SQLException {
        knTTROCorpInfoDAO.setConnections(primaryConnection,null);
        return knTTROCorpInfoDAO.retrieveMSSvcsCommonConfig(clusterId, KnConstants.EMERGENCY_CONF_TIMER_FEATURE);
    }
}
