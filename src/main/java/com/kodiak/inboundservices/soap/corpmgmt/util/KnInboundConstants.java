/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnInboundConstants.java
 * Subsystem:  PoC
 * <p/>
 * Name                  Date          Release
 * --------------------  ------------  -------------------------------------
 * Shaik Mahaaboob Basha 26/9/14        7.10
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.util;

import java.util.HashMap;
import java.util.Map;

public class KnInboundConstants {

    //INITIALIZATION CONSTANTS

    //Constants for the Boolean Variables true and false values and String values
    public static final String EMPTY_STR = "";
    public static final String NULL = "null";
    public static final String SUCCESS = "00000";
    public static final String DELIMITER_COMMA = ",";


    //Contants for which the input validation are to be carried out
    public static final String APPLICATION_ID = "applicationId";
    public static final String TRANSACTION_ID = "transactionId";
    public static final String CORPID = "corpId";
    public static final String EXT_CORPID = "extCorpId";
    public static final String CLIENT_TYPE = "clientType";
    public static final String PROTOCOL_VERSION = "protocolVersion";
    public static final String BILLING_NUMBER = "billingNumber";
    public static final String BILLING_NAME = "billingName";

    public static final String VERSION_ID = "versionId";
    public static final String USER_NAME = "username";
    public static final String PASSWORD = "password";
    public static final String TOKEN_ID = "tokenId";
    public static final String SORT_TYPE = "sortType";
    public static final String ADDED_MEMBERS = "addedMembers";
    public static final String ID = "id";
    public static final String MDN = "pmdn";
    public static final String INVALID_PARAMETER = "INVALID_PARAMETER";
    public static final String PARAMETER = "PARAMETER";

    //Some Empty Constant to check the variable is empty
    public static final String EMPTY_STRING = "";

    //Constants for Custom Parameters for 7.2

    public static final String INCONTEXT_ID = "inContextId";
    public static final String EXT_INCONTEXT_ID_FOR_IDTYPE_1 = "extInContextId-idType(1)";
    public static final String EXT_INCONTEXT_ID_FOR_IDTYPE_2 = "extInContextId-idType(2)";
    public static final String ID_FOR_IDTYPE_1 = "idList-idType(1)";
    public static final String EXT_ID_FOR_IDTYPE_1 = "extIdList-idType(1)";
    public static final String ID_FOR_IDTYPE_2 = "idList-idType(2)";
    public static final String EXT_ID_FOR_IDTYPE_2 = "extIdList-idType(2)";
    public static final String INCONTEXT_ID_LIST = "inContextIdList";
    public static final String DISTRIBUTION = "distribution";
    public static final String SUPERVISOR = "supervisor";
    public static final String ID_TYPE = "idType";
    public static final String ID_LIST = "idList";
    public static final String ID_LIST_LIST = "IdList";
    public static final String EXT_ID_LIST = "ExtIdList";
    public static final String MASTERLIST_VERSIONID = "masterListVersionId";
    public static final String MISSING_INCONTEXT_IN_IDLIST = "MISSING_inContextId";
    public static final String MARKLIST = "markList";
    public static final String UNMARKLIST = "unMarkList";

    public static final String EMPTY_REQUEST_PARAMS = "EMPTY_unMarkList";
    public static final String DUPLICATE_MARKLIST_MEMBERS = "DUPLICATES_MDNS_markList";
    public static final String DUPLICATE_UNMARKLIST_MEMBERS = "DUPLICATES_MDNS_unMarkList";
    public static final String DUPLICATES_ACCROSS_MDNS = "DUPLICATES_ACCROSS_mdn";



    public static final String NAME = "name";

    public static final String ID_TYPE_CONSTANT_TYPE1 = "1";
    public static final String ID_TYPE_CONSTANT_TYPE2 = "2";




    //constants for log manager initialization
    public static final String ACTIVE_REL_DIR = "activeRelDir";
    //Contants for configuration File loading
    public static final String APPCONFIG = "AppConfig";


    //Constants for the Validation.xml.It has the tags used in the validation xml file.
    public static final String EXTERNAL_KEY_TAG = "external-key";
    public static final String REG_EX_TAG = "reg-ex";
    public static final String RANGE_TAG = "range";
    public static final String CONSTRAINT_TAG = "constraint";
    public static final String ENABLED_TAG = "enabled";

    //Constants while generating error due to inputParams failure
    public static final String MISSING_DATA = "Missing Data";
    public static final String CONFIGURATION_FAILURE = "Configuration Failure";

    //Constants for the configuration file
    public static final String CONFIGURATION_TAG = "configuration";
    public static final String CONFIG_NAME_TAG = "name";
    public static final String CONFIG_VALUE_TAG = "value";
    public static final String CONFIGURATION_FILE_PATH = "conf";
    public static final String CONFIGURATION_FILE_NAME = "configuration.xml";
    public static final String SUB_ERROR_CODE_FILE = "sub-error-code.xml";
    public static final String VALIDATOR_CONFIG_FILE = "ValidatorConfigFile";
    public static final String PATH_WEB_APP = "PATH-WEB-APP";
    public static final String FILE_SEPARETER = "/";

    //Constants for the serviceError
    public static final String ERROR_CODE_PREFIX = "KNEC-WPT-WS-";
    public static final CharSequence LIB_ERROR_CODE = "KNEC-";

    //Error Realated for the service error xml
    public static final String ERROR_CONFIG_FILE = "ErrorConfigFile";
    public static final String CUST_ERROR_CONFIG_FILE = "CustomErrorConfigFile";
    public static final String CUSTOM_ERROR_CODE_MAPPING_CONFIG_FILE = "CustomErrorCodeMapFile";
    public static final String SUB_ERROR_CODE_CONFIG_FILE = "SubErrorCodeConfigFile";
    public static final String BUSINESS_ERROR_CODE_CONFIG_FILE = "BusinessErrorCodeConfigFile";
    public static final String ERROR_CONFIG = "error-config";
    public static final String ERROR_CODE = "error-code";
    public static final String SERVICE_ERROR_CODE = "service-error-code";
    public static final String SUB_ERROR_CODE = "sub-errorcode";
    public static final String ERROR_MSG = "message";
    public static final String ERROR_MSG_ABV = "msg";
    public static final String F_CODE = "fcode";
    public static final String ATTRIBUTE = "attribute";

    public static final String ERROR_LEVEL = "0";
    public static final String INVALID_INPUT = "Invalid input";

    public static final String MESSAGE_TYPE = "MESSAGE_TYPE";
    public static final String SRC_QUEUE = "WEBCORPQ";
    public static final String DEST_QUEUE = "XDMCORPQ";
    public static final String CREATE_GROUP = "CREATEGROUP";



    //Constants for the contants in validation xml file
    public static final String ERROR_LABEL = "KNEC-WPT-WS-";
    public static final String ERROR_CODE_SUCCESS = "KNEC-WPT-WS-SUCCESS";
    public static final String ERROR_CODE_INVALID_INPUT = "KNEC-WPT-WS-PARAM_VALIDATION_FAILED";
    public static final String ERROR_CODE_INVALID_VALIDATION_RULE = "KNEC-WPT-WS-INVALID_VALIDATION_RULE";
    public static final String ERROR_CODE_DB_ERROR_OR_SERVER_NOT_REACHABLE = "KNEC-WPT-WS-DB-ERROR-OR-SERVER-NOT-REACHABLE";
    public static final String ERROR_CODE_INVALIDSUBSCRIBER = "KNEC-WPT-WS-INVALID-SUBSCRIBER";
    public static final String ERROR_CODE_INTERNAL_PROCESSING_FAILURE = "KNEC-WPT-WS-INTERNAL-PROCESSING-FAILURE";

    public static final String ERROR_CODE_REQUEST_TIMED_OUT = "KNEC-WPT-WS-REQUEST-TIMED-OUT";

    public static final String ERROR_CODE_PROFILE_DOES_NOT_EXIST = "KNEC-WPT-WS-CORP-DOES-NOT-EXIST-ERROR";

    public static final String NO_CHANGE_IN_DOCUMENT_SINCE_LAST_FETCH = "KNEC-WPT-WS-DOCUMENT-UPTO-DATE-ERROR";
    public static final String DOCUMENT_DOES_NOT_MATCH = "KNEC-WPT-WS-VERSION-ID-MISMATCH-ERROR";

    public static final String ERROR_CODE_INTERNAL_SERVER_ERROR = "KNEC-WPT-WS-INTERNAL_SERVER_ERROR";
    public static final String INVALID_REQUEST_DATA = "KNEC-WPT-WS-INVALID_REQUEST_DATA";


    public static final String ID_PROFILE_DOESNOT_EXISTS = "KNEC-WPT-WS-ID-PROFILE-DOESNOT-EXISTS-ERROR";
    public static final String INCONTEXRT_ID_DOESNOT_BELONG_TO_CORP = "KNEC-WPT-WS-INCONTEXT_ID_NOT_IN_CORP";
    public static final String LICENSE_PROFILE_DOESNOT_EXISTS_FOR_CORP_PROFILE = "KNEC-WPT-WS-LICENSE-PROFILE-DOESNOT-EXISTS-FOR-CORP-PROFILE";
    public static final String LICENSE_PROFILE_DOESNOT_EXISTS_FOR_SUBS_PROFILE = "KNEC-WPT-WS-LICENSE-PROFILE-DOESNOT-EXISTS-FOR-SUBS-PROFILE";
    public static final String BILLING_PROFILE_DOESNOT_EXISTS = "KNEC-WPT-WS-BILLING-PROFILE-DOESNOT-EXISTS";
    public static final String UNMARK_LIST_SIZE_EXCEEDED = "KNEC-WPT-WS-UNMARK-LIST-COUNT-LIMIT-EXCEEDED";
    public static final String MARK_LIST_SIZE_EXCEEDED = "KNEC-WPT-WS-MARK-LIST-COUNT-LIMIT-EXCEEDED";
    public static final String NO_SUBS_PROFILE_EXISTS_FOR_CORP_PROFILE = "KNEC-WPT-WS-NO-SUBS-PROFILE-EXIST-FOR-CORP-ADMIN";
    public static final String INCONTEXT_ID_NOT_BELONG_TO_CORPORATE = "KNEC-WPT-WS-INCONTEXT-ID-NOT-BELONG-TO-CORPORATE";
    public static final String INVALID_ID_PROFILE = "KNEC-WPT-WS-INVALID_ID_PROFILE";
    public static final String NO_LICENSE_PROFILE_FOUND_FOR_BILLING_PROFILE = "KNEC-WPT-WS-LICENSE-PROFILE-DOESNOT-EXISTS-FOR-SUBS-PROFILE";
    public static final String NO_BILLING_PROFILE_FOUND_FOR_CORP_PROFILE ="KNEC-WPT-WS-LICENSE-PROFILE-DOESNOT-EXISTS-FOR-CORP";
    public static final String BILLING_NUMBER_DOESNOT_EXISTS= "KNEC-WPT-WS-BILLING-NUMBER-DOESNOT-EXISTS";
    public static final String ERROR_INVALID_REQUEST="KNEC-WPT-WS-INVALID_REQUEST_DATA";
    public static final String PSEUDO_NUMBER_NOT_AVAILABLE="KNEC-WPT-WS-PSEUDO-NUMBER-NOT-AVAILABLE";

    public static final Map<String, String> ERROR_CODES_MAP = new HashMap<String, String>() {
        {
            // Common Lib Specific Error Codes
            put("CM1001", ERROR_CODE_INTERNAL_SERVER_ERROR);  //0001
            put("CM1002", ERROR_CODE_INVALID_VALIDATION_RULE);  //0011
            put("CM1003", ERROR_CODE_INVALID_INPUT);
            put("CM1016", ERROR_CODE_DB_ERROR_OR_SERVER_NOT_REACHABLE);  //0076
            put("CM1018", ERROR_CODE_INVALIDSUBSCRIBER);  //0070
            put("CM1021", ERROR_CODE_INTERNAL_PROCESSING_FAILURE);  //0078
            put("CM1033", ERROR_CODE_INVALID_VALIDATION_RULE);  //0011
            put("CM1034", ERROR_CODE_INTERNAL_PROCESSING_FAILURE); //0078
            put("CM1035", ERROR_CODE_INTERNAL_PROCESSING_FAILURE);  //0078
            put("CM1036", ERROR_CODE_REQUEST_TIMED_OUT); //20102
            put("CM10526", ERROR_INVALID_REQUEST);
            put("CM10527", PSEUDO_NUMBER_NOT_AVAILABLE);


            //Corporate Error Codes//
            put("00000", ERROR_CODE_SUCCESS);
            put("CP16000", ERROR_CODE_INTERNAL_SERVER_ERROR);
            put("CP16001", ERROR_CODE_PROFILE_DOES_NOT_EXIST);
            put("CP16033", NO_CHANGE_IN_DOCUMENT_SINCE_LAST_FETCH);
            put("CP16003", DOCUMENT_DOES_NOT_MATCH);
            put("CP16004", ERROR_CODE_INTERNAL_SERVER_ERROR);
            put("CP16005", ID_PROFILE_DOESNOT_EXISTS);
            put("CP24006", UNMARK_LIST_SIZE_EXCEEDED);
            put("CP24005", MARK_LIST_SIZE_EXCEEDED);
            put("CP16013", NO_SUBS_PROFILE_EXISTS_FOR_CORP_PROFILE);
            put("CP16032", DOCUMENT_DOES_NOT_MATCH);
            put("CP16014", INCONTEXT_ID_NOT_BELONG_TO_CORPORATE);
            put("CC16802", INCONTEXRT_ID_DOESNOT_BELONG_TO_CORP);
            put("CC16801", INVALID_ID_PROFILE);
            put("CC16807", INVALID_REQUEST_DATA);
            put("CP24002", NO_BILLING_PROFILE_FOUND_FOR_CORP_PROFILE);
            put("CP24003", BILLING_NUMBER_DOESNOT_EXISTS);
            put("CP24007", BILLING_PROFILE_DOESNOT_EXISTS);

            //Custom errors

        }
    };

    public static final String INVALID_SERVICE_AUTH_STATUS = "-1";

}
