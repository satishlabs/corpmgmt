/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/

package com.kodiak.inboundservices.soap.corpmgmt.configuration;


import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import static com.kodiak.common.resources.KnConstants.ONE;

@Component
public class KnPostInitRunner implements ApplicationRunner {
    private static final KnLogger knLogger = KnLogger.getLogger(KnPostInitRunner.class);

    @Autowired
    private KnTomcatConnectorManager tomcatConnectorManager;

    public static boolean serviceStarted = false;
    @Override
    public void run(ApplicationArguments args) {
        String methodName = "KnPostInitRunner(run())";
        // Your code here runs after all beans are initialized
        knLogger.info(methodName, "All beans initialized. Running post-init logic.");
        serviceStarted = true;
            KnDbManager.init();
            tomcatConnectorManager.restartConnector(KnCorpSoapPropConf.getInstance().getCorpSoapMaxHttpNioThreads());
            knLogger.info(methodName, "Setting HTTP NIO Threads to ", KnCorpSoapPropConf.getInstance().getCorpSoapMaxHttpNioThreads());
    }
}
