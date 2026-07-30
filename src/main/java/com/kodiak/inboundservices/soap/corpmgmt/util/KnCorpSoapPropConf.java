/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;

import com.kodiak.inboundservices.soap.corpmgmt.rmq.KnCorpMsgReceiver;
import com.kodiak.microservices.platform.common.emailadaptor.KnEmailConst;
import com.kodiak.microservices.platform.common.resources.KnMicroServiceConstants;
import com.kodiak.microservices.platform.common.util.KnMicroServiceUtil;
import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import lombok.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import static com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceConstants.*;
import static com.kodiak.microservices.platform.common.resources.KnMicroServiceConstants.SERVICE_CONFIGURATION_FILE;

@Component
public class KnCorpSoapPropConf implements InitializingBean {

    private final KnLogger knLogger = KnLogger.getLogger(KnCorpSoapPropConf.class);
    private static KnCorpSoapPropConf _instance = null;
    private Properties props = new Properties();
    @Value("${ " + UPGRADE_STATUS + ":0}")
    private int upgradeStatus;
    @Value("${ " + FROM_RELEASE_TAG_VERSION + ":0000}")
    private int fromReleaseTagVersion;
    @Value("${ " + TO_RELEASE_TAG_VERSION + ":0000}")
    private int toReleaseTagVersion;
    @Value("${" + KnEmailConst.EMAIL_SMTP_OBVS_FLAG + ":0}")
    private String emailSmtpObvsFlag;
    @Value("${" + KnEmailConst.EMAIL_SMTP_OBVS_FQDN + ":defaultFqdn}")
    private String emailSmtpObvsFqdn;

    @Value("${ " + CORPSOAP_GET_API_OPTIMIZATION + ":0}")
    private int corpSoapGetApiOptimization;

    @Value("${" + CORPSOAP_MAX_HTTP_NIO_THREADS + ":200}")
    private int corpSoapMaxHttpNioThreads;

    private boolean upgradeCompleted = false;

    @Value("${"+WEBSERVER_RATE_LIMIT_FLAG+":1}")
    @Getter
    @Setter
    private int rateLimitEnabled;
    @Value("${"+RATE_LIMIT_CAPACITY+":50}")
    @Getter @Setter
    private int rateCapacity;
    @Value("${"+RATE_LIMITER_INTERVAL+":1}")
    @Getter @Setter
    private int rateLimitRefillIntervalInSeconds;

    @Value("${"+TEMPORAL_ALLOCATE_MAX_QUEUE_DEPTH+":20}")
    @Getter @Setter
    private int temporalAllocateMaxQueueDepth;

    @Value("${"+AUTHZ_SERVICE_ENABLE+":false}")
    @Getter
    @Setter
    private boolean authzServiceEnable;

    public boolean getAuthzServiceEnable() {
        return authzServiceEnable;
    }

    public void setAuthzServiceEnable(boolean authzServiceEnable) {
        this.authzServiceEnable = authzServiceEnable;
    }

    private KnCorpSoapPropConf() {
    }

    public static KnCorpSoapPropConf getInstance() {
        return _instance;
    }

    public int getUpgradeStatus() {
        return upgradeStatus;
    }

    public void setUpgradeStatus(int upgradeStatus) {
        this.upgradeStatus = upgradeStatus;
    }

    public int getFromReleaseTagVersion() {
        return fromReleaseTagVersion;
    }

    public void setFromReleaseTagVersion(int fromReleaseTagVersion) {
        this.fromReleaseTagVersion = fromReleaseTagVersion;
    }

    public int getToReleaseTagVersion() {
        return toReleaseTagVersion;
    }

    public void setToReleaseTagVersion(int toReleaseTagVersion) {
        this.toReleaseTagVersion = toReleaseTagVersion;
    }

    public boolean isUpgradeCompleted() {
        return upgradeCompleted;
    }

    public void setUpgradeCompleted(boolean upgradeCompleted) {
        this.upgradeCompleted = upgradeCompleted;
    }

    public String getEmailSmtpObvsFlag() { return emailSmtpObvsFlag; }

    public void setEmailSmtpObvsFlag(String emailSmtpObvsFlag) { this.emailSmtpObvsFlag = emailSmtpObvsFlag; }

    public String getEmailSmtpObvsFqdn() { return emailSmtpObvsFqdn; }

    public void setEmailSmtpObvsFqdn(String emailSmtpObvsFqdn) { this.emailSmtpObvsFqdn = emailSmtpObvsFqdn; }

    public int getcorpSoapGetApiOptimization() {
        return corpSoapGetApiOptimization;
    }
    public void setcorpSoapGetApiOptimization(int corpSoapGetApiOptimization) {
        this.corpSoapGetApiOptimization = corpSoapGetApiOptimization;
    }
    public int getCorpSoapMaxHttpNioThreads() {
        return corpSoapMaxHttpNioThreads;
    }
    public void setCorpSoapMaxHttpNioThreads(int corpSoapMaxHttpNioThreads) {
        this.corpSoapMaxHttpNioThreads = corpSoapMaxHttpNioThreads;
    }

    @Override
    public void afterPropertiesSet() {
        String methodName = "afterPropertiesSet()";
        if (_instance == null) {
            _instance = this;
        }
        try {
            loadPropertiesFile();
        } catch (IOException e) {
            knLogger.error(methodName,"exception occured while loading configuration params ", e);
        }
        loadDynamicProperties();
        computeData();
    }

    public void loadPropertiesFile() throws IOException {
        final String methodName = "loadPropValues()";
        FileInputStream ipStream = null;
        try {
            knLogger.info(methodName, "Properties File is being loaded");
            String activeReleasePath = System.getProperty(KnMicroServiceConstants.KODIAK_ACTIVEREL_DIR);
            String serviceConfigFile = System.getProperty(SERVICE_CONFIGURATION_FILE);
            String finalPath = KnMicroServiceUtil.checkFileDirectory(activeReleasePath + File.separator + serviceConfigFile);
            knLogger.info(methodName, "TODO: -  file " + finalPath);

            ipStream = new FileInputStream(finalPath);
            props.load(ipStream);
            ipStream.close();
            knLogger.info(methodName, "Properties File is being loaded");
        } catch (Exception ex) {
            knLogger.error("exception occured while loading configuration params ", ex);
        } finally {
            if (ipStream != null) {
                ipStream.close();
            }
        }
        knLogger.info(methodName, "Config reader is initialized. Configuration values:" + toString());
    }

    public void loadDynamicProperties() {

        if (props.getProperty(UPGRADE_STATUS) == null) setUpgradeStatus(0);
        else setUpgradeStatus(Integer.parseInt(props.getProperty(UPGRADE_STATUS)));

        if (props.getProperty(FROM_RELEASE_TAG_VERSION) == null) setFromReleaseTagVersion(0);
        else setFromReleaseTagVersion(Integer.parseInt(props.getProperty(FROM_RELEASE_TAG_VERSION)));

        if (props.getProperty(TO_RELEASE_TAG_VERSION) == null) setToReleaseTagVersion(0);
        else setToReleaseTagVersion(Integer.parseInt(props.getProperty(TO_RELEASE_TAG_VERSION)));

        if (props.getProperty(CORPSOAP_GET_API_OPTIMIZATION) == null) setcorpSoapGetApiOptimization(0);
        else setcorpSoapGetApiOptimization(Integer.parseInt(props.getProperty(CORPSOAP_GET_API_OPTIMIZATION)));

        setRateLimitEnabled(Integer.parseInt(props.getProperty(WEBSERVER_RATE_LIMIT_FLAG, String.valueOf(rateLimitEnabled))));
        setRateCapacity(Integer.parseInt(props.getProperty(RATE_LIMIT_CAPACITY, String.valueOf(rateCapacity))));
        setRateLimitRefillIntervalInSeconds(Integer.parseInt(props.getProperty(RATE_LIMITER_INTERVAL, String.valueOf(rateLimitRefillIntervalInSeconds))));
        knLogger.info("loadDynamicProperties()", "Updated Rate Limit Enabled: ", rateLimitEnabled,
                " Rate Capacity: ", rateCapacity,
                " Rate Limit Refill Interval In Seconds: ", rateLimitRefillIntervalInSeconds);

        setTemporalAllocateMaxQueueDepth(Integer.parseInt(props.getProperty(TEMPORAL_ALLOCATE_MAX_QUEUE_DEPTH, String.valueOf(temporalAllocateMaxQueueDepth))));
        knLogger.info("loadDynamicProperties()", "Updated TEMPORAL_ALLOCATE_MAX_QUEUE_DEPTH: ", temporalAllocateMaxQueueDepth);

        setAuthzServiceEnable(Boolean.parseBoolean(props.getProperty(AUTHZ_SERVICE_ENABLE, String.valueOf(authzServiceEnable))));
        knLogger.info("loadDynamicProperties()", "Updated AUTHZ_SERVICE_ENABLE: ", authzServiceEnable);

    }


    public void computeData() {
        computeUpgradeCompletedStatus();
    }

    private void computeUpgradeCompletedStatus() {
        String methodName = "computeUpgradeCompletedStatus()";
        knLogger.info(methodName, "fromReleaseTagVersion ", fromReleaseTagVersion, "toReleaseTagVersion - ", toReleaseTagVersion
                , " upgradeStatus - ", upgradeStatus, "TARGET_RELEASE_TAG_VERSION ", TARGET_RELEASE_TAG_VERSION);
        if (KnMicroServiceUtil.isUpgraded(fromReleaseTagVersion, toReleaseTagVersion, upgradeStatus, TARGET_RELEASE_TAG_VERSION)) {
            knLogger.info(methodName, "Upgrade Complete -  flag ", upgradeCompleted);
            if (upgradeCompleted) return;
            knLogger.info(methodName, "Enabling the upgradeFlag");
            upgradeCompleted = true;
            KnCorpMsgReceiver.syncCAll.set(false);
        } else {
            knLogger.info(methodName, "Upgrade InComplete - flag ", upgradeCompleted);
            if (!upgradeCompleted) return;
            knLogger.info(methodName, "Disabling the upgradeFlag");
            upgradeCompleted = false;
            KnCorpMsgReceiver.syncCAll.set(true);
        }

    }


    @Override
    public String toString() {
        return "KnCorpSoapPropConf{" + "upgradeStatus=" + upgradeStatus + ", fromReleaseTagVersion=" + fromReleaseTagVersion + ", toReleaseTagVersion=" + toReleaseTagVersion + ", upgradeCompleted=" + upgradeCompleted + '}';
    }
}
