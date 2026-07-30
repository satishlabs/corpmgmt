/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services;

import java.util.List;
import java.util.Map;

import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.resources.KnConstants.INTERFACE_TYPE;
import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonGroupProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnJsonModifyGroupProfileInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupProfileDetailsResponse;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp.KnJsonGroupProfileListResponse;

public interface ICorpGroupProfileMgmtService {
	
	public KnStatusInfo createGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headersMap, String corpId, KnJsonGroupProfileInfo grpProfileInfo,KnInContextIdInfo inContextIdInfo);
	public KnJsonGroupProfileListResponse getGroupProfileList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headersMap, String corpId, String startIndex, String fetchSize,KnInContextIdInfo inContextIdInfo);
	public KnJsonGroupProfileDetailsResponse getGroupProfileDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headersMap, String corpId, String grpProfileId, String grpProfileName,KnInContextIdInfo inContextIdInfo);

	/**
	 *
	 * @param txnInfo
	 * @param authInfo
	 * @param headersMap
	 * @param inContextIdInfo
	 * @param corpId
	 * @param groupNameList
	 * @param grpProfileId
	 * @param grpProfileName
	 * @param corpRest
	 * @return
	 */
	KnStatusInfo createBulkGroups(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap,
								  KnInContextIdInfo inContextIdInfo, String corpId, List<String> groupNameList,
								  String grpProfileId, String grpProfileName, KnConstants.INTERFACE_TYPE corpRest);

	/**
	 * Service implementation for create corp group with profile API.
	 * @param txnInfo
	 * @param authInfo
	 * @param headersMap
	 * @param corpId
	 * @param groupName
	 * @param contactListInfo
	 * @param stringArrayInfo
	 * @param inContextIdInfo
	 * @param contactListInfo1
	 * @param corpRest
	 * @return
	 */
	KnStatusInfo createGroupWithProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap,
										String corpId, String groupName, KnContactList contactListInfo, KnStringArray stringArrayInfo,
										KnInContextIdInfo inContextIdInfo, KnContactList contactListInfo1, INTERFACE_TYPE corpRest,
										String grpProfileName, String grpProfileId, String grpShared,
										List<com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonGrpSharedCorpInfo> grpSharedCopList);

	ICorpResponseDTO getProfileGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
												Map<String, String> headersMap, KnInContextIdInfo inContextIdInfo , String corpId, String grpProfileId,
												String grpProfileName, String startIndex, String fetchSize, INTERFACE_TYPE intfType);

	ICorpResponseDTO searchgroupprofile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap,
													  KnInContextIdInfo inContextIdInfo, String corpId, String startIndex, String fetchSize,
													  String grpProfileName, String grpProfileType, INTERFACE_TYPE corpRest);
	
	public KnStatusInfo modifyGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
			Map<String, String> headersMap, String corpId, KnJsonModifyGroupProfileInfo grpProfileInfo,
			KnInContextIdInfo inContextIdInfo);

    KnStatusInfo deleteBulkGroups(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap,
								  KnInContextIdInfo inContextIdInfo, String corpId, List<String> groupIdList, String grpProfileID,
								  String grpProfileName, INTERFACE_TYPE corpRest);

	KnStatusInfo deleteGroupProfile(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, KnInContextIdInfo inContextIdInfo,
									String corpId, String grpProfileID,String grpProfileName, INTERFACE_TYPE corpRest);
}
