/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.common.KnSubscriberFeatureBitInfo;
import com.kodiak.common.commdto.response.KnCorpSubscrFeatureSetRespDto;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROSubscriberInfoDAO;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnInboundConstants.ERROR_CODE_PROFILE_DOES_NOT_EXIST;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KnCorpSubsMgmtTTROServiceTest {

    private KnTTROSubscriberInfoDAO dao;

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private ResultSet mockResultSet;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dao = new KnTTROSubscriberInfoDAO();
    }

    @Test
    void testGetSubscriberFeatureSets_Success() throws Exception {
        // Arrange
        String corpId = "202";
        String mdn = "7899396000";
        String clientFS2 = "400000000080000E002038000008B00001";
        String corpAdminFS2 = "07C03FFCFFFFFFEFFFBFFFFFFFDFFFFFDFFF";

        // Mock behavior
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false); // Simulate one row
        when(mockResultSet.getString(1)).thenReturn(mdn); // MDN
        when(mockResultSet.getString(4)).thenReturn(clientFS2); // CLIENTFS2
        when(mockResultSet.getString(5)).thenReturn(corpAdminFS2); // CORPADMINFS2

        // Mock static method for connection retrieval
        try (var mockedStatic = mockStatic(KnDbManager.class)) {
            mockedStatic.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConnection);

            // Act
            KnCorpSubscrFeatureSetRespDto result = dao.getSubscriberFeatureSets(corpId);

            // Assert
            assertNotNull(result);
            List<KnSubscriberFeatureBitInfo> featureInfoList = result.getSubsFeatureInfoList();
            assertEquals(1, featureInfoList.size());
            KnSubscriberFeatureBitInfo featureInfo = featureInfoList.get(0);
            assertEquals(mdn, featureInfo.getMdn());
            assertEquals(clientFS2, featureInfo.getClientFS2());
            assertEquals(corpAdminFS2, featureInfo.getCorpAdminFS2());

            // Verify interactions
            verify(mockConnection).prepareStatement(anyString());
            verify(mockPreparedStatement).executeQuery();
            verify(mockResultSet, times(3)).next();
        }
    }

    @Test
    void testGetSubscriberFeatureSets_CorpIdNotFound() throws Exception {
        // Arrange
        String corpId = "100001"; // Non-existent corpId

        // Mock behavior
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false); // Simulate no records found

        // Mock static method for connection retrieval
        try (var mockedStatic = mockStatic(KnDbManager.class)) {
            mockedStatic.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConnection);

            // Act & Assert
            KnCorpDelegationException exception = assertThrows(
                    KnCorpDelegationException.class,
                    () -> dao.getSubscriberFeatureSets(corpId)
            );

            // Verify exception details
            assertEquals(ERROR_CODE_PROFILE_DOES_NOT_EXIST, exception.getErrorCode());
            assertEquals(
                    "Error Code : " + ERROR_CODE_PROFILE_DOES_NOT_EXIST + ", Error Message : Invalid Corporate profile, Cause : ",
                    exception.getMessage()
            );

            // Verify interactions
            verify(mockConnection).prepareStatement(anyString());
            verify(mockPreparedStatement).executeQuery();
            verify(mockResultSet, times(2)).next();
        }
    }

    @Test
    void testGetSubscriberFeatureSets_DatabaseException() throws Exception {
        // Arrange
        String corpId = "202";

        // Mock behavior
        when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("Database error"));

        // Mock static method for connection retrieval
        try (var mockedStatic = mockStatic(KnDbManager.class)) {
            mockedStatic.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConnection);

            // Act & Assert
            KnCorpDelegationException exception = assertThrows(
                    KnCorpDelegationException.class,
                    () -> dao.getSubscriberFeatureSets(corpId)
            );

            // Verify exception details
            assertEquals(ERROR_CODE_INTERNAL_SERVER_ERROR, exception.getErrorCode());
            assertTrue(exception.getMessage().contains("Exception occurred while executing SQL"));
        }
    }

    @Test
    void testGetSubscriberFeatureSets_UnexpectedException() throws Exception {
        // Arrange
        String corpId = "202";

        // Mock behavior
        when(mockConnection.prepareStatement(anyString())).thenThrow(new RuntimeException("Unexpected error"));

        // Mock static method for connection retrieval
        try (var mockedStatic = mockStatic(KnDbManager.class)) {
            mockedStatic.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConnection);

            // Act & Assert
            KnCorpDelegationException exception = assertThrows(
                    KnCorpDelegationException.class,
                    () -> dao.getSubscriberFeatureSets(corpId)
            );

            // Verify exception details
            assertEquals(ERROR_CODE_INTERNAL_SERVER_ERROR, exception.getErrorCode());
            assertTrue(exception.getMessage().contains("Exception occurred while fetching subscriber feature sets"));
        }
    }
}