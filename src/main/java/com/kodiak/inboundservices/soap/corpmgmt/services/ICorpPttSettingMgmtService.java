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
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGetPttSettingDocMdnListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGetPttSettingDocRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonPttSettingHierarchyList;

import java.util.List;
import java.util.Map;

public interface ICorpPttSettingMgmtService {

    public KnStatusInfo assignPttSettingDocToMdns(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                                  String corpId, String hierarchyId, List<String> assignMdnList, String pttSettingDocId, KnInContextIdInfo inContextIdInfo);

    public ICorpResponseDTO getAllPttSettingDocIDList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String hierarchyId, KnInContextIdInfo inContextIdInfo);

    public KnStatusInfo assignPttSettingToHierarchy(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, List<KnJsonPttSettingHierarchyList> assignPttSettingDocList, KnInContextIdInfo inContextIdInfo);

    public KnStatusInfo unAssignPttSettingToHierarchy(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, List<KnJsonPttSettingHierarchyList> unAssignPttSettingDocList, KnInContextIdInfo inContextIdInfo);

    public ICorpResponseDTO getPttSettingDocMdnList(KnTransactionInfo txnInfo, KnJsonGetPttSettingDocMdnListRequest pttSettingDocMdnListRequest, Map<String, String> headersMap, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo);

    public ICorpResponseDTO getPttSettingDoc(KnTransactionInfo txnInfo, KnJsonGetPttSettingDocRequest pttSettingDocRequest, Map<String, String> headersMap, KnAuthInfo authInfo, KnInContextIdInfo inContextIdInfo);

    public KnStatusInfo setDefaultPttSettingDoc(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String hierarchyId, String pttSettingDocId, KnInContextIdInfo inContextIdInfo);

    public KnStatusInfo unAssignPttSettingDocToMdns(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String hierarchyId, List<String> UnAssignMdnList, String pttSettingDocId, KnInContextIdInfo inContextIdInfo);
}
