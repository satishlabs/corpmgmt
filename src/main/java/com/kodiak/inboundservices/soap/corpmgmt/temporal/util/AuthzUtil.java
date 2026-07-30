/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.util;

import com.kodiak.authZService.model.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAdminDTO;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetails;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetailsList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;



/**
 * Utility class for building DTOs used by Temporal activities.
 *
 * <p>Centralises all request/response object construction so that activity
 * implementations stay lean and the DTO-building logic can be unit-tested
 * independently.</p>

 */
@Component
public final class AuthzUtil {

    private static final Logger logger = LoggerFactory.getLogger(AuthzUtil.class);

    private AuthzUtil() {
        // Utility class — no instances
    }
    public void extractIdKeyNameMapping(KnJsonIdDetailsList idDetailsList,
                                         Map<String, String> idKeyNameIdMap) {
        final String methodName = "extractIdKeyNameMapping()";

        try {
            if (idDetailsList == null || idDetailsList.getIdDetails() == null) {
                logger.warn("[AuthzUtil] {} - idDetailsList or idDetails array is null", methodName);
                return;
            }

            KnJsonIdDetails[] idDetailsArray = idDetailsList.getIdDetails();
            for (KnJsonIdDetails idDetail : idDetailsArray) {
                extractIdKeyFromIdDetail(idDetail, idKeyNameIdMap);
            }

            logger.info("[AuthzUtil] {} - Extracted {} idKey-name mappings", methodName, idKeyNameIdMap.size());

        } catch (Exception e) {
            logger.error("[AuthzUtil] {} - Error extracting idKey mapping from response", methodName, e);
        }
    }

    public void extractIdKeyFromIdDetail(KnJsonIdDetails idDetail,
                                          Map<String, String> idKeyNameIdMap) {
        final String methodName = "extractIdKeyFromIdDetail()";
        try {
            if (idDetail == null) {
                return;
            }

            if (idDetail.getIdKey() != null && idDetail.getIdName() != null) {
                idKeyNameIdMap.put(idDetail.getIdName(), idDetail.getIdKey());
                logger.debug("[AuthzUtil] {} - Mapped idName={} -> idKey={}", methodName, idDetail.getIdName(), idDetail.getIdKey());
            }
            // Recursively process children
            if (idDetail.getIdDetailsList() != null && idDetail.getIdDetailsList().getIdDetails() != null) {
                KnJsonIdDetails[] childrenArray = idDetail.getIdDetailsList().getIdDetails();
                for (KnJsonIdDetails child : childrenArray) {
                    extractIdKeyFromIdDetail(child, idKeyNameIdMap);
                }
            }
        } catch (Exception e) {
            logger.error("[AuthzUtil] {} - Error extracting idKey from idDetail: {}",
                    methodName, (idDetail != null ? idDetail.getIdName() : "null"), e);
        }


    }

    private static final int ENTITY_TYPE_AGENCY    = 81;
    private static final int ENTITY_TYPE_HIERARCHY = 108;

    public SetEntityListReq formAuthzRequest(KnJsonIdDetailsList idDetailsListDTO, Map<String, String> idKeyNameIdMap, String corpId) {
        final String methodName = "formAuthzRequest()";
        try {
            if (idDetailsListDTO == null || idDetailsListDTO.getIdDetails() == null) {
                logger.warn("[AuthzUtil] {} - idDetailsListDTO or idDetails is null", methodName);
                return null;
            }

            SetEntityListReq setEntityListReq = new SetEntityListReq();

            // Set TransactionInfo
            TransactionInfo authTransactionInfo = new TransactionInfo();
            authTransactionInfo.setApplicationId("1");
            authTransactionInfo.setTransactionId(String.valueOf(System.currentTimeMillis()));
            authTransactionInfo.setProtocolVersion(null);
            authTransactionInfo.setServiceType(565);
            setEntityListReq.setTransactionInfo(authTransactionInfo);

            // Set AgencyInfo
            AgencyInfo agencyInfo = new AgencyInfo();
            agencyInfo.setCorpId(corpId);
            agencyInfo.setCorpName(null);
            setEntityListReq.setAgencyInfo(agencyInfo);

            // Set EntityAccessInfoList
            EntityAccessInfoList entityAccessInfoList = new EntityAccessInfoList();

            // Process the tree structure - top-level nodes are root nodes (parent = agency/corp)
            KnJsonIdDetails[] idDetailsArray = idDetailsListDTO.getIdDetails();
            for (KnJsonIdDetails idDetail : idDetailsArray) {
                processIdDetailsRecursively(idDetail, null, corpId, entityAccessInfoList, idKeyNameIdMap);
            }

            setEntityListReq.setEntityAccessInfoList(entityAccessInfoList);

            logger.info("[AuthzUtil] {} - Successfully formed authz request with {} entities for corpId={}",
                    methodName, entityAccessInfoList.size(), corpId);
            return setEntityListReq;

        } catch (Exception e) {
            logger.error("[AuthzUtil] {} - Error forming authz request for corpId={}", methodName, corpId, e);
            return null;
        }
    }

    /**
     * Recursively processes the hierarchy tree and populates the EntityAccessInfoList.
     *
     * @param idDetail             current node being processed
     * @param parentHierarchyId    server-assigned idKey of the parent node; null when current node is a root node
     * @param corpId               corpId — used as entity.id for root node (eType 81) and as parentEntityId for root's parent
     * @param entityAccessInfoList the list being built
     * @param idKeyNameIdMap       idName → server-assigned idKey (from the XDM response)
     */
    public void processIdDetailsRecursively(KnJsonIdDetails idDetail, String parentHierarchyId,
                                             String corpId, EntityAccessInfoList entityAccessInfoList,
                                             Map<String, String> idKeyNameIdMap) {
        final String methodName = "processIdDetailsRecursively()";

        try {
            if (idDetail == null) {
                return;
            }

            // Look up the server-assigned idKey for this node from the response map
            String serverIdKey = idKeyNameIdMap.get(idDetail.getIdName());

            // --- Entity ---
            Entity entity = new Entity();
            // Every node in the tree is a hierarchy entity (eType 108).
            // The root node's parent is the agency (eType 81, corpId),
            // but the root node itself is still a hierarchy entity.
            entity.setId(serverIdKey);
            entity.setEType(ENTITY_TYPE_HIERARCHY);
            entity.setName(idDetail.getIdName());

            // --- addedParentList ---
            Parent parent = new Parent();
            if (parentHierarchyId == null) {
                // Root node: parent is the agency (corp)
                parent.setParentEntityType(ENTITY_TYPE_AGENCY);
                parent.setParentEntityId(corpId);
            } else {
                // Child node: parent is the hierarchy node above
                parent.setParentEntityType(ENTITY_TYPE_HIERARCHY);
                parent.setParentEntityId(parentHierarchyId);
            }

            logger.info("[AuthzUtil] {} - Entity: id={}, name={}, eType={} | Parent: parentEntityId={}, parentEntityType={}",
                    methodName, entity.getId(), entity.getName(), entity.getEType(),
                    parent.getParentEntityId(), parent.getParentEntityType());

            ParentList addedParentList = new ParentList();
            addedParentList.add(parent);

            // --- EntityAccessInfo ---
            EntityAccessInfo entityAccessInfo = new EntityAccessInfo();
            entityAccessInfo.setEntity(entity);
            entityAccessInfo.setAddedParentList(addedParentList);

            entityAccessInfoList.add(entityAccessInfo);

            // --- Recurse into children ---
            // Pass this node's server-assigned idKey as the parentHierarchyId for children
            if (idDetail.getIdDetailsList() != null && idDetail.getIdDetailsList().getIdDetails() != null) {
                KnJsonIdDetails[] childrenArray = idDetail.getIdDetailsList().getIdDetails();
                for (KnJsonIdDetails child : childrenArray) {
                    processIdDetailsRecursively(child, serverIdKey, corpId, entityAccessInfoList, idKeyNameIdMap);
                }
            }

        } catch (Exception e) {
            logger.error("[AuthzUtil] {} - Error processing idDetail: {}",
                    methodName, (idDetail != null ? idDetail.getIdName() : "null"), e);
        }
    }

    /**
     * Walks the full hierarchy tree and builds a SetUserInfoListReq.
     * One ModifiedUserInfo entry per unique userId across all nodes.
     *
     * Role mapping (case-insensitive):
     *   "Department Admin"   -> deptAdminHierarchies
     *   "Organization Admin" -> orgAdminHierarchies
     *   "Read Only"          -> readOnlyHierarchies
     */
    public SetUserInfoListReq formUserInfoListRequest(KnJsonIdDetailsList idDetailsListDTO, String corpId,
                                                      Map<String, String> idKeyNameIdMap) {
        final String methodName = "formUserInfoListRequest()";
        try {
            if (idDetailsListDTO == null || idDetailsListDTO.getIdDetails() == null) {
                logger.warn("[AuthzUtil] {} - idDetailsListDTO is null, cannot form SetUserInfoListReq", methodName);
                return null;
            }

            // One entry per unique userId — accumulates hierarchies across all nodes
            Map<String, ModifiedUserInfo> userInfoMap = new LinkedHashMap<>();

            for (KnJsonIdDetails idDetail : idDetailsListDTO.getIdDetails()) {
                collectAdminsRecursively(idDetail, userInfoMap, methodName, idKeyNameIdMap);
            }

            if (userInfoMap.isEmpty()) {
                logger.info("[AuthzUtil] {} - No admins found in the hierarchy tree", methodName);
                return null;
            }

            TransactionInfo txnInfo = new TransactionInfo();
            txnInfo.setTransactionId(String.valueOf(System.currentTimeMillis()));
            txnInfo.setApplicationId("1");
            txnInfo.setServiceType(565);
            txnInfo.setProtocolVersion("1.0");

            AgencyInfo agencyInfo = new AgencyInfo();
            agencyInfo.setCorpId(corpId);

            ModifiedUserInfoList modifiedUserInfoList = new ModifiedUserInfoList();
            modifiedUserInfoList.addAll(userInfoMap.values());

            SetUserInfoListReq req = new SetUserInfoListReq();
            req.setTransactionInfo(txnInfo);
            req.setAgencyInfo(agencyInfo);
            req.setModifiedUserInfoList(modifiedUserInfoList);

            logger.info("[AuthzUtil] {} - Formed SetUserInfoListReq with {} user(s) for corpId={}",
                    methodName, modifiedUserInfoList.size(), corpId);
            return req;

        } catch (Exception e) {
            logger.error("[AuthzUtil] {} - Error forming SetUserInfoListReq for corpId={}", methodName, corpId, e);
            return null;
        }
    }

    /**
     * Recursively walks each node in the hierarchy tree.
     * For every admin on a node, adds that node's idKey (as a FolderDetails)
     * into the correct role bucket of that user's ModifiedUserInfo.
     */
    public void collectAdminsRecursively(KnJsonIdDetails idDetail,
                                          Map<String, ModifiedUserInfo> userInfoMap,
                                          String callerMethod,
                                          Map<String, String> idKeyNameIdMap) {
        if (idDetail == null) {
            return;
        }

        // Use the server-assigned idKey from the response map, not the request DTO's idKey
        String hierarchyId   = idKeyNameIdMap.get(idDetail.getIdName());
        String hierarchyName = idDetail.getIdName();

        if (idDetail.getAdmins() != null && !idDetail.getAdmins().isEmpty()) {
            for (KnJsonAdminDTO admin : idDetail.getAdmins()) {
                String userId = admin.getUserId();
                String role   = admin.getRole();

                if (userId == null || role == null) {
                    logger.warn("[AuthzUtil] {} - Skipping admin with null userId or role on hierarchy: {}",
                            callerMethod, hierarchyName);
                    continue;
                }

                // Get-or-create one ModifiedUserInfo per userId
                ModifiedUserInfo userInfo = userInfoMap.computeIfAbsent(userId, id -> {
                    ModifiedUserInfo mu = new ModifiedUserInfo();
                    mu.setUserId(id);
                    mu.setAssignedHierarchies(new ModifiedHierarchies());
                    return mu;
                });

                ModifiedHierarchies accessInfo = userInfo.getAssignedHierarchies();

                String roleNorm = role.trim();
                if (roleNorm.equalsIgnoreCase("Department Admin")) {
                    if (accessInfo.getDeptAdminHierarchies() == null) {
                        accessInfo.setDeptAdminHierarchies(new FolderIdList());
                    }
                    accessInfo.getDeptAdminHierarchies().add(hierarchyId);
                    logger.info("[AuthzUtil] {} - User: {} | Role: Department Admin | HierarchyId: {} | HierarchyName: {}",
                            callerMethod, userId, hierarchyId, hierarchyName);

                } else if (roleNorm.equalsIgnoreCase("Organization Admin")) {
                    if (accessInfo.getOrgAdminHierarchies() == null) {
                        accessInfo.setOrgAdminHierarchies(new FolderIdList());
                    }
                    accessInfo.getOrgAdminHierarchies().add(hierarchyId);
                    logger.info("[AuthzUtil] {} - User: {} | Role: Organization Admin | HierarchyId: {} | HierarchyName: {}",
                            callerMethod, userId, hierarchyId, hierarchyName);

                } else if (roleNorm.equalsIgnoreCase("Read Only")) {
                    if (accessInfo.getReadOnlyHierarchies() == null) {
                        accessInfo.setReadOnlyHierarchies(new FolderIdList());
                    }
                    accessInfo.getReadOnlyHierarchies().add(hierarchyId);
                    logger.info("[AuthzUtil] {} - User: {} | Role: Read Only | HierarchyId: {} | HierarchyName: {}",
                            callerMethod, userId, hierarchyId, hierarchyName);

                } else {
                    logger.warn("[AuthzUtil] {} - Unknown role '{}' for userId: {} on hierarchy: {} - skipping",
                            callerMethod, role, userId, hierarchyName);
                }
            }
        }

        // Recurse into children
        if (idDetail.getIdDetailsList() != null && idDetail.getIdDetailsList().getIdDetails() != null) {
            for (KnJsonIdDetails child : idDetail.getIdDetailsList().getIdDetails()) {
                collectAdminsRecursively(child, userInfoMap, callerMethod, idKeyNameIdMap);
            }
        }
    }



}
