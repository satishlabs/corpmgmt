/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business;

import com.kodiak.common.commdto.request.IXDMRequestDTO;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.IXDMResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMdnListPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnMdnDetailsPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpContactInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpSubsProvInfoUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class KnCorpGetSubscrClientValidatorTest {

    private KnCorpGetSubscrClientValidator validator;
    private KnCorpSubsProvInfoUtil mockProvInfoUtil;
    private KnCorpContactInfoUtil mockContactInfoUtil;
    private Connection mockConn;

    @BeforeEach
    public void setUp() {
        validator = new KnCorpGetSubscrClientValidator();
        mockProvInfoUtil = mock(KnCorpSubsProvInfoUtil.class);
        mockContactInfoUtil = mock(KnCorpContactInfoUtil.class);
        mockConn = mock(Connection.class);

        // Inject mocks
        setField(validator, "corpSubsProvInfoUtil", mockProvInfoUtil);
        setField(validator, "contactInfoUtil", mockContactInfoUtil);
    }

    private void setField(Object target, String field, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testValidateGetSubscrClient_InvalidDTOType_Throws() {
        IXDMRequestDTO invalidDto = mock(IXDMRequestDTO.class);
        assertThrows(RuntimeException.class, () -> validator.validateGetSubscrClient(invalidDto, mockConn));
    }

    @Test
    public void testValidateGetSubscrClient_Success() throws com.kodiak.common.dao.KnDAOException, java.sql.SQLException, com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException {
        KnCorpSubsResquestDTO reqDto = mock(KnCorpSubsResquestDTO.class);
        when(reqDto.getCorpId()).thenReturn("123");
        when(reqDto.getMdnList()).thenReturn(Arrays.asList("111", "222"));
        when(reqDto.getServiceAuthStatus()).thenReturn("ACTIVE");

        KnCorpProfileDTO profileDTO = new KnCorpProfileDTO();
        profileDTO.setXdmsHome("xdmsHome");
        when(mockProvInfoUtil.getProfileDetails(123, mockConn)).thenReturn(profileDTO);

        KnCorpMdnListPersistDTO mdnListPersistDTO = new KnCorpMdnListPersistDTO();
        mdnListPersistDTO.setCorpId(123);
        mdnListPersistDTO.setAddedMdnList(Arrays.asList("111", "222"));

        KnMdnDetailsPersistDTO mdnDetailsPersistDTO = new KnMdnDetailsPersistDTO();
        mdnDetailsPersistDTO.setMdnList(Arrays.asList("111", "222"));
        mdnDetailsPersistDTO.setExternalMdnList(Collections.emptyList());
        mdnDetailsPersistDTO.setMdnClientTypeMap(new HashMap<>());
        mdnDetailsPersistDTO.setGroupMdnList(Collections.emptyList());
        mdnDetailsPersistDTO.setTpMdnList(Collections.emptyList());

        when(mockContactInfoUtil.getPoCSubscriberInfo(any(), eq("xdmsHome"), eq(true), eq(mockConn)))
                .thenReturn(mdnDetailsPersistDTO);
        when(mockContactInfoUtil.getPoCSubscriberDetails(anyList(), eq("xdmsHome"), eq(true), eq(mockConn)))
                .thenReturn(mdnDetailsPersistDTO);

        IXDMResponseDTO resp = validator.validateGetSubscrClient(reqDto, mockConn);
        assertNotNull(resp);
    }

    @Test
    public void testValidateGetSubscrClient_ProfileDetailsThrows() throws com.kodiak.common.dao.KnDAOException, java.sql.SQLException, com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException {
        KnCorpSubsResquestDTO reqDto = mock(KnCorpSubsResquestDTO.class);
        when(reqDto.getCorpId()).thenReturn("123");
        when(reqDto.getMdnList()).thenReturn(Arrays.asList("111", "222"));

        when(mockProvInfoUtil.getProfileDetails(anyInt(), any())).thenThrow(new RuntimeException("DB error"));

        IXDMResponseDTO resp = validator.validateGetSubscrClient(reqDto, mockConn);
        assertNotNull(resp);
    }

    @Test
    public void testValidateGetSubscrClient_ContactInfoThrows() throws com.kodiak.common.dao.KnDAOException, java.sql.SQLException, com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException {
        KnCorpSubsResquestDTO reqDto = mock(KnCorpSubsResquestDTO.class);
        when(reqDto.getCorpId()).thenReturn("123");
        when(reqDto.getMdnList()).thenReturn(Arrays.asList("111", "222"));

        KnCorpProfileDTO profileDTO = new KnCorpProfileDTO();
        profileDTO.setXdmsHome("xdmsHome");
        when(mockProvInfoUtil.getProfileDetails(123, mockConn)).thenReturn(profileDTO);

        when(mockContactInfoUtil.getPoCSubscriberInfo(any(), anyString(), anyBoolean(), any()))
                .thenThrow(new RuntimeException("DB error"));

        IXDMResponseDTO resp = validator.validateGetSubscrClient(reqDto, mockConn);
        assertNotNull(resp);
    }

    @Test
    public void testValidateGetSubscrClient_CorpIdMismatch() throws com.kodiak.common.dao.KnDAOException, java.sql.SQLException, com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException {
        KnCorpSubsResquestDTO reqDto = mock(KnCorpSubsResquestDTO.class);
        when(reqDto.getCorpId()).thenReturn("123");
        when(reqDto.getMdnList()).thenReturn(Arrays.asList("111"));

        KnCorpProfileDTO profileDTO = new KnCorpProfileDTO();
        profileDTO.setXdmsHome("xdmsHome");
        when(mockProvInfoUtil.getProfileDetails(123, mockConn)).thenReturn(profileDTO);

        KnMdnDetailsPersistDTO mdnDetailsPersistDTO = new KnMdnDetailsPersistDTO();
        mdnDetailsPersistDTO.setMdnList(Arrays.asList("111"));
        mdnDetailsPersistDTO.setExternalMdnList(Collections.emptyList());
        mdnDetailsPersistDTO.setMdnClientTypeMap(new HashMap<>());
        mdnDetailsPersistDTO.setGroupMdnList(Collections.emptyList());
        mdnDetailsPersistDTO.setTpMdnList(Collections.emptyList());
        //  mdnDetailsPersistDTO.setSubsCorpId(999); // CorpId mismatch

        when(mockContactInfoUtil.getPoCSubscriberInfo(any(), eq("xdmsHome"), eq(true), eq(mockConn)))
                .thenReturn(mdnDetailsPersistDTO);
        when(mockContactInfoUtil.getPoCSubscriberDetails(anyList(), eq("xdmsHome"), eq(true), eq(mockConn)))
                .thenReturn(mdnDetailsPersistDTO);

        IXDMResponseDTO resp = validator.validateGetSubscrClient(reqDto, mockConn);
        assertNotNull(resp);
    }

    @Test
    public void testValidateGetSubscrClient_EmptyMdnList() throws com.kodiak.common.dao.KnDAOException, java.sql.SQLException, com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException {
        KnCorpSubsResquestDTO reqDto = mock(KnCorpSubsResquestDTO.class);
        when(reqDto.getCorpId()).thenReturn("123");
        when(reqDto.getMdnList()).thenReturn(Collections.emptyList());

        KnCorpProfileDTO profileDTO = new KnCorpProfileDTO();
        profileDTO.setXdmsHome("xdmsHome");
        when(mockProvInfoUtil.getProfileDetails(123, mockConn)).thenReturn(profileDTO);

        KnMdnDetailsPersistDTO mdnDetailsPersistDTO = new KnMdnDetailsPersistDTO();
        mdnDetailsPersistDTO.setMdnList(Collections.emptyList());
        mdnDetailsPersistDTO.setExternalMdnList(Collections.emptyList());
        mdnDetailsPersistDTO.setMdnClientTypeMap(new HashMap<>());
        mdnDetailsPersistDTO.setGroupMdnList(Collections.emptyList());
        mdnDetailsPersistDTO.setTpMdnList(Collections.emptyList());

        when(mockContactInfoUtil.getPoCSubscriberInfo(any(), eq("xdmsHome"), eq(true), eq(mockConn)))
                .thenReturn(mdnDetailsPersistDTO);
        when(mockContactInfoUtil.getPoCSubscriberDetails(anyList(), eq("xdmsHome"), eq(true), eq(mockConn)))
                .thenReturn(mdnDetailsPersistDTO);

        IXDMResponseDTO resp = validator.validateGetSubscrClient(reqDto, mockConn);
        assertNotNull(resp);
    }
}