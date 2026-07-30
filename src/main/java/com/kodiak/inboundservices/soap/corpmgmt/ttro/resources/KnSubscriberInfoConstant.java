/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.resources;

import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.inboundservices.soap.corpmgmt.ttro.dto.KnSubsProfileDTO;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KnSubscriberInfoConstant {

    public static final String TABLENAME = "DG.POCSUBSCRINFO";
    public static final String POCSUBSCR_ALIASIDLIST = "DG.POCSUBSCR_ALIASIDLIST";
    public static final String MDN = "MDN";
    public static final String ALIASIDINFOLIST = "ALIASIDINFOLIST";
    public static final String ALIASISSUERLIST = "ALIASISSUERLIST";
    public static final String ALIASID = "ALIASID";
    public static final String ALIAS_ISSUER = "ALIAS_ISSUER";
    public static final String ALIASID_TYPE = "ALIASID_TYPE";
    public static final String ALIAS_MDN = "ALIAS_MDN";
    public static final String THIRD_PARTY_USER = "THIRD_PARTY_USER";
    public static final String THIRD_PARTY_ACCT_ID = "THIRD_PARTY_ACCT_ID";
    public static final String QRY_GET_SUBS_ALIASID_INFO = "SELECT MDN,ALIASID,ALIAS_ISSUER,ALIASID_TYPE FROM " + POCSUBSCR_ALIASIDLIST + "" +
            " WHERE ALIASID IN ("+ALIASIDINFOLIST+") AND ALIAS_ISSUER IN ("+ALIASISSUERLIST+")";

    public static final String SELECT_TP_USER_VENDOR_QRY ="select MDN, THIRD_PARTY_USER, THIRD_PARTY_ACCT_ID from DG.THIRD_PARTY_USER_MDN_MAP TPU "
            + "JOIN DG.THIRD_PARTY_ACCOUNT_INFO TPA ON TPU.THIRD_PARTY_ID = TPA.THIRD_PARTY_ID WHERE MDN in (MDNLIST)";
    public static final String QRY_GET_SUBSCR_CAMERA_INFO = "SELECT IP_IDENTIFIER,CAM_SERIAL_ID FROM DG.SUBSCR_CAMERA_INFO WHERE MDN = ?";
    public static final String QRY_SEL_DEVICE_ID_BY_MDN = "SELECT REQ_DEVICEID FROM DG.DEVICE_INFO WHERE DEVICE_SUBSCR_MDN = ?";
    public static final String QRY_GET_SUBS_ALIASID_INFO_BY_MDN = "SELECT MDN,ALIASID,ALIAS_ISSUER,ALIASID_TYPE FROM "+POCSUBSCR_ALIASIDLIST + "" +
            " WHERE MDN IN MDNLIST";
    public static final String QRY_GET_SUBS_ALIASID_INFO_LIST = "SELECT MDN, CORPID, ALIAS_MDN, USER_ID FROM DG.POCSUBSCRINFO WHERE ALIAS_MDN IN (MDNLIST)";
    //corpInfo
    public static final String CORPINFO_TABLE = "DG.POCCORPINFO";
    public static final String EXTCORPID = "EXTCORPID";
    public static final String CORPID = "CORPID";
    public static final String PRIVACY_AMB_DISC_LISTEN = "PRIVACY_AMB_DISC_LISTEN";
    public static final String XDMSHOME = "XDMSHOME";
    public static final String CORPNAME = "CORPNAME";
    public static final String CORPFS1 = "CORPFS1";
    public static final String OPSCORPFS1 = "OPSCORPFS1";
    public static final String CORPFS2 = "CORPFS2";
    public static final String OPSCORPFS2 = "OPSCORPFS2";
    public static final String MAX_SUBSCRS = "MAXSUBSCRS";
    public static final String MAX_CORP_LISTS = "MAXCORPLISTS";
    public static final String MAX_MEMBERS_PER_CORP_LIST = "MAXMEMBERSPERCORPLIST";
    public static final String MAX_CORP_GROUPS = "MAXCORPGROUPS";
    public static final String MAX_MEMBERS_PER_CORP_GROUP = "MAXMEMBERSPERCORPGROUP";
    public static final String PAIRED_CONTACT_LIST_ID = "PAIREDCONTACTLISTID";
    public static final String POCHOME = "POCHOME";
    public static final String LINKED_GW_KEY="LINKED_GW_KEY";
    public static final String SUBSCR_DEF_PTTRADIO="SUBSCR_DEF_PTTRADIO";
    public static final String DYNAMIC_QOS_FLAG = "DYNAMICQOSFLAG";
    public static final String CORP_HIERARCHY = "CORP_HIERARCHY";
    public static final String WEB_DISPATCH_ENABLED = "WEB_DISPATCH_ENABLED";

    //CorpTier
    public static final String TIME_SLOT_TYPE = "TIME_SLOT_TYPE";
    public static final String DRX_VALUE = "DRX_VALUE";
    public static final String DRX_THRESHOLD_COUNT = "DRX_THRESHOLD_COUNT";
    public static final String DRX_MO = "DRX_MO";
    public static final String DRX_MT = "DRX_MT";
    public static final String CALL_HISTORY_DURATION = "CALL_HISTORY_DURATION";
    public static final String DATA_PURGE_DURATION = "DATA_PURGE_DURATION";
    public static final String FIXEDTS_START_TIME = "FIXEDTS_START_TIME";
    public static final String FIXEDTS_END_TIME = "FIXEDTS_END_TIME";
    public static final String ADDINFO_TABLENAME = "DG.POCSUBSCR_ADDLINFO";
    public static final String TIER_PKG_CODE = "TIER_PKG_CODE";
    public static final String DATA_PKG_ID = "DATA_PKG_ID";
    public static final String ONBOARDINGMAILS_REQ = "ONBOARDINGMAILS_REQ";
    public static final String ADDON_PKGCODE="ADDON_PKGCODE";
    public static final String USER_PROFILE_NAME = "userProfileName";
    public static final String QRY_SELECT_ADDONPACKAGES="SELECT "+ ADDON_PKGCODE +" FROM DG.SUBSCR_ADDON_PKGINFO WHERE "+ MDN+" = ? ";
    public static final String QRY_SELECT_USER_PROFILE_NAME = "SELECT USER_PROFILE_NAME FROM  DG.POCSUBSCR_ADDLINFO WHERE MDN = ? ";

    //getSelectSubsProfileQuery static values

    public static final String POC_HOME = "POCHOME";
    public static final String PRESENCE_HOME = "PRESENCEHOME";
    public static final String XDMS_HOME = "XDMSHOME";
    public static final String SUBSCR_CREATION_TIME = "SUBSCRCREATIONTIME";
    public static final String LAST_PROFILE_UPDATE_TIME = "LASTPROFILEUPDATETIME";
    public static final String SUBSCR_NAME = "SUBSCRNAME";
    public static final String SERVICE_AUTH_STATUS = "SERVICEAUTHSTATUS";
    public static final String PUBLIC_SUBSCRIPTION_TYPE = "PUBLICSUBSCRIPTIONTYPE";
    public static final String CORP_SUBSCRIPTION_TYPE = "CORPSUBSCRIPTIONTYPE";
    public static final String CORP_ID = "CORPID";
    public static final String CORPCONTACTLISTID = "CORPCONTACTLISTID";
    public static final String CORP_CONTACT_PAIRING_IND = "CORPCONTACTPAIRINGIND";
    public static final String IMEI = "IMEI";
    public static final String CLIENT_PASSWORD = "CLIENT_PASSWORD";
    public static final String PAY_TYPE = "PAYTYPE";
    public static final String AFFILIATE_ID = "AFFLIATEID";
    public static final String USER_AGENT = "USERAGENT";
    public static final String EMAIL = "EMAIL";
    public static final String CLIENT_TYPE = "CLIENT_TYPE";
    public static final String DISPATCH_GRP_MEMBER = "DISPATCH_GRP_MEMBER";
    public static final String ACTIVE_FS1 = "ACTIVEFS1";
    public static final String CLIENT_FS1 = "CLIENTFS1";
    public static final String SUBS_FS1 = "SUBSCRIBERFS1";
    public static final String OPS_FS1 = "OPSFS1";
    public static final String CLIENTPV_MAJORVERSION = "CLIENTPV_MAJORVERSION";
    public static final String CLIENTPV_MINORVERSION = "CLIENTPV_MINORVERSION";
    public static final String DISPATCH_TYPE = "DISPATCH_TYPE";
    public static final String USER_ID = "USER_ID";
    public static final String LOWER_USER_ID = "LOWER(USER_ID)";
    public static final String DERIVED_KEY = "DERIVED_KEY";
    public static final String ACCOUNT_ID = "ACCOUNT_ID";
    public static final String PAMACC_ID = "PAMACCID";
    public static final String CORPADMIN_FS1 = "CORPADMINFS1";
    public static final String LAST_ACTIVATION_TIME = "LAST_ACTIVATION_TIME";
    public static final String CLIENT_SW_INF="CLIENT_SW_INFO";
    public static final String CLIENT_PLATFORM_TYPE="CLIENT_PLATFORM_TYPE";
    public static final String VOCODERID = "VOCODERID";
    public static final String ADDLINFO = "ADDLINFO";
    public static final String SERVICE_STATUS_OP = "SERVICE_STATUS_OP";
    public static final String SERVICE_STATUS_AUTHUSER = "SERVICE_STATUS_AUTHUSER";
    public static final String UFMI = "UFMI";
    public static final String IDEN_USERNAME = "iDI_USERNAME";
    public static final String IDEN_PASSWORD = "iDI_E_PASSWORD";
    public static final String IDEN_BUSUNITID = "iDI_BUID";
    public static final String XDMS_FS1 = "XDMSFS1";
    public static final String DERIVEDKEY = "DERIVED_KEY";
    public static final String LICENSE_TYPE = "LICENSE_TYPE";
    public static final String QPPPACKID = "QPPPACKID";
    public static final String SEGMENT_INDICATOR = "SEGMENT_INDICATOR";
    public static final String MCPTT_COMPLIANCE = "MCPTT_COMPLIANCE";
    public static final String MC_PTTID = "MC_PTTID";;
    public static final String ACTIVE_FS2 = "ACTIVEFS2";
    public static final String CLIENT_FS2 = "CLIENTFS2";
    public static final String SUBS_FS2 = "SUBSCRIBERFS2";
    public static final String OPS_FS2 = "OPSFS2";
    public static final String CORPADMIN_FS2 = "CORPADMINFS2";
    public static final String USERPROFILEFS2 = "USERPROFILEFS2";
    public static final String XDMS_FS2 = "XDMSFS2";
    public static final String PRIVACY_OPT_STATUS = "PRIVACY_OPT_STATUS";
    public static final String  MC_VIDEOID = "MC_VIDEOID";
    public static final String  MC_DATAID = "MC_DATAID";
    public static final String  MC_ID = "MC_ID";
    public static final String  USERPROFILEINDEX = "USERPROFILEINDEX";
    public static final String  USERPROFILEID = "USERPROFILEID";
    public static final String  ISDEFAULTPROFILE = "ISDEFAULTPROFILE";
    public static final String FEATURE_REL_VERSION = "FEATURE_REL_VERSION";
    public static final String CAMERA_TYPE = "CAMERA_TYPE";

    public static final String GET_MDN_BY_USING_ALIAS_MDN = "SELECT MDN, CORPID, ALIAS_MDN, USER_ID FROM DG.POCSUBSCRINFO WHERE ALIAS_MDN IN (MDNLIST)";

    public static final String GET_MDN_BY_USING_USER_ID = "SELECT MDN, CORPID, ALIAS_MDN, USER_ID FROM DG.POCSUBSCRINFO WHERE USER_ID IN (USERIDS)";

    public static final String SELECT_SUBSCRIBER_FEATURE_SET = "SELECT MDN, CLIENTFS1, CORPADMINFS1, CLIENTFS2, CORPADMINFS2 " +
            "FROM DG.POCSUBSCRINFO WHERE CORPID = ? AND nvl(USERPROFILEINDEX,0)=0;";
    public static StringBuilder getSelectSubsProfileQuery() {
        StringBuilder strBuffer = new StringBuilder();
        strBuffer.append("SELECT ");
        strBuffer.append(MDN).append(", ").append(POC_HOME).append(", ").append(PRESENCE_HOME).append(", ")
                .append(XDMS_HOME).append(", ").append(SERVICE_AUTH_STATUS).append(", ")
                .append(PUBLIC_SUBSCRIPTION_TYPE).append(", ").append(CORP_SUBSCRIPTION_TYPE).append(", ")
                .append(CORP_ID).append(", ").append(CORP_CONTACT_PAIRING_IND).append(", ").append(IMEI).append(", ")
                .append(AFFILIATE_ID).append(", ").append(PAY_TYPE).append(", ").append(SUBSCR_CREATION_TIME)
                .append(", ").append(LAST_PROFILE_UPDATE_TIME).append(", ").append(CORPCONTACTLISTID).append(", ")
                .append(USER_AGENT).append(", ").append(CLIENT_PASSWORD).append(", ").append(EMAIL).append(", ")
                .append(CLIENT_TYPE).append(", ").append(DISPATCH_GRP_MEMBER).append(", ").append(SUBS_FS1).append(", ")
                .append(CLIENT_FS1).append(", ").append(ACTIVE_FS1).append(", ").append(OPS_FS1).append(", ")
                .append(CLIENTPV_MAJORVERSION).append(", ").append(CLIENTPV_MINORVERSION).append(", ")
                .append(ACCOUNT_ID).append(", ").append(PAMACC_ID).append(",").append(CORPADMIN_FS1).append(" , ")
                .append(VOCODERID).append(" , ").append(ADDLINFO).append(" , ").append(LAST_ACTIVATION_TIME)
                .append(" , ").append(DISPATCH_TYPE).append(" , ").append(USER_ID).append(" , ").append(DERIVED_KEY).append(" , ").append(SUBSCR_NAME)
                .append(" , ").append(UFMI).append(" , ").append(IDEN_USERNAME).append(" , ").append(IDEN_PASSWORD)
                .append(" , ").append(IDEN_BUSUNITID).append(" , ").append(SERVICE_STATUS_OP).append(" , ")
                .append(SERVICE_STATUS_AUTHUSER).append(" , ").append(XDMS_FS1).append(" , ").append(LICENSE_TYPE)
                .append(" , ").append(ALIAS_MDN).append(" , ").append(QPPPACKID).append(" , ").append(SEGMENT_INDICATOR)
                .append(" , ").append(MCPTT_COMPLIANCE).append(" , ").append(SUBS_FS2).append(", ")
                .append(CLIENT_FS2).append(", ").append(ACTIVE_FS2).append(", ").append(OPS_FS2).append(",").append(CORPADMIN_FS2)
                .append(" , ").append(XDMS_FS2).append(" , ").append(MC_ID).append(" , ").append(MC_PTTID).append(" , ")
                .append(MC_VIDEOID).append(" , ").append(MC_DATAID).append(" , ").append(USERPROFILEINDEX).append(" , ").append(ISDEFAULTPROFILE).
                append(" , ").append(FEATURE_REL_VERSION).append(" , ").append(CLIENT_SW_INF).append(" , ").append(CLIENT_PLATFORM_TYPE).append(" , ").append(DYNAMIC_QOS_FLAG)
                .append(" , ").append(DERIVEDKEY).append(" , ").append(USERPROFILEFS2).append(" , ").append(USERPROFILEID).append(" , ").append(CAMERA_TYPE)
                .append(" , ").append(PRIVACY_OPT_STATUS);;
        strBuffer.append(" FROM ").append(TABLENAME).append(" WHERE ");

        return strBuffer;
    }
    public static final String SELECT_SUBSCRIBER_PROFILE_LIST = "SELECT MDN,CORPID, SERVICEAUTHSTATUS, CLIENT_TYPE, EMAIL, SUBSCRNAME, PAMACCID, ACTIVEFS1,\n" +
            "            DISPATCH_TYPE, LICENSE_TYPE, CLIENTPV_MAJORVERSION, ACTIVEFS2,USER_ID,MC_ID,MCPTT_COMPLIANCE FROM\n" +
            "            DG.POCSUBSCRINFO WHERE MDN in (MDNLIST)";

}
