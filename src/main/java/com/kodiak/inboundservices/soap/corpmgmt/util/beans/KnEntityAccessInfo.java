/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import java.util.ArrayList;
import java.util.List;

public class KnEntityAccessInfo {
    private String userRoleId;
    private KnEntity entity;
    private List<KnParent> addedParentList = new ArrayList<>();
    private List<KnParent> removedParentList = new ArrayList<>();
    private List<String> adminList = new ArrayList<>();
    private List<String> managerList = new ArrayList<>();
    private List<String> editorList = new ArrayList<>();
    private List<String> viewerList = new ArrayList<>();
    private List<String> addedAssociatedEntities = new ArrayList<>();
    private List<String> removedAssociatedEntities = new ArrayList<>();


    public String getUserRoleId() {
        return userRoleId;
    }

    public void setUserRoleId(String userRoleId) {
        this.userRoleId = userRoleId;
    }

    public KnEntity getEntity() {
        return entity;
    }

    public void setEntity(KnEntity entity) {
        this.entity = entity;
    }

    public List<KnParent> getAddedParentList() {
        return addedParentList;
    }

    public void setAddedParentList(List<KnParent> addedParentList) {
        this.addedParentList = addedParentList;
    }

    public List<KnParent> getRemovedParentList() {
        return removedParentList;
    }

    public void setRemovedParentList(List<KnParent> removedParentList) {
        this.removedParentList = removedParentList;
    }

    public List<String> getAdminList() {
        return adminList;
    }

    public void setAdminList(List<String> adminList) {
        this.adminList = adminList;
    }

    public List<String> getManagerList() {
        return managerList;
    }

    public void setManagerList(List<String> managerList) {
        this.managerList = managerList;
    }

    public List<String> getEditorList() {
        return editorList;
    }

    public void setEditorList(List<String> editorList) {
        this.editorList = editorList;
    }

    public List<String> getViewerList() {
        return viewerList;
    }

    public void setViewerList(List<String> viewerList) {
        this.viewerList = viewerList;
    }

    public List<String> getRemovedAssociatedEntities() {
        return removedAssociatedEntities;
    }

    public void setRemovedAssociatedEntities(List<String> removedAssociatedEntities) {
        this.removedAssociatedEntities = removedAssociatedEntities;
    }

    public List<String> getAddedAssociatedEntities() {
        return addedAssociatedEntities;
    }

    public void setAddedAssociatedEntities(List<String> addedAssociatedEntities) {
        this.addedAssociatedEntities = addedAssociatedEntities;
    }

    @Override
    public String toString() {
        return "KnEntityAccessInfo{" +
                "userRoleId='" + userRoleId + '\'' +
                ", entity=" + entity +
                ", addedParentList=" + addedParentList +
                ", removedParentList=" + removedParentList +
                ", adminList=" + adminList +
                ", managerList=" + managerList +
                ", editorList=" + editorList +
                ", viewerList=" + viewerList +
                ", addedAssociatedEntities=" + addedAssociatedEntities +
                ", removedAssociatedEntities=" + removedAssociatedEntities +
                '}';
    }
}
