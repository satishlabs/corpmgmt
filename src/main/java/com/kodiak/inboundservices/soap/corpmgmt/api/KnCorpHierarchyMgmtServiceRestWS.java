/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.api;

import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnWorkflowStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.delegator.KnCorpDelegationException;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonCorpHierarchyResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGetRegionsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.services.impl.KnCorpCreateHierarchyService;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.config.TemporalLifecycleManager;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.microservices.platform.logger.KnLogger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil.authInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil.inContextIdInfo;
import static com.kodiak.inboundservices.soap.corpmgmt.util.KnReqResPopulationUtil.transactionInfo;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.web.bind.annotation.RequestMethod.DELETE;
import static org.springframework.web.bind.annotation.RequestMethod.POST;

@RestController
@RequestMapping(value = "/RestPoCCorp", produces = {APPLICATION_JSON_VALUE})
@Schema(description = "Corporate create Hirarchy REST Interface")
public class KnCorpHierarchyMgmtServiceRestWS {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpHierarchyMgmtServiceRestWS.class);
    private KnCorpCreateHierarchyService knCorpCreateHierarchyService;
    @Autowired
    private TemporalLifecycleManager temporalLifecycleManager;

    public KnCorpHierarchyMgmtServiceRestWS() {
        this.knCorpCreateHierarchyService = com.kodiak.microservices.platform.common.spring.ApplicationContextProvider.getApplicationContext().getBean(KnCorpCreateHierarchyService.class);
    }

    @RequestMapping(value = "/createHierarchy", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to create a Hirarchy",
            summary = "Interface to create a Hirarchy", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnWorkflowStatusInfo> createHirarchyTemporal(
            @Parameter(description = "Interface to create a Hirarchy")
            @RequestBody KnJsonCreateHirarchyRequest knJsonCreateHirarchyRequest, @RequestHeader HttpHeaders headers) throws KnCorpDelegationException {
        final String methodName = "createHirarchyTemporal()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", knJsonCreateHirarchyRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(knJsonCreateHirarchyRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(knJsonCreateHirarchyRequest.getAuthInfo());
        Map<String, String> headersMap = com.kodiak.common.resources.KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/createHirarchy");

        // createHirarchy() validates input, generates internalProcessingId, fires Temporal,
        // and returns immediately — the response is always KnWorkflowStatusInfo.
        KnWorkflowStatusInfo createHierarchyResp = (KnWorkflowStatusInfo) knCorpCreateHierarchyService.createHirarchyTemporal(
                authInfo, txnInfo,
                knJsonCreateHirarchyRequest.getCorpId(),
                knJsonCreateHirarchyRequest.getIdDetailsList(),
                knJsonCreateHirarchyRequest.getExtCorpId(),
                knJsonCreateHirarchyRequest.getAdmin(),
                headersMap,
                com.kodiak.common.resources.KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", createHierarchyResp);
        createHierarchyResp.setTransactionInfo(transactionInfo(txnInfo));
        createHierarchyResp.setAuthInfo(authInfo(authInfo));

        // Return 202 Accepted on success — processing continues asynchronously in Temporal.
        // Return 409 Conflict on any error (validation failure, auth failure, etc.).
        HttpStatus httpStatus = KnCorpServiceConstants.SUCCESS.equals(createHierarchyResp.getCode())
                ? HttpStatus.ACCEPTED
                : HttpStatus.valueOf(KnCorpServiceConstants.CONFLICT);
        return new ResponseEntity<>(createHierarchyResp, httpStatus);
    }

  @RequestMapping(value = "/deleteHierarchy", method = DELETE, consumes = {APPLICATION_JSON_VALUE})
  @Operation(description = "Interface to delete hierarchy",
            summary = "Interface to delete a hierarchy", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnWorkflowStatusInfo> deleteHierarchy(
            @Parameter(description = "Interface to delete a hierarchy (async via Temporal workflow)")
            @RequestBody KnJsonCreateHirarchyRequest request, @RequestHeader HttpHeaders headers) {
        final String methodName = "deleteHierarchy()";
        knLogger.info(methodName, "ENTRY : corpId:-", request.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(request.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(request.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/deleteHierarchy");
      KnWorkflowStatusInfo statusInfo = knCorpCreateHierarchyService.deleteHierarchy(authInfo, txnInfo, request.getCorpId(), request.getRemovedHierarchy(),
              request.getAdmin(), headersMap, KnConstants.INTERFACE_TYPE.CORP_REST, temporalLifecycleManager.getWorkflowClient(), request.getInContextIdInfo());
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = (!statusInfo.getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK;
        return new ResponseEntity<>(statusInfo, HttpStatus.valueOf(httpStatusCode));
    }

    /**
     * Synchronous delete hierarchy endpoint — sends RMQ to XDM directly (no Temporal workflow).
     * CAT UI can call this endpoint when async/Temporal is not needed.
     */
   /* @RequestMapping(value = "/deleteHierarchy", method = DELETE, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to delete hierarchy synchronously (no Temporal)",
            summary = "Interface to delete a hierarchy synchronously via RMQ", responses = {
            @ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> deleteHierarchySync(
            @Parameter(description = "Interface to delete a hierarchy synchronously")
            @RequestBody KnJsonCreateHirarchyRequest request, @RequestHeader HttpHeaders headers) {
        final String methodName = "deleteHierarchySync()";
        knLogger.info(methodName, "ENTRY : corpId:-", request.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(request.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(request.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/deleteHierarchySync");
        KnStatusInfo statusInfo = knCorpCreateHierarchyService.deleteHierarchySync(authInfo, txnInfo, request.getCorpId(),
                request.getRemovedHierarchy(), headersMap, KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<>(statusInfo, HttpStatus.valueOf(httpStatusCode));
    }*/

    /**
     * <h6>Endpoint to modify the hierarchy details of a corporate entity.</h6>
     * <p>
     * This method handles HTTP POST requests to the "/modifyHierarchy" endpoint.
     * It processes the request to modify the hierarchy details based on the provided
     * corporate ID and other details in the request body.
     * </p>
     * @param modifyRequest The request body containing the details required to modify the hierarchy.
     *                      It includes the corporate ID and other necessary information.
     * @param headers       The HTTP headers associated with the request.
     * @return A ResponseEntity containing the status information of the operation.
     */
    @RequestMapping(value = "/modifyHierarchy", method = POST,consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to modify Hierarchy",
            summary = "Interface to modify Hierarchy", responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
            @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnStatusInfo> modifyHierarchyDetails(
            @Parameter(description = "Interface to Modify a hierarchy of Corporate ID")
            @RequestBody KnJsonModifyHierarchyRequest modifyRequest, @RequestHeader HttpHeaders headers) {
        final String methodName = "modifyHierarchyDetails()";
        knLogger.info(methodName, "ENTRY : corpId:-", modifyRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(modifyRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(modifyRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/modifyHierarchy");
        KnStatusInfo statusInfo = knCorpCreateHierarchyService.modifyHierarchy(authInfo, txnInfo, modifyRequest.getCorpId(),
                modifyRequest, headersMap, KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : statusInfo - ", statusInfo);
        statusInfo.setTransactionInfo(transactionInfo(txnInfo));
        statusInfo.setAuthInfo(authInfo(authInfo));
        int httpStatusCode = getHttpStatusCode(statusInfo);
        return new ResponseEntity<>(statusInfo, HttpStatus.valueOf(httpStatusCode));
    }

    /**
     * Allocate Subscribers to Corporate Account and Hierarchy:
     * 1. allocateSubscribers : "http://localhost:8080/RestPoCCorp/allocateSubs" : POST : "Interface to allocate subscribers to corporate account and hierarchy"
     */
    @RequestMapping(value = "/allocateSubs", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to allocate subscribers to corporate account and hierarchy",
            summary = "Interface to allocate subscribers to corporate account and hierarchy. ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnWorkflowStatusInfo> allocateSubs(
            @Parameter(description = "allocateSubs: it contains the request params which is needed to process the allocateSubs request")
            @RequestBody KnJsonAllocateSubsRequest allocateSubsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "allocateSubs()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", allocateSubsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(allocateSubsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(allocateSubsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/allocateSubs");
        KnWorkflowStatusInfo allocateSubs = knCorpCreateHierarchyService.allocateSubs(txnInfo, authInfo, headersMap, allocateSubsRequest.getCorpId(),
                inContextIdInfo(allocateSubsRequest.getInContextIdInfo()), allocateSubsRequest.getAllocationList(), allocateSubsRequest.getAdmin(), KnConstants.INTERFACE_TYPE.CORP_REST, temporalLifecycleManager.getWorkflowClient());
        knLogger.info(methodName, "Response : allocateSubs - ", allocateSubs);
        allocateSubs.setTransactionInfo(transactionInfo(txnInfo));
        allocateSubs.setAuthInfo(authInfo(authInfo));

        // Return HTTP 429 with Retry-After header for queue-full rejection
        if (String.valueOf(KnCorpServiceConstants.TOO_MANY_REQUESTS).equals(allocateSubs.getCode())) {
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.set("Retry-After", "30");
            return new ResponseEntity<>(allocateSubs, responseHeaders, HttpStatus.TOO_MANY_REQUESTS);
        }

        return new ResponseEntity<KnWorkflowStatusInfo>(allocateSubs, HttpStatus.valueOf((!allocateSubs
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    @RequestMapping(value = "/unAllocateSubs", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to un-allocate subscribers to corporate account and hierarchy",
            summary = "Interface to un-allocate subscribers to corporate account and hierarchy. ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnWorkflowStatusInfo> unAllocateSubs(
            @Parameter(description = "un-allocateSubs: it contains the request params which is needed to process the un-allocateSubs request")
            @RequestBody KnUnAllocateSubsRequest unAllocateSubsRequest, @RequestHeader HttpHeaders headers) throws IOException {
        final String methodName = "unAllocateSubs()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", unAllocateSubsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(unAllocateSubsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(unAllocateSubsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/unAllocateSubs");
        KnWorkflowStatusInfo unAllocateSubs = knCorpCreateHierarchyService.unAllocateSubs(txnInfo, authInfo, headersMap, unAllocateSubsRequest.getCorpId(),
                inContextIdInfo(unAllocateSubsRequest.getInContextIdInfo()), unAllocateSubsRequest.getUnAllocatedList(), unAllocateSubsRequest.getAdmin(), KnConstants.INTERFACE_TYPE.CORP_REST, temporalLifecycleManager.getWorkflowClient());
        knLogger.info(methodName, "Response : un-allocateSubs - ", unAllocateSubs);
        unAllocateSubs.setTransactionInfo(transactionInfo(txnInfo));
        unAllocateSubs.setAuthInfo(authInfo(authInfo));

        // Return HTTP 429 with Retry-After header for queue-full rejection
        if (String.valueOf(KnCorpServiceConstants.TOO_MANY_REQUESTS).equals(unAllocateSubs.getCode())) {
            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.set("Retry-After", "30");
            return new ResponseEntity<>(unAllocateSubs, responseHeaders, HttpStatus.TOO_MANY_REQUESTS);
        }

        return new ResponseEntity<KnWorkflowStatusInfo>(unAllocateSubs, HttpStatus.valueOf((!unAllocateSubs
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
    }

    /**
     * Get Regions:
     * 2. getRegions : "http://localhost:8080/RestPoCCorp/getRegions" : POST : "Interface to get configured regions for the agency/hierarchy"
     */
    @RequestMapping(value = "/getRegions", method = POST, consumes = {APPLICATION_JSON_VALUE})
    @Operation(description = "Interface to get regions",
            summary = "Interface to get regions. ",
            responses = {@ApiResponse(responseCode = KnCorpServiceConstants.S_OK, description = KnCorpServiceConstants.HTTP_SUCCESS_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_BAD_REQUEST, description = KnCorpServiceConstants.BAD_REQUEST_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_NOT_FOUND, description = KnCorpServiceConstants.NOT_FOUND_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_REQUEST_TIMEOUT, description = KnCorpServiceConstants.REQUEST_TIMEOUT_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_CONFLICT, description = KnCorpServiceConstants.CONFLICT_ERROR_MESSAGE),
                    @ApiResponse(responseCode = KnCorpServiceConstants.S_SERVER_ERROR, description = KnCorpServiceConstants.SERVER_ERROR_MESSAGE)})
    public ResponseEntity<KnJsonGetRegionsResponse> getRegions(
            @Parameter(description = "getRegions: it contains the request params which is needed to process the getRegions request")
            @RequestBody KnJsonGetRegionsRequest getRegionsRequest,
            @RequestHeader HttpHeaders headers
    ) throws IOException{
        final String methodName = "getRegions()";
        knLogger.info(methodName, "ENTRY : ", "corpId:-", getRegionsRequest.getCorpId());
        KnTransactionInfo txnInfo = transactionInfo(getRegionsRequest.getTransactionInfo());
        KnAuthInfo authInfo = authInfo(getRegionsRequest.getAuthInfo());
        Map<String, String> headersMap = KnGeneralUtil.getHeaders(headers, "/RestPoCCorp/getRegions");
        KnJsonGetRegionsResponse getRegionsResponse = (KnJsonGetRegionsResponse) knCorpCreateHierarchyService.getRegions(txnInfo,authInfo,headersMap,
                getRegionsRequest.getCorpId(),getRegionsRequest.getHierarchyId(), inContextIdInfo(getRegionsRequest.getInContextIdInfo()),KnConstants.INTERFACE_TYPE.CORP_REST);
        knLogger.info(methodName, "Response : getRegions - ", getRegionsResponse);
        getRegionsResponse.setTransactionInfo(transactionInfo(txnInfo));
        getRegionsResponse.setAuthInfo(authInfo(authInfo));
        return new ResponseEntity<KnJsonGetRegionsResponse>(getRegionsResponse, HttpStatus.valueOf((!getRegionsResponse
                .getCode().equals(KnCorpServiceConstants.SUCCESS)) ? KnCorpServiceConstants.CONFLICT : KnCorpServiceConstants.OK));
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
}

