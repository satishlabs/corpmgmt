package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.authZService.model.*;
import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.exception.ApiException;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonIdDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkResp;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntityAccessInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntityRespObj;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnParent;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnResouceInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSubOperationInfo;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.service.AuthzAgencyPermissionLevelInterface;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonAdminDTO;
import org.jetbrains.annotations.NotNull;

import java.lang.Object;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import com.kodiak.service.AuthzResourceInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


@Component
public class KnAuthZClientUtil {
    @Autowired
    private AuthzAgencyPermissionLevelInterface authzAgencyPermissionLevelInterface;

    @Autowired
    private AuthzResourceInterface authzResourceInterface;


    private static final KnLogger knLogger = KnLogger.getLogger(KnAuthZClientUtil.class);

    public KnAuthZClientUtil() {
    }
    private TransactionInfo getTransactionInfo(KnTransactionInfo txnInfo) {
        TransactionInfo transactionInfo = new TransactionInfo();
        transactionInfo.setTransactionId(txnInfo.getTxnId());
        transactionInfo.setApplicationId(txnInfo.getAppId());
        transactionInfo.setProtocolVersion(KnCorpServiceConstants.AUTHZ_PROTOCOL_VERSION);
        transactionInfo.setServiceType(KnCorpServiceConstants.CORPSOAPMgmt);
        return transactionInfo;
    }
    private RuleSet getRuleSet(Integer operationType) {
        Rule rule = new Rule();
        rule.setOperationType(operationType);
        RuleList ruleList = new RuleList();
        ruleList.add(rule);
        RuleSet ruleSet = new RuleSet();
        ruleSet.setRuleList(ruleList);
        return ruleSet;
    }
    private AgencyInfo getAgencyInfo(String corpId) {
        AgencyInfo agencyInfo = new AgencyInfo();
        agencyInfo.setCorpId(corpId);
        return agencyInfo;
    }

    private Scope getScope(String corpId) {
        Scope scope = new Scope();
        scope.setScopeType(KnCorpServiceConstants.SCOPE_TYPE_AGENCY);
        scope.setScopeValue(corpId);
        return scope;
    }

    private Filter getFilter() {
        Filter filter = new Filter();
        filter.setFilterType(KnCorpServiceConstants.FILTER_TYPE_ALL);
        filter.setFilterValue("filterValue");
        return filter;
    }

    private Pagination getPagination() {
        Pagination pagination = new Pagination();
        pagination.setNextToken(KnCorpServiceConstants.DEFAULT_NEXT_TOKEN);
        pagination.setFetchSize(Integer.parseInt(KnCorpServiceConstants.DEFAULT_FETCH_SIZE)); // 1000
        pagination.setSortType(Integer.parseInt(KnCorpServiceConstants.DEFAULT_SORT_TYPE)); // 0
        return pagination;
    }

    public KnAuthSdkResp deleteEntityList(KnAuthSdkReq reqObj, KnTransactionInfo txnInfo, HttpHeaders headers) throws ApiException {
        final String methodName = "deleteEntityList()";
        knLogger.info("Entering deleteEntityList for entityId: " + reqObj.getCorpId());

        KnAuthSdkResp response = new KnAuthSdkResp();
        KnCorpSoapPropConf propConf = KnCorpSoapPropConf.getInstance();
        if (propConf != null && !propConf.getAuthzServiceEnable()) {
            knLogger.info(methodName, "Authorization service is disabled (AUTHZ_SERVICE_ENABLE=false). Bypassing deleteEntityList - returning success.");
            response.setCode("0000");
            response.setMessage("Success - Authorization service disabled");
            return response;
        }

        TransactionInfo transactionInfo = getTransactionInfo(txnInfo);
        AgencyInfo agencyInfo = getAgencyInfo(reqObj.getCorpId());
        DeleteEntityListReq reqBody = new DeleteEntityListReq();
        reqBody.setTransactionInfo(transactionInfo);
        reqBody.setAgencyInfo(agencyInfo);
        EntityIdList entityIdList = new EntityIdList();
        if (reqObj.getResouceList() != null && !reqObj.getResouceList().isEmpty()) {
            for (KnResouceInfo resourceInfo : reqObj.getResouceList()) {
                if (resourceInfo != null && resourceInfo.getResourceId() != null) {
                    entityIdList.add(resourceInfo.getResourceId());
                }
            }
        }
        reqBody.setEntityIdList(entityIdList);
        DeleteEntityListResp xdmResponse = authzResourceInterface.deleteEntityList(reqBody, headers);
        if (xdmResponse != null) {
            RespStatus respStatus = xdmResponse.getRespStatus();
            if (respStatus.getCode().equals(String.valueOf(HttpStatus.OK.value()))) {
                response.setCode("0000");
                response.setMessage("Successfully deleted.");
            } else {
                response.setCode(respStatus.getCode());
                response.setMessage(respStatus.getMessage());
            }
        } else {
            response.setCode("1");
            response.setMessage("Failed");
        }
        knLogger.info(methodName, "Exit: AuthZ deleteEntityList response: ", response);
        return response;
    }

    public boolean checkBulkPermission(KnAuthSdkReq reqObj, KnTransactionInfo txnInfo, HttpHeaders headers){
        final String methodName = "checkBulkPermission()";
        knLogger.info("Entering checkPermission for userId: " + reqObj.getUserId());

        KnCorpSoapPropConf propConf = KnCorpSoapPropConf.getInstance();
        if (propConf != null && !propConf.getAuthzServiceEnable()) {
            knLogger.info(methodName, "Authorization service is disabled (AUTHZ_SERVICE_ENABLE=false). Bypassing bulk permission check - returning success.");
            return true;
        }

        try {
            TransactionInfo transactionInfo = getTransactionInfo(txnInfo);
            transactionInfo.setProtocolVersion(KnCorpServiceConstants.AUTHZ_PROTOCOL_VERSION);
            AgencyInfo agencyInfo = getAgencyInfo(reqObj.getCorpId());
            CheckBulkPermissionsReq checkBulkPermissionsReq = new CheckBulkPermissionsReq();
            checkBulkPermissionsReq.setAgencyInfo(agencyInfo);
            checkBulkPermissionsReq.setBulkPermissionCheckList(formBulkPermissionCheckReq(reqObj));
            checkBulkPermissionsReq.setTransactionInfo(transactionInfo);
            knLogger.debug(methodName + ": Before call to AuthZ checkPermissions. Request: " + checkBulkPermissionsReq);
            CheckBulkPermissionsResp resp = authzAgencyPermissionLevelInterface.checkBulkPermissions(checkBulkPermissionsReq, headers);
            knLogger.debug(methodName + ": After call to AuthZ checkPermissions. Response: " + resp);
            RespStatus respStatus = resp.getRespStatus();
            PermissionCheckList respBulkPermissionCheckList = resp.getPermissionCheckList();
            if (!"200".equals(respStatus.getCode())) {
                knLogger.error(methodName + ": AuthZ returned error: " + respStatus.getCode() + " - " + respStatus.getMessage());
                return false;
            }
            for (PermissionCheck responsePermissionCheck : respBulkPermissionCheckList) {
                QueryList respQueryList = responsePermissionCheck.getQueryList();
                for (Query responseQuery : respQueryList) {
                    Integer operationPermission = responseQuery.getOperationPermission();
                    if (operationPermission == KnAuthServiceConstants.Permission_Type.DENIED.value() || operationPermission == KnAuthServiceConstants.Permission_Type.CONDITIONAL_GRANT.value()) {
                        knLogger.info(methodName + ": Operation Permission denied for userId: " + reqObj.getUserId());
                        return false;
                    } else if (operationPermission == KnAuthServiceConstants.Permission_Type.GRANTED.value()) {
                        knLogger.info(methodName + ": Operation Permission granted for userId: " + reqObj.getUserId());
                        SubQueryList respSubQueryList = responseQuery.getRequestedSubOperations();
                        if (respSubQueryList != null && !respSubQueryList.isEmpty()) {
                            for (SubQuery respSubQuery : respSubQueryList) {
                                Integer subOperationPermission = respSubQuery.getSubOperationPermission();
                                if (subOperationPermission != null && subOperationPermission == KnAuthServiceConstants.Permission_Type.DENIED.value()) {
                                    knLogger.info(methodName + ": Sub-operation permission denied for userId: " + reqObj.getUserId());
                                    return false;
                                }
                            }
                        }
                    }
                }
            }
            return true;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public boolean checkPermission(KnAuthSdkReq reqObj, KnTransactionInfo txnInfo, HttpHeaders headers) {
        final String methodName = "checkPermission()";
        knLogger.info("Entering checkPermission for userId: " + reqObj.getUserId());

        try {
            KnCorpSoapPropConf propConf = KnCorpSoapPropConf.getInstance();
            if (propConf != null && !propConf.getAuthzServiceEnable()) {
                knLogger.info(methodName, "Authorization service is disabled (AUTHZ_SERVICE_ENABLE=false). Bypassing bulk permission check - returning success.");
                return true;
            }
            TransactionInfo transactionInfo = getTransactionInfo(txnInfo);
            AgencyInfo agencyInfo = getAgencyInfo(reqObj.getCorpId());
            CheckPermissionsReq checkPermissionsReq = new CheckPermissionsReq();
            checkPermissionsReq.setAgencyInfo(agencyInfo);
            checkPermissionsReq.setPermissionCheck(formPermissionCheckReq(reqObj));
            checkPermissionsReq.setTransactionInfo(transactionInfo);
            knLogger.debug(methodName + ": Before call to AuthZ checkPermissions. Request: " + checkPermissionsReq);
            CheckPermissionsResp resp = authzAgencyPermissionLevelInterface.checkPermissions(checkPermissionsReq, headers);
            knLogger.debug(methodName + ": After call to AuthZ checkPermissions. Response: " + resp);
            RespStatus respStatus = resp.getRespStatus();
            QueryList respQueryList = resp.getPermissionCheck().getQueryList();
            if (!"200".equals(respStatus.getCode())) {
                knLogger.error(methodName + ": AuthZ returned error: " + respStatus.getCode() + " - " + respStatus.getMessage());
                return false;
            }
            for (Query responseQuery : respQueryList) {
                Integer operationPermission = responseQuery.getOperationPermission();
                if (operationPermission == KnAuthServiceConstants.Permission_Type.DENIED.value() || operationPermission == KnAuthServiceConstants.Permission_Type.CONDITIONAL_GRANT.value()) {
                    knLogger.info(methodName + ": Operation Permission denied for userId: " + reqObj.getUserId());
                    return false;
                } else if (operationPermission == KnAuthServiceConstants.Permission_Type.GRANTED.value()) {
                    knLogger.info(methodName + ": Operation Permission granted for userId: " + reqObj.getUserId());
                    SubQueryList respSubQueryList = responseQuery.getRequestedSubOperations();
                    if (respSubQueryList != null && !respSubQueryList.isEmpty()) {
                        for (SubQuery respSubQuery : respSubQueryList) {
                            Integer subOperationPermission = respSubQuery.getSubOperationPermission();
                            if (subOperationPermission != null && subOperationPermission == KnAuthServiceConstants.Permission_Type.DENIED.value()) {
                                knLogger.info(methodName + ": Sub-operation permission denied for userId: " + reqObj.getUserId());
                                return false;
                            }
                        }
                    }
                }
            }
            return true;
        }catch (Exception ex) {
            knLogger.error(methodName + ": Unexpected error occured", ex);
            return false;
        }
    }

    public KnAuthSdkResp setEntityList(KnAuthSdkReq entityReqList, KnTransactionInfo txnInfo) {
        String methodName = "setEntityList(KnAuthSdkReq,KnTransactionInfo)";
        KnAuthSdkResp response = new KnAuthSdkResp();
        try {
            KnCorpSoapPropConf propConf = KnCorpSoapPropConf.getInstance();
            if (propConf != null && !propConf.getAuthzServiceEnable()) {
                knLogger.info(methodName, "Authorization service is disabled (AUTHZ_SERVICE_ENABLE=false). Bypassing bulk permission check - returning success.");
                response.setCode("0000");
                response.setMessage("Successfully set entity list.");
            }
            TransactionInfo transactionInfo = getTransactionInfo(txnInfo);
            AgencyInfo agencyInfo = getAgencyInfo(entityReqList.getCorpId());
            SetEntityListReq entityListReq = new SetEntityListReq();
            entityListReq.setTransactionInfo(transactionInfo);
            entityListReq.setAgencyInfo(agencyInfo);
            entityListReq.setEntityAccessInfoList(formEntityAccessInfoList(entityReqList));
            knLogger.info(methodName, "Invoking AuthZ service setEntityList with constructed body", entityListReq);
            SetEntityListResp resp = authzResourceInterface.setEntityList(entityListReq);
            knLogger.info(methodName, "AuthZ service setEntityList response: ", resp);
            if (resp != null) {
                RespStatus respStatus = resp.getRespStatus();
                if (respStatus != null && String.valueOf(HttpStatus.OK.value()).equals(respStatus.getCode())) {
                    response.setCode("0000");
                    response.setMessage("Successfully set entity list.");
                } else {
                    response.setCode(respStatus != null ? respStatus.getCode() : "1");
                    response.setMessage(respStatus != null ? respStatus.getMessage() : "Failed to set entity list.");
                }
                // Map per-entity results so callers can segregate success/failure MDNs
                if (resp.getEntityRespObjList() != null && !resp.getEntityRespObjList().isEmpty()) {
                    List<KnEntityRespObj> entityRespObjList = new ArrayList<>();
                    for (EntityRespObj sdkEntityRespObj : resp.getEntityRespObjList()) {
                        KnEntityRespObj knEntityRespObj = new KnEntityRespObj();
                        knEntityRespObj.setEntityId(sdkEntityRespObj.getEntityId());
                        knEntityRespObj.setReqStatus(sdkEntityRespObj.getReqStatus());
                        knEntityRespObj.setMessage("");
                        entityRespObjList.add(knEntityRespObj);
                    }
                    response.setEntityRespObjList(entityRespObjList);
                    knLogger.info(methodName, "Mapped " + entityRespObjList.size() + " entity response objects from AuthZ response.");
                }
            } else {
                response.setCode("1");
                response.setMessage("Failed - null response from AuthZ service");
            }
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected error in setEntityList: ", e);
            response.setCode("1");
            response.setMessage("Failed - " + e.getMessage());
        }
        knLogger.info(methodName, "Exit: AuthZ setEntityList response: ", response);
        return response;
    }
    public KnAuthSdkResp getEntityList(KnAuthSdkReq reqObj, KnTransactionInfo txnInfo, HttpHeaders headers) throws ApiException {
        final String methodName = "getEntityList(KnAuthSdkReq reqObj, KnJsonTransactionInfo txnInfo, HttpHeaders headers)";
        knLogger.info("Entering getEntityList for corpId: " + reqObj.getCorpId());
        KnAuthSdkResp response = new KnAuthSdkResp();
        TransactionInfo transactionInfo = getTransactionInfo(txnInfo);
            AgencyInfo agencyInfo = getAgencyInfo(reqObj.getCorpId());
            Scope scope = getScope(reqObj.getCorpId());
            Filter filter = getFilter();
            Pagination pagination = getPagination();
            Integer entityType = null;
            if (reqObj.getResouceList() != null && !reqObj.getResouceList().isEmpty()) {
                Integer resourceType = reqObj.getResouceList().get(0).getResourceType();
                if (resourceType != null) {
                    entityType = resourceType;
                    knLogger.debug(methodName + " - Using entityType from request: " + resourceType);
                }
            }
            GetEntityListReq getEntityListReq = new GetEntityListReq();
            getEntityListReq.setTransactionInfo(transactionInfo);
            getEntityListReq.setAgencyInfo(agencyInfo);
            getEntityListReq.setScope(scope);
            // Set entityType if provided in request
            if (entityType != null) {
                getEntityListReq.setEntityType(entityType);
            }
            // Set hierarchyDepth (default to 1 as per API requirement)
            getEntityListReq.setHierarchyDepth(1);
            getEntityListReq.setFilter(filter);
            getEntityListReq.setPagination(pagination);

            // Call AuthZ
            knLogger.debug(methodName, "Before call to AuthZ getEntityList.", getEntityListReq);
            GetEntityListResp resp = authzResourceInterface.getEntityList(getEntityListReq, headers);
            knLogger.debug(methodName, "After call to AuthZ getEntityList.", resp);

            // Handle response
            RespStatus respStatus = resp.getRespStatus();
            if (!"200".equals(respStatus.getCode())) {
                // Handle error based on respStatus
                knLogger.error(methodName, "AuthZ returned error: " + respStatus.getCode() + " - " + respStatus.getMessage());
                response.setCode(respStatus.getCode());
                response.setMessage(respStatus.getMessage());
                return response;
            }

            if (resp.getEntityInfoList() != null && !resp.getEntityInfoList().isEmpty()) {
                knLogger.info("entities from AuthZ");
                java.util.List<KnResouceInfo> resourceInfoList = new java.util.ArrayList<>();
                KnResouceInfo resourceInfo = new KnResouceInfo();
                if (entityType != null) {
                    resourceInfo.setResourceType(entityType);
                } else {
                    resourceInfo.setResourceType(117); // Default to OSM
                }
                List<String> entityIds = new ArrayList<>();
                for (EntityInfo authzEntity : resp.getEntityInfoList()) {
                     entityIds.add(authzEntity.getEntityId());
                }
                KnSubOperationInfo subOperationInfo = new KnSubOperationInfo();
                subOperationInfo.setEntityList(entityIds);
                List<KnSubOperationInfo> subOperationList = new ArrayList<>();
                subOperationList.add(subOperationInfo);
                resourceInfo.setSubOperationList(subOperationList);

                resourceInfoList.add(resourceInfo);
                response.setResouceInfoList(resourceInfoList);
                response.setCode("0000");
                response.setMessage("Success - Retrieved " + entityIds.size() + " entities");

                knLogger.info(methodName + " - Entity list successfully mapped to resourceInfoList");
            } else {
                knLogger.info(methodName + " - No entities found for corpId: " + reqObj.getCorpId());
                response.setCode("0000");
                response.setMessage("Success - No entities found");
            }
       return response;
    }

    private BulkPermissionCheckList formBulkPermissionCheckReq(KnAuthSdkReq reqObj) {
        final String methodName = "formBulkPermissionCheckReq()";
        BulkPermissionCheckList permissionCheckList = new BulkPermissionCheckList();
        for (KnResouceInfo resourceInfo : reqObj.getResouceList()) {
            PermissionCheck permissionCheck = new PermissionCheck();
            ResourceSet resourceSet = new ResourceSet();

            int requestedResourceType = resourceInfo.getResourceType();
            resourceSet.setResourceType(requestedResourceType);
            String requestedResourceId = resourceInfo.getResourceId();

            if (requestedResourceId != null && !requestedResourceId.isEmpty()) {
                resourceSet.setResourceId(requestedResourceId);
            }

            // Build SubQuery alias Requested Sub Operation & SubQueryList
            SubQueryList subQueryList = new SubQueryList();
            List<KnSubOperationInfo> subOperationList = resourceInfo.getSubOperationList();

            if (subOperationList != null && !subOperationList.isEmpty()) {
                for (KnSubOperationInfo subOpInfo : subOperationList) {
                    SubQuery subQuery = new SubQuery();
                    subQuery.setSubOperation(subOpInfo.getSubOperationType());
                    EntityIdList subOpEntityIdList = new EntityIdList();
                    subOpEntityIdList.addAll(subOpInfo.getEntityList());
                    subQuery.setSubOperationData(subOpEntityIdList);
                    subQueryList.add(subQuery);
                }
            } else {
                knLogger.warn(methodName, "No sub-operations provided in request. Defaulting to empty sub-operations.");
            }

            // Build QueryList
            QueryList queryList = new QueryList();
            Query query = new Query();
            query.setRequestedOperation(resourceInfo.getOperationType());
            query.setRequestedSubOperations(subQueryList);
            queryList.add(query);

            // Build PermissionCheck
            permissionCheck.setSubjectId(reqObj.getUserId());
            permissionCheck.setResourceSet(resourceSet);
            permissionCheck.setQueryList(queryList);
            permissionCheckList.add(permissionCheck);
        }
        return permissionCheckList;
    }

    private PermissionCheck formPermissionCheckReq(KnAuthSdkReq reqObj) {
        final String methodName = "formPermissionCheckReq()";
        PermissionCheck permissionCheck = new PermissionCheck();

        if (reqObj != null && reqObj.getResouceList() != null && !reqObj.getResouceList().isEmpty()) {
            // Build ResourceSet
            ResourceSet resourceSet = new ResourceSet();
            int requestedResourceType = reqObj.getResouceList().get(0).getResourceType();
            resourceSet.setResourceType(requestedResourceType);

            String requestedResourceId = reqObj.getResouceList().get(0).getResourceId();
            if (requestedResourceId != null && !requestedResourceId.isEmpty()) {
                resourceSet.setResourceId(requestedResourceId);
            }

            // Build SubQuery alias Requested Sub Operation & SubQueryList
            SubQueryList subQueryList = new SubQueryList();
            List<KnSubOperationInfo> subOperationInfoList = reqObj.getResouceList().get(0).getSubOperationList();

            if (subOperationInfoList != null && !subOperationInfoList.isEmpty()) {
                for (KnSubOperationInfo subOpInfo : subOperationInfoList) {
                    SubQuery subQuery = new SubQuery();
                    subQuery.setSubOperation(subOpInfo.getSubOperationType());
                    EntityIdList subOpEntityIdList = new EntityIdList();
                    subOpEntityIdList.addAll(subOpInfo.getEntityList());
                    subQuery.setSubOperationData(subOpEntityIdList);
                    subQueryList.add(subQuery);
                }
            } else {
                knLogger.warn(methodName, "No sub-operations provided in request. Defaulting to empty sub-operations.");
            }

            // Build QueryList
            QueryList queryList = new QueryList();
            Query query = new Query();
            query.setRequestedOperation(reqObj.getResouceList().get(0).getOperationType());
            query.setRequestedSubOperations(subQueryList);
            queryList.add(query);

            // Build PermissionCheck
            permissionCheck.setSubjectId(reqObj.getUserId());
            permissionCheck.setResourceSet(resourceSet);
            permissionCheck.setQueryList(queryList);
        }

        return permissionCheck;
    }
    private EntityAccessInfoList formEntityAccessInfoList(KnAuthSdkReq entityReqList) {
        EntityAccessInfoList authzList = new EntityAccessInfoList();
        if (entityReqList != null && entityReqList.getEntityAccessInfoList() != null && !entityReqList.getEntityAccessInfoList().isEmpty()) {
            for (KnEntityAccessInfo reqEntityAccessInfo : entityReqList.getEntityAccessInfoList()) {
                EntityAccessInfo entityAccessInfo = new EntityAccessInfo();
                // userRoleId
                if (reqEntityAccessInfo.getUserRoleId() != null)
                    entityAccessInfo.setUserRoleId(reqEntityAccessInfo.getUserRoleId());

                // entity
                if (reqEntityAccessInfo.getEntity() != null) {
                    Entity entity = new Entity();
                    entity.setId(reqEntityAccessInfo.getEntity().getId());
                    entity.setEType(reqEntityAccessInfo.getEntity().getEType());
                    entity.setName(reqEntityAccessInfo.getEntity().getName());
                    entity.setEmailId(reqEntityAccessInfo.getEntity().getEmailId());
                    entity.setEntityURL(reqEntityAccessInfo.getEntity().getEntityURL());
                    entityAccessInfo.setEntity(entity);
                }
                // parentList
                if (reqEntityAccessInfo.getAddedParentList() != null) {
                    ParentList parents = new ParentList();
                    for (KnParent sp : reqEntityAccessInfo.getAddedParentList()) {
                        Parent p = new Parent();
                        p.setParentEntityType(sp.getParentEntityType());
                        p.setParentEntityId(sp.getParentEntityId());
                        //p.setParentEntityName(sp.getParentEntityName());
                        parents.add(p);
                    }
                    entityAccessInfo.setAddedParentList(parents);
                }
                if (reqEntityAccessInfo.getRemovedParentList() != null) {
                    ParentList parents = new ParentList();
                    for (KnParent sp : reqEntityAccessInfo.getRemovedParentList()) {
                        Parent p = new Parent();
                        p.setParentEntityType(sp.getParentEntityType());
                        p.setParentEntityId(sp.getParentEntityId());
                        //p.setParentEntityName(sp.getParentEntityName());
                        parents.add(p);
                    }
                    entityAccessInfo.setRemovedParentList(parents);
                }
                // role lists
                SubjectIdList admins = new SubjectIdList();
                if (reqEntityAccessInfo.getAdminList() != null) {
                    for (String id : reqEntityAccessInfo.getAdminList()) admins.add(id);
                }
                entityAccessInfo.setAdminList(admins);

                SubjectIdList managers = new SubjectIdList();
                if (reqEntityAccessInfo.getManagerList() != null) {
                    for (String id : reqEntityAccessInfo.getManagerList()) managers.add(id);
                }
                entityAccessInfo.setManagerList(managers);

                SubjectIdList editors = new SubjectIdList();
                if (reqEntityAccessInfo.getEditorList() != null) {
                    for (String id : reqEntityAccessInfo.getEditorList()) editors.add(id);
                }
                entityAccessInfo.setEditorList(editors);

                SubjectIdList viewers = new SubjectIdList();
                if (reqEntityAccessInfo.getViewerList() != null) {
                    for (String id : reqEntityAccessInfo.getViewerList()) viewers.add(id);
                }
                entityAccessInfo.setViewerList(viewers);

                SubjectIdList addedAssoc = new SubjectIdList();
                if (reqEntityAccessInfo.getAddedAssociatedEntities() != null) {
                    for (String id : reqEntityAccessInfo.getAddedAssociatedEntities()) addedAssoc.add(id);
                }
                entityAccessInfo.setAddAssociatedEntities(addedAssoc);

                SubjectIdList removedAssoc = new SubjectIdList();
                if (reqEntityAccessInfo.getRemovedAssociatedEntities() != null) {
                    for (String id : reqEntityAccessInfo.getRemovedAssociatedEntities()) removedAssoc.add(id);
                }
                entityAccessInfo.setRemoveAssociatedEntities(removedAssoc);

                authzList.add(entityAccessInfo);
            }
        }
        return authzList;
    }

    /**
     * Validates admin details for creating a hierarchy.
     * <p>
     * This method ensures that no admin user (except those with "Department Admin" role)
     * is assigned to both a parent hierarchy and any of its child or descendant hierarchies.
     * Admins at the same level (siblings) are allowed to share the same userId.
     * <p>
     * Each top-level hierarchy is validated independently using its own admin map, so admins
     * in one top-level org will NOT cause false conflicts in a sibling org's subtree.
     * <p>
     * Steps:
     * 1. Validates the input {@code idDetails} array.
     * 2. For each top-level hierarchy, builds a fresh admin-to-hierarchy-name map (ancestor map).
     * 3. Recursively checks all descendants against that ancestor map for conflicts.
     * 4. Returns a {@code KnStatusInfo} object if a conflict is found, otherwise returns {@code null}.
     *
     * @param idDetails An array of {@code KnJsonIdDetailsRequest} objects representing the top-level hierarchy details.
     * @return A {@code KnStatusInfo} object containing conflict details if a conflict is detected, otherwise {@code null}.
     */
    public KnStatusInfo validateAdminDetailsForCreateHierarchy(KnJsonIdDetailsRequest[] idDetails) {
        final String methodName = "validateAdminDetailsForCreateHierarchy()";

        // Check if the input array is null or empty
        if (null == idDetails || 0 == idDetails.length) {
            knLogger.info(methodName, "No hierarchy details provided for validation, skipping");
            return null;
        }

        // Iterate through each top-level hierarchy independently
        for (KnJsonIdDetailsRequest idDetail : idDetails) {
            // A fresh map per top-level org ensures sibling orgs do not interfere with each other.
            // Only admins in the direct ancestor chain are tracked for conflict detection.
            Map<String, Set<String>> idNameWithHierarchyNameMap = new ConcurrentHashMap<>();
            List<KnJsonAdminDTO> admins = idDetail.getAdmins();
            if (null != admins) {
                extractIdNameWithHierarchyName(admins, idNameWithHierarchyNameMap, idDetail.getIdName());
            }
            knLogger.info(methodName, "Ancestor admin map for hierarchy '" + idDetail.getIdName() + "': ", idNameWithHierarchyNameMap);
            if (null != idDetail.getIdDetailsList() && null != idDetail.getIdDetailsList().getIdDetails()) {
                KnStatusInfo conflictStatus = checkForAdminAssignmentConflicts(idDetail.getIdDetailsList().getIdDetails(), idNameWithHierarchyNameMap);
                if (null != conflictStatus) {
                    knLogger.info(methodName, "Admin assignment conflict detected. Conflict details: " + conflictStatus);
                    return conflictStatus;
                }
            }
        }

        // Return null if no conflicts are found
        return null;
    }

    /**
     * Recursively checks for admin assignment conflicts within a hierarchy subtree.
     * <p>
     * A conflict exists when an admin user (other than "Department Admin") is assigned to a
     * child hierarchy while already being assigned to one of its ancestor hierarchies.
     * Admins at the same sibling level are allowed to share the same userId.
     * <p>
     * For each node at the current level:
     * <ol>
     *   <li>A local copy of the incoming ancestor map is created (so siblings don't see each other's admins).</li>
     *   <li>The node's admins are checked against the ancestor map for conflicts.</li>
     *   <li>If no conflict, the node's own admins are added to the local copy.</li>
     *   <li>Children are then checked recursively using the updated local copy, ensuring they
     *       are validated against ALL ancestors (grandparent + parent).</li>
     * </ol>
     *
     * @param idDetails                  An array of {@code KnJsonIdDetailsRequest} objects representing the sibling hierarchy nodes.
     * @param idNameWithHierarchyNameMap A map of ancestor admin userId → set of hierarchy names the admin is already assigned to.
     * @return A {@code KnStatusInfo} object containing conflict details if a conflict is detected, otherwise {@code null}.
     */
    private KnStatusInfo checkForAdminAssignmentConflicts(KnJsonIdDetailsRequest[] idDetails, Map<String, Set<String>> idNameWithHierarchyNameMap) {
        final String methodName = "checkForAdminAssignmentConflicts()";
        if (null == idDetails) {
            return null;
        }
        for (KnJsonIdDetailsRequest idDetail : idDetails) {
            // Create a local copy so that this sibling's admins do not pollute the ancestor map
            // of its siblings — only descendants of this node should see its admins.
            Map<String, Set<String>> localIdNameWithHierarchyNameMap = new ConcurrentHashMap<>(idNameWithHierarchyNameMap);
            List<KnJsonAdminDTO> admins = idDetail.getAdmins();
            if (null != admins) {
                KnStatusInfo conflictStatus = null;
                for (KnJsonAdminDTO admin : admins) {
                    String userId = admin.getUserId();
                    String role = admin.getRole();
                    knLogger.info(methodName, "Checking admin assignment for userId: ", userId, " with role: ", role, " on hierarchy: ", idDetail.getIdName());
                    if (null != role && !role.trim().isEmpty()) {
                        String roleNorm = role.trim();
                        if (roleNorm.equalsIgnoreCase("Department Admin")) {
                            knLogger.info(methodName, "Skipping validation for userId: ", userId, " on hierarchy: ", idDetail.getIdName(), " because role is Department Admin");
                            continue;
                        }
                    }
                    Set<String> hierarchyNames = idNameWithHierarchyNameMap.get(userId);
                    knLogger.info(methodName, "UserId: ", userId, " is assigned to hierarchies: ", hierarchyNames);
                    if (null == hierarchyNames || hierarchyNames.isEmpty()) {
                        continue;
                    }
                    conflictStatus = getKnStatusInfo(idDetail, hierarchyNames, userId);
                }
                if (null == conflictStatus) {
                    // Add this node's admins to the local map so its own descendants can be validated against them
                    extractIdNameWithHierarchyName(admins, localIdNameWithHierarchyNameMap, idDetail.getIdName());
                    knLogger.info(methodName, "No conflict detected for hierarchy: ", idDetail.getIdName(), ". Updated ancestor map: ", localIdNameWithHierarchyNameMap);
                } else {
                    return conflictStatus;
                }
            }
            if (null != idDetail.getIdDetailsList() && null != idDetail.getIdDetailsList().getIdDetails()) {
                // Pass localIdNameWithHierarchyNameMap so children are validated against ALL ancestors
                // (grandparent admins + this node's admins), not just grandparent admins.
                KnStatusInfo conflictStatus = checkForAdminAssignmentConflicts(idDetail.getIdDetailsList().getIdDetails(), localIdNameWithHierarchyNameMap);
                knLogger.debug(methodName, "Admin validation conflict status for child hierarchies :: ", conflictStatus);
                if (conflictStatus != null) {
                    return conflictStatus;
                }
            }
        }
        return null;
    }

    /**
     * Constructs a `KnStatusInfo` object to represent a conflict in admin assignments.
     * <p>
     * This method is used to generate a detailed conflict status when an admin user is assigned
     * to both a parent and child hierarchy simultaneously. It includes the conflicting user ID,
     * the hierarchy name, and additional information about the conflict.
     *
     * @param idDetail       The hierarchy details where the conflict occurred.
     * @param hierarchyNames A set of hierarchy names the admin user is already assigned to.
     * @param userId         The ID of the admin user causing the conflict.
     * @return A `KnStatusInfo` object containing the conflict details.
     */
    private static @NotNull KnStatusInfo getKnStatusInfo(KnJsonIdDetailsRequest idDetail, Set<String> hierarchyNames, String userId) {
        KnStatusInfo conflictStatus = new KnStatusInfo();
        String parentHierarchyName = new ArrayList<>(hierarchyNames).getFirst();
        conflictStatus.setCode("27418");
        conflictStatus.setMessage("Admin user '" + userId + "' cannot be assigned to hierarchy '" + idDetail.getIdName() + "', '" + userId + "' already assigned to a parent Org: '"
                + parentHierarchyName + "'. Please remove the admin assignment from the parent hierarchy before assigning to the child hierarchy.");
        Map<String, Object> details = new HashMap<>();
        details.put("conflictingUserId", userId);
        details.put("conflictingHierarchy", idDetail.getIdName());
        conflictStatus.setAdditionalInfo(details);
        return conflictStatus;
    }

    /**
     * Extracts a mapping of admin user IDs to their associated hierarchy names.
     * <p>
     * This method processes an array of hierarchy details and populates a map where the key is the admin user ID
     * and the value is a set of hierarchy names the admin is associated with. It recursively traverses the hierarchy
     * tree to include all nested hierarchies.
     *
     * @param admins                  An array of `KnJsonIdDetailsRequest` objects representing the hierarchy details.
     * @param idNameWithHierarchyNameMap A map where the key is the admin user ID and the value is a set of hierarchy names.
     *                                   This map is populated with the extracted data.
     */
    private void extractIdNameWithHierarchyName(List<KnJsonAdminDTO> admins, Map<String, Set<String>> idNameWithHierarchyNameMap,String idName) {
        final String methodName = "extractIdNameWithHierarchyName()";
        knLogger.info(methodName, "Entering method to extract admin to hierarchy mapping from idDetails");
        if (null == admins) {
            return;
        }
        knLogger.debug(methodName, "Extracting admin to hierarchy mapping from idDetails: ", admins);
        for (KnJsonAdminDTO adminDTO : admins) {
            String userId = adminDTO.getUserId();
            if (null != idNameWithHierarchyNameMap) {
                idNameWithHierarchyNameMap.computeIfAbsent(userId, k -> new HashSet<>()).add(idName);
            }
        }
    }
}
