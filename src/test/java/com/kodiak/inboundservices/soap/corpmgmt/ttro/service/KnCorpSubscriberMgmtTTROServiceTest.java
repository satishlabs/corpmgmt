/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpGetRegionsRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpRegionInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class KnCorpSubscriberMgmtTTROServiceTest {

    private KnCorpSubscriberMgmtTTROService service;

    @Mock private KnCorpRegionInfoUtil corpRegionInfoUtil;
    @Mock private KnReqResPopulationUtil resPopulationUtil;
    @Mock private Connection mockSecondaryConn;
    @Mock private Connection mockPrimaryConn;
    @Mock private ICorpResponseDTO mockResponseDTO;

    private static MockedStatic<KnLogger> loggerMock;
    private static MockedStatic<KnDbManager> dbManagerMock;
    private static MockedStatic<KnDbUtil> dbUtilMock;
    private static MockedStatic<KnReqResPopulationUtil> popUtilStaticMock;

    @BeforeAll
    static void setupStaticMocks() {
        loggerMock = Mockito.mockStatic(KnLogger.class);
        KnLogger mockLoggerInstance = mock(KnLogger.class);
        loggerMock.when(() -> KnLogger.getLogger(any(Class.class))).thenReturn(mockLoggerInstance);

        dbManagerMock = Mockito.mockStatic(KnDbManager.class);
        dbUtilMock = Mockito.mockStatic(KnDbUtil.class);
        popUtilStaticMock = Mockito.mockStatic(KnReqResPopulationUtil.class);
    }

    @AfterAll
    static void closeStaticMocks() {
        if (loggerMock != null) loggerMock.close();
        if (dbManagerMock != null) dbManagerMock.close();
        if (dbUtilMock != null) dbUtilMock.close();
        if (popUtilStaticMock != null) popUtilStaticMock.close();
    }

    @BeforeEach
    void setUp() throws Exception {
        dbManagerMock.reset();
        dbUtilMock.reset();
        popUtilStaticMock.when(KnReqResPopulationUtil::getInstance).thenReturn(resPopulationUtil);

        service = new KnCorpSubscriberMgmtTTROService();

        // Inject Mocks via Reflection
        Field utilField = KnCorpSubscriberMgmtTTROService.class.getDeclaredField("corpRegionInfoUtil");
        utilField.setAccessible(true);
        utilField.set(service, corpRegionInfoUtil);

        Field popField = KnCorpSubscriberMgmtTTROService.class.getDeclaredField("resPopulationUtil");
        popField.setAccessible(true);
        popField.set(service, resPopulationUtil);
    }

    // ==================================================================================
    // 1. Tests for getRegionsByHierarchyId
    // ==================================================================================

    @Test
    @DisplayName("getRegionsByHierarchyId: Success (Single Connection Mode)")
    @Order(1)
    void getRegionsByHierarchyId_Success() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockSecondaryConn);

        List<String> expectedGeoCodeList = Arrays.asList("Geo1");
        when(corpRegionInfoUtil.getRegionsByHierarchyId(eq("123"), eq("H1"), eq(mockSecondaryConn)))
                .thenReturn(expectedGeoCodeList);
        when(resPopulationUtil.getRegionsReponsePopulation(any(KnCorpGetRegionsRespDTO.class), eq(null)))
                .thenReturn(mockResponseDTO);

        ICorpResponseDTO result = service.getRegionsByHierarchyId("123", "H1");

        assertNotNull(result);
        assertEquals(mockResponseDTO, result);
        verify(corpRegionInfoUtil).getRegionsByHierarchyId("123", "H1", mockSecondaryConn);
        verify(resPopulationUtil).getRegionsReponsePopulation(any(KnCorpGetRegionsRespDTO.class), eq(null));
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockSecondaryConn), times(1));
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: Success (NO Connection Mode)")
    @Order(2)
    void getRegionsByHierarchyId_NoConnMode() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(false);

        when(corpRegionInfoUtil.getRegionsByHierarchyId(anyString(), anyString(), eq(null)))
                .thenReturn(Arrays.asList("Geo1"));
        when(resPopulationUtil.getRegionsReponsePopulation(any(), any())).thenReturn(mockResponseDTO);

        ICorpResponseDTO result = service.getRegionsByHierarchyId("123", "H1");

        assertNotNull(result);
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(any()), never());
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: KnConnectionException - Wrapped")
    @Order(3)
    void getRegionsByHierarchyId_ConnectionException() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockSecondaryConn);

        // FIX: Matching constructor (ErrorCode, ErrorMsg, PttServerId)
        when(corpRegionInfoUtil.getRegionsByHierarchyId(anyString(), anyString(), any()))
                .thenThrow(new KnConnectionException("500", "Conn Error", "Server1"));

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () ->
                service.getRegionsByHierarchyId("123", "H1")
        );

        assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, ex.getErrorCode());
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockSecondaryConn), times(1));
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: SQLException - Wrapped")
    @Order(4)
    void getRegionsByHierarchyId_SQLException() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockSecondaryConn);

        when(corpRegionInfoUtil.getRegionsByHierarchyId(anyString(), anyString(), any()))
                .thenThrow(new SQLException("DB Error"));

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () ->
                service.getRegionsByHierarchyId("123", "H1")
        );

        assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, ex.getErrorCode());
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockSecondaryConn), times(1));
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: Generic Runtime Exception - Wrapped")
    @Order(5)
    void getRegionsByHierarchyId_RuntimeException() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockSecondaryConn);

        when(corpRegionInfoUtil.getRegionsByHierarchyId(anyString(), anyString(), any()))
                .thenThrow(new RuntimeException("NPE"));

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () ->
                service.getRegionsByHierarchyId("123", "H1")
        );

        assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, ex.getErrorCode());
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockSecondaryConn), times(1));
    }

    // ==================================================================================
    // 2. Tests for getAllRegions
    // ==================================================================================

    @Test
    @DisplayName("getAllRegions: Success")
    @Order(6)
    void getAllRegions_Success() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(mockPrimaryConn);

        when(corpRegionInfoUtil.getAllRegions(anyString(), any())).thenReturn(Arrays.asList("Geo1"));
        when(resPopulationUtil.getRegionsReponsePopulation(any(), any())).thenReturn(mockResponseDTO);

        ICorpResponseDTO result = service.getAllRegions("123");

        assertNotNull(result);
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockPrimaryConn), times(1));
    }

    @Test
    @DisplayName("getAllRegions: Success (NO Connection Mode)")
    @Order(7)
    void getAllRegions_NoConnMode() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(false);

        when(corpRegionInfoUtil.getAllRegions(anyString(), eq(null)))
                .thenReturn(Arrays.asList("Geo1"));
        when(resPopulationUtil.getRegionsReponsePopulation(any(), any())).thenReturn(mockResponseDTO);

        service.getAllRegions("123");

        verify(corpRegionInfoUtil).getAllRegions("123", null);
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(any()), never());
    }

    @Test
    @DisplayName("getAllRegions: KnConnectionException - Wrapped")
    @Order(8)
    void getAllRegions_ConnectionException() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(mockPrimaryConn);

        // FIX: Matching constructor (ErrorCode, ErrorMsg, PttServerId)
        when(corpRegionInfoUtil.getAllRegions(anyString(), any()))
                .thenThrow(new KnConnectionException("500", "Conn Fail", "Server1"));

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () ->
                service.getAllRegions("123")
        );

        assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, ex.getErrorCode());
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockPrimaryConn), times(1));
    }

    @Test
    @DisplayName("getAllRegions: SQLException - Wrapped")
    @Order(9)
    void getAllRegions_SQLException() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(mockPrimaryConn);

        when(corpRegionInfoUtil.getAllRegions(anyString(), any()))
                .thenThrow(new SQLException("SQL Fail"));

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () ->
                service.getAllRegions("123")
        );

        assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, ex.getErrorCode());
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockPrimaryConn), times(1));
    }

    @Test
    @DisplayName("getAllRegions: Generic Runtime Exception - Wrapped")
    @Order(10)
    void getAllRegions_RuntimeException() throws Exception {
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(true);
        dbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(mockPrimaryConn);

        when(corpRegionInfoUtil.getAllRegions(anyString(), any()))
                .thenThrow(new RuntimeException("Crash"));

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () ->
                service.getAllRegions("123")
        );

        assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, ex.getErrorCode());
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockPrimaryConn), times(1));
    }

    // ==================================================================================
    // NEW TESTS: Exception Handling when Connection Mode is FALSE
    // ==================================================================================

    @Test
    @DisplayName("getRegionsByHierarchyId: RuntimeException when SingleConnection is FALSE")
    @Order(11)
    void getRegionsByHierarchyId_Exception_NoConnMode() throws Exception {
        // 1. Set Flag to FALSE
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(false);

        // 2. Simulate Exception
        when(corpRegionInfoUtil.getRegionsByHierarchyId(anyString(), anyString(), any()))
                .thenThrow(new RuntimeException("Crash in No-Conn Mode"));

        // 3. Expect wrapped exception
        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () ->
                service.getRegionsByHierarchyId("123", "H1")
        );

        // 4. CRITICAL: Verify closeConnection was NEVER called (False branch of finally block)
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(any()), never());
        assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, ex.getErrorCode());
    }

    @Test
    @DisplayName("getAllRegions: RuntimeException when SingleConnection is FALSE")
    @Order(12)
    void getAllRegions_Exception_NoConnMode() throws Exception {
        // 1. Set Flag to FALSE
        dbManagerMock.when(KnDbManager::shouldUseSingleConnectionPerApi).thenReturn(false);

        // 2. Simulate Exception
        when(corpRegionInfoUtil.getAllRegions(anyString(), any()))
                .thenThrow(new RuntimeException("Crash in No-Conn Mode"));

        // 3. Expect wrapped exception
        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () ->
                service.getAllRegions("123")
        );

        // 4. CRITICAL: Verify closeConnection was NEVER called
        dbUtilMock.verify(() -> KnDbUtil.closeConnection(any()), never());
        assertEquals(KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR, ex.getErrorCode());
    }
}