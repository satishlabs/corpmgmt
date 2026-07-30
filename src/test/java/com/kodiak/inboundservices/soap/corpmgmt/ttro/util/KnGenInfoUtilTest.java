/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dto.KnMicroSvcsCommonConfig;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROCorpInfoDAO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@ExtendWith(value = MockitoExtension.class)
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
class KnGenInfoUtilTest{

    @Mock
    private KnTTROCorpInfoDAO knTTROCorpInfoDAO;

    @Mock
    private Connection mockConnection;

    private KnGenInfoUtil knGenInfoUtil;

    @BeforeEach
    void setUp() {
        knGenInfoUtil = new KnGenInfoUtil(knTTROCorpInfoDAO);
    }

    @Test
    void testRetrieveMSSvcsCommonConfig_Success() throws Exception {
        int clusterId = 1;
        KnMicroSvcsCommonConfig config = new KnMicroSvcsCommonConfig();
        config.setClusterId(clusterId);
        config.setParamName("param");
        config.setParamValue("value");
        List<KnMicroSvcsCommonConfig> configList = List.of(config);

        Mockito.doNothing().when(knTTROCorpInfoDAO).setConnections(mockConnection, null);
        Mockito.when(knTTROCorpInfoDAO.retrieveMSSvcsCommonConfig(clusterId, KnConstants.EMERGENCY_CONF_TIMER_FEATURE)).thenReturn(configList);

        Map<String, String> result = knGenInfoUtil.retrieveMSSvcsCommonConfig(clusterId, mockConnection);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("value", result.get("param"));
    }

    @Test
    void testRetrieveMSSvcsCommonConfig_EmptyConfigList() throws Exception {
        int clusterId = 1;
        Mockito.doNothing().when(knTTROCorpInfoDAO).setConnections(mockConnection, null);
        Mockito.when(knTTROCorpInfoDAO.retrieveMSSvcsCommonConfig(clusterId, KnConstants.EMERGENCY_CONF_TIMER_FEATURE)).thenReturn(Collections.emptyList());

        Map<String, String> result = knGenInfoUtil.retrieveMSSvcsCommonConfig(clusterId, mockConnection);

        Assertions.assertEquals(0, result.size());
    }

    @Test
    void testRetrieveMSSvcsCommonConfig_SQLException() throws Exception {
        int clusterId = 1;
        Mockito.doNothing().when(knTTROCorpInfoDAO).setConnections(mockConnection, null);
        Mockito.when(knTTROCorpInfoDAO.retrieveMSSvcsCommonConfig(clusterId, KnConstants.EMERGENCY_CONF_TIMER_FEATURE)).thenThrow(new SQLException("DB error"));

        Assertions.assertThrows(SQLException.class, () -> knGenInfoUtil.retrieveMSSvcsCommonConfig(clusterId, mockConnection));
    }

    @Test
    void testRetrieveMSSvcsCommonConfig_KnConnectionException() throws Exception {
        int clusterId = 1;
        Mockito.doNothing().when(knTTROCorpInfoDAO).setConnections(mockConnection, null);
        Mockito.when(knTTROCorpInfoDAO.retrieveMSSvcsCommonConfig(clusterId, KnConstants.EMERGENCY_CONF_TIMER_FEATURE)).thenThrow(new KnConnectionException("Kodiak-500","Connection error",null));

        Assertions.assertThrows(KnConnectionException.class, () -> knGenInfoUtil.retrieveMSSvcsCommonConfig(clusterId, mockConnection));
    }
}
