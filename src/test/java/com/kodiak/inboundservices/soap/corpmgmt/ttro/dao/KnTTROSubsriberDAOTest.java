/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributesDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsEmergencyAttributesDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnSqlQuery;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@ExtendWith(value = MockitoExtension.class)
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
class KnTTROSubsriberDAOTest{

    private KnTTROSubscriberInfoDAO dao;
    private Connection mockConnection;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;

    // Static mocks
    private static MockedStatic<KnDbManager> dbManagerMock;
    private static MockedStatic<KnDbUtil> dbUtilMock;

    @BeforeAll
    static void setupStaticMocks() {
        dbManagerMock = Mockito.mockStatic(KnDbManager.class);
        dbUtilMock = Mockito.mockStatic(KnDbUtil.class);
        // If KnSqlQuery.SUBS_INFO_QUERY and SUBSCRIBER_INFO are static, mock as needed
    }

    @AfterAll
    static void closeStaticMocks() {
        dbManagerMock.close();
        dbUtilMock.close();
        // Close other static mocks if created
    }

    @BeforeEach
    void setup() {
        dao = new KnTTROSubscriberInfoDAO();
        mockConnection = Mockito.mock(Connection.class);
        mockPreparedStatement = Mockito.mock(PreparedStatement.class);
        mockResultSet = Mockito.mock(ResultSet.class);
    }

    @Test
    @DisplayName("getSubsDestEmergencyAttributes returns list on success")
    @Order(1)
    void testGetSubsDestEmergencyAttributes_Success() throws Exception {
        String mdn = "1234567890";

        dbManagerMock.when(()->KnDbManager.resolveSecondaryConnection(Mockito.eq(mockConnection))).thenReturn(mockConnection);
        dao.setConnections(null, mockConnection);
        Mockito.when(mockConnection.prepareStatement(Mockito.anyString())).thenReturn(mockPreparedStatement);
        Mockito.when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

        // Simulate one row
        Mockito.when(mockResultSet.next()).thenReturn(true, false);
        Mockito.when(mockResultSet.getString(KnSqlQuery.SUBS_INFO_QUERY.SUBS_INFO_QUERY_COLUMNS.MDN.getParam())).thenReturn("MDN-1");
        Mockito.when(mockResultSet.getString(KnSqlQuery.SUBS_INFO_QUERY.SUBS_INFO_QUERY_COLUMNS.EMERG_DES_TTYPE.getParam())).thenReturn("1234");
        Mockito.when(mockResultSet.getString(KnSqlQuery.SUBS_INFO_QUERY.SUBS_INFO_QUERY_COLUMNS.EMERG_DEST.getParam())).thenReturn("1234");
        Mockito.when(mockResultSet.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_INFO_QUERY_COLUMNS.EMERG_DEST_PRIORITY.getParam())).thenReturn(1);

        // Mock static query
        List<KnSubsDestEmergencyAttributesDTO> result = dao.getSubsDestEmergencyAttributes(mdn);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("1234", result.get(0).getEmergDest());
        Assertions.assertEquals(1, result.get(0).getEmergDestPriority());
    }

    @Test
    @DisplayName("getSubsDestEmergencyAttributes returns empty list if no rows")
    @Order(2)
    void testGetSubsDestEmergencyAttributes_Empty() throws Exception {
        String mdn = "1234567890";
        dbManagerMock.when(()->KnDbManager.resolveSecondaryConnection(Mockito.eq(mockConnection))).thenReturn(mockConnection);
        dao.setConnections(null, mockConnection);
        Mockito.when(mockConnection.prepareStatement(Mockito.anyString())).thenReturn(mockPreparedStatement);
        Mockito.when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

        Mockito.when(mockResultSet.next()).thenReturn(false);

        // DAO no longer throws when result is empty - it returns an empty list and logs a warning.
        List<KnSubsDestEmergencyAttributesDTO> result = dao.getSubsDestEmergencyAttributes(mdn);
        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("getSubsDestEmergencyAttributes throws KnDAOException on DAO error")
    @Order(3)
    void testGetSubsDestEmergencyAttributes_KnDAOException() {
        String mdn = "1234567890";
        dbManagerMock.when(()->KnDbManager.resolveSecondaryConnection(Mockito.eq(mockConnection))).thenThrow(new KnConnectionException("Internal Error","DAO error",null));
        dao.setConnections(null, mockConnection);
        Assertions.assertThrows(KnConnectionException.class, () -> dao.getSubsDestEmergencyAttributes(mdn));

    }

    @Test
    @DisplayName("getSubsDestEmergencyAttributes throws SQLException on SQL error")
    @Order(4)
    void testGetSubsDestEmergencyAttributes_SQLException() throws Exception {
        String mdn = "1234567890";
        dbManagerMock.when(()->KnDbManager.resolveSecondaryConnection(Mockito.eq(mockConnection))).thenReturn(mockConnection);
        dao.setConnections(null, mockConnection);
        Mockito.when(mockConnection.prepareStatement(Mockito.anyString())).thenThrow(new SQLException("SQL error"));
        Assertions.assertThrows(SQLException.class, () -> dao.getSubsDestEmergencyAttributes(mdn));

    }

    @Test
    @DisplayName("getSubsEmergencyAttributes - Success")
    @Order(6)
    void testGetSubsEmergencyAttributes_Success() throws Exception {
        String mdn = "1234567890";
        int corpId = 1;

        dbManagerMock.when(()->KnDbManager.resolveSecondaryConnection(Mockito.eq(mockConnection))).thenReturn(mockConnection);
        dao.setConnections(null, mockConnection);
        Mockito.when(mockConnection.prepareStatement(Mockito.anyString())).thenReturn(mockPreparedStatement);
        Mockito.when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        Mockito.when(mockResultSet.next()).thenReturn(true);
        Mockito.when(mockResultSet.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_CALL_TYPE.getParam())).thenReturn(123);
        Mockito.when(mockResultSet.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_CANCEL_PERMISSION.getParam())).thenReturn(101);
        Mockito.when(mockResultSet.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_LMR_BEHAVIOUR.getParam())).thenReturn(1);
        Mockito.when(mockResultSet.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_INITIATE_PERMISSION.getParam())).thenReturn(0);
        Mockito.when(mockResultSet.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_DEST_TYPE.getParam())).thenReturn(1);
        Mockito.when(mockResultSet.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_ORIGIN_INDICATOR_BITSET.getParam())).thenReturn(1);
        Mockito.when(mockResultSet.getInt(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_RECV_INDICATOR_BITSET.getParam())).thenReturn(0);
        Mockito.when(mockResultSet.getString(KnSqlQuery.SUBS_INFO_QUERY.SUBS_ADD_INFO_QUERY_COLUMNS.EMERG_CONF_TIME.getParam())).thenReturn("01-12-2025 10:30:00");

        KnSubsEmergencyAttributesDTO result = dao.getSubsEmergencyAttributes(mdn, corpId);
        Assertions.assertNotNull(result);
    }

    @Test
    @DisplayName("getSubsEmergencyAttributes - No Record Found")
    @Order(7)
    void testGetSubsEmergencyAttributes_NoRecord() throws Exception {
        String mdn = "notfound";
        int corpId = 2;

        dbManagerMock.when(()->KnDbManager.resolveSecondaryConnection(Mockito.eq(mockConnection))).thenReturn(mockConnection);
        dao.setConnections(null,mockConnection);
        Mockito.when(mockConnection.prepareStatement(Mockito.anyString())).thenReturn(mockPreparedStatement);
        Mockito.when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        Mockito.when(mockResultSet.next()).thenReturn(false);

        KnSubsEmergencyAttributesDTO result = dao.getSubsEmergencyAttributes(mdn, corpId);
        Assertions.assertNull(result);
    }

    @Test
    @DisplayName("getSubsEmergencyAttributes - SQLException")
    @Order(8)
    void testGetSubsEmergencyAttributes_SQLException() throws Exception {
        String mdn = "sqlerror";
        int corpId = 3;

        dbManagerMock.when(()->KnDbManager.resolveSecondaryConnection(Mockito.eq(mockConnection))).thenReturn(mockConnection);
        dao.setConnections(null, mockConnection);
        Mockito.when(mockConnection.prepareStatement(Mockito.anyString())).thenThrow(new SQLException("SQL error"));

        Assertions.assertThrows(SQLException.class, () -> dao.getSubsEmergencyAttributes(mdn, corpId));
    }

    @Test
    @DisplayName("getSubsEmergencyAttributes - KnConnectionException")
    @Order(9)
    void testGetSubsEmergencyAttributes_KnConnectionException() {
        String mdn = "connerror";
        int corpId = 4;

        dbManagerMock.when(()->KnDbManager.resolveSecondaryConnection(Mockito.eq(mockConnection))).thenThrow(new KnConnectionException("Connection error","Connection error",null));
        dao.setConnections(null,mockConnection);
        Assertions.assertThrows(KnConnectionException.class, () -> dao.getSubsEmergencyAttributes(mdn, corpId));
    }
}
