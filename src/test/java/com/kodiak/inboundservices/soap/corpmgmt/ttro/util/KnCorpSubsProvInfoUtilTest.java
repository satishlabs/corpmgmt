/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROSubscriberInfoDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Connection;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KnCorpSubsProvInfoUtilTest {

    @Mock
    private KnTTROSubscriberInfoDAO mockKnTTROSubscriberInfoDAO;

    @Mock
    private Connection mockPrimaryConnection;

    @Mock
    private Connection mockSecondaryConnection;

    private KnCorpSubsProvInfoUtil knCorpSubsProvInfoUtil;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        knCorpSubsProvInfoUtil = new KnCorpSubsProvInfoUtil(mockPrimaryConnection);
        knCorpSubsProvInfoUtil.knTTROSubscriberInfoDAO = mockKnTTROSubscriberInfoDAO;
    }

    @Test
    void testValidateSubAuthStatus_ValidMDNs() throws KnDAOException {
        List<String> mdns = Arrays.asList("1234567890", "0987654321");
        Map<String, Integer> mockAuthStatusMap = new HashMap<>();
        mockAuthStatusMap.put("1234567890", 1);
        mockAuthStatusMap.put("0987654321", 2);

        when(mockKnTTROSubscriberInfoDAO.getSubscriberServiceAuthStatus(mdns)).thenReturn(mockAuthStatusMap);

        assertDoesNotThrow(() -> knCorpSubsProvInfoUtil.validateSubAuthStatus(mdns, mockPrimaryConnection, mockSecondaryConnection));

        verify(mockKnTTROSubscriberInfoDAO).getSubscriberServiceAuthStatus(mdns);
    }

    @Test
    void testValidateSubAuthStatus_NullMDNs() throws KnDAOException {
        List<String> mdns = null;

        assertDoesNotThrow(() -> knCorpSubsProvInfoUtil.validateSubAuthStatus(mdns, mockPrimaryConnection, mockSecondaryConnection));

        verify(mockKnTTROSubscriberInfoDAO, never()).getSubscriberServiceAuthStatus(anyList());
    }

    @Test
    void testGetKnCorpSubsResquestDTO() {
        KnTransactionInfo transactionInfo = new KnTransactionInfo();
        transactionInfo.setMasterListVersionId("1.0");

        KnInContextIdInfo inContextIdInfo = new KnInContextIdInfo();
        KnStringArray idList = new KnStringArray();
        idList.setValue(new String[]{"ID1", "ID2"});
        inContextIdInfo.setIdType("Type1");
        inContextIdInfo.setInContextIdList(idList);

        KnCorpSubsResquestDTO result = knCorpSubsProvInfoUtil.getKnCorpSubsResquestDTO(transactionInfo, "CORP123", inContextIdInfo, "1234567890", null, null);

        assertEquals("CORP123", result.getCorpId());
        assertEquals("1234567890", result.getSubscriberMdn());
        assertEquals("1.0", result.getCustomParamMap().get("MASTERLISTVERSIONID"));
        assertEquals("Type1", result.getCustomParamMap().get("IDTYPE"));
        assertTrue(((Collection<?>) result.getCustomParamMap().get("IDLIST")).contains("ID1"));
    }

    @Test
    void testGetKnCorpSubsResquestDTO_WithAliasMdn() {
        KnTransactionInfo transactionInfo = new KnTransactionInfo();
        transactionInfo.setMasterListVersionId("1.0");

        KnCorpSubsResquestDTO result = knCorpSubsProvInfoUtil.getKnCorpSubsResquestDTO(transactionInfo, "CORP123", null, null, "9876543210", null);

        assertEquals("CORP123", result.getCorpId());
        assertEquals("9876543210", result.getAliasMdn());
    }
}