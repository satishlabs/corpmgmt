/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpServiceError.java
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
import java.util.Properties;

import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnServiceErrorCode;
import com.kodiak.microservices.platform.logger.KnLogger;

public class KnCorpServiceError {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpServiceError.class);

    private static final String CLASS = KnCorpServiceError.class.getName();
    //single instance of this map, that shall contain
    //key: mapperFileName, value: instance of this class
    private static Map<String, KnCorpServiceError> instanceMap = new HashMap<String, KnCorpServiceError>();

    //stores the configuration file name that is loaded in this instance
    private String configFile = null;

    //data structures to store the information to be used for mapping
    //global errormapping information
    private Map<String, KnServiceErrorCode> errorConfigMap = null;
    //instance of the mapping xml loader
    private KnCorpServiceErrorLoader loader = null;
    // instance of error code mappings properties file
    private Properties errorCodeMappings = null;

    private KnAdditionalMapping additionalMap;

    //stores the configuration file name that is loaded in this instance
    private String custConfigFile = null;

    private KnCorpServiceError(String configFile, String custErrorConfigFile) {
        this.errorConfigMap = new HashMap<String, KnServiceErrorCode>();
        this.errorCodeMappings = new Properties();
        additionalMap = KnAdditionalMapping.getInstance();
        this.configFile = configFile;
        this.custConfigFile = custErrorConfigFile;
        loadConfigFile();
    }

    /**
     * This static method should be used to get an instance of this class
     * The instance retrieved would depend on the configuration file passed
     * to the method. i.e. There would be ONE instance for EACH config file
     *
     * @param errorConfigFile
     * @return
     */
    public static synchronized KnCorpServiceError getInstance(String errorConfigFile, String custErrorConfigFile) {
        knLogger.info( "getInstance(errorConfigFile)", "errorConfigFile - " ,
                errorConfigFile);
         knLogger.info( "getInstance(errorConfigFile)", "custErrorConfigFile - " ,
                custErrorConfigFile);
        if (!instanceMap.containsKey(errorConfigFile)) {
            knLogger.info( "getInstance(errorConfigFile)", "getting first instance of KnCorpServiceError.");
            KnCorpServiceError instance = new KnCorpServiceError(errorConfigFile, custErrorConfigFile);
            instanceMap.put(errorConfigFile, instance);
        }
        return instanceMap.get(errorConfigFile);
    }

    /**
     * Private method to load the configuration file required
     * for this class to perform the mapping functionality.
     */
    private void loadConfigFile() {
        String methodName = "loadConfigFile()";
        knLogger.info( methodName, "Initializing Errors with config file: " , configFile);
        knLogger.info( methodName, "Initializing Errors with Custom config file: " , custConfigFile);

        if (loader == null) {
            loader = new KnCorpServiceErrorLoader(configFile, errorConfigMap, custConfigFile);
        }
        try {
            loader.load();
            //now, we are ready ...
            knLogger.info( methodName, "Initialized Errors with global config: " , errorConfigMap);
        } catch (Exception e) {
            knLogger.error( methodName, "Exception occured: " , e);
        }
    }

    /**
     *
     */
    public KnServiceErrorCode getMappedError(String errorCode) {
        return errorConfigMap.get(errorCode);
    }

    /**
     * @param serverErrorCode
     * @return
     */
    public KnServiceErrorCode getMappedServerError(String serverErrorCode) {

        String methodName = "getMappedServerError(serverErrorCode)";
        String serviceErrorCode = KnCorpServiceConstants.ERROR_CODE_INTERNAL_SERVER_ERROR;
        knLogger.debug( methodName, "Server Error Code to be mapped to error code : " , serverErrorCode);
        //KNEC-CORP16000
        if (serverErrorCode != null && !serverErrorCode.trim().equals("")) {
            String libError = serverErrorCode.substring(serverErrorCode.lastIndexOf("-") + 1);
            knLogger.debug( methodName, "Server Error Code :" , libError);
            String mappedLibError = KnCorpServiceConstants.ERROR_CODES_MAP.get(libError);
           if(mappedLibError == null) {
                knLogger.debug( methodName, "Reading from additional Map :" , additionalMap);
                mappedLibError = additionalMap.get(libError);
            }
            knLogger.debug( methodName, "Mapped Server Error Code :" , mappedLibError);
            if (mappedLibError != null) {
                serviceErrorCode = mappedLibError;
            }
        }
        return getMappedError(serviceErrorCode);

    }

    /**
     * @param libErrorCode
     * @return
     */
    public String getServiceErrorCode(String libErrorCode) {
        String methodName = "getServiceErrorCode(String)";
        knLogger.debug( methodName, "Error Code to be converted to com.kodiak.gccservices.grpmgmt error code " , libErrorCode
        );
        String libError = null;
        String actualErrCode = null;
        if (libErrorCode.startsWith(KnCorpServiceConstants.ERROR_CODE_PREFIX)) {
            libError = libErrorCode.substring(KnCorpServiceConstants.ERROR_CODE_PREFIX.length(), libErrorCode.length());
//            if(!libError.equalsIgnoreCase("CM1001")) {
//                return libErrorCode;
//            }
        } else if (libErrorCode.charAt(0) == '[' && libErrorCode.charAt(libErrorCode.length() - 1) == ']') {
            libError = libErrorCode.substring(1, libErrorCode.length() - 1);
        } else if (libErrorCode.contains(KnCorpServiceConstants.LIB_ERROR_CODE)) {
            libError = libErrorCode.substring(libErrorCode.length() - 6);
        } else if (libErrorCode.length() > 4) {
            if (libErrorCode.length() > 5) {
                libError = libErrorCode.substring(libErrorCode.length() - 4);
            } else {
                libError = libErrorCode;
            }
        } else {
            libError = libErrorCode;
        }

        // get the value for the libError key in the errorcode mappings properties
        if (errorCodeMappings.containsKey(libError)) {
            actualErrCode = (String) errorCodeMappings.get(libError);
            libError = actualErrCode;
        }

        knLogger.debug( methodName, "LibError Code:" , libError);
        return KnCorpServiceConstants.ERROR_CODE_PREFIX + libError;
    }

    /**
     * @param libErrorMsg
     * @param errorCode
     * @return
     */
    public String getServiceErrorMsg(String libErrorMsg, String errorCode) {
        KnServiceErrorCode errorBean = null;
        errorBean = errorConfigMap.get(errorCode);
        if (errorBean != null) {
            return errorBean.getErrorMsg();
        }
        return libErrorMsg;
    }


}
