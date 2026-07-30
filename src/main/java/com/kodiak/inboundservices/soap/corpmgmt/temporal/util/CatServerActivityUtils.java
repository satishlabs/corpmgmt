/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.util;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * CAT server activity constants and utilities.
 *
 * Error code classification (mirrors subsmgmt CatUploadActivityUtils):
 * - PERMANENT: non-retryable, Temporal will not retry
 * - TRANSIENT: retryable, Temporal will retry up to maxAttempts
 */
public final class CatServerActivityUtils {

    private CatServerActivityUtils() {}

    private enum ErrorTypes {
        PERMANENT, TRANSIENT
    }

    public enum ErrorCodes {
        MISSING_REQUIRED_FIELDS("26502", ErrorTypes.PERMANENT),
        SERVER_DATABASE_CONNECTIVITY_ERROR("26501", ErrorTypes.TRANSIENT),
        INTERNAL_SERVER_ERROR("24001", ErrorTypes.TRANSIENT);

        private final String code;
        private final ErrorTypes errorType;

        ErrorCodes(String code, ErrorTypes errorType) {
            this.code = code;
            this.errorType = errorType;
        }

        public String getCode() {
            return code;
        }

        public static List<String> getPermanentErrorCodes() {
            return Arrays.stream(ErrorCodes.values())
                    .filter(e -> e.errorType == ErrorTypes.PERMANENT)
                    .map(ErrorCodes::getCode)
                    .collect(Collectors.toList());
        }

        public static List<String> getTransientErrorCodes() {
            return Arrays.stream(ErrorCodes.values())
                    .filter(e -> e.errorType == ErrorTypes.TRANSIENT)
                    .map(ErrorCodes::getCode)
                    .collect(Collectors.toList());
        }
    }
}
