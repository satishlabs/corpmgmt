/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services;

import com.kodiak.inboundservices.soap.corpmgmt.beans.*;
import com.kodiak.common.resources.KnConstants;
import com.kodiak.common.commdto.common.KnJsonClientSettings;

import java.util.List;
import java.util.Map;

/**
 * Created by schandra on 08-11-2016.
 */
public interface ICorpSubsMgmtService {

    public ICorpResponseDTO getActivationCode(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String
            corpId, KnInContextIdInfo inContextIdInfo, KnStringArray mdnList, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getSubscriberDetails(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                                 String userId, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo switchConvergedClient(KnTransactionInfo txnInfo, KnAuthInfo auth, Map<String, String> headerMap, String corpId, KnInContextIdInfo inContextIdInfo,
                                              KnSwitchSubsDetails subsDetails, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo updateCorpSubscriber(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String
            corpId, KnInContextIdInfo inContextIdInfo, String mdn, KnSubsProperty subsProperty, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo setSubscrClientSettings(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String
            corpId, KnInContextIdInfo inContextIdInfo, List<String> mdnList, KnJsonClientSettings clientSettings, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getCorpSubsUserProfile(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String
            corpId, KnInContextIdInfo inContextIdInfo, String subscriberMdn, String userId, String aliasMdn, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo resetCorpSubsUserPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String
            corpId, KnInContextIdInfo inContextIdInfo, String appId, String userId, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo resendCorpSubsVerificationEmail(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String
            corpId, KnInContextIdInfo inContextIdInfo, String appId, String userId, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo forceSync(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String
            corpId, KnInContextIdInfo inContextIdInfo, String mdn, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo setTargetPermissions(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                             KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                             KnTargetMdnPermList targetMdnPermList, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getTargetPermissions(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                 KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getAuthorizedMdnList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                                 KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo setEmergencyAttributes(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                               KnInContextIdInfo inContextIdInfo, String subscriberMdn,
                                               KnSubsEmergencyAttributes subsEmergencyAttributes,
                                               KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getEmergencyAttributes(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                   KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnConstants.INTERFACE_TYPE intfType);

   /* public KnStatusInfo updateSubsAliasEntities(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, String corpId,
                                                KnInContextIdInfo inContextIdInfo, String mdn, KnSubsAliasEntities subsAliasEntities,
                                                KnConstants.INTERFACE_TYPE intfType);*/

    public ICorpResponseDTO generateTempPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                 KnInContextIdInfo inContextIdInfo, String mdn, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo sendTempPassword(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                         KnInContextIdInfo inContextIdInfo, String mdn, String aliasMdn, String tmpPwdMode,
                                         String tmpPwd, String tmpPwdExpiry, KnConstants.INTERFACE_TYPE intfType);

    public ICorpResponseDTO getUserEmergDest(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                             KnInContextIdInfo inContextIdInfo, String emergDestType, String emergDest,
                                             KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo addBulkGroupsToSubscriber(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                  KnInContextIdInfo inContextIdInfo, String toMdn, String fromMdn, KnStringArray groupIds,
                                                  KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo createSubsATGScanList(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                              KnInContextIdInfo inContextIdInfo, String subscriberMdn, KnAddlTalkGroups addlTalkGroups,
                                              String mode, KnConstants.INTERFACE_TYPE intfType);

    public KnStatusInfo updateCorpSubscriberMCSIds(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                   KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                                   String userId, KnMcsIds mcsIds, KnConstants.INTERFACE_TYPE intfType);

    KnStatusInfo sendTrkMaterialMail(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String corpId,
                                     KnInContextIdInfo inContextIdInfo, String subscriberMdn, String aliasMdn,
                                     KnConstants.INTERFACE_TYPE corpRest);

    public ICorpResponseDTO getSubscrClientSettings(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headersMap, String corpId, KnInContextIdInfo inContextIdInfo, String mdn, KnConstants.INTERFACE_TYPE corpRest);

    public KnStatusInfo cloneContactsGroupsAndFeatures(KnTransactionInfo transactionInfo, KnAuthInfo authInfo, Map<String, String> headerMap, String corpId,
                                                       KnInContextIdInfo inContextIdInfo, String toMdn, String fromMdn,  String cloningBitset,
                                                       KnConstants.INTERFACE_TYPE intfType);
}
