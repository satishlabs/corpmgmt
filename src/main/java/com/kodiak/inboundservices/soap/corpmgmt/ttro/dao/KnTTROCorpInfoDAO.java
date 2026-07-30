/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.dto.KnMicroSvcsCommonConfig;
import com.kodiak.common.dto.KnXDMSServiceConfigDTO;
import com.kodiak.common.resources.KnDAOSourceTypes;
import com.kodiak.common.resources.KnErrorCodes;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPCorpActivationDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnOPCorpProfileInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSqlQuery;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.CORPFS1;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.CORPFS2;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.CORPID;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.CORPNAME;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.DYNAMIC_QOS_FLAG;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.EXTCORPID;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.LINKED_GW_KEY;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.MAX_CORP_GROUPS;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.MAX_CORP_LISTS;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.MAX_MEMBERS_PER_CORP_GROUP;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.MAX_MEMBERS_PER_CORP_LIST;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.MAX_SUBSCRS;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.OPSCORPFS1;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.OPSCORPFS2;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.PAIRED_CONTACT_LIST_ID;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.POCHOME;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.PRIVACY_AMB_DISC_LISTEN;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.SUBSCR_DEF_PTTRADIO;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.WEB_DISPATCH_ENABLED;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.XDMSHOME;

@Component
public class KnTTROCorpInfoDAO {

    private static final KnLogger knLogger = KnLogger.getLogger(KnTTROCorpInfoDAO.class);
    private static final String TABLENAME = "DG.POCCORPINFO"; // Replace with the actual table name
    private static final String SERVICE_TABLE_NAME = "DG.XDMS_SVC_CONFIG";
    public static final String DEVICE_SHARING_FEATURE_FLAG = "DEVICE_SHARING_FEATURE_FLAG";

    public static final String SELECT_CORP_PROFILE_QRY = "SELECT * FROM " + TABLENAME + " WHERE " +
            EXTCORPID + "= ?";

    public static final String SELECT_EXT_CORP_ID = "SELECT " + EXTCORPID + " FROM " + TABLENAME + " WHERE " +
            CORPID + "=?";

    public static final String SELECT_PRIVACY_AMB_DISC_LISTEN = "SELECT " + PRIVACY_AMB_DISC_LISTEN + " FROM " + TABLENAME + " WHERE " +
            CORPID + "=?";
    private Connection primaryConnection;
    private Connection secondaryConnection;

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
    }

    /**
     * Retrieves the corporate profile details for the specified CORPID.
     * If CORPID is 0, retrieves the profile details for all profile.
     *
     * This method queries the database for the profile information associated with the given corpId.
     * If a profile is found, it populates and returns a {@link KnCorpProfileDTO} object with the details.
     * If no profile is found, a {@link KnCorpDelegationException} is thrown.
     *
     * @param corpId The corporate ID for which the profile details are to be fetched.
     * @return {@link KnCorpProfileDTO} containing the profile details of the specified corporate ID.
     * @throws KnCorpDelegationException if the corporate profile is not found.
     * @throws KnConnectionException if there is an error resolving the database connection.
     * @throws SQLException if a database access error occurs.
     */
    public KnCorpProfileDTO getProfileDetails(int corpId) throws KnCorpDelegationException, KnConnectionException, SQLException {
        final String methodName = "getProfileDetails";
        knLogger.info(methodName, "Fetching profile details for corpId:", corpId);
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnCorpProfileDTO respDTO = new KnCorpProfileDTO();

        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_INFO.getQuery());
            pStmt.setInt(1, corpId);
            rs = pStmt.executeQuery();

            if (rs.next()) {
                respDTO.setCorpId(rs.getInt(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.CORP_ID.getParam()));
                respDTO.setExtCorpId(rs.getString(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.EXT_CORP_ID.getParam()));
                respDTO.setXdmsHome(rs.getString(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.XD_MS_HOME.getParam()));
                respDTO.setUpmSharingEnabled(Integer.parseInt(Optional.ofNullable(rs.getString(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.UPM_SHARING_FLAG.getParam())).orElse("0")));
                respDTO.setWebDispatchEnabled(rs.getInt(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.WEB_DISPATCH_ENABLED.getParam()));
            } else {
                knLogger.warn(methodName, ": Profile not found for corpId:", corpId);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_PROFILE_DOES_NOT_EXIST, " Invalid corporate profile");
            }
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "Profile not found.", e);
            throw e;
        } catch (KnConnectionException e) {
            knLogger.error(methodName, "Connection not established.", e);
            throw e;
        } catch (SQLException e) {
            knLogger.error(methodName, "SQL exception occurred.", e);
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.info(methodName, "Fetched profile info: ", respDTO);
        return respDTO;
    }
    public String getExtCorpId(int corpId) throws KnDAOException {
        String methodName = "getExtCorpId(int)";
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String extCorpId = null;
        knLogger.debug( methodName, "ENTRY: CorpID: ", corpId);
        try {
            query = SELECT_EXT_CORP_ID;
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);
            pStmt.setInt(1, corpId);

            rs = pStmt.executeQuery();
            if (rs.next()) {
                extCorpId = rs.getString(EXTCORPID).trim();
            } else {
                knLogger.error( methodName, "Corporate Profile Doesnt exist" + query);
                throw new KnDAOException(KnErrorCodes.DAO.ROW_NOT_FOUND, "Corporate Profile Doesnt exist");
            }
        }
        catch (KnDAOException e) {
            knLogger.error( methodName, "DAO Exception - " , e);
            throw e;
        } catch (SQLException sqlE) {
            knLogger.error( methodName, "SQLException occurred");
            throw KnDbUtil.processException(sqlE, "Failed to Select extCorp ID - " + sqlE.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCCORPINFO", query);
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected Exception - " , e);
            throw KnDbUtil.processException(e, "Failed to Select extCorp ID - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCCORPINFO", query);
        } finally {
            KnDbUtil.closeResultSet(rs);
            KnDbUtil.closeStatement(pStmt);
            KnDbUtil.closeConnection(conn);
            knLogger.info( methodName, "EXIT : ExtCorpId from CorpInfo  - ",extCorpId);
        }
        return extCorpId;
    }
    public KnOPCorpProfileInfoDTO getCorpProfileInfo(String extCorpId) throws KnDAOException {
        String methodName = "getCorpProfileInfo(String)";
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnOPCorpProfileInfoDTO respDTO = null;
        knLogger.debug( methodName, "ENTRY : ExtCorpId: ", extCorpId);
        try {
            query = SELECT_CORP_PROFILE_QRY;
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);
            pStmt.setString(1, extCorpId);

            rs = pStmt.executeQuery();
            respDTO = new KnOPCorpProfileInfoDTO();

            if (rs != null) {
                while (rs.next()) {
                    respDTO.setCorpId(rs.getInt(CORPID));
                    respDTO.setExtCorpId(rs.getString(EXTCORPID));
                    respDTO.setCorporateName(rs.getString(CORPNAME));
                    respDTO.setPairedContactListId(rs.getInt(PAIRED_CONTACT_LIST_ID));
                    respDTO.setMaxSubscribers(rs.getInt(MAX_SUBSCRS));
                    respDTO.setMaxCorpGroups(rs.getInt(MAX_CORP_GROUPS));
                    respDTO.setMaxMembersPerCorpGroup(rs.getInt(MAX_MEMBERS_PER_CORP_GROUP));
                    respDTO.setMaxCorpLists(rs.getInt(MAX_CORP_LISTS));
                    respDTO.setMaxMembersPerCorpList(rs.getInt(MAX_MEMBERS_PER_CORP_LIST));
                    respDTO.setPocHome(rs.getString(POCHOME));
                    String corpFs2=rs.getString(CORPFS2)!=null?rs.getString(CORPFS2): KnGeneralUtil.convertLongToHexString(rs.getLong(CORPFS1));
                    respDTO.setCorpFS2(corpFs2);
                    String opsCorpFs2=rs.getString(OPSCORPFS2)!=null?rs.getString(OPSCORPFS2):KnGeneralUtil.convertLongToHexString(rs.getLong(OPSCORPFS1));
                    respDTO.setOpsCorpFS2(opsCorpFs2);
                    respDTO.setXDMSHome(rs.getString(XDMSHOME));
                    respDTO.setLinkedGwKey(rs.getString(LINKED_GW_KEY));
                    respDTO.setDynamicQosFlag(rs.getInt(DYNAMIC_QOS_FLAG));
                    // respDTO.setHierarchyType(KnConstants.HIERARCHY_TYPE.validate(rs.getInt(CORP_HIERARCHY)));
                    respDTO.setWebDispatchEnabled(rs.getInt(WEB_DISPATCH_ENABLED));
                    respDTO.setSubsDefPttRadio(rs.getInt(SUBSCR_DEF_PTTRADIO));
                }
            } else {
                knLogger.error( methodName, "Corporate Profile Doesnt Exist");
                throw new KnDAOException(KnErrorCodes.DAO.ROW_NOT_FOUND, "Corporate profile doesnt exist");
            }

        } catch (KnDAOException e) {
            knLogger.error( methodName, "DAO Exception - " , e);
            throw e;
        } catch (SQLException sqlE) {
            knLogger.error( methodName, "SQLException occured");
            throw KnDbUtil.processException(sqlE, "Failed to Select Corp Profile - " + sqlE.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "SQLException", query);
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected Exception - " , e);
            throw KnDbUtil.processException(e, "Failed to Select Corp Profile - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "Exception", query);
        } finally {
            KnDbUtil.closeResultSet(rs);
            KnDbUtil.closeStatement(pStmt);
            KnDbUtil.closeConnection(conn);
            knLogger.info( methodName, "EXIT: CorpProfileInfo from CorpInfo - ", respDTO);
        }
        return respDTO;
    }
    public Integer getPrivacyAmbDiscListenFlag(int corpId) throws KnDAOException {
        String methodName = "getPrivacyAmbDiscListenFlag(int)";
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        Integer privacyAmbDiscListen=null;
        knLogger.info( methodName, "ENTRY : CorpId: " + corpId);
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            query = SELECT_PRIVACY_AMB_DISC_LISTEN;
            pStmt = conn.prepareStatement(query);
            pStmt.setInt(1, corpId);
            rs = pStmt.executeQuery();

            if (rs.next()) {
                if(rs.getString(PRIVACY_AMB_DISC_LISTEN) != null) {
                    privacyAmbDiscListen = Integer.parseInt(rs.getString(PRIVACY_AMB_DISC_LISTEN));
                }
                else
                {
                    privacyAmbDiscListen = null;
                }
            } else {
                knLogger.error( methodName, "Row not found");
            }

        } catch (SQLException sqlE) {
            knLogger.error( methodName, "SQLException occured");
            throw KnDbUtil.processException(sqlE, "Failed to Select Privacy Ambient Disc Listen - " + sqlE.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.XDM_POC_CORPINFO, query);
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected Exception - " , e);
            throw KnDbUtil.processException(e, "Failed to Select Privacy Ambient Disc Listen - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.XDM_POC_CORPINFO, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info( methodName, "EXIT: PrivacyAmbientDiscListen Flag - ",privacyAmbDiscListen);
        }
        return privacyAmbDiscListen;
    }
    public KnXDMSServiceConfigDTO retrieveXDMSServiceConfig() throws KnConnectionException, SQLException {
        String methodName = "retrieveXDMSServiceConfig(KnPersisterTxn)";
        knLogger.debug(methodName," ENTRY: retrieve XDMS Service Config Txn - ");
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnXDMSServiceConfigDTO xdmsServiceConfigDTO = new KnXDMSServiceConfigDTO();

        knLogger.debug(methodName, "ENTRY: retrieve XDMS Service Config Txn - ");
        try {
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            String query = "SELECT MAXCONTACTSPERREQUEST FROM " + SERVICE_TABLE_NAME;
            pStmt = conn.prepareStatement(query);
            rs = pStmt.executeQuery();
            if (rs.next()) {
                xdmsServiceConfigDTO.setMaxContactPerRequest(rs.getInt("MAXCONTACTSPERREQUEST"));
            }
        } catch (KnConnectionException e) {
            knLogger.error(methodName, "Error while fetching profile info from DAO");
            throw e;
        } catch (SQLException e) {
            knLogger.error(methodName, "Error while fetching profile info from DAO");
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.info(methodName, "Fetched service info ", xdmsServiceConfigDTO);
        return xdmsServiceConfigDTO;
    }

    public String retriveDeviceSharingFlag(int clusterId) throws KnConnectionException, SQLException{
        String methodName = "retriveDeviceSharingFlag(KnPersisterTxn)";
        knLogger.debug(methodName," ENTRY: retrieve retriveDeviceSharingFlag - ");
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String deviceSharingFlag = null;

        try {
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            String query = "SELECT PARAMVALUE FROM DG.MICROSVCS_COMMONCONFIG WHERE PARAMNAME = 'DEVICE_SHARING_FEATURE_FLAG' AND CLUSTERID = ?";
            pStmt = conn.prepareStatement(query);
            pStmt.setInt(1, clusterId);
            rs = pStmt.executeQuery();
            if (rs.next()) {
                deviceSharingFlag = rs.getString("PARAMVALUE");
            }
        } catch (KnConnectionException e) {
            knLogger.error(methodName, "Error while fetching profile info from DAO");
            throw e;
        } catch (SQLException e) {
            knLogger.error(methodName, "Error while fetching profile info from DAO");
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.info(methodName, "Fetched deviceSharingValue ", deviceSharingFlag);
        return deviceSharingFlag;
    }

    public Map<String, KnIPCorpActivationDTO> getActivationCodeForCorpoateSubscriber(List<String> filteredMdns, Connection primaryConnection) throws KnConnectionException, SQLException {
        String methodName = "getActivationCodeForCorpoateSubscriber";
        knLogger.debug(methodName," ENTRY: getActivationCodeForCorpoateSubscriber - ");
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        int index = 1;
        Map<String, KnIPCorpActivationDTO> subscriberActlist = new HashMap<String, KnIPCorpActivationDTO>();
        try {
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            String query = "SELECT TVSKI.MDN,TVSKI.SUBSCRIPTIONKEY,TVSKI.INSERTIONTIME,TVSKI.EXPIRYTIME FROM DG.TMPVASSUBSCRIPTIONKEYINFO TVSKI WHERE MDN IN (MDNLIST)";
            query = KnDbUtil.formCommaSeperatedQuesMarks(filteredMdns,query,"MDNLIST");
            pStmt = conn.prepareStatement(query);

            for(String mdn : filteredMdns){
                pStmt.setString(index++, mdn);
            }
            rs = pStmt.executeQuery();

            while (rs.next()) {
                String mdn = rs.getString(1).trim();
                KnIPCorpActivationDTO activationDTO = new KnIPCorpActivationDTO();
                activationDTO.setMdn(mdn);
                activationDTO.setActivationCode(rs.getString(2));
                activationDTO.setActivationTimestamp(rs.getTimestamp(3));
                activationDTO.setExpiryTimestamp(rs.getTimestamp(4));
                subscriberActlist.put(mdn, activationDTO);
            }
        } catch (KnConnectionException e) {
            knLogger.error(methodName, "Error while fetching getActivationCodeForCorpoateSubscriber info from DAO");
            throw e;
        } catch (SQLException e) {
            knLogger.error(methodName, "Error while fetching getActivationCodeForCorpoateSubscriber info from DAO");
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.info(methodName, "Fetched activation info ", subscriberActlist.size());
        return subscriberActlist;

    }

    /**
     * <b>
     * <h7>
     * Retrieves a list of MicroService Common Configurations for a given cluster ID.
     * Cluster id is optional parameter. If not provided, it fetches all common configurations.
     * Parameters can be filtered based on the provided paramName or fetches all if not provided.</h7>
     * </b>
     * @param clusterId The ID of the cluster for which the configurations are to be retrieved.
     * @param paramName The name of the parameter to filter the configurations.
     * @return A list of `KnMicroSvcsCommonConfig` objects containing the common configurations
     * for the specified cluster. Returns `null` if an error occurs during retrieval.
     * @throws SQLException          If a database access error occurs.
     * @throws DataAccessException   If there is an error accessing the data.
     * @throws KnConnectionException If there is an error resolving the database connection.
     */
    public List<KnMicroSvcsCommonConfig> retrieveMSSvcsCommonConfig(int clusterId, String paramName) throws SQLException, DataAccessException, KnConnectionException {
        String methodName = "retrieveMSSvcsCommonConfig(int clusterId, String paramName)";
        knLogger.info(methodName," retrieve MicroService Common Properties" );
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        try {
            // Resolve the primary database connection
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);

            // Prepare the SQL statement with the provided clusterId and paramName
            pStmt = conn.prepareStatement(KnSqlQuery.EMERGENCY_QUERY.MS_COMMON_CONFIG.getQuery());

            // Set the parameters for the prepared statement
            pStmt.setInt(1, clusterId);
            pStmt.setString(2, paramName);

            // Execute the query and obtain the result set
            rs = pStmt.executeQuery();
            List<KnMicroSvcsCommonConfig> knMSList = new LinkedList<>();
            while (rs.next()) {
                KnMicroSvcsCommonConfig knMicroSvcsCommonConfig = new KnMicroSvcsCommonConfig();
                knMicroSvcsCommonConfig.setCountryCode(rs.getString(KnSqlQuery.EMERGENCY_QUERY.EMERGENCY_QUERY_COLUMNS.COUNTRY_CODE.getParam()));
                knMicroSvcsCommonConfig.setClusterId(rs.getInt(KnSqlQuery.EMERGENCY_QUERY.EMERGENCY_QUERY_COLUMNS.CLUSTER_ID.getParam()));
                knMicroSvcsCommonConfig.setParamName(rs.getString(KnSqlQuery.EMERGENCY_QUERY.EMERGENCY_QUERY_COLUMNS.PARAM_NAME.getParam()));
                knMicroSvcsCommonConfig.setParamValue(rs.getString(KnSqlQuery.EMERGENCY_QUERY.EMERGENCY_QUERY_COLUMNS.PARAM_VALUE.getParam()));
                knMicroSvcsCommonConfig.setLastUpdateTime(rs.getLong(KnSqlQuery.EMERGENCY_QUERY.EMERGENCY_QUERY_COLUMNS.LAST_UPDATE_TIME.getParam()));
                knMSList.add(knMicroSvcsCommonConfig);
            }
            return knMSList;
        } catch (SQLException e) {
            knLogger.error(methodName," Error while fetching MicroService Common Properties from DAO" );
            throw  e;
        } catch (DataAccessException e) {
            knLogger.error(methodName," Exception occurred due to SQL syntax error" );
            throw e;
        } catch (KnConnectionException e) {
            knLogger.error(methodName,"Exception occurred due to DB Connection not established" );
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName,"Exception due to Internal server error");
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info("Successfully connections are closed");
        }
    }

    /**
     * Retrieves the subscriber profile details for the specified MDN (Mobile Directory Number).
     *<p>
     * This method queries the database for the subscriber profile information associated with the given MDN.
     * If a profile is found, it populates and returns a {@link KnSubsProfileDTO} object with the details.
     * If no profile is found, a {@link KnCorpDelegationException} is thrown.
     *</p>
     * @param mdn The mobile directory number for which the subscriber profile details are to be fetched.
     * @return {@link KnSubsProfileDTO} containing the profile details of the specified MDN.
     * @throws KnCorpDelegationException if the subscriber profile is not found.
     * @throws KnConnectionException if there is an error resolving the database connection.
     * @throws SQLException if a database access error occurs.
     */
    public KnSubsProfileDTO getSubscriberProfile(String mdn) throws KnCorpDelegationException,KnConnectionException, SQLException {
        String methodName = "getSubscriberProfile(KnPersisterTxn persistTxn)";
        knLogger.info(methodName,"retrieve Subscriber profile ");
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnSubsProfileDTO subsProfileDTO = new KnSubsProfileDTO();
        try{
            // Resolve the secondary database connection
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            // Prepare the SQL statement with the provided MDN
            pStmt = conn.prepareStatement(KnSqlQuery.POC_CORP_INFO_QUERY.SUB_PROFILE_DETAILS.getQuery());
            // Set the MDN parameter for the prepared statement
            pStmt.setString(1, mdn);
            // Execute the query and obtain the result set
            rs = pStmt.executeQuery();

            if (rs.next()) {
                subsProfileDTO.setMdn(rs.getString(KnSqlQuery.POC_CORP_INFO_QUERY.SUB_PROFILE_QUERY_COLUMNS.MDN.getParam()));
                subsProfileDTO.setCorpId(rs.getInt(KnSqlQuery.POC_CORP_INFO_QUERY.SUB_PROFILE_QUERY_COLUMNS.CORP_ID.getParam()));
                subsProfileDTO.setActiveFS2(rs.getString(KnSqlQuery.POC_CORP_INFO_QUERY.SUB_PROFILE_QUERY_COLUMNS.ACTIVE_FS2.getParam()));
                int clientType = rs.getInt(KnSqlQuery.POC_CORP_INFO_QUERY.SUB_PROFILE_QUERY_COLUMNS.CLIENT_TYPE.getParam());
                subsProfileDTO.setClientType(clientType);
                subsProfileDTO.setSubsClientType(clientType);
                return subsProfileDTO;
            } else {
                knLogger.warn(methodName,"Subscriber Profile not found for mdn:", mdn);
                throw new KnCorpDelegationException(KnCorpServiceConstants.ERROR_CODE_INVALID_POC_SUBSCRIBER, " Invalid subscriber profile");
            }
        }catch (KnCorpDelegationException e){
            throw e;
        } catch (SQLException e){
            knLogger.error(methodName,", SQL exception occurred while fetching Subscriber profile", methodName);
            throw e;
        } catch (KnConnectionException e) {
            knLogger.error(methodName,", Database connection not established");
            throw e;
        } catch (Exception e){
            knLogger.error(methodName,", Unknown exception occurred while fetching Subscriber profile");
            throw e;
        }finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName,"Successfully connections are closed");
        }
    }
    public Map<String, String> retriveKeyListFromCommonConfig(Collection<String> keyList, int clusterId) throws KnConnectionException, SQLException{
        String methodName = "retriveKeyListFromCommonConfig(Collection<String>, int)";
        knLogger.debug(methodName," ENTRY: retrieve retriveKeyListFromCommonConfig - ");
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        Map<String, String> configMap = new HashMap<String, String>();
        try {
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            StringBuffer keys = KnDbUtil.convertListToStringBuffer(keyList);
            String query = "SELECT PARAMNAME, PARAMVALUE FROM DG.MICROSVCS_COMMONCONFIG WHERE PARAMNAME IN "+keys.toString()+" AND CLUSTERID = ?";
            pStmt = conn.prepareStatement(query);
            pStmt.setInt(1, clusterId);
            rs = pStmt.executeQuery();
            while (rs.next()) {
                configMap.put(rs.getString("PARAMNAME"), rs.getString("PARAMVALUE"));
            }
        } catch (KnConnectionException e) {
            knLogger.error(methodName, "Error while fetching profile info from DAO");
            throw e;
        } catch (SQLException e) {
            knLogger.error(methodName, "Error while fetching profile info from DAO");
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.info(methodName, "Fetched retriveKeyListFromCommonConfig ");
        return configMap;
    }

    public Map<String, String> retriveRtxEnvVariableInfo(Collection<String> keyList) throws KnConnectionException, SQLException{
        String methodName = "retriveRtxEnvVariableInfo(Collection<String>)";
        knLogger.debug(methodName," ENTRY: retrieve retriveRtxEnvVariableInfo - ");
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        Map<String, String> configMap = new HashMap<String, String>();
        try {
            conn = KnDbManager.resolvePrimaryConnection(primaryConnection);
            StringBuffer keys = KnDbUtil.convertListToStringBuffer(keyList);
            String query = "SELECT PARAMNAME, PARAMVALUE FROM DG.RTXENVVARIABLEINFO WHERE PARAMNAME IN " + keys.toString();
            pStmt = conn.prepareStatement(query);
            rs = pStmt.executeQuery();
            if (rs.next()) {
                configMap.put(rs.getString("PARAMNAME"), rs.getString("PARAMVALUE"));
            }
        } catch (KnConnectionException e) {
            knLogger.error(methodName, "Error while fetching profile info from DAO");
            throw e;
        } catch (SQLException e) {
            knLogger.error(methodName, "Error while fetching profile info from DAO");
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.info(methodName, "Fetched retriveRtxEnvVariableInfo ");
        return configMap;
    }




}
