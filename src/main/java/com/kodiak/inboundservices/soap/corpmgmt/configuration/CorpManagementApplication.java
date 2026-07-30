/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.configuration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.kodiak.microservices.platform.logger.KnLogger;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;

@SpringBootApplication
@OpenAPIDefinition
public class CorpManagementApplication {
    private static final KnLogger  knLogger = KnLogger.getLogger(CorpManagementApplication.class);
    public static void main(String[] args) {
        SpringApplication.run(CorpManagementApplication.class, args);
    }
}
