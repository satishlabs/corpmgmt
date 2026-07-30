/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.healthmanager;

import com.kodiak.inboundservices.soap.corpmgmt.util.KnCorpSoapPropConf;
import com.kodiak.microservices.platform.healthmanager.resources.KnHealthServiceUtil;
import com.kodiak.microservices.platform.timesten.KnDbManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class KnHealthServiceController {
    @Autowired
    private KnHealthServiceUtil healthServiceUtil;

    @GetMapping(value = {"/healthcheckstatus", "/healthcheckstatus/"})
    public ResponseEntity<HttpStatus> healthCheck() {
        HttpStatus status = healthServiceUtil.healthCheck();
        if (status.is2xxSuccessful()) {
            if (KnCorpSoapPropConf.getInstance().getcorpSoapGetApiOptimization() == 1) {
                if (!KnDbManager.isTtClusterOperational()) {
                    status = HttpStatus.INTERNAL_SERVER_ERROR;
                }
            }
        }
        return new ResponseEntity<>(status);
    }
}