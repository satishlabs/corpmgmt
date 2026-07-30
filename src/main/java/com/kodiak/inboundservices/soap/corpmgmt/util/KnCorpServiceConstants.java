/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpServiceConstants.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        29-12-2010      7.0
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

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class KnCorpServiceConstants {

    //Constants for the Boolean Variables true and false values and String values
    public static final boolean TRUE = true;
    public static final boolean FALSE = false;
    public static final String TRUE_STRING = "true";
    public static final String FALSE_STRING = "false";
    public static final String EMPTY_STR = "";
    public static final String NULL = "null";
    public static final String SUCCESS = "00000";
    public static final String INPUT_VAL_FAIL = "24501";
    public static final String REQUEST_ACCEPTED="202";
    public static final String DELIMITER_COMMA = ",";


    //Contants for which the input validation are to be carried out
    public static final String APPLICATION_ID = "applicationId";
    public static final String TRANSACTION_ID = "transactionId";
    public static final String CORPID = "corpId";
    public static final String EXT_CORPID = "extCorpId";
    public static final String CLIENT_TYPE = "clientType";
    public static final String PROTOCOL_VERSION = "protocolVersion";
    public static final String VERSION_ID = "versionId";
    public static final String USER_NAME = "username";
    public static final String PASSWORD = "password";
    public static final String TOKEN_ID = "tokenId";
    public static final String START_INDEX = "startIndex";
    public static final String FETCH_SIZE = "fetchSize";
    public static final String FETCH_SIZE_200 = "fetchSize200";
    public static final String NEXT_TOKEN = "nextToken";
    public static final String SORT_TYPE = "sortType";
    public static final String SUBSCRIBER_MDN = "subscriberMdn";
    public static final String DUPLICATE_ADDED_MEMBERS = "DUPLICATE_CONTACTS_addedMembers";
    public static final String DULPICATE_REMOVED_MEMBERS = "DUPLICATE_CONTACTS_removedMembers";
    public static final String DUPLICATE_ADDED_MDN_LIST = "DUPLICATE_CONTACTS_addedMdnList";
    public static final String DULPICATE_REMOVED_MDN_LIST = "DUPLICATE_CONTACTS_removedMdnList";
    public static final String ADDED_MEMBERS = "addedMembers";
    public static final String REMOVED_MEMBERS = "removedMembers";
    public static final String ADDED_SUBLISTS = "addedSubList";
    public static final String REMOVED_SUBLISTS = "removedSubList";
    public static final String DUPLICATE_ADDED_SUBLIST_IDS = "DUPLICATE_SUBLISTIDS_addedSublistIds";
    public static final String DUPLICATE_REMOVED_SUBLIST_IDS = "DUPLICATE_SUBLISTIDS_removedSublistIds";
    public static final String ID = "id";
    public static final String IS_DATA_PROVIDED = "isDataProvided";
    public static final String MDN_LIST = "mdnList";
    public static final String MDN = "mdn";
    public static final String SUBSCRIPTION_TYPE = "subscriptionType";
    public static final String SUBLIST_IDS_LIST = "subListids";
    public static final String GROUP_NAME = "groupName";
    public static final String DISPLAY_NAME = "displayName";
    public static final String NEW_CONTACT_NAME = "newContactName";
    //public static final String CONTACT_TYPE = "contactType";
    public static final String SERVICE_AUTH_STATUS = "serviceAuthStatus";
    public static final String MODE = "mode";
    public static final String TGSC_CLIENT_FEATURE_BIT = "tgScanningClientFeaturebit";
    public static final String GROUP_ID = "groupId";
    public static final String PRIORITY = "priority";
    public static final String CHANNEL = "channel";
    public static final String ZONE_ID = "zoneId";
    public static final String CHANNEL_ID = "channelId";
    public static final String ZONE_NAME = "zoneName";
    public static final String APP_ID = "appId";
    public static final String ALIAS_MDN = "aliasMdn";
    public static final String ALIAS_MDN_LIST = "aliasMdnList";
    public static final String TMP_PWD_MODE = "tmpPwdMode";
    public static final String TMP_PWD = "tmpPwd";
    public static final String GROUP_IDS = "groupIds";
    public static final String CROP_IDS = "corpIds";
    public static final String RECORDING_STATUS = "recordingStatus";
    public static final String UGW_CONFIG = "ugwConfig";
    public static final String SEND_ACCOUNT_MAIL = "sendAccountMail";

    public static final String CLONING_BITSET = "cloningBitset";

    public static final String INVALID_CLONING_BITSET = "INVALID_cloningBitset";

    public static final String GROUP_MEMBERS = "groupMembers";
    public static final String SUBLIST_NAME = "sublistName";
    public static final String NEW_SUBLIST_NAME = "newSublistName";
    public static final String SUBLIST_ID = "sublistId";
    public static final String FILTER_TYPE = "filterType";
    public static final String MEMBERS = "members";
    public static final String SUBLIST_IDS = "sublistIds";
    public static final String DUPLICATE_SUBLIST_IDS = "DUPLICATE_SUBLISTIDS_sublistIds";
    public static final String DUPLICATE_GROUP_IDS = "DUPLICATE_GROUPIDS_groupIds";
    public static final String DUPLICATE_CORP_IDS = "DUPLICATE_CORPIDS_corpIds";
    public static final String DUPLICATE_MDN_LIST_IDS = "DUPLICATE_CONTACTS_mdnList";
    public static final String DUPLICATE_ALIAS_MDN_LIST_IDS = "DUPLICATE_CONTACTS_aliasMdnList";
    public static final String DUPLICATE_USER_ID_LIST_IDS = "DUPLICATE_CONTACTS_userIdList";
    public static final String CONTACT_LIST = "contactList";
    public static final String DUPLICATES_ACCROSS_MDNS = "DUPLICATES_ACCROSS_mdn";
    public static final String DUPLICATE_ACCROSS_SUBLIST = "DUPLICATES_ACCROSS_sublistId";
    public static final String SUBSCRIBER_EXISTS_IN_LIST = "MDN_EXISTS_IN_LIST_subscriberMdn";
    public static final String SUBLISTID_EXISTS_IN_LIST = "SUBLIST_EXISTS_IN_LIST_sublistId";
    public static final String DUPLICATE_MDN_MEMBERS = "DUPLICATE_CONTACTS_mdn";
    public static final String DUPLICATE_ALIAS_MDN_MEMBERS = "DUPLICATE_CONTACTS_aliasMdn";
    public static final String DUPLICATE_USER_ID_MEMBERS = "DUPLICATE_CONTACTS_userId";
    public static final String DUPLICATE_GROUP_MEMBERS = "DUPLICATE_CONTACTS_groupMembers";
    public static final String ADDED_MDN_LIST = "addedMdnList";
    public static final String REMOVED_MDN_LIST = "removedMdnList";
    public static final String ADDED_SUBLIST_IDS = "addedSublistIds";
    public static final String REMOVED_SUBLIST_IDS = "removedSublistIds";
    public static final String ADDED_GROUP_MEMBERS = "addedGroupMembers";
    public static final String REMOVED_MEMBER_MDNS = "removedMemberMdns";
    public static final String NEW_GROUP_NAME = "newGroupName";
    public static final String ASSIGNED_GROUP = "assignedGroupIdList";
    public static final String ASSIGNED_GROUP_LIST = "ASSIGNED_GROUP_LIST";
    public static final String UN_ASSIGNED_GROUP = "unAssignedGroupIdList";
    public static final String UN_ASSIGNED_GROUP_LIST = "UN_ASSIGNED_GROUP_LIST";
    public static final String ADDED_SCAN_GROUP_LIST = "addedScanGroupList";
    public static final String MODIFIED_SCAN_GROUP_LIST = "modifiedScanGroupList";
    public static final String REMOVED_GROUPIDS = "removedGroupIds";
    public static final String ADDED_ADDITIONAL_TALK_GROUP_LIST = "addedAddlTGList";
    public static final String MODIFIED_ADDITIONAL_TALK_GROUP_LIST = "modifiedAddlTGList";
    public static final String ADDED_ADDITIONAL_TALK_GROUPS = "addlTalkGroups";
    public static final String ADDED_GROUP_NAME_LIST = "groupNameList";
    public static final String EMPTY_GROUP_PROFILE_ID_NAME = "EMPTY_grpProfileId";
    public static final String EMPTY_GROUP_PROFILE_NAME_LIST = "EMPTY_groupNameList";
    public static final String EMPTY_GROUP_PROFILE_TYPE_NAME = "EMPTY_grpProfileTypeName";

    public static final String EMPTY_REQUEST_PARAMS = "EMPTY_request";
    public static final String EMPTY_MDN_LIST = "EMPTY_mdnList";
    public static final String EMPTY_SUBLISTIDS = "EMPTY_sublistIds";
    public static final String EMPTY_CONTACT_LIST = "EMPTY_contactList";
    public static final String EMPTY_GROUPID_LIST = "EMPTY_groupId";
    public static final String EMPTY_SUBSCRIBER_PROPERTIES = "EMPTY_subsProperties";

    public static final String MULTIPLE_MDN_LIST = "MULTIPLE_mdnList";
    public static final String INVALID_PARAMETER = "INVALID_PARAMETER";
    public static final String PARAMETER = "PARAMETER";
    public static final String DUPLICATE_ASSIGNED_GROUP_IDS = "DUPLICATE_GROUPIDS_assignedGroupIdList";
    public static final String DUPLICATE_DE_ASSIGNED_GROUP_IDS = "DUPLICATE_GROUPIDS_unAssignedGroupIdList";
    public static final String DUPLICATE_ACCROSS_GROUPID = "DUPLICATES_ACCROSS_groupId";
    public static final String DUPLICATE_ACCROSS_PRIORITY = "DUPLICATES_ACCROSS_priority";
    public static final String DUPLICATE_PRIORITY_ACCROSS_GROUP = "DUPLICATE_PRIORITY_ACCROSS_group";
    public static final String DUPLICATE_ACCROSS_CHANNEL = "DUPLICATES_ACCROSS_channel";
    public static final String DUPLICATE_ACCROSS_ZONE_CHANNEL_ID = "DUPLICATES_ACCROSS_ZoneIdChannelId";
    public static final String DUPLICATE_INLIST_GROUPID = "DUPLICATES_INLIST_groupId";

    public static final String DEFAULT_FILTER_TYPE = "0"; //default is all - 0
    public static final String DEFAULT_FILTER_TYPE_ALL = "0";
    public static final String DEFAULT_NEXT_TOKEN = "0";
    public static final String DEFAULT_FETCH_SIZE = "1000";
    public static final String EFFECTIVE_MAX_CONTACTS = "effectiveMaxContacts";
    public static final int LARGE_AGENCY_CONTACT_LIMIT_INT = 2000;
    public static final String DEFAULT_SORT_TYPE = "0";
    public static final String FILTER_TYPE_ALL_DEVICES = "1";
    public static final String DEFAULT_FETCH_SIZE_200 = "200";

    //Some Empty Constant to check the variable is empty
    public static final String EMPTY_STRING = "";
    public static final String SPACING = " ";

    //Constants for Custom Parameters for 7.2

    public static final String INCONTEXT_ID = "inContextId";
    public static final String EXT_INCONTEXT_ID_FOR_IDTYPE_1 = "extInContextId-idType(1)";
    public static final String EXT_INCONTEXT_ID_FOR_IDTYPE_2 = "extInContextId-idType(2)";
    public static final String ID_FOR_IDTYPE_1 = "idList-idType(1)";
    public static final String EXT_ID_FOR_IDTYPE_1 = "extIdList-idType(1)";
    public static final String ID_FOR_IDTYPE_2 = "idList-idType(2)";
    public static final String EXT_ID_FOR_IDTYPE_2 = "extIdList-idType(2)";
    public static final String INCONTEXT_ID_LIST = "inContextIdList";
    public static final String OWNERFANIDS = "ownerFanIds";
    public static final String DISTRIBUTION = "distribution";
    public static final String SUPERVISOR = "supervisor";
    public static final String MCX_SUPERVISOR = "mcxSupervisor";
    public static final String IS_LOCWATCHER = "isLocWatcher";
    public static final String IS_OSMAUTHORIZED = "isOsmAuthorized";
    public static final String OSM_AUTHORIZE_LIST = "osmAuthorizeList";
    public static final String ID_TYPE = "idType";
    public static final String ID_LIST = "idList";
    public static final String ID_LIST_LIST = "IdList";
    public static final String EXT_ID_LIST = "ExtIdList";
    public static final String GROUP_TYPE = "groupType";
    public static final String MAIL_TYPE = "mailType";
    public static final String AVATAR = "avatar";
    public static final String MCX_GRP = "mcxGrpInd";
    public static final String MASTERLIST_VERSIONID = "masterListVersionId";
    public static final String LIST_TYPE = "listType";
    public static final String LIST_DISTRIBUTION = "listDistribution";
    public static final String MISSING_INCONTEXT_IN_IDLIST = "MISSING_inContextId";
    public static final String DUPLICATE_SUBLIST_MEMBERS_PROPS = "DUPLICATE_CONTACTS_sublistMemberProperties";
    public static final String SUPERVISOR_LIST = "supervisorList";
    public static final String LOCWATCHER_LIST = "locWatcherList";
    public static final String ADDED_MEMBER_SUPERVISOR_LIST = "addedMemberSupervisorList";
    public static final String ADDED_MEMBER_LOCWATCHER_LIST = "addedMemberLocWatcherList";
    public static final String DEST_ATTRIBUTE_CATEGORY_LIST = "destAttributeCategoryList";
    public static final String DEST_ATTRIBUTE_TYPE_LIST = "destAttributeTypeList";
    public static final String DEST_ATTRIBUTE_URI_LIST = "destAttributeUriList";
    public static final String DEST_ATTRIBUTE_CATEGORY = "destAttributeCategory";
    public static final String DEST_ATTRIBUTE_TYPE = "destAttributeType";
    public static final String DEST_ATTRIBUTE_URI = "destAttributeUri";
    public static final String DUPLICATE_MODIFIED_MEMBERS = "DUPLICATE_CONTACTS_modifiedMembers";
    public static final String MODIFIED_MEMBERS = "modifiedMembers";
    public static final String MINIMUM_DISPATCH_MEMBER = "MINIMUM_groupMembers";
    public static final String CONTACT_PAIRING = "contactPairing";
    public static final String INVALID_ACTIVATION_CODE = "INVALID_activationCode";
    public static final String INVALID_EMAIL_SUBJECT = "INVALID_subject";
    public static final String INVALID_EMAIL_BODY = "INVALID_body";
    public static final String NEW_GROUP_TYPE = "newGroupType";
    public static final String ADDED_GROUP_ID = "ADDED_GROUP_ID";
    public static final String ADDED_PRIORITY = "ADDED_PRIORITY";
    public static final String ADDED_CHANNEL = "ADDED_CHANNEL";
    public static final String ENABLE_PTT_RADIO = "enablePttRadio";
    public static final String MODIFIED_GROUP_ID = "MODIFIED_GROUP_ID";
    public static final String MODIFIED_PRIORITY = "MODIFIED_PRIORITY";
    public static final String MODIFIED_CHANNEL = "MODIFIED_CHANNEL";
    public static final String REMOVED_GROUP_ID = "REMOVED_GROUP_ID";
    public static final String ADDED_CHANNEL_ID = "ADDED_CHANNEL_ID";
    public static final String ADDED_ZONE = "ADDED_ZONE";
    public static final String ADDED_ZONE_NAME = "ADDED_ZONE_NAME";
    public static final String MODIFIED_CHANNEL_ID = "MODIFIED_CHANNEL_ID";
    public static final String MODIFIED_ZONE_ID = "MODIFIED_ZONE_ID";
    public static final String MODIFIED_ZONE_NAME = "MODIFIED_ZONE_NAME";
    public static final String MINIMUM_BROADCAST_MEMBER = "MINIMUMBROADCASTER_groupMembers";
    public static final String BROADCASTER = "isBroadcaster";
    public static final String BROADCASTER_LIST = "broadcasterList";
    public static final String OVERRIDEDND = "overrideDND";
    public static final String CALL_PERMISSION = "callPermission";
    public static final String VIDEO_PERMISSION = "videoPermission";
    public static final String VIDEO_CALL_PERMISSION = "videoCallPermission";
    public static final String CALL_PERMISSION_LIST = "callPermissionList";
    public static final String VIDEO_CALL_PERMISSION_LIST = "videoCallPermissionList";
    public static final String INVALID_CALL_PERMISSION = "INVALID_callPermission";
    public static final String HANG_TIME_OUT = "hangTimeOut";
    public static final String EMERGENCY_OVERRIDE_DND = "emergOverrideDND";
    public static final String EMERGENCY_HANG_TIME_ADDON = "emergHangTimeAddOn";
    public static final String EMERGENCY_AUTO_FLOOR_TIMER = "emergAutoFloorTimer";
    public static final String EMERGENCY_INITIATE_PERMISSION = "emergInitPermission";
    public static final String EMERGENCY_CALL_TYPE = "emergCallType";
    public static final String EMERGENCY_CANCEL_PERMISSION = "emergCancelPermission";
    public static final String EMERGENCY_ORIGINATOR_BITSET = "emergOriginBitSet";
    public static final String EMERGENCY_TERMINATOR_BITSET = "emergTermBitSet";
    public static final String EMERGENCY_LMR_BEHAVUOR = "emergLMRBehavior";
    public static final String EMERGENCY_DESTINATION_TYPE = "emergDestType";
    public static final String EMERGENCY_PRIMARY_DESTINATION = "priDestination";
    public static final String EMERGENCY_SECONDARY_DESTINATION = "secDestination";
    public static final String EMERGENCY_DESTINATIONS = "emergDest";
    public static final String DUPLICATE_DESTINATIONS = "DUPLICATE_DESTINATIONS_destination";
    public static final String DUPLICATE_DESTINATIONS_ATTRIBUTE_URI = "DUPLICATE_DESTINATIONS_ATTRIBUTE_uri";
    public static final String SUBSCRIBER_EXISTS_IN_DEST_LIST = "MDN_EXISTS_IN_DEST_LIST_subscriberMdn";
    public static final String EMAIL_TO = "to";
    public static final String EMAIL_CC = "cc";
    public static final String EMAIL_CC_LIST = "cc_list";
    public static final String EMAIL_BCC = "bcc";
    public static final String EMAIL_BCC_LIST = "bcc_list";
    public static final String EMAIL_FROM = "from";
    public static final String EMAIL_SUBJECT = "subject";
    public static final String EMAIL_BODY = "body";

    public static final String SUBS_TYPE = "subsType";
    public static final String NAME = "name";
    public static final String SUBS_NAME = "subscriberName";
    public static final String USER_ID = "userId";
    public static final String USER_ID_LIST = "userIdList";
    public static final String DISPATCH_TYPE = "dispatchType";
    public static final String MC_ID = "mcId";
    public static final String MCPTT_ID = "mcPttId";
    public static final String MCVIDEO_ID = "mcVideoId";
    public static final String MCDATA_ID = "mcDataId";

    public static final String PUSH_TEXT = "ptx";
    public static final String PUSH_MULTIMEDIA = "ptmd";
    public static final String PUSH_LOCATION = "ptloc";
    public static final String TGSC_CLIENT = "tgsclnt";
    public static final String BRDCRMB_CLIENT = "brdcrmb";
    public static final String GEOFNC_CLIENT = "geofnc";


    public static final String PUSH_TEXT_LIST = "ptxList";
    public static final String PUSH_MULTIMEDIA_LIST = "ptmdList";
    public static final String PUSH_LOCATION_LIST = "ptlocList";
    public static final String TGSC_CLIENT_LIST = "tgsclntList";
    public static final String BRDCRMB_CLIENT_LIST = "brdcrmbList";
    public static final String GEOFNC_CLIENT_LIST = "geofncList";
    public static final String AMBIENT_LISTENING_CLIENT_LIST = "ambientListeningList";
    public static final String DISCRETE_LISTENING_CLIENT_LIST = "discreteListeningList";
    public static final String USER_CHECK_CLIENT_LIST = "userCheckList";
    public static final String USER_ENABLE_CLIENT_LIST = "userEnableList";
    public static final String LOC_PUBLISH_LIST = "locPublishList";
    public static final String MC_VIDEO_TX_LIST = "mcVideoTxList";
    public static final String MC_VIDEO_RX_LIST = "mcVideoRxList";
    public static final String MC_VIDEO_GROUP_RX_LIST = "mcVideoGroupRxList";
    public static final String MC_VIDEO_CONFIRMED_PULL_LIST = "mcVideoConfirmedPullList";
    public static final String MC_DEVICE_LIST = "mcDeviceList";
    public static final String WDS_PATCHING_LIST = "wdsPatchingList";
    public static final String WDS_RECORDING_LIST = "wdsRecordingList";
    public static final String SELF_DND_PRIVILEGE_LIST = "selfDnDPrivilegeList";
    public static final String LARGE_AGENCY_DISPATCH_LIST = "largeAgencyDispatchList";

    public static final String SUBSCRIBER_FEATUREINFI_LIST = "subscrInfoList";
    public static final String SWITCH_SUBS_DETAILS = "subsDetails";
    public static final String MCS_IDS = "McsIds";
    public static final String SUBSCRIBER_PROPERTIES = "subsProperties";
    public static final String SUBSCRIBER_ALIAS_ENTITIES = "subsAliasEntities";
    public static final String INPUT_MISSING = "null";
    public static final String EMPTY_REQUEST_INPUT = "EMPTY_extSubs";
    public static final String EMPTY_REQUEST_INPUT_MODIFY_EXT = "EMPTY_requestParam";

    // MCPTT Bit
    public static final String AMBIENT_LISTENING = "ambientListening";
    public static final String DISCRETE_LISTENING = "discreteListening";
    public static final String USER_CHECK = "userCheck";
    public static final String USER_ENABLE = "userEnable";
    public static final String LOC_PUBLISH = "locPublish";
    public static final String EMPTY_TARGET_LIST = "EMPTY_targetList";
    public static final String EMPTY_EMERGENCY_MDN_ATTRIBUTES = "EMPTY_emergencyAttributes";
    public static final String EMPTY_EMERGENCY_DEST_ATTRIBUTES = "EMPTY_emergencyDestAttributes";
    public static final String DULPICATE_TARGET_MDN_LIST = "DUPLICATE_CONTACTS_targetMdnList";
    public static final String REMOTE_EMERGENCY_PERMISSION = "remoteEmergPermission";
    public static final String MC_VIDEO_TX = "mcVideoTx";
    public static final String MC_VIDEO_RX = "mcVideoRx";
    public static final String MC_VIDEO_GROUP_RX = "mcVideoGroupRx";
    public static final String MC_VIDEO_CONFIRMED_PULL = "mcVideoConfirmedPull";
    public static final String MC_VIDEO_UNCONFIRMED_PULL = "mcVideoUnConfirmedPull";
    public static final String MC_DEVICE = "mcDevice";
    public static final String WDS_PATCHING = "wdsPatching";
    public static final String WDS_RECORDING = "wdsRecording";
    public static final String OPERATIONAL_STATUS_MESSAGING = "osm";
    public static final String EMERGENCY = "emergency";
    public static final String COMMON_CONTACT = "commmonContact";

    public static final String TO_MDN = "toMdn";
    public static final String FROM_MDN = "fromMdn";

    public static final String DISTRIBUTION_DEFAULT_VALUE = "false";
    public static final String STANDARD_GROUP_TYPE_VALUE = "1";
    public static final String DISPATCH_GROUP_TYPE_VALUE = "2";
    public static final String BROADCAST_GROUP_TYPE_VALUE = "3";
    public static final String ID_TYPE_CONSTANT_TYPE1 = "1";
    public static final String ID_TYPE_CONSTANT_TYPE2 = "2";
    public static final String ID_TYPE_CONSTANT_TYPE3 = "3"; // idType=3: inContextIdList[0] is hierarchyId
    public static final String SUPERVISOR_EXCEPTIONAL_ALLOWED_VALUE = "2";

    public static final String OSMDEFAULT = "osmDefault";
    public static final String OSMLISTNAME = "osmListName";
    public static final String OSMLISTID = "osmListId";

    public static final String PROFILE_NAME = "profileName";
    public static final String CONTACT_LIST_ID = "contactListId";
    public static final String PROFILE_ID = "userProfileId";
    public static final String USER_PROFILE_NAME = "userProfileName";
    public static final String IS_DEFAULT_PROFILE = "isDefaultProfile";
    public static final String EXCLUDE_GRPLIST_PROPS = "groupMemberProp,zoneId,channelId,priority";
    public static final String DULPICATE_GROUP_NAME = "DUPLICATE_GROUP_NAME_grpNameList";

    public static final String GROUP_PROFILE_NAME = "grpProfileName";
    public static final String GROUP_PROFILE_ID = "grpProfileId";
    public static final String SEARCH_GROUP_PROFILE_NAME = "searchGrpProfileName";
    public static final String GROUP_SERVIEC_TYPE = "grpServiceType";
    public static final String AUDIO_CUT_IN = "audioCutIn";
    public static final String MCX_GROUP = "mcxGroup";
    public static final String NEW_GROUP_PROFILE_NAME = "newGrpProfileName";
    public static final String GROUP_SHARED = "grpShared";
    public static final String EXTCORPID_LIST = "extCorpIdList";
    public static final String CORPID_LIST = "corpIdList";
    public static final String UGW_INTEROP = "ugwInterop";
    public static final String RECORDING_FS = "recordingFS";
    public static final String PTTRECORDING = "pttRecording";
    public static final String DATARECORDING = "dataRecording";
    public static final String VIDEORECORDING = "videoRecording";

    public static final String SELF_DND_PRIVILEGE = "selfDnDPrivilege";

    public static final String LARGE_AGENCY_DISPATCH = "largeAgencyDispatch";
    public static final String AUTHORIZED_LARGE_TG = "authorizedLargeTG";
    public static final String EMPTY_TXNID_LIST = "EMPTY_tnxIdList";
    public static final String ADDED_TXN_LIST = "txnIdList";
    public static final String TXN_ID = "txnId";
    public static final int INTIAL_USED_PERMITS_CNT = 0;
    public static final int TXNID_MAX_LIST = 100;
    public static final String TXNID_MAX_LIST_EXCEEDED = "INVALID_TXNIDLIMIT_txnList";
    public static final String UPM_SHARING_ENABLED = "upmSharingEnabled";
    public static final String EMERGENCY_CONFIG_TIMER = "emergConfigTimer";

    public static final String IS_PRE_CONFIG_GROUP = "isPreConfigGroup";
    public static final String MEMBERS_NOT_ALLOWED = "MEMBERS_NOT_ALLOWED_addedGroupMembers";
    public static final String MCXGROUP_FEATURE_NOT_ALLOWED = "MCXGROUP_FEATURE_NOT_ALLOWED_mcxGrpInd";
    public static final String ASSIGN_COMMON_CONTACT_LIST_TO_SUBSCRIBERS_LIMIT_EXCEEDED_PER_REQ = "ASSIGN_COMMON_CONTACT_LIST_TO_SUBSCRIBERS_LIMIT_EXCEEDED_PER_REQ_addedMdnList";
    public static final String CAT_ACCESS_PERM_SET = "catAccessPermSet";
    public static final String CAT_ACCESS_PERM_UPDATE_TS = "catAccessPermUpdateTS";
    public static final String  HIERARCHY_ID = "hierarchy_id";
    public static final String  GEO_CODE = "geoCode";
    public static final String  GEO_CODE_LIST = "geoCodeList";


    public static final String PTT_SETTING_DOC_ID = "pttSettingDocId";
    public static final String ASSIGN_MDN_LIST = "assignMdnList";
    public static final String HIERARCHYID = "hierarchyId";
    public static final String PTT_SETTING_ID_LIST = "pttSettingIDList";
    public static final String HIERARCHY_ID_LIST = "hierarchyIdList";


    public static enum ALLOWEDSUPERVISORLIST {
        DISPATCHER("2"),
        INTEROP("3");

        String supervisorValue;

        ALLOWEDSUPERVISORLIST(String supervisorValue) {
            this.supervisorValue = supervisorValue;
        }

        public String value() {
            return this.supervisorValue;
        }
    }

    public static enum GROUP_BROADCASTER_VALUES {
        BROADCASTER("1"),
        NON_BROADCASTER("1");

        String broadcasterValue;

        GROUP_BROADCASTER_VALUES(String broadcasterValue) {
            this.broadcasterValue = broadcasterValue;
        }

        public String value() {
            return this.broadcasterValue;
        }
    }

    public static final String SUPERVISOR_DEFAULT_VALUE = "0";
    public static final String CONTACT_PAIRING_DEFAULT_VALUE = "false";
    public static final String GROUP_TYPE_DEFAULT_VALUE = "1";
    public static final String GROUP_TYPE_MODIFY_DEFAULT_VALUE = "0";
    public static final String BROADCASTER_DEFAULT_VALUE = "0";
    public static final String OVERRIDEDND_DEFAULT_VALUE = "1";
    public static final String OVERRIDEDND_NOT_MODIFIED_VALUE = "-1";
    public static final String AVATAR_DEFAULT_VALUE = "-1";
    public static final String LOCWATCHER_DEFAULT_VALUE = "0";
    public static final String VIDEOPERMISSION_DEFAULT_VALUE = "0";
    public static final String IS_OSM_AUTHORIZED_DEFAULT_VALUE = "0";
    public static final String EMERGENCY_DEFAULT_VALUE = "0";
    public static final String EMERGENCY_EMPTY_VALUE = "-1";
    public static final String EMERGENCY_INITIATE_DISABLED = "0";
    public static final int CAT_SELECTED = 2;
    public static final String DEFAULT_MCX_GRP_VALUE = "0";
    public static final String IS_MCX_GROUP = "1";
    public static final String AUTHORIZED_LARGE_TG_DEFAULT_VALUE = "1";
    public static final int CLIENT_TYPE_DESKTOP_CLIENT = 2;
    public static final int CLIENT_TYPE_DISPATCH_CLIENT = 3;
    public static final int CLIENT_TYPE_WI_FI_ONLY = 5;
    public static final int CLIENT_TYPE_HANDSET_ONLY = 1;
    public static final int CLIENT_TYPE_INTEROP_ONLY = 4;
    public static final int CLIENT_TYPE_3RD_PARTY_POC = 6;
    public static final int CLIENT_TYPE_CROSS_CARRIER_PTTCLIENT = 10;
    public static final int CLIENT_TYPE_PTT_RADIO_HANDSET = 14;
    public static final int CLIENT_TYPE_PTT_RADIO_CROSS_CARRIER = 15;
    public static final int CLIENT_TYPE_PTT_RADIO_WIFI_ONLY = 16;


    public static final int MESSAGE_ID_DESKTOP_CLIENT = 1;
    public static final int MESSAGE_ID_DISPATCH_CLIENT = 2;
    public static final int MESSAGE_ID_WI_FI_ONLY = 3;
    public static final int MESSAGE_ID_HANDSET_ONLY = 4;
    public static final int MESSAGE_ID_INTER_OP_ONLY = 5;
    public static final int MESSAGE_ID_WI_FI_WITH_PSEUDOMDN = 7;
    public static final int MESSAGE_ID_DESKTOP_WITH_PSEUDOMDN = 8;
    public static final int MESSAGE_ID_DISPATCH_WITH_PSEUDOMDN = 9;
    public static final int MESSAGE_ID_3RD_PARTY_POC_CLIENT = 10;
    public static final int MESSAGE_ID_3RD_PARTY_POC_CLIENT_WITH_PSEUDOMDN = 11;
    public static final int MESSAGE_ID_CROSS_CARRIER_PTTCLIENT_WITH_PSEUDOMDN = 12;
    public static final int MESSAGE_ID_MOBILE_API_CLIENT_FOR_IDS = 13;
    public static final int MESSAGE_ID_MOBILE_API_CLIENT_FOR_PSEUDOMDN = 14;
    public static final int MESSAGE_ID_THIRD_PARTY_DISPATCHER = 15;
    public static final int MESSAGE_ID_THIRD_PARTY_DISPATCHER_CLIENT_FOR_PSEUDOMDN = 16;
    //LMR client type changes
    public static final int MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT = 17;
    public static final int MESSAGE_ID_PTT_RADIO_HANDSET_CLIENT_WITH_PSEUDOMDN = 18;
    public static final int MESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT = 19;
    public static final int MMESSAGE_ID_PTT_RADIO_CROSS_CARRIER_CLIENT_WITH_PSEUDOMDN = 20;
    public static final int MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT = 21;
    public static final int MESSAGE_ID_PTT_RADIO_WIFI_ONLY_CLIENT_WITH_PSEUDOMDN = 22;

    public static final int MESSAGE_ID_PTT_CROSS_CARRIER_PTTCLIENT = 23;

    public static final int MESSAGE_ID_THRIDPARTY_ACCOUNT_MAIL = 676;
    public static final int MESSAGE_ID_THRIDPARTY_TRK_MATERIAL = 681;
    //Corporate Activation Constats
    public static final String EMAIL_TAG_ACTIVATION_CODE = "ACT_CODE";
    public static final String EMAIL_TAG_ACTIVATION_CODE_EXP_DAYS = "ACT_CODE_EXP_DAYS";
    public static final String EMAIL_TAG_ACTIVATION_CODE_EXP_TIME = "ACT_CODE_EXP_TIME";
    public static final String DOL_EMAIL_ACT_TAG = "$$ACT_CODE$$";
    public static final String DOL_EMAIL_ACT_CODE_EXP_DAYS = "$$ACT_CODE_EXP_DAYS$$";
    public static final String DOL_EMAIL_ACT_CODE_EXP_TIME = "$$ACT_CODE_EXP_TIME$$";
    public static final String DOL_EMAIL_O_MDN = "$$O_MDN$$";
    public static final String DOL_EMAIL_O_NAME = "$$O_NAME$$";
    public static final String EMAIL_TAG_O_MDN = "O_MDN";
    public static final String EMAIL_TAG_O_NAME = "O_NAME";
    public static final String EMAIL_ADDRESS = "eMailAddress";
    //Constants for mailclient  config.

    public static final String DEFAULT_EMAIL_ACCOUNT_ID = "DEFAULT_EMAIL_ACCOUNT_ID";

    //TRK email constants
    public static final String EMAIL_TAG_USER_ID = "USER_ID";
    public static final String EMAIL_TAG_TRK_MATERIAL = "TRK_MATERIAL";
    public static final String EMAIL_TAG_MCX_DOMAINID = "MCX_DOMAINID";
    public static final String EMAIL_TAG_GMS_DOMAINID = "GMS_DOMAINID";
    public static final String EMAIL_TAG_CSK_SKEW = "CSK_SKEW";
    public static final String EMAIL_TAG_PCK_SKEW = "PCK_SKEW";
    public static final String EMAIL_TAG_GMK_SKEW = "GMK_SKEW";


    public static final String DOL_EMAIL_USER_ID = "$$USER_ID$$";
    public static final String DOL_EMAIL_TRK_MATERIAL = "$$TRK_MATERIAL$$";
    public static final String DOL_EMAIL_MCX_DOMAINID = "$$MCX_DOMAINID$$";
    public static final String DOL_EMAIL_GMS_DOMAINID = "$$GMS_DOMAINID$$";
    public static final String DOL_EMAIL_CSK_SKEW = "$$CSK_SKEW$$";
    public static final String DOL_EMAIL_PCK_SKEW = "$$PCK_SKEW$$";
    public static final String DOL_EMAIL_GMK_SKEW = "$$GMK_SKEW$$";

    //CRI Account Mail Constants
    public static final String EMAIL_TAG_NETWORK_NAME = "NETWORK_NAME";
    public static final String EMAIL_TAG_MCS_TEMP_PASSWORD = "MCS_TEMP_PASSWORD";
    public static final String EMAIL_TAG_MC_ID = "MC_ID";
    public static final String EMAIL_MCS_DIGEST_PASSWORD = "MCS_DIGEST_PASSWORD";
    public static final String EMAIL_TAG_DEVICE_IMPI = "DEVICE_IMPI";
    public static final String EMAIL_DEVICE_IMPU = "DEVICE_IMPU";
    public static final String EMAIL_TAG_MCS_LOGIN_URL = "MCS_LOGIN_URL";


    public static final String DOL_EMAIL_NETWORK_NAME = "$$NETWORK_NAME$$";
    public static final String DOL_EMAIL_MC_ID = "$$MC_ID$$";
    public static final String DOL_EMAIL_MCS_TEMP_PASSWORD = "$$MCS_TEMP_PASSWORD$$";
    public static final String DOL_EMAIL_MCS_DIGEST_PASSWORD = "$$MCS_DIGEST_PASSWORD$$";
    public static final String DOL_EMAIL_DEVICE_IMPI = "$$DEVICE_IMPI$$";
    public static final String DOL_EMAIL_DEVICE_IMPU = "$$DEVICE_IMPU$$";
    public static final String DOL_EMAIL_MCS_LOGIN_URL = "$$MCS_LOGIN_URL$$";

    //constants for log manager initialization
    public static final String LOG_PROPS_FILE = "logPropsFile";
    public static final String LOG_WATCH_DELAY = "logWatchDelay";
    public static final String ACTIVE_REL_DIR = "activeRelDir";
    public static final long LOG_WATCH_DELAY_DEFAULT_VALUE = 600000;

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
    public static final String BUSINESS_ERROR_CODE = "business-errorcode";
    public static final String SEVERITY = "severity";
    public static final String ERROR_STATUS_CODE = "status-code";
    public static final String HTTP_STATUS_CODE = "http-status-code";
    public static final String ERROR_MSG = "message";
    public static final String ERROR_MSG_ABV = "msg";
    public static final String F_CODE = "fcode";
    public static final String ATTRIBUTE = "attribute";

    public static final String ERROR_LEVEL = "0";
    public static final String INVALID_INPUT = "Invalid input";

    public static final String UPGRADE_STATUS = "UPGRADE_STATUS";
    public static final String FROM_RELEASE_TAG_VERSION  = "FROM_RELEASE_TAG_VERSION";
    public static final String TO_RELEASE_TAG_VERSION = "TO_RELEASE_TAG_VERSION";
    public static final int TARGET_RELEASE_TAG_VERSION = 131;

    public static final String CORPSOAP_GET_API_OPTIMIZATION = "CORPSOAP_GET_API_OPTIMIZATION";
    public static final String CORPSOAP_MAX_HTTP_NIO_THREADS = "CORPSOAP_MAX_HTTP_NIO_THREADS";
    public static final int CORPSOAP_MAX_HTTP_NIO_THREADS_DEFAULT = 200;
    public static final String MESSAGE_TYPE = "MESSAGE_TYPE";
    public static final String SRC_QUEUE = "WEBCORPQ";
    public static final String DEST_QUEUE = "XDMCORPQ";
    public static final String SYNC = "true";
    public static final String ADD_EXTERNAL_OPERATION = "ADDEXTERNALCONTACT";
    public static final String CREATE_GROUP = "CREATEGROUP";
    public static final String GROUP_CAMPED = "2";
    public static final String GROUP_NOT_CAMPED = "1";
    public static final String GROUP_PROFILE_TYPE = "grpProfileType";
    public static final String ID_KEY = "idKey";
    public static final String EXT_ID = "extId";
    public static final String STATUS = "status";
    public static final String ID_NAME = "idName";
    public static final String ALIAS_NAME = "alias";

    //Constants for the contants in validation xml file
    public static final String ERROR_LABEL = "KNEC-WPT-WS-";
    public static final String ERROR_CODE_SUCCESS = "KNEC-WPT-WS-SUCCESS";
    public static final String ERROR_CODE_INVALID_INPUT = "KNEC-WPT-WS-PARAM_VALIDATION_FAILED";
    public static final String ERROR_CODE_INVALID_REQ_LIST = "KNEC-WPT-WS-PARAM-LIST-EXCEEDED";
    public static final String ERROR_CODE_INVALID_VALIDATION_RULE = "KNEC-WPT-WS-INVALID_VALIDATION_RULE";
    public static final String ERROR_CODE_DB_ERROR_OR_SERVER_NOT_REACHABLE = "KNEC-WPT-WS-DB-ERROR-OR-SERVER-NOT-REACHABLE";
    public static final String ERROR_CODE_INVALIDSUBSCRIBER = "KNEC-WPT-WS-INVALID-SUBSCRIBER";
    public static final String ERROR_CODE_INTERNAL_PROCESSING_FAILURE = "KNEC-WPT-WS-INTERNAL-PROCESSING-FAILURE";
    public static final String IDM_MULTIPLE_REQUESTS_ERR0R = "KNEC-WPT-WS-IDM-MULTIPLE-REQUESTS-ERROR";

    public static final String ERROR_CODE_REQUEST_TIMED_OUT = "KNEC-WPT-WS-REQUEST-TIMED-OUT";

    public static final String ERROR_CODE_PROFILE_DOES_NOT_EXIST = "KNEC-WPT-WS-CORP-DOES-NOT-EXIST-ERROR";
    public static final String ERROR_CODE_CONTACT_DOES_NOT_EXIST = "KNEC-WPT-WS-CONTACT-DOES-NOT-EXIST-ERROR";
    public static final String ERROR_CODE_SUB_LIST_DOESNOT_EXIST = "KNEC-WPT-WS-SUB-LIST-DOES-NOT-EXIST-ERROR";

    private static final String ERROR_CODE_SUBLIST_COUNT_EXCEEDED = "KNEC-WPT-WS-SUBLIST-COUNT-LIMIT-EXCEEDED";
    public static final String ERROR_CODE_INVALID_POC_SUBSCRIBER = "KNEC-WPT-WS-INVALID-POC-SUBSCRIBER-ERROR";
    //public static final String ERROR_CODE_SUBLIST_NOT_MAPPED_TO_SUBSCRIBER = "KNEC-WPT-WS-SUBLIST-NOT-MAPPED-TO-SUBSCRIBER-ERROR";
    public static final String ERROR_CODE_SUBLIST_CONTACT_LIMIT_EXCEEDED = "KNEC-WPT-WS-SUBLIST-CONTACT-LIMIT-EXCEEDED";
    public static final String ERROR_CODE_INVALID_SUBSCRIBER_SUBLISTS = "KNEC-WPT-WS-INVALID-SUBSCRIBER-SUBLISTS";
    public static final String SUBSCRIBER_DOES_NOT_BELONG_TO_CORP = "KNEC-WPT-WS-SUBSCRIBER-NOT-PART-OF-CORP-ERROR";

    public static final String SOURCE_AND_TARGET_NOT_PART_OF_SAME_CORP = "KNEC-WPT-WS-SOURCE-AND-TARGET-NOT-PART-OF-SAME-CORP-ERROR";

    public static final String SOURCE_AND_TARGET_NOT_HAVE_OF_SAME_TIER_PACKAGE = "KNEC-WPT-WS-SOURCE-AND-TARGET-NOT-HAVE-OF-SAME-TIER-PACKAGE-ERROR";

    public static final String SOURCE_AND_TARGET_HAVE_NOT_COMPATIBLE_CLIENT_TYPE = "KNEC-WPT-WS-SOURCE-AND-TARGET-HAVE-NOT-COMPATIBLE-CLIENT-TYPE-ERROR";

    public static final String ERROR_CODE_MAX_CONTACT_SIZE_REACHED = "KNEC-WPT-WS-MAX-CONTACT-SIZE-REACHED-ERROR";
    //public static final String ERROR_CODE_SUBLIST_ALREADY_MAPPED = "KNEC-WPT-WS-SUBLIST-ALREADY-MAPPED-ERROR";
    public static final String ERROR_CODE_INVALID_SUBSCRIBER_CONTACTS = "KNEC-WPT-WS-INVALID_SUBSCRIBER_CONTACTS-ERROR";
    public static final String NO_CHANGE_IN_DOCUMENT_SINCE_LAST_FETCH = "KNEC-WPT-WS-DOCUMENT-UPTO-DATE-ERROR";
    public static final String DOCUMENT_DOES_NOT_MATCH = "KNEC-WPT-WS-VERSION-ID-MISMATCH-ERROR";
    public static final String ERROR_CODE_MAX_SUBSCRIBER_CONTACTS_EXCEEDED = "KNEC-WPT-WS-MAX-CONTACT-SIZE-REACHED-ERROR";
    public static final String ERROR_CODE_SUBLIST_LIST_DOES_NOT_EXIST = "KNEC-WPT-WS-SUBLIST_LIST_DOES_NOT_EXIST";
    public static final String SUBLIST_DOES_NOT_BELONG_TO_CORP = "KNEC-WPT-WS-SUBLIST-DOES-NOT-BELONG-TO-CORP";
    public static final String ERROR_CODE_NO_SUBLIST_DISTRIBUTION_FOUND = "KNEC-WPT-WS-NO-DISTRIBUTION-FOR-SUBLIST";
    public static final String ERROR_CODE_SUBLIST_ALREADY_EXISTS = "KNEC-WPT-WS-SUBLIST-ALREADY-EXISTS";
    public static final String ERROR_SUBLISTS_SUBSCRIBER_CONTACT_DOES_NOT_EXIST = "KNEC-WPT-WS-SUBLIST-SUBSCRIBER-DOES-NOT-EXIST";
    public static final String ERROR_CODE_INVALID_EXT_SUBSCRIBERS = "KNEC-WPT-WS-INVALID-EXT-SUBSCRIBERS";
    public static final String ERROR_GROUP_MEMBERS_LIST_DOES_NOT_EXIST = "KNEC-WPT-WS-GROUP-MEMBERS-LIST-DOES-NOT-EXIST";
    public static final String SAME_CORPORATE_MEMBERS_FOUND = "KNEC-WPT-WS-SAME-CORPORATE-MEMBERS-FOUND";
    public static final String EXTERNAL_MEMBER_EXISTS_FOR_CORPORATION = "KNEC-WPT-WS-EXTERNAL-MEMBERS-EXISTS-FOR-CORPORATION";
    public static final String MDN_DOESNOT_BELONG_TO_GROUP = "KNEC-WPT-WS-MDN-DOESNOT-BELONG-TO-GROUP";
    public static final String MEMBER_CANNOT_ACCESS_GROUP = "KNEC-WPT-WS-MEMBER-CANNOT-ACCESS-GROUP";
    public static final String EXTERNAL_CONTACT_COUNT_EXCEEDED = "KNEC-WPT-WS-EXTERNAL-CONTACT-COUNT-EXCEEDED";
    public static final String INVALID_SUBSCRIPTION_TYPE = "KNEC-WPT-WS-INVALID-SUBSCRIPTION-TYPE";
    public static final String ERROR_CODE_GROUP_DOES_NOT_EXIST = "KNEC-WPT-WS-GROUP-DOES-NOT-EXIST";
    //public static final String ERROR_CODE_NO_GROUP_EXISTS = "KNEC-WPT-WS-NO-GROUP-EXISTS";
    public static final String ERROR_CODE_MAX_GROUP_SIZE_REACHED = "KNEC-WPT-WS-GROUP-MEMBER-LIMIT-EXCEEDED";
    public static final String ERROR_CODE_GROUP_ALREADY_EXIST = "KNEC-WPT-WS-GROUP-ALREADY_EXIST";
    public static final String ERROR_CODE_MAX_GROUPS_REACHED = "KNEC-WPT-WS-MAX-GROUPS-REACHED";
    public static final String MIN_GROUP_MEMBER_LIMIT_ERROR = "KNEC-WPT-WS-MINIMUM-MEMBER";
    public static final String MAX_GROUPS_PER_MEM_REACHED = "KNEC-WPT-WS-MAX-GROUPS-PER-MEM-REACHED";
    public static final String GROUP_MEMBER_DOES_NOT_EXIST = "KNEC-WPT-WS-MAX-GROUP-MEMBER-DOES-NOT-EXIST";
    public static final String ERROR_CODE_NO_GROUP_EXISTS_FOR_SUBSCRIBER = "KNEC-WPT-WS-ERROR-CODE-NO-GROUP-EXISTS-FOR-SUBSCRIBER";
    public static final String SUBSCRIBER_NOT_PART_CORP_NOR_EXTERNAL = "KNEC-WPT-WS-ERROR-SUBSCRIBER-NOT-PART-CORP-NOR-EXTERNAL";
    public static final String UNAUTHORISED_CORPORATE = "KNEC-WPT-WS-UNAUTHORISED-CORPORATE";
    public static final String MINIMUM_SUBLIST_MEM_LIMIT_NOT_STATISFIED = "KNEC-WPT-WS-MINIMUM-MEMBER";
    public static final String EXTERNAL_CONTACT_CANNOT_BE_SUPERVISOR = "KNEC-WPT-WS-EXTERNAL-SUPERVISOR-NOT-ALLOWED";
    public static final String SUPERVISOR_DOES_NOT_EXIST_FOR_GROUP = "KNEC-WPT-WS-SUPERVISOR-NOT-EXIST-FOR-GROUP";
    public static final String DISPATCHER_DOES_NOT_EXIST_FOR_GROUP = "KNEC-WPT-WS-DISPATCHER-NOT-EXIST-FOR-GROUP";
    public static final String MAXIMUM_DISPATCHER_EXCEEDED_FOR_DISPATCH_GROUP = "KNEC-WPT-WS-MAXIMUM_DISPATCHER-EXCEEDED-FOR-GROUP";
    public static final String DISPATCHER_NOT_A_DISPATCH_CLIENT = "KNEC-WPT-WS-DISPATCHER-NOT-DISPATCH-CLIENT";
    public static final String DISPATCHER_NOT_ALLOWED_IN_STANDARD_GRP = "KNEC-WPT-WS-DISPATCHER-NOT-ALLOWED-IN-STANDARD-GRP";
    public static final String EXTERNAL_CONTACT_CANNOT_BE_DISPATCHER = "KNEC-WPT-WS-EXTERNAL-CONTACT-CANNOT-BE-DISPATCHER";
    public static final String DISPATCHER_SUBSCRIBER_CANNOT_BE_PART_OF_SUBLIST = "KNEC-WPT-WS-DISPATCHER-SUBSCRIBER-CANNOT-BE-PART-OF-SUBLIST";
    //public static final String SUBSCRIBERS_EMAIL_NOT_FOUND = "KNEC-WPT-WS-SUBSCRIBERS_EMAIL_NOT_FOUND";
    public static final String DEACTIVATED_SUBSCRIBERS_NOT_ALLOWED = "KNEC-WPT-WS-DEACTIVATED_SUBSCRIBERS_NOT_ALLOWED";
    //public static final String PARTIAL_SUCCESS_SENDING_MAIL_FAILURE = "KNEC-WPT-WS-PARTIAL_SUCCESS_SENDING_MAIL_FAILURE";
    public static final String MAX_CONTACT_PER_REQUEST_EXCEEDED = "KNEC-WPT-WS-MAX-CONTACT-PER-REQUEST-EXCEEDED";
    public static final String MAX_DISPATCH_GROUP_LIMIT_EXCEEDED = "KNEC-WPT-WS-MAX-DISPATCH-GROUP-LIMIT-EXCEEDED";
    public static final String MAX_DISPATCH_GROUP_MEM_LIMIT_EXCEEDED = "KNEC-WPT-WS-MAX-MAX-DISPATCH-GROUPS-MEM-REACHED";
    public static final String DISPTACH_GROUP_FEATURE_DISABLED = "KNEC-WPT-WS-DISPTACH-FEATURE-DISABLED";
    public static final String DISPATCH_MEMBER_PROPERTY_CANNOT_CHANGE = "KNEC-WPT-WS-DISPTACH-MEMBER-PROPERTY-CANNOT-CHANGE";
    public static final String INVALID_SUBSCRIBER_CLIENT_TYPE = "KNEC-WPT-WS-INVALID_SUBSCRIBER_CLIENT_TYPE";
    public static final String DISPATCHER_SUBSCRIBER_CANNOT_BE_ADDED_AS_EXTERNAL_CONTACT = "KNEC-WPT-WS-DISPATCHER-SUBSCRIBER-CANNOT-BE-ADDED-AS-EXTERNAL-CONTACT";
    public static final String INTEROP_NOT_A_INTEROP_CLIENT = "KNEC-WPT-WS-INTEROP-NOT-INTEROP-CLIENT";
    public static final String EXTERNAL_CONTACT_CANNOT_BE_INTEROP = "KNEC-WPT-WS-IEXTERNAL-CONTACT-CANNOT-BE-INTEROP";
    public static final String MULTIPLE_INTEROP_NOT_ALLOWED_FOR_GROUP = "KNEC-WPT-WS-MULTIPLE-INTEROP-NOT-ALLOWED-FOR-GROUP";
    public static final String INTEROP_SUBSC_CANNOT_BE_PART_OF_MULTIPLE_GRP = "KNEC-WPT-WS-INTEROP-SUBSC-CANNOT-BE-PART-OF-MULTIPLE-GRP";
    public static final String INTEROP_SUBS_CANNOT_ADDED_IN_CONTACT = "KNEC-WPT-WS-INTEROP-SUBS-CANNOT-ADDED-IN-CONTACT";
    public static final String INTEROP_MEMBER_PROPERTY_CANNOT_CHANGE = "KNEC-WPT-WS-INTEROP-MEMBER-PROPERTY-CANNOT-CHANGE";
    // public static final String GROUP_TYPE_CHG_NOT_ALLOWED = "KNEC-WPT-WS-GROUP-TYPE-CHG-NOT-ALLOWED";

    public static final String SENDING_MAIL_FAILURE = "KNEC-WPT-WS-SENDING-MAIL-FAILURE";

    public static final String ERROR_CODE_INTERNAL_SERVER_ERROR = "KNEC-WPT-WS-INTERNAL_SERVER_ERROR";

    public static final String ERROR_CODE_DUPLICATE_TRANSACTION_ID = "KNEC-WPT-WS-DUPLICATE-TRANSACTION-ID";

    public static final String ERROR_CODE_AUTHZ_ACCESS_ERROR = "KNEC-WPT-WS-AUTHZ_ACCESS_ERROR";

    public static final String ERROR_CODE_TEMPORAL_PLATFORM_UNAVAILABLE = "KNEC-WPT-WS-TEMPORAL-PLATFORM-NOT-AVAILABLE";

    public static final String MAX_MEMBERS_ALLOWED_FOR_ACT_CODE = "KNEC-WPT-WS-THRESHOLD-LIMIT-REACHED-ERROR";
    public static final String ATLEAST_ONE_SHOULD_BE_PART_OF_CORP = "KNEC-WPT-WS-ATLEAST-ONE-SHOULD-BE-PART-OF-CORP";
    public static final String INVALID_ACTIVATION_KEY = "KNEC-WPT-WS-INVALID-ACTIVATION-CODE";

    public static final String SYSTEM_TGS_FEATURE_DISABLE = "KNEC-WPT-WS-SYSTEM-TGS-FEATURE-DISABLE";
    public static final String SUBS_TGS_SERVER_BIT_DISABLE = "KNEC-WPT-WS-SUBS-TGS-SERVER-BIT-DISABLE";
    public static final String OPERATION_NOT_ALLOWED_FOR_EXTERNAL_CONTACT = "KNEC-WPT-WS-OPERATION-NOTALLOWED-FOR-EXTERNAL-CONTACT";
    //public static final String MAX_GROUP_PER_SUBSCRIBER_LIMIT_REACHED = "KNEC-WPT-WS-MAX-GROUP-PER-SUBSCRIBER-LIMIT-REACHED";
    public static final String GROUP_ALREADY_CAMPED = "KNEC-WPT-WS-GROUP-ALREADY-CAMPED";
    public static final String GROUP_NOT_CAMPED_TO_SUBSCRIBER = "KNEC-WPT-WS-GROUP-NOT-CAMPED-TO-SUBSCRIBER";
    public static final String INVALID_MODIFIED_CAMPED_GRP = "KNEC-WPT-WS-INVALID-MODIFIED-CAMPED-GRP";
    public static final String INVALID_REMOVED_CAMPED_GRP = "KNEC-WPT-WS-INVALID-REMOVED-CAMPED-GRP";
    public static final String INVALID_PRIORITY_RANGE = "KNEC-WPT-WS-INVALID-PRIORITY-RANGE";
    public static final String DUPLICATE_PRIORITY = "KNEC-WPT-WS-DUPLICATE-PRIORITY";
    public static final String DUPLICATE_GROUPID = "KNEC-WPT-WS-DUPLICATE-GROUPID";
    public static final String MAX_SCAN_LIST_SIZE_EXCEEDED = "KNEC-WPT-WS-MAX-SCAN-LIST-SIZE-EXCEEDED";
    public static final String FETCH_SIZE_MAX_LIMIT = "KNEC-WPT-WS-FETCH-SIZE-MAX-LIMIT";
    public static final String LARGER_CORP_SIZE = "KNEC-WPT-WS-LARGER-CORP-SIZE";
    public static final String INVALID_EXTERNAL_SUBS_TYPE = "KNEC-WPT-WS-INVALID_EXTERNAL_SUBS_TYPE";
    public static final String MAX_EXTERNAL_SUBSCR_LIMIT = "KNEC-WPT-WS-MAX_EXTERNAL_SUBSCR_LIMIT";
    public static final String CORP_EXT_CONTACT_BIT_DISABLED = "KNEC-WPT-WS-CORP_EXT_CONTACT_BIT_DISABLED";
    public static final String CORP_CONTACT_TGS_BIT_DISABLED = "KNEC-WPT-WS-CORP_CONTACT_TGS_BIT_DISABLED";
    public static final String CORP_EXT_CONTACT_SUPERVISOR_BIT_DISABLED = "KNEC-WPT-WS-CORP_EXT_CONTACT_SUPERVISOR_BIT_DISABLED";
    public static final String CORP_EXT_CONTACT_DISP_MEMBER_BIT_DISABLED = "KNEC-WPT-WS-CORP_EXT_CONTACT_DISP_MEMBER_BIT_DISABLED";
    public static final String CORP_EXT_CONTACT_PRE_ARRANGD_GROUP_BIT_DISABLED = "KNEC-WPT-WS-CORP_EXT_CONTACT_PRE_ARRANGD_GROUP_BIT_DISABLED";
    public static final String CORP_EXT_SUBLIST_ADD_BIT_DISABLED = "KNEC-WPT-WS-CORP-EXT-SUBLIST-ADD-BIT-DISABLED";
    public static final String SCAN_LIST_INVALID_GROUP_TYPE = "KNEC-WPT-WS-SCAN_LIST_INVALID_GROUP_TYPE";
    public static final String BROADCAST_GROUP_SYS_FEATURE_DISABLED = "KNEC-WPT-WS-BROADCAST_GROUP_SYS_FEATURE_DISABLED";
    public static final String MAX_BROADCAST_GROUP_SIZE_REACHED = "KNEC-WPT-WS-MAX_BROADCAST_GROUP_SIZE_REACHED";
    public static final String EXTCONTACT_PROFILE_BROADCASTER_BIT_DISABLED = "KNEC-WPT-WS-EXTCONTACT_PROFILE_BROADCASTER_BIT_DISABLED";
    public static final String SUBSCRIBERS_BROADCASTER_FEATURE_DISABLED = "KNEC-WPT-WS-SUBSCRIBERS_BROADCASTER_FEATURE_DISABLED";
    public static final String GROUP_BROADCASTER_NOT_EXIST = "KNEC-WPT-WS-GROUP_BROADCASTER_NOT_EXIST";
    public static final String MODIFIED_MEMBER_NOT_EXIST = "KNEC-WPT-WS-GROUP_MODIFIED_MEMBER_NOT_EXIST";
    public static final String ATLEAST_ONE_BROADCSTER_REQUIRED = "KNEC-WPT-WS-ATLEAST_ONE_BROADCSTER_REQUIRED";
    public static final String SERVER_BUSY = "KNEC-WPT-WS-SERVER_BUSY";
    public static final String MEMBER_MDN_INVALID_CLIENT_TYPE = "KNEC-WPT-WS-MEMBER_MDN_INVALID_CLIENT_TYPE";
    public static final String GROUP_MDN_LIMIT_EXCEEDED = "KNEC-WPT-WS-GROUP_MDN_LIMIT_EXCEEDED";
    public static final String GROUP_MDN_EXISTS_IN_GROUP = "KNEC-WPT-WS-GROUP_MDN_EXISTS_IN_GROUP";
    public static final String CORPORATE_NOT_LINKED = "KNEC-WPT-WS-CORPORATE_NOT_LINKED";
    public static final String CUSTOM_NOT_INSTALLED = "KNEC-WPT-WS-CUSTOM_NOT_INSTALLED";
    public static final String INVALID_CLIENT_TYPE_FOR_ADD_EXTERNAL_CONTACT = "KNEC-WPT-WS-INVALID_CLIENT_TYPE_FOR_ADD_EXTERNAL_CONTACT";
    public static final String HANDSET_SUBSCRIBERS_MISSSING = "KNEC-WPT-WS-NO_HANDSET_SUBSCRIBERS";
    public static final String INVALID_CHANNEL_RANGE = "KNEC-WPT-WS-INVALID-CHANNEL-RANGE";
    public static final String DUPLICATE_CHANNEL = "KNEC-WPT-WS-DUPLICATE-CHANNEL";
    public static final String MAX_CHANNEL_LIST_SIZE_EXCEEDED = "KNEC-WPT-WS-MAX-CHANNEL-LIST-SIZE-EXCEEDED";
    public static final String INVALID_CHANNEL = "KNEC-WPT-WS-INVALID-CHANNEL";
    public static final String GROUP_ALREADY_CHANNELED = "KNEC-WPT-WS-GROUP-ALREADY-CHANNELED";
    //public static final String GROUP_NOT_CAMPED_TO_SUBSCRIBER = "KNEC-WPT-WS-GROUP-NOT-CAMPED-TO-SUBSCRIBER";
    public static final String INVALID_MODIFIED_CHANNEL_GRP = "KNEC-WPT-WS-INVALID-MODIFIED-CHANNEL-GRP";
    public static final String INVALID_REMOVED_CHANNEL_GRP = "KNEC-WPT-WS-INVALID-REMOVED-CHANNEL-GRP";
    public static final String SUBS_NOT_A_BROADCASTER = "KNEC-WPT-WS-SUBS-NOT-BROADCASTER";
    public static final String BCGROUP_NOT_ALLOWED_IN_SCANLIST = "KNEC-WPT-WS-BCGROUP-NOT-ALLOWED-SCANLIST";
    public static final String LOCWATCHER_DISABLED_SYSTEM_LEVEL = "KNEC-WPT-WS-LOCWATCHER-DISABLED-SYSTEM-LEVEL";
    public static final String INVALID_CLIENT_TYPE_FOR_LOCWATCHER = "KNEC-WPT-WS-INVALID-CLIENT-TYPE-FOR-LOCWATCHER";
    public static final String CORP_EXT_CONTACT_LOCWATCHER_BIT_DISABLED = "KNEC-WPT-WS-CORP-EXT-CONTACT-LOCWATCHER-BIT-DISABLED";
    public static final String MAXIMUM_LOCWATCHER_EXCEEDED_FOR_GROUP = "KNEC-WPT-WS-MAXIMUM-LOCWATCHER-EXCEEDED-FOR-GROUP";
    public static final String SYSTEM_LEVEL_CONVERGED_CLIENT_FEATURE_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-CONVERGED-CLIENT-FEATURE-DISABLED";
    public static final String NO_CHANGE_IN_CLIENT_TYPE = "KNEC-WPT-WS-NO-CHANGE-IN-CLIENT-TYPE";
    public static final String CLIENT_TYPE_DISABLED = "KNEC-WPT-WS-CLIENT-TYPE-DISABLED";
    public static final String ERROR_INVALID_REQUEST = "KNEC-WPT-WS-INVALID_REQUEST_DATA";
    public static final String WEB_DISPATCHER_DISABLED_SYSTEM_LEVEL = "KNEC-WPT-WS-WEB-DISPATCHER-DISABLED-SYSTEM-LEVEL";
    public static final String USER_ID_EXISTS = "KNEC-WPT-WS-USER-ID-EXISTS";
    public static final String DISPATCH_TYPE_NOT_SET = "KNEC-WPT-WS-DISPATCH-TYPE-NOT-SET";
    public static final String USER_ID_NOT_EXISTS = "KNEC-WPT-WS-USER-ID-NOT-EXISTS";
    public static final String MAX_SG_PATCH_MDN_PER_GROUP_LIMIT_REACHED = "KNEC-WPT-WS-MAX-SG-PATCH-MDN-PER-GROUP-LIMIT-REACHED";
    public static final String SG_AND_SG_PATCH_MDN_CANNOT_BE_PART_OF_SAME_GROUP = "KNEC-WPT-WS-SG-AND-SG-PATCH-MDN-CANNOT-BE-PART-OF-SAME-GROUP";
    public static final String AMBIENT_LISTENING_DISABLED_FOR_AUTHORIZED_MDN = "KNEC-WPT-WS-AMBIENT-LISTENING-DISABLED-FOR-AUTHORIZED-MDN";
    public static final String DISCRETE_LISTENING_DISABLED_FOR_AUTHORIZED_MDN = "KNEC-WPT-WS-DISCRETE-LISTENING-DISABLED-FOR-AUTHORIZED-MDN";
    public static final String USER_CHECK_DISABLED_FOR_AUTHORIZED_MDN = "KNEC-WPT-WS-USER-CHECK-DISABLED-FOR-AUTHORIZED-MDN";
    public static final String USER_DISABLED_FOR_AUTHORIZED_MDN = "KNEC-WPT-WS-USER-DISABLED-FOR-AUTHORIZED-MDN";
    public static final String AMBIENT_LISTENING_FOR_TARGET_MDN = "KNEC-WPT-WS-AMBIENT-LISTENING-FOR-TARGET-MDN";
    public static final String USER_CHECK_DISABLED_FOR_TARGET_MDN = "KNEC-WPT-WS-USER-CHECK-DISABLED-FOR-TARGET-MDN";
    public static final String AUTH_MDN_DOES_NOT_HAVE_TARGET_MDN_AS_CONTACT = "KNEC-WPT-WS-AUTH-MDN-DOES-NOT-HAVE-TARGET-MDN-AS-CONTACT";
    public static final String TARGET_MDN_DOES_NOT_HAVE_AUTH_MDN_AS_CONTACT = "KNEC-WPT-WS-TARGET-MDN-DOES-NOT-HAVE-AUTH-MDN-AS-CONTACT";
    public static final String SYSTEM_LEVEL_AMBIENT_LISTENING_FEATURE_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-AMBIENT-LISTENING-FEATURE-DISABLED";
    public static final String SYSTEM_LEVEL_DISCRETE_LISTENING_FEATURE_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-DISCRETE-LISTENING-FEATURE-DISABLED";
    public static final String SYSTEM_LEVEL_USER_CHECK_FEATURE_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-USER-CHECK-FEATURE-DISABLED";
    public static final String SYSTEM_LEVEL_USER_SERVICE_FEATURE_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-USER-SERVICE-FEATURE-DISABLED";
    public static final String SYSTEM_LEVEL_EMERGENCY_FEATURE_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-EMERGENCY_FEATURE_DISABLED";
    public static final String EMERGENCY_FEATURE_BIT_DISABLED = "KNEC-WPT-WS-EMERGENCY-FEATURE-BIT-DISABLED";
    public static final String DESTINATION_NOT_BELONGS_TO_SUBS_CONTACT_LIST = "KNEC-WPT-WS-DESTINATION-NOT-BELONGS-TO-SUBS-CONTACT-LIST";
    public static final String BROADCAST_GROUP_NOT_ALLOWED_AS_DESTINATIONS = "KNEC-WPT-WS-BROADCAST-GROUP-NOT-ALLOWED-AS-DESTINATIONS";
    public static final String SUBS_DOES_NOT_EXISTS_IN_PROVIDED_DESTINATION_GROUP = "KNEC-WPT-WS-SUBS-DOES-NOT-EXISTS-IN-PROVIDED-DESTINATION-GROUP";
    public static final String PRIMARY_DESTINATION_IS_EMPTY = "KNEC-WPT-WS-SYSTEM-LEVEL-PRIMARY-DESTINATION-IS-EMPTY";
    public static final String REMOTE_EMERGENCY_DISABLED_FOR_AUTHORIZED_MDN = "KNEC-WPT-WS-REMOTE-EMERGENCY-DISABLED-FOR-AUTHORIZED-MDN";
    public static final String REMOTE_EMERGENCY_DISABLED_FOR_TARGET_MDN = "KNEC-WPT-WS-REMOTE-EMERGENCY-DISABLED-FOR-TARGET-MDN";
    public static final String SWITCHING_NOT_ALLOWED = "KNEC-WPT-WS-SWITCH-NOT-ALLOWED";
    public static final String SUBSCRIBER_IS_NOT_USER_LICENSE_TYPE = "KNEC-WPT-WS-SUBSCRIBER-IS-NOT-USER-LICENSE-TYPE";
    public static final String ALIAS_MDN_EXISTS = "KNEC-WPT-WS-ALIAS-MDN-EXISTS";
    public static final String VENDOR_ID_MISMATCH = "KNEC-WPT-WS-VENDOR-ID-MISMATCH";
    public static final String SUBSCRIBER_IS_USER_LICENSE_TYPE = "KNEC-WPT-WS-SUBSCRIBER-IS-USER-LICENSE-TYPE";
    public static final String ALIAS_MDN_DOES_NOT_EXISTS = "KNEC-WPT-WS-ALIAS-MDN-DOES-NOT-EXISTS";
    public static final String USER_ID_DOES_NOT_EXISTS = "KNEC-WPT-WS-USER-ID-DOES-NOT-EXISTS";
    public static final String INVALID_CLIENT_PASSWORD = "KNEC-WPT-WS-INVALID-CLIENT-PASSWORD";
    public static final String EMERGENCY_DESTINATION_MAPPING_EXISTS_FOR_CONTACT = "KNEC-WPT-WS-EMERGENCY-DESTINATION-MAPPING-EXISTS-FOR-CONTACT";
    public static final String EMERGENCY_DESTINATION_MAPPING_EXISTS_FOR_GROUP = "KNEC-WPT-WS-EMERGENCY-DESTINATION-MAPPING-EXISTS-FOR-GROUP";
    public static final String OIDC_PROFILE_NOT_FOUND = "KNEC-WPT-WS-OIDC-PROFILE-NOT-FOUND";
    public static final String ADDITIONAL_TALK_GROUP_NOT_EXISTS = "KNEC-WPT-WS-ADDITIONAL-TALK-GROUP-NOT-EXISTS";
    public static final String ADDITIONAL_TALK_GROUP_EXITS = "KNEC-WPT-WS-ADDITIONAL-TALK-GROUP-EXITS";
    public static final String MAX_ZONE_REACHED = "KNEC-WPT-WS-MAX-ZONE-REACHED";
    public static final String MAX_CHANNEL_REACHED = "KNEC-WPT-WS-MAX-CHANNEL-REACHED";
    public static final String SAME_ZONE_CHANNEL_CAN_NOT_BE_USED_TWICE = "KNEC-WPT-WS-SAME-ZONE-CHANNEL-CAN-NOT-BE-USED-TWICE";
    public static final String DEST_TYPE_NOT_ALLOWED = "KNEC-WPT-WS-DEST-TYPE-NOT-ALLOWED";
    public static final String EMERG_INIT_PERMISSION_ENABLED = "KNEC-WPT-WS-EMERG-INIT-PERMISSION-ENABLED";
    public static final String LOCWATCHER_NOT_ALLOWED_LARGE_GROUP = "KNEC-WPT-WS-LOCWATCHER_NOT_ALLOWED_LARGE_GROUP";
    public static final String MAX_LARGE_GROUP_PER_CORP_EXCEEDED = "KNEC-WPT-WS-MAX_LARGE_GROUP_PER_CORP_EXCEEDED";
    public static final String MAX_LARGE_BCGROUP_PER_CORP_EXCEEDED = "KNEC-WPT-WS-MAX_LARGE_BCGROUP_PER_CORP_EXCEEDED";
    public static final String MAX_LARGE_GROUP_PER_SYSTEM_EXCEEDED = "KNEC-WPT-WS-MAX_LARGE_GROUP_PER_SYSTEM_EXCEEDED";
    public static final String ADDITIONAL_TALK_GROUP_NOT_ALLOWED_FOR_NON_BROADCASTER = "KNEC-WPT-WS-ADDITIONAL-TALK-GROUP-NOT-ALLOWED-FOR-NON-BROADCASTER";
    public static final String COMMAND_PACKAGE_ASSIGNED = "KNEC-WPT-WS-COMMAND-PACKAGE-ASSIGNED";
    public static final String SCAN_LIST_EXISTS = "KNEC-WPT-WS-SCAN-LIST-EXISTS";
    public static final String GROUP_EXISTS = "KNEC-WPT-WS-GROUP-EXISTS";
    public static final String INVALID_ZONE = "KNEC-WPT-WS-INVALID-ZONE-FOR-LEGACY-SUBS";
    public static final String MAX_STATUS_MSG_PER_OSM_LIST_DB_EXCEEDED = "KNEC-WPT-WS-MAX-STATUS-MSG-PER-OSM-LIST-DB-EXCEEDED";
    public static final String MAX_OSM_SHORT_TEXT_LENGTH_EXCEEDED = "KNEC-WPT-WS-MAX-OSM-SHORT-TEXT-LENGTH-EXCEEDED";
    public static final String MAX_OSM_MSG_LENGTH_EXCEEDED = "KNEC-WPT-WS-MAX-OSM-MSG-LENGTH-EXCEEDED";
    public static final String OSM_LIST_DEFAULT_LIMIT = "KNEC-WPT-WS-OSM-LIST-DEFAULT-LIMIT";
    public static final String UNIQUE_OSM_INFO_LIST = "KNEC-WPT-WS-UNIQUE-OSM-INFO-LIST";
    public static final String OSM_LIST_NAME_EXISTS = "KNEC-WPT-WS-OSM-LIST-NAME-EXISTS";
    public static final String OSM_LIST_ID_NOT_EXISTS = "KNEC-WPT-WS-OSM-LIST-ID-NOT-EXISTS";
    public static final String OSM_AUTHORIZE_FB_DISABLED = "KNEC-WPT-WS-OSM-AUTHORIZE-FB-DISABLED";
    public static final String OSM_GROUP_ASSOCIATED_WITH_PROFILE = "KNEC-WPT-WS-OSM-GROUP-ASSOCIATED-WITH-PROFILE";
    public static final String MC_VIDEO_RX_BIT_DISABLED_FOR_AUTHORIZED_MDN = "KNEC-WPT-WS-MC-VIDEO-RX-BIT-DISABLED-FOR-AUTHORIZED-MDN";
    public static final String MC_VIDEO_UNCONFIRMED_PULL_BIT_DISABLED_FOR_AUTHORIZED_MDN = "KNEC-WPT-WS-MC-VIDEO-UNCONFIRMED-PULL-BIT-DISABLED-FOR-AUTHORIZED-MDN";
    public static final String MC_VIDEO_UNCONFIRMED_PULL_AND_RX_BIT_DISABLED_FOR_AUTHORIZED_MDN = "KNEC-WPT-WS-MC-VIDEO-UNCONFIRMED-PULL-AND-RX-BIT-DISABLED-FOR-AUTHORIZED-MDN";
    public static final String MC_VIDEO_TX_DISABLED_FOR_TARGET_MDN = "KNEC-WPT-WS-MC-VIDEO-TX-DISABLED-FOR-TARGET-MDN";
    public static final String SYSTEM_LEVEL_MC_VIDEO_UNCONFIRMED_PULL_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-MC-VIDEO-UNCONFIRMED-PULL-DISABLED";
    public static final String BULK_REQUEST_LIMIT_REACHED = "KNEC-WPT-WS-SYSTEM-LEVEL-BULK-REQUEST-LIMIT-REACHED";
    public static final String UNIQUE_OSM_INFO = "KNEC-WPT-WS-UNIQUE_OSM_INFO";
    public static final String CORP_GROUP_ID_NOT_EXISTS = "KNEC-WPT-WS_CORP_GROUP_ID_NOT_EXISTS";
    public static final String COMMON_CONTACT_LIST_SUPPORT_FLAG_DISABLED = "KNEC-WPT-WS_COMMON_CONTACT_LIST_SUPPORT_FLAG_DISABLED";
    public static final String COMMON_CONTACT_LIST_LIMIT_EXCEEDED = "KNEC-WPT-WS_COMMON_CONTACT_LIST_LIMIT_EXCEEDED";
    public static final String AUTO_PAIRING_ENABLED = "KNEC-WPT-WS_AUTO_PAIRING_ENABLED";
    public static final String USER_PROFILE_MODIFY_NOT_ALLOWED_FOR_SHARED = "KNEC-WPT-WS-USER-PROFILE-MODIFY-NOT-ALLOWED-FOR-SHARED";
    public static final String COMMON_CONTACT_LIST_LIMIT_PER_SUB_EXCEEDED = "KNEC-WPT-WS-COMMON_CONTACT_LIST_LIMIT_PER_SUB_EXCEEDED";
    public static final String UNASSIGN_MDN_NOT_ASSGNED_TO_SUBLIST = "KNEC-WPT-WS-UNASSIGN_MDN_NOT_ASSGNED_TO_SUBLIST";
    public static final String COMMON_CONTACT_LIST_REJECTION = "KNEC-WPT-COMMON-CONTACT_LIST-NOT-ALLOWED-FOR-CREATE-MODIFY-USERPROFILE-OR_GROUP";
    public static final String UGWINTEROP_CHANGE_SHARED_CORP_NOT_ALLOWED = "KNEC-WPT-WS-UGWINTEROP_CHANGE_SHARED_CORP_NOT_ALLOWED ";
    public static final String MAILTYPE_MISS_IN_REQ_FOR_CRI = "KNEC-WPT-WS-MAILTYPE_MISS_IN_REQ_FOR_CRI";
    public static final String MAIL_SENDING_NOT_ALLOWED = "KNEC-WPT-WS-MAIL_SENDING_NOT_ALLOWED";
    public static final String DONT_SEND_MAIL_NOT_ALLOWED = "KNEC-WPT-WS-USER-MUST-BE-CRI-TO-BLOCK-THE-EMAIL";
    public static final String SYSTEM_LEVEL_RECORDING_FLAG_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-RECORDING-FLAG-DISABLED";
    public static final String SYSTEM_LEVEL_CORPORATE_FS_FLAG_DISABLED ="KNEC-WPT-WS-SYSTEM-LEVEL-CORPORATE-FS-FLAG-DISABLED";
    public static final String MAX_BROADCAST_GROUPS_PER_MEM_REACHED = "KNEC-WPT-WS-MAX-BROADCAST-GROUPS-PER-MEM-REACHED";
    public static final String CONFIGURATIONS_NOT_VALID_FOR_RECORDING = "KNEC-WPT-WS-CONFIGURATIONS-NOT-VALID-FOR-RECORDING";
    public static final String ALL_CORP_NOT_LARGE_GROUP_ENABLED = "KNEC-WPT-WS-ALL_CORP_NOT_LARGE_GROUP_ENABLED";
    public static final String SYSTEM_LEVEL_SELF_DND_PRIVILEGE_FLAG_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-SELF-DND-PRIVILEGE-FLAG-DISABLED";
    public static final String SYSTEM_LEVEL_LARGE_AGENCY_DISPATCH_FLAG_DISABLED = "KNEC-WPT-WS-SYSTEM-LEVEL-LARGE-AGENCY-DISPATCH-FLAG-DISABLED";
    public static final String MORE_THAN_MAX_ALLOWED_CORP_GROUP = "KNEC-WPT-WS-MORE-THAN-MAX-ALLOWED-CORP-GROUP";
    public static final String SUBSCRIBER_NOT_A_DISPATCH_CLIENT = "KNEC-WPT-WS-SUBSCRIBER-NOT-A-DISPATCH-CLIENT";
    public static final String EXTERNAL_GROUP_CONTACT_DESTINATION_NOT_ALLOWED = "KNEC-WPT-WS-EXTERNAL-GROUP-CONTACT-DESTINATION-NOT-ALLOWED";
    public static final String AUTHORIZED_LARGE_TG_DISABLED = "KNEC-WPT-WS-AUTHORIZED_LARGE_TG_DISABLED";
    public static final String EMERGCONFIGTIMER_NOT_IN_RANGE = "KNEC-WPT-WS-EMERGCONFIGTIMER_NOT_IN_RANGE";
    public static final String EMERGCONFIGTIMER_FEATURE_DISABLED = "KNEC-WPT-WS-EMERGCONFIGTIMER_FEATURE_DISABLED";
    public static final String INVALID_GEO_CODES = "KNEC-WPT-WS-INVALID-GEOCODES";
    public static final String INVALID_HIERARCHYID_CORPID_MAP = "KNEC-WPT-INVALID-HIERARCHYID-CORPID-MAP";
    public static final String GEOCODE_NOT_CONFIGURED_IN_THE_SYSTEM = "KNEC-WPT-GEOCODE_NOT_CONFIGURED_IN_THE_SYSTEM";
    public static final String HIERARCHY_EXISTS_IN_THE_CORPORATE = "KNEC-WPT-HIERARCHY_EXISTS_IN_THE_CORPORATE";
    public static final String MODIFIED_LIST_MISSING = "KNEC-WPT-MODIFIED_LIST_SHOULD_NOT_BE_EMPTY";
    public static final String DULPICATES_TXNID = "KNEC-WPT-DUPLICATES_TXNID_TXNIDLIST";
    public static final String GROUP_DELETETION_IS_NOT_ALLOWED_FROM_SHARED_CORPORATE = "KNEC-WPT-GROUP-DELETETION-IS-NOT-ALLOWED-FROM-SHARED-CORPORATE";
    public static final String PARENT_CHILD_HIERARCHY_NOT_SAME = "KNEC-WPT-PARENT-CHILD-HIERARCHY-NOT-SAME";
    //Constants for the contants in validation xml file
    public static final String INVALID_REQUEST_DATA = "KNEC-WPT-WS-INVALID_REQUEST_DATA";


    public static final String ID_PROFILE_DOESNOT_EXISTS = "KNEC-WPT-WS-ID-PROFILE-DOESNOT-EXISTS-ERROR";
    public static final String INCONTEXRT_ID_DOESNOT_BELONG_TO_CORP = "KNEC-WPT-WS-INCONTEXT_ID_NOT_IN_CORP";
    public static final String MCX_GROUP_NOT_OWNED_CONTEXT = "KNEC-WPT-WS-MCX_GROUP_NOT_OWNED_CONTEXT";
    public static final String INVALID_OWNER_CONTEXT = "KNEC-WPT-WS-INVALID_OWNER_CONTEXT";
    public static final String NON_FIRSTNET_FAN = "KNEC-WPT-WS-NON_FIRSTNET_FAN";
    public static final String SUBS_NOT_OWNED_USERPROFILE = "KNEC-WPT-WS-SUBS_NOT_OWNED_USERPROFILE";
    public static final String ASSIGNED_MDN_EXISTS_FOR_REMOVED_FAN= "KNEC-WPT-WS-ASSIGNED_MDN_EXISTS_FOR_REMOVED_FAN";
    public static final String USERPROFILE_NOT_BELONGING_TO_CONTEXT= "KNEC-WPT-WS-USERPROFILE_NOT_BELONGING_TO_CONTEXT";
    public static final String LAST_USERPROFILE_OWNER= "KNEC-WPT-WS-LAST_USERPROFILE_OWNER";
    public static final String MDN_NOT_EXISTS_IN_CONTEXT= "KNEC-WPT-WS-MDN_NOT_EXISTS_IN_CONTEXT";
    public static final String INCONTEXT_AS_OWNER= "KNEC-WPT-WS-INCONTEXT_AS_OWNER";
    public static final String NON_EXISTING_OWNER_CONTEXT_MDN= "KNEC-WPT-WS-NON_EXISTING_OWNER_CONTEXT_MDN";
    public static final String GROUP_MDN_EXISTS_FOR_REMOVED_OWNER= "KNEC-WPT-WS-GROUP_MDN_EXISTS_FOR_REMOVED_OWNER";
    public static final String LAST_GROUP_OWNER= "KNEC-WPT-WS-LAST_GROUP_OWNER";
    public static final String GROUP_ASSIGNED_TO_UPM_FOR_REMOVED_OWNER= "KNEC-WPT-WS-GROUP_ASSIGNED_TO_UPM_FOR_REMOVED_OWNER";
    public static final String LICENSE_PROFILE_DOESNOT_EXISTS_FOR_CORP_PROFILE = "KNEC-WPT-WS-LICENSE-PROFILE-DOESNOT-EXISTS-FOR-CORP-PROFILE";
    public static final String LICENSE_PROFILE_DOESNOT_EXISTS_FOR_SUBS_PROFILE = "KNEC-WPT-WS-LICENSE-PROFILE-DOESNOT-EXISTS-FOR-SUBS-PROFILE";
    public static final String BILLING_PROFILE_DOESNOT_EXISTS = "KNEC-WPT-WS-BILLING-PROFILE-DOESNOT-EXISTS";
    public static final String UNMARK_LIST_SIZE_EXCEEDED = "KNEC-WPT-WS-UNMARK-LIST-COUNT-LIMIT-EXCEEDED";
    public static final String MARK_LIST_SIZE_EXCEEDED = "KNEC-WPT-WS-MARK-LIST-COUNT-LIMIT-EXCEEDED";
    public static final String NO_SUBS_PROFILE_EXISTS_FOR_CORP_PROFILE = "KNEC-WPT-WS-NO-SUBS-PROFILE-EXIST-FOR-CORP-ADMIN";
    public static final String INCONTEXT_ID_NOT_BELONG_TO_CORPORATE = "KNEC-WPT-WS-INCONTEXT-ID-NOT-BELONG-TO-CORPORATE";
    public static final String INVALID_ID_PROFILE = "KNEC-WPT-WS-INVALID_ID_PROFILE";
    public static final String NO_LICENSE_PROFILE_FOUND_FOR_BILLING_PROFILE = "KNEC-WPT-WS-LICENSE-PROFILE-DOESNOT-EXISTS-FOR-SUBS-PROFILE";
    public static final String NO_BILLING_PROFILE_FOUND_FOR_CORP_PROFILE = "KNEC-WPT-WS-LICENSE-PROFILE-DOESNOT-EXISTS-FOR-CORP";
    public static final String BILLING_NUMBER_DOESNOT_EXISTS = "KNEC-WPT-WS-BILLING-NUMBER-DOESNOT-EXISTS";
    public static final String PSEUDO_NUMBER_NOT_AVAILABLE = "KNEC-WPT-WS-PSEUDO-NUMBER-NOT-AVAILABLE";
    public static final String MCDIDS_ALREADY_EXISTS = "KNEC-WPT-WS-MCS-IDS-ALREADY-EXISTS";
    public static final String INVALID_MCDIDS = "KNEC-WPT-WS-MCS-IDS-INVALID";
    public static final String MCXIDS_NOT_ALLOWED_FOR_KODIAK_CLIENTS = "KNEC-WPT-WS-MCXIDS-NOT-ALLOWED-FOR-KODIAK-CLIENTS";
    public static final String UPDATE_USERID_NOT_ALLOWED = "KNEC-WPT-WS-UPDATE-USERID-NOT-ALLOWED";

    //UPM
    public static final String MAX_UP_EXCEEDED = "KNEC-WPT-WS-MAX-UP-EXCEEDED";
    public static final String UP_AUTO_ASSIGN_DISABLED = "KNEC-WPT-WS-UP-AUTO-ASSIGN-DISABLED";
    public static final String UNIQUE_UP_NAME = "KNEC-WPT-WS-UNIQUE-UP-NAME";
    public static final String GROUP_NOT_EXIST_CORP = "KNEC-WPT-WS-GROUP-NOT-EXIST-CORP";
    public static final String UP_NOT_EXIST_DB = "KNEC-WPT-WS-UP-NOT-EXIST-DB";
    public static final String MAX_UP_PER_SUBS_EXCEEDED="KNEC-WPT-WS-MAX_UP_PER_SUBS_EXCEEDED";
    public static final String UPM_BIT_DISABLED="KNEC-WPT-WS-UPM_BIT_DISABLED";
    public static final String UPM_NOT_EXISTS_IN_CORP="KNEC-WPT-WS-UPM_NOT_EXISTS_IN_CORP";
    public static final String UPM_REQ_ACCEPTED = "KNEC-WPT-WS-REQUEST-ACCEPTED";
    public static final String UP_ASYNC_JOB_EXISTS="KNEC-WPT-WS-UP_ASYNC_JOB_EXISTS";
    public static final String UPM_ASSIGNED_TO_SUBS="KNEC-WPT-WS-UPM_ASSIGNED_TO_SUBS";
    public static final String USER_PROFILE_IS_ALREADY_ASSIGNED="KNEC-WPT-WS-USER_PROFILE_IS_ALREADY_ASSIGNED";
    public static final String SUBSCRIBER_IS_NOT_MCPTT_COMLIANCE="KNEC-WPT-WS-SUBSCRIBER_IS_NOT_MCPTT_COMLIANCE";
    public static final String MC_DEVICE_DISABLED = "KNEC-WPT-WS-MC-DEVICE-DISABLED";
    public static final String VLG_SUBLIST_OPERATION_NOT_SUPPORTED="KNEC-WPT-VLG-SUBLIST_OPERATION_IS_NOT_SUPPORTED";
    public static final String VLG_GROUP_MEMBER_COUNT_EXCEED="KNEC-WPT-VLG_GROUP_MEMBER_COUNT_EXCEED";
    public static final String VLG_GROUP_MEMBER_MUST_BE_SG_OR_SGPATCH_MDN="KNEC-WPT-VLG_GROUP_MEMBER_MUST_BE_SG_OR_SGPATCH_MDN";
    public static final String VLG_GROUP_MEMBER_INVALID_REQUEST="KNEC-WPT-VLG_GROUP_MEMBER_INVALID_REQUEST";
    public static final String VLG_IS_NOT_SUPPORTED="KNEC-WPT-VLG_IS_NOT_SUPPORTED";
    public static final String VLG_GROUP_TYPE_NOT_SUPPORTED="KNEC-WPT-VLG_GROUP_TYPE_NOT_SUPPORTED";
    public static final String MCX_CRI_MCPTT_FLAG_DISABLED="KNEC-WPT-MCX_CRI_FLAG_DISABLED";
    public static final String MCX_MCX_CRILOC_FLAG_DISABLED="KNEC-WPT-EPC_MCX_CRILOC_FLAG_DISABLED";
    public static final String USER_PROFILE_DOESNT_BELONG_TO_MDN="KNEC-WPT-WS-USER_PROFILE_DOESNT_BELONG_TO_MDN";
    public static final String SHARED_CORPORATE_OSM_NOT_ALLOWED="KNEC-WPT-WS-SHARED_CORPORATE_OSM_NOT_ALLOWED";
    public static final String INVALID_SELF_DND_PRIVILEGE_PARAMETER = "KNEC-WPT-WS-INVALID_SELF_DND_PRIVILEGE_PARAMETER";
    public static final String INVALID_LARGE_AGENCY_DISPATCH_PARAMETER = "KNEC-WPT-WS-INVALID_LARGE_AGENCY_DISPATCH_PARAMETER";


    public static final String GROUP_PROFILE_DOES_NOT_EXIST = "KNEC-WPT-GROUP_PROFILE_DOES_NOT_EXIST";
    public static final String GROUP_PROFILE_FEATURE_NOT_ALLOWED="KNEC-WPT-GROUP_PROFILE_FEATURE_NOT_ALLOWED";
    public static final String GROUP_PROFILE_ALREADY_EXIST="KNEC-WPT-GROUP_PROFILE_ALREADY_EXIST";
    public static final String MAX_GROUP_PROFILE_SIZE_EXCEED="KNEC-WPT-MAX_GROUP_PROFILE_SIZE_EXCEED";
    public static final String MODIFY_GRPPROFILE_DATA_NOT_ALLOWED="KNEC-WPT-MAX_GROUP_PROFILE_DATA_MODIIFICATION_NOT_ALLOWED";
    public static final String GROUPS_EXIST_FOR_PROFILE="KNEC-WPT-GROUPS_EXIST_FOR_PROFILE";
    public static final String GROUP_NOT_ASSOCIATED_PROFILE="KNEC-WPT-GROUP_NOT_ASSOCIATED_PROFILE";
    public static final String RECORD_STATUS_INPUT_NOT_VALID="KNEC-WPT-WS-RECORD_STATUS_INVALID";
    public static final String ERROR_CAT_ACCESS_CONTROL_FEATURE_NOT_ENABLED = "KNEC-WPT-CAT-ACCESS-CONTROL-FEATURE-NOT-ENABLED";

    public static final String CAT_ACCESS_PER_VALUE_TS_IS_NOT_VALID = "KNEC-WPT-CAT-ACCESS-PER-VALUE-TS-IS-NOT-VALID";
    //FAIRFAX
    public static final String GROUP_ACROSS_ZONES_NOT_ALLOWED = "KNEC-WPT-WS-GROUP-ACROSS-ZONES-NOT-ALLOWED";
    public static final String ZONE_CHANNLE_ALREADY_ASSIGNED_TO_MDN = "KNEC-WPT-WS-ZONE_CHANNLE_ALREADY_ASSIGNED_TO_MDN";

    //Group sharing
    public static final String GROUP_SHARING_FEATURE_NOT_ALLOWED = "KNEC-WPT-GROUP_SHARING_FEATURE_NOT_ALLOWED";
    public static final String SHARED_CORPORATE_NOT_EXSITS = "KNEC-WPT-SHARED_CORPORATE_NOT_EXSITS";
    public static final String GROUPS_NOT_ALLOWED_TOBE_SHARED = "KNEC-WPT-GROUPS_NOT_ALLOWED_TOBE_SHARED";
    public static final String GROUPS_NOT_ALLOWED_TOBE_SHARED_WITH_HIERARCHY = "KNEC-WPT-GROUPS_NOT_ALLOWED_TOBE_SHARED_WITH_HIERARCHY";
    public static final String GROUP_SHARING_NONMCX_NOT_ALLOWED = "KNEC-WPT-GROUP_SHARING_NONMCX_NOT_ALLOWED";
    public static final String GROUP_MEMBER_PROPERTY_NOT_ALLOWED = "KNEC-WPT-GROUP_MEMBER_PROPERTY_NOT_ALLOWED";
    public static final String GROUP_SHARED_FLAG_MODIFY_NOT_ALLOWED = "KNEC-WPT-GROUP_SHARED_FLAG_MODIFY_NOT_ALLOWED";
    public static final String GROUP_SHARED_SUBLIST_SHARED_CORP_NOT_ALLOWED = "KNEC-WPT-GROUP_SHARED_SUBLIST_SHARED_CORP_NOT_ALLOWED";

    public static final String ALIAS_MDN_DOES_NOT_BELONGS_TOSUBSMDN = "KNEC-WPT-ALIAS_MDN_DOES_NOT_BELONGS_TOSUBSMDN";
    public static final String EXTERNAL_CONTACT_NOT_ALLOWED_FOR_SHARED_CORP = "KNEC-WPT-EXTERNAL_CONTACT_NOT_ALLOWED_FOR_SHARED_CORP";
    public static final String TRANSACTION_ID_DOES_NOT_BELONGS_TO_CORP="KNEC-WPT-TRANSACTION_ID_DOES_NOT_BELONGS_TO_CORP";

    public static final String MAXIMUM_DISPATCHER_EXCEEDED_FOR_MCX_GROUP = "KNEC-WPT-WS-MAXIMUM_DISPATCHER_EXCEEDED_FOR_MCXGROUP";

    public static final String USERPROFILE_NOT_OWNED_CONTEXT = "KNEC-WPT-WS-USERPROFILE_NOT_OWNED_CONTEXT";
    public static final String LAST_MEMBER_SUBLIST_UPM_MAP_CHECK = "KNEC-WPT-LAST_MEMBER_SUBLIST_UPM_MAP_CHECK";
    
    //UPM SHARING
    public static final String USER_PROFILE_SHARING_DISABLED = "KNEC-WPT-WS-USER_PROFILE_SHARING_DISABLED";
    public static final String USER_PROFILE_SHARING_VALID_TRUSTMATRIX = "KNEC-WPT-WS-USER_PROFILE_SHARING_VALID_TRUSTMATRIX";
    public static final String USER_PROFILE_SHARING_CORP_NOT_ALLOWED = "KNEC-WPT-WS-USER_PROFILE_SHARING_CORP_NOT_ALLOWED";
    public static final String USER_PROFILE_SHARING_CORP_ID_NOT_VALID = "KNEC-WPT-WS-USER_PROFILE_SHARING_CORP_ID_NOT_VALID";
    public static final String USER_PROFILE_SHARING_CORP_ONLY_SUBSCRPTION_MDN = "KNEC-WPT-WS-USER_PROFILE_SHARING_CORP_ONLY_SUBSCRPTION_MDN";
    public static final String USER_PROFILE_SHARING_UNASSIGN_NOT_ALLOWED = "KNEC-WPT-WS-USER_PROFILE_SHARING_UNASSIGN_NOT_ALLOWED";
    public static final String USER_PROFILE_SHARING_ASSIGN_NOT_ALLOWED = "KNEC-WPT-WS-USER_PROFILE_SHARING_ASSIGN_NOT_ALLOWED";
    public static final String USER_PROFILE_DELETE_NOT_ALLOWED_FOR_SHARED_CORP = "KNEC-WPT-WS-USER_PROFILE_DELETE_NOT_ALLOWED_FOR_SHARED_CORP";
    //GROUP REGROUP
    public static final String PRECONFIG_GROUP_FEATURE_IS_NOT_ALLOWED = "KNEC-WPT-WS-PRECONFIG-GROUP-FEATURE-IS-NOT-ALLOWED";
    public static final String MAX_PRE_CONFIG_GROUPS_REACHED = "KNEC-WPT-WS-MAX-PRE-CONFIG-GROUPS-REACHED";
    public static final String UPDATE_PRECONFIG_GROUP_PARAM_IS_NOT_ALLOWED = "KNEC-WPT-WS-UPDATE-PRECONFIG-GROUP-PARAM-IS-NOT-ALLOWED";
    public static final String UPDATE_PRECONFIG_GROUP_MEMBER_IS_NOT_ALLOWED = "KNEC-WPT-WS-UPDATE-PRECONFIG-GROUP-MEMBER-IS-NOT-ALLOWED";
    public static final String PRECONFIG_GROUP_NOT_ALLOWED = "KNEC-WPT-WS-PRECONFIG-GROUP-IS-NOT-ALLOWED-FOR-USERPROFILE";
    public static final String UGW_CONFIG_NOT_EXISTS = "KNEC-WPT-WS-UGW_CONF_NOT_EXISTS";
    public static final String MULTIPLE_PARENTS_NODES_NOT_ALLOWED = "KNEC-WPT-WS-MULTIPLE_PARENTS_NODES_NOT_ALLOWED";
    public static final String HIERARCHY_MAX_DEPTH_EXCEEDED = "KNEC-WPT-WS-HIERARCHY_DEPTH_EXCEEDED";
    public static final String HIERARCHY_LENGTH_EXCEEDED = "KNEC-WPT-WS-HIERARCHY_LENGTH_EXCEEDED";
    public static final String DUPLICATE_EXT_IDS = "KNEC-WPT-WS-DUPLICATE_EXT_IDS";
    public static final String HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION = "KNEC-WPT-WS-HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION";
    public static final String HIERARCHY_HAS_ASSOCIATED_SUBSCRIBERS = "KNEC-WPT-WS-HIERARCHY_HAS_ASSOCIATED_SUBSCRIBERS";
    public static final String HIERARCHY_HAS_ASSOCIATED_GROUPS = "KNEC-WPT-WS-HIERARCHY_HAS_ASSOCIATED_GROUPS";
    public static final String IDNAME_ALREADY_EXISTS = "KNEC-WPT-WS-IDNAME-ALREADY-EXISTS";
    public static final String SOURCE_HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION = "KNEC-WPT-WS-SOURCE_HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION";
    public static final String TARGET_HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION = "KNEC-WPT-WS-TARGET_HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION";
    public static final String TRUST_MATRIX_ENTRY_NOT_FOUND = "KNEC-WPT-WS-TRUST_MATRIX_ENTRY_NOT_FOUND";
    public static final String CANNOT_DELETE_TRUST_MATRIX = "KNEC-WPT-WS-CANNOT_DELETE_TRUST_MATRIX";
    public static final String ROOT_HIERARCHY_MODIFICATION_NOT_ALLOWED = "KNEC-WPT-WS-CANNOT_MODIFY_ROOT_HIERARCHY";
    public static final String SUBSCRIBER_ASSOCIATE_WITH_GEOCODE = "KNEC-WPT-WS-SUBSCRIBER_ASSOCIATE_WITH_GEOCODE";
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
            put("CC16809", MCX_GROUP_NOT_OWNED_CONTEXT);
            put("CC16810", USERPROFILE_NOT_OWNED_CONTEXT);
            put("CC16811", INVALID_OWNER_CONTEXT);
            put("CC16812", NON_FIRSTNET_FAN);
            put("CC16813", SUBS_NOT_OWNED_USERPROFILE);
            put("CC16814", ASSIGNED_MDN_EXISTS_FOR_REMOVED_FAN);
            put("CC16815", USERPROFILE_NOT_BELONGING_TO_CONTEXT);
            put("CC16816", LAST_USERPROFILE_OWNER);
            put("CC16817", MDN_NOT_EXISTS_IN_CONTEXT);
            put("CC16818", INCONTEXT_AS_OWNER);
            put("CC16819", NON_EXISTING_OWNER_CONTEXT_MDN);
            put("CC16820", GROUP_MDN_EXISTS_FOR_REMOVED_OWNER);
            put("CC16821", LAST_GROUP_OWNER);
            put("CC16822", GROUP_ASSIGNED_TO_UPM_FOR_REMOVED_OWNER);
            put("CP24002", NO_BILLING_PROFILE_FOUND_FOR_CORP_PROFILE);
            put("CP24003", BILLING_NUMBER_DOESNOT_EXISTS);
            put("CP24007", BILLING_PROFILE_DOESNOT_EXISTS);


            // Common Lib Specific Error Codes
            put("CM1001", ERROR_CODE_INTERNAL_SERVER_ERROR);  //0001
            put("CM1002", ERROR_CODE_INVALID_VALIDATION_RULE);  //0011
            //put("CM1013", ERROR_CODE_LICENSE_NOT_ENABLED);  //0055
            //put("CM1015", ERROR_CODE_SUBSCRIBER_NOT_ACTIVATED);  //0077
            put("CM1016", ERROR_CODE_DB_ERROR_OR_SERVER_NOT_REACHABLE);  //0076
            put("CM1018", ERROR_CODE_INVALIDSUBSCRIBER);  //0070
            put("CM1021", ERROR_CODE_INTERNAL_PROCESSING_FAILURE);  //0078
            //put("CM1032", ERROR_CODE_INVALID_CIRCLEID); //20101
            put("CM1033", ERROR_CODE_INVALID_VALIDATION_RULE);  //0011
            put("CM1034", ERROR_CODE_INTERNAL_PROCESSING_FAILURE); //0078
            put("CM1035", ERROR_CODE_INTERNAL_PROCESSING_FAILURE);  //0078
            put("CM1036", ERROR_CODE_REQUEST_TIMED_OUT); //20102
            put("CM10526", ERROR_INVALID_REQUEST);
            put("CM10527", RECORD_STATUS_INPUT_NOT_VALID);
            put("CM10562", IDM_MULTIPLE_REQUESTS_ERR0R);


            //Corporate Error Codes//
            put("00000", ERROR_CODE_SUCCESS);
            put("MD00000", ERROR_CODE_SUCCESS);
            put("CP16000", ERROR_CODE_INTERNAL_SERVER_ERROR);
            put("CP16001", ERROR_CODE_PROFILE_DOES_NOT_EXIST);
            put("CP16002", ERROR_CODE_CONTACT_DOES_NOT_EXIST);
            put("CP16003", SUBLIST_DOES_NOT_BELONG_TO_CORP);
            put("CP16004", ERROR_CODE_SUB_LIST_DOESNOT_EXIST);
            put("CP16016", ERROR_CODE_GROUP_ALREADY_EXIST);
            put("CP16006", ERROR_CODE_GROUP_DOES_NOT_EXIST);
            put("CP16017", MIN_GROUP_MEMBER_LIMIT_ERROR);
            put("CP16018", MAX_GROUPS_PER_MEM_REACHED);
            put("CP16019", GROUP_MEMBER_DOES_NOT_EXIST);
            put("CP16015", ERROR_CODE_NO_GROUP_EXISTS_FOR_SUBSCRIBER);
            put("CP16020", SUBSCRIBER_NOT_PART_CORP_NOR_EXTERNAL);
//            put("CP16007", ERROR_CODE_GROUP_NAME_ALREADY_EXIST);
//            put("CP16008", ERROR_CODE_GROUP_MEMBER_ALREADY_EXIST);
//            put("CP16009", ERROR_CODE_GROUP_MEMBER_DOES_NOT_EXIST);
            //put("CP16010", ERROR_CODE_NO_GROUP_EXISTS);
            put("CP16011", ERROR_CODE_MAX_GROUPS_REACHED);
            put("CP16012", ERROR_CODE_MAX_GROUP_SIZE_REACHED);
            put("CP16013", ERROR_CODE_MAX_CONTACT_SIZE_REACHED);
            put("CP16021", ERROR_CODE_INVALID_SUBSCRIBER_CONTACTS);
            put("CP16022", ERROR_CODE_SUBLIST_COUNT_EXCEEDED);
            put("CP16023", ERROR_CODE_INVALID_SUBSCRIBER_SUBLISTS);
            put("CP16024", ERROR_CODE_INVALID_EXT_SUBSCRIBERS);
            put("CP16025", ERROR_CODE_MAX_SUBSCRIBER_CONTACTS_EXCEEDED);
            // put("CP16026", ERROR_CODE_SUBLIST_NOT_MAPPED_TO_SUBSCRIBER);
            put("CP16027", ERROR_CODE_INVALID_POC_SUBSCRIBER);
            put("CP16028", ERROR_CODE_SUBLIST_CONTACT_LIMIT_EXCEEDED);
            put("CP16029", ERROR_CODE_SUBLIST_LIST_DOES_NOT_EXIST);
            put("CP16030", ERROR_CODE_SUBLIST_ALREADY_EXISTS);
            //put("CP16031", ERROR_CODE_SUBLIST_ALREADY_MAPPED);
            put("CP16034", SUBSCRIBER_DOES_NOT_BELONG_TO_CORP);
            put("CP16033", NO_CHANGE_IN_DOCUMENT_SINCE_LAST_FETCH);
            put("CP16032", DOCUMENT_DOES_NOT_MATCH);
//            put("CP16035", SUBLIST_DOES_NOT_BELONG_TO_CORP);
            put("CP16036", ERROR_CODE_NO_SUBLIST_DISTRIBUTION_FOUND);
            put("CP16037", ERROR_SUBLISTS_SUBSCRIBER_CONTACT_DOES_NOT_EXIST);
            put("CP16038", ERROR_CODE_SUB_LIST_DOESNOT_EXIST);
            put("CP16014", ERROR_GROUP_MEMBERS_LIST_DOES_NOT_EXIST);
            put("CP16041", SAME_CORPORATE_MEMBERS_FOUND);
            put("CP16042", EXTERNAL_MEMBER_EXISTS_FOR_CORPORATION);
            put("CP16039", MDN_DOESNOT_BELONG_TO_GROUP);
            put("CP16040", MEMBER_CANNOT_ACCESS_GROUP);
            put("CP16043", ERROR_CODE_INVALID_EXT_SUBSCRIBERS);
            put("CP16044", INVALID_SUBSCRIPTION_TYPE);
            put("CP16045", EXTERNAL_CONTACT_COUNT_EXCEEDED);
            put("CP16046", UNAUTHORISED_CORPORATE);
            put("CP16047", MINIMUM_SUBLIST_MEM_LIMIT_NOT_STATISFIED);
            put("CP16048", EXTERNAL_CONTACT_CANNOT_BE_SUPERVISOR);
            put("CP16049", SUPERVISOR_DOES_NOT_EXIST_FOR_GROUP);
            put("CP16050", DISPATCHER_DOES_NOT_EXIST_FOR_GROUP);
            put("CP16051", MAXIMUM_DISPATCHER_EXCEEDED_FOR_DISPATCH_GROUP);
            put("CP16052", DISPATCHER_NOT_A_DISPATCH_CLIENT);
            put("CP16053", DISPATCHER_NOT_ALLOWED_IN_STANDARD_GRP);
            put("CP16054", EXTERNAL_CONTACT_CANNOT_BE_DISPATCHER);
            put("CP16055", DISPATCHER_SUBSCRIBER_CANNOT_BE_PART_OF_SUBLIST);
            //put("CP16056", SUBSCRIBERS_EMAIL_NOT_FOUND);
            put("CP16057", DEACTIVATED_SUBSCRIBERS_NOT_ALLOWED);
            put("CP16058", MAX_CONTACT_PER_REQUEST_EXCEEDED);
            put("CP16059", MAX_DISPATCH_GROUP_LIMIT_EXCEEDED);
            put("CP16060", MAX_DISPATCH_GROUP_MEM_LIMIT_EXCEEDED);
            put("CP16061", DISPTACH_GROUP_FEATURE_DISABLED);
            put("CP16062", DISPATCH_MEMBER_PROPERTY_CANNOT_CHANGE);
            put("CP16063", INVALID_SUBSCRIBER_CLIENT_TYPE);
            put("CP16064", DISPATCHER_SUBSCRIBER_CANNOT_BE_ADDED_AS_EXTERNAL_CONTACT);
            put("CP16065", INTEROP_SUBS_CANNOT_ADDED_IN_CONTACT);
            put("CP16066", INTEROP_NOT_A_INTEROP_CLIENT);
            put("CP16067", EXTERNAL_CONTACT_CANNOT_BE_INTEROP);
            put("CP16068", MULTIPLE_INTEROP_NOT_ALLOWED_FOR_GROUP);
            put("CP16069", INTEROP_SUBSC_CANNOT_BE_PART_OF_MULTIPLE_GRP);
            put("CP16070", INTEROP_MEMBER_PROPERTY_CANNOT_CHANGE);
            //put("CP16071", GROUP_TYPE_CHG_NOT_ALLOWED);
            put("CP16074", MAX_MEMBERS_ALLOWED_FOR_ACT_CODE);
            put("CP16075", ATLEAST_ONE_SHOULD_BE_PART_OF_CORP);
            put("CP16076", INVALID_ACTIVATION_KEY);
            put("CP16077", SYSTEM_TGS_FEATURE_DISABLE);
            put("CP16078", SUBS_TGS_SERVER_BIT_DISABLE);
            put("CP16079", OPERATION_NOT_ALLOWED_FOR_EXTERNAL_CONTACT);
            //put("CP16080", MAX_GROUP_PER_SUBSCRIBER_LIMIT_REACHED);
            put("CP16081", GROUP_ALREADY_CAMPED);
            put("CP16082", GROUP_NOT_CAMPED_TO_SUBSCRIBER);
            put("CP16084", INVALID_MODIFIED_CAMPED_GRP);
            put("CP16085", INVALID_REMOVED_CAMPED_GRP);
            put("CP16086", INVALID_PRIORITY_RANGE);
            put("CP16087", DUPLICATE_PRIORITY);
            put("CP16088", DUPLICATE_GROUPID);
            put("CP16089", MAX_SCAN_LIST_SIZE_EXCEEDED);
            put("CP16090", FETCH_SIZE_MAX_LIMIT);
            put("CP16091", LARGER_CORP_SIZE);
            put("CP16092", INVALID_EXTERNAL_SUBS_TYPE);
            put("CP16093", CORP_EXT_CONTACT_BIT_DISABLED);
            put("CP16094", MAX_EXTERNAL_SUBSCR_LIMIT);
            put("CP16095", CORP_CONTACT_TGS_BIT_DISABLED);
            put("CP16096", CORP_EXT_CONTACT_SUPERVISOR_BIT_DISABLED);
            put("CP16097", CORP_EXT_CONTACT_DISP_MEMBER_BIT_DISABLED);
            put("CP16098", CORP_EXT_CONTACT_PRE_ARRANGD_GROUP_BIT_DISABLED);
            put("CP16099", CORP_EXT_SUBLIST_ADD_BIT_DISABLED);
            put("CP16102", SCAN_LIST_INVALID_GROUP_TYPE);
            put("CP16104", MAX_BROADCAST_GROUP_SIZE_REACHED);
            put("CP16105", EXTCONTACT_PROFILE_BROADCASTER_BIT_DISABLED);
            put("CP16106", SUBSCRIBERS_BROADCASTER_FEATURE_DISABLED);
            put("CP16107", GROUP_BROADCASTER_NOT_EXIST);
            put("CP16108", MODIFIED_MEMBER_NOT_EXIST);
            put("CP16109", ATLEAST_ONE_BROADCSTER_REQUIRED);
            put("CP16110", BROADCAST_GROUP_SYS_FEATURE_DISABLED);
            put("CM1004", SERVER_BUSY);
            put("CP16083", MEMBER_MDN_INVALID_CLIENT_TYPE);
            put("CP16111", GROUP_MDN_LIMIT_EXCEEDED);
            put("CP16112", GROUP_MDN_EXISTS_IN_GROUP);
            put("CP16113", CORPORATE_NOT_LINKED);
            put("CP16114", CUSTOM_NOT_INSTALLED);
            put("CP16115", INVALID_CLIENT_TYPE_FOR_ADD_EXTERNAL_CONTACT);
            put("CP16116", HANDSET_SUBSCRIBERS_MISSSING);
            put("CP16118", INVALID_CHANNEL_RANGE);
            put("CP16119", DUPLICATE_CHANNEL);
            put("CP16120", MAX_CHANNEL_LIST_SIZE_EXCEEDED);
            put("CP16121", INVALID_CHANNEL);
            put("CP16122", INVALID_MODIFIED_CHANNEL_GRP);
            put("CP16123", INVALID_REMOVED_CHANNEL_GRP);
            put("CP16124", GROUP_ALREADY_CHANNELED);
            put("CP16125", BCGROUP_NOT_ALLOWED_IN_SCANLIST);
            put("CP16126", SUBS_NOT_A_BROADCASTER);
            put("CP16127", LOCWATCHER_DISABLED_SYSTEM_LEVEL);
            put("CP16128", INVALID_CLIENT_TYPE_FOR_LOCWATCHER);
            put("CP16129", CORP_EXT_CONTACT_LOCWATCHER_BIT_DISABLED);
            put("CP16130", MAXIMUM_LOCWATCHER_EXCEEDED_FOR_GROUP);
            put("CP16131", SYSTEM_LEVEL_CONVERGED_CLIENT_FEATURE_DISABLED);
            put("CP16132", NO_CHANGE_IN_CLIENT_TYPE);
            put("CP16133", CLIENT_TYPE_DISABLED);
            put("CP16135", WEB_DISPATCHER_DISABLED_SYSTEM_LEVEL);
            put("CP16136", USER_ID_EXISTS);
            put("CP16137", DISPATCH_TYPE_NOT_SET);
            put("CP16138", USER_ID_NOT_EXISTS);
            put("CP16139", MAX_SG_PATCH_MDN_PER_GROUP_LIMIT_REACHED);
            put("CP16140", SG_AND_SG_PATCH_MDN_CANNOT_BE_PART_OF_SAME_GROUP);
            put("CP16141", AMBIENT_LISTENING_DISABLED_FOR_AUTHORIZED_MDN);
            put("CP16142", DISCRETE_LISTENING_DISABLED_FOR_AUTHORIZED_MDN);
            put("CP16143", USER_CHECK_DISABLED_FOR_AUTHORIZED_MDN);
            put("CP16144", USER_DISABLED_FOR_AUTHORIZED_MDN);
            put("CP16145", AMBIENT_LISTENING_FOR_TARGET_MDN);
            put("CP16146", USER_CHECK_DISABLED_FOR_TARGET_MDN);
            put("CP16147", AUTH_MDN_DOES_NOT_HAVE_TARGET_MDN_AS_CONTACT);
            put("CP16148", TARGET_MDN_DOES_NOT_HAVE_AUTH_MDN_AS_CONTACT);
            put("CP16149", SYSTEM_LEVEL_AMBIENT_LISTENING_FEATURE_DISABLED);
            put("CP16150", SYSTEM_LEVEL_DISCRETE_LISTENING_FEATURE_DISABLED);
            put("CP16151", SYSTEM_LEVEL_USER_CHECK_FEATURE_DISABLED);
            put("CP16152", SYSTEM_LEVEL_USER_SERVICE_FEATURE_DISABLED);
            put("CP16153", SYSTEM_LEVEL_EMERGENCY_FEATURE_DISABLED);
            put("CP16154", EMERGENCY_FEATURE_BIT_DISABLED);
            put("CP16155", DESTINATION_NOT_BELONGS_TO_SUBS_CONTACT_LIST);
            put("CP16156", BROADCAST_GROUP_NOT_ALLOWED_AS_DESTINATIONS);
            put("CP16157", SUBS_DOES_NOT_EXISTS_IN_PROVIDED_DESTINATION_GROUP);
            put("CP16158", PRIMARY_DESTINATION_IS_EMPTY);
            put("CP16159", REMOTE_EMERGENCY_DISABLED_FOR_AUTHORIZED_MDN);
            put("CP16160", REMOTE_EMERGENCY_DISABLED_FOR_TARGET_MDN);
            put("CP16161", SUBSCRIBER_IS_NOT_USER_LICENSE_TYPE);
            put("CP16162", ALIAS_MDN_EXISTS);
            put("CP16163", SUBSCRIBER_IS_USER_LICENSE_TYPE);
            put("CP16164", ALIAS_MDN_DOES_NOT_EXISTS);
            put("CP16165", USER_ID_DOES_NOT_EXISTS);
            put("CP16166", INVALID_CLIENT_PASSWORD);
            put("SP24802", SWITCHING_NOT_ALLOWED);
            put("CP16172", VENDOR_ID_MISMATCH);
            put("SP12057", ERROR_CODE_INVALID_POC_SUBSCRIBER);
            put("CP16187", EMERGENCY_DESTINATION_MAPPING_EXISTS_FOR_CONTACT);
            put("CP16188", EMERGENCY_DESTINATION_MAPPING_EXISTS_FOR_GROUP);
            put("CM10532", OIDC_PROFILE_NOT_FOUND);
            put("CP16189", ADDITIONAL_TALK_GROUP_NOT_EXISTS);
            put("CP16190", ADDITIONAL_TALK_GROUP_EXITS);
            put("CP16191", MAX_ZONE_REACHED);
            put("CP16192", MAX_CHANNEL_REACHED);
            put("CP16193", SAME_ZONE_CHANNEL_CAN_NOT_BE_USED_TWICE);
            put("CP16194", DEST_TYPE_NOT_ALLOWED);
            put("CP16195", EMERG_INIT_PERMISSION_ENABLED);
            put("CP16196", LOCWATCHER_NOT_ALLOWED_LARGE_GROUP);
            put("CP16197", MAX_LARGE_GROUP_PER_CORP_EXCEEDED);
            put("CP16198", MAX_LARGE_BCGROUP_PER_CORP_EXCEEDED);
            put("CP16199", MAX_LARGE_GROUP_PER_SYSTEM_EXCEEDED);
            put("CP16200", ADDITIONAL_TALK_GROUP_NOT_ALLOWED_FOR_NON_BROADCASTER);
            put("CP16204", COMMAND_PACKAGE_ASSIGNED);
            put("CP16205", SCAN_LIST_EXISTS);
            put("CP16206", GROUP_EXISTS);
            put("CP16207", INVALID_ZONE);
            put("CP16208", MAX_STATUS_MSG_PER_OSM_LIST_DB_EXCEEDED);
            put("CP16209", MAX_OSM_SHORT_TEXT_LENGTH_EXCEEDED);
            put("CP16210", MAX_OSM_MSG_LENGTH_EXCEEDED);
            put("CP16211", OSM_LIST_DEFAULT_LIMIT);
            put("CP16212", UNIQUE_OSM_INFO_LIST);
            put("CP16213", OSM_LIST_NAME_EXISTS);
            put("CP16214", OSM_LIST_ID_NOT_EXISTS);
            put("CP16215", OSM_AUTHORIZE_FB_DISABLED);
            put("CP16216", MC_VIDEO_RX_BIT_DISABLED_FOR_AUTHORIZED_MDN);
            put("CP16217", MC_VIDEO_UNCONFIRMED_PULL_BIT_DISABLED_FOR_AUTHORIZED_MDN);
            put("CP16218", MC_VIDEO_UNCONFIRMED_PULL_AND_RX_BIT_DISABLED_FOR_AUTHORIZED_MDN);
            put("CP16219", MC_VIDEO_TX_DISABLED_FOR_TARGET_MDN);
            put("CP16220", SYSTEM_LEVEL_MC_VIDEO_UNCONFIRMED_PULL_DISABLED);
            put("CP16221", BULK_REQUEST_LIMIT_REACHED);
            put("CP16222", UNIQUE_OSM_INFO);
            put("SP12141", MCDIDS_ALREADY_EXISTS);
            put("SP12142", INVALID_MCDIDS);
            put("SP12144", MCXIDS_NOT_ALLOWED_FOR_KODIAK_CLIENTS);
            put("SP12073", ERROR_CODE_SUCCESS);
            put("CP16223", MAX_UP_EXCEEDED);
            put("CP16224", UP_AUTO_ASSIGN_DISABLED);
            put("CP16225", UNIQUE_UP_NAME);
            put("CP16226", GROUP_NOT_EXIST_CORP);
            put("CP16227", UP_NOT_EXIST_DB);
            put("CP16228", MAX_UP_PER_SUBS_EXCEEDED);
            put("CP16229", UPM_BIT_DISABLED);
            put("CP16230", UPM_NOT_EXISTS_IN_CORP);
            put("202",UPM_REQ_ACCEPTED);
            put("CP16231", UP_ASYNC_JOB_EXISTS);
            put("CP16232", UPM_ASSIGNED_TO_SUBS);
            put("CP16233", UPDATE_USERID_NOT_ALLOWED);
            put("CP16234", GROUP_ACROSS_ZONES_NOT_ALLOWED);
            put("CP16235", ZONE_CHANNLE_ALREADY_ASSIGNED_TO_MDN);
            put("CP16236", USER_PROFILE_IS_ALREADY_ASSIGNED);
            put("CP16237", SUBSCRIBER_IS_NOT_MCPTT_COMLIANCE);
            put("CP16240", VLG_SUBLIST_OPERATION_NOT_SUPPORTED);
            put("CP16241", VLG_GROUP_MEMBER_COUNT_EXCEED);
            put("CP16242", VLG_GROUP_MEMBER_MUST_BE_SG_OR_SGPATCH_MDN);
            put("CP16238", VLG_GROUP_MEMBER_INVALID_REQUEST);
            put("CM10533", VLG_IS_NOT_SUPPORTED);
            put("CP16180", VLG_GROUP_TYPE_NOT_SUPPORTED);
            put("CP16243", MC_DEVICE_DISABLED);
            put("CP16244", MCX_CRI_MCPTT_FLAG_DISABLED);
            put("CP16245", MCX_MCX_CRILOC_FLAG_DISABLED);
            put("CP16246", GROUP_PROFILE_ALREADY_EXIST);
            put("CP16247", MAX_GROUP_PROFILE_SIZE_EXCEED);
            put("CP16249", MODIFY_GRPPROFILE_DATA_NOT_ALLOWED);
            put("CP16250", GROUPS_EXIST_FOR_PROFILE);
            put("CP16251", GROUP_NOT_ASSOCIATED_PROFILE);
            put("CP16252", GROUP_PROFILE_DOES_NOT_EXIST);
            put("CP16253", GROUP_PROFILE_FEATURE_NOT_ALLOWED);
            put("CP16254", GROUP_SHARING_FEATURE_NOT_ALLOWED);
            put("CP16255", GROUP_SHARING_NONMCX_NOT_ALLOWED);
            put("CP16256", SHARED_CORPORATE_NOT_EXSITS);
            put("CP16257", GROUPS_NOT_ALLOWED_TOBE_SHARED);
            put("CP16258", GROUP_MEMBER_PROPERTY_NOT_ALLOWED);
            put("CP16259", GROUP_SHARED_FLAG_MODIFY_NOT_ALLOWED);
            put("CP16260", GROUP_SHARED_SUBLIST_SHARED_CORP_NOT_ALLOWED);
            put("CP16261", CORP_GROUP_ID_NOT_EXISTS);
            put("CP16262", ALIAS_MDN_DOES_NOT_BELONGS_TOSUBSMDN);
            put("CP16263", EXTERNAL_CONTACT_NOT_ALLOWED_FOR_SHARED_CORP);
            put("CP16264", TRANSACTION_ID_DOES_NOT_BELONGS_TO_CORP);
            put("CP16265", MAXIMUM_DISPATCHER_EXCEEDED_FOR_MCX_GROUP);
            put("CP16266", USER_PROFILE_DOESNT_BELONG_TO_MDN);
            put("CP16267", SHARED_CORPORATE_OSM_NOT_ALLOWED);
            put("CP16268", LAST_MEMBER_SUBLIST_UPM_MAP_CHECK);
            put("CP16270", USER_PROFILE_SHARING_DISABLED);
            put("CP16271", USER_PROFILE_SHARING_VALID_TRUSTMATRIX);
            put("CP16272", USER_PROFILE_SHARING_CORP_NOT_ALLOWED);
            put("CP16273", USER_PROFILE_SHARING_CORP_ID_NOT_VALID);
            put("CP16274", USER_PROFILE_SHARING_CORP_ONLY_SUBSCRPTION_MDN);
            put("CP16275", USER_PROFILE_SHARING_UNASSIGN_NOT_ALLOWED);
            put("CP16276", PRECONFIG_GROUP_FEATURE_IS_NOT_ALLOWED);
            put("CP16277", MAX_PRE_CONFIG_GROUPS_REACHED);
            put("CP16278", UPDATE_PRECONFIG_GROUP_PARAM_IS_NOT_ALLOWED);
            put("CP16279", UPDATE_PRECONFIG_GROUP_MEMBER_IS_NOT_ALLOWED);
            put("CP16280", PRECONFIG_GROUP_NOT_ALLOWED);
            put("CP16281", UGW_CONFIG_NOT_EXISTS);
            put("CP16282", USER_PROFILE_SHARING_ASSIGN_NOT_ALLOWED);
            put("CP16283", USER_PROFILE_DELETE_NOT_ALLOWED_FOR_SHARED_CORP);
            put("CP16284", COMMON_CONTACT_LIST_SUPPORT_FLAG_DISABLED);
            put("CP16285", COMMON_CONTACT_LIST_LIMIT_EXCEEDED);
            put("CP16286", AUTO_PAIRING_ENABLED);
            put("CP16287", USER_PROFILE_MODIFY_NOT_ALLOWED_FOR_SHARED);
            put("CP16288", COMMON_CONTACT_LIST_LIMIT_PER_SUB_EXCEEDED);
            put("CP16289", UNASSIGN_MDN_NOT_ASSGNED_TO_SUBLIST);
            put("CP16269", COMMON_CONTACT_LIST_REJECTION);
            put("CP16290", UGWINTEROP_CHANGE_SHARED_CORP_NOT_ALLOWED);
            put("CP16117", MAIL_SENDING_NOT_ALLOWED);
            put("CP16291", DONT_SEND_MAIL_NOT_ALLOWED);
            put("CP16292", SYSTEM_LEVEL_RECORDING_FLAG_DISABLED);
            put("CP16293", MAILTYPE_MISS_IN_REQ_FOR_CRI );
            put("CP16294", SYSTEM_LEVEL_CORPORATE_FS_FLAG_DISABLED );
            put("CP16295", MAX_BROADCAST_GROUPS_PER_MEM_REACHED);
            put("CP16296", CONFIGURATIONS_NOT_VALID_FOR_RECORDING);
            put("CP16297", ALL_CORP_NOT_LARGE_GROUP_ENABLED);
            put("CP16298", SYSTEM_LEVEL_SELF_DND_PRIVILEGE_FLAG_DISABLED);
            put("CP16299", EXTERNAL_GROUP_CONTACT_DESTINATION_NOT_ALLOWED);
            put("CP16300", SOURCE_AND_TARGET_NOT_PART_OF_SAME_CORP);
            put("CP16301", SOURCE_AND_TARGET_NOT_HAVE_OF_SAME_TIER_PACKAGE);
            put("CP16302", SOURCE_AND_TARGET_HAVE_NOT_COMPATIBLE_CLIENT_TYPE);
            put("CP16303", ERROR_CAT_ACCESS_CONTROL_FEATURE_NOT_ENABLED);
            put("CP16304", CAT_ACCESS_PER_VALUE_TS_IS_NOT_VALID);
            put("CP16305", SYSTEM_LEVEL_LARGE_AGENCY_DISPATCH_FLAG_DISABLED);
            put("CP16306", MORE_THAN_MAX_ALLOWED_CORP_GROUP);
            put("CP16307", SUBSCRIBER_NOT_A_DISPATCH_CLIENT);
            put("CP16308", AUTHORIZED_LARGE_TG_DISABLED);
            put("CP16309", EMERGCONFIGTIMER_NOT_IN_RANGE);
            put("CP16310", EMERGCONFIGTIMER_FEATURE_DISABLED);
            put("CP16311", MULTIPLE_PARENTS_NODES_NOT_ALLOWED);
            put("CP16312", HIERARCHY_MAX_DEPTH_EXCEEDED);
            put("CP16313", HIERARCHY_LENGTH_EXCEEDED);
            put("CP16314", DULPICATES_TXNID);
            put("CM10559", HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION);
            put("CM10560", HIERARCHY_HAS_ASSOCIATED_SUBSCRIBERS);
            put("CM10561", HIERARCHY_HAS_ASSOCIATED_GROUPS);
            put("CP16315",IDNAME_ALREADY_EXISTS);
            put("CP16316", INVALID_GEO_CODES);
            put("CP16317", INVALID_HIERARCHYID_CORPID_MAP);
            put("CP16318", GEOCODE_NOT_CONFIGURED_IN_THE_SYSTEM);
            put("CM10563", HIERARCHY_EXISTS_IN_THE_CORPORATE);
            put("CM10564", MODIFIED_LIST_MISSING);
            put("CM10565", GROUP_DELETETION_IS_NOT_ALLOWED_FROM_SHARED_CORPORATE);
            put("CP16319", PARENT_CHILD_HIERARCHY_NOT_SAME);
            put("CM10566", SOURCE_HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION);
            put("CM10567", TARGET_HIERARCHY_ID_NOT_BELONGS_TO_THE_CORPORATION);
            put("CM10568", TRUST_MATRIX_ENTRY_NOT_FOUND);
            put("CM10569", CANNOT_DELETE_TRUST_MATRIX);
            put("CP16320", GROUPS_NOT_ALLOWED_TOBE_SHARED_WITH_HIERARCHY);
            put("CP16321", ROOT_HIERARCHY_MODIFICATION_NOT_ALLOWED);
            put("CP16322", OSM_GROUP_ASSOCIATED_WITH_PROFILE);
            put("CP16323", SUBSCRIBER_ASSOCIATE_WITH_GEOCODE);
        }
    };

    public static final int NO_PRIORITY = 99;
    public static final String INVALID_SERVICE_AUTH_STATUS = "-1";
    public static final String GRPBROADCASTER = "1";

    public static enum PUBLIC_SUBSCRIPTION_TYPE {
        UNKNOWN(-1), NONE(0), PUBLIC(1);

        int publicSubscriptionType;

        PUBLIC_SUBSCRIPTION_TYPE(int type) {
            this.publicSubscriptionType = type;
        }

        public int value() {
            return publicSubscriptionType;
        }
    }

    public static enum CORP_SUBSCRIPTION_TYPE {
        UNKNOWN(-1), NONE(0), CORPORATE(1);

        int corpSubscriptionType;

        CORP_SUBSCRIPTION_TYPE(int type) {
            this.corpSubscriptionType = type;
        }

        public int value() {
            return corpSubscriptionType;
        }
    }

    public static enum SUBSCRIPTION_TYPES {
        PUBLIC(0), CORPORATE(1), CORPORATE_AND_PUBLIC(2);

        int subscription_Type;

        SUBSCRIPTION_TYPES(int type) {
            this.subscription_Type = type;
        }

        public int value() {
            return subscription_Type;
        }
    }

    public static final String NOT_APPLICABLE = "NA";

    public static enum DB_POC_STATUS {
        PROVISIONED(0), UNUSED(1), ACTIVATED(2), DEACTIVATED(3), DELETIONINPROGRESS(4);
        int dbPoCStatus;

        DB_POC_STATUS(int type) {
            this.dbPoCStatus = type;
        }

        public int value() {
            return dbPoCStatus;
        }
    }

    public static enum POC_STATUS {
        PROVISIONED(1), ACTIVATED(2), DEACTIVATED(3);
        int poCStatus;

        POC_STATUS(int type) {
            this.poCStatus = type;
        }

        public int value() {
            return poCStatus;
        }
    }

    public static final int OK = 200;
    public static final int BAD_REQUEST = 400;
    public static final int NOT_FOUND = 404;
    public static final int SERVER_ERROR = 500;
    public static final int REQUEST_TIMEOUT = 408;
    public static final int CONFLICT = 409;
    public static final int PRECONDITION_FAILED = 412;
    public static final int ACCEPTED = 202;
    public static final int TOO_MANY_REQUESTS = 429;

    public static final String  S_OK = "200";
    public static final String S_BAD_REQUEST = "400";
    public static final String S_NOT_FOUND = "404";
    public static final String S_SERVER_ERROR = "500";
    public static final String S_REQUEST_TIMEOUT = "408";

    public static final String S_ACCEPTED = "202";
    public static final String S_CONFLICT = "409";
    public static final String S_UNPROCESSABLE_ENTITY = "422";
    public static final String  S_TOO_MANY_REQUESTS = "429";


    public static final String REQUEST_TIMEOUT_MESSAGE = "Request Timed Out";
    public static final String SERVER_ERROR_MESSAGE = "Server Busy or Internal Server Error";
    public static final String CONFLICT_ERROR_MESSAGE = "Customized Error code from Server";
    public static final String NOT_FOUND_ERROR_MESSAGE = "Record Not Found for provided input";
    public static final String BAD_REQUEST_ERROR_MESSAGE = "Invalid Input Provided or Input request type malfunction or Bad Request";
    public static final String HTTP_SUCCESS_MESSAGE = "Data Fetched Successfully";
    public static final String HTTP_ACCEPTED_MESSAGE = "Request Accepted";

    public static final String SUCCESS_CODE = "200";
    public static final String SUCCESS_MESSAGE = "Success";
    public static final String TOO_MANY_REQUESTS_MESSAGE = "Too Many Requests";
	public static final String DUPLICATE_ASSIGN_UPM_REQUEST = "Duplicate request for assign user profile for mdn";

    // header Params:
    public static final String MASTERLIST_VERSION_ID = "masterListVersionId";
    //Backward Compatability:
    public static final String CORP_SOAP_VERSION = "1.0";

    //added 08/07/19
    public static final String SUBSYSTEMID = "727";
    public static final String AUDITFEATUREID = "4041";
    public static final String AUDITSEPERATOR = "|";
    public static final String COLON = ":";

    public static final String X_FORWARDED_FOR = "X-Forwarded-For";
    public static final String X_FORWARDED_PROTO = "X-Forwarded-Proto";
    public static final String X_FORWARDED_HOST = "X-Forwarded-Host";
    public static final String X_KN_F5PTTSERVERID = "X-KN-F5PttServerId";
    public static final String USER_AGENT = "User-Agent";

    public static final String URL = "URL";
    public static final String REQUEST_WEB_SERVICE_RESOURCE = "RequestWebServicesResource";
    public static final String SOURCE_IP = "SourceIP";
    public static final String REQUEST_PROTOCOL = "RequestProtocol";
    public static final String REQUESTED_DOMAIN = "RequestedDomain";
    public static final String DESTINATION_IP = "DestinationIP";
    public static final String F5_PTTSERVER_ID = "F5PttServerId";
    public static final String ZERO = "0";
    public static final String FIFTY = "50";
    public static final String ONE = "1";
    public static final String HUNDRED = "100";
    public static final String FETCH_SIZE100 = "fetchSize100";
    public static final String FETCH_SIZE1000 = "fetchSize1000";
    public static final int TWENTY = 20;
    //
    public static final String FEATURE_ENABLED = "1";
    public static final String FEATURE_DISABLED = "0";

    public static final String XDMCORPQ = "XDMCORPQ1";
    public static final String XDMCORPWriteQ = "XDMCORPWriteQ1";

    public enum UPM_JOB_STATUS {

        NEW(0),
        INPROGRESS(1),
        COMPLETE(2),
        FAILED(3);

        int status;

        UPM_JOB_STATUS(int status) {
            this.status = status;
        }

        public int status() {
            return status;
        }

    }

    // getAllCorpSubscrFeatureSets
    public static final int WPT_POCCORP_GET_ALL_SUBS_FEATURE_SET_NUM_REQ_RCVD = 40090;
    public static final int WPT_POCCORP_GET_ALL_SUBS_FEATURE_SET_NUM_SUCC_RESP = 40091;
    public static final int WPT_POCCORP_GET_ALL_SUBS_FEATURE_SET_NUM_REQ_TIMEOUT = 40092;

    //    Constants for AuthZ - Policy Types
    public static final int POLICY_TYPE_SUPER_ADMIN = 1;
    public static final int POLICY_TYPE_CAT_ORG_ADMIN = 2;
    public static final int POLICY_TYPE_CAT_DEPT_ADMIN = 3;
    public static final int POLICY_TYPE_CAT_READONLY = 4;
    public static final int POLICY_TYPE_REPLAY_ADMIN = 5;

    //    Constants for AuthZ - Role Types
    public static final int ROLE_TYPE_SUPER_ADMIN = 21;
    public static final int ROLE_TYPE_CAT_ORG_ADMIN = 22;
    public static final int ROLE_TYPE_CAT_DEPT_ADMIN = 23;
    public static final int ROLE_TYPE_CAT_READONLY = 24;
    public static final int ROLE_TYPE_REPLAY_ADMIN = 25;

    //    Constants for AuthZ - Object Types
    public static final int OBJECT_TYPE_OBJECT = 61;
    public static final int OBJECT_TYPE_FOLDER = 62;

    //    AuthZ Protocol Version
    public static final String AUTHZ_PROTOCOL_VERSION = "v1";
    public static final String AUTHZ_PROTOCOL_VERSION_V2 = "1.0";

    //    Constants for AuthZ
    public static final int CORPSOAPMgmt = 565;

    //    Constants for AuthZ - Scope Types
    public static final int SCOPE_TYPE_AGENCY = 81;
    public static final int SCOPE_TYPE_HIERARCHY = 82;

    //    Constants for AuthZ - Filter Types
    public static final int FILTER_TYPE_ALL = 0;
    public static final int FILTER_TYPE_BASED_ON_ENTITY_TYPE = 1;
    public static final int FILTER_TYPE_BASED_ON_RELATION = 2;
    public static final int FILTER_TYPE_OWNED_ENTITIES = 3;
    public static final int FILTER_TYPE_ADMIN_OWNER_RELATION = 4;
    public static final int FILTER_TYPE_MANAGER_RELATION = 5;
    public static final int FILTER_TYPE_EDITOR_RELATION = 6;
    public static final int FILTER_TYPE_VIEWER_RELATION = 7;
    public static final int FILTER_TYPE_CHILD_ENTITIES = 8;
    public static final int FILTER_TYPE_HAS_A_RELATION = 9;
    //    Constants for AuthZ - Resource Types
    public static final int RESOURCE_CORPORATION_SPAN_OF_CONTROL = 101;
    public static final int RESOURCE_AGENCY_SPAN_OF_CONTROL = 102;
    public static final int RESOURCE_SUB_AGENCY_SPAN_OF_CONTROL = 103;
    public static final int RESOURCE_EXTERNAL_USERS = 104;
    public static final int RESOURCE_TRUST_MATRIX = 105;
    public static final int RESOURCE_SUBSCRIBER_ORG_MANAGEMENT = 106;
    public static final int RESOURCE_GROUP_SHARING = 107;
    public static final int RESOURCE_ORGANIZATION = 108;
    public static final int RESOURCE_PTT_APP_SETTING = 109;
    public static final int RESOURCE_RECORDING_PRIVILEGES = 110;
    public static final int RESOURCE_ASSET_MANAGER_PRIVILEGES = 111;
    public static final int RESOURCE_ORG_ADMIN_MANAGEMENT = 112;
    public static final int RESOURCE_DEPT_ADMIN_MANAGEMENT = 113;
    public static final int RESOURCE_READONLY_USER_MANAGEMENT = 114;
    public static final int RESOURCE_REPLAY_ADMIN = 115;
    public static final int RESOURCE_EXTERNAL_APPROVAL_FLOW = 116;
    public static final int RESOURCE_OSM = 117;
    public static final int RESOURCE_INTEROP_CONNECTIONS = 118;
    public static final int RESOURCE_USER_PROFILE = 119;
    public static final int RESOURCE_USER_SET = 120;
    public static final int RESOURCE_GROUP_PROFILE = 121;
    public static final int RESOURCE_TALKGROUP = 122;
    public static final int RESOURCE_PTT_SUBSCRIBER = 123;
    public static final int RESOURCE_INTEGRATED_USERS = 124;
    public static final int RESOURCE_ROLE_AND_ADMIN = 125;
    public static final int RESOURCE_SUBSCRIBER_CONTACT_LIST = 126;
    public static final int RESOURCE_PRIVATE_CONTACT_LIST = 127;
    public static final int RESOURCE_PUBLIC_GROUP = 128;
    public static final int RESOURCE_SCANLIST = 129;
    public static final int RESOURCE_DEVICE_PROFILE = 130;
    public static final int RESOURCE_CLIENT_SETTINGS = 131;
    public static final int RESOURCE_CORPORATE_PROFILE = 132;
    public static final int RESOURCE_STATISTICS_AND_REPORTS = 133;
    public static final int RESOURCE_MEDIA_ACCESS = 134;
    public static final int RESOURCE_REDACTION = 135;
    public static final int RESOURCE_ANNOTATION = 136;
    public static final int RESOURCE_INCIDENT_ACCESS = 137;
    public static final int RESOURCE_INCIDENT_CLIPS = 138;
    public static final int RESOURCE_USER_ACCESS = 139;
    public static final int RESOURCE_DASHBOARD_NOTIFICATION = 140;
    public static final int RESOURCE_REPORTS = 141;
    public static final int RESOURCE_ADVANCE_PERMISSIONS = 142;

    //    Constants for AuthZ - Protocol Types
    public static final int PROTOCOL_TYPE_REST = 201;
    public static final int PROTOCOL_TYPE_RMQ = 202;
    public static final int PROTOCOL_TYPE_NTLV = 203;
    public static final int PROTOCOL_TYPE_GRPC = 204;

    //    Constants for AuthZ - Rule Types
    public static final int RULE_TYPE_SIMPLE = 501;
    public static final int RULE_TYPE_COMPLEX = 502;

    //    Constants for AuthZ - Principal Types
    public static final int PRINCIPAL_TYPE_USER = 521;
    public static final int PRINCIPAL_TYPE_SERVICE = 522;
    public static final int PRINCIPAL_TYPE_USER_GROUP = 523;

    //    Constants for AuthZ - Actor Types
    public static final int ACTOR_TYPE_CAT_SU = 541;
    public static final int ACTOR_TYPE_CAT_ORG_ADMIN = 542;
    public static final int ACTOR_TYPE_CAT_DEPT_ADMIN = 543;
    public static final int ACTOR_TYPE_CAT_READONLY = 544;
    public static final int ACTOR_TYPE_REPLAY_ADMIN = 545;

    //    Constants for AuthZ - Application IDs
    public static final int APP_ID_AUTHSERVICE = 560;
    public static final int APP_ID_WCSR = 561;
    public static final int APP_ID_CATUI = 562;
    public static final int APP_ID_SOAPPROV_SERVICE = 563;
    public static final int APP_ID_IDSPROV_SERVICE = 564;
    public static final int APP_ID_CORPSOAP_MGMT = 565;
    public static final int APP_ID_WDS = 566;
    public static final int APP_ID_XDMS = 567;
    public static final int APP_ID_OIDCXCAP = 568;
    public static final int APP_ID_MCSXCAP = 569;
    public static final int APP_ID_CLIENTSUPPORT = 570;
    public static final int APP_ID_CLIENTACT_SERVICE = 571;
    public static final int APP_ID_KMS = 572;
    public static final int APP_ID_KMSWS = 573;
    public static final int APP_ID_XCAPSN = 574;
    public static final int APP_ID_XDMDATAINTF = 575;

    public static final String WEBSERVER_RATE_LIMIT_FLAG = "WEBSERVER_RATE_LIMIT_FLAG";
    public static final String RATE_LIMITER_INTERVAL = "RATE_LIMITER_INTERVAL";
    public static final String RATE_LIMIT_CAPACITY = "RATE_LIMIT_CAPACITY";
    public static final String TEMPORAL_ALLOCATE_MAX_QUEUE_DEPTH = "TEMPORAL_ALLOCATE_MAX_QUEUE_DEPTH";
    public static final String AUTHZ_SERVICE_ENABLE = "AUTHZ_SERVICE_ENABLE";

    public enum XDM_VALIDATION_TYPE {
        HIERARCHY_LENGTH_EXCEEDED("Validator.KNEC-CP16313"),
        HIERARCHY_DEPTH_EXCEEDED("Validator.KNEC-CP16312"),
        MULTIPLE_PARENTS_NODES_NOT_ALLOWED("Validator.KNEC-CP16311"),
        GEOCODE_NOT_CONFIGURED_IN_THE_SYSTEM("Validator.KNEC-CP16318"),
        PARENT_CHILD_HIERARCHY_NOT_SAME("Validator.KNEC-CP16319"),
        ROOT_HIERARCHY_MODIFICATION_NOT_ALLOWED("Validator.KNEC-CP16321"),
        GROUP_ASSOCIATED_WITH_PROFILE("Validator.KNEC-CP16322"),
        SUBSCRIBER_ASSOCIATE_WITH_GEOCODE("Validator.KNEC-CP16323"),
        ;

        private final String errorCode;

        XDM_VALIDATION_TYPE(String errorCode) {
            this.errorCode = errorCode;
        }

        public String getErrorCode() {
            return errorCode;
        }
        // Cached set built once from enum values -> lookup average O(1)
        private static final Set<String> XDM_ERROR_CODES = Arrays.stream(XDM_VALIDATION_TYPE.values())
                        .map(XDM_VALIDATION_TYPE::getErrorCode)
                        .collect(java.util.stream.Collectors.toSet());
        public static boolean isXdmValidation(String code) {
            return XDM_ERROR_CODES.contains(code);
        }

    }
}

