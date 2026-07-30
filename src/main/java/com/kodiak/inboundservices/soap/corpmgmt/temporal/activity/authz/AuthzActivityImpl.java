/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.authz;

import com.kodiak.authZService.model.*;
import com.kodiak.service.AuthzResourceInterface;
import com.kodiak.service.AuthzResourceServiceImplServer;
import com.kodiak.service.AuthzUserInfoListInterface;
import com.kodiak.service.AuthzUserInfoListServiceImplServer;
import static com.kodiak.authZService.util.KnAuthServiceConstants.Entity_Type.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetailsList;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CreateHierarchyXdmResponse;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.util.AuthzUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnAuthZClientUtil;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkResp;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntity;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntityAccessInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntityRespObj;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnParent;
import io.temporal.activity.Activity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Implementation of AuthZ Activity for corporate hierarchy operations.
 * Handles authorization checks and updates.
 */
@Component
public class AuthzActivityImpl implements AuthzActivity {

    private static final Logger logger = LoggerFactory.getLogger(AuthzActivityImpl.class);

    @Autowired
    private KnAuthZClientUtil authZClientUtil;

    @Autowired
    private AuthzUtil authUtil;

    @Autowired(required = false)
    private AuthzResourceInterface authzResourceService;

    @Autowired
    AuthzUserInfoListInterface authzUserInfoListServiceImplServer;

    @Override
    public KnAuthSdkResp processAuthorization(CorpHierarchyRequest request, List<String> successfulMdns) {
        String activityInfo = Activity.getExecutionContext().getInfo().getActivityType();

        logger.info("[AuthZ Activity] Processing - CorpId: {}, TxnId: {}, Operation: {}, SuccessfulMDNs: {}, Activity: {}",
                request.getCorpId(),
                request.getTxnInfo().getTxnId(),
                request.getRequestType(),
                successfulMdns != null ? successfulMdns.size() : 0,
                activityInfo);

        // Build a failure response helper
        KnAuthSdkResp emptySuccessResp = new KnAuthSdkResp();
        emptySuccessResp.setCode("0000");
        emptySuccessResp.setMessage("No MDNs to process.");
        emptySuccessResp.setEntityRespObjList(new ArrayList<>());

        try {
            if (successfulMdns == null || successfulMdns.isEmpty()) {
                logger.warn("[AuthZ Activity] No successful MDNs to process - CorpId: {}, TxnId: {}",
                        request.getCorpId(),
                        request.getTxnInfo().getTxnId());
                return emptySuccessResp; // Not a failure, just nothing to do
            }

            // AuthZ integration
            KnAuthSdkReq authSdkReq = new KnAuthSdkReq();
            authSdkReq.setCorpId(request.getCorpId());

            List<KnEntityAccessInfo> entityAccessInfoList = new ArrayList<>();

            // Loop through all successful MDNs
            for (String mdn : successfulMdns) {
                KnEntity entity = new KnEntity();
                entity.setId(mdn);
                entity.setEType(PTT_SUBSCRIBER.value());

                KnEntityAccessInfo entityAccessInfo = new KnEntityAccessInfo();
                entityAccessInfo.setEntity(entity);
                // Pass the authenticated user ID as the admin for this entity
                if (request.getUserId() != null && !request.getUserId().isEmpty()) {
                    entityAccessInfo.setAdminList(Collections.singletonList(request.getUserId()));
                } else {
                    entityAccessInfo.setAdminList(new ArrayList<>());
                }

                KnParent parent = new KnParent();
                if (request.getRequestType() == CorpHierarchyRequest.RequestType.ALLOCATE_SUBS) {
                    List<KnParent> addedParentList = new ArrayList<>();
                    parent.setParentEntityType(ORGANIZATION.value());
                    parent.setParentEntityId(request.getAllocateSubs().get(0).getHierarchyId());
                    addedParentList.add(parent);
                    entityAccessInfo.setAddedParentList(addedParentList);
                } else if (request.getRequestType() == CorpHierarchyRequest.RequestType.UNALLOCATE_SUBS) {
                    List<KnParent> removedParentList = new ArrayList<>();
                    parent.setParentEntityId(request.getUnAllocateSubs().get(0).getHierarchyId());
                    parent.setParentEntityType(ORGANIZATION.value());
                    removedParentList.add(parent);
                    entityAccessInfo.setRemovedParentList(removedParentList);
                }
                entityAccessInfoList.add(entityAccessInfo);
            }

            authSdkReq.setEntityAccessInfoList(entityAccessInfoList);

            KnAuthSdkResp authZResponse = authZClientUtil.setEntityList(authSdkReq, request.getTxnInfo());

            if (authZResponse == null) {
                logger.error("[AuthZ Activity] AuthZ setEntityList returned null - CorpId: {}, TxnId: {}",
                        request.getCorpId(), request.getTxnInfo().getTxnId());
                KnAuthSdkResp failResp = new KnAuthSdkResp();
                failResp.setCode("1");
                failResp.setMessage("AuthZ returned null response");
                // Mark all MDNs as failed
                failResp.setEntityRespObjList(buildFailedEntityRespObjList(successfulMdns, "AuthZ returned null response"));
                return failResp;
            }

            // If the AuthZ SDK did not return per-entity results, derive them from the overall status
            if (authZResponse.getEntityRespObjList() == null || authZResponse.getEntityRespObjList().isEmpty()) {
                boolean overallSuccess = "0000".equals(authZResponse.getCode());
                List<KnEntityRespObj> derivedList = new ArrayList<>();
                for (String mdn : successfulMdns) {
                    KnEntityRespObj obj = new KnEntityRespObj();
                    obj.setEntityId(mdn);
                    obj.setReqStatus(overallSuccess ? 1 : 0);
                    obj.setMessage(overallSuccess ? "Success" : authZResponse.getMessage());
                    derivedList.add(obj);
                }
                authZResponse.setEntityRespObjList(derivedList);
                logger.info("[AuthZ Activity] Derived {} entity response objects from overall status '{}' - CorpId: {}, TxnId: {}",
                        derivedList.size(), authZResponse.getCode(),
                        request.getCorpId(), request.getTxnInfo().getTxnId());
            }

            if (!"0000".equals(authZResponse.getCode())) {
                logger.error("[AuthZ Activity] AuthZ setEntityList failed - CorpId: {}, TxnId: {}, Code: {}, Message: {}",
                        request.getCorpId(),
                        request.getTxnInfo().getTxnId(),
                        authZResponse.getCode(),
                        authZResponse.getMessage());
            } else {
                logger.info("[AuthZ Activity] AuthZ setEntityList successful - CorpId: {}, TxnId: {}, Code: {}, Message: {}",
                        request.getCorpId(),
                        request.getTxnInfo().getTxnId(),
                        authZResponse.getCode(),
                        authZResponse.getMessage());
            }

            return authZResponse;

        } catch (Exception e) {
            logger.error("[AuthZ Activity] Authorization failed - CorpId: {}, TxnId: {}, MDNs: {}, Error: {}",
                    request.getCorpId(),
                    request.getTxnInfo().getTxnId(),
                    successfulMdns != null ? successfulMdns.size() : 0,
                    e.getMessage(), e);
            KnAuthSdkResp errorResp = new KnAuthSdkResp();
            errorResp.setCode("1");
            errorResp.setMessage("AuthZ activity exception: " + e.getMessage());
            errorResp.setEntityRespObjList(buildFailedEntityRespObjList(successfulMdns, e.getMessage()));
            return errorResp;
        }
    }

    /**
     * Builds a list of {@link KnEntityRespObj} marking every MDN as failed.
     *
     * @param mdns    MDN list to mark as failed
     * @param message Failure reason
     * @return list of failed entity response objects
     */
    private List<KnEntityRespObj> buildFailedEntityRespObjList(List<String> mdns, String message) {
        List<KnEntityRespObj> list = new ArrayList<>();
        if (mdns != null) {
            for (String mdn : mdns) {
                KnEntityRespObj obj = new KnEntityRespObj();
                obj.setEntityId(mdn);
                obj.setReqStatus(0);
                obj.setMessage(message != null ? message : "Unknown failure");
                list.add(obj);
            }
        }
        return list;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Notifies the AuthZ server about a newly created hierarchy structure.</p>
     *
     * <p>TODO: Implement actual AuthZ registration for Create Hierarchy.
     * Steps to follow (same pattern as processAuthorization above):
     * 1. Iterate through nodes in {@code request.getIdDetailsList()}
     * 2. For each hierarchy node build a {@link KnEntityAccessInfo} with:
     *    - entity type  = HIERARCHY
     *    - entity id    = hierarchy node id from idDetailsList
     *    - parent       = corpId (the root parent)
     * 3. Call {@code authZClientUtil.setEntityList(authSdkReq, txnInfo)}
     * 4. Return true on success, false on AuthZ failure
     * 5. Throw RuntimeException on transient errors — Temporal will retry automatically
     * </p>
     */
    @Override
    public boolean processAuthorizationForCreateHierarchy(CorpHierarchyRequest request, CreateHierarchyXdmResponse xdmResponse) {
        String activityInfo = Activity.getExecutionContext().getInfo().getActivityType();
        logger.info("[AuthZ Activity] CreateHierarchy START - CorpId: {}, TxnId: {}, Activity: {}",
                request.getCorpId(),
                request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A",
                activityInfo);

        try {
            Map<String, String> idKeyNameIdMap = new HashMap<>();
            KnJsonIdDetailsList idDetailsList = xdmResponse.getIdDetailsList();
            {
                // Extract idKey to idName mapping from the response (contains internal IDs generated by server)
                authUtil.extractIdKeyNameMapping(idDetailsList, idKeyNameIdMap);
                logger.info("[AuthZ Activity] CreateHierarchy - Extracted idKeyNameIdMap with {} entries", idKeyNameIdMap.size());

                //Here we need to call the Authz client.
                SetEntityListReq authzRequest = authUtil.formAuthzRequest(idDetailsList, idKeyNameIdMap, request.getCorpId());
                if (authzRequest != null) {
                    logger.info("[AuthZ Activity] CreateHierarchy - Calling setEntityList with request: {}", authzRequest);
                    try {
                        SetEntityListResp resp = authzResourceService.setEntityList(authzRequest);
                        logger.info("[AuthZ Activity] CreateHierarchy - Authz service call completed with response: {}", resp);
                    } catch (Exception e) {
                        logger.error("[AuthZ Activity] CreateHierarchy - Error calling authz service", e);
                        throw new RuntimeException("CreateHierarchy setEntityList call failed: " + e.getMessage(), e);
                    }
                    //calling to set user info list
                    try {
                        SetUserInfoListReq setUserInfoListReq = authUtil.formUserInfoListRequest(idDetailsList, request.getCorpId(), idKeyNameIdMap);
                        if (setUserInfoListReq != null && setUserInfoListReq.getModifiedUserInfoList() != null
                                && !setUserInfoListReq.getModifiedUserInfoList().isEmpty()) {

                            HttpHeaders userInfoHeaders = null;
                            logger.info("[AuthZ Activity] CreateHierarchy - Calling setUserInfoList with request: {}", setUserInfoListReq);
                            SetUserInfoListResp userInfoResp = authzUserInfoListServiceImplServer.setUserInfoList(setUserInfoListReq, userInfoHeaders);
                            logger.info("[AuthZ Activity] CreateHierarchy - setUserInfoList call completed with response: {}", userInfoResp);
                        } else {
                            logger.info("[AuthZ Activity] CreateHierarchy - No admins found in hierarchy tree, skipping setUserInfoList call");
                        }
                    } catch (Exception e) {
                        logger.error("[AuthZ Activity] CreateHierarchy - Error calling setUserInfoList authz service", e);
                        throw new RuntimeException("CreateHierarchy setUserInfoList call failed: " + e.getMessage(), e);
                    }

                }
            }

            return true;

        } catch (Exception e) {
            logger.error("[AuthZ Activity] CreateHierarchy FAILED - CorpId: {}, TxnId: {}, Error: {}",
                    request.getCorpId(),
                    request.getTxnInfo() != null ? request.getTxnInfo().getTxnId() : "N/A",
                    e.getMessage(), e);
            // Throw so Temporal retries on transient failures
            throw new RuntimeException("CreateHierarchy AuthZ call failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteEntityListForHierarchy(String corpId, List<String> entityIdList, String applicationId, String transactionId) {
        logger.info("[AuthZ Activity] deleteEntityListForHierarchy ENTRY - CorpId: {}, TxnId: {}, ApplicationId: {}, EntityIdListSize: {}",
                corpId, transactionId, applicationId, entityIdList != null ? entityIdList.size() : 0);
        if (entityIdList != null) {
            logger.info("[AuthZ Activity] deleteEntityListForHierarchy - EntityIdList: {}", entityIdList);
        }
        if (authzResourceService == null) {
            logger.warn("[AuthZ Activity] AuthzResourceServiceImplServer not available, skipping deleteEntityList - CorpId: {}, TxnId: {}", corpId, transactionId);
            return false;
        }
        try {
            DeleteEntityListReq authzReq = formAuthzDeleteRequest(entityIdList, applicationId, transactionId, corpId);
            if (authzReq != null) {
                logger.info("[AuthZ Activity] deleteEntityList - Sending request to AuthZ - CorpId: {}, TxnId: {}, Request: {}", corpId, transactionId, authzReq);
                DeleteEntityListResp authzResp = authzResourceService.deleteEntityList(authzReq, new HttpHeaders());
                if (authzResp != null && authzResp.getRespStatus() != null) {
                    RespStatus respStatus = authzResp.getRespStatus();
                    if (String.valueOf(org.springframework.http.HttpStatus.OK.value()).equals(respStatus.getCode())) {
                        logger.info("[AuthZ Activity] deleteEntityList succeeded - CorpId: {}, TxnId: {}, Code: {}, Message: {}",
                                corpId, transactionId, respStatus.getCode(), respStatus.getMessage());
                        return true;
                    } else {
                        logger.warn("[AuthZ Activity] deleteEntityList failed - CorpId: {}, TxnId: {}, Code: {}, Message: {}",
                                corpId, transactionId, respStatus.getCode(), respStatus.getMessage());
                        return false;
                    }
                } else {
                    logger.warn("[AuthZ Activity] deleteEntityList returned null response or null respStatus - CorpId: {}, TxnId: {}", corpId, transactionId);
                    return false;
                }
            } else {
                logger.warn("[AuthZ Activity] formAuthzDeleteRequest returned null - CorpId: {}, TxnId: {}", corpId, transactionId);
            }
            return false;
        } catch (Exception e) {
            //  Stale entry allowed if AuthZ fails
            logger.warn("[AuthZ Activity] AuthZ deleteEntityList failed, CorpId: {}, TxnId: {}, Error: {}",
                    corpId, transactionId, e.getMessage());
            return false;
        }
    }

    private DeleteEntityListReq formAuthzDeleteRequest(List<String> idKeyList, String applicationId, String transactionId, String corpId) {
        final String methodName = "formAuthzDeleteRequest()";
        try {
            if (idKeyList == null || idKeyList.isEmpty()) {
                logger.warn("{} idKeyList is null or empty - CorpId: {}, TxnId: {}", methodName, corpId, transactionId);
                return null;
            }

            logger.info("{} ENTRY - CorpId: {}, TxnId: {}, ApplicationId: {}, IdKeyListSize: {}, IdKeyList: {}",
                    methodName, corpId, transactionId, applicationId, idKeyList.size(), idKeyList);

            DeleteEntityListReq deleteReq = new DeleteEntityListReq();

            TransactionInfo authTxInfo = new TransactionInfo();
            authTxInfo.setApplicationId(applicationId);
            authTxInfo.setTransactionId(transactionId);
            authTxInfo.setProtocolVersion(KnCorpServiceConstants.AUTHZ_PROTOCOL_VERSION_V2);
            authTxInfo.setServiceType(KnCorpServiceConstants.CORPSOAPMgmt);
            deleteReq.setTransactionInfo(authTxInfo);

            logger.info("{} TransactionInfo SET - AppId: {}, TxnId: {}, ProtocolVersion constant: '{}', ServiceType constant: {} | " +
                            "GET-BACK from object - AppId: {}, TxnId: {}, ProtocolVersion: {}, ServiceType: {}",
                    methodName, applicationId, transactionId,
                    KnCorpServiceConstants.AUTHZ_PROTOCOL_VERSION, KnCorpServiceConstants.CORPSOAPMgmt,
                    authTxInfo.getApplicationId(), authTxInfo.getTransactionId(),
                    authTxInfo.getProtocolVersion(), authTxInfo.getServiceType());

            AgencyInfo agencyInfo = new AgencyInfo();
            agencyInfo.setCorpId(corpId);
            deleteReq.setAgencyInfo(agencyInfo);

            logger.info("{} AgencyInfo SET - CorpId: {} | GET-BACK: {}", methodName, corpId, agencyInfo.getCorpId());

            EntityIdList entityIdList = new EntityIdList();
            entityIdList.addAll(idKeyList);
            deleteReq.setEntityIdList(entityIdList);

            logger.info("{} Final DeleteEntityListReq built - TransactionInfo: {}, AgencyInfo: {}, EntityIdList: {}",
                    methodName, deleteReq.getTransactionInfo(), deleteReq.getAgencyInfo(), deleteReq.getEntityIdList());

            return deleteReq;
        } catch (Exception e) {
            logger.error("{} Error forming Authz delete request object - CorpId: {}, TxnId: {}", methodName, corpId, transactionId, e);
            return null;
        }
    }

}
