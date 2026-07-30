/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpBaseService.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        07-01-2011      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.services.impl;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnClientInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceCommonUtil;
import com.kodiak.microservices.platform.logger.KnLogger;

public class KnCorpBaseService {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpBaseService.class);

    //todo name of this method needs to be changed as it's only checking null
    protected void validateSoapHeaders(KnTransactionInfo txnInfo, KnAuthInfo authInfo) {

        String methodName = "validateSoapHeaders(KnTransactionInfo, KnAuthInfo)";

        if (KnCorpServiceCommonUtil.isObjectNull(txnInfo)) {
            //todo throe Exception
        }

        knLogger.debug( methodName, "Check for the KnAuthInfo Object being " ,
                "passed authInfo - " , authInfo);
        if ((!KnCorpServiceCommonUtil.isObjectNull(authInfo))) {
            KnClientInfo clientInfo = authInfo.getClientInfo();
            if (KnCorpServiceCommonUtil.isObjectNull(clientInfo)) {
                //todo throw Exception
            }
        } else {
            //todo throw error.
        }
    }
}
