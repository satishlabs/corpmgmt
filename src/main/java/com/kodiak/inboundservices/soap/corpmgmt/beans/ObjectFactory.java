/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  ObjectFactory.java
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
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlRegistry;

import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnAddExtContactsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnAuthenticateRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnCreateGroupRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnCreateSublistRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnDeleteGroupRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnDeleteSublistRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGenerateActCodeRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGenerateActivationCodesRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetAllSublistsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetContactListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetCorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetDistributionListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetExtContactDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetGroupDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetGroupListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetMailInfoRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetMasterListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetSublistDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGroupCampingRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnModifyExtContactRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnModifyGroupDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnModifySublistRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnModifySubscContactsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnRemoveExtContactRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnSendActMailRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnSubscriberGroupListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnActCodeListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnActCodeResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnAuthResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnContactInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnContactListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnDistributionListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGroupListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnMailInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnReverseContactResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberContactInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberGroupDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberInfoListResponse;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;

@XmlRegistry
public class ObjectFactory {

    public KnStatusInfo createKnStatusInfo() {
        return new KnStatusInfo();
    }

    public KnSubscriberInfoListResponse createSubscriberInfoListResponse() {
        return new KnSubscriberInfoListResponse();
    }

    public KnContactInfoListResponse createContactInfoListResponse() {
        return new KnContactInfoListResponse();
    }

    public KnSubscriberContactInfoListResponse createSubsContactListResponse() {
        return new KnSubscriberContactInfoListResponse();
    }

    public KnContactListResponse createContactListResponse() {
        return new KnContactListResponse();
    }

    public KnAuthInfo createAuthInfo() {
        return new KnAuthInfo();
    }

    public KnDialPlanInfo createDialPlanInfo() {
        return new KnDialPlanInfo();
    }

    public KnDialPlanList createDialPlanList() {
        return new KnDialPlanList();
    }

    public KnClientInfo createClientInfo() {
        return new KnClientInfo();
    }

    public KnContact createContact() {
        return new KnContact();
    }

    public KnContactInfo createContactInfo() {
        return new KnContactInfo();
    }

    public KnContactList createContactList() {
        return new KnContactList();
    }

    public KnContactInfoList createContactInfoList() {
        return new KnContactInfoList();
    }

    public KnSubscriberInfo cerateSubscriberInfo() {
        return new KnSubscriberInfo();
    }

    public KnSubscriberInfoList createSubscriberInfoList() {
        return new KnSubscriberInfoList();
    }

    public KnCredentialInfo createCredentialInfo() {
        return new KnCredentialInfo();
    }

    public KnDetails createDetails() {
        return new KnDetails();
    }

    public KnStringArray createStringArray() {
        return new KnStringArray();
    }

    public KnTransactionInfo createTxnInfo() {
        return new KnTransactionInfo();
    }

    public KnGetCorpHierarchyRequest createGetCorpHierarchyRequest() {
        return new KnGetCorpHierarchyRequest();
    }

    public KnCorpHierarchyResponse createCorpHierarchyResponse() {
        return new KnCorpHierarchyResponse();
    }

    public KnAuthResponse createAuthResponse() {
        return new KnAuthResponse();
    }

    public KnCorpProfileInfo createCorpProfileInfo() {
        return new KnCorpProfileInfo();
    }

    public KnInContextIdInfo createInContextIdInfo() {
        return new KnInContextIdInfo();
    }

    public KnIdDetails createIdDetails() {
        return new KnIdDetails();
    }

    public KnIdDetailsList createIdDetailsList() {
        return new KnIdDetailsList();
    }

    //Sublist Management - Begins//
    public KnSublistInfo createSublistInfo() {
        return new KnSublistInfo();
    }

    public KnSublistInfoResponse createSublistInfoResponse() {
        return new KnSublistInfoResponse();
    }

    public KnSublistList createSublistList() {
        return new KnSublistList();
    }

    public KnSublistDetailsResponse createSublistDetailsResponse() {
        return new KnSublistDetailsResponse();
    }

    public KnSublistListResponse createSublistListResponse() {
        return new KnSublistListResponse();
    }

    public KnDistributionListResponse createDistributionListResponse() {
        return new KnDistributionListResponse();
    }
    //Sublist Management - Ends//

    //Group Management - Begins//

    public KnGroup createGroup() {
        return new KnGroup();
    }

    public KnGroupInfo createGroupInfo() {
        return new KnGroupInfo();
    }

    public KnGroupInfoResponse createGroupInfoResponse() {
        return new KnGroupInfoResponse();
    }

    public KnGroupInfoList createGroupInfolist() {
        return new KnGroupInfoList();
    }

    public KnGroupDetailsResponse createGroupDetailsResponse() {
        return new KnGroupDetailsResponse();
    }

    public KnGroupListResponse createGroupListResponse() {
        return new KnGroupListResponse();
    }

    //Group Management - Ends//

    //Others - For end use subscribers//

    public KnSubscriberGroupDetailsResponse createSubscriberGroupDetailsResponse() {
        return new KnSubscriberGroupDetailsResponse();
    }
    //Others//

    public KnAuthenticateRequest createAuthenticateRequest() {
        return new KnAuthenticateRequest();
    }

    public KnGetMasterListRequest createKnGetMasterListRequest() {
        return new KnGetMasterListRequest();
    }

//    public KnGetSubsListRequest createGetSubsListRequest() {
//        return new KnGetSubsListRequest();
//    }

    public KnGetContactListRequest createGetContactListReq() {
        return new KnGetContactListRequest();
    }

    public KnModifySubscContactsRequest createModifySubcContactReq() {
        return new KnModifySubscContactsRequest();
    }

    public KnAddExtContactsRequest createAddExtContactsRequest() {
        return new KnAddExtContactsRequest();
    }

    public KnCreateGroupRequest createCreateGroupRequest() {
        return new KnCreateGroupRequest();
    }

    public KnCreateSublistRequest createCreateSublistRequest() {
        return new KnCreateSublistRequest();
    }

    public KnDeleteGroupRequest createDeleteGroupRequest() {
        return new KnDeleteGroupRequest();
    }

    public KnDeleteSublistRequest createDeleteSublistRequest() {
        return new KnDeleteSublistRequest();
    }

    public KnGetAllSublistsRequest createGetAllSublistRequest() {
        return new KnGetAllSublistsRequest();
    }

    public KnGetDistributionListRequest createGetDistributionListRequest() {
        return new KnGetDistributionListRequest();
    }

    public KnGetExtContactDetailsRequest createGetExtContactDetailsRequest() {
        return new KnGetExtContactDetailsRequest();
    }

    public KnGetGroupDetailsRequest createGetGroupDetailsRequest() {
        return new KnGetGroupDetailsRequest();
    }

    public KnGroupCampingRequest createGroupCampingRequest() {
        return new KnGroupCampingRequest();
    }

    public KnGetGroupListRequest createGetGroupListRequest() {
        return new KnGetGroupListRequest();
    }

    public KnGetSublistDetailsRequest createGetSublistDetailsRequest() {
        return new KnGetSublistDetailsRequest();
    }

    public KnModifyExtContactRequest createModifyExtContactRequest() {
        return new KnModifyExtContactRequest();
    }

    public KnModifyGroupDetailsRequest createModifGroupDetailsRequest() {
        return new KnModifyGroupDetailsRequest();
    }

    public KnModifySublistRequest createModiSublistRequest() {
        return new KnModifySublistRequest();
    }

    public KnRemoveExtContactRequest createRemoveExtContactRequest() {
        return new KnRemoveExtContactRequest();
    }

    public KnSubscriberGroupListRequest createSubscriberGroupListRequest() {
        return new KnSubscriberGroupListRequest();
    }

    public KnGenerateActCodeRequest createGenerateActCodeRequest() {
        return new KnGenerateActCodeRequest();
    }

    public KnGenerateActivationCodesRequest createGenerateActivationCodesRequest() {
        return new KnGenerateActivationCodesRequest();
    }

    public KnGetMailInfoRequest createGetMailInfoRequest() {
        return new KnGetMailInfoRequest();
    }

    public KnMailInfo createMailInfo() {
        return new KnMailInfo();
    }

    public KnActCodeResponse createActCodeResponse() {
        return new KnActCodeResponse();
    }

    public KnActCodeListResponse createActCodeListResponse() {
        return new KnActCodeListResponse();
    }

    public KnSendActMailRequest createSendActMailRequest() {
        return new KnSendActMailRequest();
    }

    public KnMailInfoResponse createMaIResponse() {
        return new KnMailInfoResponse();
    }
    public KnReverseContactResponse createReverseContactResponse() {
        return new KnReverseContactResponse();
    }
    public KnMDNInfoList createMDNInfoList() {
        return new KnMDNInfoList();
    }
    public KnMDNInfo createMDNInfo() {
        return new KnMDNInfo();
    }
}
