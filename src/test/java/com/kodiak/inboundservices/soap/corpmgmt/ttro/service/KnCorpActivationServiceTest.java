/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dto.KnXDMSServiceConfigDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPCorpActivationDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpDelegatorTTROUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnCorpActCodeBusinessValidator;
import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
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
import uk.org.webcompere.systemstubs.environment.EnvironmentVariables;
import uk.org.webcompere.systemstubs.jupiter.SystemStub;
import uk.org.webcompere.systemstubs.jupiter.SystemStubsExtension;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.kodiak.common.resources.KnConstants.CLUSTERID_ENV_NAME;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;

@ExtendWith({MockitoExtension.class, SystemStubsExtension.class})
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
class KnCorpActivationServiceTest{

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpActivationServiceTest.class);

    @Mock
    private KnCorpActivationUtil corpActivationUtil;

    @Mock
    private KnCorpActCodeBusinessValidator knCorpActCodeBusinessValidator;

    @Mock
    private KnStringArray listOfMdns;

    @Mock
    private KnAuthInfo authInfo;

    @Mock
    private ApplicationContext applicationContext;

    @Mock
    private KnTransactionInfo knTransactionInfo;

    @Mock
    private Connection connection;

    @Mock
    private KnCorpSubsProvInfoUtil corpSubsProvInfoUtil;

    @Mock
    private KnCorpDelegatorTTROUtil knCorpDelegatorTTROUtil;

    @SystemStub
    private EnvironmentVariables environmentVariables = new EnvironmentVariables();

    @Mock
    private KnCorpActCodeBusinessValidator businessValidator;

    private KnCorpActivationService service;

    @BeforeEach
    void setUp() {
        try (MockedStatic<ApplicationContextProvider> mockedStatic = Mockito.mockStatic(ApplicationContextProvider.class)) {
            mockedStatic.when(ApplicationContextProvider::getApplicationContext).thenReturn(applicationContext);
            Mockito.lenient().when(applicationContext.getBean(KnCorpDelegatorTTROUtil.class)).thenReturn(knCorpDelegatorTTROUtil);
            service = new KnCorpActivationService(corpActivationUtil, knCorpActCodeBusinessValidator, corpActivationUtil, corpSubsProvInfoUtil);
        }
        environmentVariables.set(CLUSTERID_ENV_NAME, "1234");
        knLogger.info("Initialized the value");
    }

    @Test
    @DisplayName("KnCorpActivationService: GetActivationCode-Success")
    @Order(1)
    void serviceGetActivationCodeTest_success() throws SQLException, KnConnectionException, KnCorpDelegationException {
        final String methodName = "serviceGetActivationCodeTest";

        KnCorpSubscriberDTO subscriber1 = Mockito.mock(KnCorpSubscriberDTO.class);
        KnCorpSubscriberDTO subscriber2 = Mockito.mock(KnCorpSubscriberDTO.class);
        // Prepare mock data
        KnIPCorpActivationDTO actDTO1 = Mockito.mock(KnIPCorpActivationDTO.class);
        KnIPCorpActivationDTO actDTO2 = Mockito.mock(KnIPCorpActivationDTO.class);

        Mockito.when(subscriber1.getMdn()).thenReturn("MDN_1");
        Mockito.when(subscriber2.getMdn()).thenReturn("MDN_2");

        Mockito.when(actDTO1.getActivationCode()).thenReturn("ACT_CODE_1");
        Mockito.when(actDTO2.getActivationCode()).thenReturn("ACT_CODE_2");

        Timestamp expiryTime1 = Timestamp.valueOf(LocalDateTime.now().plus(Duration.ofSeconds(300)));
        Timestamp expiryTime2 = Timestamp.valueOf(LocalDateTime.now().plus(Duration.ofSeconds(500)));

        Timestamp activation1 = Timestamp.valueOf(LocalDateTime.now().minus(Duration.ofSeconds(500)));
        Timestamp activation2 = Timestamp.valueOf(LocalDateTime.now().minus(Duration.ofSeconds(500)));

        // Set up mock behavior for expiry timestamps
        Mockito.when(actDTO1.getExpiryTimestamp()).thenReturn(expiryTime1);
        Mockito.when(actDTO2.getExpiryTimestamp()).thenReturn(expiryTime2);
        // Set up mock behavior for activation timestamps
        Mockito.when(actDTO1.getActivationTimestamp()).thenReturn(activation1);
        Mockito.when(actDTO2.getActivationTimestamp()).thenReturn(activation2);

        Map<String, KnIPCorpActivationDTO> activationCodeDetailsMapMock = new HashMap<>();
        activationCodeDetailsMapMock.put("MDN_1", actDTO1);
        activationCodeDetailsMapMock.put("MDN_2", actDTO2);



        List<KnCorpSubscriberDTO> subscProfileMock = Arrays.asList(subscriber1, subscriber2);


        Mockito.when(listOfMdns.getValue()).thenReturn(new String[]{"MDN_123", "MDN_1234"});
        try (MockedStatic<KnDbManager> knDbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            knDbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
            knDbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(connection,connection);
            knDbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(connection,connection);

            // Mocking POJO inside the service method
            KnXDMSServiceConfigDTO xDMSServiceConfigDTOMock = Mockito.mock(KnXDMSServiceConfigDTO.class);
            KnCorpProfileDTO knCorpProfileDTO = Mockito.mock(KnCorpProfileDTO.class);

            // Use field-injected mocks for stubbing
            Mockito.lenient().when(corpActivationUtil.getProfileDetails(Mockito.anyInt(), Mockito.any(Connection.class)))
                    .thenReturn(knCorpProfileDTO);

            Mockito.lenient().when(corpActivationUtil.retrieveXDMSServiceConfig(Mockito.any(Connection.class)))
                    .thenReturn(xDMSServiceConfigDTOMock);

            Mockito.lenient().when(corpActivationUtil.retriveDeviceSharingFlag(Mockito.anyInt(),Mockito.any(Connection.class))).thenReturn("1");

            Mockito.lenient().when(xDMSServiceConfigDTOMock.getMaxContactPerRequest()).thenReturn(2);

            Mockito.lenient().when(corpSubsProvInfoUtil.getSubscriberProfileInfo(Mockito.anyCollection(), Mockito.anyInt(), Mockito.any(Connection.class)))
                    .thenReturn(new ArrayList<>());

            Mockito.lenient().when(corpSubsProvInfoUtil.getSubscriberProfileInfo(Mockito.anyCollection(), Mockito.anyInt(), Mockito.any(Connection.class)))
                    .thenReturn(subscProfileMock);
            // 1st time call - success, 2nd time - throw exception
            Mockito.lenient().when(corpActivationUtil.getActivationCodeForCorpoateSubscriber(Mockito.anyList(), Mockito.any(Connection.class)))
                    .thenReturn(activationCodeDetailsMapMock);
            Mockito.lenient().doNothing().when(knCorpActCodeBusinessValidator)
                    .getSubsActCodeBusinessValidation(Mockito.any(), Mockito.anyCollection(), Mockito.anyCollection(), Mockito.anyInt(),
                            Mockito.anyInt(), Mockito.anyCollection(), Mockito.isNull(), Mockito.anyInt());

            Mockito.lenient().doNothing()
                    .doThrow(new KnCorpDelegationException(KnCorpActivationUtil.INVALID_CLIENT_TYPE,"Invalid Client Type"))
                    .when(knCorpActCodeBusinessValidator)
                    .getSubsActCodeBusinessValidation(Mockito.any(), Mockito.anyCollection(), Mockito.anyCollection(), Mockito.anyInt(),
                            Mockito.anyInt(), Mockito.anyCollection(), Mockito.isNull(), Mockito.anyInt()
                    );

            Assertions.assertAll(
                    () -> Assertions.assertNotNull(service.getActivationCode(knTransactionInfo, authInfo, "12345", null, listOfMdns, null)),
                    () -> Assertions.assertNotNull(service.getActivationCode(knTransactionInfo, authInfo, "12345", null, listOfMdns, null))
            );
        } catch (Exception e) {
            knLogger.debug("Test {} test case failed because of some mock configuration not proper: {}", methodName, e.getMessage());
            throw e;
        }
    }

    @Test
    @DisplayName("KnCorpActivationService: GetActivationCode-Failed")
    @Order(2)
    void serviceGetActivationCodeTest_failed() throws SQLException, KnConnectionException, KnCorpDelegationException {
        final String methodName = "serviceGetActivationCodeTest_failed";

        Mockito.when(listOfMdns.getValue()).thenReturn(new String[]{"MDN_123", "MDN_1234"});
        try (MockedStatic<KnDbManager> knDbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            knDbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);

            // Mocking POJO inside the service method
            KnCorpProfileDTO knCorpProfileDTO = Mockito.mock(KnCorpProfileDTO.class);
            Mockito.lenient().when(corpActivationUtil.getProfileDetails(Mockito.anyInt(), Mockito.eq(connection))).thenReturn(knCorpProfileDTO);

            Assertions.assertAll(
                    () -> {
                        Exception exception = Assertions.assertThrows(Exception.class, () -> service.getActivationCode(knTransactionInfo, authInfo, "CORP_ID_1234", null, listOfMdns, null));
                        Assertions.assertTrue(exception.getMessage().contains(ERROR_CODE_INTERNAL_SERVER_ERROR));
                    }
            );
        } catch (Exception e) {
            knLogger.debug("Test {} cases failed due to some mock object configuration issue: {}", methodName, e.getMessage());
            throw e;
        }
    }
}