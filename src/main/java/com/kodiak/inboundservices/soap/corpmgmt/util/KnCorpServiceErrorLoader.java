/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnServiceErrorCode;
import com.kodiak.microservices.platform.logger.KnLogger;

/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpServiceErrorLoader.java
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
public class KnCorpServiceErrorLoader {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpServiceErrorLoader.class);

    private static String CLASS = KnCorpServiceErrorLoader.class.getName();
    private String configFile = null;
    private String custConfigFile = null;
    private Map<String, KnServiceErrorCode> errorConfigMap = null;


    public KnCorpServiceErrorLoader(String configFile, Map<String, KnServiceErrorCode> errorConfigMap, String custErrorConfigFile) {
        this.configFile = configFile;
        this.custConfigFile = custErrorConfigFile;
        this.errorConfigMap = errorConfigMap;

    }

    public void load() throws Exception {
        String methodName = "load()";
        SAXParserFactory saxFactory = SAXParserFactory.newInstance();
        saxFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        saxFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        saxFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        saxFactory.setFeature( "http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        saxFactory.setXIncludeAware(false);
        SAXParser saxParser = saxFactory.newSAXParser();
        knLogger.info( methodName, "config File - " , configFile);

        try {

            knLogger.info( methodName, "Getting Inputstream");
            //InputStream is = new FileInputStream(configFile);
            //saxParser.parse(is, new KnCorpServiceErrorLoader.KnMappingHandler(errorConfigMap));
//            InputStream input = new FileInputStream(configFile);
            InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(configFile);
            knLogger.info( methodName, "Got Inputstream-" , input);
            saxParser.parse(input, new KnMappingHandler(errorConfigMap));
            // loading custom error config file
            if (custConfigFile != null && !custConfigFile.isEmpty()) {
                //InputStream custInput = getClass().getClassLoader().getResourceAsStream(custConfigFile);
                InputStream custInput = new FileInputStream(custConfigFile);
                knLogger.info( methodName, "Got Inputstream custInput -" , custInput);
                saxParser.parse(custInput, new KnMappingHandler(errorConfigMap));
            }

            knLogger.info( methodName, "Parsed");
        } catch (IOException e) {
            knLogger.info( methodName, "Parsing inside exception - " , e);
        }
    }

    /**
     * Handler class which will be used by the loader for xml parsing
     */
    class KnMappingHandler extends DefaultHandler {

        private Map<String, KnServiceErrorCode> errorConfigMap;
        private String errorCode;
        private String errorMsg;
        private String serviceErrorCode;
        private String value;

        public KnMappingHandler(Map errorConfigMap) {
            this.errorConfigMap = errorConfigMap;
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
            if (KnCorpServiceConstants.ERROR_CONFIG.equals(qName)) {
                errorCode = attributes.getValue(KnCorpServiceConstants.ERROR_CODE);

            }
        }


        /**
         * Receive notification of character data inside an element.
         * <p/>
         * <p>By default, do nothing.  Application writers may override this
         * method to take specific actions for each chunk of character data
         * (such as adding the data to a node or buffer, or printing it to
         * a file).</p>
         *
         * @param ch     The characters.
         * @param start  The start position in the character array.
         * @param length The number of characters to use from the
         *               character array.
         */
        public void characters(char ch[], int start, int length) throws SAXException {
            String val = new String(ch, start, length);
            knLogger.debug( "characters", "Characters : " , val , " Start : " , start
                    , "Length : " , length);
            if ((val != null) && (val.trim().length()) != 0) {
                if (value == null || value.length() == 0)
                    value = val;
                else
                    value += val;
            }
        }


        /**
         * Receive notification of the end of an element.
         *
         * @param qName The element type name.
         * @throws SAXException Any SAX exception, possibly
         *                                  wrapping another exception.
         * @see org.xml.sax.ContentHandler#endElement
         */
        public void endElement(String uri, String localName, String qName) throws SAXException {
            String tagName = qName;
            if (KnCorpServiceConstants.ERROR_CODE.equals(tagName)) {
                errorCode = value;
                value = null;
            } else if (KnCorpServiceConstants.SERVICE_ERROR_CODE.equals(tagName)) {
                if (value == null || value.trim().length() == 0) {
                    serviceErrorCode = errorCode;
                } else {
                    serviceErrorCode = value;
                }
                value = null;
            } else if (KnCorpServiceConstants.ERROR_MSG.equals(tagName)) {
                errorMsg = value;
                value = null;
            } else if (KnCorpServiceConstants.ERROR_CONFIG.equals(tagName)) {
                if (/*severity != null ||*/ errorMsg != null) {
                    KnServiceErrorCode errorBean = new KnServiceErrorCode(errorCode, serviceErrorCode, errorMsg);
                    errorConfigMap.put(errorCode, errorBean);
                }

            }
        }
    }

}
