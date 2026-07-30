/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpConfigInitialiser.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        30-12-2010      7.0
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

import com.kodiak.microservices.platform.logger.KnLogger;

public class KnCorpConfigInitialiser {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpConfigInitialiser.class);

    //TODO Need to add audit logs
    //class-name that will be used by log manager while logging messages
    private static String CLASS = KnCorpConfigInitialiser.class.getName();

    //single instance of this map, that shall contain
    //key: configFileName, value: instance of this class
    private static KnCorpConfigInitialiser instance = new KnCorpConfigInitialiser();

    //stores the configuration file name that is loaded in this instance
    private static String configFile;

    //data structure to store the information to store the configuration
    //that is loaded.
    //i.e. key: configuration-name, value: configuration-value
    private Map<String, String> configMap = null;

    //instance of the KnConfigurationLoader
    private KnCorpConfigurationLoader loader = null;

    //store the flag to determine whether Initializer is initialized
    private boolean isInitialized = false;


    /**
     * This static method should be used to get an instance of this class
     * i.e. There would be ONLY ONE instance of this class (Singleton)
     *
     * @return
     */
    public static synchronized KnCorpConfigInitialiser getInstance() {
        String methodName = "getInstance()";
        knLogger.info( methodName, "Entry ");
        if (instance == null) {
            instance = new KnCorpConfigInitialiser();
        }
        knLogger.info( methodName, "Exit ");
        return instance;
    }

    /**
     * Private constructor to create an instance of this class
     */
    private KnCorpConfigInitialiser() {
        knLogger.info( "Constructer", "Entry");
//        String configPath = System.getProperty(KnCorpServiceConstants.ACTIVE_REL_DIR);
        this.configMap = new HashMap<String, String>();
        //configFile = "F:/src/PoC7.0/PoCXDM/inboundservices/soap/corpmgmt/conf/" + KnCorpServiceConstants.CONFIGURATION_FILE_NAME;
        configFile = "conf/" + KnCorpServiceConstants.CONFIGURATION_FILE_NAME;


        //configFile = configPath + "/" + KnCorpServiceConstants.CONFIGURATION_FILE_NAME;
        loadConfigFile();
        initialize();
        knLogger.info( "Constructer", "Exit");
    }

    /**
     * Public method to use the configuration information
     * and initialize whatever needs to be initialized.
     * Currently, we are initializing the following:
     * - Log manager
     */
    private void initialize() {

        String methodName = "initialize()";
        knLogger.info( methodName, "Entry");
        knLogger.info( methodName, "Configuration File location : " , configFile);

//        configFile = System.getProperty(KnXcapConstants.PATH_WEB_APP) + "conf/" + KnCorpServiceConstants.CONFIGURATION_FILE_NAME;
        if ((configMap == null) || (configMap.isEmpty())) {
            //nothing to do, as no configuration information
            //is available to be used for initialization
            knLogger.error( methodName, "Configurations are null");
            return;
        }

        knLogger.info( methodName, "Configurations Map - " , configMap
        );

        ////// Log Manager Initialization/////////////
//        /** Initialize Log Manager **/
//        //get the values required for initializing logger
//        String propsFile = configMap.get(KnCorpServiceConstants.LOG_PROPS_FILE);
//        String logWatchDelay = configMap.get(KnCorpServiceConstants.LOG_WATCH_DELAY);
//        knLogger.info( methodName, "log props file: " , propsFile);
//        knLogger.info( methodName, "logWatchDelay file: " , logWatchDelay);

        //if log watch delay not defined, we are using default value
        //NB: for other's NO default value is used
//        long watchDelay = (logWatchDelay == null) ? KnCorpServiceConstants.LOG_WATCH_DELAY_DEFAULT_VALUE : Long.parseLong(logWatchDelay);
//        knLogger.info( methodName, "watchDelay: " , watchDelay);
//        String activeRelDir = configMap.get(KnCorpServiceConstants.ACTIVE_REL_DIR);
//        knLogger.info( methodName, "activeRelDir: " , activeRelDir);
//        KnEMSConst.setActiveReleasePath(activeRelDir);
//
//        //set these values, which are required for initializing logger
//        KnLogConst.setLogPropsName(propsFile.trim());
//        KnLogConst.setLogFileWatchDelay(watchDelay);
//        KnLogCodeGenerator.setLogCodePath(activeRelDir);
//        knLogger.info( methodName, "log props file: " , propsFile);
//        knLogger.info( methodName, "watcher delay: " , watchDelay);
//        knLogger.info( methodName, "*  Log Manager Initialized. *");
//        knLogger.info( methodName, "Active release set to : " , activeRelDir);
        ////// Log Manager Initialization/////////////

        knLogger.info( methodName, "Config Map - " , configMap);
    }

    /**
     * Return the flag to determine whether initializer is initialized
     *
     * @return
     */
    public boolean isInitialized() {
        return isInitialized;
    }

    /**
     * Private method to load the configuration file required
     * for this class to perform the initialization.
     */
    private synchronized void loadConfigFile() {
        String methodName = "loadConfigFile()";
        knLogger.info( methodName, "Entry");
        if (loader == null) {
            knLogger.info( methodName, "Loading config file: " , configFile);
            loader = new KnCorpConfigurationLoader(configFile, configMap);
        }
        try {
            loader.load();
            knLogger.info( methodName, "Completed loading: ");
            //now, we are ready ...
            this.isInitialized = KnCorpServiceConstants.TRUE;
        } catch (Exception e) {
            knLogger.fatal( methodName, "Exception occured during loading: " , e.getMessage()
            );

        }
    }


    /**
     * Return a clone of the configuration map
     *
     * @return
     */
    public Map getConfigMap() {
        return (Map) ((HashMap) configMap).clone();
    }


    /**
     * Return the value for given key from initialization configuration
     *
     * @param configKey
     * @return configValue
     */
    public String getConfigValue(String configKey) {
        if (!isInitialized) {
            //throw appropriate error
            knLogger.debug( "getConfigValue", "Configuration.xml is not loaded for config key : "
                    , configKey);
        }
        return configMap.get(configKey);
    }


}
