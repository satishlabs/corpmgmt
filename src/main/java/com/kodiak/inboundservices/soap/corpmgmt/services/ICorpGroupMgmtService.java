/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  ICorpGroupMgmtService.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        29-12-2010      7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.services;

import com.kodiak.common.resources.KnConstants;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyGroupDetailsRequest;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyGroupPropertyDetailsRequest;

import java.util.List;
import java.util.Map;

public interface ICorpGroupMgmtService {

    public ICorpResponseDTO createGroup(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String groupName,
                                        KnContactList groupMembers, KnStringArray sublistIds, KnInContextIdInfo inContextIdInfo,
                                        String groupType, KnContactList sublistMemberProperties, String contactPairing,
                                        String overrideDND, String avatar, String hangTimeOut, String emergOverrideDND,
                                        String emergHangTimeAddOn, String emergAutoFloorTimer, String OSMListId, String mcxGrpInd, String grpShared,
                                        List<KnJsonGrpSharedCorpInfo> grpSharedCopList,List<String> ownerIdList,String isPreConfigGroup,String ugwInterop ,
                                        String authorizedLargeTG, String videoPermission, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getGroupList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                         KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType, String fetchSize, String nextToken);

    public ICorpResponseDTO getSubscriberGroupList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                   String subscriberMdn, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType,
                                                   String fetchSize, String nextToken);

    public ICorpResponseDTO getGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String groupId,
                                            KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubscSpecificGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                         String subscriberMdn, String groupId, KnInContextIdInfo inContextIdInfo,
                                                         KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo modifyGroupDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                           String groupId, String newGroupName, KnContactList addedGroupMembers,
                                           KnStringArray removedMemberMdns, KnStringArray addedSublistIds,
                                           KnStringArray removedSublistIds, KnContactList modifiedMembers,
                                           String contactPairing, KnInContextIdInfo inContextIdInfo, String overrideDND,
                                           String avatar, String hangTimeOut, String emergOverrideDND, String emergHangTimeAddOn,
                                           String emergAutoFloorTimer, String OSMListId, String grpShared, List<KnJsonGrpSharedCorpInfo> grpSharedCopList,
                                           List<String> addedOwnerIdList,List<String> removedOwnerIdList,String isPreConfigGroup,String ugwInterop,String authorizedLargeTG, String videoPermission,
                                           KnConstants.INTERFACE_TYPE intfType, KnJsonModifyGroupDetailsRequest modifyGroupDetailsRequest);

    public KnStatusInfo deleteGroup(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String groupId,
                                    String contactPairing, KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubsGroupDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                String subscriberMdn, String groupId, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubsGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String subscriberMdn,
                                             KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo modifySubscriberScanList(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                                 String subscriberMdn, KnCampGroupList addedScanGroupList, KnCampGroupList modifiedScanGroupList,
                                                 KnStringArray removedScanGroupList, String mode, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubscriberScanList(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId, String mdn,
                                                  KnConstants.INTERFACE_TYPE intfType, KnInContextIdInfo inContextIdInfo);

    public ICorpResponseDTO getPoCLinkedGroupList(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                                  String eTag, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo modifySubscriberTGList(KnTransactionInfo txnInfo, KnAuthInfo authMap, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                               String subscriberMdn, KnAddlTalkGroupList addedAddlTalkGroupList,
                                               KnAddlTalkGroupList modifedAddlTalkGroupList, KnStringArray removedGroupIds,
                                               KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubscriberTGList(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                                String subscriberMdn, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo deleteTGList(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                     String subscriberMdn, KnConstants.INTERFACE_TYPE intfType);
    
    public KnStatusInfo modifyGroupsUGWConfig(KnTransactionInfo txnInfo, KnAuthInfo authInfo
    		,KnInContextIdInfo inContextIdInfo, Map<String, String> headerMap, String corpId,String GroupId,String UgwConfig);

    public ICorpResponseDTO getGroupsUGWConfigDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId, String groupId,
                                                      KnInContextIdInfo inContextIdInfo, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO modifyBulkGroupProperties(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,KnInContextIdInfo inContextIdInfo,KnConstants.INTERFACE_TYPE intfType, KnJsonModifyGroupPropertyDetailsRequest modifyGroupDetailsRequest) ;
}
