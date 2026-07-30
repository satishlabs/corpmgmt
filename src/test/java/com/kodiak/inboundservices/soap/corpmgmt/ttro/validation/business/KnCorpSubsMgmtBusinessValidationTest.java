/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;

import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpContactInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.validator.KnActValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.Collections;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class KnCorpSubsMgmtBusinessValidationTest {

    @Mock
    private KnCorpSubsProvInfoUtil mockCorpSubsProvInfoUtil;

    @Mock
    private KnCorpContactInfoUtil mockContactInfoUtil;

    @Mock
    private Connection mockPrimaryConnection;

    @Mock
    private Connection mockSecondaryConnection;

    private KnCorpSubsMgmtBusinessValidation validation;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        validation = new KnCorpSubsMgmtBusinessValidation();

        // Use reflection to set private fields
        Field corpSubsProvInfoUtilField = KnCorpSubsMgmtBusinessValidation.class.getDeclaredField("corpSubsProvInfoUtil");
        corpSubsProvInfoUtilField.setAccessible(true);
        corpSubsProvInfoUtilField.set(validation, mockCorpSubsProvInfoUtil);

        Field contactInfoUtilField = KnCorpSubsMgmtBusinessValidation.class.getDeclaredField("contactInfoUtil");
        contactInfoUtilField.setAccessible(true);
        contactInfoUtilField.set(validation, mockContactInfoUtil);
    }

    @Test
    void testValidateSubscriberInput() throws KnDAOException {
        KnCorpSubsResquestDTO request = new KnCorpSubsResquestDTO();
        request.setOperationType("TEST_OPERATION");
        request.setSubscriberMdn("1234567890");

        doNothing().when(mockCorpSubsProvInfoUtil).validateSubAuthStatus(
                Collections.singletonList(request.getSubscriberMdn()),
                mockPrimaryConnection,
                mockSecondaryConnection
        );

        validation.validateSubscriberInput(request, mockPrimaryConnection, mockSecondaryConnection);

        verify(mockCorpSubsProvInfoUtil).validateSubAuthStatus(
                Collections.singletonList(request.getSubscriberMdn()),
                mockPrimaryConnection,
                mockSecondaryConnection
        );
    }

    @Test
    void testGetSubscriberDetailsBusinessValidation_AliasMdnNotExists() throws KnDAOException {
        KnCorpSubsResquestDTO request = new KnCorpSubsResquestDTO();
        request.setAliasMdn("9876543210");

        when(mockContactInfoUtil.getMdnByUsingAliasMdn(anyList())).thenReturn(new HashMap<>());

        assertThrows(KnActValidationException.class, () -> {
            validation.getSubscriberDetailsBusinessValidation(request);
        });

        verify(mockContactInfoUtil).getMdnByUsingAliasMdn(anyList());
    }

}