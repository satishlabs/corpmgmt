/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

public class KnEntity {
    private String id;
    private Integer eType;
    private String name;
    private String emailId;
    private String entityURL;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getEType() {
        return eType;
    }

    public void setEType(Integer eType) {
        this.eType = eType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getEntityURL() {
        return entityURL;
    }

    public void setEntityURL(String entityURL) {
        this.entityURL = entityURL;
    }

    @Override
    public String toString() {
        return "KnEntity{" +
                "id='" + id + '\'' +
                ", eType=" + eType +
                ", name='" + name + '\'' +
                ", emailId='" + emailId + '\'' +
                ", entityURL='" + entityURL + '\'' +
                '}';
    }
}
