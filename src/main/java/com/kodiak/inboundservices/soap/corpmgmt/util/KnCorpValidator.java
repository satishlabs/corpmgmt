/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpValidator.java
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

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnFailureBean;
import com.kodiak.microservices.platform.logger.KnLogger;

public class KnCorpValidator {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpValidator.class);

    private static final String CLASS = KnCorpValidator.class.getName();

    //single instance of this map, that shall contain
    //key: validationFileName, value: instance of this class
    private static Map<String, KnCorpValidator> instanceMap = new HashMap<String, KnCorpValidator>();

    //stores the configuration file name that is loaded in this instance
    private String configFile = null;

    //data structure to store the information to be used for validation
    //i.e. key: attribute-name, value: regular expression
    //private Map configMap = null;
    private Map<String, KnCorpValidatorBean> configMap = null;

    //instance of the validation xml loader
    private KnCorpValidatorLoader loader = null;

    //store the flag to determine whether validator is initialized
    private boolean isInitialized = false;

    /**
     * This static method should be used to get an instance of this class
     * The instance retrieved would depend on the configuration file passed
     * to the method. i.e. There would be ONE instance for EACH config file
     *
     * @param validationConfigFile
     * @return
     */
    public static synchronized KnCorpValidator getInstance(String validationConfigFile) {
        if (!instanceMap.containsKey(validationConfigFile)) {
            KnCorpValidator instance = new KnCorpValidator(validationConfigFile);
            instanceMap.put(validationConfigFile, instance);
        }
        return instanceMap.get(validationConfigFile);
    }

    /**
     * Private constructor to create an instance of this class
     *
     * @param configFile
     */
    private KnCorpValidator(String configFile) {
        this.configFile = configFile;
        this.configMap = new HashMap<String, KnCorpValidatorBean>();
        loadConfigFile();
    }

    /**
     * Return the flag to determine whether validator is initialized
     *
     * @return
     */
    public boolean isInitialized() {
        return isInitialized;
    }

    /**
     * Private method to load the configuration file required
     * for this class to perform the validation.
     */
    private synchronized void loadConfigFile() {
        String methodName = "loadConfigFile()";
        knLogger.info( methodName, "Initializing validator with config file: "
                , configFile);
        if (loader == null) {
            knLogger.info( methodName, "Loader is null " , configMap);
            loader = new KnCorpValidatorLoader(configFile, configMap);
        }
        try {
            knLogger.info( methodName, "Load the config file " , configMap);
            loader.load();
            //now, we are ready ...
            this.isInitialized = KnCorpServiceConstants.TRUE;
            knLogger.info( methodName, "Initialized validator with contents: " , configMap);
        } catch (Exception e) {
            knLogger.fatal( methodName, "Exception occured: " , e);
        }
    }


    /**
     * Public method to validate the given input data
     * This shall iterate through the input data map,
     * and if a validation rule is defined for this attribute,
     * validate it against the defined regex.
     * In case the pattern defined is invalid, or the value
     * doesn't match the defined pattern, an exception is thrown.
     * IMPORTANT: The inputMap should be in the following format:
     * a) key: attrName (String), value: attrValue (String)
     * AND / OR
     * b) key: attrName (String), value: complexType (java.util.List)
     * complexType (java.util.List) of complexValue (java.util.Map)
     * complexValue (java.util.Map), should be in format a) and/or b), above.
     * IMPORTANT: If the attrName in inputMap is defined in validation xml, the value
     * is expected to be of type String.
     *
     * @param inputMap
     */
//     public void validate(Map inputMap) throws KnCorpValidationException  {
//        throw new KnCorpValidationException();
//    }
    public void validate(Map inputMap) throws KnCorpValidationException {

        String methodName = "validate(Map)";
        knLogger.entry(methodName);
        knLogger.debug( methodName, "inputMap - " , KnGDPRTemplate.encodeInputMap(inputMap));
        if ((inputMap == null) || (inputMap.isEmpty())) {
            //user hasn't sent any data to be validated
            //normal scenario: valid unless found otherwise :-)
            //hence returning without any error
            return;
        }

        Map<String, KnFailureBean> errorMap = new HashMap<String, KnFailureBean>(inputMap.size());
        knLogger.debug( methodName, "errorMap  - " , errorMap);
        boolean isInputValidationFailure = validate(inputMap, errorMap, true);
        knLogger.debug( methodName, "isInputValidationFailure  - " , isInputValidationFailure);
        knLogger.debug( methodName, "errorMap  - " , errorMap);
        if (!errorMap.isEmpty()) {
            String errorCode = (isInputValidationFailure ? KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT :
                    KnCorpServiceConstants.ERROR_CODE_INVALID_VALIDATION_RULE);
            knLogger.info( methodName, "Exit Point");
            throw new KnCorpValidationException(errorCode, errorMap);
        }
        knLogger.debug( methodName, "Exit Point" );
    }
    
    /**
     * This method validates the collection of input.
     * @param collection of elements to be validated. 
     * @param prefix this can be empty also based on the attribute name in validation.xml
     * @throws KnCorpValidationException
     */
    public void validateCollectionValue(Collection<?> list, String prefix,String exclude) throws KnCorpValidationException {
        final String methodName = "validateCollectionValue()";
        Map<String, KnFailureBean> errorMap = new HashMap<>();
        String value = "";
        String attrName = "";
        if (null != configMap && !configMap.isEmpty()) {
            try {
                for (Object listData : list) {
                    Field[] allFields = listData.getClass().getDeclaredFields();
                    for (Field field : allFields) {
                        field.setAccessible(true);
                        attrName = prefix + field.getName();
                        if(attrName.equalsIgnoreCase(exclude)){
                            continue;
                        }
                        value = (String) field.get(listData);

                        KnCorpValidatorBean validationInfo = configMap.get(attrName);
                        String pattern = validationInfo.getPattern();
                        long min = validationInfo.getMin();
                        long max = validationInfo.getMax();

                        if (KnCorpServiceCommonUtil.isNullOrEmpty(value)) {
                            throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT,
                                    pattern, attrName, value);
                        }
                        if (!KnCorpServiceCommonUtil.isNullOrEmpty(pattern)) {
                            validateValue(attrName, value, pattern);
                        } else {
                            knLogger.debug(methodName, "attrNames - ", attrName, ", Value - ",
                                    value + ", MinMax - " + min + ", " + max);
                            validateRange(attrName, min, max, value);
                        }
                    }
                }
            } catch (KnCorpValidationException ex) {
                knLogger.debug( methodName, "Input Validation Failed in pattern on range");
                KnFailureBean failureObj = errorMap.get(attrName);
                if (failureObj != null) {
                    knLogger.debug( methodName, "failureObj.getValues() - " , failureObj.getValues());
                    Set<String> values = failureObj.getValues();
                    values.add(value);
                    failureObj.setValues(values);
                    knLogger.debug( methodName, "value - " , value);
                    knLogger.debug( methodName, "errorMap.get(attrName) Before - " , errorMap.get(attrName));
                    errorMap.put(attrName, failureObj);
                    knLogger.debug( methodName, "errorMap.get(attrName) After - " , errorMap.get(attrName));
                } else {
                    KnFailureBean failure = new KnFailureBean();
                    failure.setAttribute(attrName);
                    Set<String> values = new HashSet<String>();
                    values.add(value);
                    failure.setValues(values);
                    knLogger.debug( methodName, "Validating failed for  - " , attrName , "Failure Obj - " , failure
                    );
                    errorMap.put(attrName, failure);
                }
            } catch (IllegalArgumentException |IllegalAccessException e) {
                KnFailureBean failure = new KnFailureBean();
                failure.setAttribute("IllegalArgumentException");
                errorMap.put("IllegalArgumentException", failure);
            }

        }else {
            KnFailureBean failure = new KnFailureBean();
            failure.setAttribute(KnCorpServiceConstants.CONFIGURATION_FAILURE);
            knLogger.debug( methodName, "Validating failed as attribute not found . " , "Failure Obj - " , failure
            );
            errorMap.put(KnCorpServiceConstants.CONFIGURATION_FAILURE, failure);
        }

        if (!errorMap.isEmpty()) {
            String errorCode = KnCorpServiceConstants.ERROR_CODE_INVALID_VALIDATION_RULE;
            knLogger.error(methodName, "Invalid validation rule.");
            throw new KnCorpValidationException(errorCode, errorMap);
        }
    }

    public void validateCollectionValueWithNull(Collection<?> list, String prefix,String exclude,List<String> nullableFields) throws KnCorpValidationException {
        final String methodName = "validateCollectionValue()";
        Map<String, KnFailureBean> errorMap = new HashMap<>();
        String value = "";
        String attrName = "";
        if (null != configMap && !configMap.isEmpty()) {
            try {
                for (Object listData : list) {
                    Field[] allFields = listData.getClass().getDeclaredFields();
                    for (Field field : allFields) {
                        field.setAccessible(true);
                        attrName = prefix + field.getName();
                        if(attrName.equalsIgnoreCase(exclude)){
                            continue;
                        }
                        value = (String) field.get(listData);
                        if(nullableFields.contains(attrName)&&value==null){
                            continue;
                        }
                        KnCorpValidatorBean validationInfo = configMap.get(attrName);
                        String pattern = validationInfo.getPattern();
                        long min = validationInfo.getMin();
                        long max = validationInfo.getMax();

                        if (KnCorpServiceCommonUtil.isNullOrEmpty(value)) {
                            throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT,
                                    pattern, attrName, value);
                        }
                        if (!KnCorpServiceCommonUtil.isNullOrEmpty(pattern)) {
                            validateValue(attrName, value, pattern);
                        } else {
                            knLogger.debug(methodName, "attrNames - ", attrName, ", Value - ",
                                    value + ", MinMax - " + min + ", " + max);
                            validateRange(attrName, min, max, value);
                        }
                    }
                }
            } catch (KnCorpValidationException ex) {
                knLogger.debug( methodName, "Input Validation Failed in pattern on range");
                KnFailureBean failureObj = errorMap.get(attrName);
                if (failureObj != null) {
                    knLogger.debug( methodName, "failureObj.getValues() - " , failureObj.getValues());
                    Set<String> values = failureObj.getValues();
                    values.add(value);
                    failureObj.setValues(values);
                    knLogger.debug( methodName, "value - " , value);
                    knLogger.debug( methodName, "errorMap.get(attrName) Before - " , errorMap.get(attrName));
                    errorMap.put(attrName, failureObj);
                    knLogger.debug( methodName, "errorMap.get(attrName) After - " , errorMap.get(attrName));
                } else {
                    KnFailureBean failure = new KnFailureBean();
                    failure.setAttribute(attrName);
                    Set<String> values = new HashSet<String>();
                    values.add(value);
                    failure.setValues(values);
                    knLogger.debug( methodName, "Validating failed for  - " , attrName , "Failure Obj - " , failure
                    );
                    errorMap.put(attrName, failure);
                }
            } catch (IllegalArgumentException |IllegalAccessException e) {
                KnFailureBean failure = new KnFailureBean();
                failure.setAttribute("IllegalArgumentException");
                errorMap.put("IllegalArgumentException", failure);
            }

        }else {
            KnFailureBean failure = new KnFailureBean();
            failure.setAttribute(KnCorpServiceConstants.CONFIGURATION_FAILURE);
            knLogger.debug( methodName, "Validating failed as attribute not found . " , "Failure Obj - " , failure
            );
            errorMap.put(KnCorpServiceConstants.CONFIGURATION_FAILURE, failure);
        }

        if (!errorMap.isEmpty()) {
            String errorCode = KnCorpServiceConstants.ERROR_CODE_INVALID_VALIDATION_RULE;
            knLogger.error(methodName, "Invalid validation rule.");
            throw new KnCorpValidationException(errorCode, errorMap);
        }
    }


    public boolean validate(Map inputMap, Map<String, KnFailureBean> errorMap, boolean isInputValidationFailure) {

        String methodName = "validate(Map, Map<String, Knfailure>)";
        knLogger.entry(methodName);
        if (!isInitialized) {
            //TODO: Throw appropriate exception
            knLogger.fatal( methodName, "Validator is NOT initialized!");
        }

        knLogger.debug( methodName, "Values to be validated - " , KnGDPRTemplate.encodeInputMap(inputMap));
        //map to store the attrName -> pattern for the validation failure cases
//        Map<String, KnFailure> errorMap = new HashMap(inputMap.size());
        //boolean to identify if any of the cases is due to invalid input
        boolean isInvalidValue = false;
        if (null != configMap && !configMap.isEmpty()) {
            for (Iterator iter = inputMap.keySet().iterator(); iter.hasNext(); ) {
                String attrName = (String) iter.next();
                knLogger.debug( methodName, "Validating input attrName- " , attrName);
                knLogger.debug( methodName, "isInvalidValue in the loop- " , isInvalidValue);
                boolean attrExists = KnCorpServiceConstants.FALSE;
                //check if this attribute has a validation rule defined
                if (configMap.containsKey(attrName)) {
                    attrExists = KnCorpServiceConstants.TRUE;
                    //get the value whose regex check is to be done
                    String value = null;
                    if (inputMap.get(attrName) != null) {
                        knLogger.debug( methodName, "get value");
                        value = String.valueOf(inputMap.get(attrName));
                    }
                    KnCorpValidatorBean validationInfo = configMap.get(attrName);
                    String pattern = validationInfo.getPattern();
                    long min = validationInfo.getMin();
                    long max = validationInfo.getMax();
                    try {
                        if (KnCorpServiceCommonUtil.isNullOrEmpty(value)) {
                            //continue;
                            throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT, pattern, attrName, value);
                        }
                        if (!KnCorpServiceCommonUtil.isNullOrEmpty(pattern)) {
                            knLogger.debug( methodName, "Validating input - " , attrName , ", Values - " ,
                                    value + ", Pattern - " + pattern);
                            validateValue(attrName, value, pattern);
                        } else {
                            knLogger.debug( methodName, "Validating input - " , attrName , ", Values - " ,
                                    value + ", MinMax - " + min + ", " + max);
                            validateRange(attrName, min, max, value);
                        }
                    } catch (KnCorpValidationException ex) {
                        //we are checking this to throw a validation exception with param validation code
                        //if even one of the errors is due to that, else invalid validation rule code will be thrown.
                        knLogger.debug( methodName, "Input Validation Failed in pattern on range");
                        knLogger.debug( methodName, "isInvalidValue - " , isInvalidValue);
                        if (!isInvalidValue) {
                            knLogger.debug( methodName, "ex.getErrorCode() - " , ex.getErrorCode());
                            if (KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT.equals(ex.getErrorCode())) {
                                knLogger.debug( methodName, "Input Validation Failed.");
                                isInvalidValue = KnCorpServiceConstants.TRUE;
                                knLogger.debug( methodName, "Set isInvalidValue to true - " , isInvalidValue);
                            }
                        }
                        knLogger.debug( methodName, "Input Validation Failed in pattern on range");
                        //we need to store all the parameters for which validation fails
                        //and throw a validation exception with all this info
                        KnFailureBean failureObj = errorMap.get(attrName);
                        if (failureObj != null) {
                            knLogger.debug( methodName, "failureObj.getValues() - " , failureObj.getValues());
                            Set<String> values = failureObj.getValues();
                            values.add(value);
                            failureObj.setValues(values);
                            knLogger.debug( methodName, "value - " , value);
                            knLogger.debug( methodName, "errorMap.get(attrName) Before - " , errorMap.get(attrName));
                            errorMap.put(attrName, failureObj);
                            knLogger.debug( methodName, "errorMap.get(attrName) After - " , errorMap.get(attrName));
                        } else {
                            KnFailureBean failure = new KnFailureBean();
                            failure.setAttribute(attrName);
                            Set<String> values = new HashSet<String>();
                            values.add(value);
                            failure.setValues(values);
                            knLogger.debug( methodName, "Validating failed for  - " , attrName , "Failure Obj - " , failure
                            );
                            errorMap.put(attrName, failure);
                        }
                    }
                }
                //check if the value is a List.
                //If so, we need to extract the Map from it, and start over
                Object mapValue = inputMap.get(attrName);
                if (mapValue instanceof List) {
                    knLogger.debug( methodName, "List attribute passed - " , mapValue);
                    List mapValueList = (List) mapValue;
                    knLogger.debug( methodName, "mapValueList passed - " , mapValueList);
                    for (Iterator mapValueIter = mapValueList.iterator(); mapValueIter.hasNext(); ) {
                        Object innerVal = mapValueIter.next();
                        knLogger.debug( methodName, "innerVal passed - " , innerVal);
                        if (innerVal instanceof Map) {
                            knLogger.debug( methodName, "innerVal passed is Map - " , innerVal);
                            Map innerMap = (Map) innerVal;
                            if (!innerMap.isEmpty()) {
                                boolean flag = validate(innerMap, errorMap, isInputValidationFailure);
                                if (flag) {
                                    isInputValidationFailure = flag;
                                    isInvalidValue = isInputValidationFailure;
                                }
                            }
                        }
                    }
                    knLogger.debug( methodName, "List validated - " , mapValue , "for attribute - " , attrName);
                } else if (!attrExists) {
                    if (!isInvalidValue) {
                        isInvalidValue = KnCorpServiceConstants.TRUE;
                    }
                    KnFailureBean failureObj = errorMap.get(KnCorpServiceConstants.INVALID_PARAMETER);
                    if (failureObj != null) {
                        knLogger.debug( methodName, "failureObj.getValues() - " , failureObj.getValues());
                        failureObj.setAttribute(KnCorpServiceConstants.PARAMETER);
                        Set<String> values = failureObj.getValues();
                        values.add(attrName);
                        failureObj.setValues(values);
                        knLogger.debug( methodName, "attrName value failure - " , attrName);
                        knLogger.debug( methodName, "errorMap.get(attrName) Before - " , errorMap.get(attrName));
                        errorMap.put(KnCorpServiceConstants.PARAMETER, failureObj);
                        knLogger.debug( methodName, "errorMap.get(attrName) After - " , errorMap.get(attrName));
                    } else {
                        KnFailureBean failure = new KnFailureBean();
                        failure.setAttribute(KnCorpServiceConstants.PARAMETER);
                        Set<String> values = new HashSet<String>();
                        values.add(attrName);
                        failure.setValues(values);
                        knLogger.debug( methodName, "Validating failed for  - " , attrName , "Failure Obj - " , failure
                        );
                        errorMap.put(KnCorpServiceConstants.PARAMETER, failure);
                    }
                }
                knLogger.debug( methodName, "Iterrate to the next value in the map.");
            }
        } else {
            KnFailureBean failure = new KnFailureBean();
            failure.setAttribute(KnCorpServiceConstants.CONFIGURATION_FAILURE);
            knLogger.debug( methodName, "Validating failed as attribute not found . " , "Failure Obj - " , failure
            );
            errorMap.put(KnCorpServiceConstants.CONFIGURATION_FAILURE, failure);
            isInvalidValue = false;
        }

        knLogger.debug( methodName, "Exiting Validation Of Data.");
        knLogger.debug( methodName, "errorMap - " , errorMap);
        return isInvalidValue;
    }


    /* public void validateOwnership(KnCredentialInfo userInfo, String ownerMdn) {
            if (userInfo != null && userInfo.getUserId() != null && ownerMdn != null) {
                if (!ownerMdn.trim().equals(userInfo.getUserId().trim())) {
                    // throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_OWNERSHIP, );
                }
            }
        }
    */

    /**
     * Public method to validate a value against a regex
     *
     * @param attrName
     * @param value
     * @param pattern
     * @throws KnCorpValidationException
     */
    public void validateValue(String attrName, String value, String pattern) throws KnCorpValidationException {
        final String methodName = "validateValue(String, String, String)";
        try {
            boolean status = Pattern.matches(pattern, value);
            knLogger.debug( methodName, "Validating input - " , attrName , ", Values - " ,
                    value + ", Pattern - " + pattern + "Result - " + status);
            if (!status) {
                //'value' validation against defined pattern failed
                throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT, pattern, attrName, value);
            }
        } catch (PatternSyntaxException pse) {
            //this implies that the pattern defined is incorrect
            knLogger.debug( methodName, "PatternSyntaxException Occured - " , pse);
            knLogger.debug( methodName, "Pattern - " , pattern);
            knLogger.debug( methodName, "Value - " , value);
            throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_VALIDATION_RULE, pattern, attrName);
        }
    }

    public void validateRange(String attrName, long min, long max, String value) throws KnCorpValidationException {
        final String methodName = "validateRange(String, int, int, String)";
        try {
            boolean status = KnCorpServiceConstants.TRUE;
            try {
                long intValue = Long.parseLong(value);
                if (intValue < min || intValue > max) {
                    status = KnCorpServiceConstants.FALSE;
                }
            } catch (NumberFormatException pse) {
                //this implies that the pattern defined is incorrect
                knLogger.debug( methodName, "NumberFormatException Occured - " , pse);
                throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT, min + "-" + max, attrName);
            }
            if (!status) {
                //'value' validation against defined pattern failed
                throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_INPUT, min + "-" + max, attrName, value);
            }
        } catch (PatternSyntaxException pse) {
            //this implies that the pattern defined is incorrect
            knLogger.debug( methodName, "PatternSyntaxException Occured - " , pse);
            knLogger.debug( methodName, "Value - " , value);
            throw new KnCorpValidationException(KnCorpServiceConstants.ERROR_CODE_INVALID_VALIDATION_RULE, min + "-" + max, attrName);
        }
    }

}
