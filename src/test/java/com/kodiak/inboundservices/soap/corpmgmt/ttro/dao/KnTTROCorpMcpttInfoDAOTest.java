/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributes;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KnTTROCorpMcpttInfoDAOTest {

    Connection mockPrimaryConn;
    Connection mockSecondaryConn;
    PreparedStatement mockPstmt;
    ResultSet mockRs;

    @BeforeEach
    void setUp() {
        mockPrimaryConn = mock(Connection.class);
        mockSecondaryConn = mock(Connection.class);
        mockPstmt = mock(PreparedStatement.class);
        mockRs = mock(ResultSet.class);
    }

    @Test
    @DisplayName("Test getEmergDestAttributesForDestination - Success")
    void testGetEmergDestAttributesForDestination_Success() throws Exception {
        String emergDest = "DEST1";
        KnTTROCorpMcpttInfoDAO dao = new KnTTROCorpMcpttInfoDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(any())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true, false);
        when(mockRs.getString(1)).thenReturn("1234567890");
        when(mockRs.getInt(2)).thenReturn(1);
        when(mockRs.getInt(3)).thenReturn(2);
        when(mockRs.getString(4)).thenReturn(emergDest);

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtil = mockStatic(KnDbUtil.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            Collection<KnSubsDestEmergencyAttributes> result = dao.getEmergDestAttributesForDestination(emergDest);

            assertNotNull(result);
            assertEquals(1, result.size());
            KnSubsDestEmergencyAttributes attr = result.iterator().next();
            assertEquals("1234567890", attr.getMdn());
            assertEquals(1, attr.getEmergDestPriority());
            assertEquals(2, attr.getEmergDestTypeMgmt());
            assertEquals(emergDest, attr.getEmergDest());

            verify(mockSecondaryConn).prepareStatement(any());
            verify(mockPstmt).executeQuery();
            verify(mockRs, times(2)).next();
            dbUtil.verify(() -> KnDbUtil.closeQueryResources(mockRs, mockPstmt, mockSecondaryConn));
        }
    }

    @Test
    @DisplayName("Test getEmergDestAttributesForDestination - Success with multiple rows")
    void testGetEmergDestAttributesForDestination_MultipleRows() throws Exception {
        String emergDest = "DEST2";
        KnTTROCorpMcpttInfoDAO dao = new KnTTROCorpMcpttInfoDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(any())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true, true, false);
        when(mockRs.getString(1)).thenReturn("1111111111", "2222222222");
        when(mockRs.getInt(2)).thenReturn(1, 2);
        when(mockRs.getInt(3)).thenReturn(2, 3);
        when(mockRs.getString(4)).thenReturn(emergDest, emergDest);

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtil = mockStatic(KnDbUtil.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            Collection<KnSubsDestEmergencyAttributes> result = dao.getEmergDestAttributesForDestination(emergDest);

            assertNotNull(result);
            assertEquals(2, result.size());
            verify(mockRs, times(3)).next();
            dbUtil.verify(() -> KnDbUtil.closeQueryResources(mockRs, mockPstmt, mockSecondaryConn));
        }
    }

    @Test
    @DisplayName("Test getEmergDestAttributesForDestination - Empty Result")
    void testGetEmergDestAttributesForDestination_EmptyResult() throws Exception {
        String emergDest = "DEST3";
        KnTTROCorpMcpttInfoDAO dao = new KnTTROCorpMcpttInfoDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(any())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false);

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtil = mockStatic(KnDbUtil.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            Collection<KnSubsDestEmergencyAttributes> result = dao.getEmergDestAttributesForDestination(emergDest);

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(mockRs, times(1)).next();
            dbUtil.verify(() -> KnDbUtil.closeQueryResources(mockRs, mockPstmt, mockSecondaryConn));
        }
    }

    @Test
    @DisplayName("Test getEmergDestAttributesForDestination - SQLException handling")
    void testGetEmergDestAttributesForDestination_SQLException() throws Exception {
        String emergDest = "DEST4";
        KnTTROCorpMcpttInfoDAO dao = new KnTTROCorpMcpttInfoDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(any())).thenThrow(new SQLException("DB error"));

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtil = mockStatic(KnDbUtil.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);
            dbUtil.when(() -> KnDbUtil.processException(any(), any(), any(), any(), any())).thenReturn(new KnDAOException("ERR", "DB error"));

            KnDAOException ex = assertThrows(KnDAOException.class, () -> dao.getEmergDestAttributesForDestination(emergDest));
            assertEquals("ERR", ex.getErrorCode());
            assertEquals("DB error", ex.getErrorMessage());
        }
    }

    @Test
    @DisplayName("Test getEmergDestAttributesForDestination - Unexpected Exception")
    void testGetEmergDestAttributesForDestination_UnexpectedException() throws Exception {
        String emergDest = "DEST5";
        KnTTROCorpMcpttInfoDAO dao = new KnTTROCorpMcpttInfoDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(any())).thenThrow(new RuntimeException("Unexpected"));

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtil = mockStatic(KnDbUtil.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            RuntimeException ex = assertThrows(RuntimeException.class, () -> dao.getEmergDestAttributesForDestination(emergDest));
            assertEquals("Unexpected", ex.getMessage());
        }
    }
}
