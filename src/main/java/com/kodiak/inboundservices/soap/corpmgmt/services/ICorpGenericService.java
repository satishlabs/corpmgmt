/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  ICorpGenericService.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Feb 25, 2011      7.0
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
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnGetSubscFSRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnUpdateCorpAdminFSReq;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnAuthResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnGetSubscFSResponse;
import com.kodiak.common.resources.KnConstants;

import java.util.Map;


public interface ICorpGenericService {

    public ICorpResponseDTO authenticate(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                         String extCorpId, String inContextId, String idType, KnStringArray idList,
                                         KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getCorpHierarchy(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                             String extCorpId, String corpId, String idKey, KnConstants.INTERFACE_TYPE intfType,
                                             KnInContextIdInfo inContextIdInfo);

    public ICorpResponseDTO getAllCorpSubscrFeatureSets(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap,
                                                        String corpId, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo modifySubscFeature(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                           String subscriberMdn, KnSubsFeatureInfo subsFeatureInfo, KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo);

    public KnStatusInfo updateCorpAdminFS(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId,
                                          KnInContextIdInfo inContextIdInfo, KnSubscrCorpAdminFSList subscrCorpAdminFSDetails,
                                          KnConstants.INTERFACE_TYPE intfType);
}
