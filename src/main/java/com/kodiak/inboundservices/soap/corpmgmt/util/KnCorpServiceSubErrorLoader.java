/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpServiceSubErrorLoader.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        10-01-2011      7.0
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

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.StringTokenizer;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnSubErrorCode;
import com.kodiak.microservices.platform.logger.KnLogger;

public class KnCorpServiceSubErrorLoader {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpServiceSubErrorLoader.class);

    private static String CLASS = KnCorpServiceSubErrorLoader.class.getName();
    private String configFile = null;
    private String businesConfigFile = null;
    private Map<String, KnSubErrorCode> errorConfigMap = null;


    public KnCorpServiceSubErrorLoader(String configFile, Map<String, KnSubErrorCode> errorConfigMap, String businesConfigFile) {
        this.configFile = configFile;
        this.businesConfigFile = businesConfigFile;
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
        knLogger.info( methodName, "config File - " , configFile, "- businesConfigFile - ", businesConfigFile);

        try {

            knLogger.info( methodName, "Getting Inputstream");
            //InputStream is = new FileInputStream(configFile);
            //saxParser.parse(is, new KnCorpServiceErrorLoader.KnMappingHandler(errorConfigMap));
//            InputStream input = new FileInputStream(configFile);
            InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(configFile);
            knLogger.info( methodName, "Got Inputstream-" , input);
            saxParser.parse(input, new KnMappingHandler(errorConfigMap));

            InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(businesConfigFile);
            saxParser.parse(inputStream, new KnMappingHandler(errorConfigMap));
            knLogger.info( methodName, "Parsed");
            knLogger.debug( methodName, "errorConfigMap - " , errorConfigMap);
        } catch (IOException e) {
            knLogger.info( methodName, "Parsing inside exception - " , e);
        }
    }

    /**
     * Handler class which will be used by the loader for xml parsing
     */
    class KnMappingHandler extends DefaultHandler {

        private Map<String, KnSubErrorCode> errorConfigMap;
        private String id;
        private String attribute;
        private String errorMsg;
        private String fCode;
        private String value;

        public KnMappingHandler(Map<String, KnSubErrorCode> errorConfigMap) {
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
            if (KnCorpServiceConstants.SUB_ERROR_CODE.equals(qName)) {
                id = attributes.getValue(KnCorpServiceConstants.ID);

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
            knLogger.debug( "endElement", "Entry Point");
            knLogger.debug( "endElement", "qName - " , qName);
            knLogger.debug( "endElement", "localName - " , localName);
            knLogger.debug( "endElement", "uri - " , uri);
            knLogger.debug( "endElement", "map till now " , errorConfigMap);
            String tagName = qName;
            boolean multipleKeys = false;
            if (KnCorpServiceConstants.ID.equals(tagName)) {
                knLogger.debug( "endElement", "Entry for id");
                id = value;
                value = null;
            } /*else if (KnCorpServiceConstants.SUB_ERROR_CODE.equals(tagName)) {
                if (value == null || value.trim().length() == 0) {
                    subServiceErrorCode = id;
                } else {
                    subServiceErrorCode = value;
                }
                value = null;
            }*/ else if (KnCorpServiceConstants.ERROR_MSG_ABV.equals(tagName)) {
                errorMsg = value;
                value = null;
            } else if (KnCorpServiceConstants.F_CODE.equals(tagName)) {
                fCode = value;
                value = null;
            } else if (KnCorpServiceConstants.ATTRIBUTE.equals(tagName)) {
                attribute = value;
                value = null;
            } else if (KnCorpServiceConstants.SUB_ERROR_CODE.equals(tagName)) {
                knLogger.debug( "endElement", "Insert into the map - ");
                if (attribute != null || errorMsg != null) {
                    String eachKey = null;
                    if (attribute != null && attribute.contains(",")) {
                        multipleKeys = KnCorpServiceConstants.TRUE;
                        StringTokenizer tok = new StringTokenizer(attribute, ",");
                        while (tok.hasMoreTokens()) {
                            eachKey = tok.nextToken().trim();
                            KnSubErrorCode errorBean = new KnSubErrorCode(id + "_" + eachKey, eachKey, errorMsg, fCode);
                            errorConfigMap.put(id + "_" + eachKey, errorBean);
                        }
                    } else if (attribute != null) {
                        KnSubErrorCode errorBean = new KnSubErrorCode(id + "_" + attribute, attribute, errorMsg, fCode);
                        //errorConfigMap.put(attribute, errorBean);
                        errorConfigMap.put(id + "_" + attribute, errorBean);
                    }
                    // errorConfigMap.put(id, errorBean);
                    knLogger.debug( "endElement", "Insert into the map - ");
                }
                knLogger.debug( "endElement", "*****************");
                knLogger.debug( "endElement", "map till now " , errorConfigMap);
                knLogger.debug( "endElement", "*****************");
            }
        }
    }

}
