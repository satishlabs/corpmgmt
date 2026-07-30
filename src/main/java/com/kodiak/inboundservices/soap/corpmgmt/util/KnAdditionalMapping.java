/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnAdditionalMapping.java
 * Subsystem:  common
 * <p/>
 * Name                 	Date         	Release
 * -------------------- ------------------ -------------------------------
 * Sanjiv Acharyya        Nov 28, 2011           7.2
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

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import com.kodiak.common.exception.KnException;
import com.kodiak.microservices.platform.logger.KnLogger;

public class KnAdditionalMapping {
	private static final KnLogger knLogger = KnLogger.getLogger(KnAdditionalMapping.class);
    private static final String CLASS = KnAdditionalMapping.class.getName();
    private Map<String, String> errorMap;
    private static KnAdditionalMapping instance;

    private KnAdditionalMapping(String customMapFileName) {
        String methodName = "KnAdditionalMapping(String)";
        knLogger.info( methodName, "ENTRY :- customMapFileName  - " , customMapFileName);
        errorMap = new HashMap<String, String>();
        Properties prop = new Properties();
        try {
            prop.load(new FileInputStream(customMapFileName));
            errorMap = new HashMap<String, String>((Map) prop);
        } catch (FileNotFoundException e) {
            knLogger.info( methodName, "Custom file not installed ");
        } catch (Exception e) {
            knLogger.error( methodName, "Unexpected Exception occured while inisalizing additional map - " ,
                    new KnException("", e.getMessage(), e));
        }
        knLogger.info( methodName, "EXIT :- customErrorMap  - " , errorMap);
    }

    public static synchronized KnAdditionalMapping getInstance() {
        if (instance == null) {
            knLogger.info( "getInstance", "ENTRY Point - ");
            KnCorpConfigInitialiser initializer = KnCorpConfigInitialiser.getInstance();
            String kodiakWebAppsPath = System.getProperty("kodiakWebDir");
            String customMapFileName = kodiakWebAppsPath + initializer.getConfigValue(KnCorpServiceConstants.CUSTOM_ERROR_CODE_MAPPING_CONFIG_FILE);
            instance = new KnAdditionalMapping(customMapFileName);
        }
        return instance;
    }

    public String get(String key) {
        String methodName = "get(String)";
        String value = "";
        knLogger.info( methodName, "Entry : - key = " , key);
        if (errorMap != null) {
            value = errorMap.get(key);
        } else {
            knLogger.info( methodName, "customErrorMap Initialization problem");
        }
        knLogger.info( methodName, "Exit : - value = " , value);
        return value;
    }
}
