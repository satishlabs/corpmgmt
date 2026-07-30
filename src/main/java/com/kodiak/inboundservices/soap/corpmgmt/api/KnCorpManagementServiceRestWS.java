/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.api;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil.*;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.web.bind.annotation.RequestMethod.DELETE;
import static org.springframework.web.bind.annotation.RequestMethod.GET;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

import java.io.IOException;
import java.util.Map;

import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnGetDeviceInfoRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.*;
import com.kodiak.inboundservices.soap.corpmgmt.services.impl.*;
import com.kodiak.inboundservices.soap.corpmgmt.util.*;

import com.kodiak.microservices.platform.normalization.KnNormException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.req.KnJsonmarkSubsForDeletionRequest;
import com.kodiak.inboundservices.soap.corpmgmt.beans.resp.KnLicensePacksProfResponse;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.microservices.platform.logger.KnLogger;

/**
 * ************************************************************************
 * <p>
 * File name:  KnCorpManagementServiceRestWS.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

@RestController
@RequestMapping(value = "/RestPoCCorp", produces = {APPLICATION_JSON_VALUE})
//@Api(value = "PoCCorp RESTFul WebServices", description = "Corporate REST Interface")
@Schema(description = "Corporate REST Interface")
public class KnCorpManagementServiceRestWS {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpManagementServiceRestWS.class);
    private static KnActivationMgmtService activationMgmtService;
    private static KnCorpContactMgmtService contactService;
    private static KnCorpGenericService genericService;
    private static KnCorpGroupMgmtService groupService;
    private static KnCorpSublistMgmtService sublistService;
    private static KnCorpSubsMgmtService subsMgmtService;
    private static KnPamSubsManagementService subsManagementService;
    private static KnCorpOsmService osmService;
    private static KnCorpUserProfileService userProfileService;
    private static KnGroupProfileMgmtService groupProfileService;
    private static KnCorpDeviceProfileMgmtService deviceProfileMgmtService;
    private static KnCorpStatsMgmtService statsProfileMgmtService;
    private KnThrottleLimiter simpleRateLimiter;
    private static  KnCorpPttSettingMgmtService pttSettingMgmtService;

    public KnCorpManagementServiceRestWS() throws KnException {
        knLogger.debug("KnCorpManagementServiceRestWS", "Constructor");
        KnCorpServiceInitialiser serviceInitialiser = KnCorpServiceInitialiser.getInstance();
        contactService = serviceInitialiser.getCorpContactService();
        activationMgmtService = serviceInitialiser.getActMgmtService();
        genericService = serviceInitialiser.getCorpGenericService();
        groupService = serviceInitialiser.getCorpGroupService();
        sublistService = serviceInitialiser.getCorpSublistService();
        subsMgmtService = serviceInitialiser.getSubsMgmtService();
        KnReqResPopulationUtil.getInstance();
        subsManagementService = serviceInitialiser.getPamSubMgmtService();
        osmService = serviceInitialiser.getOsmService();
        userProfileService = serviceInitialiser.getUserProfileService();
        groupProfileService = serviceInitialiser.getGroupProfileService();
        deviceProfileMgmtService = serviceInitialiser.getDeviceProfileMgmtService();
        statsProfileMgmtService = serviceInitialiser.getStatsProfileMgmtService();
        simpleRateLimiter = KnThrottleLimiter.create(com.kodiak.common.util.KnXDMConfigLoader.getAsyncopThrottleRequestCount(),
                com.kodiak.common.util.KnXDMConfigLoader.getAsyncopThrottleRequestPerTimeinsec());
        pttSettingMgmtService = serviceInitialiser.getPttSettingMgmtService();
    }

    /**
     * Health Ping:
     * 1. isAlive : "http://localhost:8080/RestPoCCorp/isAlive" : GET : "Get the running status of deployed web services"
     */
    @RequestMapping(value = "/isAlive", method = GET)
    @Operation(description = "Get the Status of Web services",
            summary = "Get the running status of deployed web services", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public
    @ResponseBody
    ResponseEntity<KnStatusInfo> isAlive() {
        final String methodName = "isAlive()";
        knLogger.debug(methodName, "ENTRY : ");
        KnStatusInfo statusInfo = new KnStatusInfo();
        statusInfo.setCode(KnCorpServiceConstants.SUCCESS_CODE);
        statusInfo.setMessage(KnCorpServiceConstants.SUCCESS_MESSAGE);
        knLogger.debug(methodName, "Response : statusInfo - ", statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.OK);
    }

    /**
     * Activation Management:
     * 2. generateActivationCode : "http://localhost:8080/RestPoCCorp/generateActivationCode" : POST : "Interface to generate the Activation code for clients"
     */
    @RequestMapping(value = "/generateActivationCode", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to generate the Activation code for clients",
            summary = "Interface to generate the Activation code for clients. " +
                    "Activation code can be generated/regenerated for all type of clients except Web Dispatcher Client",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonActCodeResponse> generateActivationCode(
            @Parameter(description = "generateActCodeRequest: it contains the request params which is needed to process the generateActivationCode request")
            @RequestBody KnJsonGenerateActCodeRequest generateActCodeRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "generateActivationCode()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", generateActCodeRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(generateActCodeRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(generateActCodeRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/generateActivationCode");
        KnJsonActCodeResponse actCodeResponse = (KnJsonActCodeResponse) activationMgmtService.generateActCode(txnInfo, authInfo, headersMap,
                generateActCodeRequest.getCorpId(), generateActCodeRequest.getMdn(), generateActCodeRequest.getLang(),
                inContextIdInfo(generateActCodeRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : actCodeResponse - ", actCodeResponse);
        actCodeResponse.setTransactionInfo(transactionInfo(txnInfo));
        actCodeResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonActCodeResponse>(actCodeResponse, HttpStatus.valueOf((!actCodeResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Activation Management:
     * 3. generateActivationCodes : "http://localhost:8080/RestPoCCorp/generateActivationCodes" : POST : "Interface to generate the Activation codes for multiple clients"
     */
    @RequestMapping(value = "/generateActivationCodes", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to generate the Activation codes for multiple clients",
            summary = "Interface to generate the Activation codes for multiple clients. " +
                    "Activation code can be generated/regenerated for all type of clients except Web Dispatcher Client",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonActCodeListResponse> generateActivationCodes(
            @Parameter(description = "generateActCodesRequest: it contains the request params which is needed to process the generateActivationCodes request")
            @RequestBody KnJsonGenerateActivationCodesRequest generateActCodesRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "generateActivationCode()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", generateActCodesRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(generateActCodesRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(generateActCodesRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/generateActivationCodes");
        KnJsonActCodeListResponse actCodesResponse = (KnJsonActCodeListResponse) activationMgmtService.generateActivationCodes(txnInfo,
                authInfo, headersMap, generateActCodesRequest.getCorpId(), stringArrayInfo(generateActCodesRequest.getMdnList()),
                generateActCodesRequest.getCountryCode(), generateActCodesRequest.getLang(), inContextIdInfo(generateActCodesRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : actCodesResponse - ", actCodesResponse);
        actCodesResponse.setTransactionInfo(transactionInfo(txnInfo));
        actCodesResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonActCodeListResponse>(actCodesResponse, HttpStatus.valueOf((!actCodesResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Activation Management:
     * 4. getMailInfo : "http://localhost:8080/RestPoCCorp/getMailInfo" : POST : "Interface to retrieve the Mail info"
     */
    @RequestMapping(value = "/getMailInfo", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve the Mail info",
            summary = "Interface to retrieve the Mail info for client. ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonMailInfoResponse> getMailInfo(
            @Parameter(description = "getMailInfo: it contains the request params which is needed to process the getMailInfo request")
            @RequestBody KnJsonGetMailInfoRequest getMailInfoRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getMailInfo()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getMailInfoRequest.getCorpId());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getMailInfo");
        KnTransactionInfo txnInfo = transactionInfo(getMailInfoRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getMailInfoRequest.getAuthInfo());
        KnJsonMailInfoResponse mailInfoResponse = (KnJsonMailInfoResponse) activationMgmtService.getMailInfo(txnInfo,
                authInfo, headersMap, getMailInfoRequest.getCorpId(), stringArrayInfo(getMailInfoRequest.getMdnList()), getMailInfoRequest.getCountryCode(),
                getMailInfoRequest.getLang(), inContextIdInfo(getMailInfoRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : mailInfoResponse - ", mailInfoResponse);
        mailInfoResponse.setTransactionInfo(transactionInfo(txnInfo));
        mailInfoResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonMailInfoResponse>(mailInfoResponse, HttpStatus.valueOf((!mailInfoResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Activation Management:
     * 5. sendActivationMail : "http://localhost:8080/RestPoCCorp/sendActivationMail" : POST : "Interface to save and send the Activation codes"
     */
    @RequestMapping(value = "/sendActivationMail", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to save and send the Activation codes",
            summary = "Interface to save and send the Activation codes to client. ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> sendActivationMail(
            @Parameter(description = "sendActivationMail: it contains the request params which is needed to process the sendActivationMail request")
            @RequestBody KnJsonSendActMailRequest sendActMailRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "sendActivationMail()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", sendActMailRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(sendActMailRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(sendActMailRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/sendActivationMail");
        KnStatusInfo sendActivationMail = activationMgmtService.sendActivationMail(txnInfo, authInfo, headersMap, sendActMailRequest.getCorpId(),
                sendActMailRequest.getMdn(), sendActMailRequest.getFirstName(), sendActMailRequest.getLastName(), sendActMailRequest.getActivationCode(),
                jsonToXmlMailInfo(sendActMailRequest.getMailInfo()), inContextIdInfo(sendActMailRequest.getInContextIdInfo()), sendActMailRequest.getParentId(),
                sendActMailRequest.getClientType(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : sendActivationMail - ", sendActivationMail);
        sendActivationMail.setTransactionInfo(transactionInfo(txnInfo));
        sendActivationMail.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(sendActivationMail, HttpStatus.valueOf((!sendActivationMail
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 6. getMasterList : "http://localhost:8080/RestPoCCorp/getMasterList" : POST : "Interface to retrieve the list of contacts for the Corporate Admin"
     */
    @RequestMapping(value = "/getMasterList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve contacts for CAT",
            summary = "Interface to retrieve the list of contacts for the Corporate Admin", responses =
            {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSubscriberInfoListResponse> getMasterList(
            /*@ApiParam(value = "The Corporate Id of the Corporation", required = true) @RequestParam("corpId") String corpId,
            @ApiParam(value = "Subscriber's categorization: 0 – All (Valid only for Small Corporates)\n" +
                    "1 – Internal Subscribers\n" +
                    "2 – External Contacts (Kodiak)\n" +
                    "3 – External Subscribers\n", allowableValues = "0, 1, 2, 3") @RequestParam("filterType") Optional<String> filterType,
            @ApiParam(value = "Indicates the next index from which fetching to be performed") @RequestParam("nextToken") Optional<String> nextToken,
            @ApiParam(value = "Indicates the size of the current fetch. Max value supported is configurable") @RequestParam("fetchSize") Optional<String> fetchSize,
            @ApiParam(value = "Subscriber's sorting: 0 – No sorting \n" +
                    "1 – Sort by MDN\n" +
                    "2 – Sort by Name\n", allowableValues = "0, 1, 2") @RequestParam("sortType") Optional<String> sortType,*/
            @Parameter(description = "masterListRequestBody: it contains the request params which is needed to process the GetMasterList request")
            @RequestBody KnJsonGetMasterListRequest masterListRequestBody, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getMasterList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", masterListRequestBody.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(masterListRequestBody.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(masterListRequestBody.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getMasterList");
        KnJsonSubscriberInfoListResponse subscriberInfoListResponse = (KnJsonSubscriberInfoListResponse) contactService.getMasterList(txnInfo,
                authInfo, headersMap, masterListRequestBody.getCorpId(), masterListRequestBody.getFilterType(), masterListRequestBody.getNextToken(),
                masterListRequestBody.getFetchSize(), masterListRequestBody.getSortType(), stringArrayInfo(masterListRequestBody.getIdList()),
                masterListRequestBody.getInContextId(), masterListRequestBody.getIdType(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response code: ", (subscriberInfoListResponse != null &&
                subscriberInfoListResponse.getCode() != null) ? subscriberInfoListResponse.getCode() : "null");
        knLogger.debug(methodName, "Response : subscriberInfoListResponse - ", subscriberInfoListResponse);
        subscriberInfoListResponse.setTransactionInfo(transactionInfo(txnInfo));
        subscriberInfoListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSubscriberInfoListResponse>(subscriberInfoListResponse, HttpStatus.valueOf((!subscriberInfoListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 7. getSubscriberContactList : "http://localhost:8080/RestPoCCorp/getSubscriberContactList" : POST : "Interface to retrieve contacts for Subscriber"
     */
    @RequestMapping(value = "/getSubscriberContactList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve contacts for Subscriber",
            summary = "Interface to fetch the list of contacts for a specific Subscriber. " +
                    "The Contact list contains all the contacts and Sublists associated with the Subscriber", responses =
            {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSubscriberContactInfoListResponse> getSubscriberContactList(
            @Parameter(description = "getSubscriberContactListRequestBody: it contains the request params which is needed to process the getSubscriberContactList request")
            @RequestBody KnJsonGetContactListRequest contactListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscriberContactList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", contactListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(contactListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(contactListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscriberContactList");
        KnJsonSubscriberContactInfoListResponse subscriberContactInfoListResponse = (KnJsonSubscriberContactInfoListResponse) contactService.getSubscriberContactList(txnInfo,
                authInfo, headersMap, contactListRequest.getCorpId(), contactListRequest.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_REST, inContextIdInfo(contactListRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : subscriberContactInfoListResponse - ", subscriberContactInfoListResponse);
        subscriberContactInfoListResponse.setTransactionInfo(transactionInfo(txnInfo));
        subscriberContactInfoListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSubscriberContactInfoListResponse>(subscriberContactInfoListResponse, HttpStatus.valueOf((!subscriberContactInfoListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 8. modifySubscriberContacts : "http://localhost:8080/RestPoCCorp/modifySubscriberContacts" : POST : "Interface to modify the contacts of a specific Subscriber.
     * It allows addition and removal of Contacts and Sublists to and from the Subscriber"
     */
    @RequestMapping(value = "/modifySubscriberContacts", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to modify the contacts of a specific Subscriber",
            summary = "Interface to modify the contacts of a specific Subscriber. " +
                    "It allows addition and removal of Contacts and Sublists to and from the Subscriber", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifySubscriberContacts(
            @Parameter(description = "modifySubscriberContactsRequestBody: it contains the request params which is needed to process the modifySubscriberContacts request")
            @RequestBody KnJsonModifySubscContactsRequest modifySubscContactsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "modifySubscriberContacts()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", modifySubscContactsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(modifySubscContactsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(modifySubscContactsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifySubscriberContacts");
        KnStatusInfo statusInfo = contactService.modifySubscriberContacts(txnInfo, authInfo, headersMap, modifySubscContactsRequest.getCorpId(),
                modifySubscContactsRequest.getSubscriberMdn(), stringArrayInfo(modifySubscContactsRequest.getAddedMdnList()),
                stringArrayInfo(modifySubscContactsRequest.getRemovedMdnList()), stringArrayInfo(modifySubscContactsRequest.getAddedSublistIds()),
                stringArrayInfo(modifySubscContactsRequest.getRemovedSublistIds()), inContextIdInfo(modifySubscContactsRequest.getInContextIdInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : modifySubscContactsStatusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }


    /**
     * Contact Management:
     * 9. addExternalContacts : "http://localhost:8080/RestPoCCorp/addExternalContacts" : POST : "Interface to add external contacts to the Corporate"
     */
    @RequestMapping(value = "/addExternalContacts", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to add external contacts to the Corporate",
            summary = "Interface to add external contacts to the Corporate, " +
                    "It allows addition of subscriber from one corporate to another corporate", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> addExternalContacts(
            @Parameter(description = "addExternalContactsRequestBody: it contains the request params which is needed to process the addExternalContacts request")
            @RequestBody KnJsonAddExtContactsRequest addExtContactsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "addExternalContacts()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", addExtContactsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(addExtContactsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(addExtContactsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/addExternalContacts");
        KnStatusInfo statusInfo = contactService.addExternalContacts(txnInfo, authInfo, headersMap, addExtContactsRequest.getCorpId(),
                extSubsList(addExtContactsRequest.getExtSubsList()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : addExternalContactsStatusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 10. modifyExternalContact : "http://localhost:8080/RestPoCCorp/modifyExternalContact" : POST : "Interface to modify the contact name for an external contact"
     */
    @RequestMapping(value = "/modifyExternalContact", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to modify the contact name for an external contact",
            summary = "Interface to modify the contact name for an external contact, " +
                    "It allows modification of name for already added external contact", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifyExternalContact(
            @Parameter(description = "modifyExternalContactRequestBody: it contains the request params which is needed to process the modifyExternalContact request")
            @RequestBody KnJsonModifyExtContactRequest modifyExtContactRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "modifyExternalContact()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", modifyExtContactRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(modifyExtContactRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(modifyExtContactRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifyExternalContact");
        KnStatusInfo statusInfo = contactService.modifyExternalContacts(txnInfo, authInfo, headersMap, modifyExtContactRequest.getCorpId(),
                modifyExtContactRequest.getMdn(), modifyExtContactRequest.getAliasMdn(), modifyExtContactRequest.getUserId(),
                modifyExtContactRequest.getNewContactName(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : modifyExternalContactStatusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 11. removeExternalContacts : "http://localhost:8080/RestPoCCorp/removeExternalContacts" : POST : "Interface to remove a list of external contacts from the Corporate"
     */
    @RequestMapping(value = "/removeExternalContacts", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to remove a list of external contacts from the Corporate",
            summary = "Interface to remove a list of external contacts from the Corporate, " +
                    "It allows removal of already added external contact from corporate", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> removeExternalContacts(
            @Parameter(description = "removeExternalContactsRequestBody: it contains the request params which is needed to process the removeExternalContacts request")
            @RequestBody KnJsonRemoveExtContactRequest removeExtContactRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "removeExternalContacts()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", removeExtContactRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(removeExtContactRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(removeExtContactRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/removeExternalContacts");
        KnStatusInfo statusInfo = contactService.removeExternalContacts(txnInfo, authInfo, headersMap, removeExtContactRequest.getCorpId(),
                stringArrayInfo(removeExtContactRequest.getMdnList()), stringArrayInfo(removeExtContactRequest.getAliasMdnList()),
                stringArrayInfo(removeExtContactRequest.getUserIdList()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : removeExternalContactsStatusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 12. getExternalContactDetails : "http://localhost:8080/RestPoCCorp/getExternalContactDetails" : POST : "Interface to
     * fetch the external contact details for a list of external contact mdns"
     */
    @RequestMapping(value = "/getExternalContactDetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the external contact details for a list of external contact mdns",
            summary = "Interface to fetch the external contact details for a list of external contact mdns, " +
                    "It allows to get the external contacts details from server", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonExtSubsListResponse> getExternalContactDetails(
            @Parameter(description = "getExternalContactDetailsRequestBody: it contains the request params which is needed to process the getExternalContactDetails request")
            @RequestBody KnJsonGetExtContactDetailsRequest getExtContactDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getExternalContactDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getExtContactDetailsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getExtContactDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getExtContactDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getExternalContactDetails");
        KnJsonExtSubsListResponse extSubsListResponse = (KnJsonExtSubsListResponse) contactService.getExternalContactDetails(txnInfo,
                authInfo, headersMap, getExtContactDetailsRequest.getCorpId(), stringArrayInfo(getExtContactDetailsRequest.getMdnList()),
                stringArrayInfo(getExtContactDetailsRequest.getAliasMdnList()), stringArrayInfo(getExtContactDetailsRequest.getUserIdList()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : extSubsListResponse - ", extSubsListResponse);
        extSubsListResponse.setTransactionInfo(transactionInfo(txnInfo));
        extSubsListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonExtSubsListResponse>(extSubsListResponse, HttpStatus.valueOf((!extSubsListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 13. getSubscSpecificContactList : "http://localhost:8080/RestPoCCorp/getSubscSpecificContactList" : POST : "Interface to fetch the list of contacts for a specific Subscriber"
     */
    @RequestMapping(value = "/getSubscSpecificContactList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the list of contacts for a specific Subscriber",
            summary = "Interface to fetch the list of contacts for a specific Subscriber. The Contact list contains " +
                    "filtered/truncated list of contacts of the Subscriber w.r.t. the max contacts limit for a Subscriber", responses
            = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonContactInfoListResponse> getSubscSpecificContactList(
            @Parameter(description = "getSubscSpecificContactListRequestBody: it contains the request params which is needed to process the getSubscSpecificContactList request")
            @RequestBody KnJsonGetContactListRequest getContactListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscSpecificContactList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getContactListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getContactListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getContactListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscSpecificContactList");
        KnJsonContactInfoListResponse contactDetails = (KnJsonContactInfoListResponse) contactService.getSubscSpecificContactList(txnInfo,
                authInfo, headersMap, getContactListRequest.getCorpId(), getContactListRequest.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_REST,
                inContextIdInfo(getContactListRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : contactDetails - ", contactDetails);
        contactDetails.setTransactionInfo(transactionInfo(txnInfo));
        contactDetails.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonContactInfoListResponse>(contactDetails, HttpStatus.valueOf((!contactDetails
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Non-CAT API
     * Contact Management:
     * 14. getSubsContactList : "http://localhost:8080/RestPoCCorp/getSubsContactList" : POST : "Interface to fetch the list of contacts for a specific Subscriber"
     */
    @RequestMapping(value = "/getSubsContactList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    /*@Operation(description = "Interface to fetch the list of contacts for a specific Subscriber",
            summary = "Interface to fetch the list of contacts for a specific Subscriber. The Contact list contains " +
                    "filtered/truncated list of contacts of the Subscriber w.r.t. the max contacts limit for a Subscriber", response = KnJsonContactInfoListResponse.class)
    @ApiResponses(value = {@ApiResponse(code = KnCorpServiceConstants.S_OK, message = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_BAD_REQUEST, message = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_NOT_FOUND, message = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_REQUEST_TIMEOUT, message = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_CONFLICT, message = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, message = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})*/
    public ResponseEntity<KnJsonContactInfoListResponse> getSubsContactList(
            /*@ApiParam(value = "getSubsContactListRequestBody: it contains the request params which is needed to process the getSubsContactList request")*/
            @RequestBody KnJsonGetContactListRequest getContactListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubsContactList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getContactListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getContactListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getContactListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubsContactList");
        KnJsonContactInfoListResponse contactDetails = (KnJsonContactInfoListResponse) contactService.getSubsContactList(txnInfo,
                authInfo, headersMap, getContactListRequest.getCorpId(), getContactListRequest.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : contactDetails - ", contactDetails);
        contactDetails.setTransactionInfo(transactionInfo(txnInfo));
        contactDetails.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonContactInfoListResponse>(contactDetails, HttpStatus.valueOf((!contactDetails
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 15. getSubsrReverseContacts : "http://localhost:8080/RestPoCCorp/getSubsrReverseContacts" : POST : "Interface to fetch the
     * list of subscribers to whom a specific Subscriber is assigned as contact (private contact)"
     */
    @RequestMapping(value = "/getSubsrReverseContacts", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the list of subscribers to whom a specific Subscriber is assigned as contact (private contact)",
            summary = "Interface to fetch the list of subscribers to whom a specific Subscriber is assigned as contact (private contact). " +
                    "This operation supports for both internal and external contacts", responses
            = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonReverseContactResponse> getSubsrReverseContacts(
            @Parameter(description = "getSubsrReverseContactsRequestBody: it contains the request params which is needed to process the getSubsrReverseContacts request")
            @RequestBody KnJsonSubscriberGroupListRequest subscriberGroupListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubsrReverseContacts()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscriberGroupListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscriberGroupListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscriberGroupListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubsrReverseContacts");
        KnJsonReverseContactResponse reverseContacts = (KnJsonReverseContactResponse) contactService.getSubsrReverseContacts(txnInfo,
                authInfo, headersMap, subscriberGroupListRequest.getCorpId(), subscriberGroupListRequest.getSubscriberMdn(),
                inContextIdInfo(subscriberGroupListRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : reverseContacts - ", reverseContacts);
        reverseContacts.setTransactionInfo(transactionInfo(txnInfo));
        reverseContacts.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonReverseContactResponse>(reverseContacts, HttpStatus.valueOf((!reverseContacts
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Management:
     * 16. removeSubscribersContacts : "http://localhost:8080/RestPoCCorp/removeSubscribersContacts" : POST : "Interface to remove all the contacts for the subscribers"
     */
    @RequestMapping(value = "/removeSubscribersContacts", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to remove all the contacts for the subscribers",
            summary = "Interface to remove all the contacts for the subscribers. This includes the private list member removal and " +
                    "the sublist distribution removal. The contact count becomes 0 after this call", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> removeSubscribersContacts(
            @Parameter(description = "removeSubscribersContactsRequestBody: it contains the request params which is needed to process the removeSubscribersContacts request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "removeSubscribersContacts()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/removeSubscribersContacts");
        KnStatusInfo statusInfo = contactService.removeSubscribersContacts(txnInfo, authInfo, headersMap, subscribersRequest.getCorpId(),
                subscribersRequest.getSubscriberMdn(), inContextIdInfo(subscribersRequest.getInContextIdInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : reverseContacts - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Generic Service Management:
     * 17. authenticate : "http://localhost:8080/RestPoCCorp/authenticate" : POST : "Interface to authenticate the Corporation"
     */
    @RequestMapping(value = "/authenticate", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to authenticate the Corporation",
            summary = "Interface to authenticate the Corporation. This interface is invoked by the Corporate Management client " +
                    "Tool when it receives the first request launching the CAT tool. The request comes with a list of FAN or " +
                    "BAN information or the external Corporate Id", responses =
            {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonAuthResponse> authenticate(
            @Parameter(description = "authenticateRequestBody: it contains the request params which is needed to process the authenticate request")
            @RequestBody KnJsonAuthenticateRequest authenticateRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "authenticate()";
        knLogger.info(methodName, "ENTRY : ", "extCorpId:-", authenticateRequest.getExtCorpId());
        KnTransactionInfo txnInfo = transactionInfo(authenticateRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(authenticateRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/authenticate");
        KnJsonAuthResponse authResponse = (KnJsonAuthResponse) genericService.authenticate(txnInfo, authInfo, headersMap, authenticateRequest.getExtCorpId(),
                authenticateRequest.getInContextId(), authenticateRequest.getIdType(), stringArrayInfo(authenticateRequest.getIdList()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : authResponse - ", authResponse);
        authResponse.setTransactionInfo(transactionInfo(txnInfo));
        authResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonAuthResponse>(authResponse, HttpStatus.valueOf((!authResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Generic Service Management:
     * 18. getCorpHierarchy : "http://localhost:8080/RestPoCCorp/getCorpHierarchy" : POST : "Interface to retrieve all the id details list for a Corporation"
     */
    @RequestMapping(value = "/getCorpHierarchy", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve all the id details list for a Corporation",
            summary = "Interface to retrieve all the id details list for a Corporation. This request comes with the internal corpId of the Corporation. " +
                    "MasterList versionId is not required to be passed for this API", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonCorpHierarchyResponse> getCorpHierarchy(
            @Parameter(description = "getCorpHierarchyRequestBody: it contains the request params which is needed to process the getCorpHierarchy request")
            @RequestBody KnJsonGetCorpHierarchyRequest getCorpHierarchyRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getCorpHierarchy()";
        knLogger.info(methodName, "ENTRY : ", "extCorpId:-", getCorpHierarchyRequest.getExtCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getCorpHierarchyRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getCorpHierarchyRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getCorpHierarchy");
        KnJsonCorpHierarchyResponse corpHierarchy = (KnJsonCorpHierarchyResponse) genericService.getCorpHierarchy(txnInfo, authInfo, headersMap, getCorpHierarchyRequest.getExtCorpId(),
                getCorpHierarchyRequest.getCorpId(), getCorpHierarchyRequest.getIdKey(),  KnConstants.INTERFACE_TYPE.CORP_REST, getCorpHierarchyRequest.getInContextIdInfo());
        knLogger.info(methodName, "Response : corpHierarchy - ", corpHierarchy);
        corpHierarchy.setTransactionInfo(transactionInfo(txnInfo));
        corpHierarchy.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonCorpHierarchyResponse>(corpHierarchy, HttpStatus.valueOf((!corpHierarchy
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Generic Service Management:
     * 19. modifySubscFeature : "http://localhost:8080/RestPoCCorp/modifySubscFeature" : POST : "Interface to modify the Subscriber’s CAT feature"
     */
    @RequestMapping(value = "/modifySubscFeature", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to modify the Subscriber’s CAT feature",
            summary = "Interface to modify the Subscriber’s CAT feature", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifySubscFeature(
            @Parameter(description = "modifySubscFeatureRequestBody: it contains the request params which is needed to process the modifySubscFeature request")
            @RequestBody KnJsonModifySubscFeatureRequest modifySubscFeatureRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "modifySubscFeature()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", modifySubscFeatureRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(modifySubscFeatureRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(modifySubscFeatureRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifySubscFeature");
        KnStatusInfo statusInfo = genericService.modifySubscFeature(txnInfo, authInfo, headersMap, modifySubscFeatureRequest.getCorpId(),
                modifySubscFeatureRequest.getSubscriberMdn(), modifySubsFeatureInfo(modifySubscFeatureRequest.getSubsFeatureInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST, inContextIdInfo(modifySubscFeatureRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Generic Service Management:
     * 20. getAllCorpSubscrFeatureSets : "http://localhost:8080/RestPoCCorp/getAllCorpSubscrFeatureSets" : POST : "Interface to retrieve
     * Client feature set and Corporate Admin feature set of all the subscribers in corporate admin"
     */
    @RequestMapping(value = "/getAllCorpSubscrFeatureSets", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve Client feature set and Corporate Admin feature set of all the subscribers in corporate admin",
            summary = "Interface to retrieve Client feature set and Corporate Admin feature set of all the subscribers in " +
                    "corporate admin", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGetSubscFSResponse> getAllCorpSubscrFeatureSets(
            @Parameter(description = "getAllCorpSubscrFeatureSetsRequestBody: it contains the request params which is needed to process the getAllCorpSubscrFeatureSets request")
            @RequestBody KnJsonGetSubscFSRequest getSubscFSRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getAllCorpSubscrFeatureSets()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getSubscFSRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getSubscFSRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getSubscFSRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getAllCorpSubscrFeatureSets");
        KnJsonGetSubscFSResponse subscrFeatureSets = (KnJsonGetSubscFSResponse) genericService.getAllCorpSubscrFeatureSets(txnInfo,
                authInfo, headersMap, getSubscFSRequest.getCorpId(), inContextIdInfo(getSubscFSRequest.getInContextIdInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : subscrFeatureSets - ", subscrFeatureSets);
        subscrFeatureSets.setTransactionInfo(transactionInfo(txnInfo));
        subscrFeatureSets.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGetSubscFSResponse>(subscrFeatureSets, HttpStatus.valueOf((!subscrFeatureSets
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Generic Service Management:
     * 21. updateCorpAdminFS : "http://localhost:8080/RestPoCCorp/updateCorpAdminFS" : POST : "Interface to update corporate admin Features of a subscribers"
     */
    @RequestMapping(value = "/updateCorpAdminFS", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to update corporate admin Features of a subscribers",
            summary = "Interface to update corporate admin Features of a subscribers", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> updateCorpAdminFS(
            @Parameter(description = "updateCorpAdminFSRequestBody: it contains the request params which is needed to process the updateCorpAdminFS request")
            @RequestBody KnJsonUpdateCorpAdminFSReq updateCorpAdminFSReq, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "updateCorpAdminFS()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", updateCorpAdminFSReq.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(updateCorpAdminFSReq.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateCorpAdminFSReq.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/updateCorpAdminFS");
        KnStatusInfo statusInfo = genericService.updateCorpAdminFS(txnInfo, authInfo, headersMap, updateCorpAdminFSReq.getCorpId(),
                inContextIdInfo(updateCorpAdminFSReq.getInContextIdInfo()), subsInfoList(updateCorpAdminFSReq.getSubscrInfoList()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 22. createGroup : "http://localhost:8080/RestPoCCorp/createGroup" : POST : "Interface which creates a Corporate group for the Corporate Admin"
     */
    @RequestMapping(value = "/createGroup", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which creates a Corporate group for the Corporate Admin",
            summary = "Interface which creates a Corporate group for the Corporate Admin. It takes the unique group name, " +
                    "and other group related parameters to create the group", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGroupInfoResponse> createGroup(
            @Parameter(description = "createGroupRequestBody: it contains the request params which is needed to process the createGroup request")
            @RequestBody KnJsonCreateGroupRequest createGroupRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "createGroup()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", createGroupRequest.getCorpId());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/createGroup");
        KnTransactionInfo txnInfo = transactionInfo(createGroupRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(createGroupRequest.getAuthInfo());
        KnJsonGroupInfoResponse groupInfoResponse = (KnJsonGroupInfoResponse) groupService.createGroup(txnInfo,
                authInfo, headersMap, createGroupRequest.getCorpId(), createGroupRequest.getGroupName(),
                contactListInfo(createGroupRequest.getGroupMembers()), stringArrayInfo(createGroupRequest.getSublistIds()),
                inContextIdInfo(createGroupRequest.getInContextIdInfo()), createGroupRequest.getGroupType(),
                contactListInfo(createGroupRequest.getSublistMemberProperties()), createGroupRequest.getContactPairing(),
                createGroupRequest.getOverrideDND(), createGroupRequest.getAvatar(), createGroupRequest.getHangTimeOut(),
                createGroupRequest.getEmergOverrideDND(), createGroupRequest.getEmergHangTimeAddOn(),
                createGroupRequest.getEmergAutoFloorTimer(), createGroupRequest.getOSMListId(), createGroupRequest.getMcxGrpInd(),
                createGroupRequest.getGrpShared(), createGroupRequest.getGrpSharedCopList(), createGroupRequest.getOwnerIdList(),
                createGroupRequest.getIsPreConfiguredGroup(), createGroupRequest.getUgwInterop(), createGroupRequest.getAuthorizedLargeTG(), createGroupRequest.getVideoPermission(),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : groupInfoResponse - ", groupInfoResponse);
        groupInfoResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupInfoResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupInfoResponse>(groupInfoResponse, HttpStatus.valueOf((!groupInfoResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 23. modifyGroupDetails : "http://localhost:8080/RestPoCCorp/modifyGroupDetails" : POST : "Interface which modifies a Corporate group for the Corporate Admin"
     */
    @RequestMapping(value = "/modifyGroupDetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which modifies a Corporate group for the Corporate Admin",
            summary = "Interface which modifies a Corporate group for the Corporate Admin. It takes the unique group Id, " +
                    "and other group related parameters to modify the group", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifyGroupDetails(
            @Parameter(description = "modifyGroupDetailsRequestBody: it contains the request params which is needed to process the modifyGroupDetails request")
            @RequestBody KnJsonModifyGroupDetailsRequest modifyGroupDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "modifyGroupDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", modifyGroupDetailsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(modifyGroupDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(modifyGroupDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifyGroupDetails");
        KnJsonGroupInfoResponse  statusInfo = groupService.modifyGroupDetails(txnInfo, authInfo, headersMap, modifyGroupDetailsRequest.getCorpId(),
                modifyGroupDetailsRequest.getGroupId(), modifyGroupDetailsRequest.getNewGroupName(),
                contactListInfo(modifyGroupDetailsRequest.getAddedGroupMembers()), stringArrayInfo(modifyGroupDetailsRequest.getRemovedMemberMdns()),
                stringArrayInfo(modifyGroupDetailsRequest.getAddedSublistIds()), stringArrayInfo(modifyGroupDetailsRequest.getRemovedSublistIds()),
                contactListInfo(modifyGroupDetailsRequest.getModifiedMembers()), modifyGroupDetailsRequest.getContactPairing(),
                inContextIdInfo(modifyGroupDetailsRequest.getInContextIdInfo()), modifyGroupDetailsRequest.getOverrideDND(),
                modifyGroupDetailsRequest.getAvatar(), modifyGroupDetailsRequest.getHangTimeOut(),
                modifyGroupDetailsRequest.getEmergOverrideDND(), modifyGroupDetailsRequest.getEmergHangTimeAddOn(),
                modifyGroupDetailsRequest.getEmergAutoFloorTimer(), modifyGroupDetailsRequest.getOSMListId(),
                modifyGroupDetailsRequest.getGrpShared(), modifyGroupDetailsRequest.getGrpSharedCopList(),
                modifyGroupDetailsRequest.getAddedOwnerIdList(), modifyGroupDetailsRequest.getRemovedOwnerIdList(),
                modifyGroupDetailsRequest.getIsPreConfiguredGroup(), modifyGroupDetailsRequest.getUgwInterop(), modifyGroupDetailsRequest.getAuthorizedLargeTG(),modifyGroupDetailsRequest.getVideoPermission(),KnConstants.INTERFACE_TYPE.CORP_REST, modifyGroupDetailsRequest);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 24. deleteGroup : "http://localhost:8080/RestPoCCorp/deleteGroup" : POST : "Interface which deletes a specific Corporate group for the Corporate Admin"
     */
    @RequestMapping(value = "/deleteGroup", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which deletes a specific Corporate group for the Corporate Admin",
            summary = "Interface which deletes a specific Corporate group for the Corporate Admin", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> deleteGroup(
            @Parameter(description = "deleteGroupRequestBody: it contains the request params which is needed to process the deleteGroup request")
            @RequestBody KnJsonDeleteGroupRequest deleteGroupRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "deleteGroup()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", deleteGroupRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(deleteGroupRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(deleteGroupRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/deleteGroup");
        KnStatusInfo statusInfo = groupService.deleteGroup(txnInfo, authInfo, headersMap, deleteGroupRequest.getCorpId(),
                deleteGroupRequest.getGroupId(), deleteGroupRequest.getContactPairing(), inContextIdInfo(deleteGroupRequest.getInContextIdInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 25. getGroupDetails : "http://localhost:8080/RestPoCCorp/getGroupDetails" : POST : "Interface which fetches the details of a specific Corporate group"
     */
    @RequestMapping(value = "/getGroupDetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which fetches the details of a specific Corporate group",
            summary = "Interface which fetches the details of a specific Corporate group", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGroupDetailsResponse> getGroupDetails(
            @Parameter(description = "getGroupDetailsRequestBody: it contains the request params which is needed to process the getGroupDetails request")
            @RequestBody KnJsonGetGroupDetailsRequest getGroupDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getGroupDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getGroupDetailsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getGroupDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getGroupDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getGroupDetails");
        KnJsonGroupDetailsResponse groupDetailsResponse = (KnJsonGroupDetailsResponse) groupService.getGroupDetails(txnInfo,
                authInfo, headersMap, getGroupDetailsRequest.getCorpId(), getGroupDetailsRequest.getGroupId(),
                inContextIdInfo(getGroupDetailsRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response code: ", (groupDetailsResponse != null &&
                groupDetailsResponse.getCode() != null) ? groupDetailsResponse.getCode() : "null");
        groupDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupDetailsResponse>(groupDetailsResponse, HttpStatus.valueOf((!groupDetailsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 26. getGroupList : "http://localhost:8080/RestPoCCorp/getGroupList" : POST : "Interface which fetches the list of Corporate groups for the Corporate Admin"
     */
    @RequestMapping(value = "/getGroupList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which fetches the list of Corporate groups for the Corporate Admin",
            summary = "Interface which fetches the list of Corporate groups for the Corporate Admin", responses
            = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGroupListResponse> getGroupList(
            @Parameter(description = "getGroupListRequestBody: it contains the request params which is needed to process the getGroupList request")
            @RequestBody KnJsonGetGroupListRequest getGroupListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getGroupList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getGroupListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getGroupListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getGroupListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getGroupList");
        KnJsonGroupListResponse groupListResponse = (KnJsonGroupListResponse) groupService.getGroupList(txnInfo,
                authInfo, headersMap, getGroupListRequest.getCorpId(), inContextIdInfo(getGroupListRequest.getInContextIdInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST, getGroupListRequest.getFetchSize(), getGroupListRequest.getNextToken());
        knLogger.info(methodName, "Response : groupListResponse - ", groupListResponse);
        groupListResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupListResponse>(groupListResponse, HttpStatus.valueOf((!groupListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 27. getSubscriberGroupList : "http://localhost:8080/RestPoCCorp/getSubscriberGroupList" : POST : "Interface which fetches the list of
     * Corporate groups associated with a Subscriber"
     */
    @RequestMapping(value = "/getSubscriberGroupList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which fetches the list of Corporate groups associated with a Subscriber",
            summary = "Interface which fetches the list of Corporate groups associated with a Subscriber", responses =
            {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGroupListResponse> getSubscriberGroupList(
            @Parameter(description = "getSubscriberGroupListRequestBody: it contains the request params which is needed to process the getSubscriberGroupList request")
            @RequestBody KnJsonSubscriberGroupListRequest getSubscriberGroupListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscriberGroupList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getSubscriberGroupListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getSubscriberGroupListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getSubscriberGroupListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscriberGroupList");
        KnJsonGroupListResponse groupListResponse = (KnJsonGroupListResponse) groupService.getSubscriberGroupList(txnInfo,
                authInfo, headersMap, getSubscriberGroupListRequest.getCorpId(), getSubscriberGroupListRequest.getSubscriberMdn(),
                inContextIdInfo(getSubscriberGroupListRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST,
                getSubscriberGroupListRequest.getFetchSize(), getSubscriberGroupListRequest.getNextToken());
        knLogger.info(methodName, "Response : groupListResponse - ", groupListResponse);
        groupListResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupListResponse>(groupListResponse, HttpStatus.valueOf((!groupListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Non-CAT API
     * Group Management:
     * 28. getSubsGroupList : "http://localhost:8080/RestPoCCorp/getSubsGroupList" : POST : "Interface which fetches the list of
     * Corporate groups associated with a Subscriber"
     */
    @RequestMapping(value = "/getSubsGroupList", method = POST, consumes = {APPLICATION_JSON_VALUE})
   /* @Operation(description = "Interface which fetches the list of Corporate groups associated with a Subscriber",
            summary = "Interface which fetches the list of Corporate groups associated with a Subscriber", response = KnJsonGroupListResponse.class)
    @ApiResponses(value = {@ApiResponse(code = KnCorpServiceConstants.S_OK, message = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_BAD_REQUEST, message = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, message = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_REQUEST_TIMEOUT, message = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_CONFLICT, message = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_SERVER_ERROR, message = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})*/
    public ResponseEntity<KnJsonGroupListResponse> getSubsGroupList(
            /* @ApiParam(value = "getSubsGroupListRequestBody: it contains the request params which is needed to process the getSubsGroupList request")*/
            @RequestBody KnJsonSubscriberGroupListRequest getSubscriberGroupListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubsGroupList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getSubscriberGroupListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getSubscriberGroupListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getSubscriberGroupListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubsGroupList");
        KnJsonGroupListResponse groupListResponse = (KnJsonGroupListResponse) groupService.getSubsGroupList(txnInfo,
                authInfo, headersMap, getSubscriberGroupListRequest.getCorpId(), getSubscriberGroupListRequest.getSubscriberMdn(),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : groupListResponse - ", groupListResponse);
        groupListResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupListResponse>(groupListResponse, HttpStatus.valueOf((!groupListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 29. getSubscSpecificGroupDetails : "http://localhost:8080/RestPoCCorp/getSubscSpecificGroupDetails" : POST : "Interface which fetches
     * the details of a specific Corporate group"
     */
    @RequestMapping(value = "/getSubscSpecificGroupDetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which fetches the details of a specific Corporate group",
            summary = "Interface which fetches the details of a specific Corporate group. This group details contains the filtered/truncated " +
                    "list of group members of the Subscriber w.r.t. the max group members limit for a Group", responses =
            {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGroupDetailsResponse> getSubscSpecificGroupDetails(
            @Parameter(description = "getSubscSpecificGroupDetailsRequestBody: it contains the request params which is needed to process the getSubscSpecificGroupDetails request")
            @RequestBody KnJsonGetGroupDetailsRequest getGroupDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscSpecificGroupDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getGroupDetailsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getGroupDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getGroupDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscSpecificGroupDetails");
        KnJsonGroupDetailsResponse groupDetailsResponse = (KnJsonGroupDetailsResponse) groupService.getSubscSpecificGroupDetails(txnInfo,
                authInfo, headersMap, getGroupDetailsRequest.getCorpId(), getGroupDetailsRequest.getSubsMdn(), getGroupDetailsRequest.getGroupId(),
                inContextIdInfo(getGroupDetailsRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : groupDetailsResponse - ", groupDetailsResponse);
        groupDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupDetailsResponse>(groupDetailsResponse, HttpStatus.valueOf((!groupDetailsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Non-CAT API
     * Group Management:
     * 30. getSubsGroupDetails : "http://localhost:8080/RestPoCCorp/getSubsGroupDetails" : POST : "Interface which fetches
     * the details of a specific Corporate group"
     */
    @RequestMapping(value = "/getSubsGroupDetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    /*@Operation(description = "Interface which fetches the details of a specific Corporate group",
            summary = "Interface which fetches the details of a specific Corporate group. This group details contains the filtered/truncated " +
                    "list of group members of the Subscriber w.r.t. the max group members limit for a Group", response = KnJsonGroupDetailsResponse.class)
    @ApiResponses(value = {@ApiResponse(code = KnCorpServiceConstants.S_OK, message = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_BAD_REQUEST, message = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_NOT_FOUND, message = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_REQUEST_TIMEOUT, message = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_SERVER_ERROR, message = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})*/
    public ResponseEntity<KnJsonGroupDetailsResponse> getSubsGroupDetails(
            /* @ApiParam(value = "getSubsGroupDetailsRequestBody: it contains the request params which is needed to process the getSubsGroupDetails request")*/
            @RequestBody KnJsonGetGroupDetailsRequest getGroupDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubsGroupDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getGroupDetailsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getGroupDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getGroupDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubsGroupDetails");
        KnJsonGroupDetailsResponse groupDetailsResponse = (KnJsonGroupDetailsResponse) groupService.getSubsGroupDetails(txnInfo,
                authInfo, headersMap, getGroupDetailsRequest.getCorpId(), getGroupDetailsRequest.getSubsMdn(), getGroupDetailsRequest.getGroupId(),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : groupDetailsResponse - ", groupDetailsResponse);
        groupDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupDetailsResponse>(groupDetailsResponse, HttpStatus.valueOf((!groupDetailsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 31. modifySubscriberScanList : "http://localhost:8080/RestPoCCorp/modifySubscriberScanList" : POST : "Interface to modify the Subscriber’s Scan list"
     */
    @RequestMapping(value = "/modifySubscriberScanList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to modify the Subscriber’s Scan list",
            summary = "Interface to modify the Subscriber’s Scan list. It allows addition and removal of Groups to and from the Subscriber",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifySubscriberScanList(
            @Parameter(description = "modifySubscriberScanListRequestBody: it contains the request params which is needed to process the modifySubscriberScanList request")
            @RequestBody KnJsonGroupCampingRequest groupCampingRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "modifySubscriberScanList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", groupCampingRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(groupCampingRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(groupCampingRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifySubscriberScanList");
        KnStatusInfo statusInfo = groupService.modifySubscriberScanList(txnInfo, authInfo, headersMap, groupCampingRequest.getCorpId(),
                inContextIdInfo(groupCampingRequest.getInContextIdInfo()), groupCampingRequest.getSubscriberMdn(),
                campGroupListInfo(groupCampingRequest.getAddedScanGroupList()), campGroupListInfo(groupCampingRequest.getModifiedScanGroupList()),
                stringArrayInfo(groupCampingRequest.getRemovedScanGroupList()), groupCampingRequest.getMode(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 32. getSubscriberScanList : "http://localhost:8080/RestPoCCorp/getSubscriberScanList" : POST : "Interface to retrieve Subscriber’s Scan list"
     */
    @RequestMapping(value = "/getSubscriberScanList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve Subscriber’s Scan list",
            summary = "Interface to retrieve Subscriber’s Scan list. It returns the groupIds with associated priorities",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonCampGroupListResponse> getSubscriberScanList(
            @Parameter(description = "getSubscriberScanListRequestBody: it contains the request params which is needed to process the getSubscriberScanList request")
            @RequestBody KnJsonGetGroupCampingRequest getGroupCampingRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscriberScanList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getGroupCampingRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getGroupCampingRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getGroupCampingRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscriberScanList");
        KnJsonCampGroupListResponse campGroupListResponse = (KnJsonCampGroupListResponse) groupService.getSubscriberScanList(txnInfo,
                authInfo, headersMap, getGroupCampingRequest.getCorpId(), getGroupCampingRequest.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_REST,
                inContextIdInfo(getGroupCampingRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : campGroupListResponse - ", campGroupListResponse);
        campGroupListResponse.setTransactionInfo(transactionInfo(txnInfo));
        campGroupListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonCampGroupListResponse>(campGroupListResponse, HttpStatus.valueOf((!campGroupListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 33. getPoCLinkedGroupList : "http://localhost:8080/RestPoCCorp/getPoCLinkedGroupList" : POST : "It fetches all the groups
     * where SG/SG Patch MDN is present as a member for the corporate"
     */
    @RequestMapping(value = "/getPoCLinkedGroupList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "It fetches all the groups where SG/SG Patch MDN is present as a member for the corporate",
            summary = "It fetches all the groups where SG/SG Patch MDN is present as a member for the corporate",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonPoCLinkedGroupListResponse> getPoCLinkedGroupList(
            @Parameter(description = "getPoCLinkedGroupListRequestBody: it contains the request params which is needed to process the getPoCLinkedGroupList request")
            @RequestBody KnJsonLinkedGroupInfoRequest linkedGroupInfoRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getPoCLinkedGroupList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", linkedGroupInfoRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(linkedGroupInfoRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(linkedGroupInfoRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getPoCLinkedGroupList");
        KnJsonPoCLinkedGroupListResponse poCLinkedGroupList = (KnJsonPoCLinkedGroupListResponse) groupService.getPoCLinkedGroupList(txnInfo,
                authInfo, headersMap, linkedGroupInfoRequest.getCorpId(), inContextIdInfo(linkedGroupInfoRequest.getInContextIdInfo()),
                linkedGroupInfoRequest.getETag(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : campGroupListResponse - ", poCLinkedGroupList);
        poCLinkedGroupList.setTransactionInfo(transactionInfo(txnInfo));
        poCLinkedGroupList.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonPoCLinkedGroupListResponse>(poCLinkedGroupList, HttpStatus.valueOf((!poCLinkedGroupList
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management:
     * 34. removeSubscribersAllGroups : "http://localhost:8080/RestPoCCorp/removeSubscribersAllGroups" : POST : "Interface to remove him from all the groups private list"
     */
    @RequestMapping(value = "/removeSubscribersAllGroups", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to remove him from all the groups private list",
            summary = "Interface to remove him from all the groups private list",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> removeSubscribersAllGroups(
            @Parameter(description = "removeSubscribersAllGroupsRequestBody: it contains the request params which is needed to process the removeSubscribersAllGroups request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "removeSubscribersAllGroups()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/removeSubscribersAllGroups");
        KnStatusInfo statusInfo = groupService.removeSubscribersAllGroups(txnInfo, authInfo, headersMap, subscribersRequest.getCorpId(),
                subscribersRequest.getSubscriberMdn(), inContextIdInfo(subscribersRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Sublist Management:
     * 35. createSublist : "http://localhost:8080/RestPoCCorp/createSublist" : POST : "Interface to create a new Sublist for the Corporate Admin"
     */
    @RequestMapping(value = "/createSublist", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to create a new Sublist for the Corporate Admin",
            summary = "Interface to create a new Sublist for the Corporate Admin",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSublistInfoResponse> createSublist(
            @Parameter(description = "createSublistRequestBody: it contains the request params which is needed to process the createSublist request")
            @RequestBody KnJsonCreateSublistRequest createSublistRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "createSublist()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", createSublistRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(createSublistRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(createSublistRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/createSublist");
        KnJsonSublistInfoResponse sublistInfoResponse = (KnJsonSublistInfoResponse) sublistService.createSublist(txnInfo,
                authInfo, headersMap, createSublistRequest.getCorpId(), createSublistRequest.getSublistName(),
                stringArrayInfo(createSublistRequest.getMdnList()), inContextIdInfo(createSublistRequest.getInContextIdInfo()),
                createSublistRequest.getDistribution(), KnConstants.INTERFACE_TYPE.CORP_REST, createSublistRequest.getUserProfileListType(),
                createSublistRequest.getListDistribution());
        knLogger.info(methodName, "Response : statusInfo - ", sublistInfoResponse);
        sublistInfoResponse.setTransactionInfo(transactionInfo(txnInfo));
        sublistInfoResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSublistInfoResponse>(sublistInfoResponse, HttpStatus.valueOf((!sublistInfoResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Sublist Management:
     * 36. modifySublist : "http://localhost:8080/RestPoCCorp/modifySublist" : POST : "Interface which facilitates the modification of a Sublist"
     */
    @RequestMapping(value = "/modifySublist", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which facilitates the modification of a Sublist",
            summary = "Interface which facilitates the modification of a Sublist",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifySublist(
            @Parameter(description = "modifySublistRequestBody: it contains the request params which is needed to process the modifySublist request")
            @RequestBody KnJsonModifySublistRequest modifySublistRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "modifySublist()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", modifySublistRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(modifySublistRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(modifySublistRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifySublist");
        KnStatusInfo statusInfo = sublistService.modifySublist(txnInfo, authInfo, headersMap, modifySublistRequest.getCorpId(),
                modifySublistRequest.getSublistId(), modifySublistRequest.getNewSublistName(), stringArrayInfo(modifySublistRequest.getAddedMdnList()),
                stringArrayInfo(modifySublistRequest.getRemovedMdnList()), inContextIdInfo(modifySublistRequest.getInContextIdInfo()),
                modifySublistRequest.getDistribution(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Sublist Management:
     * 37. deleteSublist : "http://localhost:8080/RestPoCCorp/deleteSublist" : POST : "Interface which deletes the specified Sublist for the Corporate Admin"
     */
    @RequestMapping(value = "/deleteSublist", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which deletes the specified Sublist for the Corporate Admin",
            summary = "Interface which deletes the specified Sublist for the Corporate Admin",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> deleteSublist(
            @Parameter(description = "deleteSublistRequestBody: it contains the request params which is needed to process the deleteSublist request")
            @RequestBody KnJsonDeleteSublistRequest deleteSublistRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "deleteSublist()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", deleteSublistRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(deleteSublistRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(deleteSublistRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/deleteSublist");
        KnStatusInfo statusInfo = sublistService.deleteSublist(txnInfo, authInfo, headersMap, deleteSublistRequest.getCorpId(),
                deleteSublistRequest.getSublistId(), inContextIdInfo(deleteSublistRequest.getInContextIdInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Sublist Management:
     * 38. getSublistDetails : "http://localhost:8080/RestPoCCorp/getSublistDetails" : POST : "Interface to fetch the details of a specific Sublist for a given Sublist Id"
     */
    @RequestMapping(value = "/getSublistDetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the details of a specific Sublist for a given Sublist Id",
            summary = "Interface to fetch the details of a specific Sublist for a given Sublist Id",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSublistDetailsResponse> getSublistDetails(
            @Parameter(description = "getSublistDetailsRequestBody: it contains the request params which is needed to process the getSublistDetails request")
            @RequestBody KnJsonGetSublistDetailsRequest getSublistDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSublistDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getSublistDetailsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getSublistDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getSublistDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSublistDetails");
        KnJsonSublistDetailsResponse sublistDetailsResponse = (KnJsonSublistDetailsResponse) sublistService.getSublistDetails(txnInfo,
                authInfo, headersMap, getSublistDetailsRequest.getCorpId(), getSublistDetailsRequest.getSublistId(),
                inContextIdInfo(getSublistDetailsRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : sublistDetailsResponse - ", sublistDetailsResponse);
        sublistDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        sublistDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSublistDetailsResponse>(sublistDetailsResponse, HttpStatus.valueOf((!sublistDetailsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Sublist Management:
     * 39. getAllSublists : "http://localhost:8080/RestPoCCorp/getAllSublists" : POST : "Interface to fetch the list of Sublists for the Corporate Admin"
     */
    @RequestMapping(value = "/getAllSublists", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the list of Sublists for the Corporate Admin",
            summary = "Interface to fetch the list of Sublists for the Corporate Admin",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSublistListResponse> getAllSublists(
            @Parameter(description = "getAllSublistsRequestBody: it contains the request params which is needed to process the getAllSublists request")
            @RequestBody KnJsonGetAllSublistsRequest getAllSublistsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getAllSublists()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getAllSublistsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getAllSublistsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getAllSublistsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getAllSublists");
        KnJsonSublistListResponse sublistDetailsResponse = (KnJsonSublistListResponse) sublistService.getAllSublists(txnInfo,
                authInfo, headersMap, getAllSublistsRequest.getCorpId(), inContextIdInfo(getAllSublistsRequest.getInContextIdInfo()), getAllSublistsRequest.getNextToken(), getAllSublistsRequest.getFetchSize(),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : sublistDetailsResponse - ", sublistDetailsResponse);
        sublistDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        sublistDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSublistListResponse>(sublistDetailsResponse, HttpStatus.valueOf((!sublistDetailsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Sublist Management:
     * 40. getDistributionList : "http://localhost:8080/RestPoCCorp/getDistributionList" : POST : "Interface to fetch the distribution list of a specific Sublist for the Corporate Admin"
     */
    @RequestMapping(value = "/getDistributionList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the distribution list of a specific Sublist for the Corporate Admin",
            summary = "Interface to fetch the distribution list of a specific Sublist for the Corporate Admin. " +
                    "Also facilitates filtering by accepting type of distribution like All, Contacts, Groups.",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonDistributionListResponse> getDistributionList(
            @Parameter(description = "getDistributionListRequestBody: it contains the request params which is needed to process the getDistributionList request")
            @RequestBody KnJsonGetDistributionListRequest getDistributionListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getDistributionList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getDistributionListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getDistributionListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getDistributionListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getDistributionList");
        KnJsonDistributionListResponse distributionListResponse = (KnJsonDistributionListResponse) sublistService.getDistributionList(txnInfo,
                authInfo, headersMap, getDistributionListRequest.getCorpId(), getDistributionListRequest.getSublistId(),
                getDistributionListRequest.getFilterType(), inContextIdInfo(getDistributionListRequest.getInContextIdInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : distributionListResponse - ", distributionListResponse);
        distributionListResponse.setTransactionInfo(transactionInfo(txnInfo));
        distributionListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonDistributionListResponse>(distributionListResponse, HttpStatus.valueOf((!distributionListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Sublist Management:
     * 41. getSubscriberSublists : "http://localhost:8080/RestPoCCorp/getSubscriberSublists" : POST : "Interface to fetch the
     * list of Sublists where a subscriber presents as member"
     */
    @RequestMapping(value = "/getSubscriberSublists", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the list of Sublists where a subscriber presents as member",
            summary = "Interface to fetch the list of Sublists where a subscriber presents as member",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSublistListResponse> getSubscriberSublists(
            @Parameter(description = "getSubscriberSublistsRequestBody: it contains the request params which is needed to process the getSubscriberSublists request")
            @RequestBody KnJsonSubscriberGroupListRequest subscriberGroupListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscriberSublists()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscriberGroupListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscriberGroupListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscriberGroupListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscriberSublists");
        KnJsonSublistListResponse sublistListResponse = (KnJsonSublistListResponse) sublistService.getSubscriberSublists(txnInfo,
                authInfo, headersMap, subscriberGroupListRequest.getCorpId(), subscriberGroupListRequest.getSubscriberMdn(),
                inContextIdInfo(subscriberGroupListRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : sublistListResponse - ", sublistListResponse);
        sublistListResponse.setTransactionInfo(transactionInfo(txnInfo));
        sublistListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSublistListResponse>(sublistListResponse, HttpStatus.valueOf((!sublistListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Sublist Management:
     * 42. removeSubscribersAllSublist : "http://localhost:8080/RestPoCCorp/removeSubscribersAllSublist" : POST : "Interface to remove
     * the subscriber from all the shared sublist where he is a member"
     */
    @RequestMapping(value = "/removeSubscribersAllSublist", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to remove the subscriber from all the shared sublist where he is a member",
            summary = "Interface to remove the subscriber from all the shared sublist where he is a member. " +
                    "The delete would happen for 10 sublist at a time. If there are more sublist he is part of then the " +
                    "response message will indicate that there are more sublist to be deleted --isSublistExists. Client has to resend the request",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> removeSubscribersAllSublist(
            @Parameter(description = "removeSubscribersAllSublistRequestBody: it contains the request params which is needed to process the removeSubscribersAllSublist request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "removeSubscribersAllSublist()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/removeSubscribersAllSublist");
        KnStatusInfo statusInfo = sublistService.removeSubscribersAllSublist(txnInfo, authInfo, headersMap, subscribersRequest.getCorpId(),
                subscribersRequest.getSubscriberMdn(), inContextIdInfo(subscribersRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 43. getActivationCode : "http://localhost:8080/RestPoCCorp/getActivationCode" : POST : "Interface to get activation code details for list of Subscriber’s"
     */
    @RequestMapping(value = "/getActivationCode", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to get activation code details for list of Subscriber’s",
            summary = "Interface to get activation code details for list of Subscriber’s",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGetActCodeListResponse> getActivationCode(
            @Parameter(description = "getActivationCodeRequestBody: it contains the request params which is needed to process the getActivationCode request")
            @RequestBody KnJsonGetActivationCodesRequest getActivationCodesRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getActivationCode()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getActivationCodesRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getActivationCodesRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getActivationCodesRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getActivationCode");
        KnJsonGetActCodeListResponse activationCode = (KnJsonGetActCodeListResponse) subsMgmtService.getActivationCode(txnInfo,
                authInfo, headersMap, getActivationCodesRequest.getCorpId(), inContextIdInfo(getActivationCodesRequest.getInContextIdInfo()),
                stringArrayInfo(getActivationCodesRequest.getMdnList()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : activationCode - ", activationCode);
        activationCode.setTransactionInfo(transactionInfo(txnInfo));
        activationCode.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGetActCodeListResponse>(activationCode, HttpStatus.valueOf((!activationCode
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 44. getSubscriberDetails : "http://localhost:8080/RestPoCCorp/getSubscriberDetails" : POST : "Interface to retrieve corporate subscriber details"
     */
    @RequestMapping(value = "" +
            "/getSubscriberDetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve corporate subscriber details",
            summary = "Interface to retrieve corporate subscriber details. It typically contains \n" +
                    "\uF076\tSubscriber’s info like MSISDN, accountId, subscription type, network name, affiliateId, pay type,  " +
                    "roaming Type, pairingInd, corporateName (for corporate and Corporate&public subscribers), email Address and Subscriber Client Type.\n" +
                    "\uF076\tHome PoCServer, XDMServer and Presence Server, IMEI, ServiceAuthStatus\n",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSubsDetailsResponse> getSubscriberDetails(
            @Parameter(description = "getSubscriberDetailsRequestBody: it contains the request params which is needed to process the getSubscriberDetails request")
            @RequestBody KnJsonCorpSubscriberRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscriberDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscriberDetails");
        KnJsonSubsDetailsResponse subscriberDetails = (KnJsonSubsDetailsResponse) subsMgmtService.getSubscriberDetails(txnInfo,
                authInfo, headersMap, subscribersRequest.getCorpId(), inContextIdInfo(subscribersRequest.getInContextIdInfo()),
                subscribersRequest.getSubscriberMdn(), subscribersRequest.getAliasMdn(), subscribersRequest.getUserId(),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : subscriberDetails - ", subscriberDetails);
        subscriberDetails.setTransactionInfo(transactionInfo(txnInfo));
        subscriberDetails.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSubsDetailsResponse>(subscriberDetails, HttpStatus.valueOf((!subscriberDetails
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 45. switchConvergedClient : "http://localhost:8080/RestPoCCorp/switchConvergedClient" : POST : "Interface to switch the corp subscriber’s Client Type"
     */
    @RequestMapping(value = "/switchConvergedClient", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to switch the corp subscriber’s Client Type",
            summary = "Interface to switch the corp subscriber’s Client Type from Regular to PTT Radio or vice versa for " +
                    "Handset/Cross-Carrier/Wifi Only Subscriber",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> switchConvergedClient(
            @Parameter(description = "switchConvergedClientRequestBody: it contains the request params which is needed to process the switchConvergedClient request")
            @RequestBody KnJsonSwitchConvergedClientRequest switchConvergedClientRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "switchConvergedClient()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", switchConvergedClientRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(switchConvergedClientRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(switchConvergedClientRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/switchConvergedClient");
        KnStatusInfo statusInfo = subsMgmtService.switchConvergedClient(txnInfo, authInfo, headersMap, switchConvergedClientRequest.getCorpId(),
                inContextIdInfo(switchConvergedClientRequest.getInContextIdInfo()), subsDetailsInfo(switchConvergedClientRequest.getSubsDetails()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 46. updateCorpSubscriber : "http://localhost:8080/RestPoCCorp/updateCorpSubscriber" : POST : "Interface to modify the corp subscriber property"
     */
    @RequestMapping(value = "/updateCorpSubscriber", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to modify the corp subscriber property",
            summary = "Interface to modify the corp subscriber property. E.g Name, SubscriptionType, Email",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> updateCorpSubscriber(
            @Parameter(description = "updateCorpSubscriberRequestBody: it contains the request params which is needed to process the updateCorpSubscriber request")
            @RequestBody KnJsonUpdateCorpSubscriberRequest updateCorpSubscriberRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "updateCorpSubscriber()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", updateCorpSubscriberRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(updateCorpSubscriberRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateCorpSubscriberRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/updateCorpSubscriber");
        KnStatusInfo statusInfo = subsMgmtService.updateCorpSubscriber(txnInfo, authInfo, headersMap, updateCorpSubscriberRequest.getCorpId(),
                inContextIdInfo(updateCorpSubscriberRequest.getInContextIdInfo()), updateCorpSubscriberRequest.getSubscriberMdn(),
                subsProperties(updateCorpSubscriberRequest.getSubsProperties()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 47. getCorpSubsUserProfile : "http://localhost:8080/RestPoCCorp/getCorpSubsUserProfile" : POST : "Interface to retrieve the corporate subscriber’s user profile "
     */
    @RequestMapping(value = "/getCorpSubsUserProfile", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve the corporate subscriber’s user profile ",
            summary = "Interface to retrieve the corporate subscriber’s user profile ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonCorpSubsUserProfileResponse> getCorpSubsUserProfile(
            @Parameter(description = "getCorpSubsUserProfileRequestBody: it contains the request params which is needed to process the getCorpSubsUserProfile request")
            @RequestBody KnJsonCorpSubscriberRequest corpSubsUserProfileRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getCorpSubsUserProfile()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", corpSubsUserProfileRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(corpSubsUserProfileRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(corpSubsUserProfileRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getCorpSubsUserProfile");
        KnJsonCorpSubsUserProfileResponse subsUserProfileResponse = (KnJsonCorpSubsUserProfileResponse)
                subsMgmtService.getCorpSubsUserProfile(txnInfo, authInfo, headersMap, corpSubsUserProfileRequest.getCorpId(),
                        inContextIdInfo(corpSubsUserProfileRequest.getInContextIdInfo()), corpSubsUserProfileRequest.getSubscriberMdn(),
                        corpSubsUserProfileRequest.getUserId(), corpSubsUserProfileRequest.getAliasMdn(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : subsUserProfileResponse - ", subsUserProfileResponse);
        subsUserProfileResponse.setTransactionInfo(transactionInfo(txnInfo));
        subsUserProfileResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonCorpSubsUserProfileResponse>(subsUserProfileResponse, HttpStatus.valueOf((!subsUserProfileResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 48. resetCorpSubsUserPassword : "http://localhost:8080/RestPoCCorp/resetCorpSubsUserPassword" : POST : "Interface to
     * reinitiate the email to reset corporate subscriber’s user password"
     */
    @RequestMapping(value = "/resetCorpSubsUserPassword", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to re-initiate the email to reset corporate subscriber’s user password",
            summary = "Interface to re-initiate the email to reset corporate subscriber’s user password",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> resetCorpSubsUserPassword(
            @Parameter(description = "resetCorpSubsUserPasswordRequestBody: it contains the request params which is needed to process the resetCorpSubsUserPassword request")
            @RequestBody KnJsonGetCorpSubsUserProfileRequest corpSubsUserProfileRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "resetCorpSubsUserPassword()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", corpSubsUserProfileRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(corpSubsUserProfileRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(corpSubsUserProfileRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/resetCorpSubsUserPassword");
        KnStatusInfo statusInfo = subsMgmtService.resetCorpSubsUserPassword(txnInfo, authInfo, headersMap, corpSubsUserProfileRequest.getCorpId(),
                inContextIdInfo(corpSubsUserProfileRequest.getInContextIdInfo()), corpSubsUserProfileRequest.getAppId(),
                corpSubsUserProfileRequest.getUserId(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 49. resendCorpSubsVerificationEmail : "http://localhost:8080/RestPoCCorp/resendCorpSubsVerificationEmail" : POST : "Interface
     * to resend the corporate subscriber’s verification email"
     */
    @RequestMapping(value = "/resendCorpSubsVerificationEmail", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to resend the corporate subscriber’s verification email",
            summary = "Interface to resend the corporate subscriber’s verification email",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> resendCorpSubsVerificationEmail(
            @Parameter(description = "resendCorpSubsVerificationEmailRequestBody: it contains the request params which is needed to " +
                    "process the resendCorpSubsVerificationEmail request")
            @RequestBody KnJsonGetCorpSubsUserProfileRequest corpSubsUserProfileRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "resendCorpSubsVerificationEmail()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", corpSubsUserProfileRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(corpSubsUserProfileRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(corpSubsUserProfileRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/resendCorpSubsVerificationEmail");
        KnStatusInfo statusInfo = subsMgmtService.resendCorpSubsVerificationEmail(txnInfo, authInfo, headersMap, corpSubsUserProfileRequest.getCorpId(),
                inContextIdInfo(corpSubsUserProfileRequest.getInContextIdInfo()), corpSubsUserProfileRequest.getAppId(),
                corpSubsUserProfileRequest.getUserId(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /*    Pam subscriber management */

    /**
     * Subscriber Management:
     * 50. getBillingNumbers : "http://localhost:8080/RestPoCCorp/getBillingNumbers" : POST : "Interface
     * fetch all Billing numbers associated to a corporate"
     */
    @RequestMapping(value = "/getBillingNumbers", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch all Billing numbers associated to a corporate.", summary = "Interface to fetch all Billing numbers associated to a corporate.", responses =
            {
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnLicensePacksProfResponse> getBillingNumbers(
            @Parameter(description = "getBillingNumbersRequestBody: it contains the request params which is needed to "
                    + "process the getBillingNumbers request")
            @RequestBody KnJsonGetBillingNumbersRequest getBillingNumbersRequest, @RequestHeader HttpHeaders headers) throws KnCorpDelegationException, IOException {
        final String methodName = "getBillingNumbers()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getBillingNumbersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getBillingNumbersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getBillingNumbersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getBillingNumbers");
        KnLicensePacksProfResponse statusInfo = subsManagementService.getBillingNumbers(txnInfo, authInfo, headersMap,
                getBillingNumbersRequest.getCorpId(), getBillingNumbersRequest.getIdList(),
                getBillingNumbersRequest.getInContextId(), getBillingNumbersRequest.getIdType());
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        return new ResponseEntity<>(statusInfo, HttpStatus.valueOf((!statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS))
                ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 51. getLicenseSubs : "http://localhost:8080/RestPoCCorp/getLicenseSubs" : POST : "
     * Interface to fetch all license subscribers associated to a Billing number"
     *
     * @throws IOException
     */
    @RequestMapping(value = "/getLicenseSubs", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch all license subscribers associated to a Billing number",
            summary = "Interface to fetch all license subscribers associated to a Billing number",
            responses = {
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnLicenseSubsResponse> getLicenseSubs(
            @Parameter(description = "getLicenseSubsRequestBody: it contains the request params which is needed to "
                    + "process the getLicenseSubs request")
            @RequestBody KnJsonGetLicenseSubscribers getLicenseSubsRequest, @RequestHeader HttpHeaders headers) throws KnCorpDelegationException, IOException {
        final String methodName = "getLicenseSubs()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getLicenseSubsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getLicenseSubsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getLicenseSubsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getLicenseSubs");
        KnLicenseSubsResponse statusInfo = subsManagementService.getLicenseSubs(txnInfo, authInfo, headersMap, getLicenseSubsRequest.getBillingNumber(),
                getLicenseSubsRequest.getCorpId(), getLicenseSubsRequest.getInContextIdInfo());
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        return new ResponseEntity<>(statusInfo, HttpStatus.valueOf((!statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS))
                ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));

    }

    /**
     * Subscriber Management:
     * 52. markSubsForDeletion : "http://localhost:8080/RestPoCCorp/markSubsForDeletion" : POST : "
     * Interface to mark license subscribers for deletion. These marked subscribers will be preferred during downgrade operation"
     *
     * @throws KnCorpDelegationException
     * @throws IOException
     */
    @RequestMapping(value = "/markSubsForDeletion", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to mark license subscribers for deletion.",
            summary = "These marked subscribers will be preferred during downgrade operation",
            responses = {
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> markSubsForDeletion(
            @Parameter(description = "markSubsForDeletionRequestBody: it contains the request params which is needed to "
                    + "process the markSubsForDeletion request")
            @RequestBody KnJsonmarkSubsForDeletionRequest getLicenseSubsRequest, @RequestHeader HttpHeaders headers) throws KnCorpDelegationException, IOException {
        final String methodName = "markSubsForDeletion()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getLicenseSubsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getLicenseSubsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getLicenseSubsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/markSubsForDeletion");
        KnStatusInfo statusInfo = subsManagementService.markUnmarkSubsDeletion(txnInfo, authInfo, headersMap, getLicenseSubsRequest.getCorpId(),
                getLicenseSubsRequest.getBillingNumber(), getLicenseSubsRequest.getInContextIdInfo(), getLicenseSubsRequest.getMarkList(),
                getLicenseSubsRequest.getUnmarkList());
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        return new ResponseEntity<>(statusInfo, HttpStatus.valueOf((!statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS))
                ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 53. updateBillingName : "http://localhost:8080/RestPoCCorp/updateBillingName" : POST : "Interface
     * Interface to update a Billing Name of Billing Number"
     *
     * @throws KnCorpDelegationException
     * @throws IOException
     */
    @RequestMapping(value = "/updateBillingName", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = ": Interface to update a Billing Name of Billing Number",
            summary = "These marked subscribers will be preferred during downgrade operation",
            responses = {
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> updateBillingName(
            @Parameter(description = "updateBillingNameRequestBody: it contains the request params which is needed to "
                    + "process the updateBillingName request")
            @RequestBody KnJsonUpdateBillingNameRequest updateBillingNameRequest, @RequestHeader HttpHeaders headers) throws KnCorpDelegationException, IOException {
        final String methodName = "updateBillingName()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", updateBillingNameRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(updateBillingNameRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateBillingNameRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/updateBillingName");
        KnStatusInfo statusInfo = subsManagementService.updateBillingName(txnInfo, authInfo, headersMap, updateBillingNameRequest.getBillingNumber(),
                updateBillingNameRequest.getCorpId(), updateBillingNameRequest.getBillingName(), updateBillingNameRequest.getInContextIdInfo());
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        return new ResponseEntity<>(statusInfo, HttpStatus.valueOf((!statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS))
                ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }


    /**
     * Subscriber Management:
     * 54. forceSync : "http://localhost:8080/RestPoCCorp/forceSync" : POST : "Interface to ‘force sync’ a subscriber"
     */
    @RequestMapping(value = "/forceSync", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to ‘force sync’ a subscriber",
            summary = "Interface to ‘force sync’ a subscriber",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> forceSync(
            @Parameter(description = "forceSyncRequestBody: it contains the request params which is needed to process the force sync a subscriber")
            @RequestBody KnJsonMobileInfoRequest mobileInfoRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "forceSync()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", mobileInfoRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(mobileInfoRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(mobileInfoRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/forceSync");
        KnStatusInfo statusInfo = subsMgmtService.forceSync(txnInfo, authInfo, headersMap, mobileInfoRequest.getCorpId(),
                inContextIdInfo(mobileInfoRequest.getInContextIdInfo()), mobileInfoRequest.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 55. setTargetPermissions : "http://localhost:8080/RestPoCCorp/setTargetPermissions" : POST : "Interface to set
     * MCPTT Permission Bits"
     */
    @RequestMapping(value = "/setTargetPermissions", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to set MCPTT Permission bits for Authorized MDN",
            summary = "Interface to set a mapping for Authorized MDN with the corresponding Targets MDNs and allowed permissions " +
                    "for performing feature control by Authorized User",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> setTargetPermissions(
            @Parameter(description = "setTargetPermissionsRequestBody: it contains the request params which is needed to process MCPTT bits Mapping")
            @RequestBody KnJsonAuthUserPermissionsRequest authUserPermissionsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "setTargetPermissions()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", authUserPermissionsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(authUserPermissionsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(authUserPermissionsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/setTargetPermissions");
        KnStatusInfo statusInfo = subsMgmtService.setTargetPermissions(txnInfo, authInfo, headersMap, authUserPermissionsRequest.getCorpId(),
                inContextIdInfo(authUserPermissionsRequest.getInContextIdInfo()), authUserPermissionsRequest.getSubscriberMdn(),
                targetMdnPermList(authUserPermissionsRequest.getTargetMdnPermList()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 56. getTargetPermissions : "http://localhost:8080/RestPoCCorp/getTargetPermissions" : POST : "Interface to get the MCPTT bit mapping for an Authorized MDN"
     */
    @RequestMapping(value = "/getTargetPermissions", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to get the MCPTT bit mapping for an Authorized MDN",
            summary = "Interface to get the mapping for an Authorized MDN with the corresponding Targets MDNs and allowed permissions",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonTargetPermissionsResponse> getTargetPermissions(
            @Parameter(description = "getTargetPermissionsRequestBody: it contains the request params which is needed to process the getAuthUserPermissions request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getTargetPermissions()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getTargetPermissions");
        KnJsonTargetPermissionsResponse targetPermissionsResponse = (KnJsonTargetPermissionsResponse)
                subsMgmtService.getTargetPermissions(txnInfo, authInfo, headersMap, subscribersRequest.getCorpId(),
                        inContextIdInfo(subscribersRequest.getInContextIdInfo()), subscribersRequest.getSubscriberMdn(),
                        KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : targetPermissionsResponse - ", targetPermissionsResponse);
        targetPermissionsResponse.setTransactionInfo(transactionInfo(txnInfo));
        targetPermissionsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonTargetPermissionsResponse>(targetPermissionsResponse, HttpStatus.valueOf((!targetPermissionsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 57. getAuthorizedMdnList : "http://localhost:8080/RestPoCCorp/getAuthorizedMdnList" : POST : "Interface to retrieve List of Authorized Users"
     */
    @RequestMapping(value = "/getAuthorizedMdnList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve List of Authorized Users",
            summary = "Interface to retrieve List of Authorized Users for whome at least MCPTT bits are enabled",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonAuthorizedMdnListResponse> getAuthorizedMdnList(
            @Parameter(description = "getAuthorizedMdnListRequestBody: it contains the request params which is needed to process the getAuthorizedMdnList request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getAuthorizedMdnList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getAuthorizedMdnList");
        KnJsonAuthorizedMdnListResponse authorizedMdnListResponse = (KnJsonAuthorizedMdnListResponse)
                subsMgmtService.getAuthorizedMdnList(txnInfo, authInfo, headersMap, subscribersRequest.getCorpId(),
                        inContextIdInfo(subscribersRequest.getInContextIdInfo()), subscribersRequest.getSubscriberMdn(),
                        KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : authorizedMdnListResponse - ", authorizedMdnListResponse);
        authorizedMdnListResponse.setTransactionInfo(transactionInfo(txnInfo));
        authorizedMdnListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonAuthorizedMdnListResponse>(authorizedMdnListResponse, HttpStatus.valueOf((!authorizedMdnListResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 58. setSubsEmergencyAttributes : "http://localhost:8080/RestPoCCorp/setSubsEmergencyAttributes" : POST : "API to update the Subscriber's Emergency attributes"
     */
    @RequestMapping(value = "/setSubsEmergencyAttributes", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to update the Subscriber's Emergency attributes",
            summary = "Interface to update the Subscriber's Emergency attributes, E.g Emergency Initiate Permissions, Emergency Destination Type etc.",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> setSubsEmergencyAttributes(
            @Parameter(description = "setSubsEmergencyAttributesRequestBody: it contains the request params which is needed to process Emergency Attributes of an MDN")
            @RequestBody KnJsonEmergencyAttributesRequest emergencyAttributesRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "setEmergencyAttributes()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", emergencyAttributesRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(emergencyAttributesRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(emergencyAttributesRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/setSubsEmergencyAttributes");
        KnStatusInfo statusInfo = subsMgmtService.setEmergencyAttributes(txnInfo, authInfo, headersMap, emergencyAttributesRequest.getCorpId(),
                inContextIdInfo(emergencyAttributesRequest.getInContextIdInfo()), emergencyAttributesRequest.getSubscriberMdn(),
                subsEmergencyAttributes(emergencyAttributesRequest.getEmergencyAttributes()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 59. getSubsEmergencyAttributes : "http://localhost:8080/RestPoCCorp/getSubsEmergencyAttributes" : POST : "Interface to get the Emergency Attributes of a MDN"
     */
    @RequestMapping(value = "/getSubsEmergencyAttributes", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve the Emergency Attributes for an MDN",
            summary = "Interface to Retrieve the Emergency Attributes for an MDN; E.g Emergency Initiate Permissions, Emergency Destination Type etc.",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonEmergencyAttributesResponse> getSubsEmergencyAttributes(
            @Parameter(description = "getSubsEmergencyAttributesRequestBody: it contains the request params which is needed to process the getSubsEmergencyAttributes request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubsEmergencyAttributes()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubsEmergencyAttributes");
        KnJsonEmergencyAttributesResponse emergencyAttributesResponse = (KnJsonEmergencyAttributesResponse)
                subsMgmtService.getEmergencyAttributes(txnInfo, authInfo, headersMap, subscribersRequest.getCorpId(),
                        inContextIdInfo(subscribersRequest.getInContextIdInfo()), subscribersRequest.getSubscriberMdn(),
                        KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : emergencyAttributesResponse - ", emergencyAttributesResponse);
        emergencyAttributesResponse.setTransactionInfo(transactionInfo(txnInfo));
        emergencyAttributesResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonEmergencyAttributesResponse>(emergencyAttributesResponse, HttpStatus.valueOf((!emergencyAttributesResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 60. updateSubsAliasEntities : "http://localhost:8080/RestPoCCorp/updateSubsAliasEntities" : POST : "Interface to modify the subs alias entities"
     */
    /*@RequestMapping(value = "/updateSubsAliasEntities", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @ApiOperation(value = "Interface to modify the subs alias entities",
            summary = "Interface to modify the subs alias entities. E.g Alias MDN, UserId",
            responses = {@ApiResponse(code = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_NOT_FOUND, message = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_CONFLICT, message = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(code = KnCorpServiceConstants.S_SERVER_ERROR, message = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> updateSubsAliasEntities(
            @ApiParam(value = "updateSubsAliasEntitiesRequestBody: it contains the request params which is needed to process the updateSubsAliasEntities request")
            @RequestBody KnJsonUpdateSubsAliasEntitiesRequest updateSubsAliasEntitiesRequest) throws IOException {
        final String methodName = "updateSubsAliasEntities()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", updateSubsAliasEntitiesRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(updateSubsAliasEntitiesRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateSubsAliasEntitiesRequest.getAuthInfo());
        KnStatusInfo statusInfo = subsMgmtService.updateSubsAliasEntities(txnInfo, authInfo, updateSubsAliasEntitiesRequest.getCorpId(),
                inContextIdInfo(updateSubsAliasEntitiesRequest.getInContextIdInfo()), updateSubsAliasEntitiesRequest.getSubscriberMdn(),
                subsAliasEntities(updateSubsAliasEntitiesRequest.getSubsAliasEntities()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }
*/

    /**
     * Subscriber Management:
     * 61. generateTempPassword : "http://localhost:8080/RestPoCCorp/generateTempPassword" : POST : "Interface to generate temp password"
     */
    @RequestMapping(value = "/generateTempPassword", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to generate temp password", summary = "Interface to generate temp password for MDN",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonTempPasswordResponse> generateTempPassword(
            @Parameter(description = "generateTempPasswordRequestBody: it contains the request params which is needed to process the generateTempPassword request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "generateTempPassword()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/generateTempPassword");
        KnJsonTempPasswordResponse generateTempPassword = (KnJsonTempPasswordResponse) subsMgmtService.generateTempPassword(txnInfo,
                authInfo, headersMap, subscribersRequest.getCorpId(), inContextIdInfo(subscribersRequest.getInContextIdInfo()),
                subscribersRequest.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : generateTempPassword - ", generateTempPassword);
        generateTempPassword.setTransactionInfo(transactionInfo(txnInfo));
        generateTempPassword.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonTempPasswordResponse>(generateTempPassword, HttpStatus.valueOf((!generateTempPassword
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 62. sendTempPassword : "http://localhost:8080/RestPoCCorp/sendTempPassword" : POST : "Interface to Send temp password"
     */
    @RequestMapping(value = "/sendTempPassword", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to send temp password", summary = "Interface to generate send password for MDN",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> sendTempPassword(
            @Parameter(description = "sendTempPasswordRequestBody: it contains the request params which is needed to process the sendTempPassword request")
            @RequestBody KnJsonSubsTmpPwdRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "sendTempPassword()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/sendTempPassword");
        KnStatusInfo generateTempPassword = subsMgmtService.sendTempPassword(txnInfo,
                authInfo, headersMap, subscribersRequest.getCorpId(), inContextIdInfo(subscribersRequest.getInContextIdInfo()),
                subscribersRequest.getSubscriberMdn(), subscribersRequest.getAliasMdn(), subscribersRequest.getTmpPwdMode(),
                subscribersRequest.getTmpPwd(), subscribersRequest.getTmpPwdExpiry(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : generateTempPassword - ", generateTempPassword);
        generateTempPassword.setTransactionInfo(transactionInfo(txnInfo));
        generateTempPassword.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(generateTempPassword, HttpStatus.valueOf((!generateTempPassword
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 63. getUserEmergDest : "http://localhost:8080/RestPoCCorp/getUserEmergDest" : POST : "Interface to retrieve the
     * List of Users for which a given destination is configured as Emergency Destination"
     */
    @RequestMapping(value = "/getUserEmergDest", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve the List of Users for Emergency Destination", summary = "Interface to retrieve the List of Users for " +
            "which a given destination is configured as Emergency Destination",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonUserEmergDestReponse> getUserEmergDest(
            @Parameter(description = "getUserEmergDestRequestBody: it contains the request params which is needed to process the getUserEmergDest request")
            @RequestBody KnJsonUserEmergDestRequest userEmergDestRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "generateTempPassword()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", userEmergDestRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(userEmergDestRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(userEmergDestRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getUserEmergDest");
        KnJsonUserEmergDestReponse userEmergDestReponse = (KnJsonUserEmergDestReponse) subsMgmtService.getUserEmergDest(txnInfo,
                authInfo, headersMap, userEmergDestRequest.getCorpId(), inContextIdInfo(userEmergDestRequest.getInContextIdInfo()),
                userEmergDestRequest.getEmergDestType(), userEmergDestRequest.getEmergDest(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : userEmergDestReponse - ", userEmergDestReponse);
        userEmergDestReponse.setTransactionInfo(transactionInfo(txnInfo));
        userEmergDestReponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonUserEmergDestReponse>(userEmergDestReponse, HttpStatus.valueOf((!userEmergDestReponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management: Additional Talk Group List Feature: SDD_R9_0_P4_F_4: rqPOC_Addl_TG_CoprEnhn_1
     * 64. modifySubscriberTGList : "http://localhost:8080/RestPoCCorp/modifySubscriberTGList" : POST : "Interface to create or modify
     * the PTT TG list for PTT Radio Client type subscribers"
     */
    @RequestMapping(value = "/modifySubscriberTGList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to create or modify the PTT TG list for PTT Radio Client type subscribers",
            summary = "Interface to create or modify the PTT TG list for PTT Radio Client type subscribers",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifySubscriberTGList(
            @Parameter(description = "modifySubscriberTGListRequestBody: it contains the request params which is needed to process the modifySubscriberTGList request")
            @RequestBody KnJsonAddlTalkGroupRequest addlTalkGroupCampingRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getUserProfile()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", addlTalkGroupCampingRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(addlTalkGroupCampingRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(addlTalkGroupCampingRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifySubscriberTGList");
        KnStatusInfo statusInfo = groupService.modifySubscriberTGList(txnInfo, authInfo, headersMap, addlTalkGroupCampingRequest.getCorpId(),
                inContextIdInfo(addlTalkGroupCampingRequest.getInContextIdInfo()), addlTalkGroupCampingRequest.getSubscriberMdn(),
                tgListInfo(addlTalkGroupCampingRequest.getAddedAddlTGList()), tgListInfo(addlTalkGroupCampingRequest.getModifiedAddlTGList()),
                stringArrayInfo(addlTalkGroupCampingRequest.getRemovedAddlTGList()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management: Additional Talk Group List Feature: SDD_R9_0_P4_F_4: rqPOC_Addl_TG_CoprEnhn_3
     * 65. getSubscriberTGList : "http://localhost:8080/RestPoCCorp/getSubscriberTGList" : POST : "Interface to Retrieve PTT Radio Talk Group List"
     */
    @RequestMapping(value = "/getSubscriberTGList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to Retrieve PTT Radio Talk Group List", summary = "Interface to Retrieve PTT Radio Talk Group List",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonAddlTalkGroupResponse> getSubscriberTGList(
            @Parameter(description = "getSubscriberTGListRequestBody: it contains the request params which is needed to process the getSubscriberTGList request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getUserProfile()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscriberTGList");
        KnJsonAddlTalkGroupResponse addlTalkGroupResponse = (KnJsonAddlTalkGroupResponse) groupService.getSubscriberTGList(txnInfo,
                authInfo, headersMap, subscribersRequest.getCorpId(), inContextIdInfo(subscribersRequest.getInContextIdInfo()),
                subscribersRequest.getSubscriberMdn(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : addlTalkGroupResponse - ", addlTalkGroupResponse);
        addlTalkGroupResponse.setTransactionInfo(transactionInfo(txnInfo));
        addlTalkGroupResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonAddlTalkGroupResponse>(addlTalkGroupResponse, HttpStatus.valueOf((!addlTalkGroupResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Management: Additional Talk Group List Feature: SDD_R9_0_P4_F_4: rqPOC_Addl_TG_CoprEnhn_2
     * 66. deleteTGList : "http://localhost:8080/RestPoCCorp/deleteTGList" : POST : "Interface to delete PTT Radio TG list"
     */
    @RequestMapping(value = "/deleteTGList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to delete PTT Radio TG list", summary = "Interface to delete PTT Radio TG list",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> deleteTGList(
            @Parameter(description = "deleteTGListRequestBody: it contains the request params which is needed to process the deleteTGList request")
            @RequestBody KnJsonSubscribersRequest subscribersRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getUserProfile()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscribersRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscribersRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscribersRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/deleteTGList");
        KnStatusInfo statusInfo = groupService.deleteTGList(txnInfo, authInfo, headersMap, subscribersRequest.getCorpId(),
                inContextIdInfo(subscribersRequest.getInContextIdInfo()), subscribersRequest.getSubscriberMdn(),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management: Copy/Paste Requirement
     * 67. addBulkGroupsToSubscriber : "http://localhost:8080/RestPoCCorp/addBulkGroupsToSubscriber" : POST : "Interface to add bulk groups to subscriber"
     */
    @RequestMapping(value = "/addBulkGroupsToSubscriber", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to add bulk groups to subscriber", summary = "API to add bulk groups to subscriber or API to copy/paste groups to subscriber.\n" +
            "E.g: Subscriber A is having 50 groups then same 50 Groups can be pushed to Subscriber B in one shot",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> addBulkGroupsToSubscriber(
            @Parameter(description = "addBulkGroupsToSubscriberRequestBody: it contains the request params which is needed to process the addBulkGroupsToSubscriber request")
            @RequestBody KnJsonAddBulkGroupsToSubscriberRequest addBulkGroupsToSubscriber, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "addBulkGroupsToSubscriber()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", addBulkGroupsToSubscriber.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(addBulkGroupsToSubscriber.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(addBulkGroupsToSubscriber.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/addBulkGroupsToSubscriber");
        KnStatusInfo statusInfo = subsMgmtService.addBulkGroupsToSubscriber(txnInfo, authInfo, headersMap, addBulkGroupsToSubscriber.getCorpId(),
                inContextIdInfo(addBulkGroupsToSubscriber.getInContextIdInfo()), addBulkGroupsToSubscriber.getToMdn(),
                addBulkGroupsToSubscriber.getFromMdn(), stringArrayInfo(addBulkGroupsToSubscriber.getGroupIds()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!KnCorpServiceConstants.SUCCESS.equals(statusInfo
                .getCode())) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management: Copy/Paste Requirement
     * 68. createSubsATGScanList : "http://localhost:8080/RestPoCCorp/createSubsATGScanList" : POST : "Interface to create additional talk group list and scan list together"
     */
    @RequestMapping(value = "/createSubsATGScanList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to create additional talk group list and scan list together", summary = "Interface to create " +
            "additional talk group list and scan list together. Or Interface to copy/paste the Additional TG list and scan list to subscriber",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> createSubsATGScanList(
            @Parameter(description = "createSubsATGScanListRequestBody: it contains the request params which is needed to process the createSubsATGScanList request")
            @RequestBody KnJsonCreateSubsATGScanListRequest createSubsATGScanListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "createSubsATGScanList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", createSubsATGScanListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(createSubsATGScanListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(createSubsATGScanListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/createSubsATGScanList");
        KnStatusInfo statusInfo = subsMgmtService.createSubsATGScanList(txnInfo, authInfo, headersMap, createSubsATGScanListRequest.getCorpId(),
                inContextIdInfo(createSubsATGScanListRequest.getInContextIdInfo()), createSubsATGScanListRequest.getSubscriberMdn(),
                addlTalkGroups(createSubsATGScanListRequest.getAddlTalkGroups()), createSubsATGScanListRequest.getMode(),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!KnCorpServiceConstants.SUCCESS.equals(statusInfo
                .getCode())) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    @Operation(description = "Interface to create operation status message", summary = "Interface to create operation status message",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})

    @RequestMapping(value = "/createOSMList", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> createOSMList(
            @Parameter(description = "KnCreateCorpOSMInfo")
            @RequestBody KnCreateCorpOSMInfo createCorpOSMInfo, @RequestHeader HttpHeaders headers) {

        final String methodName = "createOSMList()";
        knLogger.info(methodName, "ENTRY : ", createCorpOSMInfo);
        KnTransactionInfo txnInfo = transactionInfo(createCorpOSMInfo.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(createCorpOSMInfo.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/createOSMList");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(createCorpOSMInfo.getInContextIdInfo());
        KnStatusInfo statusInfo = osmService.createOSMList(txnInfo, authInfo, headersMap, inContextIdInfo, createCorpOSMInfo.getCorpId(),
                createCorpOSMInfo.getOSMListName(), createCorpOSMInfo.getOSMMsgInfo(), createCorpOSMInfo.getDefaultValue());
        statusInfo.setTransactionInfo(createCorpOSMInfo.getTransactionInfo());
        statusInfo.setAuthInfo(createCorpOSMInfo.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    @Operation(description = "Interface to modify operation status message", summary = "Interface to modify(add/remove/modify) operation status message",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/modifyOSMList", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> modifyOSMList(@RequestBody KnUpdateCorpOSMInfo updateCorpOSMInfo, @RequestHeader HttpHeaders headers) {
        final String methodName = "updateOSMList()";
        knLogger.info(methodName, "ENTRY : ", updateCorpOSMInfo);
        KnTransactionInfo txnInfo = transactionInfo(updateCorpOSMInfo.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateCorpOSMInfo.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifyOSMList");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(updateCorpOSMInfo.getInContextIdInfo());

        KnStatusInfo statusInfo = osmService.updateOSMList(txnInfo, authInfo, headersMap, inContextIdInfo,
                updateCorpOSMInfo.getCorpId(), updateCorpOSMInfo.getOSMListId(), updateCorpOSMInfo.getOSMListName(), updateCorpOSMInfo.getDefaultValue(),
                updateCorpOSMInfo.getAddedOSMMsgList(), updateCorpOSMInfo.getModifiedOSMMsgList(), updateCorpOSMInfo.getRemovedOSMMsgList());
        statusInfo.setTransactionInfo(updateCorpOSMInfo.getTransactionInfo());
        statusInfo.setAuthInfo(updateCorpOSMInfo.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }


    @Operation(description = "Interface to delete operation status message List", summary = "Interface to delete operation status message List",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/deleteOSMList", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> deleteOSMList(@RequestBody KnDeleteCorpOSMInfo deleteCorpOSMInfo, @RequestHeader HttpHeaders headers) {
        final String methodName = "deleteOSMList()";
        knLogger.info(methodName, "ENTRY : ", deleteCorpOSMInfo);
        KnTransactionInfo txnInfo = transactionInfo(deleteCorpOSMInfo.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(deleteCorpOSMInfo.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/deleteOSMList");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(deleteCorpOSMInfo.getInContextIdInfo());

        KnStatusInfo statusInfo = osmService.deleteOSMList(txnInfo, authInfo, headersMap, inContextIdInfo, deleteCorpOSMInfo.getCorpId(), deleteCorpOSMInfo.getOSMListId());
        statusInfo.setTransactionInfo(deleteCorpOSMInfo.getTransactionInfo());
        statusInfo.setAuthInfo(deleteCorpOSMInfo.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    @Operation(description = "Interface to get operation status message List", summary = "Interface to get operation status message List",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/getOSMList", method = RequestMethod.POST)
    public ResponseEntity<KnCorpOSMInfoListResponse> getOSMList(@RequestBody KnGetCorpOSMInfoList getCorpOSMInfoList, @RequestHeader HttpHeaders headers) {
        final String methodName = "getOSMList()";
        knLogger.info(methodName, "ENTRY : ", getCorpOSMInfoList);
        KnTransactionInfo txnInfo = transactionInfo(getCorpOSMInfoList.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getCorpOSMInfoList.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getOSMList");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(getCorpOSMInfoList.getInContextIdInfo());

        KnCorpOSMInfoListResponse response = (KnCorpOSMInfoListResponse) osmService.getOSMList(txnInfo, authInfo, headersMap, inContextIdInfo, getCorpOSMInfoList.getCorpId());
        knLogger.info(methodName, "EXIT : ", response);
        return new ResponseEntity<>(response, getStatusCode(response.getCode()));
    }

    @Operation(description = "Interface to get operation status message group List", summary = "Interface to get operation status message group List",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/getOSMGroupList", method = RequestMethod.POST)
    public ResponseEntity<KnCorpOSMGroupListResponse> getOSMGroupList(@RequestBody KnGetCorpOSMGroupList getCorpOSMGroupList, @RequestHeader HttpHeaders headers) {
        final String methodName = "getOSMList()";
        knLogger.info(methodName, "ENTRY : ", getCorpOSMGroupList);
        KnTransactionInfo txnInfo = transactionInfo(getCorpOSMGroupList.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getCorpOSMGroupList.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getOSMGroupList");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(getCorpOSMGroupList.getInContextIdInfo());

        KnCorpOSMGroupListResponse response = (KnCorpOSMGroupListResponse) osmService.getOSMGroupList(txnInfo, authInfo, headersMap,
                inContextIdInfo, getCorpOSMGroupList.getCorpId(), getCorpOSMGroupList.getOSMListIds());
        knLogger.info(methodName, "EXIT : ", response);
        return new ResponseEntity<>(response, getStatusCode(response.getCode()));
    }

    @Operation(description = "Interface to get operation status message list details", summary = "Interface to get operation status message list details",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/getOSMDetails", method = RequestMethod.POST)
    public ResponseEntity<KnCorpOSMInfoListDetailsResponse> getOSMListDetails(@RequestBody KnGetCorpOSMInfoListDetails getCorpOSMInfoListDetails, @RequestHeader HttpHeaders headers) {
        final String methodName = "getOSMListDetails()";
        knLogger.info(methodName, "ENTRY : ", getCorpOSMInfoListDetails);
        KnTransactionInfo txnInfo = transactionInfo(getCorpOSMInfoListDetails.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getCorpOSMInfoListDetails.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getOSMDetails");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(getCorpOSMInfoListDetails.getInContextIdInfo());

        KnCorpOSMInfoListDetailsResponse response = (KnCorpOSMInfoListDetailsResponse) osmService.
                getOSMListDetails(txnInfo, authInfo, headersMap, inContextIdInfo, getCorpOSMInfoListDetails.getCorpId(), getCorpOSMInfoListDetails.getOSMListId());
        knLogger.info(methodName, "EXIT : ", response);
        return new ResponseEntity<>(response, getStatusCode(response.getCode()));
    }

    @Operation(description = "Interface to assign and remove operation status message list from corp",
            summary = "Interface to assign and remove operation status message list from corp",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/mapOSMIdAndGroups", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> assigningOSMIdToGroup(@RequestBody KnAssignRemoveOSMId assignRemoveOSMId, @RequestHeader HttpHeaders headers) {
        final String methodName = "assigningOSMIdToGroup()";
        knLogger.info(methodName, "ENTRY : ", assignRemoveOSMId);
        KnTransactionInfo txnInfo = transactionInfo(assignRemoveOSMId.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(assignRemoveOSMId.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/mapOSMIdAndGroups");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(assignRemoveOSMId.getInContextIdInfo());

        KnStatusInfo response = osmService.assignOSMIdToGroup(
                txnInfo, authInfo, headersMap, inContextIdInfo, assignRemoveOSMId.getCorpId(), assignRemoveOSMId.getOSMIdMap());

        response.setTransactionInfo(assignRemoveOSMId.getTransactionInfo());
        response.setAuthInfo(assignRemoveOSMId.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", response);
        return new ResponseEntity<>(response, getStatusCode(response.getCode()));
    }

    /**
     * Subscriber Management:
     * 76. updateCorpSubscriberMCSIds : "http://localhost:8080/RestPoCCorp/updateCorpSubscriberMCSIds" : POST : "Interface to modify subscriber mcsId"
     */
    @RequestMapping(value = "/updateCorpSubscriberMCSIds", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to modify the corp subscriber mcsIds",
            summary = "Interface to modify the corp subscriber property. E.g mcId, mcPttId, mcVideoId, mcDataId",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> updateCorpSubscriberMCSIds(
            @Parameter(description = "updateCorpSubscriberMCSIdsRequestBody: it contains the request params which is needed to process the updateCorpSubscriberMCSIds request")
            @RequestBody KnJsonUpdateCorpSubscriberMCSIdsRequest updateCorpSubscriberMCSIdsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "updateCorpSubscriberMCSIds()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", updateCorpSubscriberMCSIdsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(updateCorpSubscriberMCSIdsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateCorpSubscriberMCSIdsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/updateCorpSubscriberMCSIds");
        KnStatusInfo statusInfo = subsMgmtService.updateCorpSubscriberMCSIds(txnInfo, authInfo, headersMap, updateCorpSubscriberMCSIdsRequest.getCorpId(),
                inContextIdInfo(updateCorpSubscriberMCSIdsRequest.getInContextIdInfo()), updateCorpSubscriberMCSIdsRequest.getSubscriberMdn(),
                updateCorpSubscriberMCSIdsRequest.getAliasMdn(), updateCorpSubscriberMCSIdsRequest.getUserId(),
                subsProperties(updateCorpSubscriberMCSIdsRequest.getMcsIds()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 77. createUserProfile : "http://localhost:8080/RestPoCCorp/createUserProfile" : POST : "Interface to create user profile"
     */
    @Operation(description = "Interface to create user profile", summary = "Interface to create user profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/createUserProfile", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> createUserProfile(
            @Parameter(description = "KnCreateCorpUserProfile")
            @RequestBody KnCreateCorpUserProfile userProfile, @RequestHeader HttpHeaders headers) {

        final String methodName = "createUserProfile()";
        knLogger.info(methodName, "ENTRY : ", userProfile);

        KnTransactionInfo txnInfo = transactionInfo(userProfile.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(userProfile.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(userProfile.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/createUserProfile");
        KnStatusInfo statusInfo = userProfileService.createUserProfile(txnInfo, authInfo, headersMap, inContextIdInfo, userProfile.getCorpId(),
                userProfile.getUserProfileInfo(), userProfile.getOwnerIdList(), userProfile.getSharingEnabled(), userProfile.getUserProfileSharedCorpList());
        statusInfo.setTransactionInfo(userProfile.getTransactionInfo());
        statusInfo.setAuthInfo(userProfile.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 78. updateUserProfile : "http://localhost:8080/RestPoCCorp/modifyUserProfile" : POST : "Interface to modify user profile"
     */
    @Operation(description = "Interface to modify user profile", summary = "Interface to modify user profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/modifyUserProfile", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> modifyUserProfile(
            @Parameter(description = "KnUpdateCorpUserProfile")
            @RequestBody KnUpdateCorpUserProfile userProfile, @RequestHeader HttpHeaders headers) {

        final String methodName = "modifyUserProfile()";
        knLogger.info(methodName, "ENTRY : ", userProfile);
        KnTransactionInfo txnInfo = transactionInfo(userProfile.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(userProfile.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(userProfile.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifyUserProfile");
        KnStatusInfo statusInfo = userProfileService.updateUserProfile(txnInfo, authInfo, headersMap, inContextIdInfo,
                userProfile.getCorpId(), userProfile.getUserProfileId(), userProfile.getModifyUserProfileInfo()
                , userProfile.getAddedOwnerIdList(), userProfile.getRemovedOwnerIdList(), userProfile.getSharingEnabled(), userProfile.getAddUserProfileSharedCorpList(),
                userProfile.getRemoveUserProfileSharedCorpList(), userProfile.getVideoPermission());
        statusInfo.setTransactionInfo(userProfile.getTransactionInfo());
        statusInfo.setAuthInfo(userProfile.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 79. updateUserProfile : "http://localhost:8080/RestPoCCorp/deleteUserProfile" : POST : "Interface to delete user profile"
     */
    @Operation(description = "Interface to delete user profile", summary = "Interface to delete user profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/deleteUserProfile", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> deleteUserProfile(
            @Parameter(description = "KnDeleteCorpUserProfile")
            @RequestBody KnDeleteCorpUserProfile userProfile, @RequestHeader HttpHeaders headers) {

        final String methodName = "deleteUserProfile()";
        knLogger.info(methodName, "ENTRY : ", userProfile);
        KnTransactionInfo txnInfo = transactionInfo(userProfile.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(userProfile.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(userProfile.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/deleteUserProfile");
        KnStatusInfo statusInfo = userProfileService.deleteUserProfile(txnInfo, authInfo, headersMap, inContextIdInfo, userProfile.getCorpId(),
                userProfile.getUserProfileId());
        statusInfo.setTransactionInfo(userProfile.getTransactionInfo());
        statusInfo.setAuthInfo(userProfile.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 80. getUserProfileListByName : "http://localhost:8080/RestPoCCorp/getUserProfileListByName" : POST : "Interface to getUserProfileList By Name"
     */

    @RequestMapping(value = "/getUserProfileListByName", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the list of UserProfiles for the Corporate Admin based on the user profile name Search pattern",
            summary = "Interface to fetch the list of UserProfiles for the Corporate Admin based on the Search pattern",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonUserProfileList> getUserProfileListByName(
            @Parameter(description = "getUserProfileListByNameRequestBody: it contains the request params which is needed to process the getUserProfileList request")
            @RequestBody KnJsonGetUserProfileListByNameRequest getUserProfileListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getUserProfileListByName()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getUserProfileListRequest.getCorpId());
        knLogger.info(methodName, "ENTRY : ", "userProfileName:-", getUserProfileListRequest.getUserProfileName());
        knLogger.debug(methodName, "ENTRY : getUserProfileListRequest - ", getUserProfileListRequest);
        KnTransactionInfo txnInfo = transactionInfo(getUserProfileListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getUserProfileListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getUserProfileListByName");
        KnJsonUserProfileList userProfileListResponse = (KnJsonUserProfileList) userProfileService.getUserProfileListByName(txnInfo, authInfo, headersMap, getUserProfileListRequest.getCorpId(), getUserProfileListRequest.getUserProfileName(), inContextIdInfo(getUserProfileListRequest.getInContextIdInfo()),
                getUserProfileListRequest.getStartIndex(), getUserProfileListRequest.getFetchSize(), getUserProfileListRequest.getIsCaseSensitiveSearch(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : userProfileListResponse - ", userProfileListResponse);
        userProfileListResponse.setTransactionInfo(transactionInfo(txnInfo));
        userProfileListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonUserProfileList>(userProfileListResponse, HttpStatus.valueOf((!userProfileListResponse.getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 81. getSubscriberUserProfileList : "http://localhost:8080/RestPoCCorp/getSubscriberUserProfileList" : POST : "Interface to getUserProfileList assigned for a Subscriber"
     */

    @RequestMapping(value = "/getSubscriberUserProfileList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the list of UserProfiles associated with a Subscriber",
            summary = "Interface to fetch the list of UserProfiles associated with a Subscriber",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSubscriberUserProfileListResponse> getSubscriberUserProfileList(
            @Parameter(description = "getSubscriberUserProfileListBody: it contains the request params which is needed to process the getSubscriberUserProfileList request")
            @RequestBody KnJsonGetSubscriberUserProfileListRequest getUserProfileListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscriberUserProfileList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getUserProfileListRequest.getCorpId());
        knLogger.info(methodName, "ENTRY : ", "mdn:-", KnGDPRTemplate.mdn(getUserProfileListRequest.getMdn()));
        knLogger.debug(methodName, "ENTRY : getSubscriberUserProfileListRequest - ", getUserProfileListRequest);
        KnTransactionInfo txnInfo = transactionInfo(getUserProfileListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getUserProfileListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscriberUserProfileList");
        KnJsonSubscriberUserProfileListResponse userProfileListResponse = (KnJsonSubscriberUserProfileListResponse) userProfileService.getSubscriberUserProfileList(txnInfo, authInfo, headersMap, getUserProfileListRequest.getCorpId(), getUserProfileListRequest.getMdn(), inContextIdInfo(getUserProfileListRequest.getInContextIdInfo()),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : getSubscriberUserProfileListResponse - ", userProfileListResponse);
        userProfileListResponse.setTransactionInfo(transactionInfo(txnInfo));
        userProfileListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSubscriberUserProfileListResponse>(userProfileListResponse, HttpStatus.valueOf((!userProfileListResponse.getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 82. assignUserProfile : "http://localhost:8080/RestPoCCorp/assignUserProfile" : POST : "Interface to assignUserProfile for a Subscriber"
     */

    @Operation(description = "Interface to assign user profile", summary = "Interface to assign user profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_ACCEPTED, description = KnCorpServiceConstants.HTTP_ACCEPTED_MESSAGE)})
    @RequestMapping(value = "/assignUserProfile", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> assignUserProfile(
            @Parameter(description = "KnAssignCorpUserProfile")
            @RequestBody KnAssignCorpUserProfile userProfile, @RequestHeader HttpHeaders headers) {

        final String methodName = "assignUserProfile()";
        knLogger.info(methodName, "ENTRY : ", userProfile);
        String requestMdn = userProfile.getMdn();
        String requestUpmId = userProfile.getUserProfileId();
        KnStatusInfo statusInfo = new KnStatusInfo();

        KnTransactionInfo txnInfo = transactionInfo(userProfile.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(userProfile.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(userProfile.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/assignUserProfile");
        statusInfo = userProfileService.assignUserProfile(txnInfo, authInfo, headersMap, inContextIdInfo, userProfile.getCorpId(),
                requestMdn, userProfile.getIsDefaultProfile(), userProfile.getCallBackUri(), requestUpmId);
        statusInfo.setTransactionInfo(userProfile.getTransactionInfo());
        statusInfo.setAuthInfo(userProfile.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 83. unAssignUserProfile : "http://localhost:8080/RestPoCCorp/unAssignUserProfile" : POST : "Interface to unAssignUserProfile for a Subscriber"
     */

    @Operation(description = "Interface to unassign user profile", summary = "Interface to unassign user profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_ACCEPTED, description = KnCorpServiceConstants.HTTP_ACCEPTED_MESSAGE)})
    @RequestMapping(value = "/unAssignUserProfile", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> unAssignUserProfile(
            @Parameter(description = "KnUnAssignCorpUserProfile")
            @RequestBody KnUnAssignCorpUserProfile userProfile, @RequestHeader HttpHeaders headers) {

        final String methodName = "unAssignUserProfile()";
        knLogger.info(methodName, "ENTRY : ", userProfile);
        String requestUpmId = userProfile.getUserProfileId();

        KnTransactionInfo txnInfo = transactionInfo(userProfile.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(userProfile.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(userProfile.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/unAssignUserProfile");
        KnStatusInfo statusInfo = userProfileService.unassignUserProfile(txnInfo, authInfo, headersMap, inContextIdInfo, userProfile.getCorpId(),
                userProfile.getMdn(), userProfile.getIsDefaultProfile(), userProfile.getCallBackUri(), userProfile.getUserProfileId());
        statusInfo.setTransactionInfo(userProfile.getTransactionInfo());
        statusInfo.setAuthInfo(userProfile.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 84. getUserProfileSubscribersList : "http://localhost:8080/RestPoCCorp/getUserProfileSubscribersList" : POST : "Interface to getSubscriberList for a userProfile"
     */

    @RequestMapping(value = "/getUserProfileSubscribersList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the list of Subscribers associated with a User Profile",
            summary = "Interface to fetch the list of Subscribers associated with a User Profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonUserProfileSubscriberListResponse> getUserProfileSubscribersList(
            @Parameter(description = "KnJsonGetUserProfileSubscriberListRequest: it contains the request params which is needed to process the getUserProfileSubscriberList" +
                    " request")
            @RequestBody KnJsonGetUserProfileSubscriberListRequest getUserProfileSubscriberListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getUserProfileSubscribersList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getUserProfileSubscriberListRequest.getCorpId());
        knLogger.info(methodName, "ENTRY : ", "userProfileId:-", getUserProfileSubscriberListRequest.getUserProfileId());
        knLogger.debug(methodName, "ENTRY : getSubscriberUserProfileListRequest - ", getUserProfileSubscriberListRequest);
        KnTransactionInfo txnInfo = transactionInfo(getUserProfileSubscriberListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getUserProfileSubscriberListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getUserProfileSubscribersList");
        KnJsonUserProfileSubscriberListResponse userProfileSubscriberListResponse =
                (KnJsonUserProfileSubscriberListResponse) userProfileService.getUserProfileSubscriberList(txnInfo, authInfo, headersMap,
                        getUserProfileSubscriberListRequest.getCorpId(),
                        getUserProfileSubscriberListRequest.getUserProfileId(),
                        getUserProfileSubscriberListRequest.getStartIndex(),
                        getUserProfileSubscriberListRequest.getFetchSize(),
                        inContextIdInfo(getUserProfileSubscriberListRequest.getInContextIdInfo()),
                        KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : getUserProfileSubscribersList - ", userProfileSubscriberListResponse);
        userProfileSubscriberListResponse.setTransactionInfo(transactionInfo(txnInfo));
        userProfileSubscriberListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonUserProfileSubscriberListResponse>(userProfileSubscriberListResponse, HttpStatus.valueOf((!userProfileSubscriberListResponse.getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 85. updateDefaultProfile : "http://localhost:8080/RestPoCCorp/getUserProfileSubscribersList" : POST : "Interface to override default profile for a MDN"
     */

    @Operation(description = "Interface to update Default user Profile", summary = "Interface to update Default user Profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/updateDefaultProfile", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> updateDefaultProfile(
            @Parameter(description = "KnJsonUpdateDefaultProfileReq : it contains the request params which is needed to process the updateDefaultProfile" +
                    " request")
            @RequestBody KnJsonUpdateDefaultProfileReq defaultProfileReq, @RequestHeader HttpHeaders headers) {

        final String methodName = "updateDefaultProfile()";
        knLogger.info(methodName, "ENTRY : ", defaultProfileReq);
        KnTransactionInfo txnInfo = transactionInfo(defaultProfileReq.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(defaultProfileReq.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(defaultProfileReq.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/createUserProfile");
        KnStatusInfo statusInfo = userProfileService.updateDefaultProfile(txnInfo, authInfo, headersMap, inContextIdInfo, defaultProfileReq.getCorpId(),
                defaultProfileReq.getUserProfileId(), defaultProfileReq.getMdn(), defaultProfileReq.getIsDefaultProfile(), KnConstants.INTERFACE_TYPE.CORP_REST);
        statusInfo.setTransactionInfo(defaultProfileReq.getTransactionInfo());
        statusInfo.setAuthInfo(defaultProfileReq.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 85. getUserProfileList : "http://localhost:8080/RestPoCCorp/getUserProfileList" : POST : "Interface to getSubscriberList for a userProfile"
     */

    @RequestMapping(value = "/getUserProfileList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the list of UserProfiles for the Corporate Admin",
            summary = "Interface to fetch the list of UserProfiles for the Corporate Admin",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonUserProfileList> getUserProfileList(
            @Parameter(description = "getUserProfileListRequestBody: it contains the request params which is needed to process the getUserProfileList request")
            @RequestBody KnJsonGetUserProfileListRequest getUserProfileListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getUserProfileList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getUserProfileListRequest.getCorpId());
        knLogger.debug(methodName, "ENTRY : getUserProfileListRequest - ", getUserProfileListRequest);
        KnTransactionInfo txnInfo = transactionInfo(getUserProfileListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getUserProfileListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/getUserProfileList");
        KnJsonUserProfileList userProfileListResponse = (KnJsonUserProfileList) userProfileService.getUserProfileList(txnInfo, authInfo, headersMap, getUserProfileListRequest.getCorpId(), inContextIdInfo(getUserProfileListRequest.getInContextIdInfo()),
                getUserProfileListRequest.getStartIndex(), getUserProfileListRequest.getFetchSize(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : userProfileListResponse - ", userProfileListResponse);
        userProfileListResponse.setTransactionInfo(transactionInfo(txnInfo));
        userProfileListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonUserProfileList>(userProfileListResponse, HttpStatus.valueOf((!userProfileListResponse.getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }


    /**
     * User Profile Management:
     * 86. getUserProfile : "http://localhost:8080/RestPoCCorp/getUserProfile" : POST : "Interface which fetches the details of a specific profile"
     */
    @RequestMapping(value = "/getUserProfile", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which fetches the details of a specific profile",
            summary = "Interface which fetches the details of a specific profile", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonUserProfileDetailsResponse> getUserProfileDetails(
            @Parameter(description = "getUserProfileDetailsRequestBody: it contains the request params which is needed to process the getUserProfileDetails request")
            @RequestBody KnJsonGetUserProfileDetailsRequest getUserProfileDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getUserProfileDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getUserProfileDetailsRequest.getCorpId());
        knLogger.debug(methodName, "ENTRY : getUserProfileDetailsRequest - ", getUserProfileDetailsRequest);
        KnTransactionInfo txnInfo = transactionInfo(getUserProfileDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getUserProfileDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/getUserProfile");
        KnJsonUserProfileDetailsResponse userProfileDetailsResponse = (KnJsonUserProfileDetailsResponse) userProfileService.getUserProfileDetails(txnInfo, authInfo, headersMap, getUserProfileDetailsRequest.getCorpId(), getUserProfileDetailsRequest.getUserProfileId(),
                inContextIdInfo(getUserProfileDetailsRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : userProfileDetailsResponse - ", userProfileDetailsResponse);
        userProfileDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        userProfileDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonUserProfileDetailsResponse>(userProfileDetailsResponse, HttpStatus.valueOf((!userProfileDetailsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }


    /**
     * Group Profile Management: 87. createGroupProfile :
     * "http://localhost:8080/RestPoCCorp/groupprofile" : POST : "Interface which
     * create group profile"
     */
    @RequestMapping(value = "/groupprofile", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which create group profile", summary = "Interface which create group profile", responses =
            {
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> createGroupProfile(
            @Parameter(description = "createGroupProfile: it contains the request params which is needed to process the createGroupProfile request")
            @RequestBody KnJsonGroupProfileRequest groupProfileRequest,
            @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "createGroupProfile()";
        knLogger.info(methodName, "ENTRY : groupProfileRequest - ", groupProfileRequest);
        KnTransactionInfo txnInfo = transactionInfo(groupProfileRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(groupProfileRequest.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(groupProfileRequest.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofile");
        KnStatusInfo groupProfileDetailsResponse = groupProfileService.createGroupProfile(txnInfo, authInfo, headersMap,
                groupProfileRequest.getCorpId(), groupProfileRequest.getGrpProfileInfo(),inContextIdInfo);
        knLogger.info(methodName, "Response : groupProfileDetailsResponse - ", groupProfileDetailsResponse);
        groupProfileDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupProfileDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(groupProfileDetailsResponse,
                HttpStatus.valueOf((!groupProfileDetailsResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }

    /**
     * Group Profile Management: 88. getGroupProfileList :
     * "http://localhost:8080/RestPoCCorp/getgroupprofilelist" : POST : "Interface to
     * view Group Profile List."
     */
    @RequestMapping(value = "/getgroupprofilelist", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to view Group Profile List.", summary = "Interface to view Group Profile List.", responses = {
            @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGroupProfileListResponse> getGroupProfileList(
            @Parameter(description = "getGroupProfileList: it contains the request params which is needed to process the getGroupProfileList request")
            @RequestBody KnJsonGroupProfileListRequest groupProfileListRequest,
            @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getGroupProfileList()";
        knLogger.info(methodName, "ENTRY : groupProfileListRequest - ", groupProfileListRequest);
        KnTransactionInfo txnInfo = transactionInfo(groupProfileListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(groupProfileListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofilelist");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(groupProfileListRequest.getInContextIdInfo());
        KnJsonGroupProfileListResponse GroupProfileListResponse = groupProfileService.getGroupProfileList(txnInfo, authInfo, headersMap,
                groupProfileListRequest.getCorpId(), groupProfileListRequest.getStartIndex(),
                groupProfileListRequest.getFetchSize(),inContextIdInfo);
        knLogger.info(methodName, "Response : GroupProfileListResponse - ", GroupProfileListResponse);
        GroupProfileListResponse.setTransactionInfo(transactionInfo(txnInfo));
        GroupProfileListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupProfileListResponse>(GroupProfileListResponse,
                HttpStatus.valueOf((!GroupProfileListResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }

    /**
     * Group Profile Management: 89. getGroupProfile :
     * "http://localhost:8080/RestPoCCorp/getgroupprofiledetails" : POST : "Interface to view
     * Group Profile Details."
     */
    @RequestMapping(value = "/getgroupprofiledetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to view Group Profile Details.", summary = "Interface to view Group Profile Details.", responses = {
            @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> getGroupProfileDetails(
            @Parameter(description = "getGroupProfileDetails: it contains the request params which is needed to process the getGroupProfileDetails request")
            @RequestBody KnJsonGroupProfileDetailsRequest groupProfileDetailsRequest,
            @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getGroupProfileDetails()";
        knLogger.info(methodName, "ENTRY : groupProfileDetailsRequest - ", groupProfileDetailsRequest);

        KnTransactionInfo txnInfo = transactionInfo(groupProfileDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(groupProfileDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofile");
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(groupProfileDetailsRequest.getInContextIdInfo());
        KnStatusInfo groupProfileDetailsResponse = groupProfileService.getGroupProfileDetails(txnInfo, authInfo,
                headersMap, groupProfileDetailsRequest.getCorpId(), groupProfileDetailsRequest.getGrpProfileId(),
                groupProfileDetailsRequest.getGrpProfileName(),inContextIdInfo);
        knLogger.info(methodName, "Response : groupProfileDetailsResponse - ", groupProfileDetailsResponse);
        groupProfileDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupProfileDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(groupProfileDetailsResponse,
                HttpStatus.valueOf((!groupProfileDetailsResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));

    }


    /**
     * Group Profile Management: 90. createBulkGroups :
     * "http://localhost:8080/RestPoCCorp/groupprofile/groups" : POST : "Interface to create bulk groups with  group profile id or name"
     */
    @Operation(description = "Interface to create bulk group with a group profile", summary = "Interface to create bulk group with a group profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/groupprofile/grouplist", method = RequestMethod.POST)
    public ResponseEntity<KnStatusInfo> createBulkGroups(
            @Parameter(description = "KnJsonCreateBulkGroupsReq : Request object")
            @RequestBody KnJsonCreateBulkGroupsReq requestObj,
            @RequestHeader HttpHeaders headers) {

        final String methodName = "createBulkGroups()";
        knLogger.info(methodName, "ENTRY : ", requestObj);
        KnTransactionInfo txnInfo = transactionInfo(requestObj.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(requestObj.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(requestObj.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofile/groups");
        KnStatusInfo statusInfo = groupProfileService.createBulkGroups(txnInfo, authInfo, headersMap, inContextIdInfo, requestObj.getCorpId(),
                requestObj.getGroupNameList(), requestObj.getGrpProfileID(), requestObj.getGrpProfileName(), KnConstants.INTERFACE_TYPE.CORP_REST);
        statusInfo.setTransactionInfo(requestObj.getTransactionInfo());
        statusInfo.setAuthInfo(requestObj.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * Group Profile Management: 91. getProfileGroupList :
     * "http://localhost:8080/RestPoCCorp/groupprofile/getprofilegrouplist" : POST : "Interface to view list of all the groups that are created with a group profile."
     */
    @RequestMapping(value = "/groupprofile/getprofilegrouplist", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to view list of all the groups that are created with a group profile ", summary = "Interface to view list of all the groups that are created with a group profile.", responses = {
            @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGrpListResponse> getProfileGroupList(
            @Parameter(description = "getProfileGroupList: it contains the request params which is needed to process the getGroupListByProfielId request")
            @RequestBody KnJsonGetProfileGroupListRequest requestObj,
            @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getProfileGroupList()";
        knLogger.info(methodName, "ENTRY : groupProfileListRequest - ", requestObj);
        KnTransactionInfo txnInfo = transactionInfo(requestObj.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(requestObj.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(requestObj.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofile/groups");
        KnJsonGrpListResponse groupListResponse = (KnJsonGrpListResponse) groupProfileService.getProfileGroupList(txnInfo, authInfo, headersMap, inContextIdInfo,
                requestObj.getCorpId(), requestObj.getGrpProfileId(), requestObj.getGrpProfileName(), requestObj.getStartIndex(),
                requestObj.getFetchSize(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : groupListResponse - ", groupListResponse);
        groupListResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGrpListResponse>(groupListResponse,
                HttpStatus.valueOf((!groupListResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }

    /**
     * Group Profile Management: 92. searchgroupprofile :
     * "http://localhost:8080/RestPoCCorp/searchgroupprofile" : POST : "Interface to
     * view Group Profile List by name of grpProfileType"
     */
    @RequestMapping(value = "/searchgroupprofile", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to view Group Profile List by name of grpProfileType.",
            summary = "Interface to view Group Profile List by name of grpProfileType.", responses = {
            @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGroupProfileListResponse> searchgroupprofile(
            @Parameter(description = "searchgroupprofile: it contains the request params which is needed to process the searchgroupprofile request")
            @RequestBody KnJsonSearchGrpProfileRequest requestObj,
            @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "searchgroupprofile()";
        knLogger.info(methodName, "ENTRY : searchgroupprofile - ", requestObj);
        KnTransactionInfo txnInfo = transactionInfo(requestObj.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(requestObj.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(requestObj.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/searchgroupprofile");
        KnJsonGroupProfileListResponse response = (KnJsonGroupProfileListResponse) groupProfileService.searchgroupprofile(txnInfo, authInfo, headersMap, inContextIdInfo,
                requestObj.getCorpId(), requestObj.getStartIndex(), requestObj.getFetchSize(), requestObj.getGrpProfileName(),
                requestObj.getGrpType(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : searchgroupprofile Response - ", response);
        response.setTransactionInfo(transactionInfo(txnInfo));
        response.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupProfileListResponse>(response,
                HttpStatus.valueOf((!response.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }


    /**
     * Group Profile Management: 93. createGroupWithProfile :
     * "http://localhost:8080/RestPoCCorp/groupprofile/groups" : POST : "Interface to create a group with members using group profile id or name"
     */

    @RequestMapping(value = "/groupprofile/group", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which creates a Corporate group with group profile ID or Name for the Corporate Admin",
            summary = "Interface which creates a Corporate group with group profile ID or Name for the Corporate Admin.", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> createGroupWithProfile(
            @Parameter(description = "createGroupRequestBody: it contains the request params which is needed to process the request")
            @RequestBody KnJsonCreateGroupWithProfileReq createGroupRequest,
            @RequestHeader HttpHeaders headers) {
        final String methodName = "createGroupWithProfile()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", createGroupRequest.getCorpId());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofile/groups");
        KnTransactionInfo txnInfo = transactionInfo(createGroupRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(createGroupRequest.getAuthInfo());
        KnStatusInfo groupInfoResponse = groupProfileService.createGroupWithProfile(txnInfo,
                authInfo, headersMap, createGroupRequest.getCorpId(), createGroupRequest.getGroupName(),
                contactListInfo(createGroupRequest.getGroupMembers()), stringArrayInfo(createGroupRequest.getSublistIds()),
                inContextIdInfo(createGroupRequest.getInContextIdInfo()), contactListInfo(createGroupRequest.getSublistMemberProperties()),
                KnConstants.INTERFACE_TYPE.CORP_REST, createGroupRequest.getGrpProfileName(), createGroupRequest.getGrpProfileID(),
                createGroupRequest.getGrpShared(), createGroupRequest.getGrpSharedCopList());
        knLogger.info(methodName, "Response : groupInfoResponse - ", groupInfoResponse);
        groupInfoResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupInfoResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(groupInfoResponse, HttpStatus.valueOf((!groupInfoResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Group Profile Management: 94. modifyGroupProfile :
     * "http://localhost:8080/RestPoCCorp/groupprofile" : PUT : "Interface which
     * modify group profile"
     */
    @RequestMapping(value = "/groupprofile", method = RequestMethod.PUT, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which create group profile", summary = "Interface which modify group profile", responses
            = {
            @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifyGroupProfile(
            @Parameter(description = "modifyGroupProfile: it contains the request params which is needed to process the modifyGroupProfile request")
            @RequestBody KnJsonModifyGroupProfileRequest groupProfileRequest,
            @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "modifyGroupProfile()";
        knLogger.info(methodName, "ENTRY : groupProfileRequest - ", groupProfileRequest);
        KnTransactionInfo txnInfo = transactionInfo(groupProfileRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(groupProfileRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofile");
        KnStatusInfo groupProfileDetailsResponse = groupProfileService.modifyGroupProfile(txnInfo, authInfo, headersMap,
                groupProfileRequest.getCorpId(), groupProfileRequest.getGrpProfileInfo(),
                inContextIdInfo(groupProfileRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : groupProfileDetailsResponse - ", groupProfileDetailsResponse);
        groupProfileDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupProfileDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(groupProfileDetailsResponse,
                HttpStatus.valueOf((!groupProfileDetailsResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }

    /**
     * Group Profile Management: 95. deleteBulkGroups :
     * "http://localhost:8080/RestPoCCorp/groupprofile/grouplist" : DELETE : "Interface to delete bulk group which are created with a group profile"
     */
    @Operation(description = "Interface to delete bulk group which are created with group profile", summary = "Interface to delete bulk group which are created with a group profile",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    @RequestMapping(value = "/groupprofile/grouplist", method = RequestMethod.DELETE)
    public ResponseEntity<KnStatusInfo> deleteBulkGroups(
            @Parameter(description = "KnJsonDeleteBulkGroupsReq : Request object")
            @RequestBody KnJsonDeleteBulkGroupsReq requestObj,
            @RequestHeader HttpHeaders headers) {

        final String methodName = "deleteBulkGroups()";
        knLogger.info(methodName, "ENTRY : ", requestObj);
        KnTransactionInfo txnInfo = transactionInfo(requestObj.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(requestObj.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(requestObj.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofile/grouplist");
        KnStatusInfo statusInfo = groupProfileService.deleteBulkGroups(txnInfo, authInfo, headersMap, inContextIdInfo, requestObj.getCorpId(),
                requestObj.getGroupIdList(), requestObj.getGrpProfileID(), requestObj.getGrpProfileName(), KnConstants.INTERFACE_TYPE.CORP_REST);
        statusInfo.setTransactionInfo(requestObj.getTransactionInfo());
        statusInfo.setAuthInfo(requestObj.getAuthInfo());
        knLogger.info(methodName, "EXIT : ", statusInfo);
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * Group Profile Management: 96. deleteGroupProfile
     * "http://localhost:8080/RestPoCCorp/groupprofile" : DELETE : "Interface which  delete group profile"
     */
    @RequestMapping(value = "/groupprofile", method = DELETE, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which delete group profile", summary = "Interface which delete group profile", responses = {
            @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> deleteGroupProfile(
            @Parameter(description = "deleteGroupProfile: it contains the request params which is needed to process the deleteGroupProfile request")
            @RequestBody KnJsonDeleteGroupProfileReq groupProfileRequest,
            @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "deleteGroupProfile()";
        knLogger.info(methodName, "ENTRY : groupProfileRequest - ", groupProfileRequest);
        KnTransactionInfo txnInfo = transactionInfo(groupProfileRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(groupProfileRequest.getAuthInfo());
        KnInContextIdInfo inContextIdInfo = inContextIdInfo(groupProfileRequest.getInContextIdInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupprofile");
        KnStatusInfo deleteGroupProfileResponse = groupProfileService.deleteGroupProfile(txnInfo, authInfo, headersMap, inContextIdInfo,
                groupProfileRequest.getCorpId(), groupProfileRequest.getGrpProfileID(), groupProfileRequest.getGrpProfileName(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : deleteGroupProfileResponse - ", deleteGroupProfileResponse);
        deleteGroupProfileResponse.setTransactionInfo(transactionInfo(txnInfo));
        deleteGroupProfileResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(deleteGroupProfileResponse,
                HttpStatus.valueOf((!deleteGroupProfileResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }


    /**
     * Generic Service Management:
     * 97. getSharedCorpTrustMatrix : "http://localhost:8080/RestPoCCorp/getSharedCorpTrustMatrix" : POST : "Interface to retrieve the trust matix of the corporate"
     *
     * @return
     */
    @RequestMapping(value = "/getSharedCorpTrustMatrix", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve all the id details list for a Corporation",
            summary = "Interface to retrive the list of shared corporates for the corporate, only extCorpId will be passed  " +
                    "MasterList versionId is not required to be passed for this API", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnSharedMatrixResponse> getSharedCorpTrustMatrix(
            @Parameter(description = "getSharedCorpTrustMatrixRequestBody: it contains the request params which is needed to process the getSharedCorpTrustMatrix request")
            @RequestBody KnJsonTrustMatrixRequest trustMatrixRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSharedCorpTrustMatrix()";
        knLogger.info(methodName, "ENTRY : ", "extCorpId:-", trustMatrixRequest.getExtCorpId());
        KnTransactionInfo txnInfo = transactionInfo(trustMatrixRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(trustMatrixRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSharedCorpTrustMatrix");
        KnSharedMatrixResponse sharedMatrixResponse = (KnSharedMatrixResponse) genericService.getCorpSharedTrustMatrix(txnInfo, trustMatrixRequest, headersMap, authInfo);
        knLogger.info(methodName, "Response code: ", (sharedMatrixResponse != null &&
                sharedMatrixResponse.getCode() != null) ? sharedMatrixResponse.getCode() : "null");
        sharedMatrixResponse.setTransactionInfo(transactionInfo(txnInfo));
        sharedMatrixResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnSharedMatrixResponse>(sharedMatrixResponse,
                HttpStatus.valueOf((!sharedMatrixResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }

    /**
     * Generic Service Management:
     * 98. updateTrustMatrix : "http://localhost:8080/RestPoCCorp/updateTrustMatrix" : POST
     */
    @RequestMapping(value = "/updateTrustMatrix", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to update the corp trust matrix with optional hierarchy scoping",
            summary = "Update or create a corp-to-corp trust matrix entry (op 402)",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonUpdateTrustMatrixResponse> updateTrustMatrix(
            @Parameter(description = "updateTrustMatrixRequestBody")
            @RequestBody KnJsonUpdateTrustMatrixRequest updateTrustMatrixRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "updateTrustMatrix()";
        knLogger.info(methodName, "ENTRY : sourceCorpId:-", updateTrustMatrixRequest.getSourceCorpId());
        KnTransactionInfo txnInfo = transactionInfo(updateTrustMatrixRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateTrustMatrixRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/updateTrustMatrix");
        KnJsonUpdateTrustMatrixResponse updateTrustMatrixResponse = (KnJsonUpdateTrustMatrixResponse) genericService.updateCorpTrustMatrix(txnInfo, updateTrustMatrixRequest, headersMap, authInfo);
        knLogger.info(methodName, "Response : updateTrustMatrixResponse - ", updateTrustMatrixResponse);
        updateTrustMatrixResponse.setTransactionInfo(transactionInfo(txnInfo));
        updateTrustMatrixResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonUpdateTrustMatrixResponse>(updateTrustMatrixResponse,
                HttpStatus.valueOf((!updateTrustMatrixResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }

    /**
     * Generic Service Management:
     * 99. deleteCorpTrustMatrix : "http://localhost:8080/RestPoCCorp/deleteCorpTrustMatrix" : POST
     */
    @RequestMapping(value = "/deleteCorpTrustMatrix", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to delete a corp trust matrix entry, optionally with hierarchy scoping",
            summary = "Delete a corp-to-corp trust matrix entry (op 403)",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonDeleteCorpTrustMatrixResponse> deleteCorpTrustMatrix(
            @Parameter(description = "deleteCorpTrustMatrixRequestBody")
            @RequestBody KnJsonDeleteCorpTrustMatrixRequest deleteCorpTrustMatrixRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "deleteCorpTrustMatrix()";
        knLogger.info(methodName, "ENTRY : sourceCorpId:-", deleteCorpTrustMatrixRequest.getSourceCorpId());
        KnTransactionInfo txnInfo = transactionInfo(deleteCorpTrustMatrixRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(deleteCorpTrustMatrixRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/deleteCorpTrustMatrix");
        KnJsonDeleteCorpTrustMatrixResponse deleteCorpTrustMatrixResponse = (KnJsonDeleteCorpTrustMatrixResponse) genericService.deleteCorpTrustMatrix(txnInfo, deleteCorpTrustMatrixRequest, headersMap, authInfo);
        knLogger.info(methodName, "Response : deleteCorpTrustMatrixResponse - ", deleteCorpTrustMatrixResponse);
        deleteCorpTrustMatrixResponse.setTransactionInfo(transactionInfo(txnInfo));
        deleteCorpTrustMatrixResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonDeleteCorpTrustMatrixResponse>(deleteCorpTrustMatrixResponse,
                HttpStatus.valueOf((!deleteCorpTrustMatrixResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }


    /**
     * Subscriber Management:
     * 98. Send Trk Material Mail : "http://localhost:8080/RestPoCCorp/sendTrkMaterialMail" : POST : "Interface
     * to Trk Material Mail for 3rd Party 3GPP Subscribers "
     */
    @RequestMapping(value = "/sendTrkMaterialMail", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to send Trk Material Mail for 3rd Party 3GPP Subscribers ",
            summary = "Interface to send Trk Material Mail for 3rd Party 3GPP Subscribers ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> sendTrkMaterialMail(
            @Parameter(description = "sendTrkMaterialMailRequestBody: it contains the request params which is needed to " +
                    "process the sendTrkMaterialMail request")
            @RequestBody KnJsonCorpSendTrkMaterialRequest sendTrkMaterialRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "sendTrkMaterialMail()";
        if (sendTrkMaterialRequest == null) {
            KnStatusInfo statusInfo = new KnStatusInfo();
            statusInfo.setCode(KnCorpServiceConstants.S_BAD_REQUEST);
            return new ResponseEntity<>(statusInfo, HttpStatus.BAD_REQUEST);
        }
        knLogger.info(methodName, "ENTRY : ", "corpId:-", sendTrkMaterialRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(sendTrkMaterialRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(sendTrkMaterialRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/sendTrkMaterialMail");
        KnStatusInfo statusInfo = subsMgmtService.sendTrkMaterialMail(txnInfo, authInfo, headersMap, sendTrkMaterialRequest.getCorpId(),
                inContextIdInfo(sendTrkMaterialRequest.getInContextIdInfo()), sendTrkMaterialRequest.getSubscriberMdn(),
                sendTrkMaterialRequest.getAliasMdn(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        HttpStatus status = statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS) ? HttpStatus.OK : HttpStatus.CONFLICT;
        return new ResponseEntity<>(statusInfo, status);
    }

    /**
     * 2.10 User Profile Management: User profile Requirement
     * 99. getAsyncOpStatus : "http://localhost:8080/RestPoCCorp/getAsyncOpStatus" : POST : "Interface to create user profile"
     *
     * @return
     */
    @RequestMapping(value = "/getAsyncOpStatus", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to send Trk Material Mail for 3rd Party 3GPP Subscribers ",
            summary = "Interface to send Trk Material Mail for 3rd Party 3GPP Subscribers ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_TOO_MANY_REQUESTS, description = KnCorpServiceConstants.TOO_MANY_REQUESTS_MESSAGE)})
    public ResponseEntity<KnAssyncOpStatus> getAsyncOpStatus(
            @Parameter(description = "getAsyncOpStatusRequestBody: it contains the request params which is needed to " +
                    "process the getAsyncOpStatus request")
            @RequestBody KnJsonCorpGetAsyncOpStatusRequest getAsyncOpStatusRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getAsyncOpStatus()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getAsyncOpStatusRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getAsyncOpStatusRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getAsyncOpStatusRequest.getAuthInfo());
        //check whether
        if (!simpleRateLimiter.tryAcquire()) {
            knLogger.error(methodName, "Request limit is exceeded hence rejecting the request");
            KnAssyncOpStatus statusInfo = new KnAssyncOpStatus();
            statusInfo.setTransactionInfo(transactionInfo(txnInfo));
            statusInfo.setAuthInfo(authInfo(authInfo));
            statusInfo.setCode(String.valueOf(KnCorpServiceConstants.TOO_MANY_REQUESTS));
            statusInfo.setMessage(KnCorpServiceConstants.TOO_MANY_REQUESTS_MESSAGE);
            return new ResponseEntity<KnAssyncOpStatus>(statusInfo,
                    HttpStatus.valueOf(KnCorpServiceConstants.TOO_MANY_REQUESTS));
        }
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getAsyncOpStatus");
        KnAssyncOpStatus statusInfo = (KnAssyncOpStatus) userProfileService.getAsyncOpStatusRequest(txnInfo, authInfo, headersMap, getAsyncOpStatusRequest.getInContextIdInfo(), getAsyncOpStatusRequest.getCorpId(),
                getAsyncOpStatusRequest);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));

        return new ResponseEntity<KnAssyncOpStatus>(statusInfo,
                HttpStatus.valueOf((!statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }


    /**
     * 2.10 Client Settings Management: Client Settings Requirement
     * 100. setSubscrClientSettings : "https://kodiaknetworks.com/RestPoCCorp/setSubscrClientSettings" : POST : "Interface to set the client settings"
     *
     * @return
     */
    @RequestMapping(value = "/setSubscrClientSettings", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to modify the corp subscriber property",
            summary = "Interface to modify the corp subscriber property. E.g Name, SubscriptionType, Email",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> setSubscrClientSettings(
            @Parameter(description = "setSubscrClientSettingsRequestBody: it contains the request params which is needed to process the updateCorpSubscriber request")
            @RequestBody KnJsonSubscrClientSettingsRequest setClientSettingsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "setSubscrClientSettings()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", setClientSettingsRequest);
        KnTransactionInfo txnInfo = transactionInfo(setClientSettingsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(setClientSettingsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/setSubscrClientSettings");
        KnStatusInfo statusInfo = subsMgmtService.setSubscrClientSettings(txnInfo, authInfo, headersMap, setClientSettingsRequest.getCorpId(),
                inContextIdInfo(setClientSettingsRequest.getInContextIdInfo()), setClientSettingsRequest.getMdnList(),
                setClientSettingsRequest.getClientSettings(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Subscriber Management:
     * 101. Get Subscriber Client Settings : "http://localhost:8080/RestPoCCorp/getSubscrClientSettings" : POST : "Interface
     * to get the subscriber client settings "
     *
     * @return
     */
    @RequestMapping(value = "/getSubscrClientSettings", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to to get the subscriber client settings",
            summary = "Interface to get the subscriber client settings ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGetSubscrClientSettingsResponse> getSubscrClientSettings(
            @Parameter(description = "getSubcrClientSettings: it contains the request params which is needed to " +
                    "process the getSubcrClientSettings request")
            @RequestBody KnJsonGetSubscrClientSettingsRequest subscrClientSettingsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "setSubscrClientSettings()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", subscrClientSettingsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(subscrClientSettingsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(subscrClientSettingsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscrClientSettings");
        KnJsonGetSubscrClientSettingsResponse statusInfo = (KnJsonGetSubscrClientSettingsResponse) subsMgmtService.getSubscrClientSettings(txnInfo, authInfo, headersMap, subscrClientSettingsRequest.getCorpId(),
                inContextIdInfo(subscrClientSettingsRequest.getInContextIdInfo()), subscrClientSettingsRequest.getMdn(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));

        return new ResponseEntity<KnJsonGetSubscrClientSettingsResponse>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.4. Group Management : 2.4.13 Set UGW/LMR Config for a Group
     * 102. modifyGroupsUGWConfig : "http://localhost:8080/RestPoCCorp/modifyGroupsUGWConfig"
     * POST : "Interface to set UGW Configurations associated with the broadband group by the UGW portal "
     *
     * @return KnStatusInfo
     */
    @RequestMapping(value = "/modifyGroupsUGWConfig", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = " Interface which can be used to set UGW Configurations associated with the broadband group by the UGW portal",
            summary = " Interface which can be used to set UGW Configurations associated with the broadband group by the UGW portal ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifyGroupsUGWConfig(
            @Parameter(description = "modifyGroupsUGWConfigRequest: it contains the request params which is needed to " +
                    "process the modifyGroupsUGWConfigRequest request")
            @RequestBody KnJsonmodifyGroupsUGWConfigRequest modifyGroupsUGWConfigRequest, @RequestHeader HttpHeaders headers) throws IOException {

        final String methodName = "modifyGroupsUGWConfig()";

        knLogger.info(methodName, "ENTRY : ", "corpId:-", modifyGroupsUGWConfigRequest.getCorpId(), " groupId:", modifyGroupsUGWConfigRequest.getGroupId());
        knLogger.debug(methodName, " ugwConfig:", modifyGroupsUGWConfigRequest.getUgwConfig());
        KnTransactionInfo txnInfo = transactionInfo(modifyGroupsUGWConfigRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(modifyGroupsUGWConfigRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifyGroupsUGWConfig");


        KnStatusInfo statusInfo = groupService.modifyGroupsUGWConfig(txnInfo, authInfo
                , inContextIdInfo(modifyGroupsUGWConfigRequest.getInContextIdInfo()), headersMap
                , modifyGroupsUGWConfigRequest.getCorpId(), modifyGroupsUGWConfigRequest.getGroupId(), modifyGroupsUGWConfigRequest.getUgwConfig());
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);

        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));

        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * Group Management:
     * 103. getGroupsUGWConfig : "http://localhost:8080/RestPoCCorp/getGroupsUGWConfig" : POST : "Interface which fetches the details of a specific Corporate group"
     */
    @RequestMapping(value = "/getGroupsUGWConfig", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch UGW Configurations associated with the broadband group by the UGW portal",
            summary = "Interface to fetch UGW Configurations associated with the broadband group by the UGW portal", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGroupUGWConfigDetailsResponse> getGroupsUGWConfigDetails(
            @Parameter(description = "getGroupDetailsRequestBody: it contains the request params which is needed to process the getGroupDetails request")
            @RequestBody KnJsonGetGroupUGWConfigDetailsRequest getGroupsUGWConfigDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getGroupsUGWConfigDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getGroupsUGWConfigDetailsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getGroupsUGWConfigDetailsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getGroupsUGWConfigDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getGroupsUGWConfig");
        KnJsonGroupUGWConfigDetailsResponse groupDetailsResponse = (KnJsonGroupUGWConfigDetailsResponse) groupService.getGroupsUGWConfigDetails(txnInfo,
                authInfo, headersMap, getGroupsUGWConfigDetailsRequest.getCorpId(), getGroupsUGWConfigDetailsRequest.getGroupId(),
                inContextIdInfo(getGroupsUGWConfigDetailsRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : groupUGWConfigDetailsResponse - ", groupDetailsResponse);
        groupDetailsResponse.setTransactionInfo(transactionInfo(txnInfo));
        groupDetailsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGroupUGWConfigDetailsResponse>(groupDetailsResponse, HttpStatus.valueOf((!groupDetailsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Contact Managemen:
     * 104. assignCommonContactList : "http://localhost:8080/RestPoCCorp/assignCommonContactList" : POST : "Interface which fetches the details of a specific Corporate group"
     */
    @RequestMapping(value = "/assignCommonContactList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = " Interface to assign common contact list to one or more subscribers",
            summary = " Interface to assign common contact list to one or more subscribers (restricted to 20)",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> assignCommonContactListToSubscribers(
            @Parameter(description = "assignCommonContactListToSubscribersRequestBody: it contains the request params which is needed to process the assignCommonContactListToSubscribers request")
            @RequestBody KnJsonCommonContactListRequest assignCommonContactList, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "assignCommonContactListToSubscribers()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", assignCommonContactList.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(assignCommonContactList.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(assignCommonContactList.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/assignCommonContactList");
        KnStatusInfo statusInfo = sublistService.assignCommonContactListToSubscribers(txnInfo, authInfo, headersMap, assignCommonContactList.getCorpId(),
                assignCommonContactList.getCommonSubListId(), assignCommonContactList.getMdnList(),
                inContextIdInfo(assignCommonContactList.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : assignCommonContactListToSubscribersStatusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * 2.3 Sublist Management : 2.3.10 unAssignCommonContactList
     * 105. unAssignCommonContactList : "http://localhost:8080/RestPoCCorp/unAssignCommonContactList"
     * POST : "Interface to unassign common contact list from one or more subscribers"
     *
     * @return KnStatusInfo
     */
    @RequestMapping(value = "/unAssignCommonContactList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = " Interface to unassign common contact list from one or more subscribers",
            summary = " Interface to unassign common contact list from one or more subscribers",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> unAssignCommonContactList(
            @Parameter(description = "unAssignCommonContactList: it contains the request params which is needed to " +
                    "process the unAssignCommonContactList request")
            @RequestBody KnJsonCommonContactListRequest commonContactListReq, @RequestHeader HttpHeaders headers) throws IOException {

        final String methodName = "unAssignCommonContactList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", commonContactListReq.getCorpId()
                , " CommonSubListId:", commonContactListReq.getCommonSubListId());
        knLogger.debug(methodName, " mdnList", KnGDPRTemplate.mdnList(commonContactListReq.getMdnList()));
        KnTransactionInfo txnInfo = transactionInfo(commonContactListReq.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(commonContactListReq.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/unAssignCommonContactList");
        KnStatusInfo statusInfo = sublistService.unAssignCommonContactList(txnInfo, authInfo
                , inContextIdInfo(commonContactListReq.getInContextIdInfo()), headersMap
                , commonContactListReq.getCorpId(), commonContactListReq.getCommonSubListId()
                , commonContactListReq.getMdnList());
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<>(statusInfo, getStatusCode(statusInfo.getCode()));
    }

    /**
     * 2.12 Device Profile Management
     * 106. getDeviceList : "http://localhost:8080/RestPoCCorp/getDeviceList" : POST : "Interface to fetch this list of devices available in the corporate"
     */
    @RequestMapping(value = "/getDeviceList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch this list of devices available in the corporate",
            summary = "Interface to fetch this list of devices available in the corporate", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGetDeviceListResponse> getDeviceList(
            @Parameter(description = "getDeviceList: Interface to fetch this list of devices available in the corporate")
            @RequestBody KnJsonGetDeviceListRequest getDeviceList, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getDeviceList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getDeviceList.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getDeviceList.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getDeviceList.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getDeviceList");
        KnJsonGetDeviceListResponse getDeviceListResp = (KnJsonGetDeviceListResponse) deviceProfileMgmtService.getDeviceList(txnInfo,
                authInfo, headersMap, getDeviceList.getCorpId(), getDeviceList.getFilterType(),
                getDeviceList.getNextToken(), getDeviceList.getFetchSize());
        knLogger.info(methodName, "Response : getDeviceListResp - ", getDeviceListResp);
        getDeviceListResp.setTransactionInfo(transactionInfo(txnInfo));
        getDeviceListResp.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGetDeviceListResponse>(getDeviceListResp, HttpStatus.valueOf((!getDeviceListResp
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.12 Device Profile Management
     * 107. getDeviceDetails : "http://localhost:8080/RestPoCCorp/getDeviceDetails" : POST : "Interface to fetch device details info available in the corporate"
     */
    @RequestMapping(value = "/getDeviceDetails", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to get the Device info details",
            summary = "Interface to get the Device info details ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonDeviceInfoResponse> getDeviceDetails(
            @Parameter(description = "getDeviceDetails: it contains the request params which is needed to " +
                    "process the getDeviceDetails request")
            @RequestBody KnGetDeviceInfoRequest knGetDeviceInfoRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getDeviceDetails()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", knGetDeviceInfoRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(knGetDeviceInfoRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(knGetDeviceInfoRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getDeviceDetails");
        KnJsonDeviceInfoResponse statusInfo = (KnJsonDeviceInfoResponse) deviceProfileMgmtService.getDeviceDetails(txnInfo, authInfo, headersMap, knGetDeviceInfoRequest.getCorpId(),
                inContextIdInfo(knGetDeviceInfoRequest.getInContextIdInfo()), knGetDeviceInfoRequest.getDeviceId(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));

        return new ResponseEntity<KnJsonDeviceInfoResponse>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.13 Corporate Statistics
     * 108. getSubscriberStats : "http://localhost:8080/RestPoCCorp/getSubscriberStats" : POST : "Interface to fetch Statistics of Subscribers in the corporate"
     */
    @RequestMapping(value = "/getSubscriberStats", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch this list of devices available in the corporate",
            summary = "Interface to fetch Statistics of Subscribers in the corporate", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonSubsStatsResponse> getSubscriberStats(
            @Parameter(description = "getSubscriberStats: Interface to fetch Statistics of Subscribers in the corporate")
            @RequestBody KnJsonGetAllSublistsRequest getSubscriberStats, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getSubscriberStats()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getSubscriberStats.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getSubscriberStats.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getSubscriberStats.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getSubscriberStats");
        KnJsonSubsStatsResponse subsStatsResponse = (KnJsonSubsStatsResponse) statsProfileMgmtService.getSubscriberStatsForCorp(txnInfo,
                authInfo, headersMap, getSubscriberStats.getCorpId(), inContextIdInfo(getSubscriberStats.getInContextIdInfo()));
        knLogger.info(methodName, "Response : subsStatsResponse - ", subsStatsResponse);
        subsStatsResponse.setTransactionInfo(transactionInfo(txnInfo));
        subsStatsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonSubsStatsResponse>(subsStatsResponse, HttpStatus.valueOf((!subsStatsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.13 Corporate Statistics
     * 109. getDeviceStats : "http://localhost:8080/RestPoCCorp/getDeviceStats" : POST : "Interface to fetch the device statistics in a corporate"
     */
    @RequestMapping(value = "/getDeviceStats", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to fetch the device statistics in a corporate",
            summary = "Interface to fetch Statistics of device in the corporate", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonDeviceStatsResponse> getDeviceStats(
            @Parameter(description = "getDeviceStats: Interface to fetch Statistics of Devices in a corporate")
            @RequestBody KnJsonGetDeviceRequest getDeviceStats, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getDeviceStats()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getDeviceStats.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getDeviceStats.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getDeviceStats.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getDeviceStats");
        KnJsonDeviceStatsResponse devStatsResponse = statsProfileMgmtService.getDeviceStatsForCorp(txnInfo,
                authInfo, headersMap, getDeviceStats.getCorpId());
        knLogger.info(methodName, "Response : devStatsResponse - ", devStatsResponse);
        devStatsResponse.setTransactionInfo(transactionInfo(txnInfo));
        devStatsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<>(devStatsResponse, HttpStatus.valueOf((!devStatsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.13 Corporate Statistics
     * 110. getGroupStats : "http://localhost:8080/RestPoCCorp/getGroupStats" : POST : "Interface to get stats associated with Corporate."
     */
    @RequestMapping(value = "/getGroupStats", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to get stats associated with Corporate.",
            summary = "Interface to get stats associated with Corporate",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsongetGroupStatsResponse> getGroupStats(
            @Parameter(description = "getGroupStats: it contains the request params which is needed to " +
                    "process the getGroupStats request")
            @RequestBody KngetGroupStatsRequest kngetGroupStatsRequest, @RequestHeader HttpHeaders headers) throws IOException, KnDAOException {
        final String methodName = "getGroupStats()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", kngetGroupStatsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(kngetGroupStatsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(kngetGroupStatsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getGroupStats");
        KnJsongetGroupStatsResponse statusInfo = (KnJsongetGroupStatsResponse) statsProfileMgmtService.getGroupStats(txnInfo, authInfo, headersMap, kngetGroupStatsRequest.getCorpId(),
                inContextIdInfo(kngetGroupStatsRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsongetGroupStatsResponse>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));

    }

    /**
     * 2.8 Subscriber Management
     * 111. sendMail API : "http://localhost:8080/RestPoCCorp/sendMail" : POST : "Interface to trigger mails by Corp Admin after modifying the mails"
     */
    @RequestMapping(value = "/sendMail", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to trigger mails by Corp Admin",
            summary = "Interface to trigger mails by Corp Admin after modifying the mails ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> sendMail(
            @Parameter(description = "sendMail: it contains the request params which is needed to process the sendMail request")
            @RequestBody KnJsonSendMailRequest sendMailRequest, @RequestHeader HttpHeaders headers) throws IOException, KnCorpValidationException, KnDAOException, KnNormException {
        final String methodName = "sendMail()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", sendMailRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(sendMailRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(sendMailRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/sendMail");
        KnStatusInfo sendMail = subsMgmtService.sendMail(txnInfo, authInfo, headersMap, sendMailRequest.getCorpId(),
                sendMailRequest.getSubscriberMdn(), jsonToXmlMailInfo(sendMailRequest.getMailInfo()), inContextIdInfo(sendMailRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : sendMail - ", sendMail);
        sendMail.setTransactionInfo(transactionInfo(txnInfo));
        sendMail.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(sendMail, HttpStatus.valueOf((!sendMail
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.14 Get Corporate Feature Set
     * 112. getCorporateFS : "https://kodiaknetworks.com/RestPoCCorp/getCorporateFS" : POST : "Interface which fetches corporate Feature Set of a specific Corporate."
     */
    @RequestMapping(value = "/getCorporateFS", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which fetches corporate Feature Set of a specific Corporate.",
            summary = "API which fetches corporate Feature Set of a specific Corporate.",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonCorporateFSResponse> getCorporateFS(
            @Parameter(description = "getCorporateFS: it contains the request params which is needed to process the getCorporateFS request")
            @RequestBody KnJsonGetCorporateFSRequest knJsonGetCorporateFSRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getCorporateFS()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", knJsonGetCorporateFSRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(knJsonGetCorporateFSRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(knJsonGetCorporateFSRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getCorporateFS");
        KnJsonCorporateFSResponse statusInfo = (KnJsonCorporateFSResponse) statsProfileMgmtService.getCorporateFS(txnInfo, authInfo, headersMap, knJsonGetCorporateFSRequest.getCorpId(),
                inContextIdInfo(knJsonGetCorporateFSRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonCorporateFSResponse>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * 2.14 Corporate Profile Management
     * 113. updateCorporateFS API : "http://localhost:8080/RestPoCCorp/updateCorporateFS" : POST : "Interface to update corporate FS"
     */
    @RequestMapping(value = "/updateCorporateFS", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to update corporate FS",
            summary = "Interface to update corporate FS", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> updateCorporateFS(
            @Parameter(description = "updateCorporateFSRequestBody: it contains the request params which is needed to process the updateCorporateFS request")
            @RequestBody KnJsonUpdateCorporateFSReq updateCorporateFSReq, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "updateCorpAdminFS()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", updateCorporateFSReq.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(updateCorporateFSReq.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateCorporateFSReq.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/updateCorporateFS");
        KnStatusInfo statusInfo = statsProfileMgmtService.updateCorporateFS(txnInfo, authInfo, headersMap, updateCorporateFSReq.getCorpId(),
                inContextIdInfo(updateCorporateFSReq.getInContextIdInfo()), updateCorporateFSReq.getCorporateFS(),
                KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf(httpStatusCode));
    }

    /**
     * 2.4 Group Management:
     * 114. modifyBulkGroupProperties : "http://localhost:8080/RestPoCCorp/modifyBulkGroupProperties" : POST : "Interface which modifies a Corporate group for the Corporate Admin"
     */
    @RequestMapping(value = "/modifyBulkGroupProperties", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which modifies group properties of list of groups. It takes the list of group-IDs and corresponding group properties",
            summary = "Interface which modifies a Corporate group for the Corporate Admin. It takes the unique group Id, " +
                    "and other group related parameters to modify the group", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifyBulkGroupProperties(
            @Parameter(description = "modifyBulkGroupPropertiesRequestBody: it contains the request params which is needed to process the modifyGroupDetails request")
            @RequestBody KnJsonModifyGroupPropertyDetailsRequest modifyGroupDetailsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "modifyBulkGroupProperties()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", modifyGroupDetailsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(modifyGroupDetailsRequest.getTransactionInfo());
        knLogger.info(methodName, "ENTRY : ", "txnInfo:-", txnInfo);
        KnAuthInfo authInfo = authInfo(modifyGroupDetailsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifyBulkGroupProperties");
        KnStatusInfo statusInfo = groupService.modifyBulkGroupProperties(txnInfo, authInfo, headersMap, modifyGroupDetailsRequest.getCorpId(), inContextIdInfo(modifyGroupDetailsRequest.getInContextIdInfo()), KnConstants.INTERFACE_TYPE.CORP_REST, modifyGroupDetailsRequest);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf((!statusInfo
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    @RequestMapping(value = "/cloneContactsGroupsAndFeatures", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to clone Contacts Groups And Features to subscriber", summary = "API to add clone Contacts Groups And Features to subscriber or API to copy/paste Contacts Groups And Features to subscriber.\n" +
            "E.g: Subscriber A is having 50 groups/contacts/features then same 50 groups/contacts/features can be pushed to Subscriber B in one shot",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> cloneContactsGroupsAndFeatures(
            @Parameter(description = "cloneContactsGroupsAndFeaturesRequestBody: it contains the request params which is needed to process the cloneContactsGroupsAndFeaturesRequest request")
            @RequestBody KnCloneContactsGroupsAndFeaturesRequest cloneContactsGroupsAndFeaturesRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "cloneContactsGroupsAndFeatures()";
        knLogger.info(methodName, "ENTRY : ", "cloneContactsGroupsAndFeaturesRequest:-", cloneContactsGroupsAndFeaturesRequest);
        KnTransactionInfo txnInfo = transactionInfo(cloneContactsGroupsAndFeaturesRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(cloneContactsGroupsAndFeaturesRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/cloneContactsGroupsAndFeatures");
        KnStatusInfo statusInfo = subsMgmtService.cloneContactsGroupsAndFeatures(txnInfo, authInfo, headersMap, cloneContactsGroupsAndFeaturesRequest.getCorpId(),
                inContextIdInfo(cloneContactsGroupsAndFeaturesRequest.getInContextIdInfo()), cloneContactsGroupsAndFeaturesRequest.getToMdn(),
                cloneContactsGroupsAndFeaturesRequest.getFromMdn(), cloneContactsGroupsAndFeaturesRequest.getCloningBitset(),
                KnConstants.INTERFACE_TYPE.CORP_REST);

        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf(httpStatusCode));
    }

    @RequestMapping(value = "/setCATAccessPermission", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to update cat permission set",
            summary = "Interface to update cat permission set", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> setCATAccessPermission(
            @Parameter(description = "Interface to update cat permission set")
            @RequestBody KnJsonUpdateCATPermissionSetReq updateCATPermissionSetReq, @RequestHeader HttpHeaders headers)  {
        final String methodName = "setCATAccessPermission()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", updateCATPermissionSetReq.getExtCorpId());
        KnTransactionInfo txnInfo = transactionInfo(updateCATPermissionSetReq.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(updateCATPermissionSetReq.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/setCATAccessPermission");
        KnStatusInfo statusInfo = statsProfileMgmtService.setCATAccessPermission(txnInfo, authInfo, headersMap, updateCATPermissionSetReq.getExtCorpId(),
                inContextIdInfo(updateCATPermissionSetReq.getInContextIdInfo()), updateCATPermissionSetReq.getCatAccessPermSet(), updateCATPermissionSetReq.getCatAccessPermUpdateTS() ,
                KnConstants.INTERFACE_TYPE.CORP_REST);

        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf(httpStatusCode));
    }

    private static int getHttpStatusCode(KnStatusInfo statusInfo) {
        int httpStatusCode;
        switch (statusInfo.getCode()) {
            case KnCorpServiceConstants.SUCCESS:
                httpStatusCode = KnCorpServiceConstants.OK;
                break;
            case KnCorpServiceConstants.INPUT_VAL_FAIL:
                httpStatusCode = KnCorpServiceConstants.BAD_REQUEST;
                break;
            default:
                httpStatusCode = KnCorpServiceConstants.CONFLICT;
        }
        return httpStatusCode;
    }

    /**
     * PttSettingDoc Management:
     * 8. assignPttSettingDocToMdns : "http://localhost:8080/RestPoCCorp/assignPttSettingDocToMdns" : POST : "Interface to assign or unassign the pttSettingsDoc to Mdns.
     * It allows assign or unassign the pttSettingsDoc to Mdns"
     */
    @RequestMapping(value = "/assignPttSettingDocToMdns", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to assign or unassign the pttSettingsDoc to Mdns.",
            summary = "Interface to assign or unassign the pttSettingsDoc to Mdns." +
                    "It allows assign or unassign the pttSettingsDoc to Mdns", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> assignPttSettingDocToMdns(
            @Parameter(description = "assignPttSettingDocToMdnsRequestBody: it contains the request params which is needed to process the assignPttSettingDocToMdns request")
            @RequestBody KnJsonAssignPttSettingDocToMdnsRequest assignPttSettingDocToMdnsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "assignPttSettingDocToMdns()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", assignPttSettingDocToMdnsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(assignPttSettingDocToMdnsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(assignPttSettingDocToMdnsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/assignPttSettingDocToMdns");
        KnStatusInfo statusInfo = pttSettingMgmtService.assignPttSettingDocToMdns(txnInfo, authInfo, headersMap, assignPttSettingDocToMdnsRequest.getCorpId(),
                assignPttSettingDocToMdnsRequest.getHierarchyId(), assignPttSettingDocToMdnsRequest.getAssignMdnList(), assignPttSettingDocToMdnsRequest.getPttSettingDocId(), inContextIdInfo(assignPttSettingDocToMdnsRequest.getInContextIdInfo()));

        knLogger.info(methodName, "Response : assignPttSettingDocToMdns - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo,HttpStatus.valueOf(httpStatusCode));
    }


    /**
     * PttSettingDoc Management:
     * 97. getAllPttSettingDocIDList : "http://localhost:8080/RestPoCCorp/getAllPttSettingDocIDList" : POST : "Interface to retrieve the PttSettingDocIDList of  corporate"
     *
     * @return
     */
    @RequestMapping(value = "/getAllPttSettingDocIDList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve the PttSettingDocIDList of  corporate",
            summary = "Interface to retrieve the PttSettingDocIDList of  corporate. only CorpId or hierarchyId will be passed  " +
                    "MasterList versionId is not required to be passed for this API", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonPttSettingDocIDResponse> getAllPttSettingDocIDList(
            @Parameter(description = "getAllPttSettingDocIDListRequestBody: it contains the request params which is needed to process the pttSettingDocIDListRequest request")
            @RequestBody KnJsonPttSettingDocIDListRequest pttSettingDocIDListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getAllPttSettingDocIDList()";
        knLogger.info(methodName, "ENTRY : ", "CorpId:-", pttSettingDocIDListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(pttSettingDocIDListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(pttSettingDocIDListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getAllPttSettingDocIDList");
        KnJsonPttSettingDocIDResponse pttSettingDocIDResponse = (KnJsonPttSettingDocIDResponse) pttSettingMgmtService.getAllPttSettingDocIDList(txnInfo, authInfo, headersMap, pttSettingDocIDListRequest.getCorpId(), pttSettingDocIDListRequest.getHierarchyId(), inContextIdInfo(pttSettingDocIDListRequest.getInContextIdInfo()) );
        knLogger.info(methodName, "Response : authResponse - ", pttSettingDocIDResponse);
        pttSettingDocIDResponse.setTransactionInfo(transactionInfo(txnInfo));
        pttSettingDocIDResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonPttSettingDocIDResponse>(pttSettingDocIDResponse,
                HttpStatus.valueOf((!pttSettingDocIDResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }

    /**
     * PttSettingDoc Management:
     * 10. assignPttSettingToHierarchy : "http://localhost:8080/RestPoCCorp/assignPttSettingToHierarchy" : POST : "Interface to assign or unassign the pttSettingsDoc to Hierarchy.
     * It allows assign or unassign the pttSettingsDoc to Hierarchy"
     */
    @RequestMapping(value = "/assignPttSettingToHierarchy", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to assign or unassign the pttSettingsDoc to Hierarchy.",
            summary = "Interface to assign or unassign the pttSettingsDoc to Hierarchy." +
                    "It allows assign or unassign the pttSettingsDoc to Hierarchy", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> assignPttSettingToHierarchy(
            @Parameter(description = "assignPttSettingToHierarchyRequestBody: it contains the request params which is needed to process the assignPttSettingToHierarchy request")
            @RequestBody KnJsonAssignPttSettingDocHierarchyRequest assignPttSettingDocToHierarchyRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "assignPttSettingToHierarchy()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", assignPttSettingDocToHierarchyRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(assignPttSettingDocToHierarchyRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(assignPttSettingDocToHierarchyRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/assignPttSettingToHierarchy");
        KnStatusInfo statusInfo= pttSettingMgmtService.assignPttSettingToHierarchy(txnInfo,authInfo,headersMap,assignPttSettingDocToHierarchyRequest.getCorpId(),
                assignPttSettingDocToHierarchyRequest.getAssignPttSettingDocList(), inContextIdInfo(assignPttSettingDocToHierarchyRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : assignPttSettingDocToMdns - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo,HttpStatus.valueOf(httpStatusCode));
    }


    /**
     * PttSettingDoc Management:
     * 11. unAssignPttSettingToHierarchy : "http://localhost:8080/RestPoCCorp/unAssignPttSettingToHierarchy" : POST : "Interface to assign or unassign the pttSettingsDoc to Hierarchy.
     * It allows  to unassign the pttSettingsDoc to Hierarchy"
     */
    @RequestMapping(value = "/unAssignPttSettingToHierarchy", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to  unassign the pttSettingsDoc to Hierarchy.",
            summary = "Interface to  unassign the pttSettingsDoc to Hierarchy." +
                    "It allows  unassign the pttSettingsDoc to Hierarchy", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> unAssignPttSettingToHierarchy(
            @Parameter(description = "unAssignPttSettingToHierarchyRequestBody: it contains the request params which is needed to process the unAssignPttSettingToHierarchy request")
            @RequestBody KnJsonUnAssignPttSettingDocHierarchyRequest unAssignPttSettingDocToHierarchyRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "unAssignPttSettingToHierarchy()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", unAssignPttSettingDocToHierarchyRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(unAssignPttSettingDocToHierarchyRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(unAssignPttSettingDocToHierarchyRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/unAssignPttSettingToHierarchy");
        KnStatusInfo statusInfo= pttSettingMgmtService.unAssignPttSettingToHierarchy(txnInfo,authInfo,headersMap,unAssignPttSettingDocToHierarchyRequest.getCorpId(),
                unAssignPttSettingDocToHierarchyRequest.getUnAssignPttSettingDocList(), inContextIdInfo(unAssignPttSettingDocToHierarchyRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : unAssignPttSettingToHierarchy - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo,HttpStatus.valueOf(httpStatusCode));
    }


    /**
     * PttSettingDoc Service Management:
     * getPttSettingDocMdnList : "http://localhost:8080/RestPoCCorp/getPttSettingDocMdnList" : POST : "Interface to retrieve all the mdns of PttSettingDoc"
     *
     * @return
     */
    @RequestMapping(value = "/getPttSettingDocMdnList", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve all the mdns of PttSettingDoc",
            summary = "Interface to retrieve all the mdns of PttSettingDoc, CorpId and pttSettingDocId will be passed "
            , responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGetPttSettingDocMdnListResponse> getPttSettingDocMdnList(
            @Parameter(description = "getSharedCorpTrustMatrixRequestBody: it contains the request params which is needed to process the getPttSettingDocMdnList request")
            @RequestBody KnJsonGetPttSettingDocMdnListRequest pttSettingDocMdnListRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getPttSettingDocMdnList()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", pttSettingDocMdnListRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(pttSettingDocMdnListRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(pttSettingDocMdnListRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getPttSettingDocMdnList");
        KnJsonGetPttSettingDocMdnListResponse pttSettingDocMdnListResponse = (KnJsonGetPttSettingDocMdnListResponse) pttSettingMgmtService.getPttSettingDocMdnList(txnInfo, pttSettingDocMdnListRequest, headersMap, authInfo, inContextIdInfo(pttSettingDocMdnListRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : authResponse - ", pttSettingDocMdnListResponse);
        pttSettingDocMdnListResponse.setTransactionInfo(transactionInfo(txnInfo));
        pttSettingDocMdnListResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGetPttSettingDocMdnListResponse>(pttSettingDocMdnListResponse,
                HttpStatus.valueOf((!pttSettingDocMdnListResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }

    /**
     * PttSettingDoc Service Management:
     * getPttSettingDoc : "http://localhost:8080/RestPoCCorp/getPttSettingDoc" : POST : "Interface to retrieve PttSettingDoc"
     *
     * @return
     */
    @RequestMapping(value = "/getPttSettingDoc", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to retrieve all the mdns of PttSettingDoc",
            summary = "Interface to retrieve all the mdns of PttSettingDoc, CorpId and pttSettingDocId will be passed "
            , responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGetPttSettingDocResponse> getPttSettingDoc(
            @Parameter(description = "getPttSettingDoc: it contains the request params which is needed to process the getPttSettingDoc request")
            @RequestBody KnJsonGetPttSettingDocRequest pttSettingDocRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "getPttSettingDoc()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", pttSettingDocRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(pttSettingDocRequest.getTransactionInfo());

        KnAuthInfo authInfo = authInfo(pttSettingDocRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getPttSettingDoc");
        KnJsonGetPttSettingDocResponse pttSettingDocResponse = (KnJsonGetPttSettingDocResponse) pttSettingMgmtService.getPttSettingDoc(txnInfo, pttSettingDocRequest, headersMap, authInfo, inContextIdInfo(pttSettingDocRequest.getInContextIdInfo()));
        knLogger.info(methodName, "Response : authResponse - ", pttSettingDocResponse);
        pttSettingDocResponse.setTransactionInfo(transactionInfo(txnInfo));
        pttSettingDocResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGetPttSettingDocResponse>(pttSettingDocResponse,
                HttpStatus.valueOf((!pttSettingDocResponse.getCode().equals(KnCorpServiceConstants.SUCCESS))
                        ? KnCorpServiceConstants.CONFLICT
                        : KnCorpServiceConstants.OK));
    }



    /**
     * PttSettingDoc Management:
     * 8. setDefaultPttSettingDoc : "http://localhost:8080/RestPoCCorp/setDefaultPttSettingDoc" : POST : "Interface to set the default pttSettingsDoc."
     * It allows to set the default pttSettingsDoc to corp"
     */
    @RequestMapping(value = "/setDefaultPttSettingDoc", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to set the default pttSettingsDoc.",
            summary = "Interface to set the default pttSettingsDoc." +
                    "It allows to set the default pttSettingsDoc to corp ", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> setDefaultPttSettingDoc(
            @Parameter(description = "setDefaultPttSettingDocRequestBody: it contains the request params which is needed to process the setDefaultPttSettingDoc request")
            @RequestBody KnJsonSetDefaultPttSettingDocRequest setDefaultPttSettingDocRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "setDefaultPttSettingDoc()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", setDefaultPttSettingDocRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(setDefaultPttSettingDocRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(setDefaultPttSettingDocRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/setDefaultPttSettingDoc");
        KnStatusInfo statusInfo = pttSettingMgmtService.setDefaultPttSettingDoc(txnInfo, authInfo, headersMap, setDefaultPttSettingDocRequest.getCorpId(),
                setDefaultPttSettingDocRequest.getHierarchyId(), setDefaultPttSettingDocRequest.getPttSettingDocId(), inContextIdInfo(setDefaultPttSettingDocRequest.getInContextIdInfo()));

        knLogger.info(methodName, "Response : setDefaultPttSettingDoc - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo,HttpStatus.valueOf(httpStatusCode));
    }


    /**
     * PttSettingDoc Management:
     * 8. unAssignPttSettingDocToMdns : "http://localhost:8080/RestPoCCorp/unAssignPttSettingDocToMdns" : POST : "Interface to assign or unassign the pttSettingsDoc to Mdns.
     * It allows assign or unassign the pttSettingsDoc to Mdns"
     */
    @RequestMapping(value = "/unAssignPttSettingDocToMdns", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to assign or unassign the pttSettingsDoc to Mdns.",
            summary = "Interface to assign or unassign the pttSettingsDoc to Mdns." +
                    "It allows assign or unassign the pttSettingsDoc to Mdns", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> unAssignPttSettingDocToMdns(
            @Parameter(description = "unAssignPttSettingDocToMdnsRequestBody: it contains the request params which is needed to process the unAssignPttSettingDocToMdns request")
            @RequestBody KnJsonUnAssignPttSettingDocToMdnsRequest unAssignPttSettingDocToMdnsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "unAssignPttSettingDocToMdns()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", unAssignPttSettingDocToMdnsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(unAssignPttSettingDocToMdnsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(unAssignPttSettingDocToMdnsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/unAssignPttSettingDocToMdns");
        KnStatusInfo statusInfo = pttSettingMgmtService.unAssignPttSettingDocToMdns(txnInfo, authInfo, headersMap, unAssignPttSettingDocToMdnsRequest.getCorpId(),
                unAssignPttSettingDocToMdnsRequest.getHierarchyId(), unAssignPttSettingDocToMdnsRequest.getUnAssignMdnList(), unAssignPttSettingDocToMdnsRequest.getPttSettingDocId(), inContextIdInfo(unAssignPttSettingDocToMdnsRequest.getInContextIdInfo()));

        knLogger.info(methodName, "Response : unAssignPttSettingDocToMdns - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo,HttpStatus.valueOf(httpStatusCode));
    }

    /**
     * Group Management:
     * groupRehome : "http://localhost:8080/RestPoCCorp/groupRehome" : POST : "Interface which rehomes the specified Corporate groups to a new PoC Home"
     */
    /*
    @RequestMapping(value = "/groupRehome", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface which rehomes the specified Corporate groups to a new PoC Home",
            summary = "Interface which rehomes the specified Corporate groups to a new PoC Home. " +
                    "It takes the list of group IDs and the target PoC Home ID to rehome the groups",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> groupRehome(
            @Parameter(description = "groupRehomeRequestBody: it contains the request params which is needed to process the groupRehome request")
            @RequestBody KnJsonGroupRehomeRequest groupRehomeRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "groupRehome()";
        knLogger.info(methodName, "ENTRY : ", "extcorpId:-", groupRehomeRequest.getExtcorpId());
        KnTransactionInfo txnInfo = transactionInfo(groupRehomeRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(groupRehomeRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/groupRehome");
        KnStatusInfo statusInfo = groupService.groupRehome(txnInfo, authInfo, headersMap,
                groupRehomeRequest.getExtcorpId(), stringArrayInfo(groupRehomeRequest.getGroupIds()),
                groupRehomeRequest.getPocHomeId(), KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<KnStatusInfo>(statusInfo, HttpStatus.valueOf(httpStatusCode));
    }*/


}