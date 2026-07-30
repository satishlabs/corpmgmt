/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.authZService.util.KnAuthServiceConstants;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkReq;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkResp;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnResouceInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSubOperationInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntity;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntityAccessInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnParent;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntityAccessInfo;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnEntity;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnParent;


import java.util.ArrayList;
import java.util.List;

import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.http.HttpHeaders;

import java.util.List;
import java.util.Map;

import static com.kodiak.common.resources.KnConstants.CAT_ACCESS_TOKEN;

public class KnAuthZPopulateReqUtil {

    KnLogger knlogger = KnLogger.getLogger(KnAuthZPopulateReqUtil.class);

    public KnAuthSdkReq populateCheckPermissionReq(String userId, String corpId, int resourceType, String resourceId, int operationType, List<KnSubOperationInfo> subOperationInfoList) {
        final String methodName = "populateCheckPermissionReq";
        KnAuthSdkReq knAuthSdkReq = new KnAuthSdkReq();
        List<KnResouceInfo> knResouceInfoList = new ArrayList<>();
        KnResouceInfo knResouceInfo = new KnResouceInfo();
        knResouceInfo.setOperationType(operationType);
        knResouceInfo.setResourceType(resourceType);
        if (resourceId != null && !resourceId.isEmpty()) {
            knResouceInfo.setResourceId(resourceId);
        }
        if (subOperationInfoList != null && !subOperationInfoList.isEmpty()) {
            knResouceInfo.setSubOperationList(subOperationInfoList);
        } else {
            knlogger.warn("SubOperationInfoList is null or empty for resourceId: {} in method: {}", resourceId, methodName);
        }
        if (userId != null && !userId.isEmpty()) {
            knAuthSdkReq.setUserId(userId);
        } else {
            knlogger.warn("UserId is null or empty in method: {}", methodName);
        }
        if (corpId != null && !corpId.isEmpty()) {

            knAuthSdkReq.setCorpId(corpId);
        } else {
            knlogger.warn("CorpId is null or empty in method: {}", methodName);
        }
        knResouceInfoList.add(knResouceInfo);
        knAuthSdkReq.setResouceList(knResouceInfoList);
        return knAuthSdkReq;
    }

    public KnResouceInfo populateKnResouceInfoReq(int resourceType, int operationType, String resourceId, List<KnSubOperationInfo> subOperationInfoList) {
        final String methodName = "populateKnResouceInfoReq";
        KnResouceInfo knResouceInfo = new KnResouceInfo();

        knResouceInfo.setResourceType(resourceType);
        knResouceInfo.setOperationType(operationType);

        if (resourceId != null && !resourceId.isEmpty()) {
            knResouceInfo.setResourceId(resourceId);
        } else {
            knlogger.warn("ResourceId is null or empty in method: {}", methodName);
        }

        if (subOperationInfoList != null && !subOperationInfoList.isEmpty()) {
            knResouceInfo.setSubOperationList(subOperationInfoList);
        } else {
            knlogger.warn("SubOperationInfoList is null or empty for resourceId: {} in method: {}", resourceId, methodName);
        }

        return knResouceInfo;
    }

    public KnAuthSdkReq populateCheckBulkPermissionReq(String userId, String corpId, List<KnResouceInfo> resourceInfoList) {
        final String methodName = "populateCheckBulkPermissionReq";
        KnAuthSdkReq knAuthSdkReq = new KnAuthSdkReq();

        if (userId != null && !userId.isEmpty()) {
            knAuthSdkReq.setUserId(userId);
        } else {
            knlogger.warn("UserId is null or empty in method: {}", methodName);
        }

        if (corpId != null && !corpId.isEmpty()) {
            knAuthSdkReq.setCorpId(corpId);
        } else {
            knlogger.warn("CorpId is null or empty in method: {}", methodName);
        }

        if (resourceInfoList != null && !resourceInfoList.isEmpty()) {
            knAuthSdkReq.setResouceList(resourceInfoList);
        } else {
            knlogger.warn("ResourceInfoList is null or empty in method: {}", methodName);
        }

        // EntityAccessInfoList is intentionally left as null
        knAuthSdkReq.setEntityAccessInfoList(null);

        return knAuthSdkReq;
    }


    public KnAuthSdkReq populateGetEntityReq(String userId, String corpId, String operationName) {
        KnAuthSdkReq getEntityReq = new KnAuthSdkReq();
        getEntityReq.setCorpId(corpId);
        List<KnResouceInfo> requestResourceList = new ArrayList<>();
        KnResouceInfo resourceInfo = new KnResouceInfo();
        resourceInfo.setResourceType(KnAuthServiceConstants.Entity_Type.CORPSOAPMGMT.value());
        requestResourceList.add(resourceInfo);
        getEntityReq.setResouceList(requestResourceList);
        return getEntityReq;
    }

    public String extractAuthorizedResourceId(KnAuthSdkResp entityListResp) {
        String authorizedResourceId = null;

        if (entityListResp != null && entityListResp.getResouceInfoList() != null
                && !entityListResp.getResouceInfoList().isEmpty()) {
            KnResouceInfo resInfo = entityListResp.getResouceInfoList().get(0);
            if (resInfo.getSubOperationList() != null && !resInfo.getSubOperationList().isEmpty()) {
                KnSubOperationInfo subOpInfo = resInfo.getSubOperationList().get(0);
                if (subOpInfo.getEntityList() != null && !subOpInfo.getEntityList().isEmpty()) {
                    // Get the first resource ID from the entity list
                    authorizedResourceId = subOpInfo.getEntityList().get(0);
                }
            }
        }

        return authorizedResourceId;
    }

    public KnSubOperationInfo populateSubOperationInfoList(int subOperationType, List<String> entityList) {
        KnSubOperationInfo knSubOperationInfo = new KnSubOperationInfo();
        if (entityList != null && !entityList.isEmpty()) {
            knSubOperationInfo.setEntityList(entityList);
        } else knlogger.warn("Entity list is null or empty for subOperationType: {}", subOperationType);
        knSubOperationInfo.setSubOperationType(subOperationType);
        return knSubOperationInfo;
    }

    public KnEntityAccessInfo populateKnEntityAccessInfoReq(String userRoleId, String resourceId, Integer resourceType, Integer parentType, String parentId, List<String> adminList) {
        final String methodName = "populateKnEntityAccessInfoReq";
        KnEntityAccessInfo knEntityAccessInfo = new KnEntityAccessInfo();

        // Set userRoleId
        if (userRoleId != null && !userRoleId.isEmpty()) {
            knEntityAccessInfo.setUserRoleId(userRoleId);
        }

        // Create and populate KnEntity
        KnEntity knEntity = new KnEntity();
        knEntity.setEType(resourceType);
        knEntity.setId(resourceId);
        knEntityAccessInfo.setEntity(knEntity);


        // Add parent relationship if provided
        if (parentType != null && parentId != null) {
            KnParent parent = new KnParent();
            parent.setParentEntityType(parentType);
            parent.setParentEntityId(parentId);

            List<KnParent> addedParentList = new ArrayList<>();
            addedParentList.add(parent);
            knEntityAccessInfo.setAddedParentList(addedParentList);

            knlogger.info(methodName, "Added parent relationship - parentType: {}, parentId: {}",
                    parentType, parentId);
        }

        if(adminList != null && !adminList.isEmpty()) {
            knEntityAccessInfo.setAdminList(adminList);
            knlogger.info(methodName, "Added admin list with {} entries", adminList.size());
        }

        return knEntityAccessInfo;
    }
    /**
     * Populate setEntityList request for AuthZ service - SINGLE RESOURCE.
     * Creates request with EntityAccessInfo structure
     * Supports parent-child relationships (e.g., Group under Hierarchy, Subscriber under Corporate).
     *
     * @param corpId           Corporation ID
     * @param resourceType     Resource type (e.g., TALKGROUP, PTT_SUBSCRIBER, SUBLIST, OSM)
     * @param resourceId       Formatted resource ID (e.g., "G_5.12345" for group, MDN for subscriber)
     * @param parentType Parent entity type (e.g., HIERARCHY, CORPORATE) - pass null if no parent
     * @param parentId   Parent entity ID - pass null if no parent
     * @return KnAuthSdkReq object ready for authZClientUtil.setEntityList()
     *
     * @example Without parent:
     *   populateSetEntityListReq("5", TALKGROUP, "G_5.12345", null, null)
     *
     * @example With hierarchy parent:
     *   populateSetEntityListReq("5", TALKGROUP, "G_5.12345", HIERARCHY, "H_5.abc123")
     */
    public KnAuthSdkReq populateSetEntityListReq(String corpId, int resourceType, String resourceId,
                                                   Integer parentType, String parentId, String userRoleId,List<String> adminList) {
        final String methodName = "populateSetEntityListReq";
        knlogger.info(methodName, "Creating setEntityList request - corpId: {}, resourceType: {}, resourceId: {}, parentType: {}, parentId: {}",
                corpId, resourceType, resourceId, parentType, parentId);

        // Create base request
        KnAuthSdkReq setEntityListReq = new KnAuthSdkReq();
        setEntityListReq.setCorpId(corpId);

        KnEntityAccessInfo entityAccessInfo = new KnEntityAccessInfo();

        if(userRoleId != null && !userRoleId.isEmpty()) {
            entityAccessInfo.setUserRoleId(userRoleId);
        }

        // Create Entity
        KnEntity entity = new KnEntity();
        entity.setId(resourceId);
        entity.setEType(resourceType);
        entityAccessInfo.setEntity(entity);

        // Add parent relationship if provided
        if (parentType != null && parentId != null) {
            KnParent parent = new KnParent();
            parent.setParentEntityType(parentType);
            parent.setParentEntityId(parentId);

            List<KnParent> addedParentList = new ArrayList<>();
            addedParentList.add(parent);
            entityAccessInfo.setAddedParentList(addedParentList);

            knlogger.info(methodName, "Added parent relationship - parentType: {}, parentId: {}",
                    parentType, parentId);
        }

        if(adminList != null && !adminList.isEmpty()) {
            entityAccessInfo.setAdminList(adminList);
            knlogger.info(methodName, "Added admin list with {} entries", adminList.size());
        }

        // Set entity list
        List<KnEntityAccessInfo> entityAccessInfoList = new ArrayList<>();
        entityAccessInfoList.add(entityAccessInfo);
        setEntityListReq.setEntityAccessInfoList(entityAccessInfoList);

        knlogger.info(methodName, "setEntityList request created successfully");
        return setEntityListReq;
    }

    public KnAuthSdkReq populateSetEntityListReq(String corpId, int resourceType, String resourceId,
                                                 List<KnParent> addedParentList, String userRoleId,List<String> adminList) {
        final String methodName = "populateSetEntityListReq";
        knlogger.info(methodName, "Creating setEntityList request - corpId: {}, resourceType: {}, resourceId: {}, parentType: {}, parentId: {}",
                corpId, resourceType, resourceId);

        // Create base request
        KnAuthSdkReq setEntityListReq = new KnAuthSdkReq();
        setEntityListReq.setCorpId(corpId);

        KnEntityAccessInfo entityAccessInfo = new KnEntityAccessInfo();

        if(userRoleId != null && !userRoleId.isEmpty()) {
            entityAccessInfo.setUserRoleId(userRoleId);
        }

        // Create Entity
        KnEntity entity = new KnEntity();
        entity.setId(resourceId);
        entity.setEType(resourceType);
        entityAccessInfo.setEntity(entity);

        // Add parent relationship if provided
        if (addedParentList != null && addedParentList.size() > 0) {
            entityAccessInfo.setAddedParentList(addedParentList);
            knlogger.info(methodName, "Added parent relationship - parentType: {}, parentId: {}",
                    addedParentList.size());
        }

        if(adminList != null && !adminList.isEmpty()) {
            entityAccessInfo.setAdminList(adminList);
            knlogger.info(methodName, "Added admin list with {} entries", adminList.size());
        }

        // Set entity list
        List<KnEntityAccessInfo> entityAccessInfoList = new ArrayList<>();
        entityAccessInfoList.add(entityAccessInfo);
        setEntityListReq.setEntityAccessInfoList(entityAccessInfoList);

        knlogger.info(methodName, "setEntityList request created successfully");
        return setEntityListReq;
    }

    public KnAuthSdkReq populateBulkSetEntityListReq(String corpId, List<KnEntityAccessInfo> entityAccessInfoList) {
        final String methodName = "populateBulkSetEntityListReq";
        knlogger.debug(methodName, "Creating bulk setEntityList request - corpId: {}, number of resources: {}",
                corpId, (entityAccessInfoList != null) ? entityAccessInfoList.size() : 0);

        // Create base request
        KnAuthSdkReq setEntityListReq = new KnAuthSdkReq();
        setEntityListReq.setCorpId(corpId);

        if(entityAccessInfoList != null && !entityAccessInfoList.isEmpty()) {
            setEntityListReq.setEntityAccessInfoList(entityAccessInfoList);
        }

        knlogger.debug(methodName, "Bulk setEntityList request created with {} entities", entityAccessInfoList.size());
        return setEntityListReq;
    }
    public KnAuthSdkReq populateDeleteEntityReq(String corpId, String osmIdList) {
        KnAuthZPopulateReqUtil authZPopulateReqUtil1 = new KnAuthZPopulateReqUtil();
        osmIdList = String.valueOf(KnAuthServiceConstants.Entity_Type.OSM.value()).concat("_").concat(corpId).concat("_").concat(osmIdList);
        return authZPopulateReqUtil1.populateCheckPermissionReq(null, corpId, KnAuthServiceConstants.Entity_Type.OSM.value(), osmIdList, KnAuthServiceConstants.Operation_Type.DELETE.value(), null);
    }

    public HttpHeaders populateAuthZHeaders(Map<String ,String> headerMap) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", headerMap.get(CAT_ACCESS_TOKEN));
        headers.set("x-request-id", headerMap.get("x-request-id"));
        headers.set("x-correlation-id", headerMap.get("x-correlation-id"));
        return headers;
    }

    public KnAuthSdkReq populateDeleteEntityReq(String userId, String corpId, int resourceType, String resourceId, int operationType, List<KnSubOperationInfo> subOperationInfoList) {
        final String methodName = "populateCheckPermissionReq";
        KnAuthSdkReq knAuthSdkReq = new KnAuthSdkReq();
        List<KnResouceInfo> knResouceInfoList = new ArrayList<>();
        KnResouceInfo knResouceInfo = new KnResouceInfo();
        knResouceInfo.setOperationType(operationType);
        knResouceInfo.setResourceType(resourceType);
        if (resourceId != null && !resourceId.isEmpty()) {
            knResouceInfo.setResourceId(resourceId);
        }
        if (subOperationInfoList != null && !subOperationInfoList.isEmpty()) {
            knResouceInfo.setSubOperationList(subOperationInfoList);
        } else {
            knlogger.warn("SubOperationInfoList is null or empty for resourceId: {} in method: {}", resourceId, methodName);
        }
        if (userId != null && !userId.isEmpty()) {
            knAuthSdkReq.setUserId(userId);
        } else {
            knlogger.warn("UserId is null or empty in method: {}", methodName);
        }
        if (corpId != null && !corpId.isEmpty()) {

            knAuthSdkReq.setCorpId(corpId);
        } else {
            knlogger.warn("CorpId is null or empty in method: {}", methodName);
        }
        knResouceInfoList.add(knResouceInfo);
        knAuthSdkReq.setResouceList(knResouceInfoList);
        return knAuthSdkReq;
    }
}