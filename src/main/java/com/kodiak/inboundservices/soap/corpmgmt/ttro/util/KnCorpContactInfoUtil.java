/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROSubscriberInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnXDMSubscriberInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMdnListPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnMdnDetailsPersistDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.exception.KnException;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.common.resources.KnGeneralUtil;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;


@Component
public class KnCorpContactInfoUtil {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpContactInfoUtil.class);

    @Autowired
    private KnTTROSubscriberInfoDAO ttroSubscriberInfoDAO;

    @Autowired
    private KnXDMSubscriberInfoDAO xdmSubscriberInfoDAO;

    public Map<String, String> getMdnByUsingAliasMdn(List<String> aliasMdnList) throws KnDAOException {
        return ttroSubscriberInfoDAO.getMdnByUsingAliasMdn(aliasMdnList);
    }

    public Map<String, String> getMdnByUsingUserId(List<String> userIdList) throws KnDAOException {
        return ttroSubscriberInfoDAO.getMdnByUsingUserId(userIdList);
    }

    /**
     * Method to retrieve Subscriber info. This is read only method.
     */
    //for retrieving minimal info for the list of PoC Subscribers, Subscriber contacts, External Contacts
    public KnMdnDetailsPersistDTO getPoCSubscriberInfo(KnCorpMdnListPersistDTO contactListDTO,
                                                       String pttServerId, boolean readOnly, Connection connection) throws KnCorpDelegationException {
        final String methodName = "getPoCSubscriberInfo(KnCorpMdnListPersistDTO, String,boolean,KnPersisterTxn)";
        knLogger.debug(methodName, "ENTRY - readOnly :", readOnly);
        try {
            Collection<String> addedMdnList = contactListDTO.getAddedMdnList();
            List<String> nniSubscrList = new java.util.ArrayList<>();
            Collection<String> validPoCSubs = new ArrayList<String>();
            List<String> groupMdnLst = new java.util.ArrayList<>();
            List<String> tpMdnLst = new ArrayList<>();
            Collection<KnCorpSubscriberDTO> addedExtlContactList = new ArrayList<>();
            KnMdnDetailsPersistDTO persistDTO = new KnMdnDetailsPersistDTO();
            Collection<String> removedMdnList = contactListDTO.getRemovedMdnList();
            //  Set the dynamic xdmsHome on the autowired DAO instance
            xdmSubscriberInfoDAO.setPttServerId(pttServerId);
            xdmSubscriberInfoDAO.setConnections(null, connection);

            if (removedMdnList != null && !removedMdnList.isEmpty()) {
                List<String> grpMdns = xdmSubscriberInfoDAO.getGroupMdnInList(removedMdnList, contactListDTO.getCorpId(), readOnly);
                if (grpMdns != null && !grpMdns.isEmpty()) {
                    persistDTO.setGrpMdnPresent(Boolean.TRUE);
                    groupMdnLst.addAll(grpMdns);
                }
            }
            if (!isObjectNull(addedMdnList) && !addedMdnList.isEmpty()) {
                Collection<KnCorpSubscriberDTO> addedContactList =
                        xdmSubscriberInfoDAO.getPoCSubscribersInfo(contactListDTO);
                knLogger.debug(methodName, "addedContactList - ", addedContactList);
                persistDTO.setAddedMdnDTO(addedContactList);
                for (KnCorpSubscriberDTO subscriber : addedContactList) {
                    knLogger.debug(methodName, "subscriber - ", subscriber);
                    knLogger.debug(methodName, "subscriber.getMdn() - ", KnGDPRTemplate.mdn(subscriber.getMdn()));
                    knLogger.debug(methodName, "subscriber.getClienttypoe - ", subscriber.getClientType());
                    String mdn = subscriber.getMdn();
                    if (subscriber.isExternalContact()) {
                        addedExtlContactList.add(subscriber);
                        if (KnConstants.XCAP_DIFF_CONTACT_TYPE_EXTERNAL_SUBSCRIBER != subscriber.getContact_type()) {
                            validPoCSubs.add(mdn);
                        } else {
                            nniSubscrList.add(mdn);
                        }
                    } else {
                        validPoCSubs.add(mdn);
                        int clientType = subscriber.getClientType();
                        if (subscriber.getClientType() == com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.SUBSCR_CLIENT_TYPE.GROUPMDN.value()
                                || subscriber.getClientType() == com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.SUBSCR_CLIENT_TYPE.SGMDNPATCH.value()) {
                            persistDTO.setGrpMdnPresent(Boolean.TRUE);
                            groupMdnLst.add(mdn);
                            persistDTO.setOnlyAddedGroupMember(true);
                        }

                        if (clientType == KnCorpActivationUtil.SUBSCR_CLIENT_TYPE.THIRDPARTYPOCCLIENT.value()
                                || clientType == KnCorpActivationUtil.SUBSCR_CLIENT_TYPE.THIRDPARTYDISPATCHERCLIENT.value()
                                || clientType == KnCorpActivationUtil.SUBSCR_CLIENT_TYPE.MOBILEAPI.value()) {
                            tpMdnLst.add(mdn);
                        }
                    }
                    subscriber.setUa(KnGeneralUtil.getUA(subscriber.getUserAgent(), subscriber.getClientPVmajorVer()));
                }
            }
            contactListDTO.setAddedExternalMdnList(addedExtlContactList);
            persistDTO.setMdnList(validPoCSubs);
            knLogger.debug(methodName, "addedExtlContactList - ", addedExtlContactList);
            persistDTO.setExternalMdnList(addedExtlContactList);
            knLogger.debug(methodName, "nniSubscrList - ", KnGDPRTemplate.mdnList(nniSubscrList));

            persistDTO.setNniSubscrList(nniSubscrList);
            persistDTO.setGroupMdnList(groupMdnLst);
            persistDTO.setTpMdnList(tpMdnLst);
            knLogger.debug(methodName, "EXIT : subscribers Info returned - ", persistDTO);
            return persistDTO;
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
    }

    /**
     * Method to retrieve subscribers details for requested mdnList. This is read only method.
     */
    public KnMdnDetailsPersistDTO getPoCSubscriberDetails(List<String> subscribersList, String pttServerId, boolean readOnly, Connection connection) throws KnCorpDelegationException
    //        throws KnCorpBOException
    {
        final String methodName = "getPoCSubscriberDetails(List<String>, String,boolean, KnPersisterTxn)";
        knLogger.debug(methodName, "ENTRY :");
        // 1. Set the dynamic xdmsHome on the autowired DAO instance
        xdmSubscriberInfoDAO.setPttServerId(pttServerId);
        xdmSubscriberInfoDAO.setConnections(null, connection);
        KnMdnDetailsPersistDTO subscDBDetails = null;
        try {
            subscDBDetails = xdmSubscriberInfoDAO.getPoCSubscribersDetails(subscribersList, readOnly);
        } catch (Exception e) {
            knLogger.error(methodName, "Exception occurred - ",
                    new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e));
            throw new KnCorpDelegationException(ERROR_CODE_INTERNAL_SERVER_ERROR, e.getMessage(), e);
        }
        knLogger.debug(methodName, "EXIT : Subscriber corporate details returned - ", subscDBDetails);
        return subscDBDetails;
    }
}
