/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services;

import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;

import java.util.Map;

/**
 * Created by IntelliJ IDEA.
 * User: Administrator
 * Date: 11/18/11
 * Time: 10:54 AM
 * To change this template use File | Settings | File Templates.
 */
public interface ICorpActivationMgmtService {

    public ICorpResponseDTO generateActCode(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                            String corpId, String mdn, String lang, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo sendActivationMail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                           String corpId, String mdn, String firstName, String lastName, String activationCode, KnMailInfo
                                                   mailInfo, KnInContextIdInfo inContextIdInfo, String parentId, String subsClientType, KnConstants.INTERFACE_TYPE intfType);
}
