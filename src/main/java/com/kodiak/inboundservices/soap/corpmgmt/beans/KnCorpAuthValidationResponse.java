/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans;

public class KnCorpAuthValidationResponse {
    public static final String STATUS_SUCCESS = "00000";
    public static final String INVALID_TOKEN = "402";

    private String status;
    private String statusMessage;
    private String userId;

    public static KnCorpAuthValidationResponse success(String userId) {
        KnCorpAuthValidationResponse response = new KnCorpAuthValidationResponse();
        response.setStatus(STATUS_SUCCESS);
        response.setStatusMessage("Authentication successful");
        response.setUserId(userId);
        return response;
    }

    public static KnCorpAuthValidationResponse failure(String status, String message) {
        KnCorpAuthValidationResponse response = new KnCorpAuthValidationResponse();
        response.setStatus(status);
        response.setStatusMessage(message);
        response.setUserId(null);
        return response;
    }

    public boolean isSuccess() {
        return STATUS_SUCCESS.equals(status);
    }

    public boolean isFailure() {
        return !isSuccess();
    }

    // Getters and Setters

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "KnCorpAuthValidationResponse{" +
                "status='" + status + '\'' +
                ", statusMessage='" + statusMessage + '\'' +
                ", userId='" + userId + '\'' +
                '}';
    }

}
