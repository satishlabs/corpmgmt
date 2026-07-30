/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.inboundservices.soap.corpmgmt.configuration.KnPostInitRunner;
import com.kodiak.inboundservices.soap.corpmgmt.configuration.KnRateLimiterFilter;
import com.kodiak.inboundservices.soap.corpmgmt.configuration.KnTomcatConnectorManager;
import com.kodiak.microservices.platform.common.filewatcher.KnFilePropertiesUpdate;
import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;

@Component
public class KnCorpsoapPropUpdateImpl implements KnFilePropertiesUpdate {
    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpsoapPropUpdateImpl.class);

    @Autowired
    KnTomcatConnectorManager tomcatConnectorManager;
    @Override
    public void updateProperties(String activeReleasePath, String fileName) {
        String method = "updateProperties(String, String)";
        try {
            knLogger.info(method, " file watcher called ");
            KnCorpSoapPropConf.getInstance().loadPropertiesFile();
            KnCorpSoapPropConf.getInstance().loadDynamicProperties();

            knLogger.info(method, "OIDCXCAP Get API Optimization Properties ", KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization());
        //    if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == Integer.parseInt(ONE)) {
                KnDbManager.init();
                if (KnPostInitRunner.serviceStarted) {
                    knLogger.debug(method, "Connector is started. Setting max http nio threads to ",
                            KnCorpSoapPropConf.getInstance().getCorpSoapMaxHttpNioThreads());
                    tomcatConnectorManager.restartConnector(KnCorpSoapPropConf.getInstance().getCorpSoapMaxHttpNioThreads());
                }
            /*} else {
                KnDbManager.destroy();
                if ((KnCorpSoapPropConf.getInstance().getCorpSoapMaxHttpNioThreads() != CORPSOAP_MAX_HTTP_NIO_THREADS_DEFAULT)
                        && (KnPostInitRunner.serviceStarted)) {
                    knLogger.debug(method, "Connector is started. Setting max http nio threads to default value: ",
                            KnCorpSoapPropConf.getInstance().getCorpSoapMaxHttpNioThreads());
                    tomcatConnectorManager.restartConnector(CORPSOAP_MAX_HTTP_NIO_THREADS_DEFAULT);
                }
            }*/

            KnCorpSoapPropConf.getInstance().computeData();
            updateDerivedDynamicProps();
            knLogger.info(method, "upgrade Properties " + KnCorpSoapPropConf.getInstance().getUpgradeStatus());
        } catch (Exception e) {
            knLogger.error(method, " Failed to update props runtime. Exception occured", e);
        }
    }
    private void updateDerivedDynamicProps(){
        KnRateLimiterFilter.refreshRateLimiterConfigs();
        knLogger.info("refreshRateLimiterConfig() - UPDATED: " +
                WEBSERVER_RATE_LIMIT_FLAG + "=" + KnCorpSoapPropConf.getInstance().getRateLimitEnabled() +
                ", " + RATE_LIMIT_CAPACITY + "=" + KnCorpSoapPropConf.getInstance().getRateCapacity() +
                ", " + RATE_LIMITER_INTERVAL + "=" + KnCorpSoapPropConf.getInstance().getRateLimitRefillIntervalInSeconds()
        );
    }
}
