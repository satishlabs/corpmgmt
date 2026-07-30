/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.resources;

public class KnErrorCodes{

    private KnErrorCodes() {
    }

    public static final class Validator{
        //public static final String VALIDATION_FAILED = "Validator.KNEC-CA1251";
        public static final String SUBSCRIBER_IS_IN_DEACTIVATED_STATE = "Validator.KNEC-SP12509";
        public static final String INTERNAL_ERROR = "Validator.KNEC-CM10001";
        public static final String CONFIG_ERROR = "Validator.KNEC-CM10002";
        public static final String CONS_BO_VAL_ERRORS = "Validator.KNEC-CM10301";
        public static final String CONS_DATA_VAL_EXPRN_ERRORS = "Validator.KNEC-CM10302";
        public static final String CONS_BO_VAL_EXPRN_ERRORS = "Validator.KNEC-CM10303";
        public static final String CONS_DATA_VAL_ERRORS = "Validator.KNEC-CM10304";
        public static final String SUBSCRIBER_IS_IN_DEACTIVATED_STATE_AUTH_USER = "Validator.KNEC-SP12510";
        public static final String SUBSCRIBER_DOES_NOT_BELONG_TO_CORP = "Validator.KNEC-CP16034";
        public static final String ALIAS_MDN_DOES_NOT_EXISTS = "CORPLIB.BOEntity.KNEC-CP16164";
        public static final String MEMBER_MDN_INVALID_CLIENT_TYPE = "Validator.KNEC-CP16083";
        public static final String USER_ID_DOES_NOT_EXISTS = "CORPLIB.BOEntity.KNEC-CP16165";
        public static final String SUBSCRIBER_IS_NOT_USER_LICENSE_TYPE = "CORPLIB.BOEntity.KNEC-CP16161";
        public static final String INVALID_POC_SUBSCRIBERS = "Validator.KNEC-CP16027";
    }

    /**
     * BOEntity class
     * Error code series 10501 - 11000
     * Last used: 10513
     */
    public static class BOEntity {
        public static final String INTERNAL_ERROR = "BOEntity.KNEC-CM10001";
    }
}
