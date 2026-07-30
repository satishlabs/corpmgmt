/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.response.KnXDMCorpEmergencyRespDTO;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMcpttFeaturePersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributesDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsEmergencyAttributesDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnErrorCodes;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpContactInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpDelegatorTTROUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnGenInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnServiceErrorCode;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.apache.logging.log4j.core.config.Configurator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;
import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import static com.kodiak.common.resources.KnConstants.CLUSTERID_ENV_NAME;


@ExtendWith(value = {MockitoExtension.class, SystemStubsExtension.class})
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
class KnCorpSubscrProfileTTROServiceTest{

    @Mock
    private KnCorpCommonInfoUtil commonInfoUtil;

    @Mock
    private Connection mockConnection;

    @Mock
    private KnCorpProfileDTO knCorpProfileDTO;

    @Mock
    private KnSubsProfileDTO knSubsProfileDTO;

    @Mock
    private KnCorpSubsProvInfoUtil corpSubsProvInfoUtil;

    @Mock
    private KnSubsEmergencyAttributesDTO knSubsEmergencyAttributesDTO;

    @Mock
    private KnGenInfoUtil knGenInfoUtil;

    @Mock
    private KnCorpContactInfoUtil KnCorpContactInfoUtil;

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private KnCorpMcpttFeaturePersistDTO persistDTO;

    @Mock
    private KnCorpDelegatorTTROUtil corpDelegatorTTROUtil;

    @Mock
    private KnCorpServiceError knCorpServiceError;

    @Mock
    private KnServiceErrorCode knServiceErrorCode;

    @Mock
    private KnXDMCorpEmergencyRespDTO xdmCorpEmergencyRespDTO;

    @Mock
    private KnReqResPopulationUtil resPopulationUtil;

    @SystemStub
    private EnvironmentVariables environmentVariables = new EnvironmentVariables();

    private KnCorpSubscrProfileTTROService knCorpSubscrProfileTTROService;
    private MockedStatic<KnGeneralUtil> utilMockedStatic;
    private MockedStatic<KnDbManager> dbManagerMockedStatic;


    @BeforeEach
    void setUp() {
        try (MockedStatic<ApplicationContextProvider> mockedStatic = Mockito.mockStatic(ApplicationContextProvider.class);
             MockedStatic<KnCorpServiceError> serverError = Mockito.mockStatic(KnCorpServiceError.class)) {
            mockedStatic.when(ApplicationContextProvider::getApplicationContext).thenReturn(applicationContext);
            serverError.when(() -> KnCorpServiceError.getInstance(Mockito.anyString(), Mockito.anyString())).thenReturn(knCorpServiceError);
            KnCorpDelegatorTTROUtil knCorpDelegatorTTROUtil = Mockito.spy(new KnCorpDelegatorTTROUtil());
            Mockito.lenient().when(applicationContext.getBean(KnCorpDelegatorTTROUtil.class)).thenReturn(knCorpDelegatorTTROUtil);
            corpDelegatorTTROUtil = knCorpDelegatorTTROUtil;
            knCorpSubscrProfileTTROService = new KnCorpSubscrProfileTTROService(commonInfoUtil, KnCorpContactInfoUtil, corpSubsProvInfoUtil, knGenInfoUtil);
        }
        environmentVariables.set(CLUSTERID_ENV_NAME, "1234");
        utilMockedStatic = Mockito.mockStatic(KnGeneralUtil.class);
        dbManagerMockedStatic = Mockito.mockStatic(KnDbManager.class);
        Configurator.setLevel("com.kodiak.inboundservices.soap.corpmgmt.ttro", String.valueOf(Level.OFF));
    }

    @AfterEach
    void shutDown() {
        utilMockedStatic.close();
        dbManagerMockedStatic.close();
    }

    @Test
    @DisplayName(value = "Test getSubsEmergencyAttributes method")
    void testGetSubsEmergencyAttributes() throws Exception {
        dbManagerMockedStatic.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMockedStatic.when(KnDbManager::getPrimaryConnection).thenReturn(mockConnection);
        dbManagerMockedStatic.when(KnDbManager::getSecondaryConnection).thenReturn(mockConnection);

        Mockito.lenient().when((commonInfoUtil.getSubsProfileDetails(Mockito.anyString(), Mockito.any(Connection.class)))).thenReturn(knSubsProfileDTO);

        Mockito.lenient().when(knCorpProfileDTO.getMdn())
                .thenReturn("MDN-12134"); // 1st call
        Mockito.lenient().when(knCorpProfileDTO.getXdmCorpFS2Set())
                .thenReturn("1"); // 1st call
        Mockito.lenient().when(knCorpProfileDTO.getUpmSharingEnabled())
                .thenReturn(1); // 1st call

        utilMockedStatic.when(() -> KnGeneralUtil.getFeatureBitValue(Mockito.anyString(), Mockito.anyInt())).thenReturn(true);

        // Inside the method
        Mockito.lenient().when(knSubsProfileDTO.getCorpId())
                .thenReturn(1) // 1st call
                .thenReturn(1) // 2nd call
                .thenReturn(1) // 3rd call
                .thenReturn(1) // 4th call
                .thenReturn(1); // 5th call

        Mockito.lenient().when(knSubsProfileDTO.getActiveFS2())
                .thenReturn("FS1"); // 1st call
        Mockito.lenient().when(knSubsProfileDTO.getSubsClientType())
                .thenReturn(16) // 1st invocation - null check
                .thenReturn(16) // 1st invocation - value
                .thenReturn(5)
                .thenReturn(5)
                .thenReturn(100)
                .thenReturn(100); // 4th invocation - value

        List<KnSubsDestEmergencyAttributesDTO> emergencyAttributes = new ArrayList<>(2);
        KnSubsDestEmergencyAttributesDTO dto1 = Mockito.mock(KnSubsDestEmergencyAttributesDTO.class);
        KnSubsDestEmergencyAttributesDTO dto2 = Mockito.mock(KnSubsDestEmergencyAttributesDTO.class);
        emergencyAttributes.addAll(List.of(dto1, dto2));
        Mockito.lenient().when(dto1.getEmergDest())
                .thenReturn("MD-1"); // 1st call
        Mockito.lenient().when(dto1.getEmergDestPriority())
                .thenReturn(1); // 1st call
        Mockito.lenient().when(dto2.getEmergDest())
                .thenReturn("MD-2"); // 1st call
        Mockito.lenient().when(dto2.getEmergDestPriority())
                .thenReturn(2); // 1st call

        Mockito.lenient().when(corpSubsProvInfoUtil.getEmergAttributes(Mockito.anyString(), Mockito.any(Connection.class))).thenReturn(emergencyAttributes);
        Mockito.lenient().when(corpSubsProvInfoUtil.getSubsEmergencyAttributes(Mockito.anyString(), Mockito.anyInt(), Mockito.any(Connection.class))).thenReturn(knSubsEmergencyAttributesDTO);

        Mockito.lenient().when(knSubsEmergencyAttributesDTO.getEmergInitPermission())
                .thenReturn(1);// 1st call
        Mockito.lenient().when(knSubsEmergencyAttributesDTO.getEmergCnclPermission())
                .thenReturn(2);// 1st call
        Mockito.lenient().when(knSubsEmergencyAttributesDTO.getEmergCallType())
                .thenReturn(0);// 1st call
        Mockito.lenient().when(knSubsEmergencyAttributesDTO.getEmergOriginBitSet())
                .thenReturn(1);// 1st call
        Mockito.lenient().when(knSubsEmergencyAttributesDTO.getEmergTermBitSet())
                .thenReturn(1);// 1st call
        Mockito.lenient().when(knSubsEmergencyAttributesDTO.getEmergLmrBehaviour())
                .thenReturn(1);// 1st call
        Mockito.lenient().when(knSubsEmergencyAttributesDTO.getEmergDestTypeIntf())
                .thenReturn(1);// 1st call
        Mockito.lenient().when(knSubsEmergencyAttributesDTO.getEmergConfigTimer())
                .thenReturn("01-12-25 12:30:00") // 1st call
                .thenReturn("01-12-25 12:30:00") // 2nd call
                .thenReturn(null); // 3rd call

        Mockito.lenient().when(persistDTO.getCorpId()).thenReturn(1);
        Map<String, String> map = Map.of(KnConstants.DEFAULT_EMERGENCY_TIMER, "00-05-00 00:00:00",
                KnConstants.EMERGENCY_CONF_TIMER_FEATURE, "1");
        Mockito.doCallRealMethod().when(corpDelegatorTTROUtil).populateXdmResp(Mockito.any(), Mockito.any());
        Mockito.doCallRealMethod().when(knCorpServiceError).getMappedServerError(Mockito.anyString());
        Mockito.when(knCorpServiceError.getMappedError(Mockito.anyString())).thenReturn(knServiceErrorCode);
        Mockito.when(knServiceErrorCode.getServiceErrorCode()).thenReturn(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR);
        Mockito.when(knServiceErrorCode.getErrorMsg()).thenReturn("Internal Server Error");
        Mockito.when(knGenInfoUtil.retrieveMSSvcsCommonConfig(Mockito.anyInt(), Mockito.any(Connection.class))).thenReturn(map);

        Mockito.lenient().when(commonInfoUtil.getProfileDetails(Mockito.anyInt(), Mockito.any(Connection.class)))
                .thenReturn(knCorpProfileDTO) // 1st call
                .thenThrow(new KnCorpDelegationException(KnCorpActivationUtil.INVALID_CORPORATE_PROFILE, " Invalid corporate profile"))
                .thenReturn(knCorpProfileDTO) // 3rd call
                .thenReturn(knCorpProfileDTO) // 4th call
                .thenThrow(new SQLException("ERROR_CODE", "Error on 4th call")) // 5th call
                .thenThrow(new ArithmeticException("ERROR_CODE")) // 6th call
                .thenThrow(new KnConnectionException(KnErrorCodes.Validator.INTERNAL_ERROR,"Connection failed",null)); // 6th call
        Mockito.lenient().when(xdmCorpEmergencyRespDTO.getResponseStatus()).thenReturn(0,1);
        Mockito.lenient().doCallRealMethod().when(resPopulationUtil).getEmergencyAttributesResponsePopulation(Mockito.eq(xdmCorpEmergencyRespDTO),Mockito.isNull());
        Assertions.assertAll(
                //Success senario
                () -> Assertions.assertNotNull(knCorpSubscrProfileTTROService.getSubsEmergencyAttributes("7899", "16")),
                // Testing for KnCorpDelegationException
                () -> Assertions.assertThrows(KnCorpDelegationException.class, () -> knCorpSubscrProfileTTROService.getSubsEmergencyAttributes("7899", "16")),
                () -> Assertions.assertNotNull(knCorpSubscrProfileTTROService.getSubsEmergencyAttributes("5566", "16")),
                // Testing for invalid MDN
                () -> {
                    KnCorpDelegationException assertThrows = Assertions.assertThrows(KnCorpDelegationException.class, () -> knCorpSubscrProfileTTROService.getSubsEmergencyAttributes("1003", "16"));
                    Assertions.assertEquals(KnErrorCodes.Validator.MEMBER_MDN_INVALID_CLIENT_TYPE, assertThrows.getErrorCode());
                },
                // Test for sql Exception
                () -> {
                    KnCorpDelegationException assertThrows = Assertions.assertThrows(KnCorpDelegationException.class, () -> knCorpSubscrProfileTTROService.getSubsEmergencyAttributes("1003", "16"));
                    Assertions.assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, assertThrows.getErrorCode());
                },
                // Test for generic Exception
                () -> {
                    KnCorpDelegationException assertThrows = Assertions.assertThrows(KnCorpDelegationException.class, () -> knCorpSubscrProfileTTROService.getSubsEmergencyAttributes("1003", "16"));
                    Assertions.assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, assertThrows.getErrorCode());
                },
                // Test for generic Exception
                () -> {
                    KnCorpDelegationException assertThrows = Assertions.assertThrows(KnCorpDelegationException.class, () -> knCorpSubscrProfileTTROService.getSubsEmergencyAttributes("1003", "16"));
                    Assertions.assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, assertThrows.getErrorCode());
                }
        );
    }
}
