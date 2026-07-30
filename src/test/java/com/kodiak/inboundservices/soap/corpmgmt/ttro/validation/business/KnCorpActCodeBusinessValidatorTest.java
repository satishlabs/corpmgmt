/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;

import com.kodiak.common.commdto.response.KnXDMCorpClientActResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpActivationUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

class KnCorpActCodeBusinessValidatorTest {

    private final KnCorpActCodeBusinessValidator validator = new KnCorpActCodeBusinessValidator();

    @Test
    @DisplayName(value = "TestInvalidPoCSubscribersThrowsException")
    void testInvalidPoCSubscribersThrowsException() {
        KnXDMCorpClientActResponseDTO result = Mockito.mock(KnXDMCorpClientActResponseDTO.class);
        Mockito.lenient().when(result.getFailureDetails()).thenReturn(null);

        List<String> dbMdnList = List.of("123");
        List<String> inputMdnList = List.of("999"); // not in dbMdnList

        KnCorpDelegationException assertThrows = Assertions.assertThrows(KnCorpDelegationException.class, () ->
                validator.getSubsActCodeBusinessValidation(result, dbMdnList, inputMdnList, 5, 1, List.of(), "pwd", 0)
        );
        Assertions.assertEquals(KnCorpActivationUtil.INVALID_POC_SUBSCRIBERS, assertThrows.getErrorCode());
    }

    @Test
    @DisplayName(value = "TestMaxContactPerRequestExceededThrowsException")
    void testMaxContactPerRequestExceededThrowsException() {
        KnXDMCorpClientActResponseDTO result = Mockito.mock(KnXDMCorpClientActResponseDTO.class);
        Mockito.lenient().when(result.getFailureDetails()).thenReturn(new ArrayList<>());

        List<String> dbMdnList = List.of("123");
        List<String> inputMdnList = List.of("123");

        KnCorpDelegationException assertThrows = Assertions.assertThrows(KnCorpDelegationException.class, () ->
                validator.getSubsActCodeBusinessValidation(result, dbMdnList, inputMdnList, 1, 2, List.of(), "pwd", 0)
        );
        Assertions.assertEquals(KnCorpActivationUtil.MAX_CONTACT_PER_REQUEST_EXCEEDED, assertThrows.getErrorCode());
    }

    @Test
    @DisplayName(value = "TestUserLicenseTypeWithDeviceSharingThrowsException")
    void testUserLicenseTypeWithDeviceSharingThrowsException() {
        KnXDMCorpClientActResponseDTO result = Mockito.mock(KnXDMCorpClientActResponseDTO.class);
        Mockito.lenient().when(result.getFailureDetails()).thenReturn(new ArrayList<>());

        KnCorpSubscriberDTO sub = Mockito.mock(KnCorpSubscriberDTO.class);
        Mockito.lenient().when(sub.getLicenseType()).thenReturn(1);
        Mockito.lenient().when(sub.getClientType()).thenReturn(2);
        Mockito.lenient().when(sub.getClientPVmajorVer()).thenReturn(14);
        Mockito.lenient().when(sub.getServiceAuthStatus()).thenReturn(0);
        Mockito.lenient().when(sub.getMdn()).thenReturn("MDN-1", "MDN-2");

        List<String> dbMdnList = List.of("123");
        List<String> inputMdnList = List.of("123");
        List<KnCorpSubscriberDTO> subsProfile = List.of(sub);

        KnCorpDelegationException assertThrows = Assertions.assertThrows(KnCorpDelegationException.class, () ->
                validator.getSubsActCodeBusinessValidation(result, dbMdnList, inputMdnList, 5, 1, subsProfile, null, 1)
        );
        Assertions.assertEquals(KnCorpActivationUtil.SUBSCRIBER_IS_USER_LICENSE_TYPE, assertThrows.getErrorCode());

    }

    @Test
    @DisplayName(value = "TestInvalidClientTypeWithDeviceSharingThrowsException")
    void testInvalidClientTypeWithDeviceSharingThrowsException() {
        KnXDMCorpClientActResponseDTO result = Mockito.mock(KnXDMCorpClientActResponseDTO.class);
        Mockito.lenient().when(result.getFailureDetails()).thenReturn(new ArrayList<>());

        KnCorpSubscriberDTO sub = Mockito.mock(KnCorpSubscriberDTO.class);
        Mockito.lenient().when(sub.getLicenseType()).thenReturn(1);
        Mockito.lenient().when(sub.getClientType()).thenReturn(5);
        Mockito.lenient().when(sub.getClientPVmajorVer()).thenReturn(14);
        Mockito.lenient().when(sub.getServiceAuthStatus()).thenReturn(0);

        List<String> dbMdnList = List.of("123");
        List<String> inputMdnList = List.of("123");
        List<KnCorpSubscriberDTO> subsProfile = List.of(sub);

        KnCorpDelegationException assertThrows = Assertions.assertThrows(KnCorpDelegationException.class, () ->
                validator.getSubsActCodeBusinessValidation(result, dbMdnList, inputMdnList, 5, 1, subsProfile, null, 1)
        );
        Assertions.assertEquals(KnCorpActivationUtil.INVALID_CLIENT_TYPE, assertThrows.getErrorCode());
    }

    @Test
    @DisplayName(value = "TestValidCaseDoesNotThrow")
    void testValidCaseDoesNotThrow() {
        KnXDMCorpClientActResponseDTO result = Mockito.mock(KnXDMCorpClientActResponseDTO.class);
        Mockito.lenient().when(result.getFailureDetails()).thenReturn(new ArrayList<>());

        KnCorpSubscriberDTO sub = Mockito.mock(KnCorpSubscriberDTO.class);
        Mockito.lenient().when(sub.getLicenseType()).thenReturn(0);
        Mockito.lenient().when(sub.getClientType()).thenReturn(0);
        Mockito.lenient().when(sub.getClientPVmajorVer()).thenReturn(10);
        Mockito.lenient().when(sub.getServiceAuthStatus()).thenReturn(1);

        List<String> dbMdnList = List.of("123");
        List<String> inputMdnList = List.of("123");
        List<KnCorpSubscriberDTO> subsProfile = List.of(sub);

        Assertions.assertDoesNotThrow(() ->
            validator.getSubsActCodeBusinessValidation(result, dbMdnList, inputMdnList, 5, 1, subsProfile, "pwd", 0)
        );
    }
}
