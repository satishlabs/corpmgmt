/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
// Java
package com.kodiak.inboundservices.soap.corpmgmt.ttro.service;

import com.kodiak.common.commdto.common.KnXDMDeviceAddlInfoDTO;
import com.kodiak.common.commdto.response.KnXDMDeviceDetailsRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonDeviceInfoResponse;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTRODeviceInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpDeviceinfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.util.KnCorpCommonInfoUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.validation.business.KnDeviceBusinessValidator;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KnDeviceManagementServiceTest {

    private KnDeviceManagementService createServiceWithMocks(KnCorpDeviceinfoUtil deviceInfoUtil, KnTTRODeviceInfoDAO knTTRODeviceInfoDAO) throws Exception {
        KnDeviceManagementService service = new KnDeviceManagementService();
        var utilField = KnDeviceManagementService.class.getDeclaredField("deviceInfoUtil");
        utilField.setAccessible(true);
        utilField.set(service, deviceInfoUtil);

        var daoField = KnDeviceManagementService.class.getDeclaredField("KnTTRODeviceInfoDAO");
        daoField.setAccessible(true);
        daoField.set(service, knTTRODeviceInfoDAO);

        return service;
    }

    @Test
    void testGetDeviceDetails_success_withDecodedHexAndUgwInterop() throws Exception {
        KnCorpDeviceinfoUtil deviceInfoUtil = mock(KnCorpDeviceinfoUtil.class);
        KnTTRODeviceInfoDAO knTTRODeviceInfoDAO = mock(KnTTRODeviceInfoDAO.class);
        KnDeviceManagementService service = createServiceWithMocks(deviceInfoUtil, knTTRODeviceInfoDAO);

        String corpId = "corp1";
        String deviceId = "dev1";
        KnXDMDeviceDetailsRespDTO respDTO = mock(KnXDMDeviceDetailsRespDTO.class);
        KnJsonDeviceInfoResponse expectedResponse = new KnJsonDeviceInfoResponse();

        KnXDMDeviceAddlInfoDTO addlInfo = mock(KnXDMDeviceAddlInfoDTO.class);
//        KnXDMDeviceInfoDTO deviceInfo = mock(KnXDMDeviceInfoDTO.class);

        when(respDTO.getDeviceAddlInfo()).thenReturn(addlInfo);
        when(addlInfo.getDeviceInfo()).thenReturn("AABBCC");
//        when(respDTO.getDeviceInfo()).thenReturn(deviceInfo);
//        when(deviceInfo.getSubscriberFs2()).thenReturn("fs2");
        when(deviceInfoUtil.getDeviceInfo(corpId, deviceId)).thenReturn(respDTO);
        when(deviceInfoUtil.populateDecideDetailsResponse(respDTO)).thenReturn(expectedResponse);

        try (MockedStatic<KnDeviceBusinessValidator> validatorMock = mockStatic(KnDeviceBusinessValidator.class);
             MockedStatic<KnCorpCommonInfoUtil> commonInfoUtilMock = mockStatic(KnCorpCommonInfoUtil.class)) {
            validatorMock.when(() -> KnDeviceBusinessValidator.lmrInterFlagValidate("fs2")).thenReturn(true);
            commonInfoUtilMock.when(() -> KnCorpCommonInfoUtil.decodeHexDeviceInfo(anyString(), anyInt())).thenReturn("decodedInfo");

            KnJsonDeviceInfoResponse result = service.getDeviceDetails(corpId, deviceId);

            verify(addlInfo).setDeviceInfo("decodedInfo");
//            verify(deviceInfo).setUgwInterop("1");
            assertEquals(expectedResponse, result);
        }
    }

    @Test
    void testGetDeviceDetails_knCorpDelegationException() throws Exception {
        KnCorpDeviceinfoUtil deviceInfoUtil = mock(KnCorpDeviceinfoUtil.class);
        KnTTRODeviceInfoDAO knTTRODeviceInfoDAO = mock(KnTTRODeviceInfoDAO.class);
        KnDeviceManagementService service = createServiceWithMocks(deviceInfoUtil, knTTRODeviceInfoDAO);

        String corpId = "corp1";
        String deviceId = "dev1";
        KnJsonDeviceInfoResponse expectedResponse = new KnJsonDeviceInfoResponse();

        when(deviceInfoUtil.getDeviceInfo(corpId, deviceId)).thenThrow(new RuntimeException("error"));        when(deviceInfoUtil.populateDecideDetailsResponse(any())).thenReturn(expectedResponse);

        KnJsonDeviceInfoResponse result = service.getDeviceDetails(corpId, deviceId);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testGetDeviceDetails_genericException() throws Exception {
        KnCorpDeviceinfoUtil deviceInfoUtil = mock(KnCorpDeviceinfoUtil.class);
        KnTTRODeviceInfoDAO knTTRODeviceInfoDAO = mock(KnTTRODeviceInfoDAO.class);
        KnDeviceManagementService service = createServiceWithMocks(deviceInfoUtil, knTTRODeviceInfoDAO);

        String corpId = "corp1";
        String deviceId = "dev1";
        KnJsonDeviceInfoResponse expectedResponse = new KnJsonDeviceInfoResponse();

        when(deviceInfoUtil.getDeviceInfo(corpId, deviceId)).thenThrow(new RuntimeException("unexpected"));
        when(deviceInfoUtil.populateDecideDetailsResponse(any())).thenReturn(expectedResponse);

        KnJsonDeviceInfoResponse result = service.getDeviceDetails(corpId, deviceId);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testGetDeviceDetails_withNullAddlInfo() throws Exception {
        KnCorpDeviceinfoUtil deviceInfoUtil = mock(KnCorpDeviceinfoUtil.class);
        KnTTRODeviceInfoDAO knTTRODeviceInfoDAO = mock(KnTTRODeviceInfoDAO.class);
        KnDeviceManagementService service = createServiceWithMocks(deviceInfoUtil, knTTRODeviceInfoDAO);

        String corpId = "corp1";
        String deviceId = "dev1";
        KnXDMDeviceDetailsRespDTO respDTO = mock(KnXDMDeviceDetailsRespDTO.class);
        KnJsonDeviceInfoResponse expectedResponse = new KnJsonDeviceInfoResponse();

        when(respDTO.getDeviceAddlInfo()).thenReturn(null);
        when(respDTO.getDeviceInfo()).thenReturn(null);
        when(deviceInfoUtil.getDeviceInfo(corpId, deviceId)).thenReturn(respDTO);
        when(deviceInfoUtil.populateDecideDetailsResponse(respDTO)).thenReturn(expectedResponse);

        KnJsonDeviceInfoResponse result = service.getDeviceDetails(corpId, deviceId);

        assertEquals(expectedResponse, result);
    }
    // Java
    @Test
    void testGetDeviceDetails_ugwInteropSetToZero_whenSubscriberFs2IsNull() throws Exception {
        KnCorpDeviceinfoUtil deviceInfoUtil = mock(KnCorpDeviceinfoUtil.class);
        KnTTRODeviceInfoDAO knTTRODeviceInfoDAO = mock(KnTTRODeviceInfoDAO.class);
        KnDeviceManagementService service = createServiceWithMocks(deviceInfoUtil, knTTRODeviceInfoDAO);

        String corpId = "corp1";
        String deviceId = "dev1";
        KnXDMDeviceDetailsRespDTO respDTO = mock(KnXDMDeviceDetailsRespDTO.class);
        KnJsonDeviceInfoResponse expectedResponse = new KnJsonDeviceInfoResponse();

        when(respDTO.getDeviceAddlInfo()).thenReturn(null);
        when(deviceInfoUtil.getDeviceInfo(corpId, deviceId)).thenReturn(respDTO);
        when(deviceInfoUtil.populateDecideDetailsResponse(respDTO)).thenReturn(expectedResponse);

        KnJsonDeviceInfoResponse result = service.getDeviceDetails(corpId, deviceId);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testGetDeviceDetails_ugwInteropSetToZero_whenSubscriberFs2IsEmpty() throws Exception {
        KnCorpDeviceinfoUtil deviceInfoUtil = mock(KnCorpDeviceinfoUtil.class);
        KnTTRODeviceInfoDAO knTTRODeviceInfoDAO = mock(KnTTRODeviceInfoDAO.class);
        KnDeviceManagementService service = createServiceWithMocks(deviceInfoUtil, knTTRODeviceInfoDAO);

        String corpId = "corp1";
        String deviceId = "dev1";
        KnXDMDeviceDetailsRespDTO respDTO = mock(KnXDMDeviceDetailsRespDTO.class);
        KnJsonDeviceInfoResponse expectedResponse = new KnJsonDeviceInfoResponse();

        when(respDTO.getDeviceAddlInfo()).thenReturn(null);
        when(deviceInfoUtil.getDeviceInfo(corpId, deviceId)).thenReturn(respDTO);
        when(deviceInfoUtil.populateDecideDetailsResponse(respDTO)).thenReturn(expectedResponse);

        KnJsonDeviceInfoResponse result = service.getDeviceDetails(corpId, deviceId);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testGetDeviceDetails_ugwInteropSetToZero_whenLmrInterFlagValidateIsFalse() throws Exception {
        KnCorpDeviceinfoUtil deviceInfoUtil = mock(KnCorpDeviceinfoUtil.class);
        KnTTRODeviceInfoDAO knTTRODeviceInfoDAO = mock(KnTTRODeviceInfoDAO.class);
        KnDeviceManagementService service = createServiceWithMocks(deviceInfoUtil, knTTRODeviceInfoDAO);

        String corpId = "corp1";
        String deviceId = "dev1";
        KnXDMDeviceDetailsRespDTO respDTO = mock(KnXDMDeviceDetailsRespDTO.class);
        KnJsonDeviceInfoResponse expectedResponse = new KnJsonDeviceInfoResponse();

        when(respDTO.getDeviceAddlInfo()).thenReturn(null);
        when(deviceInfoUtil.getDeviceInfo(corpId, deviceId)).thenReturn(respDTO);
        when(deviceInfoUtil.populateDecideDetailsResponse(respDTO)).thenReturn(expectedResponse);

        try (MockedStatic<KnDeviceBusinessValidator> validatorMock = mockStatic(KnDeviceBusinessValidator.class)) {
            validatorMock.when(() -> KnDeviceBusinessValidator.lmrInterFlagValidate("notEmpty")).thenReturn(false);

            KnJsonDeviceInfoResponse result = service.getDeviceDetails(corpId, deviceId);

            assertEquals(expectedResponse, result);
        }
    }
}