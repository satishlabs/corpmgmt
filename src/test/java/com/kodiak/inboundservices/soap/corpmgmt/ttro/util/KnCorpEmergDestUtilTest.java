/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpMcpttInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpGroupDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributes;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnGeneralUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.Connection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class KnCorpEmergDestUtilTest {

    private KnCorpEmergDestUtil util;
    private KnTTROCorpDAO mockCorpDAO;
    private KnTTROCorpMcpttInfoDAO mockMcpttDAO;

    @BeforeEach
    void setUp() {
        util = new KnCorpEmergDestUtil();
        mockCorpDAO = mock(KnTTROCorpDAO.class);
        mockMcpttDAO = mock(KnTTROCorpMcpttInfoDAO.class);
        setField(util, "KnTTROCorpDAO", mockCorpDAO);
        setField(util, "corpXdmDao", mockMcpttDAO);
    }

    // Helper for reflection field injection
    private void setField(Object target, String field, Object value) {
        try {
            var f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void populate_Success() {
        KnCorpResponseDTO dto = new KnCorpResponseDTO();
        KnCorpResponseDTO result = KnCorpEmergDestUtil.populate(dto);
        assertEquals("Success", result.getMessage());
        assertEquals("00000", result.getStatusCode());
    }

    @Test
    void populate_Error_KnException() {
        com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.ICorpResponseDTO dto = new KnCorpResponseDTO();
        KnException ex = new KnException("ERR", "msg");

        com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.ICorpResponseDTO result = KnCorpEmergDestUtil.populate(dto, ex);
        assertEquals("ERR", ((KnCorpResponseDTO) result).getStatusCode());
        assertEquals("msg", ((KnCorpResponseDTO) result).getMessage());
    }


    @Test
    void populate_Error_GenericException() {
        KnCorpResponseDTO dto = new KnCorpResponseDTO();
        Exception ex = new Exception("fail");
        KnCorpResponseDTO result = KnCorpEmergDestUtil.populate(dto, ex);
        assertEquals("BOEntity.KNEC-CM10001", result.getStatusCode());
        assertEquals("Internal Server Error", result.getMessage());
    }

    @Test
    void validateCorpAndGroupParams_Success_OwnedCorp() throws Exception {
        java.util.List<String> groupIds = java.util.List.of("101");
        String corpId = "202";
        String xdmsHome = "xdms";
        Connection conn = mock(Connection.class);

        KnCorpGroupDTO groupDTO = new KnCorpGroupDTO();
        groupDTO.setCorpId(Integer.parseInt(corpId));
        when(mockCorpDAO.ifGroupExistsForCorpId("101", corpId)).thenReturn(groupDTO);

        util.validateCorpAndGroupParams(groupIds, corpId, xdmsHome, conn);
        // No exception expected
    }

    @Test
    void validateCorpAndGroupParams_Success_SharedCorp() throws Exception {
        java.util.List<String> groupIds = java.util.List.of("101");
        String corpId = "202";
        String xdmsHome = "xdms";
        Connection conn = mock(Connection.class);

        KnCorpGroupDTO groupDTO = new KnCorpGroupDTO();
        groupDTO.setCorpId(999); // Not owned
        when(mockCorpDAO.ifGroupExistsForCorpId("101", corpId)).thenReturn(groupDTO);
        when(mockCorpDAO.sharedCorpCheck("101", corpId, "999")).thenReturn(true);

        util.validateCorpAndGroupParams(groupIds, corpId, xdmsHome, conn);
        // No exception expected
    }

    @Test
    void validateCorpAndGroupParams_Throws_KnCorpDelegationException() throws Exception {
        java.util.List<String> groupIds = java.util.List.of("101");
        String corpId = "202";
        String xdmsHome = "xdms";
        Connection conn = mock(Connection.class);

        KnCorpGroupDTO groupDTO = new KnCorpGroupDTO();
        groupDTO.setCorpId(999); // Not owned
        when(mockCorpDAO.ifGroupExistsForCorpId("101", corpId)).thenReturn(groupDTO);
        when(mockCorpDAO.sharedCorpCheck("101", corpId, "999")).thenReturn(false);

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class,
                () -> util.validateCorpAndGroupParams(groupIds, corpId, xdmsHome, conn));
        assertEquals("KNEC-WPT-WS-GROUP-DOES-NOT-EXIST", ex.getErrorCode());
    }

    @Test
    void getEmergDestAttributesForDestination_Success() throws Exception {
        String destination = "dest";
        String xdmsHome = "xdms";
        Connection conn = mock(Connection.class);

        java.util.List<com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributes> attrs = java.util.List.of(new KnSubsDestEmergencyAttributes());
        when(mockMcpttDAO.getEmergDestAttributesForDestination(destination)).thenReturn(attrs);

        java.util.Collection<com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsDestEmergencyAttributes> result = util.getEmergDestAttributesForDestination(destination, xdmsHome, conn);
        assertEquals(attrs, result);
    }

    @Test
    void getEmergDestAttributesForDestination_KnDAOException() throws Exception {
        String destination = "dest";
        String xdmsHome = "xdms";
        Connection conn = mock(Connection.class);

        KnDAOException daoEx = new KnDAOException("ERR", "msg");
        when(mockMcpttDAO.getEmergDestAttributesForDestination(destination)).thenThrow(daoEx);

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class,
                () -> util.getEmergDestAttributesForDestination(destination, xdmsHome, conn));
        assertEquals("ERR", ex.getErrorCode());
        assertEquals("msg", ex.getErrorMessage());
    }

    @Test
    void getBaseMdnByProfileMdns_Success() throws Exception {
        java.util.List<String> profileMdns = java.util.List.of("111", "222");
        String xdmsHome = "xdms";
        Connection conn = mock(Connection.class);

        try (MockedStatic<KnGeneralUtil> genUtil = Mockito.mockStatic(KnGeneralUtil.class)) {
            genUtil.when(() -> KnGeneralUtil.splitList(anyList(), anyInt()))
                    .thenReturn(java.util.List.of(profileMdns));
            when(mockCorpDAO.getBaseMdnByProfileMdns(profileMdns)).thenReturn(new java.util.HashSet<>(profileMdns));

            java.util.Set<String> result = util.getBaseMdnByProfileMdns(profileMdns, xdmsHome, conn);
            assertEquals(new java.util.HashSet<>(profileMdns), result);
        }
    }

    @Test
    void getBaseMdnByProfileMdns_KnDAOException() throws Exception {
        java.util.List<String> profileMdns = java.util.List.of("111", "222");
        String xdmsHome = "xdms";
        Connection conn = mock(Connection.class);

        try (MockedStatic<KnGeneralUtil> genUtil = Mockito.mockStatic(KnGeneralUtil.class)) {
            genUtil.when(() -> KnGeneralUtil.splitList(anyList(), anyInt()))
                    .thenReturn(java.util.List.of(profileMdns));
            KnDAOException daoEx = new KnDAOException("ERR", "msg");
            when(mockCorpDAO.getBaseMdnByProfileMdns(profileMdns)).thenThrow(daoEx);

            KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class,
                    () -> util.getBaseMdnByProfileMdns(profileMdns, xdmsHome, conn));
            assertEquals("ERR", ex.getErrorCode());
            assertEquals("msg", ex.getErrorMessage());
        }
    }
}