/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;


import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMdnListPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

@ExtendWith({MockitoExtension.class})
@SuppressWarnings(value = "unchecked")
class KnCorpActivationUtilTest{

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpActivationUtilTest.class);

    @Mock
    private KnCorpSubscriberDTO knCorpSubscriberDTO;

    @Mock
    private KnCorpMdnListPersistDTO contactListDTO;

    private KnCorpActivationUtil knCorpActivationUtil;

    @BeforeEach
     void setUP() {
        knCorpActivationUtil = new KnCorpActivationUtil();
        knLogger.info("knCorpActivationUtil : created");
    }

    /**
     * doReturn() -> 1st call
     * doReturn() -> 2nd call
     * doReturn() -> 3rd call
     * .........
     * doReturn() -> nth call
     */
    @Test
    @DisplayName(value = "Util: KnCorpActivationUtil Test")
    void getPocSubscriberInfoTest_success() {


        final String methodName = "getPocSubscriberInfoTest";
        try {
            Mockito.lenient().doReturn(true).doReturn(false).when(knCorpSubscriberDTO).isExternalContact();
            Mockito.lenient().doReturn(new ArrayList<>()).doReturn(List.of("Test-1", "Test-2")).when(contactListDTO).getRemovedMdnList();
            Mockito.lenient().doReturn(new ArrayList<>()).doReturn(List.of("MDN-1", "MDN-2")).when(contactListDTO).getAddedMdnList();
            Mockito.lenient().doReturn(KnConstants.XCAP_DIFF_CONTACT_TYPE_EXTERNAL_SUBSCRIBER).doReturn(-1).when(knCorpSubscriberDTO).getContact_type();
            // Success scenario
            Assertions.assertAll(
                    //Case1: With null value
                    () -> Assertions.assertNotNull(knCorpActivationUtil.getPoCSubscriberInfo(null, null, false, null)),
                    //Case2: With empty value
                    () -> Assertions.assertNotNull(knCorpActivationUtil.getPoCSubscriberInfo(contactListDTO, "SERVER_ID_1", false, null)),
                    //Case3: With some value
                    () -> Assertions.assertNotNull(knCorpActivationUtil.getPoCSubscriberInfo(contactListDTO, "SERVER_ID_2", false, null))
            );
        } catch (Exception e) {
            knLogger.debug("{}-: Test failed due to {}:", methodName, e.getMessage());
            throw e;
        }
    }
}
