/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpConfigLoader.java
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

import java.io.InputStream;
import java.util.Map;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import com.kodiak.microservices.platform.logger.KnLogger;

public class KnCorpConfigurationLoader {
	private static final KnLogger knLogger = KnLogger.getLogger(KnCorpConfigurationLoader.class);
    private static String CLASS = KnCorpConfigurationLoader.class.getName();
    //configuration xml file name
    private String configurationXml = null;

    //map to store the configuration information
    private Map<String, String> configurationMap = null;

    public KnCorpConfigurationLoader(String configurationXml, Map configurationMap) {
        knLogger.info( "Constructor", "Entry ");
        this.configurationXml = configurationXml;
        this.configurationMap = configurationMap;
        knLogger.info( "Constructor", "Exit ");
    }

    public void load() throws Exception {
        String methodName = "load()";
        knLogger.info( methodName, "Entry ");
        SAXParserFactory saxFactory = SAXParserFactory.newInstance();
        saxFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        saxFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        saxFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        saxFactory.setFeature( "http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        saxFactory.setXIncludeAware(false);
        SAXParser saxParser = saxFactory.newSAXParser();
        //InputStream input = new FileInputStream(configurationXml);
        InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream(configurationXml);
        knLogger.info( methodName, "InputStream - " , input);
        saxParser.parse(input, new KnConfigurationHandler(configurationMap));
        knLogger.info( methodName, "Exit ");
    }

    /**
     * Handler class which will be used by the loader for xml parsing
     */
    class KnConfigurationHandler extends DefaultHandler {

        private Map configurationMap;

        public KnConfigurationHandler(Map<String, String> configurationMap) {
            this.configurationMap = configurationMap;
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
            String tagName = qName;
            if (!KnCorpServiceConstants.CONFIGURATION_TAG.equals(tagName)) {
                //first time it will be 'configuration' tag
                //basically, ignore all other tags!
                return;
            }

            try {

                String configName = attributes.getValue(KnCorpServiceConstants.CONFIG_NAME_TAG);
                String configValue = attributes.getValue(KnCorpServiceConstants.CONFIG_VALUE_TAG);
                if ((configName == null) || (configValue == null)) {
                    //TODO: Throw exception
                } else {
                    //user should ensure that NO DUPLICATE configuration names
                    //are defined, else the last one in the configuration file
                    //shall over-write all others. No check is done!
                    configurationMap.put(configName, configValue);
                }

            } catch (Exception ex) {
                throw new SAXException(ex);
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
            //nothing to be done as of now :-)
        }

    }
}
