/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.dto.intf.IPersistenceDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMdnListPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnMdnDetailsPersistDTO;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import java.util.List;
import java.util.Arrays;
import java.util.Collections;
import java.util.Collection;
import java.util.ArrayList;

public class KnXDMSubscriberInfoDAOTest {

    private KnXDMSubscriberInfoDAO dao;
    private Connection mockConn;
    private PreparedStatement mockPstmt;
    private Statement mockStmt;
    private ResultSet mockRs;

    @BeforeEach
    public void setUp() {
        dao = new KnXDMSubscriberInfoDAO();
        mockConn = mock(Connection.class);
        mockPstmt = mock(PreparedStatement.class);
        mockStmt = mock(Statement.class);
        mockRs = mock(ResultSet.class);
    }

    @Test
    public void testGetGroupMdnInList_Success() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockPstmt);
            when(mockPstmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(true, false);
            when(mockRs.getString(1)).thenReturn("1234567890");

            List<String> mdnList = Arrays.asList("1234567890");
            List<String> result = dao.getGroupMdnInList(mdnList, 1, true);
            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("1234567890", result.get(0));
        }
    }

    @Test
    public void testGetGroupMdnInList_EmptyInput() throws Exception {
        List<String> result = dao.getGroupMdnInList(Collections.emptyList(), 1, true);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetGroupMdnInList_SQLException() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("DB error"));
            dbUtilMock.when(() -> KnDbUtil.processException(any(), anyString(), any(), any(), anyString()))
                    .thenReturn(new KnDAOException("DAO.ERROR", "Processed Exception"));

            List<String> mdnList = Arrays.asList("1234567890");
            assertThrows(KnDAOException.class, () -> dao.getGroupMdnInList(mdnList, 1, true));
        }
    }

    @Test
    public void testGetPoCSubscribersInfo_Success() throws Exception {
        KnCorpMdnListPersistDTO dto = mock(KnCorpMdnListPersistDTO.class, withSettings().extraInterfaces(IPersistenceDTO.class));
        Collection<KnCorpSubscriberDTO> mockList = new ArrayList<>();
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            KnXDMSubscriberInfoDAO spyDao = Mockito.spy(dao);
            doReturn(mockList).when(spyDao).selectPocSubscriberInfo(any());
            Collection<KnCorpSubscriberDTO> result = spyDao.getPoCSubscribersInfo(dto);
            assertNotNull(result);
        }
    }

    @Test
    public void testSelectPocSubscriberInfo_Success() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConn);
            KnCorpMdnListPersistDTO dto = mock(KnCorpMdnListPersistDTO.class, withSettings().extraInterfaces(IPersistenceDTO.class));
            when(dto.getCorpId()).thenReturn(1);
            when(dto.getAddedMdnList()).thenReturn(Arrays.asList("1234567890"));
            when(mockConn.createStatement()).thenReturn(mockStmt);
            when(mockStmt.executeQuery(anyString())).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(false);

            Collection<KnCorpSubscriberDTO> result = dao.selectPocSubscriberInfo((IPersistenceDTO) dto);
            assertNotNull(result);
        }
    }


    @Test
    public void testSelectPocSubscriberInfo_Exception() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConn);
            KnCorpMdnListPersistDTO dto = mock(KnCorpMdnListPersistDTO.class, withSettings().extraInterfaces(IPersistenceDTO.class));
            when(dto.getCorpId()).thenReturn(1);
            when(dto.getAddedMdnList()).thenReturn(Arrays.asList("1234567890"));
            when(mockConn.createStatement()).thenThrow(new SQLException("DB error"));
            dbUtilMock.when(() -> KnDbUtil.processException(any(), anyString(), any(), any(), anyString()))
                    .thenReturn(new KnDAOException("DAO.ERROR", "Processed Exception"));

            assertThrows(KnDAOException.class, () -> dao.selectPocSubscriberInfo((IPersistenceDTO) dto));
        }
    }

    @Test
    public void testGetMappedSubscriptionType_AllBranches() {
        assertEquals(0, KnXDMSubscriberInfoDAO.getMappedSubscriptionType(1, 0));
        assertEquals(1, KnXDMSubscriberInfoDAO.getMappedSubscriptionType(0, 1));
        assertEquals(2, KnXDMSubscriberInfoDAO.getMappedSubscriptionType(1, 1));
        assertEquals(0, KnXDMSubscriberInfoDAO.getMappedSubscriptionType(0, 0));
    }

    @Test
    public void testGetPoCSubscribersDetails_Success() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockPstmt);
            when(mockPstmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(true, false);
            when(mockRs.getString(2)).thenReturn("1234567890");
            when(mockRs.getInt(6)).thenReturn(8);

            List<String> mdnList = Arrays.asList("1234567890");
            KnMdnDetailsPersistDTO result = dao.getPoCSubscribersDetails(mdnList, true);
            assertNotNull(result);
            assertTrue(result.getMdnClientTypeMap().containsKey("1234567890"));
        }
    }

    @Test
    public void testGetPoCSubscribersDetails_Exception() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenThrow(new SQLException("DB error"));
            dbUtilMock.when(() -> KnDbUtil.processException(any(), anyString(), any(), any(), anyString()))
                    .thenReturn(new KnDAOException("DAO.ERROR", "Processed Exception"));

            List<String> mdnList = Arrays.asList("1234567890");
            assertThrows(KnDAOException.class, () -> dao.getPoCSubscribersDetails(mdnList, true));
        }
    }
}
