/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.resources;

public class KnSqlQuery{

    private KnSqlQuery() {
    }

    public enum EMERGENCY_QUERY{
        MS_COMMON_CONFIG("SELECT COUNTRYCODE, CLUSTERID, PARAMNAME, PARAMSCOPE, PATH, PARAMVALUE, LASTUPDATETIME FROM DG.MICROSVCS_COMMONCONFIG "
                + "   WHERE CLUSTERID = ? AND PARAMNAME = ?");
        private final String query;

        EMERGENCY_QUERY(String query) {
            this.query = query;
        }

        public String getQuery() {
            return query;
        }

        public enum EMERGENCY_QUERY_COLUMNS{
            COUNTRY_CODE("COUNTRYCODE"),
            CLUSTER_ID("CLUSTERID"),
            PARAM_NAME("PARAMNAME"),
            PARAM_SCOPE("PARAMSCOPE"),
            PATH("PATH"),
            PARAM_VALUE("PARAMVALUE"),
            LAST_UPDATE_TIME("LASTUPDATETIME");
            private final String param;

            EMERGENCY_QUERY_COLUMNS(String param) {
                this.param = param;
            }

            public String getParam() {
                return param;
            }
        }
    }

    public enum POC_CORP_INFO_QUERY{
        POC_CORP_INFO("SELECT CORPID, EXTCORPID, XDMSHOME, CORPNAME, UPM_SHARING_FLAG, WEB_DISPATCH_ENABLED FROM DG.POCCORPINFO WHERE CORPID = ?"),
        SUB_PROFILE_DETAILS("SELECT MDN, CORPID, ACTIVEFS2, CLIENT_TYPE FROM  DG.POCSUBSCRINFO WHERE MDN = ?");
        private final String query;

        POC_CORP_INFO_QUERY(String query) {
            this.query = query;
        }

        public String getQuery() {
            return query;
        }

        public enum POC_CORP_QUERY_COLUMNS{
            CORP_ID("CORPID"),
            EXT_CORP_ID("EXTCORPID"),
            XD_MS_HOME("XDMSHOME"),
            CORP_NAME("CORPNAME"),
            UPM_SHARING_FLAG("UPM_SHARING_FLAG"),
            WEB_DISPATCH_ENABLED("WEB_DISPATCH_ENABLED")
            ;
            private final String param;

            POC_CORP_QUERY_COLUMNS(String param) {
                this.param = param;
            }

            public String getParam() {
                return param;
            }
        }

        public enum SUB_PROFILE_QUERY_COLUMNS{
            MDN("MDN"),
            CORP_ID("CORPID"),
            ACTIVE_FS2("ACTIVEFS2"),
            CLIENT_TYPE("CLIENT_TYPE");
            private final String param;

            SUB_PROFILE_QUERY_COLUMNS(String param) {
                this.param = param;
            }

            public String getParam() {
                return param;
            }
        }
    }


    public enum SUBS_INFO_QUERY{
        SUBSCRIBER_INFO("SELECT MDN, EMERGDESTPRIORITY, EMERGDESTTYPE, EMERGDEST FROM DG.EMERGENCY_SUBSCR_DESTINFO WHERE MDN = ?"),
        SUBS_ADD_INFO("SELECT PSUBS.EMERGCALLTYPE, PSUBS.EMERGCANCELPERMISSION, PSUBS.EMERGLMRBEHAVIOUR, "
                + " PSUBS.EMERGINITIATEPERMISSION, PSUBSADD.EMERGDESTTYPE, PSUBSADD.EMERGORIGINDICATORBITSET, "
                + " PSUBSADD.EMERGRECVINDICATORBITSET, PSUBS.EMERGCONFTIME FROM DG.POCSUBSCRINFO PSUBS LEFT JOIN DG.POCSUBSCR_ADDLINFO PSUBSADD ON "
                + " PSUBS.MDN = PSUBSADD.MDN WHERE PSUBS.MDN = ? AND CORPID = ?");
        private final String query;

        SUBS_INFO_QUERY(String query) {
            this.query = query;
        }

        public String getQuery() {
            return query;
        }

        public enum SUBS_INFO_QUERY_COLUMNS{
            MDN("MDN"),
            EMERG_DEST_PRIORITY("EMERGDESTPRIORITY"),
            EMERG_DES_TTYPE("EMERGDESTTYPE"),
            EMERG_DEST("EMERGDEST");
            private final String param;

            SUBS_INFO_QUERY_COLUMNS(String param) {
                this.param = param;
            }

            public String getParam() {
                return param;
            }
        }

        public enum SUBS_ADD_INFO_QUERY_COLUMNS{
            EMERG_CALL_TYPE("EMERGCALLTYPE"),
            EMERG_CANCEL_PERMISSION("EMERGCANCELPERMISSION"),
            EMERG_LMR_BEHAVIOUR("EMERGLMRBEHAVIOUR"),
            EMERG_INITIATE_PERMISSION("EMERGINITIATEPERMISSION"),
            EMERG_DEST_TYPE("EMERGDESTTYPE"),
            EMERG_ORIGIN_INDICATOR_BITSET("EMERGORIGINDICATORBITSET"),
            EMERG_RECV_INDICATOR_BITSET("EMERGRECVINDICATORBITSET"),
            EMERG_CONF_TIME("EMERGCONFTIME");
            private final String param;

            SUBS_ADD_INFO_QUERY_COLUMNS(String param) {
                this.param = param;
            }

            public String getParam() {
                return param;
            }
        }
    }

}
