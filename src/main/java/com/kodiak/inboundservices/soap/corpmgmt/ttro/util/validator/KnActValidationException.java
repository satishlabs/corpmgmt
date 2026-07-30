/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
 /**
 * ************************************************************************
 * <p/>
 * File name:  KnActValidationException.java
 * Subsystem:  POC Activation WebServices
 * <p/>
 * Name                   Date         Release
 * -------------------- ------------ -------------------------------------
 * Rashmi Kamat         29-Oct-2010       6.4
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
package com.kodiak.inboundservices.soap.corpmgmt.ttro.util.validator;

import java.util.Map;

/**
 * This class represent the exception thrown in case validation of
 * an attribute fails, or the pattern defined is invalid.
 */
public class KnActValidationException extends Exception {

    private String errorCode;
    private String errorMessage;
    private String errorLevel;

    /**
     * validation rule whose check has thrown this exception
     */
    private String validationRule;

    /**
     * parameter name whose check has thrown this exception
     */
    private String paramName;

    /**
     * parameter value that has failed the validation
     */
    private String paramValue;

    private Map errorMap = null;

    /**
     * Constructor to create an instance of this exception
     * @param errorCode
     * @param errorMessage
     * @param errorLevel
     * @param validationRule
     * @param paramName
     * @param paramValue
     */
    public KnActValidationException(String errorCode, String errorMessage, String errorLevel, String validationRule, String paramName, String paramValue) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.errorLevel = errorLevel;
        this.validationRule = validationRule;
        this.paramName = paramName;
        this.paramValue = paramValue;
    }

    /**
     * Constructor to create an instance of this exception
     * @param errorCode
     * @param errorMessage
     * @param errorLevel
     * @param paramName
     * @param validationRule
     */
    public KnActValidationException(String errorCode, String errorMessage, String errorLevel, String paramName, String validationRule) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.errorLevel = errorLevel;
        this.paramName = paramName;
        this.validationRule = validationRule;
    }

    /*   *//**
     * Constructor to create an instance of this exception
     * @param errorCode
     * @param validationRule
     * @param paramName
     *//*
    public KnActValidationException(String errorCode, String validationRule, String paramName, String paramValue) {
        super(errorCode);
        this.validationRule = validationRule;
        this.paramName = paramName;
        this.paramValue = paramValue;
    }

    /**
     * Constructor to create an instance of this exception
     * @param errorCode
     * @param validationRule
     * @param paramName
     */
    public KnActValidationException(String errorCode, String errorMessage, String validationRule, String paramName) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.validationRule = validationRule;
        this.paramName = paramName;
    }
    /**
     *
     * @param errorCode
     * @param errorMap
     */
    public KnActValidationException(String errorCode, String errorMessage, Map errorMap) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.errorMap= errorMap;
    }


    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Return the validation rule
     * @return
     */
    public String getValidationRule() {
        return validationRule;
    }

    /**
     * Return the parameter name
     * @return
     */
    public String getParamName() {
        return paramName;
    }

    /**
     * Return the parameter value
     * @return
     */
    public String getParamValue() {
        return paramValue;
    }

    public Map getErrorMap() {
        return errorMap;
    }

    public void setErrorMap(Map errorMap) {
        this.errorMap = errorMap;
    }

    /**
     * Return a string representing this exception
     * @return
     */
    public String getMessage () {
        StringBuffer buf = new StringBuffer(super.getMessage());
        buf.append(", Validation rule: ").append(validationRule);
        if (paramName != null) {
            buf.append(", Parameter name: ").append(paramName);
        }
        if (paramValue != null) {
            buf.append(", Parameter value: ").append(paramValue);
        }
        return buf.toString();
    }

    public String getValidationErrorMessage () {
        StringBuffer buf = new StringBuffer();
        buf.append(", errorCode: ").append(errorCode);
        buf.append(", Parameter name: ").append(errorMessage);
        buf.append(", Parameter value: ").append(errorMap);
        return buf.toString();
    }
}
