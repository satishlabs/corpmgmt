/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.configuration;

import com.kodiak.microservices.platform.logger.KnLogger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * HTTP client configuration for corpmgmt downstream service calls.
 *
 * Provides a configurable RestTemplate bean with explicit connection and read timeouts
 * for all downstream HTTP calls (CAT, external APIs, etc.).
 *
 * Timeouts are externalized to application.properties for runtime tuning:
 * - corpmgmt.http.connect.timeout: Connection timeout in milliseconds (default: 30000)
 * - corpmgmt.http.read.timeout: Read timeout in milliseconds (default: 180000)
 *
 *
 * @author Corp Management Team
 * @version 1.0
 */
@Configuration
public class KnCorpmgmtHttpClientConfiguration {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpmgmtHttpClientConfiguration.class);

    @Value("${corpmgmt.http.connect.timeout:30000}")
    private int connectTimeout;

    @Value("${corpmgmt.http.read.timeout:180000}")
    private int readTimeout;

    /**
     * Creates a ClientHttpRequestFactory with configurable timeout settings.
     *
     * @return Configured ClientHttpRequestFactory
     */
    @Bean(name = "corpmgmtHttpRequestFactory")
    public ClientHttpRequestFactory corpmgmtHttpRequestFactory() {
        String methodName = "corpmgmtHttpRequestFactory";
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        knLogger.info(methodName,
                "Corpmgmt HTTP client factory initialized — connectTimeout=" + connectTimeout + "ms, readTimeout=" + readTimeout + "ms");

        return factory;
    }

    /**
     * Creates a RestTemplate configured for corpmgmt downstream service calls.
     * Uses the centralized HTTP request factory with timeout configuration.
     *
     * @param requestFactory Configured ClientHttpRequestFactory (injected by Spring)
     * @return Configured RestTemplate
     */
    @Bean(name = "corpmgmtRestTemplate")
    public RestTemplate corpmgmtRestTemplate(ClientHttpRequestFactory requestFactory) {
        String methodName = "corpmgmtRestTemplate";
        knLogger.info(methodName, "Corpmgmt RestTemplate bean initialized");
        return new RestTemplate(requestFactory);
    }
}
