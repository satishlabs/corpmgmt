/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.catServer;

import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CatServerResponseDTO;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

import java.util.List;

@ActivityInterface
public interface CatServerCallActivity {

    @ActivityMethod
    CatServerResponseDTO processCatServerCallForAllocateSubs(CorpHierarchyRequest request, List<String> successfulMdns);
}
