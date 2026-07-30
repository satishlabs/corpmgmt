/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCorpAuthValidationResponse;
import com.kodiak.microservices.platform.common.dto.KnAuthRespone;
import com.kodiak.microservices.platform.common.resources.KnMicroServiceConstants;
import com.kodiak.microservices.platform.common.util.KnkeycloakAuth;
import com.kodiak.microservices.platform.logger.KnLogger;

import java.util.Map;

public class KnCorpValidateRequestAuthHeader {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpValidateRequestAuthHeader.class);
    private static final String GG_CLIENT_ID = "*";
    public static final int MAX_TOKEN_LENGTH = 8192;
    private static final String BEARER_PREFIX = "Bearer";
    public static final String CLAIM_EMAIL = "email";
    public static final String STATUS_SUCCESS = "00000";
    public static final String INVALID_TOKEN = "402";

    public KnCorpAuthValidationResponse validateRequestAuthHeader(String authHeaderStr) {
        String methodName = "validateRequestAuthHeader(String)";
        knLogger.debug(methodName, "Processing Authorization header");

        try {
            KnCorpSoapPropConf propConf = KnCorpSoapPropConf.getInstance();
            if (propConf != null && !propConf.getAuthzServiceEnable()) {
                knLogger.info(methodName, "Authorization service is disabled (AUTHZ_SERVICE_ENABLE=false). Skipping token validation.");
                return KnCorpAuthValidationResponse.success("bypass_user");
            }

            // Validate header presence
            if (authHeaderStr == null || authHeaderStr.trim().isEmpty()) {
                knLogger.error(methodName, "Authorization header is null or empty");
                return KnCorpAuthValidationResponse.failure(INVALID_TOKEN, "Authorization header is missing");
            }

            // Extract CORP token
            String corpToken = extractTokenFromHeader(authHeaderStr);
            if (corpToken == null) {
                knLogger.error(methodName, "Failed to extract CORP token from Authorization header");
                return KnCorpAuthValidationResponse.failure(INVALID_TOKEN, "Failed to extract token from Authorization header");
            }

            knLogger.debug(methodName, "CORP token extracted. Length: " + corpToken.length());

            KnAuthRespone authResponse = KnkeycloakAuth.validateToken(corpToken);
            knLogger.debug(methodName, "Token validation response received. Valid: " + authResponse.isValid());

            // Check validation result
            if (!authResponse.isValid()) {
                String reason = authResponse.getReason();
                String code = authResponse.getCode();
                KnMicroServiceConstants.OIDC_RESPONSECODE responseCode = authResponse.getResponseCode();

                knLogger.error(methodName, "Token validation failed. Reason: " + reason
                        + ", Code: " + code + ", ResponseCode: " + responseCode);

                // Log specific error types
                if (responseCode == KnMicroServiceConstants.OIDC_RESPONSECODE.TOKEN_EXPIRED) {
                    knLogger.warn(methodName, "Token has expired. User needs to re-authenticate. ",reason);
                } else if (responseCode == KnMicroServiceConstants.OIDC_RESPONSECODE.TOKEN_INVALID) {
                    knLogger.warn(methodName, "Token signature is invalid or token is malformed.",reason);
                }
                return KnCorpAuthValidationResponse.failure(INVALID_TOKEN, "Token validation failed: " + reason);
            }

            // Extract claims from validated token
            Map<String, Object> claims = authResponse.getClaimsMap();
            if (claims == null || claims.isEmpty()) {
                knLogger.error(methodName, "Claims map is null or empty after validation");
                return KnCorpAuthValidationResponse.failure(INVALID_TOKEN, "Claims extraction failed after token validation");
            }
            knLogger.debug(methodName, "Claims extracted successfully. Total claims: " + claims.size());

            String userId = extractUserId(claims);

            // Log success
            if (userId == null) {
                knLogger.warn(methodName, "Token validated but userId not found in claims");
                return KnCorpAuthValidationResponse.failure(INVALID_TOKEN, "Token validated but userId not found in claims");
            }
            knLogger.info(methodName, "User authenticated successfully. UserId: " + userId);
            return KnCorpAuthValidationResponse.success(userId);

        } catch (SecurityException e) {
            knLogger.error(methodName, "Security exception during token validation", e);
            return KnCorpAuthValidationResponse.failure(INVALID_TOKEN, "Security exception during token validation: " + e.getMessage());
        } catch (Exception e) {
            knLogger.error(methodName, "Unexpected exception during token validation", e);
            return KnCorpAuthValidationResponse.failure(INVALID_TOKEN, "Unexpected error during token validation: " + e.getMessage());
        }
    }


    /**
     * Extracts JWT token from Authorization header.
     * Expected format: "Bearer <token>"
     *
     * @param authHeaderStr Authorization header value
     * @return JWT token string, or null if invalid format
     */
    private String extractTokenFromHeader(String authHeaderStr) {
        String methodName = "extractTokenFromHeader(String)";

        String[] parts = authHeaderStr.trim().split("\\s+");

        if (parts.length != 2) {
            knLogger.error(methodName, "Authorization header format invalid. Expected 2 parts (Bearer token), found: "
                    + parts.length);
            return null;
        }

        // Validate Bearer prefix
        if (!parts[0].equalsIgnoreCase(BEARER_PREFIX)) {
            knLogger.error(methodName, "Authorization scheme is not 'Bearer'. Found: " + parts[0]);
            return null;
        }

        String token = parts[1];
        if (token.length() > MAX_TOKEN_LENGTH) {
            knLogger.error(methodName, "Token exceeds maximum allowed length. "
                    + "Token length: " + token.length() + " bytes, "
                    + "Maximum: " + MAX_TOKEN_LENGTH + " bytes");
            return null;
        }

        knLogger.debug(methodName, "Token extracted successfully. Length: " + token.length() + " bytes");
        return token;
    }

    /**
     * Extracts user ID from token claims.
     *
     * @param claims Token claims map
     * @return User ID string, or null if not found
     */
    private String extractUserId(Map<String, Object> claims) {
        String methodName = "extractUserId(Map)";

        if (claims == null || claims.isEmpty()) {
            knLogger.error(methodName, "Claims map is null or empty");
            return null;
        }

        String userId = getClaimAsString(claims, CLAIM_EMAIL);
        if (userId != null && !userId.trim().isEmpty()) {
            knLogger.debug(methodName, "UserId found in 'email' claim: " + userId);
            return userId;
        }

        knLogger.error(methodName, "UserId not found in any expected claims. "
                + "Available claims: " + claims.keySet());
        return null;
    }

    private static String getClaimAsString(Map<String, Object> claims, String claimName) {
        if (claims == null || claimName == null) {
            return null;
        }
        Object value = claims.get(claimName);
        return value != null ? String.valueOf(value) : null;
    }

}