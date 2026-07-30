/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.resources;

import com.kodiak.microservices.platform.logger.KnLogger;
import java.util.Map;

public class KnConstants {
    private static final KnLogger knLogger = KnLogger.getLogger(KnConstants.class);

    public static final String MDN = "MDN";
    public static final String MDNLIST = "MDNLIST";
    public static final String USERIDS = "USERIDS";
    public static final String HIERARCHY_TYPE = "HIERARCHY_TYPE";
    public static final String SERVICE_AUTH_STATUSS = "SERVICEAUTHSTATUS";
    public static final String ROAM_NA_CLIENT_TYPES = "ROAM_NA_CLIENT_TYPES";
    public static final Integer TIER_PKG_TYPE = 1;
    public static final Integer ADDON_PKG_TYPE = 2;
    public static final String ADD_ACTION = "Add";
    public static final String EMERGENCY_CONF_TIMER_FEATURE = "EMERGENCY_CONF_TIMER_FEATURE";
    public static final String ERROR_CODE_INTERNAL_ERROR = "Validator.KNEC-MD30004";
    public static final String ENABLED_STRING = "1";
    public static final String LIBRARY_NAME_CORP_MGMT = "CORPLIB";
    //boolean flags
    public static final boolean FALSE = Boolean.FALSE;
    public static final boolean TRUE = Boolean.TRUE;
    public static final String DEFAULT_HOOK_CLASSNAME = "com.kodiak.utilities.processinvoker.test.KnDefaultUserHook";
    public static final int SUCCESS = 0;
    public static final int FAILURE = 1;
    public static final int INTERNAL_SUBSC_CLIENT_TYPE = 0;

    public static enum SERVICE_AUTH_STATUS {
        PROVISIONED(0),
        UNUSED(1),
        ACTIVATED(2),
        DEACTIVATED(3),
        DELETION_IN_PROGRESS(4),
        THIRDPARTYPOCCLIENT(6),

        MARKED_FOR_ASYNC_DELETION(10),
        MOBILE_CLIENT(13);
        int serviceAuthStatus;

        SERVICE_AUTH_STATUS(int status) {
            this.serviceAuthStatus = status;
        }

        public int value() {
            return serviceAuthStatus;
        }
    }
    public static enum SUBS_CLIENT_TYPE {
        UNKNOWN(0),
        HANDSET(1),
        DESKTOP(2),
        DISPATCH_CLIENT(3),
        POC_DONOR_RADIO(4),
        POC_WIFIONLY(5),
        THIRDPARTYPOCCLIENT(6),
        POC_NNI_Alias_MDN(7),
        POC_NNI_Group_MDN(8),
        // RESERVED(9), reserved for future use
        CROSS_CARRIER_PTT_CLIENT(10),
        PDVCONNECT(11),
        THIRDPARTYDISPATCHERCLIENT(12),
        MOBILE_CLIENT(13),

        //LMR client type changes
        PTTRADIOHANDSETCLIENT(14),
        PTTRADIOCROSSCARRIERCLIENT(15),
        PTTRADIOWIFIONLYCLIENT(16),
        SGMDNPATCH(17),
        DATAGROUPMDN(18),
        STANDALONECAMERA(19);

        int subsClientType;

        SUBS_CLIENT_TYPE(int type) {
            subsClientType = type;
        }

        public int value() {
            return subsClientType;
        }
    }
    public static enum CORP_SUBSCRIPTION_TYPE {
        NONE(0), CORPORATE(1);

        int corpSubscriptionType;

        CORP_SUBSCRIPTION_TYPE(int type) {
            this.corpSubscriptionType = type;
        }

        public int value() {
            return corpSubscriptionType;
        }
    }

    public enum DESTINATION_PRIORITY {
        FIRST_PRIORITY(1),
        SECOND_PRIORITY(2);

        final int priority;

        DESTINATION_PRIORITY(int priority) {
            this.priority = priority;
        }

        public int value() {
            return priority;
        }
    }
    public static enum DESTINATION_TYPE_MGMT {
        CONTACT(1),
        GROUP(2);

        int destTypeMgmt;

        DESTINATION_TYPE_MGMT(int destTypeMgmt) {
            this.destTypeMgmt = destTypeMgmt;
        }

        public int value() {
            return destTypeMgmt;
        }
    }

    public static enum SUBSCR_CLIENT_TYPE {
        GROUPMDN(8),
        PDVCONNECT(11),
        //LMR client type changes
        SGMDNPATCH(17);

        int subsClientType;

        SUBSCR_CLIENT_TYPE(int type) {
            subsClientType = type;
        }

        public int value() {
            return subsClientType;
        }

        private static final Map<Integer, KnConstants.SUBSCR_CLIENT_TYPE> map = new java.util.HashMap<>();

        static {
            for (SUBSCR_CLIENT_TYPE element : SUBSCR_CLIENT_TYPE.values()) {
                map.put(element.value(), element);
            }
        }

    }
}