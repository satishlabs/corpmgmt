/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.model;

import java.util.Set;

/**
 * Centralized error codes used for Temporal activity classification in corpmgmt.
 *
 * <p>The hierarchy flows do not currently expose as rich a response-code taxonomy as subsmgmt,
 * so this model combines:</p>
 * <ul>
 *   <li>Known permanent business/data response codes seen in hierarchy/subscriber validation paths</li>
 *   <li>Generic transient infrastructure response codes</li>
 *   <li>Activity-local classification codes used by the Temporal XDM activity</li>
 *   <li>Message keyword fallback for infrastructure/transient failures</li>
 * </ul>
 */
public final class ErrorCodes {

    private ErrorCodes() {
    }

    // =====================================================================
    // Activity-local classification codes
    // =====================================================================

    public static final String XDM_TRANSIENT_ERROR = "XDM_TRANSIENT_ERROR";
    public static final String XDM_PERMANENT_ERROR = "XDM_PERMANENT_ERROR";
    public static final String XDM_TIMEOUT = "XDM_TIMEOUT";
    public static final String MSG_FRAMEWORK_ERROR = "MSG_FRAMEWORK_ERROR";
    public static final String XDM_CONFIG_ERROR = "XDM_CONFIG_ERROR";
    public static final String INVALID_PAYLOAD_TYPE = "INVALID_PAYLOAD_TYPE";
    public static final String UNKNOWN_MSG_STATUS = "UNKNOWN_MSG_STATUS";
    public static final String INFRA_ERROR = "INFRA_ERROR";
    public static final String UNCLASSIFIED_ERROR = "UNCLASSIFIED_ERROR";

    // =====================================================================
    // Permanent response codes - validation/business/data failures
    // =====================================================================

    public static final String SERVER_CONFIGURATION_FAILURE = "BOEntity.KNEC-CM10510";
    public static final String INVALID_HIERARCHY_REQUEST = "BOENTITY.KNEC-SP13371";
    public static final String SUBSCRIBER_INFO_NOT_FOUND = "BOEntity.KNEC-SP10301";
    public static final String ROW_NOT_FOUND = "DAO.KNEC-CM10202";
    public static final String CORP_PROFILE_NOT_FOUND = "BOENTITY.KNEC-SP13381";

    // =====================================================================
    // Transient response codes - infrastructure/connectivity/catch-all
    // =====================================================================

    public static final String ERROR_CODE_INTERNAL_ERROR = "Validator.KNEC-BOPS13802";

    public static final Set<String> PERMANENT_ERROR_CODES = Set.of(
            SERVER_CONFIGURATION_FAILURE,
            INVALID_HIERARCHY_REQUEST,
            SUBSCRIBER_INFO_NOT_FOUND,
            ROW_NOT_FOUND,
            CORP_PROFILE_NOT_FOUND
    );

    public static final Set<String> TRANSIENT_ERROR_CODES = Set.of(
            ERROR_CODE_INTERNAL_ERROR
    );

    public static final Set<String> ACTIVITY_TRANSIENT_CODES = Set.of(
            XDM_TRANSIENT_ERROR,
            XDM_TIMEOUT,
            MSG_FRAMEWORK_ERROR,
            XDM_CONFIG_ERROR,
            UNKNOWN_MSG_STATUS,
            INFRA_ERROR,
            UNCLASSIFIED_ERROR
    );

    public static final Set<String> ACTIVITY_PERMANENT_CODES = Set.of(
            XDM_PERMANENT_ERROR,
            INVALID_PAYLOAD_TYPE
    );

    public static final Set<String> TRANSIENT_MESSAGE_KEYWORDS = Set.of(
            "timeout",
            "timed out",
            "connection refused",
            "connection reset",
            "connection closed",
            "broken pipe",
            "socket",
            "deadlock",
            "lock wait",
            "database",
            "db connection",
            "unavailable",
            "service unavailable",
            "cannot acquire",
            "pool exhausted",
            "too many connections",
            "communications link failure",
            "no route to host",
            "network is unreachable",
            "connect timed out"
    );
}
