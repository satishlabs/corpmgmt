/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class KnTTRORegionsInfoDAOTest {

    private KnTTRORegionsInfoDAO dao;
    private Connection mockSecondary;
    private Connection mockPrimary;
    private PreparedStatement mockPstmt;
    private ResultSet mockRs;

    private static MockedStatic<KnDbManager> dbManagerMock;
    private static MockedStatic<KnDbUtil> dbUtilMock;

    @BeforeAll
    static void setupStaticMocks() {
        dbManagerMock = Mockito.mockStatic(KnDbManager.class);
        dbUtilMock = Mockito.mockStatic(KnDbUtil.class);
    }

    @AfterAll
    static void closeStaticMocks() {
        if (dbManagerMock != null) dbManagerMock.close();
        if (dbUtilMock != null) dbUtilMock.close();
    }

    @BeforeEach
    void setup() {
        dao = new KnTTRORegionsInfoDAO();
        mockSecondary = mock(Connection.class);
        mockPrimary = mock(Connection.class);
        mockPstmt = mock(PreparedStatement.class);
        mockRs = mock(ResultSet.class);

        // Required because your code uses setConnections logic
        dao.setConnections(mockPrimary, mockSecondary);
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: Success - Returns list")
    @Order(1)
    void getRegionsByHierarchyId_Success() throws SQLException, KnConnectionException {
        // Arrange
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondary);
        when(mockSecondary.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true, true, false);
        when(mockRs.getString(1)).thenReturn("Geo1", "Geo2");

        // Act
        List<String> result = dao.getRegionsByHierarchyId("123", "H1");

        // Assert
        assertEquals(Arrays.asList("Geo1", "Geo2"), result);
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: Empty ResultSet - Returns empty list")
    @Order(2)
    void getRegionsByHierarchyId_Empty() throws SQLException, KnConnectionException {
        // Arrange
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondary);
        when(mockSecondary.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(false);

        // Act
        List<String> result = dao.getRegionsByHierarchyId("123", "H1");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: SQLException - Rethrows Exception")
    @Order(3)
    void getRegionsByHierarchyId_SQLException() throws SQLException {
        // Arrange
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockSecondary);
        when(mockSecondary.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenThrow(new SQLException("DB Fail"));

        // Act & Assert
        SQLException ex = assertThrows(SQLException.class, () ->
                dao.getRegionsByHierarchyId("123", "H1")
        );
        assertEquals("DB Fail", ex.getMessage());
    }

    @Test
    @DisplayName("getAllRegions: Success - Returns list")
    @Order(4)
    void getAllRegions_Success() throws SQLException, KnConnectionException {
        // Arrange
        dbManagerMock.when(() -> KnDbManager.resolvePrimaryConnection(any())).thenReturn(mockPrimary);
        when(mockPrimary.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);
        when(mockRs.next()).thenReturn(true, false);
        when(mockRs.getString(1)).thenReturn("Geo1");

        // Act
        List<String> result = dao.getAllRegions("123");

        // Assert
        assertEquals(Arrays.asList("Geo1"), result);
    }

    @Test
    @DisplayName("getAllRegions: SQLException - Rethrows Exception")
    @Order(5)
    void getAllRegions_SQLException() throws SQLException {
        // Arrange
        dbManagerMock.when(() -> KnDbManager.resolvePrimaryConnection(any())).thenReturn(mockPrimary);
        when(mockPrimary.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenThrow(new SQLException("DB Fail"));

        // Act & Assert
        SQLException ex = assertThrows(SQLException.class, () ->
                dao.getAllRegions("123")
        );
        assertEquals("DB Fail", ex.getMessage());
    }

    @Test
    @DisplayName("Resource Cleanup: Verifies closeQueryResources is called")
    @Order(6)
    void verifyResourceCleanup() throws SQLException, KnConnectionException {
        // Arrange
        Connection resolvedConn = mockSecondary;
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(resolvedConn);
        when(mockSecondary.prepareStatement(anyString())).thenReturn(mockPstmt);
        when(mockPstmt.executeQuery()).thenReturn(mockRs);

        // Act
        dao.getRegionsByHierarchyId("123", "H1");

        // Assert
        // Logic: KnDbUtil.closeQueryResources(rs, pstmt, conn)
        dbUtilMock.verify(() -> KnDbUtil.closeQueryResources(mockRs, mockPstmt, resolvedConn), times(1));
    }


}