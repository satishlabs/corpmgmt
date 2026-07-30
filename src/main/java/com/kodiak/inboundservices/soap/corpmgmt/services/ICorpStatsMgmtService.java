/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonCorporateFS;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorporateFSResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceStatsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonSubsStatsResponse;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsongetGroupStatsResponse;

import java.util.Map;

public interface ICorpStatsMgmtService {

    public KnJsonSubsStatsResponse getSubscriberStatsForCorp(KnTransactionInfo txnInfo,
                                                             KnAuthInfo authInfo,
                                                             Map<String, String> headerMap,
                                                             String corpId, KnInContextIdInfo inContextIdInfo);
    //raghuveer
    KnJsongetGroupStatsResponse getGroupStats(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String extCorpId, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE corpRest) throws KnDAOException;

    KnJsonCorporateFSResponse getCorporateFS(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String extCorpId, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE corpRest) ;

    //Nikhil
    KnJsonDeviceStatsResponse getDeviceStatsForCorp(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String corpId);

   public KnStatusInfo updateCorporateFS(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String corpId, KnInContextIdInfo inContextIdInfo, KnJsonCorporateFS corporateFS, KnConstants.INTERFACE_TYPE corpRest);

    public KnStatusInfo setCATAccessPermission(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String extCorpId, KnInContextIdInfo knInContextIdInfo, String catAccessPermSet, String catAccessPermUpdateTS, KnConstants.INTERFACE_TYPE interfaceType);

}
