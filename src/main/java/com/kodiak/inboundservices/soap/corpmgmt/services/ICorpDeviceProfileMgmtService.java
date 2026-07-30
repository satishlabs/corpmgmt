/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services;

import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetDeviceListResponse;

import java.util.Map;

public interface ICorpDeviceProfileMgmtService {

    public KnJsonGetDeviceListResponse getDeviceList(KnTransactionInfo txnInfo,
                                                     KnAuthInfo authInfo,
                                                     Map<String, String> headerMap,
                                                     String corpId, String filterType, String nextToken, String fetchSize);

    public KnJsonDeviceInfoResponse getDeviceDetails(KnTransactionInfo transactionInfo,
                                                     KnAuthInfo authInfo, Map<String, String> headersMap,
                                                     String corpId, KnInContextIdInfo inContextIdInfo, String deviceId, KnConstants.INTERFACE_TYPE corpRest);
}
