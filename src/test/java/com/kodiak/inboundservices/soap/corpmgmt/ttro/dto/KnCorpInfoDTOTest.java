/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KnCorpInfoDTOTest {

    @Test
    void testGettersAndSetters() {
        KnCorpInfoDTO dto = new KnCorpInfoDTO();

        // Test extCorpId
        dto.setExtCorpId("CORP123");
        assertEquals("CORP123", dto.getExtCorpId());

        // Test corpId
        dto.setCorpId(1001);
        assertEquals(1001, dto.getCorpId());

        // Test XDMSHome
        dto.setXDMSHome("http://example.com");
        assertEquals("http://example.com", dto.getXDMSHome());

        // Test corporateName
        dto.setCorporateName("Test Corp");
        assertEquals("Test Corp", dto.getCorporateName());

        // Test maxSubscribers
        dto.setMaxSubscribers(500);
        assertEquals(500, dto.getMaxSubscribers());

        // Test maxCorpLists
        dto.setMaxCorpLists(10);
        assertEquals(10, dto.getMaxCorpLists());

        // Test maxMembersPerCorpList
        dto.setMaxMembersPerCorpList(50);
        assertEquals(50, dto.getMaxMembersPerCorpList());

        // Test dispatchEnabled
        dto.setDispatchEnabled(true);
        assertTrue(dto.getDispatchEnabled());

        // Test isInterOpEnabled
        dto.setIsInterOpEnabled(false);
        assertFalse(dto.getIsInterOpEnabled());
    }

    @Test
    void testTrimmedFields() {
        KnCorpInfoDTO dto = new KnCorpInfoDTO();

        // Test trimming for extCorpId
        dto.setExtCorpId("  CORP123  ");
        assertEquals("CORP123", dto.getExtCorpId());

        // Test trimming for XDMSHome
        dto.setXDMSHome("  http://example.com  ");
        assertEquals("http://example.com", dto.getXDMSHome());

        // Test setting empty string to null
        dto.setExtCorpId("");
        assertNull(dto.getExtCorpId());
    }

    @Test
    void testToString() {
        KnCorpInfoDTO dto = new KnCorpInfoDTO();
        dto.setExtCorpId("CORP123");
        dto.setCorpId(1001);
        dto.setCorporateName("Test Corp");

        String expected = "KnCorpInfoDTO{extCorpId='CORP123', corpId=1001, XDMSHome='null', corporateName='Test Corp', maxSubscribers=0, maxCorpLists=0, maxMembersPerCorpList=0, maxCorpGroups=0, maxMembersPerCorpGroup=0, pairedContactListId=0, pocHome='null', linkedGwKey='null', dynamicQosFlag=0, hierarchyType=null, webDispatchEnabled=0, subsDefPttRadio=0, corpFS2='null', opsCorpFS2='null', featureRelVersion='null', maxDispatchGroups=0, maxMemPerDispatchGroup=0, maxExtSubsPerCorp=0, dispatchEnabled=null, isInterOpEnabled=null, maxMemPerBCGrp=0, maxRadioChannels=0, maxZones=0, maxChannelsPerZone=0, maxLargeTalkGroup=0, maxGroupProfile=0, maxUserProfile=0, maxAssignProfiles=0, maxCorpHiearchyLevel=0}";
        assertEquals(expected, dto.toString());
    }
}