/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.commdto.common.KnSubsCameraInfo;
import com.kodiak.common.commdto.common.KnSubscriberFeatureBitInfo;
import com.kodiak.common.commdto.response.KnCorpSubscrFeatureSetRespDto;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.resources.KnDAOSourceTypes;
import com.kodiak.common.resources.KnErrorCodes;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.*;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSqlQuery;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

import static com.kodiak.common.resources.KnConstants.MDN;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.MDNLIST;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.USERIDS;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSubscriberInfoConstant.*;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil.formCommaSeperatedQuesMarks;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil.replaceContactWithValue;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_PROFILE_DOES_NOT_EXIST;


@Component
public class KnTTROSubscriberInfoDAO {

    private static final KnLogger knLogger = KnLogger.getLogger(KnTTROSubscriberInfoDAO.class);

    private Connection primaryConnection;
    private Connection secondaryConnection;

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
    }


    public void getSelectSubsProfileResult(KnSubsProfileDTO subsProfileInfoDto, ResultSet rs)
            throws SQLException, UnsupportedEncodingException {
        subsProfileInfoDto.setMdn(rs.getString(MDN).trim());
        subsProfileInfoDto.setPoCHome(rs.getString(POC_HOME));
        subsProfileInfoDto.setPresenceHome(rs.getString(PRESENCE_HOME));
        subsProfileInfoDto.setXDMSHome(rs.getString(XDMS_HOME));
        subsProfileInfoDto.setServiceAuthStatus(rs.getInt(SERVICE_AUTH_STATUS));
        subsProfileInfoDto.setPublicSubscriptionType(rs.getInt(PUBLIC_SUBSCRIPTION_TYPE));
        subsProfileInfoDto.setCorporateSubscriptionType(rs.getInt(CORP_SUBSCRIPTION_TYPE));
        subsProfileInfoDto.setCorpId(rs.getInt(CORP_ID));
        int corpPairingInd = rs.getInt(CORP_CONTACT_PAIRING_IND);
        if (corpPairingInd == 1) {
            subsProfileInfoDto.setPairingInd(true);
        } else {
            subsProfileInfoDto.setPairingInd(false);
        }
        String imei = rs.getString(IMEI);
        if (imei != null) {
            imei = imei.trim();
        }
        subsProfileInfoDto.setIMEI(imei);
        subsProfileInfoDto.setAffiliateId(rs.getString(AFFILIATE_ID));
        subsProfileInfoDto.setPayType(rs.getInt(PAY_TYPE));
        subsProfileInfoDto.setSubsCreationTime(rs.getLong(SUBSCR_CREATION_TIME));
        subsProfileInfoDto.setLastProfileUpdateTime(rs.getLong(LAST_PROFILE_UPDATE_TIME));
        subsProfileInfoDto.setCorpContactListId(rs.getInt(CORPCONTACTLISTID));
        subsProfileInfoDto.setUserAgent(rs.getString(USER_AGENT));
        subsProfileInfoDto.setClientPassword(rs.getString(CLIENT_PASSWORD));
        subsProfileInfoDto.setEmailAddress(rs.getString(EMAIL));
        subsProfileInfoDto.setSubsClientType(rs.getInt(CLIENT_TYPE));
        subsProfileInfoDto.setDispatchGroupMember(rs.getInt(DISPATCH_GRP_MEMBER));
        subsProfileInfoDto.setClientPVmajorVer(rs.getInt(CLIENTPV_MAJORVERSION));
        subsProfileInfoDto.setClientPVminorVer(rs.getInt(CLIENTPV_MINORVERSION));
        subsProfileInfoDto.setAccountId(rs.getString(ACCOUNT_ID));
        subsProfileInfoDto.setPamAccId(rs.getInt(PAMACC_ID));
        subsProfileInfoDto.setVocoderId(rs.getInt(VOCODERID));
        //subsProfileInfoDto.setHierarchyType(KnConstants.HIERARCHY_TYPE.validate(rs.getInt(ADDLINFO)));
        subsProfileInfoDto.setLastActivationTime(rs.getLong(LAST_ACTIVATION_TIME));
        subsProfileInfoDto.setDispatchType(rs.getInt(DISPATCH_TYPE));
        String derKey = rs.getString(DERIVED_KEY);
        if (derKey != null && !(derKey.isEmpty())){
            subsProfileInfoDto.setDerivedKey(KnGeneralUtil.convertAsciiToHex(derKey));
        }
        subsProfileInfoDto.setUserId(rs.getString(USER_ID));
        if (rs.getString(SUBSCR_NAME) != null)
            subsProfileInfoDto.setNetworkName(new String(rs.getString(SUBSCR_NAME).getBytes("8859_1"), "UTF-8"));
        subsProfileInfoDto.setUfmi(rs.getString(UFMI));
        subsProfileInfoDto.setiDenUserName(rs.getString(IDEN_USERNAME));
        subsProfileInfoDto.setiDenPassword(rs.getString(IDEN_PASSWORD));
        subsProfileInfoDto.setiDenBusUnitId(rs.getString(IDEN_BUSUNITID));
        subsProfileInfoDto.setPoCStatusOP(rs.getInt(SERVICE_STATUS_OP));
        subsProfileInfoDto.setPoCStatusAU(rs.getInt(SERVICE_STATUS_AUTHUSER));
        subsProfileInfoDto.setServiceStatusOp(rs.getInt(SERVICE_STATUS_OP));
        subsProfileInfoDto.setServiceStatusAuthUser(rs.getInt(SERVICE_STATUS_AUTHUSER));
        subsProfileInfoDto.setLicenseType(rs.getInt(LICENSE_TYPE));
        if(rs.getString(ALIAS_MDN) != null) subsProfileInfoDto.setAliasMdn(rs.getString(ALIAS_MDN).trim());
        subsProfileInfoDto.setQppPkgId(rs.getInt(QPPPACKID));
        subsProfileInfoDto.setFirstNetIndicator(rs.getString(SEGMENT_INDICATOR));
        subsProfileInfoDto.setMcpttCompliance(rs.getInt(MCPTT_COMPLIANCE));
        String subsFs2=rs.getString(SUBS_FS2)!=null?rs.getString(SUBS_FS2):KnGeneralUtil.convertLongToHexString(rs.getLong(SUBS_FS1));
        subsProfileInfoDto.setSubsFS2(subsFs2);
        String clientsFs2=rs.getString(CLIENT_FS2)!=null?rs.getString(CLIENT_FS2):KnGeneralUtil.convertLongToHexString(rs.getLong(CLIENT_FS1));
        subsProfileInfoDto.setClientFS2(clientsFs2);
        String activeFs2=rs.getString(ACTIVE_FS2)!=null?rs.getString(ACTIVE_FS2):KnGeneralUtil.convertLongToHexString(rs.getLong(ACTIVE_FS1));
        subsProfileInfoDto.setActiveFS2(activeFs2);
        String opsFs2=rs.getString(OPS_FS2)!=null?rs.getString(OPS_FS2):KnGeneralUtil.convertLongToHexString(rs.getLong(OPS_FS1));
        subsProfileInfoDto.setOpsFS2(opsFs2);
        String corpAdminFs2=rs.getString(CORPADMIN_FS2)!=null?rs.getString(CORPADMIN_FS2):KnGeneralUtil.convertLongToHexString(rs.getLong(CORPADMIN_FS1));
        subsProfileInfoDto.setCorpAdminFS2(corpAdminFs2);
        String xdmsFs1=rs.getString(XDMS_FS2)!=null?rs.getString(XDMS_FS2):KnGeneralUtil.convertLongToHexString(rs.getLong(XDMS_FS1));
        subsProfileInfoDto.setXdmsFS2(xdmsFs1);
        if (null != rs.getString(MC_ID)) {
            subsProfileInfoDto.setMcId(new String(rs.getBytes(MC_ID), StandardCharsets.UTF_8));
        }
        if (null != rs.getString(MC_PTTID)) {
            subsProfileInfoDto.setMcpttId(new String(rs.getBytes(MC_PTTID), StandardCharsets.UTF_8));
        }
        if (null != rs.getString(MC_VIDEOID)) {
            subsProfileInfoDto.setMcVideoId(new String(rs.getBytes(MC_VIDEOID), StandardCharsets.UTF_8));
        }
        if (null != rs.getString(MC_DATAID)) {
            subsProfileInfoDto.setMcDataId(new String(rs.getBytes(MC_DATAID), StandardCharsets.UTF_8));
        }
        subsProfileInfoDto.setUserProfileIndex(rs.getInt(USERPROFILEINDEX));
        subsProfileInfoDto.setIsDefaultProfile(rs.getInt(ISDEFAULTPROFILE));
        subsProfileInfoDto.setFeatureRelVersion(rs.getString(FEATURE_REL_VERSION) != null ?
                rs.getString("FEATURE_REL_VERSION") : "0.0");
        subsProfileInfoDto.setSwType(rs.getInt(CLIENT_SW_INF));
        subsProfileInfoDto.setPlatformType(rs.getInt(CLIENT_PLATFORM_TYPE));
        subsProfileInfoDto.setDynamicQosFlag(rs.getInt(DYNAMIC_QOS_FLAG));
        if (rs.getString(USERPROFILEFS2) != null) {
            subsProfileInfoDto.setUserProfileFS2(rs.getString(USERPROFILEFS2));
        }
        if(rs.getString(USER_ID)!=null){
            subsProfileInfoDto.setUserId(rs.getString(USER_ID));
        }
        subsProfileInfoDto.setUserProfileId(rs.getString(USERPROFILEID));
        subsProfileInfoDto.setCameraType((Integer)rs.getObject(CAMERA_TYPE));
        subsProfileInfoDto.setPrivacyOptStatus(rs.getInt(PRIVACY_OPT_STATUS));
    }

    public Map<String, Integer> getSubscriberServiceAuthStatus(List<String> mdns) throws KnDAOException {
        String methodName = "getSubscriberServiceAuthStatus(List<String>)";
        knLogger.info(methodName, "Entry : mdns", KnGDPRTemplate.mdnList(mdns));

        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        Map<String, Integer> serviceAuthStatusMap = new HashMap<>();

        final String query = "SELECT " + KnConstants.MDN + ", " + KnConstants.SERVICE_AUTH_STATUSS + " FROM " + TABLENAME + " WHERE " + MDN + " IN ("
                + mdns.stream().map(mdn -> "?").collect(Collectors.joining(",")) + ")";
        knLogger.info(methodName, "ENTRY: Get Service Auth Status for MDNs - ", KnGDPRTemplate.mdnList(mdns));
        try {

            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);

            for (int i = 0; i < mdns.size(); i++) {
                pStmt.setString(i + 1, mdns.get(i));
            }

            knLogger.debug(methodName, "Query: Executing - ", query);
            rs = pStmt.executeQuery();
            knLogger.debug(methodName, "Query: Executed ");

            while (rs != null && rs.next()) {
                String mdn = rs.getString(MDN);
                int authStatus = rs.getInt(KnConstants.SERVICE_AUTH_STATUSS);
                serviceAuthStatusMap.put(mdn, authStatus);
            }

            knLogger.info(methodName, "result from query", serviceAuthStatusMap);

        } catch (SQLException e) {
            knLogger.error(methodName, "SQL Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to retrieve subsInfo for mdn - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCCORPINFO", query);
        } catch (KnDAOException e) {
            knLogger.error(methodName, "DAO Exception - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to retrieve subsInfo for mdn - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCCORPINFO", query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, secondaryConnection == null ? conn : null);
            knLogger.debug(methodName, "EXIT : subsInfo ->", serviceAuthStatusMap);
        }

        return serviceAuthStatusMap;
    }

    public Map<String, String> getMdnByUsingAliasMdn(List<String> mdnList) throws KnDAOException {
        String methodName = "getMdnByUsingAliasMdn(Collection<String>, boolean, KnPersisterTxn)";
        knLogger.debug(methodName, "ENTRY : mdnList size -> ", mdnList.size());

        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        Map<String, String> subsMap = new HashMap<>();
        String query = GET_MDN_BY_USING_ALIAS_MDN;
        try {
            query = replaceContactWithValue(query, MDNLIST, formCommaSeperatedQuesMarks(mdnList));
            knLogger.debug(methodName, "Query -> ", query);

            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);

            int index = 1;
            for (String mdn : mdnList) {
                pStmt.setString(index++, mdn);
            }

            rs = pStmt.executeQuery();
            knLogger.debug(methodName, "Query executed successfully.");

            while (rs != null && rs.next()) {
                subsMap.put(rs.getString(3).trim(), rs.getString(1).trim());
            }

            knLogger.debug(methodName, "aliasMdn & Mdn Map size -> ", subsMap.size());
        } catch (SQLException e) {
            knLogger.error(methodName, "SQL Exception occurred -> ", e);
            throw KnDbUtil.processException(e, "Failed to retrieve Subs info. SQL error- " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCCORPINFO", query);

        } catch (KnDAOException e) {
            knLogger.error(methodName, "DAO Exception occurred -> ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred -> ", e);
            throw KnDbUtil.processException(e, "Unexpected Exception occurred ->" + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCCORPINFO", query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.debug(methodName, "EXIT : aliasMdn & Mdn Map -> ", subsMap);
        }

        return subsMap;
    }
    public Map<String, String> getMdnByUsingUserId(Collection<String> userIds) throws KnDAOException {
        String methodName = "getMdnByUsingUserId(Collection<String>)";
        knLogger.debug(methodName, "ENTRY : USERIDS ", userIds.size());
        Connection conn=null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        int index=1;
        Map<String, String> subsMap = new HashMap<>();
        String query = GET_MDN_BY_USING_USER_ID;
        try {
            query = replaceContactWithValue(query, USERIDS, formCommaSeperatedQuesMarks(userIds));
            knLogger.debug(methodName, "Query -> ", query);

            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            knLogger.debug(methodName, "query", query);
            pStmt = conn.prepareStatement(query);
            for(String mdn:userIds){
                pStmt.setString(index++, mdn);
            }
            rs = pStmt.executeQuery();
            knLogger.debug(methodName, "Query executed successfully.");
            while (rs.next()) {
                subsMap.put(rs.getString(4).trim(), rs.getString(1).trim());
            }
            knLogger.debug(methodName, "userId & Mdn Map size", subsMap.size());
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred -> ", e);
            throw KnDbUtil.processException(e, "Failed to retrieve Subs info. Unexpected error: " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCCORPINFO", query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.debug(methodName, "EXIT : UserId & UserId Map -> ", subsMap.size());
        }
        return subsMap;
    }
    public KnOPSubsProfileInfoDTO retrieveSubscriberInfoByAliasMdn(String aliasMdn) throws KnDAOException {
        String methodName = "retrieveSubscriberInfoByAliasMdn(String)";
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnOPSubsProfileInfoDTO subsProfileInfoDto = null;
        knLogger.debug(methodName, "ENTRY: Alias MDN - ", aliasMdn);
        try {

            StringBuilder strBuffer = KnSubscriberInfoConstant.getSelectSubsProfileQuery();
            strBuffer.append(ALIAS_MDN).append("=?");
            query = strBuffer.toString();
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);
            pStmt.setString(1, aliasMdn);
            rs = pStmt.executeQuery();

            if (rs.next()) {
                subsProfileInfoDto = new KnOPSubsProfileInfoDTO();
                getSelectSubsProfileResult(subsProfileInfoDto, rs);
            } else {
                knLogger.info(methodName, "Subscriber Profile doesn't exist");
            }

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to select Subscriber Profile - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCRINFO, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName, "EXIT : Subscriber Profile: ", subsProfileInfoDto);
        }
        return subsProfileInfoDto;
    }
    public KnOPSubsProfileInfoDTO retrieveSubscriberInfoByUserId(String userId) throws KnDAOException {
        String methodName = "retrieveSubscriberInfoByUserId(String)";
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnOPSubsProfileInfoDTO subsProfileInfoDto = null;
        knLogger.debug(methodName, "ENTRY: User ID: ", userId.toLowerCase());
        try {

            StringBuilder strBuffer = getSelectSubsProfileQuery();
            strBuffer.append(LOWER_USER_ID).append("=?");
            query = strBuffer.toString();
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);
            pStmt.setString(1, userId.toLowerCase());
            rs = pStmt.executeQuery();

            if (rs.next()) {
                subsProfileInfoDto = new KnOPSubsProfileInfoDTO();
                getSelectSubsProfileResult(subsProfileInfoDto, rs);
            } else {
                knLogger.error(methodName, "Subscriber Profile doesn't exist");
            }

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to select Subscriber Profile - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCRINFO, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName, "EXIT: Subscriber Profile ", subsProfileInfoDto);
        }
        return subsProfileInfoDto;
    }
    public KnOPSubsProfileInfoDTO selectSubscriberProfile(String mdn) throws KnDAOException {
        String methodName = "selectSubscriberProfile(mdn)";
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnOPSubsProfileInfoDTO subsProfileInfoDto = new KnOPSubsProfileInfoDTO();
        knLogger.info(methodName, "ENTRY: MDN: ", KnGDPRTemplate.mdn(mdn));
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            StringBuilder strBuffer = getSelectSubsProfileQuery();
            strBuffer.append(MDN).append("=?");
            query = strBuffer.toString();

            pStmt = conn.prepareStatement(query);
            pStmt.setString(1, mdn);

            knLogger.debug(methodName, "Query: Executing - ", query, ", mdn - ", KnGDPRTemplate.mdn(mdn));
            rs = pStmt.executeQuery();

            if (rs.next()) {
                subsProfileInfoDto = new KnOPSubsProfileInfoDTO();
                getSelectSubsProfileResult(subsProfileInfoDto, rs);
            } else {
                knLogger.error(methodName, "Subscriber Profile doesn't exist");
                throw new KnDAOException(KnErrorCodes.DAO.ROW_NOT_FOUND, "Subscriber Profile does not exist");
            }

            knLogger.debug(methodName, "returning subscriber Profile Info ", subsProfileInfoDto,
                    "ActiveFs",subsProfileInfoDto.getActiveFS2(),"authstatus",subsProfileInfoDto.getServiceAuthStatus());

        } catch (KnDAOException dbConne) {
            knLogger.error(methodName, "DAO Exception occurred");
            throw dbConne;
        } catch (SQLException sqlE) {
            knLogger.error(methodName, "SQL Exception occurred");
            throw KnDbUtil.processException(sqlE, "Failed to select Subscriber Profile - " + sqlE.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.XDMS_SVC_CONFIG, query);
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to select Subscriber Profile - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.XDMS_SVC_CONFIG, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName, "EXIT: Subscriber Profile: ", subsProfileInfoDto);
        }
        return subsProfileInfoDto;
    }
    public KnOPSubsProfileInfoDTO retrieveSubscriberInfoByMcpttId(String mcpttId) throws KnDAOException {

        String methodName = "retrieveSubscriberInfoByMcpttId(String)";
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnOPSubsProfileInfoDTO subsProfileInfoDto = null;
        knLogger.debug(methodName, "ENTRY: MCPTT ID: ", mcpttId);

        try {
            StringBuilder strBuffer = getSelectSubsProfileQuery();
            strBuffer.append(MC_PTTID).append("=?");
            query = strBuffer.toString();
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);
            pStmt.setBytes(1, mcpttId.getBytes(StandardCharsets.UTF_8));
            rs = pStmt.executeQuery();

            if (rs.next()) {
                subsProfileInfoDto = new KnOPSubsProfileInfoDTO();
                getSelectSubsProfileResult(subsProfileInfoDto, rs);

            } else {
                knLogger.error(methodName, "Subscriber Profile doesn't exist");
            }

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to select Subscriber Profile - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCRINFO, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName, "EXIT: Subscriber Profile: ", subsProfileInfoDto);
        }
        return subsProfileInfoDto;
    }
    public List<KnOPSubsProfileInfoDTO> selectSubscriberProfileByMCSIds(List<String> mcsIds) throws KnDAOException {
        String methodName = "selectSubscriberProfileByMCSIds(List)";
        List<KnOPSubsProfileInfoDTO> subsProfileInfoList = new ArrayList<>();
        KnOPSubsProfileInfoDTO subsProfileInfoDto = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String query = null;
        knLogger.debug(methodName, "ENTRY: MCSIds - ", mcsIds);
        try {
            StringBuffer keys = com.kodiak.common.dao.KnDbUtil.convertListToStringBuffer(mcsIds);
            StringBuilder selectQryBuilder = getSelectSubsProfileQuery();
            String selectQry = selectQryBuilder.toString();
            StringBuilder strBuffer = selectQryBuilder.append(MC_ID).append(" IN ").append(keys.toString());

            strBuffer = strBuffer.append(" UNION ").append(selectQry).append(MC_PTTID).append(" IN ").append(keys.toString());
            strBuffer = strBuffer.append(" UNION ").append(selectQry).append(MC_VIDEOID).append(" IN ").append(keys.toString());
            strBuffer = strBuffer.append(" UNION ").append(selectQry).append(MC_DATAID).append(" IN ").append(keys.toString());

            query = strBuffer.toString();
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(query);
            rs = pStmt.executeQuery();

            while (rs.next()) {
                subsProfileInfoDto = new KnOPSubsProfileInfoDTO();
                getSelectSubsProfileResult(subsProfileInfoDto, rs);
                subsProfileInfoList.add(subsProfileInfoDto);
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to select Subscriber Profile By MCSIds" + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCRINFO, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.debug(methodName, "EXIT: subsProfileInfoList - ", subsProfileInfoList);
        }
        return subsProfileInfoList;
    }

    public Map<String, KnTPUserAccountDTO> retrieveTPUserAccountForMDNs(List<String> mdns) throws KnDAOException {
        final String methodName = "retrieveTPUserAccountForMDNs(List<String>)";
        knLogger.entry(methodName, KnGDPRTemplate.mdnList(mdns));
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        int index = 1;
        Map<String, KnTPUserAccountDTO> tpMdnMap = new HashMap<>();
        String query = null;
        try {
            query = SELECT_TP_USER_VENDOR_QRY;
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            query = com.kodiak.common.dao.KnDbUtil.formCommaSeperatedQuesMarks(mdns,query,"MDNLIST");
            stmt = conn.prepareStatement(query);
            for(String mdn : mdns){
                stmt.setString(index++,mdn);
            }
            rs = stmt.executeQuery();

            while (rs.next()) {
                KnTPUserAccountDTO tpUserAccountDTO = new KnTPUserAccountDTO();
                tpUserAccountDTO.setMdn(rs.getString(MDN).trim());
                tpUserAccountDTO.setTpUser(rs.getString(THIRD_PARTY_USER));
                tpUserAccountDTO.setTpAccount(rs.getString(THIRD_PARTY_ACCT_ID));
                tpMdnMap.put(rs.getString(MDN).trim(), tpUserAccountDTO);
            }

        } catch (SQLException e) {
            knLogger.error(methodName, "SQL Exception occured: ", e);
            throw KnDbUtil.processException(e, "Failed to retrieve TPUser Accounts for MDN: ",
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.PAMACCOUNT_POOL_USAGE, SELECT_TP_USER_VENDOR_QRY);

        } finally {
            KnDbUtil.closeQueryResources(rs, stmt, conn);
        }

        knLogger.exit(methodName, "EXIT: map size - ", tpMdnMap.size(), " tpMdnMap - ", tpMdnMap);
        return tpMdnMap;
    }
    public KnOPSubsProfileInfoDTO getSubscriberCameraInfo(String mdn) throws KnDAOException {
        final String methodName = "getSubscriberCameraInfo(String)";
        knLogger.info(methodName, "ENTRY: MDN - ", mdn);
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnOPSubsProfileInfoDTO subsProfileInfoDto = null;

        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(QRY_GET_SUBSCR_CAMERA_INFO);
            pStmt.setString(1, mdn);
            rs = pStmt.executeQuery();

            if (rs.next()) {
                subsProfileInfoDto = new KnOPSubsProfileInfoDTO();
                populateCameraInfo(subsProfileInfoDto, rs);
            } else {
                knLogger.error(methodName, "Camera info for Subscriber Profile doesn't exist");
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to get subscriber camera info - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.CAMERAINFO, QRY_GET_SUBSCR_CAMERA_INFO);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.info(methodName, "EXIT: subsProfileInfoDto - ", subsProfileInfoDto);
        return subsProfileInfoDto;
    }
    private KnOPSubsProfileInfoDTO populateCameraInfo(KnOPSubsProfileInfoDTO subsProfileInfoDto, ResultSet rs) throws SQLException {
        KnSubsCameraInfo cameraInfo = new KnSubsCameraInfo();
        cameraInfo.setIpIdentifier(rs.getString("IP_IDENTIFIER"));
        cameraInfo.setCameraSerialId(rs.getString("CAM_SERIAL_ID"));
        subsProfileInfoDto.setCameraInfo(cameraInfo);
        knLogger.debug("populateCameraInfo -","CameraSerialId ",cameraInfo.getCameraSerialId(),
                "CameraIpidentifier ",cameraInfo.getIpIdentifier());
        return subsProfileInfoDto;
    }



    public KnOPSubsAddlInfoProfileDTO selectSubscriberAddlProfile(String mdn) throws KnDAOException {
        String methodName = "selectSubscriberAddlProfile(IPersistenceDTO, KnPersisterTxn)";
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnOPSubsAddlInfoProfileDTO subsProfileInfoDto = null;
        knLogger.debug(methodName, "ENTRY: Select Subscriber AddlInfo Profile ");
        try {
            StringBuilder strBuffer = new StringBuilder();
            strBuffer.append("SELECT ");
            strBuffer.append(MDN).append(", ")
                    .append(TIME_SLOT_TYPE).append(", ")
                    .append(DRX_VALUE).append(", ")
                    .append(DRX_THRESHOLD_COUNT).append(", ")
                    .append(DRX_MO).append(", ")
                    .append(DRX_MT).append(", ")
                    .append(CALL_HISTORY_DURATION).append(", ")
                    .append(DATA_PURGE_DURATION).append(", ")
                    .append(FIXEDTS_START_TIME).append(", ")
                    .append(FIXEDTS_END_TIME).append(", ")
                    .append(TIER_PKG_CODE).append(", ")
                    .append(DATA_PKG_ID).append(", ")
                    .append(ONBOARDINGMAILS_REQ);
            strBuffer.append(" FROM ").append(ADDINFO_TABLENAME).append(" WHERE ");
            strBuffer.append(MDN).append("=?");

            query = strBuffer.toString();
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            knLogger.debug(methodName, "selectSubscriberAddlInfoProfile. Query: " +query);

            pStmt = conn.prepareStatement(query);
            pStmt.setString(1, mdn);

            rs = pStmt.executeQuery();

            if (rs.next()) {
                subsProfileInfoDto = new KnOPSubsAddlInfoProfileDTO();
                subsProfileInfoDto.setMdn(rs.getString(MDN));
                subsProfileInfoDto.setTimeSlotType(rs.getInt(TIME_SLOT_TYPE));
                subsProfileInfoDto.setDrxValue(rs.getInt(DRX_VALUE));
                subsProfileInfoDto.setDrxThreshCount(rs.getInt(DRX_THRESHOLD_COUNT));
                subsProfileInfoDto.setDrxMO(rs.getInt(DRX_MO));
                subsProfileInfoDto.setDrxMT(rs.getInt(DRX_MT));
                subsProfileInfoDto.setCallHistoryDuration(rs.getInt(CALL_HISTORY_DURATION));
                subsProfileInfoDto.setDataPurgeDuration(rs.getInt(DATA_PURGE_DURATION));
                subsProfileInfoDto.setfixedtsStartTime(rs.getLong(FIXEDTS_START_TIME));
                subsProfileInfoDto.setFixedtsEndTime(rs.getLong(FIXEDTS_END_TIME));
                subsProfileInfoDto.setDataPkgId(rs.getInt(DATA_PKG_ID));
                subsProfileInfoDto.setTierPkgCode(rs.getString(TIER_PKG_CODE));
                subsProfileInfoDto.setOnBoardingMailReqd(rs.getInt(ONBOARDINGMAILS_REQ));
            } else {
                knLogger.info(methodName, "Subscriber AddlInfo Profile doesn't exist");
            }
            knLogger.debug(methodName, "returning subscriber AddlInfo Profile Info ", subsProfileInfoDto);

        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to select Subscriber AddlInfo Profile - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "POCSUBSCRADDLINFO", query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.info(methodName, "EXIT : select Subscriber AddlInfo Profile");
        }
        return subsProfileInfoDto;
    }
    public List<String> selectSubAddOnPkgs(String mdn) throws KnDAOException {
        final String methodName="selectSubAddOnPkgs(String mdn)";
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        List<String> addonPkgCodes=new ArrayList<>();
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(QRY_SELECT_ADDONPACKAGES);
            pStmt.setString(1,mdn);
            knLogger.debug(methodName, "QUERY: Executing the query - ", QRY_SELECT_ADDONPACKAGES);
            rs = pStmt.executeQuery();
            while(rs.next())
            {
                addonPkgCodes.add(rs.getString(ADDON_PKGCODE));
            }
        }catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to select addon package - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), "ADDONPKGINFO", QRY_SELECT_ADDONPACKAGES);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.debug(methodName, "selectSubAddOnPkgs(String mdn) ,pkgCodes",addonPkgCodes);
        return addonPkgCodes;
    }
    public String selectUserProfileName(String mdn) throws KnDAOException {
        final String methodName = "selectUserProfileName(String mdn)";
        knLogger.debug(methodName, "ENTRY:mdn", KnGDPRTemplate.mdn(mdn));
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String userProfileName = null;
        try {
            conn =KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(QRY_SELECT_USER_PROFILE_NAME);
            pStmt.setString(1, mdn);
            rs = pStmt.executeQuery();
            if (rs.next()) {
                userProfileName =rs.getString(USER_PROFILE_NAME) ;
            } else {
                knLogger.info(methodName, "Subscriber AddlInfo Profile doesn't exist");
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception - ", e);
            throw KnDbUtil.processException(e, "Failed to get User Profile Name - " + e.getMessage(),
                    KnXDMConfigLoader.getPoCPTTServerId(), KnDAOSourceTypes.POCSUBSCRADDLINFO, QRY_SELECT_USER_PROFILE_NAME);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        return userProfileName;
    }




    /**
     * Retrieves the subscriber feature sets for the given corporate ID.
     * Executes a database query to fetch feature set details and maps the results.
     * Throws exceptions for invalid corporate profiles or database errors.
     * Ensures proper resource management and logs the process.
     */
    public KnCorpSubscrFeatureSetRespDto getSubscriberFeatureSets(String corpId) throws KnCorpDelegationException {
        String methodName = "getSubscriberFeatureSets(corpId,boolean, persisterTxn)";
        knLogger.debug(methodName, "ENTRY : corpId =", corpId);
        PreparedStatement pstmt = null;
        Connection connSec = null;
        ResultSet rs = null;
        KnCorpSubscrFeatureSetRespDto subscrFeatureSetRespDTO = new KnCorpSubscrFeatureSetRespDto();
        List<com.kodiak.common.commdto.common.KnSubscriberFeatureBitInfo> subscriberFeatureBitInfos = new ArrayList<>();
        String query = SELECT_SUBSCRIBER_FEATURE_SET;
        try {
            connSec = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pstmt = connSec.prepareStatement(query);
            pstmt.setInt(1, Integer.parseInt(corpId));
            rs = pstmt.executeQuery();
            knLogger.debug(methodName, "Query executed successfully", query);
            while (rs.next()) {
                KnSubscriberFeatureBitInfo knCorpSubscrInfoDTO = new KnSubscriberFeatureBitInfo();
                knCorpSubscrInfoDTO.setMdn(rs.getString(1).trim());
                String clientFS = rs.getString(4) != null ? rs.getString(4) : KnGeneralUtil.convertLongToHexString(rs.getLong(2));
                knCorpSubscrInfoDTO.setClientFS2(clientFS);
                String corpAdminFS = rs.getString(5) != null ? rs.getString(5) : KnGeneralUtil.convertLongToHexString(rs.getLong(3));
                knCorpSubscrInfoDTO.setCorpAdminFS2(corpAdminFS);
                subscriberFeatureBitInfos.add(knCorpSubscrInfoDTO);
            }
            if (!rs.next() && subscriberFeatureBitInfos.isEmpty()) {
                knLogger.debug(methodName, "No records found for corpId - ", corpId);
                throw new KnCorpDelegationException(ERROR_CODE_PROFILE_DOES_NOT_EXIST, "Invalid Corporate profile ->" + corpId);
            }
            subscrFeatureSetRespDTO.setSubsFeatureInfoList(subscriberFeatureBitInfos);
        } catch (KnCorpDelegationException e) {
            knLogger.error(methodName, "KnCorpDelegationException occurred - ", e);
            throw new KnCorpDelegationException(e.getErrorCode(), "Invalid Corporate profile");
        } catch (SQLException e) {
            knLogger.error(methodName, "SQL Exception occurred - ", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception occurred while executing SQL");
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred - ", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception occurred while fetching subscriber feature sets");
        } finally {
            KnDbUtil.closeQueryResources(rs, pstmt, connSec);
        }
        knLogger.debug(methodName, "EXIT ", subscrFeatureSetRespDTO);
        return subscrFeatureSetRespDTO;
    }

    public Collection<KnCorpSubscriberDTO> getSubscriberProfileInfo(Collection<String> mdnList, int corpId) throws KnCorpDelegationException {
        String methodName = "getSubscriberProfileInfo(Collection<String>, int)";
        knLogger.debug(methodName, "ENTRY :- ");
        Connection conn = null;
        ResultSet rs = null;
        PreparedStatement pStmt = null;
        int index = 1;
        Collection<KnCorpSubscriberDTO> subscribersList = new ArrayList<KnCorpSubscriberDTO>();
        String query = SELECT_SUBSCRIBER_PROFILE_LIST;
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            query = KnDbUtil.formCommaSeperatedQuesMarks(mdnList,query,"MDNLIST");
            pStmt = conn.prepareStatement(query);

            for(String mdn : mdnList){
                pStmt.setString(index++, mdn);
            }
            rs = pStmt.executeQuery();
            while (rs.next()) {
                KnCorpSubscriberDTO subscriberDTO = new KnCorpSubscriberDTO();
                subscriberDTO.setMdn(rs.getString(1).trim());
                int memCorpId = rs.getInt(2);
                if (memCorpId == corpId) {
                    int serviceAuthStatus = rs.getInt(3);
                    int clientType = rs.getInt(4);
                    subscriberDTO.setServiceAuthStatus(serviceAuthStatus);
                    subscriberDTO.setClientType(clientType);
                    subscriberDTO.setDispatchType(rs.getInt(9));
                    subscriberDTO.setLicenseType(rs.getInt(10));
                    subscriberDTO.setClientPVmajorVer(rs.getInt(11));
                    String activeFs2 = rs.getString(12) != null ? rs.getString(12) : KnGeneralUtil.convertLongToHexString(rs.getLong(8));
                    subscriberDTO.setSubsActiveFS2(activeFs2);
                    subscribersList.add(subscriberDTO);
                    //Add columns below if needed in future
                }
            }
        } catch (SQLException e) {
            knLogger.error(methodName, "SQL Exception occurred - ", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception occurred while executing SQL");
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred - ", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception occurred while fetching subscriber feature sets");
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.debug(methodName, "EXIT ",subscribersList);
        return subscribersList;
    }

    public Map<String, String> retrieveSubscriberInfoByAliasMdn(Collection<String> aliasMdn) throws KnDAOException, KnCorpDelegationException {
        String methodName = "retrieveSubscriberInfoByAliasMdn(Collection<String>)";
        knLogger.debug(methodName, "ENTRY: ", KnGDPRTemplate.mdnList(aliasMdn));
        String query = null;
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        Map<String, String> subsMap = new HashMap<>();
        int index = 1;
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            query = QRY_GET_SUBS_ALIASID_INFO_LIST;
            query = KnDbUtil.formCommaSeperatedQuesMarks(aliasMdn, query, "MDNLIST");
            pStmt = conn.prepareStatement(query);
            knLogger.debug(methodName, "query", query);
            for (String mdn : aliasMdn) {
                pStmt.setString(index++, mdn);
            }
            rs = pStmt.executeQuery();
            knLogger.debug(methodName, "Query executed successfully.");
            while (rs.next()) {
                subsMap.put(rs.getString(3).trim(), rs.getString(1).trim());
            }
        } catch (SQLException e) {
            knLogger.error(methodName, "SQL Exception occurred - ", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception occurred while executing SQL");
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occurred - ", e);
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Exception occurred while fetching subscriber feature sets");
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }
        knLogger.debug(methodName, "EXIT AliasMdnList", subsMap.size());
        return subsMap;
    }
    /**
     * <b>
     * <h5>Retrieves a list of emergency destination attributes for a given subscriber MDN.</h5>
     * </b>
     * <p>
     * This method queries the database for emergency destination type and priority information
     * associated with the specified MDN. The results are mapped to a list of
     * {@link KnSubsDestEmergencyAttributesDTO} objects.
     * </p>
     *
     * @param mdn The mobile directory number (MDN) for which to retrieve emergency attributes.
     * @return A list of {@link KnSubsDestEmergencyAttributesDTO} containing emergency destination type and priority.
     * @throws KnDAOException If a DAO-related error occurs during the operation.
     * @throws SQLException   If a database access error occurs.
     */
    public List<KnSubsDestEmergencyAttributesDTO> getSubsDestEmergencyAttributes(String mdn) throws KnDAOException, SQLException, KnCorpDelegationException {
        String methodName = "getSubsDestEmergencyAttributes(String)";
        String mdn1 = KnGDPRTemplate.mdn(mdn);
        knLogger.debug(methodName, ", ENTRY : mdn - ", mdn1);
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        List<KnSubsDestEmergencyAttributesDTO> emergencyAttributesList = new ArrayList<>();
        try {
            // Get connection from XDM DB
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            // Prepare and execute the SQL query
            pStmt = conn.prepareStatement(KnSqlQuery.SUBS_INFO_QUERY.SUBSCRIBER_INFO.getQuery());
            // Set the MDN parameter in the query
            pStmt.setString(1, mdn);
            // Execute the query and obtain the result set
            rs = pStmt.executeQuery();
            while (rs != null && rs.next()) {
                KnSubsDestEmergencyAttributesDTO emergencyAttributes = new KnSubsDestEmergencyAttributesDTO();
                emergencyAttributes.setMdn(rs.getString(KnSqlQuery.SUBS_INFO_QUERY.SUBS_INFO_QUERY_COLUMNS.MDN.getParam()));
                emergencyAttributes.setEmergDest(rs.getString(KnSqlQuery.SUBS_INFO_QUERY.SUBS_INFO_QUERY_COLUMNS.EMERG_DEST.getParam()));
                emergencyAttributes.setEmergDesType(rs.getString(KnSqlQuery.SUBS_INFO_QUERY.SUBS_INFO_QUERY_COLUMNS.EMERG_DES_TTYPE.getParam()));
                emergencyAttributes.setEmergDestPriority(rs.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_INFO_QUERY_COLUMNS.EMERG_DEST_PRIORITY.getParam()));

                emergencyAttributesList.add(emergencyAttributes);
            }
            if (emergencyAttributesList.isEmpty()) {
                knLogger.warn(methodName, ",No emergency attributes found for MDN:", mdn);
            }
            return emergencyAttributesList;
        } catch (SQLException e) {
            knLogger.error( methodName,",SQL Exception occurred -", e);
            throw e;
        } catch (KnConnectionException e){
            knLogger.error( methodName,"Connection Exception occurred -", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName,",Unexpected Exception occurred -", e);
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.debug( methodName,"EXIT : getSubsDestEmergencyAttributes - ");
        }
    }

    /**
     * <b>
     * <h5> Retrieves the emergency attributes for a subscriber based on the provided MDN and corporate ID.</h5>
     * </b>
     * <p>
     * This method queries the database for emergency call configuration and permissions associated
     * with the specified mobile directory number (MDN) and corporate ID. If found, it populates and
     * returns a {@link KnSubsEmergencyAttributesDTO} object with the relevant details. If no record is found,
     * a {@link KnCorpDelegationException} is thrown.
     * </p>
     *
     * @param mdn    The mobile directory number (MDN) of the subscriber.
     * @param corpId The corporate ID associated with the subscriber.
     * @return {@link KnSubsEmergencyAttributesDTO} containing the emergency configuration for the subscriber.
     * @throws SQLException              If a database access error occurs.
     * @throws KnCorpDelegationException If no emergency attributes are found for the given MDN and corporate ID.
     */
    public KnSubsEmergencyAttributesDTO getSubsEmergencyAttributes(String mdn, int corpId) throws SQLException, KnConnectionException, KnCorpDelegationException {
        String methodName = "getSubsEmergencyAttributes(mdn, corpId)";
        String mdn1 = KnGDPRTemplate.mdn(mdn);
        knLogger.debug(methodName, ", ENTRY : mdn - ", mdn1, " corpId - {} ", corpId);
        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        KnSubsEmergencyAttributesDTO emergencyAttributes = null;
        try {
            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
            pStmt = conn.prepareStatement(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO.getQuery());
            pStmt.setString(1, mdn);
            pStmt.setInt(2, corpId);
            rs = pStmt.executeQuery();
            if (rs != null && rs.next()) {
                emergencyAttributes = new KnSubsEmergencyAttributesDTO();
                emergencyAttributes.setEmergCallType(rs.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_CALL_TYPE.getParam()));
                emergencyAttributes.setEmergCnclPermission(rs.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_CANCEL_PERMISSION.getParam()));
                emergencyAttributes.setEmergLmrBehaviour(rs.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_LMR_BEHAVIOUR.getParam()));
                emergencyAttributes.setEmergInitPermission(rs.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_INITIATE_PERMISSION.getParam()));
                emergencyAttributes.setEmergDestTypeIntf(rs.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_DEST_TYPE.getParam()));
                emergencyAttributes.setEmergOriginBitSet(rs.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_ORIGIN_INDICATOR_BITSET.getParam()));
                emergencyAttributes.setEmergRecvIndicatorBitSet(rs.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_RECV_INDICATOR_BITSET.getParam()));
                emergencyAttributes.setEmergConfigTimer(rs.getString(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_CONF_TIME.getParam()));
            } else {
                knLogger.warn(methodName, " No emergency attributes found for MDN:", mdn, " and CorpId: ", corpId);
            }
            return emergencyAttributes;
        } catch (SQLException | DataAccessException e) {
            knLogger.error(methodName, ", SQL Exception occurred - ", e);
            throw e;
        } catch (KnConnectionException e) {
            knLogger.error(methodName, ", Connection Exception occurred -", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, ", Unexpected Exception occurred - ", e);
            throw e;
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.debug(methodName, ", EXIT ");
        }
    }
}


