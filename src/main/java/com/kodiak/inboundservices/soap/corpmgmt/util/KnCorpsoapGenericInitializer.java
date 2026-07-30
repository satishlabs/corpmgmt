/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpsoapPropUpdateImpl;
import com.kodiak.microservices.platform.common.filewatcher.KnFileWatcher;
import com.kodiak.microservices.platform.common.resources.KnMicroServiceConstants;
import com.kodiak.microservices.platform.logger.KnLogger;

import org.springframework.beans.factory.annotation.Autowired;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import static com.kodiak.microservices.platform.common.resources.KnMicroServiceConstants.SERVICE_CONFIGURATION_FILE;

@Component
public class KnCorpsoapGenericInitializer {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpsoapGenericInitializer.class);

    @Autowired
    private KnCorpsoapPropUpdateImpl corpsoapPropUpdateImpl;

    @PostConstruct
    private void initialize() {
        registerForFileWatcherService();
    }

    private void registerForFileWatcherService() {
        String methodName = "registerForFileWatcherService()";

        String activeReleasePath = System.getProperty(KnMicroServiceConstants.KODIAK_ACTIVEREL_DIR);
        String serviceConfigFile = System.getProperty(SERVICE_CONFIGURATION_FILE);
        String inputFiles[] = {serviceConfigFile};
        try {
            knLogger.info(methodName, "Registering the file watcher service");
            KnFileWatcher.initWatcher(activeReleasePath, inputFiles, corpsoapPropUpdateImpl);
        } catch (Exception e) {
            knLogger.error(methodName, "Error while registering the file watcher service");
        }
    }
}
