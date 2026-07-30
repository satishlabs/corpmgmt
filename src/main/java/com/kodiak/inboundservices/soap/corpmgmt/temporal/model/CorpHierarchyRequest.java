/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.model;

import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnAllocationDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnUnAllocatedDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsListRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyIDDetailsRequest;

import java.io.Serializable;
import java.util.List;

/**
 * Unified POJO class for corporate hierarchy management requests.
 * This class is used to pass requests to Temporal workflows.
 *
 * Supports the following operation types:
 * - ALLOCATE_SUBS: Allocate subscribers to hierarchy
 * - UNALLOCATE_SUBS: Unallocate subscribers from hierarchy
 * - CREATE_HIERARCHY: Create hierarchy structure
 * - MODIFY_HIERARCHY: Modify existing hierarchy structure
 * - DELETE_HIERARCHY: Delete hierarchy
 */
public class CorpHierarchyRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    // Common fields for all request types
    private RequestType requestType;
    private KnTransactionInfo txnInfo;
    private KnAuthInfo authInfo;
    private String corpId;
    private KnInContextIdInfo inContextIdInfo;
    private KnConstants.INTERFACE_TYPE intfType;

    // Fields for ALLOCATE_SUBS
    private List<KnAllocationDTO> allocateSubs;

    // Fields for UNALLOCATE_SUBS
    private List<KnUnAllocatedDTO> unAllocateSubs;

    // Fields for CREATE_HIERARCHY
    private KnJsonIdDetailsListRequest idDetailsList;

    // Fields for MODIFY_HIERARCHY
    private List<KnJsonModifyIDDetailsRequest> modifiedIdDetails;

    // Fields for DELETE_HIERARCHY
    private List<String> removedHierarchy;

    // Fields for MODIFY_HIERARCHY
    private KnJsonModifyHierarchyRequest modifyHierarchyRequest;

    /**
     * Unique ID generated at the service layer before the Temporal signal is fired.
     * Passed through the workflow into XDM and AuthZ activities so both systems
     * can correlate their processing back to this specific request.
     */
    private String internalProcessingId;

    /**
     * User ID of the authenticated user who initiated the request.
     * Sourced from the auth-validation response in the service layer and
     * forwarded to the AuthZ activity so it can record the requesting admin.
     */
    private String userId;

    /**
     * External Corporate ID provided by the client (e.g. CAT UI).
     * Stored in DG.CAT_ASYNC_TXN_INFO.USERID so the notification service can
     * route async operation notifications back to the correct user/client.
     */
    private String extCorpId;

    /**
     * Enum defining the type of hierarchy management request.
     */
    public enum RequestType {
        ALLOCATE_SUBS,
        UNALLOCATE_SUBS,
        CREATE_HIERARCHY,
        MODIFY_HIERARCHY,
        DELETE_HIERARCHY
    }

    // Constructors

    /**
     * Default constructor
     */
    public CorpHierarchyRequest() {
    }

    /**
     * Constructor for ALLOCATE_SUBS requests
     */
    public static CorpHierarchyRequest forAllocateSubs(
            KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
            KnInContextIdInfo inContextIdInfo, List<KnAllocationDTO> allocateSubs,
            KnConstants.INTERFACE_TYPE intfType, String userId) {
        CorpHierarchyRequest request = new CorpHierarchyRequest();
        request.requestType = RequestType.ALLOCATE_SUBS;
        request.txnInfo = txnInfo;
        request.authInfo = authInfo;
        request.corpId = corpId;
        request.inContextIdInfo = inContextIdInfo;
        request.allocateSubs = allocateSubs;
        request.intfType = intfType;
        request.userId = userId;
        return request;
    }

    /**
     * Constructor for UNALLOCATE_SUBS requests
     */
    public static CorpHierarchyRequest forUnAllocateSubs(
            KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
            KnInContextIdInfo inContextIdInfo, List<KnUnAllocatedDTO> unAllocateSubs,
            KnConstants.INTERFACE_TYPE intfType, String userId) {
        CorpHierarchyRequest request = new CorpHierarchyRequest();
        request.requestType = RequestType.UNALLOCATE_SUBS;
        request.txnInfo = txnInfo;
        request.authInfo = authInfo;
        request.corpId = corpId;
        request.inContextIdInfo = inContextIdInfo;
        request.unAllocateSubs = unAllocateSubs;
        request.intfType = intfType;
        request.userId = userId;
        return request;
    }

    /**
     * Factory method for CREATE_HIERARCHY requests.
     */
    public static CorpHierarchyRequest forCreateHierarchy(
            KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
            KnJsonIdDetailsListRequest idDetailsList,
            KnConstants.INTERFACE_TYPE intfType,
            String internalProcessingId) {
        CorpHierarchyRequest request = new CorpHierarchyRequest();
        request.requestType = RequestType.CREATE_HIERARCHY;
        request.txnInfo = txnInfo;
        request.authInfo = authInfo;
        request.corpId = corpId;
        request.idDetailsList = idDetailsList;
        request.intfType = intfType;
        request.internalProcessingId = internalProcessingId;
        return request;
    }

    /**
     * Factory for DELETE_HIERARCHY requests
     */
    public static CorpHierarchyRequest forDeleteHierarchy(
            KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
            List<String> removedHierarchy, KnConstants.INTERFACE_TYPE intfType) {
        CorpHierarchyRequest request = new CorpHierarchyRequest();
        request.requestType = RequestType.DELETE_HIERARCHY;
        request.txnInfo = txnInfo;
        request.authInfo = authInfo;
        request.corpId = corpId;
        request.removedHierarchy = removedHierarchy != null ? removedHierarchy : new java.util.ArrayList<>();
        request.intfType = intfType;
        return request;
    }
    /**
     * Factory method for MODIFY_HIERARCHY requests.
     */
    public static CorpHierarchyRequest forModifyHierarchy(
            KnTransactionInfo txnInfo, KnAuthInfo authInfo, String corpId,
            KnJsonModifyHierarchyRequest modifyHierarchyRequest,
            KnConstants.INTERFACE_TYPE intfType,
            String internalProcessingId) {
        CorpHierarchyRequest request = new CorpHierarchyRequest();
        request.requestType = RequestType.MODIFY_HIERARCHY;
        request.txnInfo = txnInfo;
        request.authInfo = authInfo;
        request.corpId = corpId;
        request.modifyHierarchyRequest = modifyHierarchyRequest;
        request.modifiedIdDetails = modifyHierarchyRequest != null ? modifyHierarchyRequest.getModifiedIdDetails() : null;
        request.intfType = intfType;
        request.internalProcessingId = internalProcessingId;
        return request;
    }

    // Getters and Setters

    public RequestType getRequestType() {
        return requestType;
    }

    public void setRequestType(RequestType requestType) {
        this.requestType = requestType;
    }

    public KnTransactionInfo getTxnInfo() {
        return txnInfo;
    }

    public void setTxnInfo(KnTransactionInfo txnInfo) {
        this.txnInfo = txnInfo;
    }

    public KnAuthInfo getAuthInfo() {
        return authInfo;
    }

    public void setAuthInfo(KnAuthInfo authInfo) {
        this.authInfo = authInfo;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnInContextIdInfo getInContextIdInfo() {
        return inContextIdInfo;
    }

    public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
        this.inContextIdInfo = inContextIdInfo;
    }

    public KnConstants.INTERFACE_TYPE getIntfType() {
        return intfType;
    }

    public void setIntfType(KnConstants.INTERFACE_TYPE intfType) {
        this.intfType = intfType;
    }

    public List<KnAllocationDTO> getAllocateSubs() {
        return allocateSubs;
    }

    public void setAllocateSubs(List<KnAllocationDTO> allocateSubs) {
        this.allocateSubs = allocateSubs;
    }

    public List<KnUnAllocatedDTO> getUnAllocateSubs() {
        return unAllocateSubs;
    }

    public void setUnAllocateSubs(List<KnUnAllocatedDTO> unAllocateSubs) {
        this.unAllocateSubs = unAllocateSubs;
    }

    public KnJsonIdDetailsListRequest getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnJsonIdDetailsListRequest idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public String getInternalProcessingId() {
        return internalProcessingId;
    }

    public void setInternalProcessingId(String internalProcessingId) {
        this.internalProcessingId = internalProcessingId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public List<String> getRemovedHierarchy() {
        return removedHierarchy;
    }

    public void setRemovedHierarchy(List<String> removedHierarchy) {
        this.removedHierarchy = removedHierarchy;
    }

    /**
     * Helper method to get transaction ID
     */
    public String getTxnId() {
        return txnInfo != null ? txnInfo.getTxnId() : null;
    }

    public List<KnJsonModifyIDDetailsRequest> getModifiedIdDetails() {
        return modifiedIdDetails;
    }

    public void setModifiedIdDetails(List<KnJsonModifyIDDetailsRequest> modifiedIdDetails) {
        this.modifiedIdDetails = modifiedIdDetails;
    }

    public KnJsonModifyHierarchyRequest getModifyHierarchyRequest() {
        return modifyHierarchyRequest;
    }

    public void setModifyHierarchyRequest(KnJsonModifyHierarchyRequest modifyHierarchyRequest) {
        this.modifyHierarchyRequest = modifyHierarchyRequest;
    }

    public String getExtCorpId() {
        return extCorpId;
    }

    public void setExtCorpId(String extCorpId) {
        this.extCorpId = extCorpId;
    }

    @Override
    public String toString() {
        return "CorpHierarchyRequest{" +
                "requestType=" + requestType +
                ", corpId='" + corpId + '\'' +
                ", txnId='" + getTxnId() + '\'' +
                ", allocateCount=" + (allocateSubs != null ? allocateSubs.size() : 0) +
                ", unallocateCount=" + (unAllocateSubs != null ? unAllocateSubs.size() : 0) +
                ", removedHierarchyCount=" + (removedHierarchy != null ? removedHierarchy.size() : 0) +
                ", hasIdDetailsList=" + (idDetailsList != null) +
                ", internalProcessingId='" + internalProcessingId + '\'' +
                '}';
    }
}

