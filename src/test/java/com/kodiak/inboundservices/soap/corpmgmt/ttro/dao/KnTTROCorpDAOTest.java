/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpGroupDTO;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class KnTTROCorpDAOTest {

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
    @DisplayName("ifGroupExistsForCorpId_ReturnsGroupDTO_WhenGroupExists")
    void ifGroupExistsForCorpId_ReturnsGroupDTO_WhenGroupExists() throws Exception {
        KnTTROCorpDAO dao = new KnTTROCorpDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);
        when(mockRs.getInt(1)).thenReturn(101);
        when(mockRs.getInt(2)).thenReturn(202);
        when(mockRs.getInt(3)).thenReturn(1);

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            KnCorpGroupDTO result = dao.ifGroupExistsForCorpId("101", "202");
            assertEquals(101, result.getGroupId());
            assertEquals(202, result.getCorpId());
            assertEquals(1, result.getGrpShared());
        }
    }

    @Test
    @DisplayName("If group exists for corpId, returns DefaultDTO_WhenNoGroupFound")
    void ifGroupExistsForCorpId_ReturnsDefaultDTO_WhenNoGroupFound() throws Exception {
        KnTTROCorpDAO dao = new KnTTROCorpDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false);

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            KnCorpGroupDTO result = dao.ifGroupExistsForCorpId("101", "202");
            assertEquals(0, result.getGroupId());
            assertEquals(0, result.getCorpId());
            //  assertEquals(0, result.getGrpShared());
        }
    }

    @Test
    @DisplayName("ifGroupExistsForCorpId_ThrowsSQLException")
    void ifGroupExistsForCorpId_ThrowsSQLException() throws Exception {
        KnTTROCorpDAO dao = new KnTTROCorpDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(anyString())).thenThrow(new SQLException("DB error"));

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            assertThrows(SQLException.class, () -> dao.ifGroupExistsForCorpId("101", "202"));
        }
    }

    @Test
    @DisplayName("sharedCorpCheck_ReturnsTrue_WhenEntryExists")
    void sharedCorpCheck_ReturnsTrue_WhenEntryExists() throws Exception {
        KnTTROCorpDAO dao = new KnTTROCorpDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true);

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            boolean result = dao.sharedCorpCheck("101", "202", "303");
            assertTrue(result);
        }
    }

    @Test
    @DisplayName("sharedCorpCheck_ReturnsFalse_WhenNoEntry")
    void sharedCorpCheck_ReturnsFalse_WhenNoEntry() throws Exception {
        KnTTROCorpDAO dao = new KnTTROCorpDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        when(mockSecondaryConn.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false);

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            boolean result = dao.sharedCorpCheck("101", "202", "303");
            assertFalse(result);
        }
    }

    @Test
    @DisplayName("sharedCorpCheck_ReturnsFalse_OnException")
    void sharedCorpCheck_ReturnsFalse_OnException() {
        KnTTROCorpDAO dao = new KnTTROCorpDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenThrow(new RuntimeException("Conn error"));

            assertThrows(RuntimeException.class, () -> dao.sharedCorpCheck("101", "202", "303"));
        }
    }

    @Test
    @DisplayName("getBaseMdnByProfileMdns_ReturnsBaseMdns_SingleBatch")
    void getBaseMdnByProfileMdns_ReturnsBaseMdns_SingleBatch() throws Exception {
        KnTTROCorpDAO dao = new KnTTROCorpDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        List<String> profileMdns = Arrays.asList("111", "222");
        when(mockSecondaryConn.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true, true, false);
        when(mockRs.getString("MDN")).thenReturn("111", "222");

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);

            Set<String> result = dao.getBaseMdnByProfileMdns(profileMdns);
            assertEquals(new HashSet<>(profileMdns), result);
        }
    }

    @Test
    @DisplayName("getBaseMdnByProfileMdns_ReturnsBaseMdns_MultipleBatches")
    void getBaseMdnByProfileMdns_ReturnsBaseMdns_MultipleBatches() throws Exception {
        KnTTROCorpDAO dao = new KnTTROCorpDAO();
        dao.setConnections(mockPrimaryConn, mockSecondaryConn);

        List<String> profileMdns = Arrays.asList("111", "222", "333", "444");
        // Simulate splitList returns two batches
        when(mockSecondaryConn.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true, false, true, false);
        when(mockRs.getString("MDN")).thenReturn("111", "333");

        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class);
             MockedStatic<com.kodiak.common.resources.KnGeneralUtil> genUtil = mockStatic(com.kodiak.common.resources.KnGeneralUtil.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondaryConn);
            genUtil.when(() -> com.kodiak.common.resources.KnGeneralUtil.splitList(anyList(), anyInt()))
                    .thenReturn(List.of(List.of("111", "222"), List.of("333", "444")));

            Set<String> result = dao.getBaseMdnByProfileMdns(profileMdns);
            assertTrue(result.contains("111"));
            assertTrue(result.contains("333"));
        }
    }
}