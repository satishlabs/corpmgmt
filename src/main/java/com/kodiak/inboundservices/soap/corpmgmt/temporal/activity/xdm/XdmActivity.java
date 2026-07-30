/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.xdm;

import com.kodiak.common.commdto.request.KnXDMAllocateSubscriberRequestDto;
import com.kodiak.common.commdto.request.KnXDMUnAllocateSubscriberRequestDto;
import com.kodiak.common.commdto.response.KnXDMCorpRespDTO;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CreateHierarchyXdmResponse;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

import java.util.List;

/**
 * Activity interface for XDM (External Data Management) operations.
 *
 * Handles corporate hierarchy subscriber allocation, unallocation, and delete hierarchy via XDM.
 */
@ActivityInterface
public interface XdmActivity {

    /**
     * Allocate subscribers to corporate hierarchy via XDM.
     *
     * @param request XDM allocate request with hierarchy and subscriber details
     * @return XDM response with status and results
     */
    @ActivityMethod
    KnXDMCorpRespDTO allocateSubscribers(KnXDMAllocateSubscriberRequestDto request);

    /**
     * Unallocate subscribers from corporate hierarchy via XDM.
     *
     * @param request XDM unallocate request with hierarchy and subscriber details
     * @return XDM response with status and results
     */
    @ActivityMethod
    KnXDMCorpRespDTO unAllocateSubscribers(KnXDMUnAllocateSubscriberRequestDto request);

    /**
     * Create hierarchy structure via XDM.
     *
     * @param request The hierarchy request containing corpId, txnInfo and idDetailsList
     * @return CreateHierarchyXdmResponse containing XDM response status and details
     */
    @ActivityMethod
    CreateHierarchyXdmResponse createHierarchyInXdm(CorpHierarchyRequest request);

    /**
     * Modify hierarchy structure via XDM.
     *
     * @param request The hierarchy request containing corpId, txnInfo and modifyHierarchyRequest
     * @return XDM response with status and results
     */
    @ActivityMethod
    KnXDMCorpRespDTO modifyHierarchyInXdm(CorpHierarchyRequest request);

    /**
     * Delete hierarchy via XDM.
     *
     * @param corpId           Corporate ID
     * @param removedHierarchy List of hierarchy IDs (e.g. ULIDs) to remove
     * @return XDM response with status and results
     */
    @ActivityMethod
    KnXDMCorpRespDTO deleteHierarchy(String corpId, List<String> removedHierarchy);
}

