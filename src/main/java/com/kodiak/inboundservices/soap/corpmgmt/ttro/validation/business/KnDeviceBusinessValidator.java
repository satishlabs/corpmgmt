/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;

import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.api.KnCorpManagementServiceRestWS;
import com.kodiak.microservices.platform.logger.KnLogger;

import static com.kodiak.microservices.platform.common.resources.KnMicroServiceConstants.FEATURE_SET.DATA_INTER_OP;

public class KnDeviceBusinessValidator {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpManagementServiceRestWS.class);

    public static boolean lmrInterFlagValidate(String subFS2) {
        final String methodName = "lmrInterFlagValidate(String,KnPersisterTxn )";
        knLogger.debug(methodName, "ENTRY : subFS2 ", subFS2);
        if (subFS2 == null) {
            return Boolean.FALSE;
        }
        boolean returnData = Boolean.FALSE;
        boolean interOpFlag = KnGeneralUtil.getFeatureBitValue(subFS2, KnConstants.FEATURE_SET.INTEROPFEATURE.value());
        boolean dataInterOp = KnGeneralUtil.getFeatureBitValue(subFS2, DATA_INTER_OP.value());
        if (interOpFlag || dataInterOp) {
            returnData = Boolean.TRUE;
        }
        knLogger.debug(methodName, "ENTRY : returnData ", returnData);
        return returnData;
    }
}
