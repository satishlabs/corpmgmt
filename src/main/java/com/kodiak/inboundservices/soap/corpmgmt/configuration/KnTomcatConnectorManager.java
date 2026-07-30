/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.configuration;


import com.kodiak.microservices.platform.logger.KnLogger;
import org.apache.catalina.connector.Connector;
import org.apache.coyote.AbstractProtocol;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.tomcat.TomcatWebServer;
import org.springframework.boot.web.server.WebServer;
import org.springframework.boot.web.server.servlet.context.ServletWebServerApplicationContext;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class KnTomcatConnectorManager {
    private static final KnLogger knLogger = KnLogger.getLogger(KnTomcatConnectorManager.class);
    @Autowired
    private ApplicationContext ctx;

    int currentMaxNioThread = 0;

    /**
     * Restart the HTTP connector with a new thread pool size.
     * This method now iterates through all connectors to find the one on the specified port.
     */
    public void restartConnector(int maxThreads) {
        String methodName = "restartConnector(int)";
        try {
            if (currentMaxNioThread == maxThreads) {
                knLogger.debug(methodName,"New NIO Thread pool size is same as current. No need to restart connector.");
                return;
            }
            currentMaxNioThread = maxThreads;
            ServletWebServerApplicationContext swc = (ServletWebServerApplicationContext) ctx;
            WebServer webServer = swc.getWebServer();
            if (!(webServer instanceof TomcatWebServer)) {
                throw new IllegalStateException("Not running on embedded Tomcat");
            }

            TomcatWebServer tomcatServer = (TomcatWebServer) webServer;
            Connector[] connectors = tomcatServer.getTomcat().getService().findConnectors();

            for (Connector connector : connectors) {
                knLogger.debug(methodName, "Connector - ", connector);
                if ("http".equalsIgnoreCase(connector.getScheme()) && connector.getPort() == 8080) {
                    // stop existing connector
                    connector.pause();
                    connector.stop();

                    // change settings
                    var handler = connector.getProtocolHandler();
                    if (handler instanceof AbstractProtocol<?> proto) {
                        proto.setMaxThreads(maxThreads);
                        knLogger.info(methodName, "New Thread Pool Size - ", proto.getMaxThreads());
                    }

                    // restart connector
                    connector.start();
                }
            }
        } catch (Throwable e) {
            knLogger.error(methodName, "Error- ", e);
        }
    }
}
