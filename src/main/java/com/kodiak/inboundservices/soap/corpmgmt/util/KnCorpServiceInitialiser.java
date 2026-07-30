/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.inboundservices.soap.corpmgmt.services.impl.*;
import com.kodiak.common.dao.KnDAOException;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.microservices.platform.logger.KnLogger;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpServiceInitialiser.java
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
public class KnCorpServiceInitialiser {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpServiceInitialiser.class);

    private static volatile KnCorpServiceInitialiser instance = null;
    private KnCorpGenericService genericService;
    private KnCorpGroupMgmtService corpGroupService;
    private KnCorpContactMgmtService corpContactService;
    private KnCorpSublistMgmtService corpSublistService;
    private KnActivationMgmtService actMgmtService;
    private KnCorpSubsMgmtService subsMgmtService;
    private KnPamSubsManagementService pamSubMgmtService;
    private KnCorpOsmService osmService;
    private KnCorpUserProfileService userProfileService;
    private KnGroupProfileMgmtService groupProfileService;
    private KnCorpDeviceProfileMgmtService deviceProfileMgmtService;
    private KnCorpStatsMgmtService statsProfileMgmtService;
    private KnCorpPttSettingMgmtService pttSettingMgmtService;

    /**
     * This method initialize the required classes needed for the call to be made to
     * the clientless manager
     *
     * @throws KnException exception
     */
    private void init() throws KnException {

        String methodName = "init()";
        knLogger.info( methodName, "In KnServiceInitializer.init()");

        /*Loading the configuration.xml file and parsing the file to get the location of the required
         (error validation rules etc)xml files.*/

        String kodiakWebAppsPath = System.getProperty("kodiakWebDir");
        knLogger.info( methodName, "kodiakWebAppsPath - " , kodiakWebAppsPath);
        String webAppPath = "";//"F:\\src\\PoC7.0\\PoCXDM\\inboundservices\\soap\\corpmgmt\\";

        KnCorpConfigInitialiser initializer = KnCorpConfigInitialiser.getInstance();

        String validatorConfigFile = webAppPath + initializer.getConfigValue(KnCorpServiceConstants.VALIDATOR_CONFIG_FILE);
        knLogger.info( methodName, "validatorConfigFile - " , validatorConfigFile);

        //Collection<String> errorConfigFileList = new ArrayList<String>();
        String errorConfigFile = webAppPath + initializer.getConfigValue(KnCorpServiceConstants.ERROR_CONFIG_FILE);
        knLogger.info( methodName, "errorConfigFile - " , errorConfigFile);
        //errorConfigFileList.add(errorConfigFile);

        String custErrorConfigFile = kodiakWebAppsPath + initializer.getConfigValue(KnCorpServiceConstants.CUST_ERROR_CONFIG_FILE);
        knLogger.info( methodName, "custErrorConfigFile - " , custErrorConfigFile);

        String businessErrorConfigFile = webAppPath + initializer.getConfigValue(KnCorpServiceConstants.BUSINESS_ERROR_CODE_CONFIG_FILE);
        knLogger.info( methodName, "businessErrorConfigFile - " , businessErrorConfigFile);
        //errorConfigFileList.add(custErrorConfigFile);

        //knLogger.info( methodName, "errorConfigFileList - " , errorConfigFileList);

        String subErrorConfigFile = webAppPath + initializer.getConfigValue(KnCorpServiceConstants.SUB_ERROR_CODE_CONFIG_FILE);
        knLogger.info( methodName, "subErrorConfigFile - " , subErrorConfigFile);

        genericService = new KnCorpGenericService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpGenericService class initialised - " , genericService);

        corpGroupService = new KnCorpGroupMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpGroupMgmtService class initialised - " , corpGroupService);

        corpContactService = new KnCorpContactMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpContactMgmtService class initialised - " , corpGroupService);

        corpSublistService = new KnCorpSublistMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpSublistMgmtService class initialised - " , corpGroupService);

        actMgmtService = new KnActivationMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnActivationMgmtService class initialised - " , actMgmtService);

        subsMgmtService = new KnCorpSubsMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpSubsMgmtService class initialised - " , subsMgmtService);

        pamSubMgmtService = new KnPamSubsManagementService(validatorConfigFile, errorConfigFile, subErrorConfigFile,
                custErrorConfigFile, businessErrorConfigFile);
         knLogger.info( methodName, "KnPamSubsManagementService class initialised - " , pamSubMgmtService);
         
         osmService = new KnCorpOsmService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
         knLogger.info( methodName, "KnCorpOsmService class initialised - " , osmService);

        userProfileService=new KnCorpUserProfileService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpUserProfileService class initialised - " , userProfileService);

        groupProfileService=new KnGroupProfileMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnGroupProfileMgmtService class initialised - " , groupProfileService);

        deviceProfileMgmtService=new KnCorpDeviceProfileMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpDeviceProfileMgmtService class initialised - " , deviceProfileMgmtService);
        

        deviceProfileMgmtService=new KnCorpDeviceProfileMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpDeviceProfileMgmtService class initialised - " , deviceProfileMgmtService);

        statsProfileMgmtService=new KnCorpStatsMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpStatsMgmtService class initialised - " , statsProfileMgmtService);

        pttSettingMgmtService = new KnCorpPttSettingMgmtService(validatorConfigFile, errorConfigFile, subErrorConfigFile, custErrorConfigFile, businessErrorConfigFile);
        knLogger.info( methodName, "KnCorpPttSettingMgmtService class initialised - " , pttSettingMgmtService );

        //Initializing process invoker
        try {

        	   KnConstants.HIERARCHY_TYPE hierarchyType= null;
               //fetching the software package id
               KnConstants.SOFTWARE_PKG softwarePkg = KnConstants.SOFTWARE_PKG.POC_CORPORATE_SOAP;
               try{
                   // fetching the hierarchy flag into the hierarchy enum
                   hierarchyType =KnGeneralUtil.getHierarchyInterfaceType(softwarePkg);
                   knLogger.debug( methodName, "hierarchyType : ", hierarchyType.value());

               }catch(KnDAOException knDAOException){
                   knLogger.error (methodName, "Software package hierarchy retrival Interrupted", knDAOException);
               }
               knLogger.debug( methodName, "hierarchyType ",hierarchyType);

            //String customConfigPath = System.getProperty(KODIAK_WEB_DIRECTORY);
            //knLogger.debug( methodName, "customConfigPath 1 ", customConfigPath);
           // customConfigPath = customConfigPath.concat("/custom/common/");

           // knLogger.debug( methodName, "customConfigPath ", customConfigPath, "PROCESS_CONFIG_XML ", PROCESS_CONFIG_XML);
           // if(hierarchyType== KnConstants.HIERARCHY_TYPE.HIERARCHY){
            //    knLogger.debug( methodName, "custom installed initializing processinvoker - ");
                //IProcessInvokerIntf processInvokerIntf = KnProcessInvokerImpl.getInstance(customConfigPath, PROCESS_CONFIG_XML);
                //knLogger.info( methodName, "Loaded custom process successfully - ", processInvokerIntf);
           // }
        } catch (Exception e) {
            knLogger.fatal( methodName, "Failed to load custom configuration");
            knLogger.error( methodName, e);
        }
    }

    /**
     * Empty Constructor, performs initialization only once
     */
    private KnCorpServiceInitialiser() throws KnException {
        String methodName = "KnServiceInitializer()";
        knLogger.info( methodName, "KnServiceInitializer() constructor");
        try {
            //Initialising all the classes needed for the group calls to be made , error handling classes .validation classes
            init();
        } catch (KnException e) {
            knLogger.fatal( methodName, "Corp Service Initialization Failed - " , e);
            throw e;
        }
    }

    /**
     * Returns the nstance of the service initialiser class
     *
     * @return
     */
    public static KnCorpServiceInitialiser getInstance() {
        String methodName = "getInstance() ";
        knLogger.info( methodName, "KnServiceInitializer.getInstance() method call"
        );
        if (instance == null) {
            try {
                instance = createInstance();
            } catch (Exception e) {
            	knLogger.error(methodName ,"Error while creating instance",e);
                //todo..
            }
        }
        knLogger.info( methodName, "KnServiceInitializer.getInstance() method return : " , instance
        );
        return instance;
    }

    /**
     * Creates the ionstance of the service initilaiser class
     *
     * @return
     * @throws KnException
     */
    private static synchronized KnCorpServiceInitialiser createInstance() throws KnException {
        String methodName = "createInstance() ";
        knLogger.info( methodName, "KnServiceInitializer.createInstance() method call"
        );
        //Creating a single instance of the class
        if (instance == null) {
            instance = new KnCorpServiceInitialiser();
        }
        knLogger.info( methodName, "KnServiceInitializer.createInstance() method return : " , instance
        );
        return instance;
    }

    public KnCorpGroupMgmtService getCorpGroupService() {
        return corpGroupService;
    }

    public void setCorpGroupService(KnCorpGroupMgmtService corpGroupService) {
        this.corpGroupService = corpGroupService;
    }

    public KnCorpGenericService getCorpGenericService() {
        return genericService;
    }

    public KnCorpContactMgmtService getCorpContactService() {
        return corpContactService;
    }

    public KnActivationMgmtService getActMgmtService() {
        return actMgmtService;
    }

    public void setCorpContactService(KnCorpContactMgmtService corpContactService) {
        this.corpContactService = corpContactService;
    }

    public KnCorpSublistMgmtService getCorpSublistService() {
        return corpSublistService;
    }

    public void setCorpSublistService(KnCorpSublistMgmtService corpSublistService) {
        this.corpSublistService = corpSublistService;
    }

    public KnCorpSubsMgmtService getSubsMgmtService() {
        return subsMgmtService;
    }

	public KnPamSubsManagementService getPamSubMgmtService() {
		return pamSubMgmtService;
	}

	public KnCorpOsmService getOsmService() {
		return osmService;
	}

    public KnCorpUserProfileService getUserProfileService() {
        return userProfileService;
    }

	public KnGroupProfileMgmtService getGroupProfileService() {
		return groupProfileService;
	}

    public KnCorpDeviceProfileMgmtService getDeviceProfileMgmtService() {
        return deviceProfileMgmtService;
    }

    public KnCorpStatsMgmtService getStatsProfileMgmtService() {
        return statsProfileMgmtService;
    }

    public KnCorpPttSettingMgmtService getPttSettingMgmtService() { return pttSettingMgmtService;}
}
