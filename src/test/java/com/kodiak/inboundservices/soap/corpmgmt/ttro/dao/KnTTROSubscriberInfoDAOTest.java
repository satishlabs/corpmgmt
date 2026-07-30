/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dao;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.commdto.request.KnCorpSubsResquestDTO;
import com.kodiak.common.commdto.response.KnCorpSubsInfoRespDTO;
import com.kodiak.common.commdto.response.KnCorpSubscrFeatureSetRespDto;
import com.kodiak.common.dao.KnConnectionException;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.dao.KnDbUtil;
import com.kodiak.common.dao.KnPersistenceException;
import com.kodiak.common.exception.KnSystemException;
import com.kodiak.common.resources.KnErrorCodes;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnOPSubsProfileInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsAliasInfoDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsProfileDTO;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnTPUserAccountDTO;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.sql.*;
import java.util.*;

class KnTTROSubscriberInfoDAOTest {

    //Declares instance variables for the DAO under test and mocks for Connection, PreparedStatement,ResultSet, and a static mock for KnLogger.
    private KnTTROSubscriberInfoDAO dao;
   // KnTTROCorpDBServerDAO corpDBServerDAO;
    private Connection mockConnection;
    private PreparedStatement mockPreparedStatement;
    private ResultSet mockResultSet;
    private static MockedStatic<KnLogger> loggerMock;

    //@BeforeAll static method to initialize the static mock for KnLogger, ensuring logger calls are mocked.
    @BeforeAll
    static void initLoggerMock() {
        loggerMock = Mockito.mockStatic(KnLogger.class);
        loggerMock.when(() -> KnLogger.getLogger(any(Class.class))).thenReturn(mock(KnLogger.class));
    }

    //@AfterAll static method to close the static logger mock after all tests.
    @AfterAll
    static void closeLoggerMock() {
        loggerMock.close();
    }

    //@BeforeEach method to set up fresh mocks for each test and initialize the DAO, injecting the mock connection.
    @BeforeEach
    void setUp() {
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockResultSet = mock(ResultSet.class);
        dao = new KnTTROSubscriberInfoDAO();
        dao.setConnections(null, mockConnection);//injecting mock connection
    }

   /* @Test
    @DisplayName("Test getSubscriberInfo - Success Scenario")
    void testGetSubscriberInfo_Success() throws Exception {
        String mdn = "1234567890";
        KnCorpSubsResquestDTO request = mock(KnCorpSubsResquestDTO.class);//creating mock request object
        when(request.getSubscriberMdn()).thenReturn(mdn); //mocking getSubscriberMdn method

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);//mocking static KnDbManager
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {//mocking static KnDbUtil

            //mocking static method to return mock connection
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            //mocks the behavior
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(true);
            when(mockResultSet.getString("MDN")).thenReturn("1234567890");

            //call the method under test
            KnCorpSubsInfoRespDTO resp = dao.getSubscriberInfo(request);

            assertNotNull(resp);  // Assert that the response is not null
            assertEquals("1234567890", resp.getMdn());// Assert that the MDN matches
            verify(mockPreparedStatement).setString(1, "1234567890");// Verify that the MDN was set in the prepared statement
            dbUtilMock.verify(() -> KnDbUtil.closeQueryResources(mockResultSet, mockPreparedStatement, mockConnection));// Verify that resources were closed
        }
    }*/

    /*@Test
    @DisplayName("Test getSubscriberInfo - SQLException")
    void testGetSubscriberInfo_SQLException() throws Exception {
        KnCorpSubsResquestDTO request = mock(KnCorpSubsResquestDTO.class);
        when(request.getSubscriberMdn()).thenReturn("1234567890");

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);//mocking static KnDbManager
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {//mocking static KnDbUtil

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);//mocking static method to return mock connection
            when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("SQL error"));//mocking prepareStatement to throw SQLException

            assertThrows(RuntimeException.class, () -> dao.getSubscriberInfo(request));// Assert that RuntimeException is thrown
        }
    }

    @Test
    @DisplayName("Test getSubscriberInfo - ConnectionException")
    void testGetSubscriberInfo_ConnectionException() {
        KnCorpSubsResquestDTO request = mock(KnCorpSubsResquestDTO.class);//creating mock request object
        when(request.getSubscriberMdn()).thenReturn("1234567890");//mocking getSubscriberMdn method

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);//mocking static KnDbManager
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {//mocking static KnDbUtil

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection))
                    .thenThrow(new KnConnectionException("ERR_CODE", "Connection error", "ID"));//mocking static method to throw ConnectionException

            assertThrows(RuntimeException.class, () -> dao.getSubscriberInfo(request));// Assert that RuntimeException is thrown
        }
    }*/

    @Test
    @DisplayName("Test getSubscriberServiceAuthStatus - Success Scenario")
    void testGetSubscriberServiceAuthStatus_Success() throws Exception {
        List<String> mdns = Arrays.asList("111", "222");//mock input list
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);//mocking prepareStatement
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);//mocking executeQuery

        when(mockResultSet.next()).thenReturn(true, true, false);//mocking resultSet navigation
        when(mockResultSet.getString(anyString())).thenReturn("111", "222");//mocking getString to return mdns
        when(mockResultSet.getInt(anyString())).thenReturn(0, 1); // "111" -> 0, "222" -> 1

        Map<String, Integer> result = dao.getSubscriberServiceAuthStatus(mdns);//call the method under test

        assertEquals(2, result.size());// Assert that the result size matches
        assertEquals(0, result.get("111"));// Assert that the auth status for mdn "111" matches
        assertEquals(1, result.get("222"));// Assert that the auth status for mdn "222" matches
    }

    @Test
    @DisplayName("Test getSubscriberServiceAuthStatus - SQLException")
    void testGetSubscriberServiceAuthStatus_SQLException() throws Exception {
        List<String> mdns = List.of("111");//mock input list
        when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("SQL error"));//mocking prepareStatement to throw SQLException
 
        KnPersistenceException ex = assertThrows(KnPersistenceException.class, () -> dao.getSubscriberServiceAuthStatus(mdns));// Assert that RuntimeException is thrown
        assertTrue(ex.getMessage().contains("Failed to retrieve subsInfo for mdn"));// Assert that the exception message contains the expected text
    }

    @Test
    @DisplayName("getSubscriberServiceAuthStatus throws RuntimeException for generic Exception")
    void testGetSubscriberServiceAuthStatus_Exception() throws Exception {
        List<String> mdns = List.of("111");
        when(mockConnection.prepareStatement(anyString())).thenThrow(new RuntimeException("Generic Exception"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> dao.getSubscriberServiceAuthStatus(mdns));
        assertTrue(ex.getMessage().contains("Failed to retrieve subsInfo for mdn"));
    }

    @Test
    @DisplayName("Test getMdnByUsingAliasMdn - Success Scenario")
    void testGetMdnByUsingAliasMdn_Success() throws Exception {
        List<String> mdnList = Arrays.asList("alias1", "alias2");//mock input list
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {//mocking static KnDbManager
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConnection);//mocking static method to return mock connection
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);//mocking static method to return mock connection

            //mocks the behavior
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            when(mockResultSet.next()).thenReturn(true, true, false);//mocking resultSet navigation
            when(mockResultSet.getString(3)).thenReturn("alias1", "alias2");//mocking getString to return alias mdns
            when(mockResultSet.getString(1)).thenReturn("mdn1", "mdn2");//mocking getString to return mdns

            Map<String, String> result = dao.getMdnByUsingAliasMdn(mdnList);//`call the method under test

            assertEquals(2, result.size());
            assertEquals("mdn1", result.get("alias1"));// Assert that the mdn for alias "alias1" matches
            assertEquals("mdn2", result.get("alias2")); // Assert that the mdn for alias "alias2" matches
        }
    }

    @Test
    @DisplayName("Test getMdnByUsingAliasMdn - SQLException")
    void testGetMdnByUsingAliasMdn_SQLException() throws Exception {
        List<String> mdnList = List.of("alias1");
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {//mocking static KnDbManager
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConnection);//mocking static method to return mock connection
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);//mocking static method to return mock connection

            //mocks the behavior
            when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("SQL error"));

            KnPersistenceException ex = assertThrows(KnPersistenceException.class, () -> dao.getMdnByUsingAliasMdn(mdnList));// Assert that RuntimeException is thrown
            assertTrue(ex.getMessage().contains("Failed to retrieve Subs info. SQL error"));// Assert that the exception message contains the expected text
        }
    }

    @Test
    @DisplayName("Test getMdnByUsingAliasMdn - Exception")
    void testGetMdnByUsingAliasMdn_Exception() throws Exception {
        List<String> mdnList = List.of("alias1");
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {//mocking static KnDbManager
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConnection);//mocking static method to return mock connection
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);//mocking static method to return mock connection

            //mocks the behavior
            when(mockConnection.prepareStatement(anyString())).thenThrow(new RuntimeException("Generic error"));

            KnSystemException ex = assertThrows(KnSystemException.class, () -> dao.getMdnByUsingAliasMdn(mdnList));// Assert that RuntimeException is thrown
            assertTrue(ex.getMessage().contains("Unexpected Exception occurred ->Generic error"));
        }
    }

    @Test
    @DisplayName("Test getSubscriberFeatureSets - Success Scenario")
    void testGetSubscriberFeatureSets_Success() throws Exception {
        String corpId = "15";
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConnection);
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            //mocks the behavior
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            when(mockResultSet.next()).thenReturn(true, false);
            when(mockResultSet.getString(1)).thenReturn("1234567890");
            when(mockResultSet.getString(4)).thenReturn("ClientFS2");
            when(mockResultSet.getString(5)).thenReturn("CorpAdminFS2");

            // Call the method under test
            KnCorpSubscrFeatureSetRespDto result = dao.getSubscriberFeatureSets(corpId);

            assertNotNull(result);
            assertEquals(1, result.getSubsFeatureInfoList().size());
            assertEquals("1234567890", result.getSubsFeatureInfoList().get(0).getMdn());
        }
    }

    @Test
    @DisplayName("Test getSubscriberFeatureSets - No Records Found")
    void testGetSubscriberFeatureSets_NoRecordsFound() throws Exception {
        String corpId = "12345";
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConnection);
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            //mocks the behavior
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(false);

            KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () -> dao.getSubscriberFeatureSets(corpId));// Assert that KnCorpDelegationException is thrown
            assertTrue(ex.getMessage().contains("Invalid Corporate profile"));// Assert that the exception message contains the expected text
        }
    }

    @Test
    @DisplayName("Test getSubscriberFeatureSets - SQLException")
    void testGetSubscriberFeatureSets_SQLException() throws Exception {
        String corpId = "12345";
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConnection);
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("SQL error"));

            KnCorpDelegationException ex = assertThrows(KnCorpDelegationException.class, () -> dao.getSubscriberFeatureSets(corpId));
            assertTrue(ex.getMessage().contains("Exception occurred while executing SQL"));
        }
    }

   /* @Test
    @DisplayName("getSelectSubsProfileQuery returns correct query structure")
    void getSelectSubsProfileQueryReturnsCorrectQueryStructure() {
        KnTTROSubscriberInfoDAO knTTROSubscriberInfoDAO = new KnTTROSubscriberInfoDAO();
        StringBuilder query = knTTROSubscriberInfoDAO.getSelectSubsProfileQuery();// Call the method to get the query

        assertNotNull(query);// Check that query is not null
        assertTrue(query.toString().startsWith("SELECT"));// Check if query starts with SELECT
        assertTrue(query.toString().contains("FROM"));// Check if query contains FROM
        assertTrue(query.toString().contains("WHERE"));// Check if query contains WHERE
    }*/

//    @Test
//    @DisplayName("getSelectSubsProfileResult populates all fields correctly")
//    void testGetSelectSubsProfileResult_AllFields() throws Exception {
//        // Create a mock ResultSet
//        ResultSet rs = mock(ResultSet.class);
//        // Create a DTO to populate
//        KnSubsProfileDTO dto = new KnSubsProfileDTO();
//
//        // Mock all ResultSet getters to return sample values
//        when(rs.getString(MDN)).thenReturn("9876543210");
//        when(rs.getString(POC_HOME)).thenReturn("PoCHome");
//        when(rs.getString(PRESENCE_HOME)).thenReturn("PresenceHome");
//        when(rs.getString(XDMS_HOME)).thenReturn("XDMSHome");
//        when(rs.getInt(SERVICE_AUTH_STATUS)).thenReturn(1);
//        when(rs.getInt(PUBLIC_SUBSCRIPTION_TYPE)).thenReturn(2);
//        when(rs.getInt(CORP_SUBSCRIPTION_TYPE)).thenReturn(3);
//        when(rs.getInt(CORP_ID)).thenReturn(4);
//        when(rs.getInt(CORP_CONTACT_PAIRING_IND)).thenReturn(1);
//        when(rs.getString(IMEI)).thenReturn("IMEI12345");
//        when(rs.getString(AFFILIATE_ID)).thenReturn("AFFID");
//        when(rs.getInt(PAY_TYPE)).thenReturn(5);
//        when(rs.getLong(SUBSCR_CREATION_TIME)).thenReturn(123456L);
//        when(rs.getLong(LAST_PROFILE_UPDATE_TIME)).thenReturn(654321L);
//        when(rs.getInt(CORPCONTACTLISTID)).thenReturn(6);
//        when(rs.getString(USER_AGENT)).thenReturn("UserAgent");
//        when(rs.getString(CLIENT_PASSWORD)).thenReturn("Password");
//        when(rs.getString(EMAIL)).thenReturn("email@test.com");
//        when(rs.getInt(CLIENT_TYPE)).thenReturn(7);
//        when(rs.getInt(DISPATCH_GRP_MEMBER)).thenReturn(8);
//        when(rs.getInt(CLIENTPV_MAJORVERSION)).thenReturn(9);
//        when(rs.getInt(CLIENTPV_MINORVERSION)).thenReturn(10);
//        when(rs.getString(ACCOUNT_ID)).thenReturn("AccountId");
//        when(rs.getInt(PAMACC_ID)).thenReturn(11);
//        when(rs.getInt(VOCODERID)).thenReturn(12);
//        when(rs.getLong(LAST_ACTIVATION_TIME)).thenReturn(111L);
//        when(rs.getInt(DISPATCH_TYPE)).thenReturn(13);
//        when(rs.getString(DERIVED_KEY)).thenReturn("1A2B");
//        when(rs.getString(USER_ID)).thenReturn("userId");
//        when(rs.getString(SUBSCR_NAME)).thenReturn("NetworkName");
//        when(rs.getString(UFMI)).thenReturn("Ufmi");
//        when(rs.getString(IDEN_USERNAME)).thenReturn("IdenUser");
//        when(rs.getString(IDEN_PASSWORD)).thenReturn("IdenPass");
//        when(rs.getString(IDEN_BUSUNITID)).thenReturn("IdenBusUnit");
//        when(rs.getInt(SERVICE_STATUS_OP)).thenReturn(14);
//        when(rs.getInt(SERVICE_STATUS_AUTHUSER)).thenReturn(15);
//        when(rs.getInt(LICENSE_TYPE)).thenReturn(16);
//        when(rs.getString(ALIAS_MDN)).thenReturn("AliasMdn");
//        when(rs.getInt(QPPPACKID)).thenReturn(17);
//        when(rs.getString(SEGMENT_INDICATOR)).thenReturn("Segment");
//        when(rs.getInt(MCPTT_COMPLIANCE)).thenReturn(18);
//        when(rs.getString(SUBS_FS2)).thenReturn("SubsFS2");
//        when(rs.getString(CLIENT_FS2)).thenReturn("ClientFS2");
//        when(rs.getString(ACTIVE_FS2)).thenReturn("ActiveFS2");
//        when(rs.getString(OPS_FS2)).thenReturn("OpsFS2");
//        when(rs.getString(CORPADMIN_FS2)).thenReturn("CorpAdminFS2");
//        when(rs.getString(XDMS_FS2)).thenReturn("XdmsFS2");
//        when(rs.getString(MC_ID)).thenReturn("McId");
//        when(rs.getBytes(MC_ID)).thenReturn("McId".getBytes());
//        when(rs.getString(MC_PTTID)).thenReturn("McpttId");
//        when(rs.getBytes(MC_PTTID)).thenReturn("McpttId".getBytes());
//        when(rs.getString(MC_VIDEOID)).thenReturn("McVideoId");
//        when(rs.getBytes(MC_VIDEOID)).thenReturn("McVideoId".getBytes());
//        when(rs.getString(MC_DATAID)).thenReturn("McDataId");
//        when(rs.getBytes(MC_DATAID)).thenReturn("McDataId".getBytes());
//        when(rs.getInt(USERPROFILEINDEX)).thenReturn(19);
//        when(rs.getInt(ISDEFAULTPROFILE)).thenReturn(1);
//        when(rs.getString(FEATURE_REL_VERSION)).thenReturn("1.0");
//        when(rs.getInt(CLIENT_SW_INF)).thenReturn(20);
//        when(rs.getInt(CLIENT_PLATFORM_TYPE)).thenReturn(21);
//        when(rs.getInt(DYNAMIC_QOS_FLAG)).thenReturn(22);
//        when(rs.getString(USERPROFILEFS2)).thenReturn("UserProfileFS2");
//        when(rs.getString(USERPROFILEID)).thenReturn("UserProfileId");
//        when(rs.getObject(CAMERA_TYPE)).thenReturn(23);
//        when(rs.getInt(PRIVACY_OPT_STATUS)).thenReturn(24);
//
//        // Call the method under test
//        KnTTROSubscriberInfoDAO dao = new KnTTROSubscriberInfoDAO();
//        dao.getSelectSubsProfileResult(dto, rs);
//
//        // Assert that the DTO fields are set as expected
//        assertEquals("9876543210", dto.getMdn());
//        assertEquals("PoCHome", dto.getPoCHome());
//        assertEquals("PresenceHome", dto.getPresenceHome());
//        assertEquals("XDMSHome", dto.getXDMSHome());
//        assertEquals(1, dto.getServiceAuthStatus());
//        assertEquals(2, dto.getPublicSubscriptionType());
//        assertEquals(3, dto.getCorporateSubscriptionType());
//        assertEquals(4, dto.getCorpId());
//        assertTrue(dto.getPairingInd());
//        assertEquals("IMEI12345", dto.getIMEI());
//        assertEquals("AFFID", dto.getAffiliateId());
//        assertEquals(5, dto.getPayType());
//        assertEquals(123456L, dto.getSubsCreationTime());
//        assertEquals(654321L, dto.getLastProfileUpdateTime());
//        assertEquals(6, dto.getCorpContactListId());
//        assertEquals("UserAgent", dto.getUserAgent());
//        assertEquals("Password", dto.getClientPassword());
//        assertEquals("email@test.com", dto.getEmailAddress());
//        assertEquals(7, dto.getSubsClientType());
//        assertEquals(8, dto.getDispatchGroupMember());
//        assertEquals(9, dto.getClientPVmajorVer());
//        assertEquals(10, dto.getClientPVminorVer());
//        assertEquals("AccountId", dto.getAccountId());
//        assertEquals(11, dto.getPamAccId());
//        assertEquals(12, dto.getVocoderId());
//        assertEquals(111L, dto.getLastActivationTime());
//        assertEquals(13, dto.getDispatchType());
//        // DerivedKey conversion can be checked if KnGeneralUtil.convertAsciiToHex is available
//        assertEquals("userId", dto.getUserId());
//        assertEquals("NetworkName", dto.getNetworkName());
//        assertEquals("Ufmi", dto.getUfmi());
//        assertEquals("IdenUser", dto.getiDenUserName());
//        assertEquals("IdenPass", dto.getiDenPassword());
//        assertEquals("IdenBusUnit", dto.getiDenBusUnitId());
//        assertEquals(14, dto.getPoCStatusOP());
//        assertEquals(15, dto.getPoCStatusAU());
//        assertEquals(14, dto.getServiceStatusOp());
//        assertEquals(15, dto.getServiceStatusAuthUser());
//        assertEquals(16, dto.getLicenseType());
//        assertEquals("AliasMdn", dto.getAliasMdn());
//        assertEquals(17, dto.getQppPkgId());
//        assertEquals("Segment", dto.getFirstNetIndicator());
//        assertEquals(18, dto.getMcpttCompliance());
//        assertEquals("SubsFS2", dto.getSubsFS2());
//        assertEquals("ClientFS2", dto.getClientFS2());
//        assertEquals("ActiveFS2", dto.getActiveFS2());
//        assertEquals("OpsFS2", dto.getOpsFS2());
//        assertEquals("CorpAdminFS2", dto.getCorpAdminFS2());
//        assertEquals("XdmsFS2", dto.getXdmsFS2());
//        assertEquals("McId", dto.getMcId());
//        assertEquals("McpttId", dto.getMcpttId());
//        assertEquals("McVideoId", dto.getMcVideoId());
//        assertEquals("McDataId", dto.getMcDataId());
//        assertEquals(19, dto.getUserProfileIndex());
//        assertEquals(1, dto.getIsDefaultProfile());
//        assertEquals("1.0", dto.getFeatureRelVersion());
//        assertEquals(20, dto.getSwType());
//        assertEquals(21, dto.getPlatformType());
//        assertEquals(22, dto.getDynamicQosFlag());
//        assertEquals("UserProfileFS2", dto.getUserProfileFS2());
//        assertEquals("UserProfileId", dto.getUserProfileId());
//        assertEquals(23, dto.getCameraType());
//        assertEquals(24, dto.getPrivacyOptStatus());
//    }

    @Test
    @DisplayName("getMdnByUsingUserId returns correct mapping for valid input")
    void testGetMdnByUsingUserId_Success() throws Exception {
        Collection<String> userIds = List.of("user1", "user2");
        Connection mockConnection = mock(Connection.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);
        ResultSet mockResultSet = mock(ResultSet.class);
        KnTTROSubscriberInfoDAO dao = new KnTTROSubscriberInfoDAO();
        dao.setConnections(null, mockConnection);

        // Mock static method for connection
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            // Mock query preparation and execution
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            // Mock result set navigation and values
            when(mockResultSet.next()).thenReturn(true, true, false);
            when(mockResultSet.getString(4)).thenReturn("user1", "user2");
            when(mockResultSet.getString(1)).thenReturn("mdn1", "mdn2");

            Map<String, String> result = dao.getMdnByUsingUserId(userIds);

            assertEquals(2, result.size());
            assertEquals("mdn1", result.get("user1"));
            assertEquals("mdn2", result.get("user2"));
        }
    }

    @Test
    @DisplayName("getMdnByUsingUserId throws RuntimeException on SQLException")
    void testGetMdnByUsingUserId_SQLException() throws Exception {
        Collection<String> userIds = List.of("user1");
        Connection mockConnection = mock(Connection.class);
        KnTTROSubscriberInfoDAO dao = new KnTTROSubscriberInfoDAO();
        dao.setConnections(null, mockConnection);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            // Mock prepareStatement to throw SQLException
            when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("SQL error"));

            KnPersistenceException ex = assertThrows(KnPersistenceException.class, () -> dao.getMdnByUsingUserId(userIds));
            assertTrue(ex.getMessage().contains("Failed to retrieve Subs info. Unexpected error: SQL error"));
        }
    }

    @Test
    @DisplayName("getMdnByUsingUserId throws RuntimeException on generic Exception")
    void testGetMdnByUsingUserId_GenericException() throws Exception {
        Collection<String> userIds = List.of("user1");
        Connection mockConnection = mock(Connection.class);
        KnTTROSubscriberInfoDAO dao = new KnTTROSubscriberInfoDAO();
        dao.setConnections(null, mockConnection);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class)) {
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            // Mock prepareStatement to throw RuntimeException
            when(mockConnection.prepareStatement(anyString())).thenThrow(new RuntimeException("Generic error"));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> dao.getMdnByUsingUserId(userIds));
            assertTrue(ex.getMessage().contains("Failed to retrieve Subs info. Unexpected error: Generic error"));
        }
    }

  /*  @Test
    @DisplayName("selectSubsAliasIdInfo returns correct mapping for valid input")
    void testSelectSubsAliasIdInfo_Success() throws Exception {
        // Arrange: Prepare input and mocks
        Map<String, String> aliasIdIssuerMap = Map.of("aliasId1", "issuer1", "aliasId2", "issuer2");
        Connection mockConnection = mock(Connection.class); // Mock DB connection
        Statement mockStatement = mock(Statement.class); // Mock statement
        ResultSet mockResultSet = mock(ResultSet.class); // Mock result set

        // Mock static method for connection
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnGeneralUtil> generalUtilMock = Mockito.mockStatic(KnGeneralUtil.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(KnDbManager::getSecondaryConnection).thenReturn(mockConnection);

            // Mock utility methods for comma separated lists
            generalUtilMock.when(() -> KnGeneralUtil.formCommaSeperatedIdList(aliasIdIssuerMap.keySet()))
                    .thenReturn("aliasId1,aliasId2");
            generalUtilMock.when(() -> KnGeneralUtil.formCommaSeperatedIdList(aliasIdIssuerMap.values()))
                    .thenReturn("issuer1,issuer2");

            // Mock connection and query execution
            when(mockConnection.createStatement()).thenReturn(mockStatement);
            when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);

            // Mock result set navigation and values
            when(mockResultSet.next()).thenReturn(true, true, false); // Two rows, then end
            when(mockResultSet.getString("MDN")).thenReturn("mdn1", "mdn2");
            when(mockResultSet.getBytes("ALIASID")).thenReturn("aliasId1".getBytes(), "aliasId2".getBytes());
            when(mockResultSet.getString("ALIAS_ISSUER")).thenReturn("issuer1", "issuer2");
            when(mockResultSet.getObject("ALIASID_TYPE")).thenReturn(1, 2);

            KnTTROSubscriberInfoDAO dao = new KnTTROSubscriberInfoDAO();
            Map<String, List<KnSubsAliasInfoDTO>> result = dao.selectSubsAliasIdInfo(aliasIdIssuerMap);

            // Assert: Check mapping correctness
            assertEquals(2, result.size());
            assertEquals("mdn1", result.get("mdn1").get(0).getMdn());
            // assertEquals("aliasId1", result.get("mdn1").get(0).getAliasId());
            assertEquals("issuer1", result.get("mdn1").get(0).getAliasIdIssuer());
            assertEquals(1, result.get("mdn1").get(0).getAliasIdType());

            assertEquals("mdn2", result.get("mdn2").get(0).getMdn());
            assertEquals("aliasId2", result.get("mdn2").get(0).getAliasId());
            assertEquals("issuer2", result.get("mdn2").get(0).getAliasIdIssuer());
            assertEquals(2, result.get("mdn2").get(0).getAliasIdType());

            // Verify resource cleanup
            dbUtilMock.verify(() -> KnDbUtil.closeResultSet(mockResultSet));
            dbUtilMock.verify(() -> KnDbUtil.closeStatement(mockStatement));
            dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockConnection));
        }
    }
*/
    @Test
    @DisplayName("retrieveSubscriberInfoByAliasMdn returns profile for valid aliasMdn")
    void testRetrieveSubscriberInfoByAliasMdn_Success() throws Exception {
        String aliasMdn = "1234567890";

        // Mocked objects
        Connection mockConn = Mockito.mock(Connection.class);
        PreparedStatement mockStmt = Mockito.mock(PreparedStatement.class);
        ResultSet mockRs = Mockito.mock(ResultSet.class);
        dao.setConnections(null, mockConn);

        // Mock static methods
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);

            // Simulate ResultSet with one row
            Mockito.when(mockRs.next()).thenReturn(true, false);
            Mockito.when(mockRs.getString("MDN")).thenReturn(aliasMdn);
            Mockito.when(mockRs.getString("ALIAS_MDN")).thenReturn(aliasMdn);
            // Add more field mocks as needed for KnOPSubsProfileInfoDTO

            // Ensure KnDbUtil.processException returns a valid exception
            dbUtilMock.when(() -> KnDbUtil.processException(
                            Mockito.any(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                    .thenReturn(new KnDAOException("Mocked Exception", "ERR_CODE"));

            KnOPSubsProfileInfoDTO result = dao.retrieveSubscriberInfoByAliasMdn(aliasMdn);

            assertNotNull(result);
            assertEquals(aliasMdn, result.getAliasMdn());
        }
    }

    @Test
    @DisplayName("retrieveSubscriberInfoByAliasMdn returns null if no profile found")
    void testRetrieveSubscriberInfoByAliasMdn_NoProfile() throws Exception {
        // Arrange: Prepare mocks and input
        String aliasMdn = "aliasNotFound";
        Connection mockConnection = mock(Connection.class);
        PreparedStatement mockPreparedStatement = mock(PreparedStatement.class);
        ResultSet mockResultSet = mock(ResultSet.class);
        dao.setConnections(null, mockConnection);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            // No profile found
            when(mockResultSet.next()).thenReturn(false);

            KnOPSubsProfileInfoDTO result = dao.retrieveSubscriberInfoByAliasMdn(aliasMdn);

            assertNull(result); // Should return null

            dbUtilMock.verify(() -> KnDbUtil.closeQueryResources(mockResultSet, mockPreparedStatement, mockConnection));
        }
    }

    @Test
    @DisplayName("retrieveSubscriberInfoByUserId returns null if no profile found")
    void testRetrieveSubscriberInfoByUserId_NoProfile() throws Exception {
        //Prepare mocks and input
        String userId = "notfound";
        Connection mockConn = Mockito.mock(Connection.class);
        PreparedStatement mockStmt = Mockito.mock(PreparedStatement.class);
        ResultSet mockRs = Mockito.mock(ResultSet.class);
        dao.setConnections(null, mockConn);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);

            // Simulate ResultSet with no rows (profile not found)
            Mockito.when(mockRs.next()).thenReturn(false);

            KnOPSubsProfileInfoDTO result = dao.retrieveSubscriberInfoByUserId(userId);

            assertNull(result); // Should return null

            dbUtilMock.verify(() -> KnDbUtil.closeResultSet(mockRs));
            dbUtilMock.verify(() -> KnDbUtil.closeStatement(mockStmt));
            dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockConn));
        }
    }

    @Test
    @DisplayName("selectSubscriberProfile returns profile for valid MDN")
    void testSelectSubscriberProfile_Success() throws Exception {
        // Mock DB objects
        String mdn = "1234567890";
        Connection mockConn = Mockito.mock(Connection.class); // mocks DB connection
        PreparedStatement mockStmt = Mockito.mock(PreparedStatement.class); // mocks statement
        ResultSet mockRs = Mockito.mock(ResultSet.class); // mocks result set
        dao.setConnections(null, mockConn);

        // Mock static DB manager
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn); //returns mock connection

            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt); //returns mock statement
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs); //returns mock result set

            Mockito.when(mockRs.next()).thenReturn(true); //simulates one row found
            Mockito.when(mockRs.getString("MDN")).thenReturn(mdn); //returns mdn value

            KnOPSubsProfileInfoDTO result = dao.selectSubscriberProfile(mdn); //call method under test

            assertNotNull(result); //result should not be null
            assertEquals(mdn, result.getMdn()); //mdn should match

            dbUtilMock.verify(() -> KnDbUtil.closeResultSet(mockRs)); //verify resource cleanup
            dbUtilMock.verify(() -> KnDbUtil.closeStatement(mockStmt));
            dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockConn));
        }
    }

    @Test
    @DisplayName("selectSubscriberProfile throws KnDAOException if no profile found")
    void testSelectSubscriberProfile_RowNotFound() throws Exception {
        String mdn = "notfound";
        Connection mockConn = Mockito.mock(Connection.class);
        PreparedStatement mockStmt = Mockito.mock(PreparedStatement.class);
        ResultSet mockRs = Mockito.mock(ResultSet.class);
        dao.setConnections(null, mockConn);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);

            Mockito.when(mockRs.next()).thenReturn(false); // simulates no row found

            assertThrows(KnDAOException.class, () -> dao.selectSubscriberProfile(mdn)); //should throw exception

            dbUtilMock.verify(() -> KnDbUtil.closeResultSet(mockRs));
            dbUtilMock.verify(() -> KnDbUtil.closeStatement(mockStmt));
            dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockConn));
        }
    }

    @Test
    @DisplayName("retrieveSubscriberInfoByMcpttId returns profile for valid mcpttId")
    void testRetrieveSubscriberInfoByMcpttId_Success() throws Exception {
        //Prepare mocks
        String mcpttId = "mcptt123";
        Connection mockConn = Mockito.mock(Connection.class);
        PreparedStatement mockStmt = Mockito.mock(PreparedStatement.class);
        ResultSet mockRs = Mockito.mock(ResultSet.class);
        dao.setConnections(null, mockConn);

        // Mock static methods
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            // KnDbManager.getSecondaryConnection returns mockConn
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);

            // mockConn.prepareStatement returns mockStmt
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);

            // mockStmt.executeQuery returns mockRs
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);

            // mockRs.next returns true (profile found)
            Mockito.when(mockRs.next()).thenReturn(true);

            // mockRs.getString("MDN") returns mcpttId
            Mockito.when(mockRs.getString("MDN")).thenReturn(mcpttId);

            // KnDbUtil.close* methods do nothing (just verify calls)
            dbUtilMock.when(() -> KnDbUtil.closeResultSet(mockRs)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeStatement(mockStmt)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeConnection(mockConn)).thenCallRealMethod();

            KnOPSubsProfileInfoDTO result = dao.retrieveSubscriberInfoByMcpttId(mcpttId);

            assertNotNull(result);
            assertEquals(mcpttId, result.getMdn());

            // Verify resource cleanup
            dbUtilMock.verify(() -> KnDbUtil.closeResultSet(mockRs));
            dbUtilMock.verify(() -> KnDbUtil.closeStatement(mockStmt));
            dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockConn));
        }
    }

    @Test
    @DisplayName("retrieveSubscriberInfoByMcpttId returns null if no profile found")
    void testRetrieveSubscriberInfoByMcpttId_NoProfile() throws Exception {
        // Prepare mocks
        String mcpttId = "notfound";
        Connection mockConn = Mockito.mock(Connection.class);
        PreparedStatement mockStmt = Mockito.mock(PreparedStatement.class);
        ResultSet mockRs = Mockito.mock(ResultSet.class);
        dao.setConnections(null, mockConn);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);

            // mockRs.next returns false (no profile found)
            Mockito.when(mockRs.next()).thenReturn(false);

            KnOPSubsProfileInfoDTO result = dao.retrieveSubscriberInfoByMcpttId(mcpttId);

            assertNull(result);

            // Verify resource cleanup
            dbUtilMock.verify(() -> KnDbUtil.closeResultSet(mockRs));
            dbUtilMock.verify(() -> KnDbUtil.closeStatement(mockStmt));
            dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockConn));
        }
    }

    @Test
    @DisplayName("selectSubscriberProfileByMCSIds returns list of profiles for valid MCS IDs")
    void testSelectSubscriberProfileByMCSIds_Success() throws Exception {
        // Prepare input and mocks
        List<String> mcsIds = List.of("id1", "id2");
        Connection mockConn = Mockito.mock(Connection.class); // Mock DB connection
        PreparedStatement mockStmt = Mockito.mock(PreparedStatement.class); // Mock statement
        ResultSet mockRs = Mockito.mock(ResultSet.class); // Mock result set
        dao.setConnections(null, mockConn);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             // Mockito.CALLS_REAL_METHODS here
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            // Mock connection
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);

            //Mock JDBC interactions
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);
            Mockito.when(mockRs.next()).thenReturn(true, true, false);
            Mockito.when(mockRs.getString("MDN")).thenReturn("mdn1", "mdn2");

            // Mock processExceptio, use nullable to be safe
            dbUtilMock.when(() -> KnDbUtil.processException(
                    Mockito.any(Exception.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class)
            )).thenAnswer(invocation -> new KnDAOException(KnErrorCodes.DAO.ROW_NOT_FOUND, "Mocked DAO Exception"));

            List<KnOPSubsProfileInfoDTO> result = dao.selectSubscriberProfileByMCSIds(mcsIds);

            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals("mdn1", result.get(0).getMdn());

            // Verify cleanup
            dbUtilMock.verify(() -> KnDbUtil.closeResultSet(mockRs));
            dbUtilMock.verify(() -> KnDbUtil.closeStatement(mockStmt));
            dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockConn));
        }
    }

    @Test
    @DisplayName("selectSubscriberProfileByMCSIds returns empty list if no profiles found")
    void testSelectSubscriberProfileByMCSIds_NoProfiles() throws Exception {
        List<String> mcsIds = List.of("id1");
        Connection mockConn = Mockito.mock(Connection.class);
        PreparedStatement mockStmt = Mockito.mock(PreparedStatement.class);
        ResultSet mockRs = Mockito.mock(ResultSet.class);
        dao.setConnections(null, mockConn);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class, Mockito.CALLS_REAL_METHODS)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenReturn(mockStmt);
            Mockito.when(mockStmt.executeQuery()).thenReturn(mockRs);

            // Simulate no rows found
            Mockito.when(mockRs.next()).thenReturn(false);

            dbUtilMock.when(() -> KnDbUtil.closeResultSet(mockRs)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeStatement(mockStmt)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeConnection(mockConn)).thenCallRealMethod();

            // Mock processException,Use nullable to be safe
            dbUtilMock.when(() -> KnDbUtil.processException(
                    Mockito.any(Exception.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class)
            )).thenAnswer(invocation -> new KnDAOException(KnErrorCodes.DAO.ROW_NOT_FOUND, "Mocked DAO Exception"));

            List<KnOPSubsProfileInfoDTO> result = dao.selectSubscriberProfileByMCSIds(mcsIds);

            assertNotNull(result);
            assertTrue(result.isEmpty());

            dbUtilMock.verify(() -> KnDbUtil.closeResultSet(mockRs));
            dbUtilMock.verify(() -> KnDbUtil.closeStatement(mockStmt));
            dbUtilMock.verify(() -> KnDbUtil.closeConnection(mockConn));
        }
    }

    @Test
    @DisplayName("selectSubscriberProfileByMCSIds throws KnDAOException on SQL error")
    void testSelectSubscriberProfileByMCSIds_SQLException() throws Exception {
        List<String> mcsIds = List.of("id1");
        Connection mockConn = Mockito.mock(Connection.class);
        dao.setConnections(null, mockConn);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenThrow(new SQLException("SQL error"));

            // Mock processException ,Use nullable to be safe
            dbUtilMock.when(() -> KnDbUtil.processException(
                    Mockito.any(Exception.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class)
            )).thenAnswer(invocation -> new KnDAOException(KnErrorCodes.DAO.ROW_NOT_FOUND, "Mocked DAO Exception"));

            assertThrows(KnDAOException.class, () -> dao.selectSubscriberProfileByMCSIds(mcsIds));
        }
    }

    @Test
    @DisplayName("selectSubscriberProfileByMCSIds throws KnDAOException on generic Exception")
    void testSelectSubscriberProfileByMCSIds_GenericException() throws Exception {
        List<String> mcsIds = List.of("id1");
        Connection mockConn = Mockito.mock(Connection.class);
        dao.setConnections(null, mockConn);

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConn)).thenReturn(mockConn);
            Mockito.when(mockConn.prepareStatement(Mockito.anyString())).thenThrow(new RuntimeException("Generic error"));

            // Mock processException,Use nullable to be safe
            dbUtilMock.when(() -> KnDbUtil.processException(
                    Mockito.any(Exception.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class),
                    Mockito.nullable(String.class)
            )).thenAnswer(invocation -> new KnDAOException(KnErrorCodes.DAO.ROW_NOT_FOUND, "Mocked DAO Exception"));

            assertThrows(KnDAOException.class, () -> dao.selectSubscriberProfileByMCSIds(mcsIds));
        }
    }

  /*  @Test
    @DisplayName("Returns signaling card name when found")
    void testRetrieveSignalingCardName_Found() throws Exception {
        String pttServerId = "server1";
        String expectedName = "CardName";

        // Mock static KnDbManager.getPrimaryConnection
        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(mockConnection);

            // PrepareStatement returns mockPreparedStatement
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);

            // Set parameter
            doNothing().when(mockPreparedStatement).setString(1, pttServerId);

            // ExecuteQuery returns mockResultSet
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            // ResultSet has one row with SIGNALINGCARD_NAME
            when(mockResultSet.next()).thenReturn(true, false);
            when(mockResultSet.getString("SIGNALINGCARD_NAME")).thenReturn(expectedName);

            // Resource cleanup
            dbUtilMock.when(() -> KnDbUtil.closeResultSet(mockResultSet)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeStatement(mockPreparedStatement)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeConnection(mockConnection)).thenCallRealMethod();

            String result = dao.retrieveSignalingCardName(pttServerId);

            assertEquals(expectedName, result);

            // Verify resource cleanup
            dbUtilMock.verify(() -> KnDbUtil.closeQueryResources(mockResultSet, mockPreparedStatement, mockConnection));
        }
    }
*/
  /*  @Test
    @DisplayName("Returns null when no signaling card name found")
    void testRetrieveSignalingCardName_NotFound() throws Exception {
        String pttServerId = "server2";

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(mockConnection);

            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            doNothing().when(mockPreparedStatement).setString(1, pttServerId);
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            // ResultSet has no rows
            when(mockResultSet.next()).thenReturn(false);

            dbUtilMock.when(() -> KnDbUtil.closeResultSet(mockResultSet)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeStatement(mockPreparedStatement)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeConnection(mockConnection)).thenCallRealMethod();

            String result = dao.retrieveSignalingCardName(pttServerId);

            assertNull(result);

            dbUtilMock.verify(() -> KnDbUtil.closeQueryResources(mockResultSet, mockPreparedStatement, mockConnection));
        }
    }*/

   /* @Test
    @DisplayName("Throws KnDAOException on SQL error")
    void testRetrieveSignalingCardName_SQLException() throws Exception {
        String pttServerId = "server3";

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class);
             MockedStatic<KnXDMConfigLoader> configLoaderMock = Mockito.mockStatic(KnXDMConfigLoader.class)) {

            dbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(mockConnection);

            // PrepareStatement throws SQLException
            when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("SQL error"));

            // Mock KnXDMConfigLoader.getPoCPTTServerId for error handling
            configLoaderMock.when(KnXDMConfigLoader::getPoCPTTServerId).thenReturn("POC_ID");

            // Mock KnDbUtil.processException to return KnDAOException
            dbUtilMock.when(() -> KnDbUtil.processException(
                    any(Exception.class),
                    anyString(),
                    anyString(),
                    any(),
                    any())
            ).thenReturn(new KnDAOException("Failed while retrieving the signaling card info", "ERR_CODE"));

            // Assert exception thrown
            assertThrows(KnDAOException.class, () -> dao.retrieveSignalingCardName(pttServerId));
        }
    }*/

 /*   @Test
    @DisplayName("Throws KnDAOException on generic Exception")
    void testRetrieveSignalingCardName_GenericException() throws Exception {
        String pttServerId = "server4";

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class);
             MockedStatic<KnXDMConfigLoader> configLoaderMock = Mockito.mockStatic(KnXDMConfigLoader.class)) {

            dbManagerMock.when(KnDbManager::getPrimaryConnection).thenReturn(mockConnection);

            // PrepareStatement throws RuntimeException
            when(mockConnection.prepareStatement(anyString())).thenThrow(new RuntimeException("Generic error"));

            configLoaderMock.when(KnXDMConfigLoader::getPoCPTTServerId).thenReturn("POC_ID");

            dbUtilMock.when(() -> KnDbUtil.processException(
                    any(Exception.class),
                    anyString(),
                    anyString(),
                    any(),
                    any())
            ).thenReturn(new KnDAOException("Failed while retrieving the signaling card info", "ERR_CODE"));

            assertThrows(KnDAOException.class, () -> dao.retrieveSignalingCardName(pttServerId));
        }
    }*/

    @Test
    @DisplayName("Returns TPUserAccount map for valid MDNs")
    void testRetrieveTPUserAccountForMDNs_Success() throws Exception {
        List<String> mdns = Arrays.asList("mdn1", "mdn2");

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class);
             MockedStatic<KnXDMConfigLoader> configLoaderMock = Mockito.mockStatic(KnXDMConfigLoader.class)) {

            // Mock static DB connection
            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            // Mock query formation
            dbUtilMock.when(() -> KnDbUtil.formCommaSeperatedQuesMarks(eq(mdns), anyString(), anyString()))
                    .thenReturn("SELECT ... WHERE MDN IN (?,?)");

            // Mock prepared statement and parameter setting
            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            doNothing().when(mockPreparedStatement).setString(anyInt(), anyString());

            // Mock result set
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
            when(mockResultSet.next()).thenReturn(true, true, false);
            when(mockResultSet.getString("MDN")).thenReturn("mdn1", "mdn1", "mdn2", "mdn2");
            when(mockResultSet.getString("THIRD_PARTY_USER")).thenReturn("tpUser1", "tpUser2");
            when(mockResultSet.getString("THIRD_PARTY_ACCT_ID")).thenReturn("tpAcct1", "tpAcct2");

            // Mock resource cleanup
            dbUtilMock.when(() -> KnDbUtil.closeResultSet(mockResultSet)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeStatement(mockPreparedStatement)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeConnection(mockConnection)).thenCallRealMethod();

            Map<String, KnTPUserAccountDTO> result = dao.retrieveTPUserAccountForMDNs(mdns);

            // Assert result
            assertEquals(2, result.size());
            assertNotNull(result.get("mdn1"), "mdn1 should be present in result");
            assertEquals("tpUser1", result.get("mdn1").getTpUser());
            assertNotNull(result.get("mdn2"), "mdn2 should be present in result");
            assertEquals("tpAcct2", result.get("mdn2").getTpAccount());

            // Verify resource cleanup
            dbUtilMock.verify(() -> KnDbUtil.closeQueryResources(mockResultSet, mockPreparedStatement, mockConnection));
        }
    }

    @Test
    @DisplayName("Throws KnDAOException on SQL error")
    void testRetrieveTPUserAccountForMDNs_SQLException() throws Exception {
        List<String> mdns = List.of("mdn1");

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class);
             MockedStatic<KnXDMConfigLoader> configLoaderMock = Mockito.mockStatic(KnXDMConfigLoader.class)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            dbUtilMock.when(() -> KnDbUtil.formCommaSeperatedQuesMarks(anyList(), anyString(), anyString()))
                    .thenReturn("SELECT ... WHERE MDN IN (?)");

            // PrepareStatement throws SQLException
            when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("SQL error"));

            // Mock error handling
            configLoaderMock.when(KnXDMConfigLoader::getPoCPTTServerId).thenReturn("POC_ID");
            dbUtilMock.when(() -> KnDbUtil.processException(
                    any(SQLException.class),
                    anyString(),
                    anyString(),
                    any(),
                    any())
            ).thenReturn(new KnDAOException("Failed to retrieve TPUser Accounts for MDN", "ERR_CODE"));

            // Assert exception thrown
            assertThrows(KnDAOException.class, () -> dao.retrieveTPUserAccountForMDNs(mdns));
        }
    }

    @Test
    @DisplayName("Returns empty map if no records found")
    void testRetrieveTPUserAccountForMDNs_NoRecords() throws Exception {
        List<String> mdns = List.of("mdn1");

        try (MockedStatic<KnDbManager> dbManagerMock = Mockito.mockStatic(KnDbManager.class);
             MockedStatic<KnDbUtil> dbUtilMock = Mockito.mockStatic(KnDbUtil.class)) {

            dbManagerMock.when(() -> KnDbManager.resolveSecondaryConnection(mockConnection)).thenReturn(mockConnection);

            dbUtilMock.when(() -> KnDbUtil.formCommaSeperatedQuesMarks(anyList(), anyString(), anyString()))
                    .thenReturn("SELECT ... WHERE MDN IN (?)");

            when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
            doNothing().when(mockPreparedStatement).setString(anyInt(), anyString());
            when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

            // No rows found
            when(mockResultSet.next()).thenReturn(false);

            dbUtilMock.when(() -> KnDbUtil.closeResultSet(mockResultSet)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeStatement(mockPreparedStatement)).thenCallRealMethod();
            dbUtilMock.when(() -> KnDbUtil.closeConnection(mockConnection)).thenCallRealMethod();

            Map<String, KnTPUserAccountDTO> result = dao.retrieveTPUserAccountForMDNs(mdns);

            assertTrue(result.isEmpty());

            dbUtilMock.verify(() -> KnDbUtil.closeQueryResources(mockResultSet, mockPreparedStatement, mockConnection));
        }
    }

   /* @Test
    void testRetrieveRoamingClusterId() throws Exception {
        // Mock data
        int clusterId1 = 1;
        String clusterName1 = "Cluster A";
        int clusterId2 = 2;
        String clusterName2 = "Cluster B";

        // Mock behavior
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, true, false);
        when(mockResultSet.getInt("CLUSTERID")).thenReturn(clusterId1, clusterId2);
        when(mockResultSet.getString("CLUSTERNAME")).thenReturn(clusterName1, clusterName2);

        // Mock static method for connection retrieval
        try (var mockedStatic = mockStatic(KnDbManager.class)) {
            mockedStatic.when(KnDbManager::getPrimaryConnection).thenReturn(mockConnection);

            // Call the method
            Map<Integer, String> result = dao.retrieveRoamingClusterId();

            // Assertions
            assertNotNull(result);
            assertEquals(2, result.size());
            assertEquals(clusterName1, result.get(clusterId1));
            assertEquals(clusterName2, result.get(clusterId2));

            // Verify interactions
            verify(mockConnection).prepareStatement(anyString());
            verify(mockPreparedStatement).executeQuery();
            verify(mockResultSet, times(3)).next();
        }
    }*/
}
