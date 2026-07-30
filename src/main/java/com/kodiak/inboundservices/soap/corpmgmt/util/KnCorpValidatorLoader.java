/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpValidatorLoader.java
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

import java.io.InputStream;
import java.util.Map;
import java.util.StringTokenizer;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.kodiak.microservices.platform.logger.KnLogger;

public class KnCorpValidatorLoader {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpValidatorLoader.class);

    private static final String CLASS = KnCorpValidatorLoader.class.getName();
    private String validationXml = null;
    private Map<String, KnCorpValidatorBean> validationInfoMap;


    public KnCorpValidatorLoader(String validationXml, Map<String, KnCorpValidatorBean> validationInfoMap) {
        this.validationXml = validationXml;
        //System.out.println("validationXml - " + validationXml);
        this.validationInfoMap = validationInfoMap;
        //System.out.println("validationInfoMap - " + validationInfoMap);
    }

    /**
     * This method Loads the validation xml file into the key value pair for the
     * attribute and their respective patterns
     *
     * @throws Exception
     */
    public void load() throws Exception {
        String methodName = "load()";
        knLogger.info( methodName, "Entry");
        SAXParserFactory saxFactory = SAXParserFactory.newInstance();
        saxFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        saxFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        saxFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        saxFactory.setFeature( "http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        saxFactory.setXIncludeAware(false);
        SAXParser saxParser = saxFactory.newSAXParser();
//        InputStream input = new FileInputStream(validationXml);
        InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(validationXml);
        saxParser.parse(input, new KnValidationHandler(validationInfoMap));
        knLogger.debug( methodName, "validationInfoMap - " , validationInfoMap);
        knLogger.info( methodName, "Exit");
    }

    /**
     * Handler class which will be used by the loader for xml parsing
     */
    class KnValidationHandler extends DefaultHandler {

        private Map<String, KnCorpValidatorBean> validationInfoMap;

        public KnValidationHandler(Map<String, KnCorpValidatorBean> validationInfoMap) {
            this.validationInfoMap = validationInfoMap;
        }

        /**
         * Receive notification of the start of an element.
         *
         * @param qName      The element type name.
         * @param attributes The specified or defaulted attributes.
         * @throws SAXException Any SAX exception, possibly
         *                                  wrapping another exception.
         * @see org.xml.sax.ContentHandler#startElement
         */
        public void startElement(String uri, String localName, String qName, Attributes attributes)
                throws SAXException {
            String methodName = "startElement(String, String, String, Attributes)";
            knLogger.info( methodName, "Entry");
            String tagName = qName;
            boolean multipleKeys = false;
            if (!KnCorpServiceConstants.CONSTRAINT_TAG.equals(tagName)) {
                //first time it will be 'validations' tag
                return;
            }
            try {
                String enabled = attributes.getValue(KnCorpServiceConstants.ENABLED_TAG);

                //since default value is 'true', we need to check
                //if this is present, and it's value is 'false'
                if ((enabled != null) && (!(Boolean.valueOf(enabled)).booleanValue())) {
                    //this constraint is disabled. i.e. enabled='false'
                    knLogger.info( methodName, "this constraint is disabled. i.e. enabled='false'");
                    return;
                }

                String attrName = attributes.getValue(KnCorpServiceConstants.EXTERNAL_KEY_TAG);
                String pattern = attributes.getValue(KnCorpServiceConstants.REG_EX_TAG);
                String intRange = attributes.getValue(KnCorpServiceConstants.RANGE_TAG);
                knLogger.debug( methodName, "attrName - " , attrName);
                knLogger.debug( methodName, "pattern - " , pattern);
                knLogger.debug( methodName, "intRange - " , intRange);
                String eachKey = null;
                if ((attrName == null) || (pattern == null)) {
                    //TODO: Throw exception
                }
                // External key can have multiple values i.e. multiple keys -> same reg-ex
                if (attrName != null && attrName.contains(",")) {
                    multipleKeys = KnCorpServiceConstants.TRUE;
                    StringTokenizer tok = new StringTokenizer(attrName, ",");
                    while (tok.hasMoreTokens()) {
                        eachKey = tok.nextToken().trim();
                        knLogger.debug( methodName, "attribute - " , eachKey);
                        knLogger.debug( methodName, "intRange - " , intRange);
                        knLogger.debug( methodName, "pattern - " , pattern);
                        KnCorpValidatorBean validationInfo = new KnCorpValidatorBean(pattern, intRange);
                        validationInfoMap.put(eachKey, validationInfo);
                        knLogger.debug( methodName, "value Added is- " , validationInfoMap.get(eachKey));
                    }
                }
                if (!multipleKeys) {
                    KnCorpValidatorBean validationInfo = new KnCorpValidatorBean(pattern, intRange);
                    validationInfoMap.put(attrName, validationInfo);
                }

            } catch (Exception ex) {
                throw new SAXException(ex);
            }
        }
    }
}
