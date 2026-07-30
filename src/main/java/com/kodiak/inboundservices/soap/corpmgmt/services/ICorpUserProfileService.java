/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonCorpGetAsyncOpStatusRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnModifyUserProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnUserProfileInfo;

public interface ICorpUserProfileService {

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param inContextIdInfo
     * @param corpId
     * @param userProfieInfo
     * @param ownerIdList
     * @return
     */
	public KnStatusInfo createUserProfile(KnTransactionInfo txnInfo,
            KnAuthInfo authInfo, Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
            String corpId, KnUserProfileInfo userProfieInfo, List<String> ownerIdList
            ,String sharingEnabled,List<String> userProfileSharedCorpList);

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param inContextIdInfo
     * @param corpId
     * @param userProfieId
     * @param userProfieInfo
     * @return
     */
    public KnStatusInfo updateUserProfile(KnTransactionInfo txnInfo,
                                          KnAuthInfo authInfo, Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                          String corpId, String userProfieId, KnModifyUserProfileInfo userProfieInfo
                                        ,ArrayList<String> addedOwnerIdList, ArrayList<String> removedOwnerIdList, String sharingEnabled,
                                          ArrayList<String> addedSharedCorpIds , ArrayList<String> removedSharedCorpIds, String videoPermission);

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param inContextIdInfo
     * @param corpId
     * @param userProfieId
     * @return
     */
    public KnStatusInfo deleteUserProfile(KnTransactionInfo txnInfo,
                                          KnAuthInfo authInfo,Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                          String corpId, String userProfieId);
    /**
     * This gets the user profile details
     * 
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param corpId
     * @param profileId
     * @param inContextIdInfo
     * @param intfType
     * @return ICorpResponseDTO
     */
    public ICorpResponseDTO getUserProfileDetails(KnTransactionInfo txnInfo,KnAuthInfo authInfo,Map<String, String> headerMap, String corpId, String profileId,
            KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);
    
    /**
     * This gets the user profile list based on corp id
     * 
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param corpId
     * @param inContextIdInfo
     * @param startIndex
     * @param fetchSize
     * @param intfType
     * @return ICorpResponseDTO
     */
    public ICorpResponseDTO getUserProfileList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
            KnInContextIdInfo inContextIdInfo, String startIndex,String fetchSize,KnConstants.INTERFACE_TYPE intfType);

    /**
     * This gets(searches) the user profile list based on user profile name pattern given in the input.
     *
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param corpId
     * @param userProfileName
     * @param inContextIdInfo
     * @param startIndex
     * @param fetchSize
     * @param intfType
     * @return ICorpResponseDTO
     */
    public ICorpResponseDTO getUserProfileListByName(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String userProfileName,
                                                     KnInContextIdInfo inContextIdInfo, String startIndex, String fetchSize, String isCaseSensitiveSearch, KnConstants.INTERFACE_TYPE intfType);

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param inContextIdInfo
     * @param corpId
     * @param mdn
     * @param isDefaultProfile
     * @param callBackUri
     * @param userProfileId
     * @return
     */
    public KnStatusInfo assignUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                          String corpId,String mdn,String isDefaultProfile,String callBackUri,String userProfileId);

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param inContextIdInfo
     * @param corpId
     * @param mdn
     * @param isDefaultProfile
     * @param callBackUri
     * @param userProfileId
     * @return
     */
    public KnStatusInfo unassignUserProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                            String corpId,String mdn,String isDefaultProfile,String callBackUri,String userProfileId);

    /**
     * This gets the list of UserProfiles associated with a Subscriber
     * 
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param corpId
     * @param mdn
     * @param inContextIdInfo
     * @param intfType
     * @return ICorpResponseDTO
     */
    public ICorpResponseDTO getSubscriberUserProfileList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,String mdn,
            KnInContextIdInfo inContextIdInfo,KnConstants.INTERFACE_TYPE intfType);

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param corpId
     * @param userProfileId
     * @param inContextIdInfo
     * @param intfType
     * @param startIndex
     * @param fetchSize
     * @return
     */
    public ICorpResponseDTO getUserProfileSubscriberList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String userProfileId,
                                                         String startIndex, String fetchSize,KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    /**
     *
     * @param txnInfo
     * @param authInfo
     * @param headerMap
     * @param inContextIdInfo
     * @param corpId
     * @param userProfileId
     * @param mdn
     * @param isDefaultProfile
     * @param intfType
     * @return
     */
    public KnStatusInfo updateDefaultProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo, String corpId,
                                             String userProfileId, String mdn, String isDefaultProfile, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo getAsyncOpStatusRequest(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, KnJsonInContextIdInfo inContextIdInfo, String corpId, KnJsonCorpGetAsyncOpStatusRequest getAsyncOpStatusRequest);
}
