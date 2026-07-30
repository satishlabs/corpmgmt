/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.ggdao;

import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.ggcache.KnGGCacheConstants;
import com.kodiak.common.ggcache.KnGGConnection;
import com.kodiak.common.ggcache.dao.KnCorpServiceMapDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpServiceInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnServiceGroupInfoDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@Component
public class KnGridGainServiceInfoDao {

    private static final KnLogger knLogger = KnLogger.getLogger(KnGridGainServiceInfoDao.class);

    public Map<String, KnServiceGroupInfoDTO> getSystemServiceMapByType(String serviceType) throws SQLException {
        String methodName = "getSystemServiceMapByType(String)";
        Connection conn = null;
        ResultSet rs = null;
        knLogger.debug(methodName, "serviceGrpId", serviceType);
        Map<String, KnServiceGroupInfoDTO> serviceGroupInfoDTOMap = new HashMap<>();
        KnServiceGroupInfoDTO serviceGroupInfoDTO = null;
        try {
            String sql = "SELECT SERVICEGRPID, SERVICETYPE, SERVICEVER, IS_DEFAULT FROM " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.SERVICEGROUPINFOCACHE.value() +
                    " WHERE SERVICETYPE = '"+ serviceType + "' AND IS_DEFAULT = 1;" ;
            conn = KnGGConnection.getDBConnection();
            rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                serviceGroupInfoDTO = new KnServiceGroupInfoDTO();
                serviceGroupInfoDTO.setServiceGrpId(rs.getInt("SERVICEGRPID"));
                serviceGroupInfoDTO.setServiceType(rs.getString("SERVICETYPE"));
                serviceGroupInfoDTO.setServiceVer(rs.getString("SERVICEVER"));
                serviceGroupInfoDTO.setIsDefault(rs.getInt("IS_DEFAULT"));
                serviceGroupInfoDTOMap.put(rs.getString("SERVICETYPE"), serviceGroupInfoDTO);
            }
            knLogger.info(methodName, "values: ", serviceGroupInfoDTOMap);
            return serviceGroupInfoDTOMap;
        } finally {
            KnDbUtil.closeResultSet(rs);
            KnDbUtil.closeConnection(conn);
        }
    }


    public static enum GG_CACHE_NAME {

        CORPSERVICESMAPCACHE("CORP_SERVICES_MAP"),
        SERVICEGROUPINFOCACHE("SERVICE_GROUP_INFO");

        private String cacheName;

        GG_CACHE_NAME(String eventType) {
            this.cacheName = eventType;
        }

        public String value() {
            return cacheName;
        }
    }


    /**
     * This method KnCorpServiceInfoDTO based on intrnalCorpId
     *
     * @param corpId
     * @return KnCorpServiceInfoDTO
     * @throws SQLException
     */
    public Map<String, KnCorpServiceInfoDTO> getCorpServiceType(int corpId) throws SQLException {
        final String methodName="getServiceGroupId()";
        knLogger.info(methodName, ": intrnalCorpId :", corpId);
        Connection conn = null;
        ResultSet rs = null;
        int serviceGroupId=0;
        Map<String, KnCorpServiceInfoDTO> corpServiceInfoDTOMap = new HashMap<>();
        KnCorpServiceInfoDTO corpServiceInfoDTO = null;
        try {
            String sql = "SELECT CORPID, SERVICETYPE, SERVICEGRPID FROM " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.CORPSERVICESMAPCACHE.value() +
                    " WHERE CORPID = "+ corpId + ";";
            conn = KnGGConnection.getDBConnection();
            rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                corpServiceInfoDTO = new KnCorpServiceInfoDTO();
                corpServiceInfoDTO.setCorpId(rs.getInt("CORPID"));
                corpServiceInfoDTO.setServiceType(rs.getString("SERVICETYPE"));
                corpServiceInfoDTO.setServiceGrpId(rs.getInt("SERVICEGRPID"));
                corpServiceInfoDTOMap.put(rs.getString("SERVICETYPE"), corpServiceInfoDTO);
            }
            knLogger.info(methodName, "DB values values: ", corpServiceInfoDTOMap);
        } finally {
            KnDbUtil.closeResultSet(rs);
            KnDbUtil.closeConnection(conn);
        }
        return corpServiceInfoDTOMap;

    }

    public Map<String, KnServiceGroupInfoDTO> getSystemServiceMapByGrpId(Integer serviceGrpId) throws SQLException {
        String methodName = "getSystemServiceMapByGrpId(int)";
        Connection conn = null;
        ResultSet rs = null;
        knLogger.debug(methodName, "serviceGrpId", serviceGrpId);
        Map<String, KnServiceGroupInfoDTO> serviceGroupInfoDTOMap = new HashMap<>();
        KnServiceGroupInfoDTO serviceGroupInfoDTO = null;
        try {
            String sql = "SELECT SERVICEGRPID, SERVICETYPE, SERVICEVER, IS_DEFAULT FROM " +
                    KnGGCacheConstants.DG_SCHEMA + GG_CACHE_NAME.SERVICEGROUPINFOCACHE.value() +
                    " WHERE SERVICEGRPID = "+ serviceGrpId + ";";
            conn = KnGGConnection.getDBConnection();
            rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                serviceGroupInfoDTO = new KnServiceGroupInfoDTO();
                serviceGroupInfoDTO.setServiceGrpId(rs.getInt("SERVICEGRPID"));
                serviceGroupInfoDTO.setServiceType(rs.getString("SERVICETYPE"));
                serviceGroupInfoDTO.setServiceVer(rs.getString("SERVICEVER"));
                serviceGroupInfoDTO.setIsDefault(rs.getInt("IS_DEFAULT"));
                serviceGroupInfoDTOMap.put(rs.getString("SERVICETYPE"), serviceGroupInfoDTO);
            }
            knLogger.info(methodName, "values: ", serviceGroupInfoDTOMap);
            return serviceGroupInfoDTOMap;
        } finally {
            KnDbUtil.closeResultSet(rs);
            KnDbUtil.closeConnection(conn);
        }
    }
}
