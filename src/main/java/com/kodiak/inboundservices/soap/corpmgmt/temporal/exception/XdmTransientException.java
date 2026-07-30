/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.exception;

/**
 * Exception thrown when XDM encounters a transient (retryable) error.
 * These errors WILL be retried by Temporal according to the retry policy.
 *
 * Examples:
 * - Network timeouts
 * - Temporary service unavailability
 * - RabbitMQ connection issues
 */
public class XdmTransientException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private final String errorCode;

    public XdmTransientException(String message) {
        super(message);
        this.errorCode = "XDM_TRANSIENT_ERROR";
    }

    public XdmTransientException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public XdmTransientException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "XDM_TRANSIENT_ERROR";
    }

    public XdmTransientException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}

