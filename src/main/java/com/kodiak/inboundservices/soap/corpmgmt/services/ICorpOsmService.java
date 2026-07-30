/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.services;

import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpHeaders;

import com.kodiak.inboundservices.soap.corpmgmt.beans.ICorpResponseDTO;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnOSMGroupMap;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnOSMInfoDTO;

public interface ICorpOsmService {
    /**
     * This method creates OSM list
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param OSMListName
     * @param addedOSMMsgList
     * @param isDefault
     * @return KnStatusInfo
     */
    public KnStatusInfo createOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                      String corpId, String OSMListName, Set<KnOSMInfoDTO> addedOSMMsgList, String isDefault);

    /**
     * This method updates or modifies OSM list.
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param OSMListId
     * @param OSMListName
     * @param isDefault
     * @param addedOSMMsgList
     * @param modifiedOSMMsgList
     * @param removedOSMMsgList
     * @return KnStatusInfo
     */
    public KnStatusInfo updateOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                      String corpId, String OSMListId, String OSMListName, String isDefault, Set<KnOSMInfoDTO> addedOSMMsgList,
                                      Set<KnOSMInfoDTO> modifiedOSMMsgList, Set<KnOSMInfoDTO> removedOSMMsgList);

    /**
     * This method delets OSM list provided.
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param OSMListId
     * @return KnStatusInfo
     */
    public KnStatusInfo deleteOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo,
                                      String corpId, String OSMListId);

    /**
     * This method gets the OSM list for the provided list id.
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @return ICorpResponseDTO
     */
    public ICorpResponseDTO getOSMList(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                       KnInContextIdInfo inContextIdInfo, String corpId);

    /**
     * This method returns the List of group is by osmListId and corpId.
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param OSMListIds
     * @return ICorpResponseDTO
     */
    public ICorpResponseDTO getOSMGroupList(KnTransactionInfo txnInfo, KnAuthInfo authInfo,
                                            Map<String, String> headerMap, KnInContextIdInfo inContextIdInfo, String corpId, KnStringArray OSMListIds);

    /**
     * This method gets the OSM list details.
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param OSMListId
     * @return ICorpResponseDTO
     */
    public ICorpResponseDTO getOSMListDetails(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                              KnInContextIdInfo inContextIdInfo, String corpId, String OSMListId);

    /**
     * This method assignes bulk osmListId's to Groups in corporate.
     *
     * @param txnInfo
     * @param authInfo
     * @param inContextIdInfo
     * @param corpId
     * @param OSMIdInfoList
     * @return KnStatusInfo
     */
    public KnStatusInfo assignOSMIdToGroup(KnTransactionInfo txnInfo, KnAuthInfo authInfo, Map<String, String> headerMap,
                                           KnInContextIdInfo inContextIdInfo, String corpId, KnOSMGroupMap OSMIdMap);
}
