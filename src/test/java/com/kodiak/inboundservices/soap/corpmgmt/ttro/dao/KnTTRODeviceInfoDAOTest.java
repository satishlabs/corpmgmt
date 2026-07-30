/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.kodiak.common.commdto.response.KnXDMDeviceDetailsRespDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

class KnTTRODeviceInfoDAOTest {

    @InjectMocks
    private KnTTRODeviceInfoDAO dao;

    @Mock
    private Connection primaryConnection;

    @Mock
    private Connection secondaryConnection;

    @Mock
    private PreparedStatement mockPstmt;

    @Mock
    private PreparedStatement mockPstmtAddl;

    @Mock
    private ResultSet mockRs;

    @Mock
    private ResultSet mockRsAdd;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dao.setConnections(primaryConnection, secondaryConnection);
    }

    @Test
    void testGetDeviceInfo_Success() throws Exception {
        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(secondaryConnection);

            when(secondaryConnection.prepareStatement(anyString())).thenReturn(mockPstmt, mockPstmtAddl);

            when(mockPstmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(true, false);
            when(mockRs.getString(1)).thenReturn("deviceId1");
            when(mockRs.getInt(8)).thenReturn(1);
            when(mockRs.getString("DEVICE_NAME")).thenReturn("DeviceName");
            when(mockRs.getBytes("DEVICE_NAME")).thenReturn("DeviceName".getBytes());
            when(mockRs.getString("DEVICE_SUBSCR_MDN")).thenReturn("12345");
            when(mockRs.getString("DEVICEID")).thenReturn("deviceId1");
            when(mockRs.getString(16)).thenReturn("subscriberFs2");

            when(mockPstmtAddl.executeQuery()).thenReturn(mockRsAdd);
            when(mockRsAdd.next()).thenReturn(true);
            when(mockRsAdd.getString(2)).thenReturn("serialNo");
            when(mockRsAdd.getString(3)).thenReturn("imei1");
            when(mockRsAdd.getString(4)).thenReturn("imei2");
            when(mockRsAdd.getString(5)).thenReturn("version");
            when(mockRsAdd.getString(6)).thenReturn("addlInfo");
            when(mockRsAdd.getBytes(6)).thenReturn("addlInfo".getBytes());

            KnXDMDeviceDetailsRespDTO result = dao.getDeviceInfo("94", "99911223344");

            assertNotNull(result);
            assertNotNull(result.getDeviceInfo());
            assertEquals("deviceId1", result.getDeviceInfo().getDeviceId());
            assertNotNull(result.getDeviceAddlInfo());
            assertEquals("serialNo", result.getDeviceAddlInfo().getDeviceSerialNo());
        }
    }

    @Test
    void testGetDeviceInfo_NoDeviceFound() throws Exception {
        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(secondaryConnection);

            when(secondaryConnection.prepareStatement(anyString())).thenReturn(mockPstmt);
            when(mockPstmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(false);

            KnXDMDeviceDetailsRespDTO result = dao.getDeviceInfo("94", "99911223344");

            assertNotNull(result);
            assertNull(result.getDeviceInfo());
            assertNull(result.getDeviceAddlInfo());
        }
    }

    // Uncomment and adjust this test if you want to test exception handling
    /*
    @Test
    void testGetDeviceInfo_Exception() throws Exception {
        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtil = mockStatic(KnDbUtil.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(secondaryConnection);

            when(secondaryConnection.prepareStatement(anyString())).thenThrow(new SQLException("DB error"));
            dbUtil.when(() -> KnDbUtil.processException(any(), anyString(), anyString(), anyString(), anyString()))
                    .thenReturn(new KnDAOException("DAO error"));

            assertThrows(KnDAOException.class, () -> dao.getDeviceInfo("94", "99911223344"));
        }
    }
    */

    @Test
    void testGetDeviceInfo_DeviceFoundButNoAddlInfo() throws Exception {
        try (MockedStatic<KnDbManager> dbManager = mockStatic(KnDbManager.class)) {
            dbManager.when(() -> KnDbManager.resolveSecondaryConnection(any())).thenReturn(secondaryConnection);

            when(secondaryConnection.prepareStatement(anyString())).thenReturn(mockPstmt, mockPstmtAddl);

            when(mockPstmt.executeQuery()).thenReturn(mockRs);
            when(mockRs.next()).thenReturn(true, false);
            when(mockRs.getString(1)).thenReturn("deviceId1");
            // ... other mockRs stubs as needed

            when(mockPstmtAddl.executeQuery()).thenReturn(mockRsAdd);
            when(mockRsAdd.next()).thenReturn(false);

            KnXDMDeviceDetailsRespDTO result = dao.getDeviceInfo("94", "99911223344");

            assertNotNull(result);
            assertNotNull(result.getDeviceInfo());
            assertNull(result.getDeviceAddlInfo());
        }
    }
}