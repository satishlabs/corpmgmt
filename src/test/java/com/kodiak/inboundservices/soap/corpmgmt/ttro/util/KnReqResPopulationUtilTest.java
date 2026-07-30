/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.common.KnUserEmergencyAttributes;
import com.kodiak.common.commdto.response.KnXDMCorpEmergencyRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegatorUtil;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonEmergencyAttributesResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;

@ExtendWith(value = MockitoExtension.class)
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
class KnReqResPopulationUtilTest{

    @Mock
    private KnCorpDelegatorUtil util;

    @Mock
    private KnXDMCorpEmergencyRespDTO xdmResp;

    @Mock
    private KnUserEmergencyAttributes userEmergencyAttributes;

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private KnReqResPopulationUtil knReqResPopulationUtil;

    @Mock
    private KnStatusInfo knStatusInfo;

    @BeforeEach
    void setUp() {
        try(MockedStatic<ApplicationContextProvider> mockedStatic = Mockito.mockStatic(ApplicationContextProvider.class)) {
            mockedStatic.when(ApplicationContextProvider::getApplicationContext).thenReturn(applicationContext);
            Mockito.lenient().when(applicationContext.getBean(KnReqResPopulationUtil.class)).thenReturn(knReqResPopulationUtil);
            knReqResPopulationUtil = new KnReqResPopulationUtil();
        }
    }

    @Test
    @DisplayName(value = "Test Success Response Population")
    @Order(1)
    void testSuccessResponse() throws Exception {
        Mockito.when(xdmResp.getResponseStatus()).thenReturn(0);
        Mockito.when(xdmResp.getUserEmergencyAttributes()).thenReturn(userEmergencyAttributes);
        Mockito.doNothing().when(util).populateXdmResp(Mockito.any(), Mockito.eq(xdmResp));
        Mockito.doNothing().when(util).populateXDMFailureDetails(Mockito.any(), Mockito.eq(xdmResp));

        ICorpResponseDTO result = knReqResPopulationUtil.getEmergencyAttributesResponsePopulation(xdmResp, util);

        Assertions.assertInstanceOf(KnJsonEmergencyAttributesResponse.class, result);
        Mockito.verify(util).populateXdmResp(Mockito.any(), Mockito.eq(xdmResp));
        Mockito.verify(util).populateXDMFailureDetails(Mockito.any(), Mockito.eq(xdmResp));
    }

    @Test
    @DisplayName(value = "Test Failure Response Population")
    @Order(2)
    void testFailureResponse() throws Exception {
        Mockito.when(xdmResp.getResponseStatus()).thenReturn(1);
        Mockito.doNothing().when(util).populateFailureDetails(Mockito.any(), Mockito.eq(xdmResp));

        ICorpResponseDTO result = knReqResPopulationUtil.getEmergencyAttributesResponsePopulation(xdmResp, util);

        Assertions.assertInstanceOf(KnJsonEmergencyAttributesResponse.class, result);
        Mockito.verify(util).populateFailureDetails(Mockito.any(), Mockito.eq(xdmResp));
    }

    @Test
    @DisplayName(value = "Test Null Object Throws Exception")
    @Order(3)
    void testNullObjectThrowsException() {
        Assertions.assertThrows(KnCorpDelegationException.class, () -> {
            knReqResPopulationUtil.getEmergencyAttributesResponsePopulation(null, util);
        });
    }

    @Test
    @DisplayName(value = "Test Invalid Object Type Throws Exception")
    @Order(4)
    void testInvalidObjectTypeThrowsException() {
        Object invalidObj = new Object();
        Assertions.assertThrows(KnCorpDelegationException.class, () -> {
            knReqResPopulationUtil.getEmergencyAttributesResponsePopulation(invalidObj, util);
        });
    }

    @Test
    @DisplayName(value = "Test Populate Xdm Resp Throws Exception")
    @Order(5)
    void testPopulateXdmRespThrowsException() {
        Mockito.when(xdmResp.getResponseStatus()).thenReturn(0);
        Mockito.when(xdmResp.getUserEmergencyAttributes()).thenReturn(userEmergencyAttributes);
        Mockito.doThrow(new RuntimeException("error"))
                .when(util).populateXdmResp(knStatusInfo, xdmResp);

        Assertions.assertThrows(RuntimeException.class, () -> {
            knReqResPopulationUtil.getEmergencyAttributesResponsePopulation(xdmResp, util);
        });
    }
}
