/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

/**
 * Holds the per-entity result returned by the AuthZ setEntityList call.
 * <p>
 * {@code reqStatus} mirrors the AuthZ SDK convention:
 * <ul>
 *   <li>1 – success</li>
 *   <li>0 – failure</li>
 * </ul>
 */
public class KnEntityRespObj {

    private String entityId;
    private int reqStatus;
    private String message;

    public KnEntityRespObj() {
    }

    public KnEntityRespObj(String entityId, int reqStatus, String message) {
        this.entityId = entityId;
        this.reqStatus = reqStatus;
        this.message = message;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    /**
     * Returns 1 for success, 0 for failure – consistent with the AuthZ SDK convention.
     */
    public int getReqStatus() {
        return reqStatus;
    }

    public void setReqStatus(int reqStatus) {
        this.reqStatus = reqStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "KnEntityRespObj{entityId='" + entityId + "', reqStatus=" + reqStatus + ", message='" + message + "'}";
    }
}

