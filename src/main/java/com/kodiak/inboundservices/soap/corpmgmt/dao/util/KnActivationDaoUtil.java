/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnActivationDaoUtil.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Sanjiv Acharyya      Nov 29, 2011      7.2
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
package com.kodiak.inboundservices.soap.corpmgmt.dao.util;


import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import com.kodiak.microservices.platform.logger.KnLogger;

public class KnActivationDaoUtil {
	private static final KnLogger knLogger = KnLogger.getLogger(KnActivationDaoUtil.class);
    public static final String ACTIVE_RELEASE_DIR = "activeRelDir";
    public static final String DB_MGR_FILE_NAME = "dbmgr.props";
    public static final String DB_MGR_DBDSN = "DBDSN";
    public static final String DB_MGR_LOCAL_PTTID = "PTTSERVERID";
    private static Properties dbMgrProps;
    private static KnActivationDaoUtil instance;

    private KnActivationDaoUtil() {
        /*if (dbMgrProps == null) {
            //getDBMgrProps();
        }*/
    }

    public static synchronized KnActivationDaoUtil getInstance() {
        if (instance == null) {
            instance = new KnActivationDaoUtil();
        }
        return instance;
    }

    public Properties getDbMgrProps() {
        return this.dbMgrProps;
    }

    /**
     * method to retrieve the DB Mgr Properties file
     *
     * @return Properties
     * @throws com.kodiak.frameworks.normalizationfw.KnNormException
     *          Normalization Exception
     */
    private Properties getDBMgrProps() {
        String methodName = "getDBMgrProps()";
        //Properties dbMgrProps = null;
        knLogger.info( methodName, "ENTRY: Loading of DBMGR Props file");
        try {
            dbMgrProps = new Properties();
            String dbMgrFilePath = System.getProperty(ACTIVE_RELEASE_DIR);
            String dbMgrFileWithPath = dbMgrFilePath + "/" + DB_MGR_FILE_NAME;
            knLogger.debug( methodName, "DBMgr props file with path " , dbMgrFileWithPath);
            try {
                dbMgrProps.load(new FileInputStream(dbMgrFileWithPath));
            } catch (IOException ioe) {
                knLogger.error( methodName, "Unable to load DB MGR file properties. - ",ioe);
            }

            String localDBDSN = (String) dbMgrProps.get(DB_MGR_DBDSN);
            if (localDBDSN != null && !localDBDSN.trim().equals("")) {
                String localPttId = localDBDSN.substring(3);
                if (localPttId != null && !localPttId.trim().equals("")) {
                    dbMgrProps.put(DB_MGR_LOCAL_PTTID, localPttId);
                }
            }

        } catch (Exception e) {
            knLogger.error( methodName, "Failed to get DB MGR Properties");
            knLogger.error( methodName, e);
            //throw new KnException(ERROR_CODE_INTERNAL_SERVER_ERROR, "Failed Loading DB Mgr Props File", e);
        } finally {
            knLogger.info( methodName, "EXIT: Loading of DBMGR Props file");
        }
        return dbMgrProps;
    }

}

