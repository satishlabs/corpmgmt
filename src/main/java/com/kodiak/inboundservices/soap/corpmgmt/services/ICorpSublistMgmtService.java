/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  ICorpSubListMgmtService.java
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
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnDistributionListResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnSublistListResponse;
import com.kodiak.common.resources.KnConstants;

import java.util.List;
import java.util.Map;


public interface ICorpSublistMgmtService {

    public ICorpResponseDTO createSublist(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                          String sublistName, KnStringArray mdnList, KnInContextIdInfo inContextIdInfo,
                                          String distribution, KnConstants.INTERFACE_TYPE intfType, Integer userProfileListType, Integer listDistribution);

    public ICorpResponseDTO getAllSublists(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                           KnInContextIdInfo inContextIdInfo, String nextToken, String fetchSize, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSublistDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                              String sublistId, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getDistributionList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                String sublistId, String filterType, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo modifySublist(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                      String sublistId, String newSublistName, KnStringArray addedMdnList, KnStringArray removedMdnList,
                                      KnInContextIdInfo inContextIdInfo, String distribution, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo deleteSublist(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                      String sublistId, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubscriberSublists(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId, String subscriberMdn,
                                                  KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo assignCommonContactListToSubscribers(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String corpId, String commonSubListId,
                                                             List<String> mdnList, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);
}
