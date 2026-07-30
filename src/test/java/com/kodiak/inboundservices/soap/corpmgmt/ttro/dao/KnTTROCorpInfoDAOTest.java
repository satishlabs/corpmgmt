/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dto.KnMicroSvcsCommonConfig;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSqlQuery;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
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
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@ExtendWith(value = MockitoExtension.class)
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
class KnTTROCorpInfoDAOTest{

    @Mock
    private Connection mockConn;
    @Mock
    private PreparedStatement mockStmt;
    @Mock
    private ResultSet mockRs;
    private MockedStatic<KnDbManager> dbManagerMock;
    private static KnTTROCorpInfoDAO dao;

    @BeforeAll
    static void setUp() {
        // Initialize the DAO with the mocked connection
        dao = new KnTTROCorpInfoDAO();
    }

    @BeforeEach
    void setUpStaticMocks() {
        dbManagerMock = Mockito.mockStatic(KnDbManager.class);
    }

    @AfterEach
    void closeStaticMocks() {
        dbManagerMock.close();
    }


    @Test
    @Order(1)
    @DisplayName(value = "Test getProfileDetails returns valid KnCorpProfileDTO")
    void testGetProfileDetails_Success() throws Exception {
        // Arrange
        int corpId = 123;
        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
        Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);
        Mockito.when(mockRs.next()).thenReturn(true);
        Mockito.when(mockRs.getInt(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.CORP_ID.getParam())).thenReturn(corpId);
        Mockito.when(mockRs.getString(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.EXT_CORP_ID.getParam())).thenReturn("extCorpId");
        Mockito.when(mockRs.getString(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.XD_MS_HOME.getParam())).thenReturn("xdmsHome");
        Mockito.when(mockRs.getString(KnSqlQuery.POC_CORP_INFO_QUERY.POC_CORP_QUERY_COLUMNS.UPM_SHARING_FLAG.getParam())).thenReturn(null);
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenReturn(mockConn);
        KnCorpProfileDTO result = dao.getProfileDetails(corpId);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(corpId, result.getCorpId());
        Assertions.assertEquals("extCorpId", result.getExtCorpId());
        Assertions.assertEquals("xdmsHome", result.getXdmsHome());
    }

    @Test
    @Order(2)
    @DisplayName(value = "Test getProfileDetails throws KnCorpDelegationException when corp not found")
    void testGetProfileDetails_NotFound() throws Exception {
        int corpId = 999;
        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
        Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);
        Mockito.when(mockRs.next()).thenReturn(false);
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenReturn(mockConn);
        Assertions.assertThrows(KnCorpDelegationException.class, () -> dao.getProfileDetails(corpId));

    }

    @Test
    @Order(3)
    @DisplayName(value = "Test getProfileDetails throws SQLException")
    void testGetProfileDetails_SQLException() throws Exception {
        int corpId = 123;
        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenThrow(new SQLException("DB error"));
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenReturn(mockConn);
        Assertions.assertThrows(SQLException.class, () -> dao.getProfileDetails(corpId));
    }

    @Test
    @Order(4)
    @DisplayName(value = "Test getProfileDetails throws KnConnectionException")
    void testGetProfileDetails_ConnectionException() {
        int corpId = 123;
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenThrow(new KnConnectionException("errorCode", "errorMessage", null));
        Assertions.assertThrows(KnConnectionException.class, () -> dao.getProfileDetails(corpId));

    }

    // Success: ResultSet has a value
    @Test
    @Order(10)
    @DisplayName(value = "Test getSubscriberProfile returns valid KnSubsProfileDTO")
    void testGetSubscriberProfile_Success() throws Exception {
        String mdn = "1234567890";
        KnSubsProfileDTO expected = new KnSubsProfileDTO();
        expected.setMdn(mdn);
        expected.setCorpId(100);
        expected.setClientType(1);

        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
        Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);
        Mockito.when(mockRs.next()).thenReturn(true);
        Mockito.when(mockRs.getString(Mockito.anyString())).thenReturn(mdn);
        Mockito.when(mockRs.getInt(Mockito.anyString())).thenReturn(100, 1);
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenReturn(mockConn);

        KnSubsProfileDTO result = dao.getSubscriberProfile(mdn);
        Assertions.assertNotNull(result);
        Assertions.assertEquals(mdn, result.getMdn());
        Assertions.assertEquals(100, result.getCorpId());
        Assertions.assertEquals(1, result.getClientType());
    }

    // Failure: ResultSet is empty, should throw KnCorpDelegationException
    @Test
    @Order(11)
    @DisplayName(value = "Test getSubscriberProfile throws KnCorpDelegationException when subscriber not found")
    void testGetSubscriberProfile_NotFound() throws Exception {
        String mdn = "notfound";
        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
        Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);
        Mockito.when(mockRs.next()).thenReturn(false);
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenReturn(mockConn);

        Assertions.assertThrows(KnCorpDelegationException.class, () -> dao.getSubscriberProfile(mdn));
    }

    // Failure: SQLException thrown by prepareStatement
    @Test
    @Order(12)
    @DisplayName(value = "Test getSubscriberProfile throws SQLException")
    void testGetSubscriberProfile_SQLException() throws Exception {
        String mdn = "sqlerror";
        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenThrow(new SQLException("DB error"));
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenReturn(mockConn);

        Assertions.assertThrows(SQLException.class, () -> dao.getSubscriberProfile(mdn));
    }

    // Failure: KnConnectionException thrown by resolveSecondaryConnection
    @Test
    @Order(13)
    @DisplayName(value = "Test getSubscriberProfile throws KnConnectionException")
    void testGetSubscriberProfile_ConnectionException() {
        String mdn = "connerror";
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenThrow(new KnConnectionException("err", "msg", null));

        Assertions.assertThrows(KnConnectionException.class, () -> dao.getSubscriberProfile(mdn));
    }

    // Failure: Unexpected Exception thrown by prepareStatement
    @Test
    @Order(14)
    @DisplayName(value = "Test getSubscriberProfile throws unexpected RuntimeException")
    void testGetSubscriberProfile_UnexpectedException() throws Exception {
        String mdn = "unexpected";
        dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(Mockito.any())).thenReturn(mockConn);
        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenThrow(new RuntimeException("Unexpected"));

        Assertions.assertThrows(RuntimeException.class, () -> dao.getSubscriberProfile(mdn));
    }

    // Success: ResultSet returns rows
    @Test
    @Order(15)
    @DisplayName(value = "Test retrieveMSSvcsCommonConfig returns list of KnMicroSvcsCommonConfig")
    void testRetrieveMSSvcsCommonConfig_Success() throws Exception {
        int clusterId = 1;
        String paramName = "PARAM";
            dbManagerMock.when(() -> KnDbManager.resolvePrimaryConnection(Mockito.any())).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);
            Mockito.when(mockRs.next()).thenReturn(true, false);
            Mockito.when(mockRs.getString(Mockito.anyString())).thenReturn("US");
            Mockito.when(mockRs.getInt(Mockito.anyString())).thenReturn(1);
            Mockito.when(mockRs.getLong(Mockito.anyString())).thenReturn(123L);
            List<KnMicroSvcsCommonConfig> result = dao.retrieveMSSvcsCommonConfig(clusterId, paramName);
            Assertions.assertEquals(1, result.size());
    }

    // Failure: ResultSet is empty (returns empty list)
    @Test
    @Order(16)
    @DisplayName(value = "Test retrieveMSSvcsCommonConfig returns empty list when no records found")
    void testRetrieveMSSvcsCommonConfig_EmptyResult() throws Exception {
        int clusterId = 1;
        String paramName = "PARAM";
            dbManagerMock.when(() -> KnDbManager.resolvePrimaryConnection(Mockito.any())).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);
            Mockito.when(mockRs.next()).thenReturn(false);

            List<KnMicroSvcsCommonConfig> result = dao.retrieveMSSvcsCommonConfig(clusterId, paramName);
            Assertions.assertTrue(result.isEmpty());
    }

    // Failure: Throws SQLException
    @Test
    @Order(17)
    @DisplayName(value = "Test retrieveMSSvcsCommonConfig throws SQLException")
    void testRetrieveMSSvcsCommonConfig_SQLException() throws Exception {
        int clusterId = 1;
        String paramName = "PARAM";
        dbManagerMock.when(() -> KnDbManager.resolvePrimaryConnection(Mockito.any())).thenReturn(mockConn);
        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenThrow(new SQLException("DB error"));
        Assertions.assertThrows(SQLException.class, () -> dao.retrieveMSSvcsCommonConfig(clusterId, paramName));
    }

    // Failure: Throws DataAccessException
    @Test
    @Order(18)
    @DisplayName(value = "Test retrieveMSSvcsCommonConfig throws DataAccessException")
    void testRetrieveMSSvcsCommonConfig_DataAccessException() throws Exception {
        int clusterId = 1;
        String paramName = "PARAM";

            dbManagerMock.when(() -> KnDbManager.resolvePrimaryConnection(Mockito.any())).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenThrow(new org.springframework.dao.DataAccessResourceFailureException("Data access error"));

            Assertions.assertThrows(DataAccessException.class, () -> dao.retrieveMSSvcsCommonConfig(clusterId, paramName));
    }

    // Failure: Throws KnConnectionException
    @Test
    @Order(19)
    @DisplayName(value = "Test retrieveMSSvcsCommonConfig throws KnConnectionException")
    void testRetrieveMSSvcsCommonConfig_KnConnectionException() {
        int clusterId = 1;
        String paramName = "PARAM";

        dbManagerMock.when(() -> KnDbManager.resolvePrimaryConnection(Mockito.any()))
                .thenThrow(new KnConnectionException("err", "msg", null));

        Assertions.assertThrows(KnConnectionException.class, () -> dao.retrieveMSSvcsCommonConfig(clusterId, paramName));
    }

    // Failure: Throws unexpected RuntimeException
    @Test
    @Order(20)
    @DisplayName(value = "Test retrieveMSSvcsCommonConfig throws unexpected RuntimeException")
    void testRetrieveMSSvcsCommonConfig_UnexpectedException() throws Exception {
        int clusterId = 1;
        String paramName = "PARAM";

        dbManagerMock.when(() -> KnDbManager.resolvePrimaryConnection(Mockito.any())).thenReturn(mockConn);
        Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenThrow(new RuntimeException("Unexpected"));

        Assertions.assertThrows(RuntimeException.class, () -> dao.retrieveMSSvcsCommonConfig(clusterId, paramName));
    }
}
