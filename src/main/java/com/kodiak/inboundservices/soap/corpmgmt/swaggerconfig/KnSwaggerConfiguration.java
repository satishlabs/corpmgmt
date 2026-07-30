/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.swaggerconfig;

/**
 * ************************************************************************
 * <p>
 * File name:  KnSwaggerConfiguration.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 5, 2017                8.3+
 * Jyoti Prakash Behera      May 13, 2022               12.1+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.GroupedOpenApi;


@Configuration
public class KnSwaggerConfiguration {

    @Bean
    public GroupedOpenApi OpenApi() {
        return GroupedOpenApi.builder()
                .group("com.kodiak.inboundservices.soap.corpmgmt.api")
                .pathsToMatch("/RestPoCCorp/**")
                .build();
    }
    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI()
                .info(new Info().title("RestPoCCorp")
                .description("Some custom description of API")
                .license(new License().name("Apache License Version 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")))
                .externalDocs(new ExternalDocumentation()
                .description("Terms of service")
                .url("https://kodiakptt.com"));

    }
}
