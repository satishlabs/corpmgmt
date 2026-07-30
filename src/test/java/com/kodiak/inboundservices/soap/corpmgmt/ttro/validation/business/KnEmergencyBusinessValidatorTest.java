/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;

import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMcpttFeaturePersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnErrorCodes;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.validator.KnActValidationException;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.junit.jupiter.api.AfterEach;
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
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(value = MockitoExtension.class)
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
class KnEmergencyBusinessValidatorTest{

    @Mock
    KnCorpMcpttFeaturePersistDTO persistDTO;
    @Mock
    KnLogger mockLogger;
    MockedStatic<KnLogger> loggerStaticMock;
    AutoCloseable autoCloseable;

    @BeforeEach
    void setUp() {
        autoCloseable = MockitoAnnotations.openMocks(this);
        loggerStaticMock = Mockito.mockStatic(KnLogger.class);
        loggerStaticMock.when(() -> KnLogger.getLogger(Mockito.any(Class.class))).thenReturn(mockLogger);
    }

    @AfterEach
    void tearDown() throws Exception {
        loggerStaticMock.close();
        autoCloseable.close();
    }

    @Test
    @Order(1)
    @DisplayName(value = "Test validate method - Success Case")
    void testValidate_Success() {
        Mockito.when(persistDTO.getCorpId()).thenReturn(100);
        Mockito.when(persistDTO.getSubsClientType()).thenReturn(1); // allowed
        Assertions.assertDoesNotThrow(() ->
                KnEmergencyBusinessValidator.validate(persistDTO, 0, 100, "12345")
        );
    }

    @Test
    @Order(2)
    @DisplayName(value = "Test validate method - Fail Case: Subscriber does not belong to Corp")
    void testValidate_Fail_SubscriberDoesNotBelongToCorp() {
        Mockito.when(persistDTO.getCorpId()).thenReturn(101);
        Mockito.when(persistDTO.getSubsClientType()).thenReturn(1); // allowed
        KnActValidationException ex = Assertions.assertThrows(
                KnActValidationException.class,
                () -> KnEmergencyBusinessValidator.validate(persistDTO, 0, 100, "12345")
        );
        Assertions.assertEquals(KnErrorCodes.Validator.SUBSCRIBER_DOES_NOT_BELONG_TO_CORP, ex.getErrorCode());
    }

    @Test
    @Order(3)
    @DisplayName(value = "Test validate method - Fail Case: Invalid Client Type")
    void testValidate_Fail_InvalidClientType() {
        Mockito.when(persistDTO.getCorpId()).thenReturn(100);
        Mockito.when(persistDTO.getSubsClientType()).thenReturn(99); // not allowed
        KnActValidationException ex = Assertions.assertThrows(
                KnActValidationException.class,
                () -> KnEmergencyBusinessValidator.validate(persistDTO, 0, 100, "12345")
        );
        Assertions.assertEquals(KnErrorCodes.Validator.MEMBER_MDN_INVALID_CLIENT_TYPE, ex.getErrorCode());
    }

    @Test
    @Order(4)
    @DisplayName(value = "Test validate method - Success Case: UPM Sharing Enabled")
    void testValidate_Success_UpmSharingEnabled() {
        Mockito.when(persistDTO.getCorpId()).thenReturn(101);
        Mockito.when(persistDTO.getSubsClientType()).thenReturn(1); // allowed
        Assertions.assertDoesNotThrow(() ->
                KnEmergencyBusinessValidator.validate(persistDTO, 1, 100, "12345")
        );
    }

    @Test
    @Order(5)
    @DisplayName(value = "Test validate method - Success Case: Request MDN is Null")
    void testValidate_Success_RequestMDNNull() {
        Mockito.when(persistDTO.getCorpId()).thenReturn(101);
        Mockito.when(persistDTO.getSubsClientType()).thenReturn(1); // allowed
        Assertions.assertDoesNotThrow(() ->
                KnEmergencyBusinessValidator.validate(persistDTO, 0, 100, null)
        );
    }
}
