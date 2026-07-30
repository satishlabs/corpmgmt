/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.dto.intf.IPersistenceDTO;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnDAOSourceTypes;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMdnListPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnMdnDetailsPersistDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.kodiak.common.dao.KnDbUtil.replaceValInQry;
import static com.kodiak.common.resources.KnConstants.BULK_UPDATE_SIZE;
import static com.kodiak.common.resources.KnGeneralUtil.formCommaSeperatedIdList;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil.formCommaSeperatedQuesMarks;
import static com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil.replaceContactWithValue;

@Component
public class KnXDMSubscriberInfoDAO {

    private static final KnLogger knLogger = KnLogger.getLogger(KnXDMSubscriberInfoDAO.class);

    private final static String GET_GROUP_MDN_QUERY =
            "SELECT MDN, CLIENT_TYPE FROM DG.POCSUBSCRINFO WHERE MDN IN (MDNLIST) AND CORPID=? AND CLIENT_TYPE IN (8,17)";

    public static final String GET_CORP_POC_SUBSCRIBER_QUERY =
            "Select PAI.BILLINGMDN, PAI.PAMACCID, PAI.PAMACCNAME, PAI.MAXSUBSCRIBER, PAI.PAMACCSTATE," +
                    " PAI.LASTUPDATETIME, PSPI.PUBLICSUBSCRIPTIONTYPE, PSPI.CORPSUBSCRIPTIONTYPE," +
                    " PSPI.CLIENT_TYPE,PSPI.SUBSCRIBERFS,PSPI.SUBSCRIBERFS2 from DG.PAMACCOUNTINFO PAI, DG.PAMSUBSCRPROFILEINFO" +
                    " PSPI where PAI.PAMACCID=PSPI.PAMACCID AND PSPI.CORPID=? AND PAI.BILLINGMDN IN (MDNLIST)"; // Added PAI.BILLINGMDN IN (MDNLIST) based on logic

    public static final String GET_EXTERNAL_CONTACT_QUERY =
            "SELECT CONTACTMDN, CONTACTCORPID, CONTACTNAME, CONTACT_TYPE FROM DG.EXTCORPCONTACT WHERE" +
                    " CONTACTMDN IN (MDNLIST) AND CORPID = ?";

    public static final String GET_POC_SUBSCRIBER = "SELECT CORPID, MDN, SUBSCRNAME, PUBLICSUBSCRIPTIONTYPE, CORPSUBSCRIPTIONTYPE, CLIENT_TYPE, " +
            "POCHOME, PRESENCEHOME, ACTIVEFS1, ACTIVEFS2, CLIENTPV_MAJORVERSION, USERAGENT, SERVICE_STATUS_AUTHUSER, " +
            "SUBSCRIBERFS1, SUBSCRIBERFS2, ALIAS_MDN, USER_ID, MCPTT_COMPLIANCE, USERPROFILEINDEX FROM DG.POCSUBSCRINFO " +
            "WHERE MDN IN (MDNLIST)";

    // Existing constants used by the method
    private static final String MDNLIST = "MDNLIST";

    public String pttServerId;
    private java.sql.Connection primaryConnection;
    private java.sql.Connection secondaryConnection;

    public KnXDMSubscriberInfoDAO(String pttServerId) {
        this.pttServerId = pttServerId;
    }

    public KnXDMSubscriberInfoDAO() {
    }

    // Adding setter for the dynamic pttServerId (xdmsHome)
    public void setPttServerId(String pttServerId) {
        this.pttServerId = pttServerId;
    }

    public void setConnections(Connection primaryConnection, Connection secondaryConnection) {
        this.primaryConnection = primaryConnection;
        this.secondaryConnection = secondaryConnection;
    }

    public List<String> getGroupMdnInList(Collection<String> mdnList, int corpId, boolean readOnly) throws KnDAOException {
        final String methodName = "getGroupMdnInList(Collection<String>, int, boolean)";
        knLogger.entry(methodName, "ENTRY : mdnList size ", mdnList.size());
        var returnList = new ArrayList<String>();
        var mdnListArray = new ArrayList<>(mdnList);
        var subsLists = KnGeneralUtil.splitList(mdnListArray, BULK_UPDATE_SIZE);
        for (var subsList : subsLists) {
            var groupMdnList = getGroupMdnInSubList(subsList, corpId, readOnly);
            if (groupMdnList != null && !groupMdnList.isEmpty())
                returnList.addAll(groupMdnList);
        }
        knLogger.exit(methodName, "EXIT : returnList size ", returnList.size());
        return returnList;
    }

    private List<String> getGroupMdnInSubList(Collection<String> mdnList, int corpId, boolean readOnly) throws KnDAOException {
        final String methodName = "getGroupMdnInSubList(Collection<String>, int, boolean)";
        knLogger.debug(methodName, "ENTRY : mdnList ---> ", mdnList == null ? mdnList : KnGDPRTemplate.mdnList(mdnList), "corpId --- >", corpId, " readOnly :", readOnly);

        PreparedStatement pStmt = null;
        Connection conn;
        String query;
        int index = 1;
        List<String> groupMdnList = new ArrayList<>();
        ResultSet rs = null;

        conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);
        query = GET_GROUP_MDN_QUERY;
        String placeholder = formCommaSeperatedQuesMarks(mdnList);
        query = replaceContactWithValue(query, "MDNLIST", placeholder);
        knLogger.debug(methodName, "query", query);
        try {
            pStmt = conn.prepareStatement(query);
            // Bind MDN values (variable number of '?' marks from MDNLIST)
            for (String mdn : mdnList) {
                pStmt.setString(index++, mdn);
            }

            //  Bind CORPID value ('?' after IN clause)
            pStmt.setInt(index, corpId);

            rs = pStmt.executeQuery();

            while (rs.next()) {
                //  MDN is the first column (index 1) in the SELECT list: SELECT MDN, CLIENT_TYPE
                String mdn = rs.getString(1).trim();
                knLogger.debug(methodName, "mdn-", KnGDPRTemplate.mdn(mdn));
                groupMdnList.add(mdn);
            }
        } catch (SQLException e) {
            throw KnDbUtil.processException(e, "Failed while getting group mdns from the DB" + e,
                    pttServerId, KnDAOSourceTypes.XDM_CORP_SUBSCRIBER_INFO, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
        }

        knLogger.debug(methodName, "EXIT", KnGDPRTemplate.mdnList(groupMdnList));
        return groupMdnList;
    }

    public Collection<KnCorpSubscriberDTO> getPoCSubscribersInfo(KnCorpMdnListPersistDTO contactListDTO) throws KnDAOException {
        final String methodName = "getPoCSubscribersInfo(KnCorpMdnListPersistDTO,KnPersisterTxn) ";
        knLogger.debug(methodName, "ENTRY: ");
        Collection<KnCorpSubscriberDTO> subsList;
        // KnXDMSubscriberInfoDAO subscriberTable = new KnXDMSubscriberInfoDAO(pttServerId);
        //subsList = subscriberTable.selectPocSubscriberInfo((IPersistenceDTO) contactListDTO);
        subsList = selectPocSubscriberInfo((IPersistenceDTO) contactListDTO);
        knLogger.debug(methodName, "EXIT Point.");
        return subsList;
    }

    public Collection<KnCorpSubscriberDTO> selectPocSubscriberInfo(IPersistenceDTO persistenceDTO)
            throws KnDAOException {
        String methodName = "selectPocSubscriberInfo(IPersistenceDTO, KnPersisterTxn)";
        knLogger.debug(methodName, "ENTRY : Input DTO passed persistenceDTO - ", persistenceDTO);

        Connection conn = null;
        Statement pStmt = null;
        ResultSet rs = null;
        String query = null;
        Collection<KnCorpSubscriberDTO> subscribersList = new java.util.ArrayList<>();
        Map<String, KnCorpSubscriberDTO> extContClientMap = new HashMap<>();

        try {
            query = GET_CORP_POC_SUBSCRIBER_QUERY;

            KnCorpMdnListPersistDTO contactMdnListDTO = new KnCorpMdnListPersistDTO();
            if (persistenceDTO instanceof KnCorpMdnListPersistDTO) {
                contactMdnListDTO = (KnCorpMdnListPersistDTO) persistenceDTO;
            }
            int corpId = contactMdnListDTO.getCorpId();

            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);

            // Prepare MDN list string for direct injection into IN clause (VULNERABLE: Statement is used)
            String mdnList = formCommaSeperatedIdList(contactMdnListDTO.getAddedMdnList());
            List<String> extMdnList = new ArrayList<>(contactMdnListDTO.getAddedMdnList());

            query = replaceContactWithValue(query, MDNLIST, mdnList);

            knLogger.debug(methodName, "Executing query-", query);
            pStmt = conn.createStatement();
            rs = pStmt.executeQuery(query);
            knLogger.debug(methodName, "Query executed successfully");

            while (rs.next()) {
                String mdn = rs.getString(2).trim();
                int mdnCorpId = rs.getInt(1);
                KnCorpSubscriberDTO subscriberDTO = new KnCorpSubscriberDTO();
                subscriberDTO.setMdn(mdn);
                subscriberDTO.setCorpId(mdnCorpId);
                subscriberDTO.setClientType(rs.getInt(6));
                subscriberDTO.setClientPVmajorVer(rs.getInt(10));
                subscriberDTO.setUserAgent(rs.getString(11));
                subscriberDTO.setServiceAuthStatus(rs.getInt(16));

                String activeFS = rs.getString(17) != null ? rs.getString(17) : KnGeneralUtil.convertLongToHexString(rs.getLong(9));
                subscriberDTO.setSubsActiveFS2(activeFS);

                String userProfileId = rs.getString(19);

                if (corpId != mdnCorpId && userProfileId == null) {
                    subscriberDTO.setExternalContact(true);
                    extContClientMap.put(mdn, subscriberDTO);
                    continue;
                } else {
                    subscriberDTO.setExternalContact(false);
                    subscriberDTO.setContact_type(com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.INTERNAL_SUBSC_CLIENT_TYPE);
                    extMdnList.remove(mdn);
                }

                subscriberDTO.setNotfnCapabiliy(KnGeneralUtil.getFeatureBitValue(rs.getString(17), 15));

                // multilingual revert changes
                if (rs.getString(3) != null) {
                    try {
                        subscriberDTO.setName(new String(rs.getString(3).getBytes("8859_1"), "UTF-8").trim());
                    } catch (java.io.UnsupportedEncodingException e) {
                        knLogger.error(methodName, " Exception in encoding Subscriber Name for MDN - ", KnGDPRTemplate.mdn(mdn), e);
                    }
                }

                subscriberDTO.setPocHome(rs.getString(7));
                subscriberDTO.setPresenceHome(rs.getString(8));
                subscriberDTO.setSubscriptionType(getMappedSubscriptionType(rs.getInt(4), rs.getInt(5)));
                subscriberDTO.setLicenseType(rs.getInt(13));
                subscriberDTO.setAliasMdn(rs.getString(14));
                subscriberDTO.setUserId(rs.getString(15));

                String subsFS = rs.getString(18) != null ? rs.getString(18) : KnGeneralUtil.convertLongToHexString(rs.getLong(12));
                subscriberDTO.setSubscriberFs2(subsFS);

                subscriberDTO.setUserProfileId(rs.getString(19));
                subscriberDTO.setMcpttCompliance(rs.getInt(20));

                String corpAdminFs1 = KnGeneralUtil.convertLongToHexString(rs.getLong(21));
                subscriberDTO.setCorpAdminFS1(corpAdminFs1);
                subscriberDTO.setCorpAdminFS2(rs.getString(22));
                if (null == subscriberDTO.getCorpAdminFS2()) {
                    subscriberDTO.setCorpAdminFS2(corpAdminFs1);
                }
                subscribersList.add(subscriberDTO);
            }
            knLogger.debug(methodName, "extContClientMap --", extContClientMap);


            List<String> invalidMDNList = new ArrayList<>(extMdnList);
            var mdnListArray = new ArrayList<>(extMdnList);
            var subsLists = KnGeneralUtil.splitList(mdnListArray, BULK_UPDATE_SIZE);

            for (var subsList : subsLists) {
                query = GET_EXTERNAL_CONTACT_QUERY;

                // Prepare query string
                query = replaceContactWithValue(query, MDNLIST, formCommaSeperatedIdList(subsList));
                query = replaceValInQry(query, corpId);

                pStmt = conn.createStatement();
                knLogger.debug(methodName, "Executing query- ", query);
                rs = pStmt.executeQuery(query);
                knLogger.debug(methodName, "Query executed successfully");

                while (rs.next()) {
                    KnCorpSubscriberDTO subscriberDTO = new KnCorpSubscriberDTO();
                    String mdn = rs.getString(1).trim();
                    invalidMDNList.remove(mdn);
                    subscriberDTO.setMdn(mdn);
                    subscriberDTO.setExternalContact(true);
                    subscriberDTO.setCorpId(rs.getInt(2));

                    // multilingual revert changes
                    if (rs.getString(3) != null) {
                        subscriberDTO.setName(new String(rs.getString(3).getBytes("8859_1"), "UTF-8"));
                    }

                    subscriberDTO.setContact_type(rs.getInt(4));
                    knLogger.debug(methodName, "mdn in loop --", KnGDPRTemplate.mdn(mdn));
                    knLogger.debug(methodName, "extContClientMap --", extContClientMap.containsKey(mdn));

                    if (extContClientMap.containsKey(mdn)) {
                        knLogger.debug(methodName, "extContClientMap --", extContClientMap.get(mdn));
                        // Populate with client info found in Query 1
                        subscriberDTO.setClientType(extContClientMap.get(mdn).getClientType());
                        subscriberDTO.setContact_type(KnConstants.XCAP_DIFF_CONTACT_TYPE_EXTERNAL_CONTACT);
                        subscriberDTO.setSubsActiveFS2(extContClientMap.get(mdn).getSubsActiveFS2());
                        subscriberDTO.setUserAgent(extContClientMap.get(mdn).getUserAgent());
                        subscriberDTO.setClientPVmajorVer(extContClientMap.get(mdn).getClientPVmajorVer());
                        subscriberDTO.setServiceAuthStatus(extContClientMap.get(mdn).getServiceAuthStatus());
                        knLogger.debug(methodName, "subscriberDTO", subscriberDTO);
                    }
                    if (subscriberDTO.getCorpId() == 0) {
                        subscriberDTO.setContact_type(KnConstants.XCAP_DIFF_CONTACT_TYPE_EXTERNAL_SUBSCRIBER);
                    }
                    subscribersList.add(subscriberDTO);
                }
            }

            // Adding invalid subscribers present in request in response object.
            for (String mdn : invalidMDNList) {
                KnCorpSubscriberDTO subscriberDTO = new KnCorpSubscriberDTO();
                subscriberDTO.setMdn(mdn);
                subscriberDTO.setExternalContact(true);
                subscriberDTO.setContact_type(KnConstants.XCAP_DIFF_CONTACT_TYPE_EXTERNAL_SUBSCRIBER);
                subscribersList.add(subscriberDTO);
            }

            return subscribersList;

        } catch (KnDAOException e) {
            knLogger.error(methodName, "KnDAOException occured while fetching the PoC subcribers List - ", e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while fetching the PoC subcribers List - ",
                    e);
            throw KnDbUtil.processException(e, "Failed while fetching the PoC subcribers List ." + e,
                    pttServerId, KnDAOSourceTypes.XDM_CORP_SUBSCRIBER_INFO, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.debug(methodName, "EXIT : PoC subscribers list returned with no of members - ", subscribersList.size());
        }
    }

    public static int getMappedSubscriptionType(int publicSubscType, int corpSubscType) {

        String methodName = "getMappedSubscriptionType(publicSubscType, corpSubscType)";
        int subscriptionType = 0;
        knLogger.debug(methodName, "PiublicSubscType - ", publicSubscType, ", CorpSubscType - ", corpSubscType);
        if (publicSubscType == 1 && corpSubscType == 0) {
            subscriptionType = 0;
        } else if (publicSubscType == 0 && corpSubscType == 1) {
            subscriptionType = 1;
        } else if (publicSubscType == 1 && corpSubscType == 1) {
            subscriptionType = 2;
        } else {
            knLogger.debug(methodName, "Unknown type, mapping to default type - 0");
        }
        return subscriptionType;
    }

    public KnMdnDetailsPersistDTO getPoCSubscribersDetails(Collection<String> mdnList, boolean readOnly)
            throws KnDAOException {
        String methodName = "getPoCSubscriberDetails(Collection<String>,boolean, KnPersisterTxn)";
        knLogger.debug(methodName, "ENTRY :MdnList - ", mdnList == null ? mdnList : KnGDPRTemplate.mdnList(mdnList), " readOnly :", readOnly);

        Connection conn = null;
        PreparedStatement pStmt = null;
        ResultSet rs = null;
        String query = GET_POC_SUBSCRIBER;
        int index = 1;
        KnMdnDetailsPersistDTO subscribersMap = new KnMdnDetailsPersistDTO();
        try {
            Map<String, Integer> mdnCliMap = new HashMap<>();
            String placeholders = formCommaSeperatedQuesMarks(mdnList);
            query = query.replace("MDNLIST", placeholders);


            conn = KnDbManager.resolveSecondaryConnection(secondaryConnection);

            knLogger.debug(methodName, "query", query);
            pStmt = conn.prepareStatement(query);
            for (String mdn : mdnList) {
                pStmt.setString(index++, mdn);
            }
            rs = pStmt.executeQuery();
            knLogger.debug(methodName, "Query executed successfully");
            while (rs.next()) {
                // MDN is column 2, CLIENT_TYPE is column 6
                mdnCliMap.put(rs.getString(2).trim(), rs.getInt(6));
            }
            subscribersMap.setMdnClientTypeMap(mdnCliMap);
            knLogger.debug(methodName, "Fetched map  is  :  ", subscribersMap.getMdnClientTypeMap());
            return subscribersMap;

        } catch (KnDAOException e) {
            knLogger.error(methodName, "KnDAOException occured while getting corp subscriber details from the mdn list passed - " + e);
            throw e;
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected Exception occured while getting corp subscriber details ", "from the mdn list passed -", e);
            throw KnDbUtil.processException(e, "Failed while getting corp subscriber details from the mdn list passed" + e,
                    pttServerId, KnDAOSourceTypes.XDM_CORP_SUBSCRIBER_INFO, query);
        } finally {
            KnDbUtil.closeQueryResources(rs, pStmt, conn);
            knLogger.debug(methodName, "EXIT :Fetched map size is  :", subscribersMap);
        }
    }
}

