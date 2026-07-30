/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.response.KnXDMSubsProfileRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnIPSubsProvInfoDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class KnSubsProvUtilTest {

    private KnSubsProvUtil util;
    private KnProvInfoUtil mockProvInfoUtil;
    private Connection mockConn;

    @BeforeEach
    public void setUp() throws Exception {
        util = new KnSubsProvUtil();
        mockProvInfoUtil = mock(KnProvInfoUtil.class);
        mockConn = mock(Connection.class);

        // Inject mockProvInfoUtil into util
        java.lang.reflect.Field f = util.getClass().getDeclaredField("provInfoUtil");
        f.setAccessible(true);
        f.set(util, mockProvInfoUtil);
    }

    @Test
    public void testGetSubscrClientSettings_Success() throws Exception {
        KnIPSubsProvInfoDTO dto = mock(KnIPSubsProvInfoDTO.class);
        String mdn = "9876543210";
        KnXDMSubsProfileRespDTO respDTO = new KnXDMSubsProfileRespDTO();
        respDTO.setMdn(mdn);

        when(dto.getMdn()).thenReturn(mdn);
        when(mockProvInfoUtil.getSubscrClientSettings(mdn, mockConn)).thenReturn(respDTO);

        KnXDMSubsProfileRespDTO result = util.getSubscrClientSettings(dto, mockConn);

        assertEquals(respDTO, result);
    }

    @Test
    public void testGetSubscrClientSettings_NullMdn() throws Exception {
        KnIPSubsProvInfoDTO dto = mock(KnIPSubsProvInfoDTO.class);
        when(dto.getMdn()).thenReturn(null);

        KnXDMSubsProfileRespDTO result = util.getSubscrClientSettings(dto, mockConn);

        assertNull(result);
    }

    @Test
    public void testGetSubscrClientSettings_EmptyMdn() throws Exception {
        KnIPSubsProvInfoDTO dto = mock(KnIPSubsProvInfoDTO.class);
        when(dto.getMdn()).thenReturn("");

        KnXDMSubsProfileRespDTO result = util.getSubscrClientSettings(dto, mockConn);

        assertNull(result);
    }

    @Test
    public void testGetSubscrClientSettings_ProvInfoUtilThrowsException() throws Exception {
        KnIPSubsProvInfoDTO dto = mock(KnIPSubsProvInfoDTO.class);
        String mdn = "9876543210";
        when(dto.getMdn()).thenReturn(mdn);
        when(mockProvInfoUtil.getSubscrClientSettings(mdn, mockConn)).thenThrow(new RuntimeException("DB error"));

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class,
                () -> util.getSubscrClientSettings(dto, mockConn));
        assertEquals("KNEC-WPT-WS-INTERNAL_SERVER_ERROR", ex.getErrorCode());
    }
}
