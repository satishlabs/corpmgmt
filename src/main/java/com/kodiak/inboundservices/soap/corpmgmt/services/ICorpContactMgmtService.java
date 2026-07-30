/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  ICorpContactMgmtService.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        29-12-2010      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.services;

import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnSubscriberGroupListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnContactInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnExtSubsListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnReverseContactResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSubscriberInfoListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.common.resources.KnConstants;

import java.util.List;
import java.util.Map;

public interface ICorpContactMgmtService {

    //List Management

    //This method will retrieve all the contacts for the corp based on the corpId

    public ICorpResponseDTO getMasterList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                          String corpId, String filterType, String nextToken, String fetchSize, String sortType, KnStringArray idList,
                                          String inContextId, String idType, KnConstants.INTERFACE_TYPE intfType);
    //Subscribers contact Management

    //This method will retrieve the subscribers contact list

    public ICorpResponseDTO getSubscriberContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo);

    //This method will be used to modify the subscribers contact list i.e add,delete private contacts or sublists
    public KnStatusInfo modifySubscriberContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                 String corpId, String subscriberMdn, KnStringArray addedMdnList, KnStringArray removedMdnList, KnStringArray
                                                         addedSublistIds, KnStringArray removedSublistIds, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    //External Contact Management
    public KnStatusInfo addExternalContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                            String corpId, KnExtSubsList contactList, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getExternalContactDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                      String corpId, KnStringArray mdnList, KnStringArray aliasMdnList, KnStringArray userIdList,
                                                      KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo modifyExternalContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                               String corpId, String mdn, String aliasMdn, String userId, String newContactName,
                                               KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo removeExternalContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                               String corpId, KnStringArray mdnList, KnStringArray aliasMdnList, KnStringArray userIdList,
                                               KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubscSpecificContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                        String corpId, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo);

    public ICorpResponseDTO getSubsContactList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                               String corpId, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubsrReverseContacts(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                    String corpId, String subscriberMdn, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);
}
