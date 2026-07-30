/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.activity.authz;

import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CorpHierarchyRequest;
import com.kodiak.inboundservices.soap.corpmgmt.temporal.model.CreateHierarchyXdmResponse;
import com.kodiak.inboundservices.soap.corpmgmt.util.beans.KnAuthSdkResp;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

import java.util.List;

/**
 * Activity interface for AuthZ (Authorization) operations.
 *
 * Handles authorization checks and updates for corporate hierarchy operations.
 */
@ActivityInterface
public interface AuthzActivity {

    /**
     * Process authorization for hierarchy operation.
     * Returns a {@link KnAuthSdkResp} whose {@code entityRespObjList} carries the
     * per-entity success/failure status so the workflow can segregate MDNs into
     * authzSuccessMdns and authzFailedMdns lists.
     *
     * @param request        The hierarchy request
     * @param successfulMdns List of MDNs that successfully completed XDM processing
     * @return {@link KnAuthSdkResp} with overall status code and per-entity results
     */
    @ActivityMethod
    KnAuthSdkResp processAuthorization(CorpHierarchyRequest request, List<String> successfulMdns);

    /**
     * Notify the AuthZ server about a newly created hierarchy structure.
     *
     * <p>After the XDM create-hierarchy call succeeds, this activity registers the
     * new hierarchy nodes in the AuthZ server so that permission records are
     * established correctly.</p>
     *
     * @param request     The hierarchy request containing corpId, txnInfo and idDetailsList
     * @param xdmResponse
     * @return true if authorization update succeeded, false otherwise
     */
    @ActivityMethod
    boolean processAuthorizationForCreateHierarchy(CorpHierarchyRequest request, CreateHierarchyXdmResponse xdmResponse);

    /**
     * STEP 2: AUTHZ DELETE - delete entity list in AuthZ (e.g. removedHierarchy ids).
     * If AuthZ fails, caller treats as stale entry only (no functional impact).
     *
     * @param corpId         corporate id
     * @param entityIdList   list of hierarchy/entity ids to delete (e.g. removedHierarchy)
     * @param applicationId  from transaction info
     * @param transactionId  from transaction info
     * @return true if delete was successful, false otherwise
     */
    @ActivityMethod
    boolean deleteEntityListForHierarchy(String corpId, List<String> entityIdList, String applicationId, String transactionId);
}
