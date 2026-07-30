package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import java.util.List;

public class SetEntityReq {
    private String id;
    private int eType;
    private String eName;
    private String emailId;
    private String entityUrl;
    private List<String> parent;
    private List<String> adminList;
    private List<String> managerList;
    private List<String> editorList;
    private List<String> viewList;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int geteType() {
        return eType;
    }

    public void seteType(int eType) {
        this.eType = eType;
    }

    public String geteName() {
        return eName;
    }

    public void seteName(String eName) {
        this.eName = eName;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getEntityUrl() {
        return entityUrl;
    }

    public void setEntityUrl(String entityUrl) {
        this.entityUrl = entityUrl;
    }

    public List<String> getParent() {
        return parent;
    }

    public void setParent(List<String> parent) {
        this.parent = parent;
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

    public List<String> getViewList() {
        return viewList;
    }

    public void setViewList(List<String> viewList) {
        this.viewList = viewList;
    }

    @Override
    public String toString() {
        return "SetEntityReq{" +
                "id='" + id + '\'' +
                ", eType=" + eType +
                ", eName='" + eName + '\'' +
                ", emailId='" + emailId + '\'' +
                ", entityUrl='" + entityUrl + '\'' +
                ", parent=" + parent +
                ", adminList=" + adminList +
                ", managerList=" + managerList +
                ", editorList=" + editorList +
                ", viewList=" + viewList +
                '}';
    }
}
