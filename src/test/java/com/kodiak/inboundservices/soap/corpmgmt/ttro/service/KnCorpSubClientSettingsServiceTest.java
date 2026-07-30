/**************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 *************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.response.IXDMResponseDTO;
import com.kodiak.common.commdto.response.KnXDMSubsProfileRespDTO;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPSubsProvInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpDelegatorTTROUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnSubsProvUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnCorpGetSubscrClientValidator;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.Connection;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class KnCorpSubClientSettingsServiceTest {

    private KnCorpSubClientSettingsService service;
    private KnCorpGetSubscrClientValidator corpMediator;
    private KnSubsProvUtil knSubsProvUtil;
    private KnCorpDelegatorTTROUtil util;

    @BeforeEach
    public void setUp() {
        service = new KnCorpSubClientSettingsService();
        corpMediator = mock(KnCorpGetSubscrClientValidator.class);
        knSubsProvUtil = mock(KnSubsProvUtil.class);
        util = mock(KnCorpDelegatorTTROUtil.class);

        setField(service, "corpMediator", corpMediator);
        setField(service, "knSubsProvUtil", knSubsProvUtil);
        setField(service, "util", util);
    }

    private void setField(Object target, String field, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testGetSubscrClientSettings_Success() throws Exception {
        KnTransactionInfo txn = new KnTransactionInfo();
        String corpId = "123";
        String mdn = "9876543210";
        Connection mockConn = mock(Connection.class);

        IXDMResponseDTO validatedDTO = mock(IXDMResponseDTO.class);
        KnXDMSubsProfileRespDTO provRespDTO = mock(KnXDMSubsProfileRespDTO.class);

        when(validatedDTO.getResponseStatus()).thenReturn(KnConstants.RESPONSE_STATUS.SUCCESS.value());
        when(provRespDTO.getResponseStatus()).thenReturn(KnConstants.RESPONSE_STATUS.SUCCESS.value());
        when(provRespDTO.getResponseCode()).thenReturn("200");
        when(provRespDTO.getResponseMessage()).thenReturn("OK");
        when(provRespDTO.getMdn()).thenReturn(mdn);
        when(provRespDTO.getRecordingStatus()).thenReturn(1);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConn);

            when(corpMediator.validateGetSubscrClient((com.kodiak.common.commdto.request.IXDMRequestDTO) any(), any())).thenReturn(validatedDTO);
            when(knSubsProvUtil.getSubscrClientSettings(any(KnIPSubsProvInfoDTO.class), any())).thenReturn(provRespDTO);

            ICorpResponseDTO response = service.getSubscrClientSettings(txn, corpId, mdn);

            assertNotNull(response);
            //assertEquals(mdn, response.getMdn());
        }
    }

    @Test
    public void testGetSubscrClientSettings_BusinessValidationFailure() throws Exception {
        KnTransactionInfo txn = new KnTransactionInfo();
        String corpId = "123";
        String mdn = "9876543210";
        Connection mockConn = mock(Connection.class);

        IXDMResponseDTO validatedDTO = mock(IXDMResponseDTO.class);
        when(validatedDTO.getResponseStatus()).thenReturn(KnConstants.RESPONSE_STATUS.FAILURE.value());
        when(validatedDTO.getResponseMessage()).thenReturn("Validation failed");
        when(validatedDTO.getResponseCode()).thenReturn("400");

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConn);

            when(corpMediator.validateGetSubscrClient((com.kodiak.common.commdto.request.IXDMRequestDTO) any(), any())).thenReturn(validatedDTO);

            ICorpResponseDTO response = service.getSubscrClientSettings(txn, corpId, mdn);

            assertNotNull(response);
            // assertEquals("Validation failed", ((KnStatusInfo) response).getResponseMessage());
            //assertEquals("400", ((KnStatusInfo) response).getResponseCode());
        }
    }

    @Test
    public void testGetSubscrClientSettings_ProvisioningFailure_ThrowsException() throws Exception {
        KnTransactionInfo txn = new KnTransactionInfo();
        String corpId = "123";
        String mdn = "9876543210";
        Connection mockConn = mock(Connection.class);

        IXDMResponseDTO validatedDTO = mock(IXDMResponseDTO.class);
        KnXDMSubsProfileRespDTO provRespDTO = mock(KnXDMSubsProfileRespDTO.class);

        when(validatedDTO.getResponseStatus()).thenReturn(KnConstants.RESPONSE_STATUS.SUCCESS.value());
        when(provRespDTO.getResponseStatus()).thenReturn(KnConstants.RESPONSE_STATUS.FAILURE.value());
        when(provRespDTO.getResponseMessage()).thenReturn("Provisioning failed");
        when(provRespDTO.getResponseCode()).thenReturn("500");

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConn);

            when(corpMediator.validateGetSubscrClient((com.kodiak.common.commdto.request.IXDMRequestDTO) any(), any())).thenReturn(validatedDTO);
            when(knSubsProvUtil.getSubscrClientSettings(any(KnIPSubsProvInfoDTO.class), any())).thenReturn(provRespDTO);

            assertThrows(KnCorpDelegationException.class, () -> service.getSubscrClientSettings(txn, corpId, mdn));
        }
    }

    @Test
    public void testGetSubscrClientSettings_ThrowsKnConnectionException() throws Exception {
        KnTransactionInfo txn = new KnTransactionInfo();
        String corpId = "123";
        String mdn = "9876543210";

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenThrow(new KnConnectionException("DB error", "Unable to connect to DB", null));

            assertThrows(KnConnectionException.class, () -> service.getSubscrClientSettings(txn, corpId, mdn));
        }
    }

   /* @Test
    public void testGetSubscrClientSettings_ThrowsKnCorpDelegationException() throws Exception {
        KnTransactionInfo txn = new KnTransactionInfo();
        String corpId = "123";
        String mdn = "9876543210";
        Connection mockConn = mock(Connection.class);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConn);

            Mockito.doThrow(new KnCorpDelegationException("ERR", "Delegation error"))
                    .when(corpMediator)
                    .validateGetSubscrClient((com.kodiak.common.commdto.request.IXDMRequestDTO) any(), Mockito.any());

            assertThrows(KnCorpDelegationException.class, () -> service.getSubscrClientSettings(txn, corpId, mdn));
        }
    }*/


    @Test
    public void testGetSubscrClientSettings_UnexpectedException() throws Exception {
        KnTransactionInfo txn = new KnTransactionInfo();
        String corpId = "123";
        String mdn = "9876543210";
        Connection mockConn = mock(Connection.class);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConn);

            when(corpMediator.validateGetSubscrClient((com.kodiak.common.commdto.request.IXDMRequestDTO) any(), any())).thenThrow(new RuntimeException("Unexpected"));

            assertThrows(KnCorpDelegationException.class, () -> service.getSubscrClientSettings(txn, corpId, mdn));
        }
    }

    @Test
    public void testGetSubscrClientSettings_NullMdn() throws Exception {
        KnTransactionInfo txn = new KnTransactionInfo();
        String corpId = "123";
        String mdn = null;
        Connection mockConn = mock(Connection.class);

        IXDMResponseDTO validatedDTO = mock(IXDMResponseDTO.class);
        when(validatedDTO.getResponseStatus()).thenReturn(KnConstants.RESPONSE_STATUS.FAILURE.value());
        when(validatedDTO.getResponseMessage()).thenReturn("MDN is null");
        when(validatedDTO.getResponseCode()).thenReturn("400");

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConn);

            when(corpMediator.validateGetSubscrClient((com.kodiak.common.commdto.request.IXDMRequestDTO) any(), any())).thenReturn(validatedDTO);

            ICorpResponseDTO response = service.getSubscrClientSettings(txn, corpId, mdn);

            assertNotNull(response);
            // assertEquals("MDN is null", ((KnStatusInfo) response).getResponseMessage());
            //assertEquals("400", ((KnStatusInfo) response).getResponseCode());
        }
    }
}