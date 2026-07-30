/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.configuration;

import java.io.File;
import java.io.FileInputStream;
import java.security.KeyStore;

import com.kodiak.common.ggcache.KnGGConnection;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpServiceError;
import com.kodiak.microservices.platform.common.vaultservice.KnVaultAccessService;
import com.kodiak.microservices.platform.logger.KnLogger;
import jakarta.xml.ws.Endpoint;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.apache.cxf.transport.servlet.CXFServlet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.config.annotation.*;
import com.kodiak.inboundservices.soap.corpmgmt.api.KnCorpManagementServiceImpl;
import com.kodiak.inboundservices.soap.corpmgmt.rmq.KnCorpRmqInitializer;
import com.kodiak.common.exception.KnException;
import com.kodiak.common.util.KnXDMConfigLoader;
import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpsoapGenericInitializer;


@Configuration
@EnableWebMvc
@ComponentScan(value = {
        "com.kodiak.microservices.platform.fault","com.kodiak.microservices.platform.common.vaultservice","com.kodiak.common.ggcache",
        "com.kodiak.microservices.platform.logger",
        "com.kodiak.microservices.platform.common.spring",
        "com.kodiak.microservices.platform.timesten",
        "com.kodiak.common.util",
        "com.kodiak.microservices.platform.common.spring",
        "com.kodiak.microservices.platform.statsfw",
        "com.kodiak.microservices.platform.rabbitmq",
        "com.kodiak.microservices.platform.healthmanager",
        "com.kodiak.inboundservices.soap",
        "com.kodiak.common.cache",
        "com.kodiak.microservices.platform.restclient",
        "com.kodiak.microservices.platform.common.util",
        "com.kodiak.microservices.platform.common.serviceimpl",
        "com.kodiak.microservices.platform.common.emailadaptor",
        "com.kodiak.microservices.platform.common.vaultservice",
        "com.kodiak.inboundservices.soap.corpmgmt.swaggerconfig","com.kodiak.microservices.platform.common.util",
        "com.kodiak.inboundservices.soap.corpmgmt.util",
        "com.kodiak.inboundservices.soap.corpmgmt.swaggerconfig","com.kodiak.microservices.platform.common.util",
        "com.kodiak.service",
        "com.kodiak.util",
        "com.kodiak.authZService","com.kodiak.microservices.platform.framework.ratelimiter"
}, excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = com.kodiak.microservices.platform.healthmanager.main.KnHealthServiceController.class))
public class CorpManagementConfiguration implements WebMvcConfigurer{

    @Autowired
    private KnVaultAccessService knVaultAccessService;

    @Autowired
    KnGGConnection knGGConnection;

    @Autowired
    public KnXDMConfigLoader xdmConfigLoader;

    @Autowired
    private KnCorpRmqInitializer corpRmqInitializer;

    @Autowired
    private KnCorpManagementServiceImpl corpManagement;

    @Autowired
    private KnCorpsoapGenericInitializer corpsoapGenericInitializer;

    @Autowired
    private Bus bus;

    private static final KnLogger knLogger = KnLogger.getLogger(CorpManagementConfiguration.class);



    @Bean
    public Endpoint corpManagementEndPoint() throws KnException {
        EndpointImpl endpoint = new EndpointImpl(bus, corpManagement);
        endpoint.publish("/InboundPoCCorp");
        return endpoint;
    }

    @Bean
    public Endpoint corpManagementEndPointBackWardCompatability() throws KnException {
        EndpointImpl endpoint = new EndpointImpl(bus, corpManagement);
        endpoint.publish("/InboundPoCCorp.Port");
        return endpoint;
    }

    @Override
    public void addResourceHandlers(final ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/RestPoCCorp/**").addResourceLocations("classpath:/META-INF/resources/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/RestPoCCorp/v3/api-docs", "/v3/api-docs").setKeepQueryParams(true);
        registry.addRedirectViewController("/RestPoCCorp/swagger-resources/configuration/ui", "/swagger-resources/configuration/ui");
        registry.addRedirectViewController("/RestPoCCorp/swagger-resources/configuration/security", "/swagger-resources/configuration/security");
        registry.addRedirectViewController("/RestPoCCorp/swagger-resources", "/swagger-resources");
    }

    @Override
    public void configureContentNegotiation(ContentNegotiationConfigurer configurer) {
        configurer.defaultContentType(MediaType.APPLICATION_JSON);
    }

    @Bean
    public KnCorpServiceError knCorpServiceError() {
        return KnCorpServiceError.getInstance("conf/service-error-code.xml", "conf/custom-service-error-code.xml");
    }

    @Bean
    public ServletRegistrationBean<CXFServlet> cxfServletRegistration() {
        ServletRegistrationBean<CXFServlet> registration = new ServletRegistrationBean<>(new CXFServlet(), "/services/*");
        registration.addInitParameter("hide-service-list-page", "true");
        return registration;
    }
}
