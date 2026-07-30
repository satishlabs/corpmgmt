/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.response.IXDMResponseDTO;
import com.kodiak.common.commdto.response.KnXDMCorpClientActResponseDTO;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnPersisterTxn;
import com.kodiak.common.dto.KnXDMSServiceConfigDTO;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.*;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil.isObjectNull;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

@Component
public class KnCorpActivationUtil {

    @Autowired
    KnTTROCorpInfoDAO knTTROCorpInfoDAO;

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpContactInfoUtil.class);
    /**
     * Method to retrieve Subscriber info. This is read only method.
     */
    public static final String DEVICE_SHARING_FEATURE_FLAG = "DEVICE_SHARING_FEATURE_FLAG";
    public static final String INVALID_POC_SUBSCRIBERS = "Validator.KNEC-CP16027";
    public static final String INVALID_CORPORATE_PROFILE = "CORPLIB.BOEntity.KNEC-CP16001";
    public static final String MAX_CONTACT_PER_REQUEST_EXCEEDED = "Validator.KNEC-CP16058";
    public static final String SUBSCRIBER_IS_USER_LICENSE_TYPE = "CORPLIB.BOEntity.KNEC-CP16163";
    public static final String INVALID_CLIENT_TYPE = "Validator.KNEC-CP16063";




    public KnMdnDetailsPersistDTO getPoCSubscriberInfo(KnCorpMdnListPersistDTO contactListDTO,
                                                       String pttServerId, boolean readOnly, KnPersisterTxn persisterTxn)
            throws Exception {
        final String methodName = "getPoCSubscriberInfo(KnCorpMdnListPersistDTO, String,boolean,KnPersisterTxn)";
        knLogger.debug(methodName, "ENTRY - readOnly :", readOnly);
        KnMdnDetailsPersistDTO persistDTO = new KnMdnDetailsPersistDTO();
        try {
            Collection<String> addedMdnList = contactListDTO.getAddedMdnList();
            List<String> nniSubscrList = new ArrayList<String>();
            Collection<String> validPoCSubs = new ArrayList<String>();
            List<String> groupMdnLst = new ArrayList<String>();
            List<String> tpMdnLst = new ArrayList<String>();
            Collection<KnCorpSubscriberDTO> addedExtlContactList = new ArrayList<KnCorpSubscriberDTO>();
            Collection<String> removedMdnList = contactListDTO.getRemovedMdnList();
            if (removedMdnList != null && !removedMdnList.isEmpty()) {
                //List<String> grpMdns = corpXdmDao.getGroupMdnInList(removedMdnList, contactListDTO.getCorpId(),readOnly, persisterTxn);
                List<String> grpMdns = new ArrayList<String>(); //TODO
                if (grpMdns != null && grpMdns.size() > 0) {
                    persistDTO.setGrpMdnPresent(Boolean.TRUE);
                    groupMdnLst.addAll(grpMdns);
                }
            }
            if (!isObjectNull(addedMdnList) && !addedMdnList.isEmpty()) {
                /*Collection<KnCorpSubscriberDTO> addedContactList =
                        corpXdmDao.getPoCSubscribersInfo(contactListDTO, persisterTxn);*/
                Collection<KnCorpSubscriberDTO> addedContactList = new ArrayList<KnCorpSubscriberDTO>(); //TODO
                knLogger.debug(methodName, "addedContactList - ", addedContactList);
                persistDTO.setAddedMdnDTO(addedContactList);
                for (KnCorpSubscriberDTO subscriber : addedContactList) {
                    knLogger.debug(methodName, "subscriber - ",subscriber);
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
                        if (subscriber.getClientType() == SUBSCR_CLIENT_TYPE.GROUPMDN.value()
                                || subscriber.getClientType() == SUBSCR_CLIENT_TYPE.SGMDNPATCH.value()) {
                            persistDTO.setGrpMdnPresent(Boolean.TRUE);
                            groupMdnLst.add(mdn);
                            persistDTO.setOnlyAddedGroupMember(true);
                        }

                        if (clientType == SUBSCR_CLIENT_TYPE.THIRDPARTYPOCCLIENT.value()
                                || clientType == SUBSCR_CLIENT_TYPE.THIRDPARTYDISPATCHERCLIENT.value()
                                || clientType == SUBSCR_CLIENT_TYPE.MOBILEAPI.value()) {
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

        } catch (Exception e) {
            knLogger.error(methodName, "KnDAOException occured while retrieving subscribers Info - ", e);
            //throw new Exception(e.getErrorCode(), e.getErrorMessage(), e);
            //TODO
        }
        return persistDTO;
    }

    public static enum SUBSCR_CLIENT_TYPE {
        HANDSET(1),
        DESKTOP(2),
        DISPATCH_CLIENT(3),
        POC_DONOR_RADIO(4),
        POC_WIFIONLY(5),
        THIRDPARTYPOCCLIENT(6),
        ALIASMDN(7),
        GROUPMDN(8),
        CROSSCARRIER(10),
        PDVCONNECT(11),
        THIRDPARTYDISPATCHERCLIENT(12),
        MOBILEAPI(13),
        //LMR client type changes
        PTTRADIOHANDSETCLIENT(14),
        PTTRADIOCROSSCARRIERCLIENT(15),
        PTTRADIOWIFIONLYCLIENT(16),
        SGMDNPATCH(17),
        DGMDN(18);

        int subsClientType;

        SUBSCR_CLIENT_TYPE(int type) {
            subsClientType = type;
        }

        public int value() {
            return subsClientType;
        }

        private static final Map<Integer, SUBSCR_CLIENT_TYPE> map = new HashMap<Integer, SUBSCR_CLIENT_TYPE>();

        static {
            for (SUBSCR_CLIENT_TYPE element : SUBSCR_CLIENT_TYPE.values()) {
                map.put(element.value(), element);
            }
        }

        public static SUBSCR_CLIENT_TYPE getValueOf(int value) {
            SUBSCR_CLIENT_TYPE client_TYPE =  map.get(value);
            return client_TYPE;
        }

    }

    public static KnXDMCorpClientActResponseDTO populateSuccess(KnXDMCorpClientActResponseDTO respDTO) {

        respDTO.setResponseStatus(KnConstants.SUCCESS);
        respDTO.setResponseMessage("Success");
        respDTO.setResponseCode("00000");
        return respDTO;
    }

    public static IXDMResponseDTO getFailureResponse(IXDMResponseDTO respDTO, Exception e) {
        String methodName = "getFailureResponse(IXDMResponseDTO, Exception)";
        respDTO.setResponseStatus(1);
        if (e instanceof KnException) {
            respDTO.setResponseCode(((KnException) e).getErrorCode());
            respDTO.setResponseMessage(((KnException) e).getErrorMessage());
            respDTO.setResponseStatus(KnConstants.RESPONSE_STATUS.FAILURE.value());
        } else {
            respDTO.setResponseCode(ERROR_CODE_INTERNAL_SERVER_ERROR);
            respDTO.setResponseMessage(e.getMessage());
            respDTO.setResponseStatus(KnConstants.RESPONSE_STATUS.FAILURE.value());
        }
        knLogger.debug(methodName, "Response DTO  - ", respDTO);
        return respDTO;
    }

    public KnCorpProfileDTO getProfileDetails(int corpId, Connection secondaryConnection) throws KnCorpDelegationException, KnConnectionException, SQLException {
        knTTROCorpInfoDAO.setConnections(null, secondaryConnection);
        return knTTROCorpInfoDAO.getProfileDetails(corpId);
    }


    public KnXDMSServiceConfigDTO retrieveXDMSServiceConfig(Connection primaryConnection) throws KnCorpDelegationException, KnConnectionException, SQLException {
        knTTROCorpInfoDAO.setConnections(primaryConnection, null);
        return knTTROCorpInfoDAO.retrieveXDMSServiceConfig();
    }

    public String retriveDeviceSharingFlag(int clusterId,Connection primaryConnection) throws KnCorpDelegationException, KnConnectionException, SQLException {
        knTTROCorpInfoDAO.setConnections(primaryConnection, null);
        return knTTROCorpInfoDAO.retriveDeviceSharingFlag(clusterId);
    }

    public Map<String, KnIPCorpActivationDTO> getActivationCodeForCorpoateSubscriber(List<String> filteredMdns, Connection primaryConnection) throws KnCorpDelegationException, KnConnectionException, SQLException {
        knTTROCorpInfoDAO.setConnections(primaryConnection, null);
        return knTTROCorpInfoDAO.getActivationCodeForCorpoateSubscriber(filteredMdns, primaryConnection);
    }



}
