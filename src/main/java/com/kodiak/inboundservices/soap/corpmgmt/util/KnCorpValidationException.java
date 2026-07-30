/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpValidationException.java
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

import java.util.Map;

import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnFailureBean;
import com.kodiak.common.exception.KnException;

public class KnCorpValidationException extends KnException {

    private String attrName;
    private String attrValue;
    private String pattern;
    private Map<String, KnFailureBean> errorMap = null;
    /**
     * validation rule whose check has thrown this exception
     */
    private String validationRule;

    /**
     * @param errorCode
     * @param errorMap
     */
    public KnCorpValidationException(String errorCode, Map<String, KnFailureBean> errorMap) {
        super(errorCode, "");
        this.errorMap = errorMap;
    }

    /**
     * Constructor to create an instance of this exception
     *
     * @param errorCode
     * @param validationRule
     * @param attrName
     * @param attrValue
     */
    public KnCorpValidationException(String errorCode, String validationRule, String attrName, String attrValue) {
        super(errorCode, "");
        this.validationRule = validationRule;
        this.attrName = attrName;
        this.attrValue = attrValue;
    }

    /**
     * Constructor to create an instance of this exception
     *
     * @param errorCode
     * @param validationRule
     * @param attrName
     */
    public KnCorpValidationException(String errorCode, String validationRule, String attrName) {
        super(errorCode, "");
        this.validationRule = validationRule;
        this.attrName = attrName;
    }

    public String getAttrName() {
        return attrName;
    }

    public void setAttrName(String attrName) {
        this.attrName = attrName;
    }

    public String getAttrValue() {
        return attrValue;
    }

    public void setAttrValue(String attrValue) {
        this.attrValue = attrValue;
    }

    public String getPattern() {
        return pattern;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    public Map<String, KnFailureBean> getErrorMap() {
        return errorMap;
    }

    public void setErrorMap(Map<String, KnFailureBean> errorMap) {
        this.errorMap = errorMap;
    }
}
