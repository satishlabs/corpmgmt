/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/

        package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.common.KnXDMDeviceAddlInfoDTO;
import com.kodiak.common.commdto.response.KnDeviceDetailsDTO;
import com.kodiak.common.commdto.response.KnXDMDeviceDetailsRespDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTRODeviceInfoDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KnCorpDeviceinfoUtilTest {

    private KnCorpDeviceinfoUtil util;
    private KnTTRODeviceInfoDAO ttroDeviceInfoDAO;
    private KnCorpDelegatorTTROUtil corpDelegatorTTROUtil;

    @BeforeEach
    void setUp() throws Exception {
        // Create mocks
        ttroDeviceInfoDAO = Mockito.mock(KnTTRODeviceInfoDAO.class);
        corpDelegatorTTROUtil = Mockito.mock(KnCorpDelegatorTTROUtil.class);

        // Create instance without calling constructor
        Constructor<?> objCons = Object.class.getDeclaredConstructor();
        objCons.setAccessible(true);
        util = (KnCorpDeviceinfoUtil) sun.reflect.ReflectionFactory
                .getReflectionFactory()
                .newConstructorForSerialization(KnCorpDeviceinfoUtil.class, objCons)
                .newInstance();

        // Inject mocks via reflection
        Field daoField = KnCorpDeviceinfoUtil.class.getDeclaredField("ttroDeviceInfoDAO");
        daoField.setAccessible(true);
        daoField.set(util, ttroDeviceInfoDAO);

        Field delegatorField = KnCorpDeviceinfoUtil.class.getDeclaredField("corpDelegatorTTROUtil");
        delegatorField.setAccessible(true);
        delegatorField.set(util, corpDelegatorTTROUtil);
    }

    @Test
    void testGetDeviceInfo_Success() throws Exception {
        KnXDMDeviceDetailsRespDTO mockResp = new KnXDMDeviceDetailsRespDTO();
        when(ttroDeviceInfoDAO.getDeviceInfo("corp1", "dev1")).thenReturn(mockResp);

        KnXDMDeviceDetailsRespDTO result = util.getDeviceInfo("corp1", "dev1");

        assertNotNull(result);
        verify(ttroDeviceInfoDAO).getDeviceInfo("corp1", "dev1");
    }

//    @Test
//    void testGetDeviceInfo_DAOException() throws Exception {
//        when(ttroDeviceInfoDAO.getDeviceInfo(anyString(), anyString()))
//                .thenThrow(new KnDAOException("DAO error"));
//
//        assertThrows(KnDAOException.class, () -> util.getDeviceInfo("corp1", "dev1"));
//    }

    @Test
    void testPopulateDecideDetailsResponse_DeviceFound() throws Exception {
        KnXDMDeviceDetailsRespDTO respDTO = new KnXDMDeviceDetailsRespDTO();
        respDTO.setResponseCode("00000");
        KnDeviceDetailsDTO deviceInfo = new KnDeviceDetailsDTO();
        deviceInfo.setDeviceId("dev1");
        respDTO.setDeviceInfo(deviceInfo);

        doNothing().when(corpDelegatorTTROUtil).populateXdmResp(any(), any());

        KnJsonDeviceInfoResponse result = util.populateDecideDetailsResponse(respDTO);

        assertNotNull(result);
        assertNotNull(result.getDeviceInfo());
        assertEquals("dev1", result.getDeviceInfo().getDeviceId());
    }

    @Test
    void testPopulateDecideDetailsResponse_DeviceNotFound() throws Exception {
        KnXDMDeviceDetailsRespDTO respDTO = new KnXDMDeviceDetailsRespDTO();
        respDTO.setResponseCode("00000");
        respDTO.setDeviceInfo(null);

        doNothing().when(corpDelegatorTTROUtil).populateXdmResp(any(), any());

        KnJsonDeviceInfoResponse result = util.populateDecideDetailsResponse(respDTO);

        assertNotNull(result);
        assertNull(result.getDeviceInfo().getDeviceId());
        assertEquals("Requested DeviceId Information not found", result.getMessage());
    }


    @Test
    void testPopulateDecideDetailsResponse_ExceptionInPopulateXdmResp() throws Exception {
        KnXDMDeviceDetailsRespDTO respDTO = new KnXDMDeviceDetailsRespDTO();
        respDTO.setResponseCode("00000");

        doThrow(new RuntimeException("Error in populateXdmResp"))
                .when(corpDelegatorTTROUtil).populateXdmResp(any(), any());

        KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class,
                () -> util.populateDecideDetailsResponse(respDTO));
        assertEquals("Error in populateXdmResp", ex.getErrorMessage());
    }
    @Test
    void testPopulateDecideDetailsResponse_DeviceNameAndSubscrMdnSet() throws Exception {
        KnXDMDeviceDetailsRespDTO respDTO = new KnXDMDeviceDetailsRespDTO();
        respDTO.setResponseCode("00000");
        KnDeviceDetailsDTO deviceInfo = new KnDeviceDetailsDTO();
        deviceInfo.setDeviceId("dev1");
        deviceInfo.setDeviceName("TestDevice");
        deviceInfo.setDeviceSubscrMdn("1234567890");
        respDTO.setDeviceInfo(deviceInfo);

        doNothing().when(corpDelegatorTTROUtil).populateXdmResp(any(), any());

        KnJsonDeviceInfoResponse result = util.populateDecideDetailsResponse(respDTO);

        assertNotNull(result);
        assertEquals("TestDevice", result.getDeviceInfo().getDeviceName());
        assertEquals("1234567890", result.getDeviceInfo().getDeviceSubscrMdn());
    }
    @Test
    void testPopulateDecideDetailsResponse_AllAddlInfoFieldsSet() throws Exception {
        KnXDMDeviceDetailsRespDTO respDTO = new KnXDMDeviceDetailsRespDTO();
        respDTO.setResponseCode("00000");
        KnDeviceDetailsDTO deviceInfo = new KnDeviceDetailsDTO();
        deviceInfo.setDeviceId("dev1");
        respDTO.setDeviceInfo(deviceInfo);

        KnXDMDeviceAddlInfoDTO addlInfo = new KnXDMDeviceAddlInfoDTO();
        addlInfo.setDeviceIMEI1("imei1");
        addlInfo.setDeviceIMEI2("imei2");
        addlInfo.setDeviceInfo("info");
        addlInfo.setDeviceSerialNo("serial123");
        addlInfo.setDeviceVersion("v1.0");
        respDTO.setDeviceAddlInfo(addlInfo);

        doNothing().when(corpDelegatorTTROUtil).populateXdmResp(any(), any());

        KnJsonDeviceInfoResponse result = util.populateDecideDetailsResponse(respDTO);

        assertNotNull(result);
        assertNotNull(result.getDeviceInfo().getDeviceAddlInfo());
        assertEquals("imei1", result.getDeviceInfo().getDeviceAddlInfo().getDeviceIMEI1());
        assertEquals("imei2", result.getDeviceInfo().getDeviceAddlInfo().getDeviceIMEI2());
        assertEquals("info", result.getDeviceInfo().getDeviceAddlInfo().getDeviceInfo());
        assertEquals("serial123", result.getDeviceInfo().getDeviceAddlInfo().getDeviceSerialNo());
        assertEquals("v1.0", result.getDeviceInfo().getDeviceAddlInfo().getDeviceVersion());
    }
}
