/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnOPSubsProfileInfoDTO;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.RECORDING_STATUS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class KnPOCSubscrAddlInfoDAOTest {

    private KnPOCSubscrAddlInfoDAO dao;
    private Connection mockConn;
    private PreparedStatement mockStmt;
    private ResultSet mockRs;

    @BeforeEach
    public void setUp() {
        dao = new KnPOCSubscrAddlInfoDAO();
        mockConn = mock(Connection.class);
        mockStmt = mock(PreparedStatement.class);
        mockRs = mock(ResultSet.class);
    }

    @Test
    public void testGetSubscrClientSettings_SuccessWithRecordingStatus() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(null)).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(true);
            when(mockRs.getObject(RECORDING_STATUS)).thenReturn("1");
            when(mockRs.getString(RECORDING_STATUS)).thenReturn("1");

            KnOPSubsProfileInfoDTO dto = dao.getSubscrClientSettings("1234567890");
            assertNotNull(dto);
            assertEquals(1, dto.getRecordingStatus());
            verify(mockStmt).setString(1, "1234567890");
        }
    }

    @Test
    public void testGetSubscrClientSettings_SuccessWithNullRecordingStatus() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(null)).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(true);
            when(mockRs.getObject(RECORDING_STATUS)).thenReturn(null);

            KnOPSubsProfileInfoDTO dto = dao.getSubscrClientSettings("1234567890");
            assertNotNull(dto);
            assertEquals(null, dto.getRecordingStatus()); // expect null, not 0
        }
    }

    @Test
    public void testGetSubscrClientSettings_NoResult() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(null)).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenReturn(mockStmt);
            when(mockStmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(false);

            KnOPSubsProfileInfoDTO dto = dao.getSubscrClientSettings("1234567890");
            assertNotNull(dto);
            assertEquals(null, dto.getRecordingStatus()); // expect null, not 0
        }
    }


    @Test
    public void testGetSubscrClientSettings_Exception() throws Exception {
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class);
             MockedStatic<KnXDMConfigLoader> configLoaderMock = Mockito.mockStatic(KnXDMConfigLoader.class)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(null)).thenReturn(mockConn);
            when(mockConn.prepareStatement(anyString())).thenThrow(new RuntimeException("DB error"));
            dbUtilMock.when(() -> KnDbUtil.processException(any(), anyString(), anyString(), anyString(), anyString()))
                    .thenReturn(new KnDAOException("DAO.ERROR", "Processed Exception"));
            configLoaderMock.when(KnXDMConfigLoader::getPoCPTTServerId).thenReturn("serverId");

            assertThrows(KnDAOException.class, () -> dao.getSubscrClientSettings("1234567890"));
        }
    }
}
