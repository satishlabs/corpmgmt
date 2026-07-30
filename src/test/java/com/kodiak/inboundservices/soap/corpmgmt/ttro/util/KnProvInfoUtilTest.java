/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.response.KnXDMSubsProfileRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnPOCSubscrAddlInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnOPSubsProfileInfoDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class KnProvInfoUtilTest {

    private KnProvInfoUtil util;
    private KnPOCSubscrAddlInfoDAO mockDao;
    private Connection mockConn;

    @BeforeEach
    public void setUp() {
        util = new KnProvInfoUtil();
        mockDao = mock(KnPOCSubscrAddlInfoDAO.class);
        mockConn = mock(Connection.class);

        // Inject mockDao into util
        try {
            java.lang.reflect.Field f = util.getClass().getDeclaredField("provXDMServerDAO");
            f.setAccessible(true);
            f.set(util, mockDao);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testGetSubscrClientSettings_SuccessWithRecordingStatus() throws Exception {
        String mdn = "9876543210";
        KnOPSubsProfileInfoDTO dto = new KnOPSubsProfileInfoDTO();
        dto.setRecordingStatus(1);

        doNothing().when(mockDao).setConnections(null, mockConn);
        when(mockDao.getSubscrClientSettings(mdn)).thenReturn(dto);

        KnXDMSubsProfileRespDTO resp = util.getSubscrClientSettings(mdn, mockConn);

        assertNotNull(resp);
        assertEquals(mdn, resp.getMdn());
        assertEquals(1, resp.getRecordingStatus());
        verify(mockDao).setConnections(null, mockConn);
        verify(mockDao).getSubscrClientSettings(mdn);
    }

    @Test
    public void testGetSubscrClientSettings_SuccessWithNullRecordingStatus() throws Exception {
        String mdn = "9876543210";
        KnOPSubsProfileInfoDTO dto = new KnOPSubsProfileInfoDTO();
        dto.setRecordingStatus(null);

        doNothing().when(mockDao).setConnections(null, mockConn);
        when(mockDao.getSubscrClientSettings(mdn)).thenReturn(dto);

        KnXDMSubsProfileRespDTO resp = util.getSubscrClientSettings(mdn, mockConn);

        assertNotNull(resp);
        assertEquals(mdn, resp.getMdn());
        assertEquals(null, resp.getRecordingStatus());
    }

    @Test
    public void testGetSubscrClientSettings_DaoThrowsException() throws Exception {
        String mdn = "9876543210";
        doNothing().when(mockDao).setConnections(null, mockConn);
        when(mockDao.getSubscrClientSettings(mdn)).thenThrow(new RuntimeException("DB error"));

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class,
                () -> util.getSubscrClientSettings(mdn, mockConn));
        assertEquals("KNEC-WPT-WS-INTERNAL_SERVER_ERROR", ex.getErrorCode());
        //   assertEquals("DB error", ex.getMessage());
    }


    @Test
    public void testGetSubscrClientSettings_NullMdn() throws Exception {
        String mdn = null;
        KnOPSubsProfileInfoDTO dto = new KnOPSubsProfileInfoDTO();
        dto.setRecordingStatus(2);

        doNothing().when(mockDao).setConnections(null, mockConn);
        when(mockDao.getSubscrClientSettings(mdn)).thenReturn(dto);

        KnXDMSubsProfileRespDTO resp = util.getSubscrClientSettings(mdn, mockConn);

        assertNotNull(resp);
        assertEquals(null, resp.getMdn());
        assertEquals(2, resp.getRecordingStatus());
    }
}