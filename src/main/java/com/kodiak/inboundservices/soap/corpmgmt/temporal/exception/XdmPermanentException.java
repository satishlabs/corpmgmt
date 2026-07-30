/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.exception;

/**
 * Exception thrown when XDM encounters a permanent (non-retryable) error.
 * These errors will NOT be retried by Temporal.
 *
 * Examples:
 * - Invalid request format
 * - Queue configuration not found
 * - Business logic validation failures
 */
public class XdmPermanentException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private final String errorCode;

    public XdmPermanentException(String message) {
        super(message);
        this.errorCode = "XDM_PERMANENT_ERROR";
    }

    public XdmPermanentException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public XdmPermanentException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "XDM_PERMANENT_ERROR";
    }

    public XdmPermanentException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

