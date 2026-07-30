/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpManagementServiceImpl.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Dec 28, 2010      7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.api;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import jakarta.xml.ws.Holder;

import jakarta.xml.ws.handler.MessageContext;
import jakarta.servlet.http.HttpServletRequest;

import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.services.impl.*;

import jakarta.xml.ws.WebServiceContext;
import org.springframework.stereotype.Component;

import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMInfoListDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnCorpOSMInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceInitialiser;
import com.kodiak.microservices.platform.logger.KnLogger;

import java.util.Map;

@Component
@WebService(serviceName = "InboundPoCCorp",
        targetNamespace = "/corp_v1.0",
        portName = "Port")
@SOAPBinding(parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)

public class KnCorpManagementServiceImpl {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpManagementServiceImpl.class);
    @Resource(type = WebServiceContext.class)
    public WebServiceContext context;

    private static KnCorpGenericService genericService;
    private static KnCorpContactMgmtService contactService;
    private static KnCorpSublistMgmtService sublistService;
    private static KnCorpGroupMgmtService groupService;
    private static KnActivationMgmtService activationMgmtService;
    private static KnCorpSubsMgmtService subsMgmtService;
    private static KnCorpOsmService osmService;
    private static KnCorpUserProfileService userProfileService;

    @PostConstruct
    public void initializeService() {
        knLogger.info("******************INITIALIZING MSGFW*************** ");
        KnCorpServiceInitialiser serviceInitialiser = KnCorpServiceInitialiser.getInstance();
        genericService = serviceInitialiser.getCorpGenericService();
        contactService = serviceInitialiser.getCorpContactService();
        sublistService = serviceInitialiser.getCorpSublistService();
        groupService = serviceInitialiser.getCorpGroupService();
        activationMgmtService = serviceInitialiser.getActMgmtService();
        subsMgmtService = serviceInitialiser.getSubsMgmtService();
        osmService = serviceInitialiser.getOsmService();
        userProfileService = serviceInitialiser.getUserProfileService();
    }

    public KnCorpManagementServiceImpl() throws KnException {
    }

    //Generic APIs - Begins//

    @WebMethod(action = "isAlive")
    @WebResult(name = "result")
    public KnStatusInfo isAlive() {

        KnStatusInfo statusInfo = new KnStatusInfo();
        statusInfo.setCode("00000");
        statusInfo.setMessage("Success");
        return statusInfo;
    }

    @WebMethod(action = "authenticate")
    @WebResult(name = "result")
    public KnAuthResponse authenticate(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnAuthenticateRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "authenticate");

        KnAuthResponse resp = (KnAuthResponse) genericService.authenticate(txnInfo, auth, headers, requestBody.getExtCorpId(),
                requestBody.getInContextId(), requestBody.getIdType(), requestBody.getIdList(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return resp;
    }

    @WebMethod(action = "getCorpHierarchy")
    @WebResult(name = "result")
    public KnCorpHierarchyResponse getCorpHierarchy(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetCorpHierarchyRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getCorpHierarchy");
        KnCorpHierarchyResponse resp = (KnCorpHierarchyResponse) genericService.getCorpHierarchy(txnInfo, auth, headers, requestBody.getExtCorpId(), requestBody.getCorpId(),null, KnConstants.INTERFACE_TYPE.CORP_SOAP,
                requestBody.getInContextIdInfo());
        return resp;
    }

    //Generic APIs - Ends//

    //Contact Management APIs - Begins//

    @WebMethod(action = "getMasterList")
    @WebResult(name = "result")
    public KnSubscriberInfoListResponse getMasterList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetMasterListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getMasterList");
        KnSubscriberInfoListResponse masterList = (KnSubscriberInfoListResponse) contactService.getMasterList(txnInfo,
                auth, headers, requestBody.getCorpId(), requestBody.getFilterType(), requestBody.getNextToken(), requestBody.getFetchSize(), requestBody.getSortType(),
                requestBody.getIdList(), requestBody.getInContextId(), requestBody.getIdType(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return masterList;
    }

    @WebMethod(action = "getSubscriberContactList")
    @WebResult(name = "result")
    public KnSubscriberContactInfoListResponse getSubscriberContactList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetContactListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscriberContactList");

        KnSubscriberContactInfoListResponse subsContactList = (KnSubscriberContactInfoListResponse) contactService.getSubscriberContactList(txnInfo,
                auth, headers, requestBody.getCorpId(), requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP, null);
        return subsContactList;
    }

    @WebMethod(action = "modifySubscriberContacts")
    @WebResult(name = "result")
    public KnStatusInfo modifySubscriberContacts(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnModifySubscContactsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifySubscriberContacts");

        KnStatusInfo statusInfo = contactService.modifySubscriberContacts(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSubscriberMdn(), requestBody.getAddedMdnList(), requestBody.getRemovedMdnList(),
                requestBody.getAddedSublistIds(), requestBody.getRemovedSublistIds(), requestBody.getInContextIdInfo(),
                KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    @WebMethod(action = "addExternalContacts")
    @WebResult(name = "result")
    public KnStatusInfo addExternalContacts(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnAddExtContactsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "addExternalContacts");
        KnStatusInfo statusInfo = contactService.addExternalContacts(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getExtSubsList(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    @WebMethod(action = "modifyExternalContact")
    @WebResult(name = "result")
    public KnStatusInfo modifyExternalContact(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnModifyExtContactRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifyExternalContact");

        KnStatusInfo statusInfo = contactService.modifyExternalContacts(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getMdn(), requestBody.getAliasMdn(), requestBody.getUserId(), requestBody.getNewContactName(),
                KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    @WebMethod(action = "removeExternalContacts")
    @WebResult(name = "result")
    public KnStatusInfo removeExternalContacts(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnRemoveExtContactRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "removeExternalContacts");
        KnStatusInfo statusInfo = contactService.removeExternalContacts(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getMdnList(),
                requestBody.getAliasMdnList(), requestBody.getUserIdList(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    @WebMethod(action = "getExternalContactDetails")
    @WebResult(name = "result")
    public KnExtSubsListResponse getExternalContactDetails(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetExtContactDetailsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getExternalContactDetails");

        KnExtSubsListResponse extSubsList = (KnExtSubsListResponse) contactService.getExternalContactDetails(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getMdnList(), requestBody.getAliasMdnList(), requestBody.getUserIdList(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return extSubsList;
    }

    //Contact Management APIs - Ends//

    //Sublist Management APIs - Begins//

    @WebMethod(action = "createSublist")
    @WebResult(name = "result")
    public KnSublistInfoResponse createSublist(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnCreateSublistRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "createSublist");
        KnSublistInfoResponse statusInfo = (KnSublistInfoResponse) sublistService.createSublist(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSublistName(), requestBody.getMdnList(), requestBody.getInContextIdInfo(),
                requestBody.getDistribution(), KnConstants.INTERFACE_TYPE.CORP_SOAP, requestBody.getUserProfileListType(), requestBody.getListDistribution());
        return statusInfo;
    }

    @WebMethod(action = "modifySublist")
    @WebResult(name = "result")
    public KnStatusInfo modifySublist(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnModifySublistRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifySublist");
        KnStatusInfo statusInfo = sublistService.modifySublist(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSublistId(), requestBody.getNewSublistName(), requestBody.getAddedMdnList(),
                requestBody.getRemovedMdnList(), requestBody.getInContextIdInfo(),
                requestBody.getDistribution(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    @WebMethod(action = "deleteSublist")
    @WebResult(name = "result")
    public KnStatusInfo deleteSublist(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnDeleteSublistRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "deleteSublist");
        KnStatusInfo statusInfo = sublistService.deleteSublist(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSublistId(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    @WebMethod(action = "getSublistDetails")
    @WebResult(name = "result")
    public KnSublistDetailsResponse getSublistDetails(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetSublistDetailsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSublistDetails");
        KnSublistDetailsResponse sublistDetails = (KnSublistDetailsResponse) sublistService.getSublistDetails(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSublistId(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return sublistDetails;
    }

    @WebMethod(action = "getAllSublists")
    @WebResult(name = "result")
    public KnSublistListResponse getAllSublists(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetAllSublistsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getAllSublists");
        KnSublistListResponse sublistList = (KnSublistListResponse) sublistService.getAllSublists(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), requestBody.getNextToken(), requestBody.getFetchSize(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return sublistList;
    }

    @WebMethod(action = "getDistributionList")
    @WebResult(name = "result")
    public KnDistributionListResponse getDistributionList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetDistributionListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getDistributionList");
        KnDistributionListResponse distList = (KnDistributionListResponse) sublistService.getDistributionList(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSublistId(), requestBody.getFilterType(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return distList;
    }

    //Sublist Management APIs - Ends//

    //Group Management APIs - Begins//

    @WebMethod(action = "createGroup")
    @WebResult(name = "result")
    public KnGroupInfoResponse createGroup(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnCreateGroupRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "createGroup");

        KnGroupInfoResponse statusInfo = (KnGroupInfoResponse) groupService.createGroup(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getGroupName(), requestBody.getGroupMembers(), requestBody.getSublistIds(), requestBody.getInContextIdInfo(),
                requestBody.getGroupType(), requestBody.getSublistMemberProperties(), requestBody.getContactPairing(),
                requestBody.getOverrideDND(), requestBody.getAvatar(), requestBody.getHangTimeOut(), requestBody.getEmergOverrideDND(),
                requestBody.getEmergHangTimeAddOn(), requestBody.getEmergAutoFloorTimer(), requestBody.getOSMListId(), requestBody.getMcxGrpInd(),
                null, null, null, null, null,null,null, KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }


    @WebMethod(action = "modifyGroupDetails")
    @WebResult(name = "result")
    public KnStatusInfo modifyGroupDetails(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnModifyGroupDetailsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifyGroupDetails");

        KnStatusInfo statusInfo = groupService.modifyGroupDetails(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getGroupId(),
                requestBody.getNewGroupName(), requestBody.getAddedGroupMembers(), requestBody.getRemovedMemberMdns(),
                requestBody.getAddedSublistIds(), requestBody.getRemovedSublistIds(), requestBody.getModifiedMembers(),
                requestBody.getContactPairing(), requestBody.getInContextIdInfo(), requestBody.getOverrideDND(), requestBody.getAvatar(),
                requestBody.getHangTimeOut(), requestBody.getEmergOverrideDND(), requestBody.getEmergHangTimeAddOn(),
                requestBody.getEmergAutoFloorTimer(), requestBody.getOSMListId(), null, null,
                null, null, null, null,null,null, KnConstants.INTERFACE_TYPE.CORP_SOAP, null);
        return statusInfo;
    }

    @WebMethod(action = "deleteGroup")
    @WebResult(name = "result")
    public KnStatusInfo deleteGroup(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnDeleteGroupRequest requestBody) {
        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "deleteGroup");

        KnStatusInfo statusInfo = groupService.deleteGroup(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getGroupId(),
                requestBody.getContactPairing(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    @WebMethod(action = "getGroupDetails")
    @WebResult(name = "result")
    public KnGroupDetailsResponse getGroupDetails(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetGroupDetailsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getGroupDetails");

        KnGroupDetailsResponse groupResp = (KnGroupDetailsResponse) groupService.getGroupDetails(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getGroupId(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        knLogger.debug("soap groupResp ", groupResp);
        return groupResp;
    }

    @WebMethod(action = "getGroupList")
    @WebResult(name = "result")
    public KnGroupListResponse getGroupList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetGroupListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getGroupList");

        KnGroupListResponse groupListResponse = (KnGroupListResponse) groupService.getGroupList(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP, requestBody.getFetchSize(), requestBody.getNextToken());
        return groupListResponse;
    }

    @WebMethod(action = "getSubscriberGroupList")
    @WebResult(name = "result")
    public KnGroupListResponse getSubscriberGroupList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscriberGroupListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscriberGroupList");


        KnGroupListResponse groupListResponse = (KnGroupListResponse) groupService.getSubscriberGroupList(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSubscriberMdn(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP,
                requestBody.getFetchSize(), requestBody.getNextToken());
        return groupListResponse;
    }


    @WebMethod(action = "getSubscSpecificContactList")
    @WebResult(name = "result")
    public KnContactInfoListResponse getSubscSpecificContactList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetContactListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscSpecificContactList");
        KnContactInfoListResponse contactInfoListResponse = (KnContactInfoListResponse) contactService.getSubscSpecificContactList(txnInfo,
                auth, headers, requestBody.getCorpId(), requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP, null);
        return contactInfoListResponse;
    }
    //Subscriber Contact Management APIs - Ends//

    //Subscriber Group Management APIs - Begins//

    @WebMethod(action = "getSubscSpecificGroupDetails")
    @WebResult(name = "result")
    public KnGroupDetailsResponse getSubscSpecificGroupDetails(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetGroupDetailsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscSpecificGroupDetails");
        KnGroupDetailsResponse groupDetailsResponse = (KnGroupDetailsResponse) groupService.getSubscSpecificGroupDetails(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getSubsMdn(), requestBody.getGroupId(), requestBody.getInContextIdInfo(),
                KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return groupDetailsResponse;
    }

    //Non-CAT APIS//

    @WebMethod(action = "getSubsContactList")
    @WebResult(name = "result")
    public KnContactInfoListResponse getSubsContactList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetContactListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubsContactList");
        KnContactInfoListResponse contactInfoListResponse = (KnContactInfoListResponse) contactService.getSubsContactList(txnInfo,
                auth, headers, requestBody.getCorpId(), requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return contactInfoListResponse;
    }

    @WebMethod(action = "getSubsGroupList")
    @WebResult(name = "result")
    public KnGroupListResponse getSubsGroupList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscriberGroupListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubsGroupList");

        KnGroupListResponse groupListResponse = (KnGroupListResponse) groupService.getSubsGroupList(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return groupListResponse;
    }

    @WebMethod(action = "getSubsGroupDetails")
    @WebResult(name = "result")
    public KnGroupDetailsResponse getSubsGroupDetails(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetGroupDetailsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubsGroupDetails");
        KnGroupDetailsResponse groupDetailsResponse = (KnGroupDetailsResponse) groupService.getSubsGroupDetails(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getSubsMdn(), requestBody.getGroupId(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return groupDetailsResponse;
    }

//    //Subscriber Group Management APIs - Ends//

    @WebMethod(action = "generateActivationCode")
    @WebResult(name = "result")
    public KnActCodeResponse generateActivationCode(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGenerateActCodeRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "generateActivationCode");
        KnActCodeResponse actCodeResponse = (KnActCodeResponse) activationMgmtService.generateActCode(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getMdn(), requestBody.getLang(), requestBody.getInContextIdInfo(),
                KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return actCodeResponse;
    }

    @WebMethod(action = "generateActivationCodes")
    @WebResult(name = "result")
    public KnActCodeListResponse generateActivationCodes(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGenerateActivationCodesRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "generateActivationCodes");
        KnActCodeListResponse actCodeResponse = (KnActCodeListResponse) activationMgmtService.generateActivationCodes(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getMdnList(), requestBody.getCountryCode(), requestBody.getLang(),
                requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return actCodeResponse;
    }

    @WebMethod(action = "getMailInfo")
    @WebResult(name = "result")
    public KnMailInfoResponse getMailInfo(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetMailInfoRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getMailInfo");
        KnMailInfoResponse mailInfoResponse = (KnMailInfoResponse) activationMgmtService.getMailInfo(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getMdnList(), requestBody.getCountryCode(), requestBody.getLang(),
                requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return mailInfoResponse;
    }

    @WebMethod(action = "sendActivationMail")
    @WebResult(name = "result")
    public KnStatusInfo sendActivationMail(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSendActMailRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "sendActivationMail");
        KnStatusInfo actCodeResponse = activationMgmtService.sendActivationMail(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getMdn(), requestBody.getFirstName(), requestBody.getLastName(),
                requestBody.getActivationCode(), requestBody.getMailInfo(), requestBody.getInContextIdInfo(),
                requestBody.getParentId(), requestBody.getClientType(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return actCodeResponse;
    }

    @WebMethod(action = "modifySubscFeature")
    @WebResult(name = "result")
    public KnStatusInfo modifySubscFeature(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnModifySubscFeatureRequest requestBody) {
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifySubscFeature");
        KnStatusInfo statusInfo = genericService.modifySubscFeature(transactionInfo.value, authInfo.value, headers, requestBody.getCorpId(),
                requestBody.getSubscriberMdn(), requestBody.getSubsFeatureInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP, null);
        return statusInfo;
    }

    @WebMethod(action = "modifySubscriberScanList")
    @WebResult(name = "result")
    public KnStatusInfo modifySubscriberScanList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true) Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true) Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGroupCampingRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifySubscriberScanList");
        KnStatusInfo statusInfo = groupService.modifySubscriberScanList(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscriberMdn(), requestBody.getAddedScanGroupList(), requestBody.getModifiedScanGroupList(),
                requestBody.getRemovedScanGroupList(), requestBody.getMode(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    @WebMethod(action = "getSubscriberScanList")
    @WebResult(name = "result")
    public KnCampGroupListResponse getSubscriberScanList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true) Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true) Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetGroupCampingRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscriberScanList");
        KnCampGroupListResponse subscriberScanListResponse = (KnCampGroupListResponse) groupService.getSubscriberScanList(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP, null);
        return subscriberScanListResponse;
    }

    @WebMethod(action = "getSubsrReverseContacts")
    @WebResult(name = "result")
    public KnReverseContactResponse getSubsrReverseContacts(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true) Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true) Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscriberGroupListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubsrReverseContacts");
        return (KnReverseContactResponse) contactService.getSubsrReverseContacts(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getSubscriberMdn(),
                requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getSubscriberSublists")
    @WebResult(name = "result")
    public KnSublistListResponse getSubscriberSublists(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true) Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true) Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscriberGroupListRequest requestBody) {
        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscriberSublists");
        return (KnSublistListResponse) sublistService.getSubscriberSublists(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getSubscriberMdn(),
                requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    /**
     * THis method will be used to retrieve the Group Mdns Groups he is part of in the corporate
     *
     * @param transactionInfo
     * @param authInfo
     * @param requestBody
     * @return
     */
    @WebMethod(action = "getPoCLinkedGroupList")
    @WebResult(name = "result")
    public KnPoCLinkedGroupListResponse getPoCLinkedGroupList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true) Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true) Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnLinkedGroupInfoRequest requestBody) {
        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getPoCLinkedGroupList");
        return (KnPoCLinkedGroupListResponse) groupService.getPoCLinkedGroupList(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getETag(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    /**
     * Menthod to remove all the contacts for the subscribers.This includes the private list member removal and
     * the sublist distribution removal.The contact count becomes 0 after this call.
     *
     * @param transactionInfo
     * @param authInfo
     * @param requestBody
     * @return
     */
    @WebMethod(action = "removeSubscribersContacts")
    @WebResult(name = "result")
    public KnStatusInfo removeSubscribersContacts(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "removeSubscribersContacts");
        KnStatusInfo statusInfo = contactService.removeSubscribersContacts(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getSubscriberMdn(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    /**
     * Method to remove the subscriber from all the shared sublist where he is a member.
     *
     * @param transactionInfo
     * @param authInfo
     * @param requestBody
     * @return
     */
    @WebMethod(action = "removeSubscribersAllSublist")
    @WebResult(name = "result")
    public KnStatusInfo removeSubscribersAllSublist(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "removeSubscribersAllSublist");
        KnStatusInfo statusInfo = sublistService.removeSubscribersAllSublist(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getSubscriberMdn(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }

    /**
     * Method to remove him from all the groups private list.
     *
     * @param transactionInfo
     * @param authInfo
     * @param requestBody
     * @return
     */
    @WebMethod(action = "removeSubscribersAllGroups")
    @WebResult(name = "result")
    public KnStatusInfo removeSubscribersAllGroups(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "removeSubscribersAllGroups");

        KnStatusInfo statusInfo = groupService.removeSubscribersAllGroups(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getSubscriberMdn(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return statusInfo;
    }


    @WebMethod(action = "getAllCorpSubscrFeatureSets")
    @WebResult(name = "result")
    public KnGetSubscFSResponse getAllCorpSubscrFeatureSets(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true) Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true) Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetSubscFSRequest requestBody) {
        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getAllCorpSubscrFeatureSets");
        return (KnGetSubscFSResponse) genericService.getAllCorpSubscrFeatureSets(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }


    @WebMethod(action = "updateCorpAdminFS")
    @WebResult(name = "result")
    public KnStatusInfo updateCorpAdminFS(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUpdateCorpAdminFSReq requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "updateCorpAdminFS");
        return genericService.updateCorpAdminFS(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscrInfoList(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getActivationCode")
    @WebResult(name = "result")
    public KnGetActCodeListResponse getActivationCode(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetActivationCodesRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getActivationCode");
        return (KnGetActCodeListResponse) subsMgmtService.getActivationCode(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getMdnList(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getSubscriberDetails")
    @WebResult(name = "result")
    public KnSubsDetailsResponse getSubscriberDetails(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnCorpSubscriberRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscriberDetails");
        return (KnSubsDetailsResponse) subsMgmtService.getSubscriberDetails(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), requestBody.getSubscriberMdn(), requestBody.getAliasMdn(),
                requestBody.getUserId(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "switchConvergedClient")
    @WebResult(name = "result")
    public KnStatusInfo switchConvergedClient(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSwitchConvergedClientRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "switchConvergedClient");
        return subsMgmtService.switchConvergedClient(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSwitchSubsDetails(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "updateCorpSubscriber")
    @WebResult(name = "result")
    public KnStatusInfo updateCorpSubscriber(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUpdateCorpSubscriberRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "updateCorpSubscriber");
        return subsMgmtService.updateCorpSubscriber(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscriberMdn(), requestBody.getSubsProperties(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getCorpSubsUserProfile")
    @WebResult(name = "result")
    public KnCorpSubsUserProfileResponse getCorpSubsUserProfile(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnCorpSubscriberRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getCorpSubsUserProfile");
        return (KnCorpSubsUserProfileResponse) subsMgmtService.getCorpSubsUserProfile(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), requestBody.getSubscriberMdn(), requestBody.getUserId(), requestBody.getAliasMdn(),
                KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "resetCorpSubsUserPassword")
    @WebResult(name = "result")
    public KnStatusInfo resetCorpSubsUserPassword(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetCorpSubsUserProfileRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "resetCorpSubsUserPassword");
        return subsMgmtService.resetCorpSubsUserPassword(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getAppId(), requestBody.getUserId(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "resendCorpSubsVerificationEmail")
    @WebResult(name = "result")
    public KnStatusInfo resendCorpSubsVerificationEmail(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetCorpSubsUserProfileRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "resendCorpSubsVerificationEmail");
        return subsMgmtService.resendCorpSubsVerificationEmail(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getAppId(), requestBody.getUserId(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "forceSync")
    @WebResult(name = "result")
    public KnStatusInfo forceSync(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnMobileInfoRequest mobileInfoRequest) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "forceSync");
        return subsMgmtService.forceSync(txnInfo, auth, headers, mobileInfoRequest.getCorpId(), mobileInfoRequest.getInContextIdInfo(),
                mobileInfoRequest.getMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "setTargetPermissions")
    @WebResult(name = "result")
    public KnStatusInfo setTargetPermissions(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnAuthUserPermissionsRequest authUserPermissionsRequest) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "setTargetPermissions");
        return subsMgmtService.setTargetPermissions(txnInfo, auth, headers, authUserPermissionsRequest.getCorpId(),
                authUserPermissionsRequest.getInContextIdInfo(), authUserPermissionsRequest.getSubscriberMdn(),
                authUserPermissionsRequest.getTargetMdnPermList(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getTargetPermissions")
    @WebResult(name = "result")
    public KnTargetPermissionsResponse getTargetPermissions(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getTargetPermissions");
        return (KnTargetPermissionsResponse) subsMgmtService.getTargetPermissions(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getAuthorizedSubsList")
    @WebResult(name = "result")
    public KnAuthorizedMdnListResponse getAuthorizedMdnList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getAuthorizedSubsList");
        return (KnAuthorizedMdnListResponse) subsMgmtService.getAuthorizedMdnList(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "setSubsEmergencyAttributes")
    @WebResult(name = "result")
    public KnStatusInfo setSubsEmergencyAttributes(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnEmergencyAttributesRequest emergencyAttributesRequest) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "setSubsEmergencyAttributes");
        return subsMgmtService.setEmergencyAttributes(txnInfo, auth, headers, emergencyAttributesRequest.getCorpId(),
                emergencyAttributesRequest.getInContextIdInfo(), emergencyAttributesRequest.getSubscriberMdn(),
                emergencyAttributesRequest.getSubsEmergencyAttributes(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getSubsEmergencyAttributes")
    @WebResult(name = "result")
    public KnEmergencyAttributesResponse getSubsEmergencyAttributes(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubsEmergencyAttributes");
        return (KnEmergencyAttributesResponse) subsMgmtService.getEmergencyAttributes(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    /*@WebMethod(action = "updateSubsAliasEntities")
    @WebResult(name = "result")
    public KnStatusInfo updateSubsAliasEntities(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
                    Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
                    Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUpdateSubsAliasEntitiesRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        return subsMgmtService.updateSubsAliasEntities(txnInfo, auth, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscriberMdn(), requestBody.getSubsAliasEntities(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }*/

    @WebMethod(action = "generateTempPassword")
    @WebResult(name = "result")
    public KnTempPasswordResponse generateTempPassword(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "generateTempPassword");
        return (KnTempPasswordResponse) subsMgmtService.generateTempPassword(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "sendTempPassword")
    @WebResult(name = "result")
    public KnStatusInfo sendTempPassword(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubsTmpPwdRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "sendTempPassword");
        return subsMgmtService.sendTempPassword(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getInContextIdInfo(), requestBody.getSubscriberMdn(), requestBody.getAliasMdn(),
                requestBody.getTmpPwdMode(), requestBody.getTmpPwd(), requestBody.getTmpPwdExpiry(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getUserEmergDest")
    @WebResult(name = "result")
    public KnUserEmergDestReponse getUserEmergDest(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUserEmergDestRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getUserEmergDest");
        return (KnUserEmergDestReponse) subsMgmtService.getUserEmergDest(txnInfo, auth, headers,
                requestBody.getCorpId(), requestBody.getInContextIdInfo(), requestBody.getEmergDestType(), requestBody.getEmergDest(),
                KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "modifySubscriberTGList")
    @WebResult(name = "result")
    public KnStatusInfo modifySubscriberTGList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnAddlTalkGroupRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifySubscriberTGList");
        return groupService.modifySubscriberTGList(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscriberMdn(), requestBody.getAddedAddlTGList(), requestBody.getModifiedAddlTGList(),
                requestBody.getRemovedAddlTGList(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "getSubscriberTGList")
    @WebResult(name = "result")
    public KnAddlTalkGroupResponse getSubscriberTGList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscriberTGList");
        return (KnAddlTalkGroupResponse) groupService.getSubscriberTGList(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "deleteTGList")
    @WebResult(name = "result")
    public KnStatusInfo deleteTGList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnSubscribersRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "deleteTGList");
        return groupService.deleteTGList(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "addBulkGroupsToSubscriber")
    @WebResult(name = "result")
    public KnStatusInfo addBulkGroupsToSubscriber(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnAddBulkGroupsToSubscriberRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "addBulkGroupsToSubscriber");
        return subsMgmtService.addBulkGroupsToSubscriber(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getToMdn(), requestBody.getFromMdn(), requestBody.getGroupIds(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "createSubsATGScanList")
    @WebResult(name = "result")
    public KnStatusInfo createSubsATGScanList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnCreateSubsATGScanListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "createSubsATGScanList");
        return subsMgmtService.createSubsATGScanList(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscriberMdn(), requestBody.getAddlTalkGroups(), requestBody.getMode(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "createOSMList")
    @WebResult(name = "result")
    public KnStatusInfo createOSMList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnCreateCorpOSMInfoSoapReq requestBody) {

        final String methodName = "createOSMList()";
        knLogger.debug(methodName, "Entry corpOsmInfo request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "createOSMList");
        return osmService.createOSMList(transactionInfo.value, authInfo.value, headers,
                requestBody.getInContextIdInfo(), requestBody.getCorpId(),
                requestBody.getOSMListName(), requestBody.getOSMMsgInfo(), requestBody.getDefaultValue());
    }

    @WebMethod(action = "modifyOSMList")
    @WebResult(name = "result")
    public KnStatusInfo modifyOSMList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUpdateCorpOSMInfoSoapReq requestBody) {

        final String methodName = "updateOsmList()";
        knLogger.debug(methodName, "Entry updateOsmList request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifyOSMList");
        return osmService.updateOSMList(transactionInfo.value, authInfo.value, headers, requestBody.getInContextIdInfo(), requestBody.getCorpId()
                , requestBody.getOSMListId(), requestBody.getOSMListName(), requestBody.getDefaultValue(),
                requestBody.getAddedOSMMsgList(), requestBody.getModifiedOSMMsgList(), requestBody.getRemovedOSMMsgList());
    }

    @WebMethod(action = "deleteOSMList")
    @WebResult(name = "result")
    public KnStatusInfo deleteOSMList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnDeleteCorpOSMInfoSoapReq requestBody) {
        final String methodName = "deleteOsmList()";
        knLogger.debug(methodName, "Entry deleteOsmList request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "deleteOSMList");
        return osmService.deleteOSMList(transactionInfo.value, authInfo.value, headers, requestBody.getInContextIdInfo(), requestBody.getCorpId(), requestBody.getOSMListId());
    }

    @WebMethod(action = "getOSMList")
    @WebResult(name = "result")
    public KnCorpOSMInfoListResponse getOSMList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetCorpOSMInfoListSoapReq requestBody) {

        final String methodName = "getOsmList()";
        knLogger.debug(methodName, "Entry getOsmList request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getOSMList");
        return (KnCorpOSMInfoListResponse) osmService.getOSMList(transactionInfo.value, authInfo.value, headers, requestBody.getInContextIdInfo(), requestBody.getCorpId());
    }

    @WebMethod(action = "getOSMGroupList")
    @WebResult(name = "result")
    public KnCorpOSMGroupListResponse getOSMGroupList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetCorpOSMGroupListSoapReq requestBody) {

        final String methodName = "getOSMGroupList()";
        knLogger.debug(methodName, "Entry getOsmList request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getOSMGroupList");
        return (KnCorpOSMGroupListResponse) osmService.getOSMGroupList(transactionInfo.value,
                authInfo.value, headers, requestBody.getInContextIdInfo(), requestBody.getCorpId(), requestBody.getOSMListIds());
    }

    @WebMethod(action = "getOSMDetails")
    @WebResult(name = "result")
    public KnCorpOSMInfoListDetailsResponse getOSMDetails(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetCorpOSMInfoListDetailsSoapReq requestBody) {
        final String methodName = "getOSMListDetails()";
        knLogger.debug(methodName, "Service getOSMListDetails request:", requestBody.getCorpId());
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getOSMDetails");
        return (KnCorpOSMInfoListDetailsResponse) osmService.
                getOSMListDetails(transactionInfo.value, authInfo.value, headers,
                        requestBody.getInContextIdInfo(), requestBody.getCorpId(), requestBody.getOSMListId());
    }

    @WebMethod(action = "mapOSMIdAndGroups")
    @WebResult(name = "result")
    public KnStatusInfo mapOSMIdAndGroups(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnAssignOSMIdSoapReq requestBody) {
        final String methodName = "assigningBulkOSMIdToGroup()";
        knLogger.debug(methodName, "Entry deleteOsmList request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "mapOSMIdAndGroups");
        return osmService.assignOSMIdToGroup(transactionInfo.value, authInfo.value, headers,
                requestBody.getInContextIdInfo(), requestBody.getCorpId(), requestBody.getOSMIdMap());
    }

    @WebMethod(action = "updateCorpSubscriberMCSIds")
    @WebResult(name = "result")
    public KnStatusInfo updateCorpSubscriberMCSIds(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUpdateCorpSubscriberMCSIdsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "updateCorpSubscriberMCSIds");
        return subsMgmtService.updateCorpSubscriberMCSIds(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getInContextIdInfo(),
                requestBody.getSubscriberMdn(), requestBody.getAliasMdn(), requestBody.getUserId(), requestBody.getMcsIds(),
                KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }

    @WebMethod(action = "createUserProfile")
    @WebResult(name = "result")
    public KnStatusInfo createUserProfile(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnCreateCorpUserProfileSoapReq requestBody) {

        final String methodName = "createUserProfile()";
        knLogger.debug(methodName, "Entry corpUserProfile request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "createUserProfile");
        return userProfileService.createUserProfile(transactionInfo.value, authInfo.value, headers,
                requestBody.getInContextIdInfo(), requestBody.getCorpId(),
                requestBody.getUserProfileInfo(), requestBody.getOwnerIdList()
                , requestBody.getSharingEnabled(), requestBody.getUserProfileSharedCorpList());
    }

    @WebMethod(action = "modifyUserProfile")
    @WebResult(name = "result")
    public KnStatusInfo modifyUserProfile(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUpdateCorpUserProfileSoapReq requestBody) {

        final String methodName = "modifyUserProfile()";
        knLogger.debug(methodName, "Entry corpUserProfile request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "modifyUserProfile");
        return userProfileService.updateUserProfile(transactionInfo.value, authInfo.value, headers,
                requestBody.getInContextIdInfo(), requestBody.getCorpId(), requestBody.getUserProfileId(),
                requestBody.getModifyUserProfileInfo(), requestBody.getAddedOwnerIdList(), requestBody.getRemovedOwnerIdList(), requestBody.getSharingEnabled(),
                requestBody.getAddUserProfileSharedCorpList(), requestBody.getRemoveUserProfileSharedCorpList() ,null);
    }

    @WebMethod(action = "deleteUserProfile")
    @WebResult(name = "result")
    public KnStatusInfo deleteUserProfile(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnDeleteCorpUserProfileSoapReq requestBody) {

        final String methodName = "deleteUserProfile()";
        knLogger.debug(methodName, "Entry corpUserProfile request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "deleteUserProfile");
        return userProfileService.deleteUserProfile(transactionInfo.value, authInfo.value, headers,
                requestBody.getInContextIdInfo(), requestBody.getCorpId(),
                requestBody.getUserProfileId());
    }

    @WebMethod(action = "getUserProfile")
    @WebResult(name = "result")
    public KnUserProfileDetailsResponse getUserProfile(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetUserProfileDetailsRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getUserProfile");
        KnUserProfileDetailsResponse userProfileDetails = (KnUserProfileDetailsResponse) userProfileService.getUserProfileDetails(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getUserProfileId(), requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return userProfileDetails;

    }

    @WebMethod(action = "getUserProfileList")
    @WebResult(name = "result")
    public KnUserProfileList getUserProfileList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetUserProfileListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getUserProfileList");
        KnUserProfileList userProfileList = (KnUserProfileList) userProfileService.getUserProfileList(txnInfo, auth, headers, requestBody.getCorpId(),
                requestBody.getInContextIdInfo(), requestBody.getStartIndex(), requestBody.getFetchSize(), KnConstants.INTERFACE_TYPE.CORP_SOAP);

        return userProfileList;
    }

    @WebMethod(action = "getUserProfileListByName")
    @WebResult(name = "result")
    public KnUserProfileList getUserProfileListByName(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetUserProfileListByNameRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getUserProfileListByName");
        KnUserProfileList userProfileList = (KnUserProfileList) userProfileService.getUserProfileListByName(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getUserProfileName(),
                requestBody.getInContextIdInfo(), requestBody.getStartIndex(), requestBody.getFetchSize(), requestBody.getIsCaseSensitiveSearch(), KnConstants.INTERFACE_TYPE.CORP_SOAP);

        return userProfileList;
    }


    @WebMethod(action = "getSubscriberUserProfileList")
    @WebResult(name = "result")
    public KnSubscriberUserProfileListResponse getSubscriberUserProfileList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetSubscriberUserProfileListRequest requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscriberUserProfileList");
        KnSubscriberUserProfileListResponse userProfileList = (KnSubscriberUserProfileListResponse) userProfileService.getSubscriberUserProfileList(txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getMdn(),
                requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return userProfileList;
    }

    @WebMethod(action = "assignUserProfile")
    @WebResult(name = "result")
    public KnStatusInfo assignUserProfile(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnAssignCorpUserProfileSoapReq requestBody) {

        final String methodName = "assignUserProfile()";
        knLogger.debug(methodName, "Entry corpUserProfile request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "assignUserProfile");
        return userProfileService.assignUserProfile(transactionInfo.value, authInfo.value, headers, requestBody.getInContextIdInfo(), requestBody.getCorpId(),
                requestBody.getMdn(), requestBody.getIsDefaultProfile(), requestBody.getCallBackUri(), requestBody.getUserProfileId());
    }

    @WebMethod(action = "unassignUserProfile")
    @WebResult(name = "result")
    public KnStatusInfo unassignUserProfile(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUnAssignCorpUserProfileSoapReq requestBody) {

        final String methodName = "unassignUserProfile()";
        knLogger.debug(methodName, "Entry corpUserProfile request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "unassignUserProfile");
        return userProfileService.unassignUserProfile(transactionInfo.value, authInfo.value, headers, requestBody.getInContextIdInfo(), requestBody.getCorpId(),
                requestBody.getMdn(), requestBody.getIsDefaultProfile(), requestBody.getCallBackUri(), requestBody.getUserProfileId());
    }


    @WebMethod(action = "getUserProfileSubscriberList")
    @WebResult(name = "result")
    public KnUserProfileSubscriberListResponse getUserProfileSubscriberList(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnGetUserProfileSubscriberListReq requestBody) {

        KnTransactionInfo txnInfo = transactionInfo.value;
        KnAuthInfo auth = authInfo.value;
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "getSubscriberUserProfileList");
        KnUserProfileSubscriberListResponse mdnList = (KnUserProfileSubscriberListResponse) userProfileService.getUserProfileSubscriberList
                (txnInfo, auth, headers, requestBody.getCorpId(), requestBody.getUserProfileId(), requestBody.getStartIndex(), requestBody.getFetchSize(),
                        requestBody.getInContextIdInfo(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
        return mdnList;
    }


    @WebMethod(action = "updateDefaultProfile")
    @WebResult(name = "result")
    public KnStatusInfo updateDefaultProfile(
            @WebParam(mode = WebParam.Mode.INOUT, name = "transactionInfo", header = true)
            Holder<KnTransactionInfo> transactionInfo,
            @WebParam(mode = WebParam.Mode.INOUT, name = "authInfo", header = true)
            Holder<KnAuthInfo> authInfo,
            @WebParam(name = "request") KnUpdateDefaultProfileReq requestBody) {

        final String methodName = "updateDefaultProfile()";
        knLogger.debug(methodName, "Entry corpUserProfile request:", requestBody);
        Map<String, String> headers = KnGeneralUtil.getHeaders((HttpServletRequest) context.getMessageContext().get(MessageContext.SERVLET_REQUEST),
                "updateDefaultProfile");
        return userProfileService.updateDefaultProfile(transactionInfo.value, authInfo.value, headers, requestBody.getInContextIdInfo(), requestBody.getCorpId()
                , requestBody.getUserProfileId(), requestBody.getMdn(), requestBody.getIsDefaultProfile(), KnConstants.INTERFACE_TYPE.CORP_SOAP);
    }


}
