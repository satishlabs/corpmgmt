/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.model;

import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonIdDetailsList;

import java.io.Serializable;

/**
 * A Temporal-safe DTO that carries the XDM Create Hierarchy response
 * data between the XDM activity and the AuthZ activity.
 *
 * <p>This DTO exists because the original {@code KnJsonCorpHierarchyResponse}
 * extends {@code KnStatusInfo} which implements {@code ICorpResponseDTO}.
 * That interface has many overloaded setters (e.g. setGroupMembers, setIdDetailsList)
 * for both XML and JSON bean types, causing Jackson to fail with
 * "Conflicting setter definitions" when Temporal serializes/deserializes the
 * activity return value.</p>
 *
 * <p>Only the fields actually needed by downstream workflow steps are included.</p>
 */
public class CreateHierarchyXdmResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String corpId;
    private KnJsonIdDetailsList idDetailsList;
    private String code;
    private String message;

    public CreateHierarchyXdmResponse() {
        // Default constructor required by Jackson
    }

    public CreateHierarchyXdmResponse(String corpId, KnJsonIdDetailsList idDetailsList, String code, String message) {
        this.corpId = corpId;
        this.idDetailsList = idDetailsList;
        this.code = code;
        this.message = message;
    }

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public KnJsonIdDetailsList getIdDetailsList() {
        return idDetailsList;
    }

    public void setIdDetailsList(KnJsonIdDetailsList idDetailsList) {
        this.idDetailsList = idDetailsList;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "CreateHierarchyXdmResponse{" +
                "corpId='" + corpId + '\'' +
                ", hasIdDetailsList=" + (idDetailsList != null) +
                ", code='" + code + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}

