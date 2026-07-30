/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnTTROSubscriberInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dao.KnXDMSubscriberInfoDAO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpMdnListPersistDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnCorpSubscriberDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnMdnDetailsPersistDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class KnCorpContactInfoUtilTest {

    private KnCorpContactInfoUtil util;
    private KnTTROSubscriberInfoDAO ttroSubscriberInfoDAO;
    private KnXDMSubscriberInfoDAO xdmSubscriberInfoDAO;

    @BeforeEach
    public void setUp() {
        util = new KnCorpContactInfoUtil();
        ttroSubscriberInfoDAO = mock(KnTTROSubscriberInfoDAO.class);
        xdmSubscriberInfoDAO = mock(KnXDMSubscriberInfoDAO.class);

        setField(util, "ttroSubscriberInfoDAO", ttroSubscriberInfoDAO);
        setField(util, "xdmSubscriberInfoDAO", xdmSubscriberInfoDAO);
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
    public void testGetMdnByUsingAliasMdn_Success() throws Exception {
        List<String> aliasList = Arrays.asList("alias1", "alias2");
        Map<String, String> expected = new HashMap<>();
        expected.put("alias1", "mdn1");
        when(ttroSubscriberInfoDAO.getMdnByUsingAliasMdn(aliasList)).thenReturn(expected);

        Map<String, String> result = util.getMdnByUsingAliasMdn(aliasList);
        assertEquals(expected, result);
    }

    @Test
    public void testGetMdnByUsingAliasMdn_ThrowsException() throws Exception {
        List<String> aliasList = Arrays.asList("alias1");
        when(ttroSubscriberInfoDAO.getMdnByUsingAliasMdn(aliasList)).thenThrow(new KnDAOException("ERR", "fail"));
        assertThrows(KnDAOException.class, () -> util.getMdnByUsingAliasMdn(aliasList));
    }

    @Test
    public void testGetMdnByUsingUserId_Success() throws Exception {
        List<String> userIdList = Arrays.asList("user1", "user2");
        Map<String, String> expected = new HashMap<>();
        expected.put("user1", "mdn1");
        when(ttroSubscriberInfoDAO.getMdnByUsingUserId(userIdList)).thenReturn(expected);

        Map<String, String> result = util.getMdnByUsingUserId(userIdList);
        assertEquals(expected, result);
    }

    @Test
    public void testGetMdnByUsingUserId_ThrowsException() throws Exception {
        List<String> userIdList = Arrays.asList("user1");
        when(ttroSubscriberInfoDAO.getMdnByUsingUserId(userIdList)).thenThrow(new KnDAOException("ERR", "fail"));
        assertThrows(KnDAOException.class, () -> util.getMdnByUsingUserId(userIdList));
    }

    @Test
    public void testGetPoCSubscriberInfo_AllBranches() throws Exception {
        KnCorpMdnListPersistDTO dto = mock(KnCorpMdnListPersistDTO.class);
        Connection conn = mock(Connection.class);

        // removedMdnList not empty, groupMdn found
        List<String> removedMdnList = Arrays.asList("mdn1");
        when(dto.getRemovedMdnList()).thenReturn(removedMdnList);
        when(dto.getCorpId()).thenReturn(1);
        when(xdmSubscriberInfoDAO.getGroupMdnInList(removedMdnList, 1, true)).thenReturn(Arrays.asList("groupMdn"));

        // addedMdnList not empty, addedContactList with internal and external
        List<String> addedMdnList = Arrays.asList("mdn2", "mdn3");
        when(dto.getAddedMdnList()).thenReturn(addedMdnList);

        KnCorpSubscriberDTO internal = new KnCorpSubscriberDTO();
        internal.setMdn("mdn2");
        internal.setClientType(8); // not group, not third party
        internal.setExternalContact(false);

        KnCorpSubscriberDTO group = new KnCorpSubscriberDTO();
        group.setMdn("mdn3");
        group.setClientType(com.kodiak.inboundservices.soap.corpmgmt.ttro.resources.KnConstants.SUBSCR_CLIENT_TYPE.GROUPMDN.value());
        group.setExternalContact(false);

        KnCorpSubscriberDTO external = new KnCorpSubscriberDTO();
        external.setMdn("mdn4");
        external.setExternalContact(true);
        external.setContact_type(99);

        Collection<KnCorpSubscriberDTO> addedContactList = Arrays.asList(internal, group, external);
        when(xdmSubscriberInfoDAO.getPoCSubscribersInfo(dto)).thenReturn(addedContactList);

        KnMdnDetailsPersistDTO result = util.getPoCSubscriberInfo(dto, "ptt", true, conn);

        assertNotNull(result);
        assertTrue(result.getGroupMdnList().contains("groupMdn"));
        assertTrue(result.getAddedMdnDTO().contains(internal));
        assertTrue(result.getAddedMdnDTO().contains(group));
        assertTrue(result.getAddedMdnDTO().contains(external));
        assertTrue(result.getExternalMdnList().contains(external));
    }

    @Test
    public void testGetPoCSubscriberInfo_OnlyAddedMdnList() throws Exception {
        KnCorpMdnListPersistDTO dto = mock(KnCorpMdnListPersistDTO.class);
        Connection conn = mock(Connection.class);

        when(dto.getRemovedMdnList()).thenReturn(Collections.emptyList());
        when(dto.getAddedMdnList()).thenReturn(Arrays.asList("mdn1"));

        KnCorpSubscriberDTO sub = new KnCorpSubscriberDTO();
        sub.setMdn("mdn1");
        sub.setExternalContact(false);
        sub.setClientType(1);

        when(xdmSubscriberInfoDAO.getPoCSubscribersInfo(dto)).thenReturn(Collections.singletonList(sub));

        KnMdnDetailsPersistDTO result = util.getPoCSubscriberInfo(dto, "ptt", false, conn);
        assertNotNull(result);
        assertTrue(result.getMdnList().contains("mdn1"));
    }

    @Test
    public void testGetPoCSubscriberInfo_Exception() throws Exception {
        KnCorpMdnListPersistDTO dto = mock(KnCorpMdnListPersistDTO.class);
        Connection conn = mock(Connection.class);

        when(dto.getAddedMdnList()).thenThrow(new RuntimeException("fail"));
        assertThrows(KnCorpDelegationException.class, () -> util.getPoCSubscriberInfo(dto, "ptt", true, conn));
    }

    @Test
    public void testGetPoCSubscriberDetails_Success() throws Exception {
        List<String> mdnList = Arrays.asList("mdn1", "mdn2");
        Connection conn = mock(Connection.class);
        KnMdnDetailsPersistDTO details = new KnMdnDetailsPersistDTO();
        when(xdmSubscriberInfoDAO.getPoCSubscribersDetails(mdnList, true)).thenReturn(details);

        KnMdnDetailsPersistDTO result = util.getPoCSubscriberDetails(mdnList, "ptt", true, conn);
        assertEquals(details, result);
    }

    @Test
    public void testGetPoCSubscriberDetails_Exception() throws Exception {
        List<String> mdnList = Arrays.asList("mdn1");
        Connection conn = mock(Connection.class);
        when(xdmSubscriberInfoDAO.getPoCSubscribersDetails(mdnList, true)).thenThrow(new RuntimeException("fail"));

        assertThrows(KnCorpDelegationException.class, () -> util.getPoCSubscriberDetails(mdnList, "ptt", true, conn));
    }
}