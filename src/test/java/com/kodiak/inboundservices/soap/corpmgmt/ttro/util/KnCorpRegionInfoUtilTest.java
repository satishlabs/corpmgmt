/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTRORegionsInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class KnCorpRegionInfoUtilTest {

    @InjectMocks
    private KnCorpRegionInfoUtil util;

    @Mock
    private KnTTRORegionsInfoDAO ttroRegionsInfoDAO;

    @Mock
    private Connection mockPrimaryConn;
    @Mock
    private Connection mockSecondaryConn;

    private static MockedStatic<KnLogger> loggerMock;

    @BeforeAll
    static void setupStaticMocks() {
        loggerMock = Mockito.mockStatic(KnLogger.class);
        KnLogger mockLoggerInstance = mock(KnLogger.class);
        loggerMock.when(() -> KnLogger.getLogger(any(Class.class))).thenReturn(mockLoggerInstance);
    }

    @AfterAll
    static void closeStaticMocks() {
        if (loggerMock != null) loggerMock.close();
    }

    // ==================================================================================
    // 1. Tests for getRegionsByHierarchyId
    // ==================================================================================

    @Test
    @DisplayName("getRegionsByHierarchyId: Success - Returns list of regions")
    @Order(1)
    void getRegionsByHierarchyId_Success() throws Exception {
        // Arrange
        String corpId = "123";
        String hierarchyId = "H1";
        List<String> expectedRegions = Arrays.asList("RegionA", "RegionB");

        when(ttroRegionsInfoDAO.getRegionsByHierarchyId(corpId, hierarchyId)).thenReturn(expectedRegions);

        // Act
        List<String> result = util.getRegionsByHierarchyId(corpId, hierarchyId, mockSecondaryConn);

        // Assert
        assertEquals(expectedRegions, result);
        verify(ttroRegionsInfoDAO).setConnections(null, mockSecondaryConn);
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: Empty List - Returns Empty List (No Exception)")
    @Order(2)
    void getRegionsByHierarchyId_Empty() throws Exception {
        // Arrange
        when(ttroRegionsInfoDAO.getRegionsByHierarchyId(anyString(), anyString())).thenReturn(Collections.emptyList());

        // Act
        List<String> result = util.getRegionsByHierarchyId("123", "H1", mockSecondaryConn);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Should return empty list, not throw exception");
        verify(ttroRegionsInfoDAO).setConnections(null, mockSecondaryConn);
    }

    @Test
    @DisplayName("getRegionsByHierarchyId: SQLException - Propagates Upwards")
    @Order(3)
    void getRegionsByHierarchyId_SQLException() throws Exception {
        // Arrange
        when(ttroRegionsInfoDAO.getRegionsByHierarchyId(anyString(), anyString()))
                .thenThrow(new SQLException("DB Connection Failed"));

        // Act & Assert
        assertThrows(SQLException.class, () ->
                util.getRegionsByHierarchyId("123", "H1", mockSecondaryConn)
        );
        verify(ttroRegionsInfoDAO).setConnections(null, mockSecondaryConn);
    }

    // ==================================================================================
    // 2. Tests for getAllRegions
    // ==================================================================================

    @Test
    @DisplayName("getAllRegions: Success - Returns list of regions")
    @Order(4)
    void getAllRegions_Success() throws Exception {
        // Arrange
        String corpId = "123";
        List<String> expectedRegions = Arrays.asList("AllRegion1", "AllRegion2");

        when(ttroRegionsInfoDAO.getAllRegions(corpId)).thenReturn(expectedRegions);

        // Act
        List<String> result = util.getAllRegions(corpId, mockPrimaryConn);

        // Assert
        assertEquals(expectedRegions, result);
        verify(ttroRegionsInfoDAO).setConnections(mockPrimaryConn, null);
    }

    @Test
    @DisplayName("getAllRegions: Empty List - Returns Empty List (No Exception)")
    @Order(5)
    void getAllRegions_Empty() throws Exception {
        // Arrange
        when(ttroRegionsInfoDAO.getAllRegions(anyString())).thenReturn(Collections.emptyList());

        // Act
        List<String> result = util.getAllRegions("123", mockPrimaryConn);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(ttroRegionsInfoDAO).setConnections(mockPrimaryConn, null);
    }

    @Test
    @DisplayName("populate: Populates DTO with Success details")
    @Order(6)
    void testPopulate() {
        KnCorpResponseDTO dto = new KnCorpResponseDTO();
        KnCorpRegionInfoUtil.populate(dto);

        assertEquals(KnConstants.SUCCESS, dto.getStatus());
        assertEquals("Success", dto.getMessage());
        assertEquals(KnCorpServiceConstants.SUCCESS, dto.getStatusCode());
    }

    @Test
    @DisplayName("Constructor Coverage (Optional)")
    @Order(8)
    void testConstructor() {
        KnCorpRegionInfoUtil newInstance = new KnCorpRegionInfoUtil();
        assertNotNull(newInstance);
    }
}