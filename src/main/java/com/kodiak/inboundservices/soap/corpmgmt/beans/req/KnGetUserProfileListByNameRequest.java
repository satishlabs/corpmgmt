/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * 
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;

/**
 * @author mamatha.rr
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "KnGetUserProfileListByNameRequest", propOrder = {"corpId", "userProfileName", "inContextIdInfo",
		"startIndex", "fetchSize", "isCaseSensitiveSearch"})
public class KnGetUserProfileListByNameRequest {

	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;

	@XmlElement(name = "userProfileName", required = true, namespace = "")
	private String userProfileName;

	@XmlElement(name = "inContextIdInfo", required = false, namespace = "")
	private KnInContextIdInfo inContextIdInfo;

	@XmlElement(name = "startIndex", required = false, namespace = "")
	private String startIndex;

	@XmlElement(name = "fetchSize", required = false, namespace = "")
	private String fetchSize;

	@XmlElement(name = "isCaseSensitiveSearch", required = false, namespace = "")
	private String isCaseSensitiveSearch;

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public KnInContextIdInfo getInContextIdInfo() {
		return inContextIdInfo;
	}

	public void setInContextIdInfo(KnInContextIdInfo inContextIdInfo) {
		this.inContextIdInfo = inContextIdInfo;
	}

	public String getStartIndex() {
		return startIndex;
	}

	public void setStartIndex(String startIndex) {
		this.startIndex = startIndex;
	}

	public String getFetchSize() {
		return fetchSize;
	}

	public void setFetchSize(String fetchSize) {
		this.fetchSize = fetchSize;
	}

	public String getUserProfileName() {
		return userProfileName;
	}

	public void setUserProfileName(String userProfileName) {
		this.userProfileName = userProfileName;
	}

	public String getIsCaseSensitiveSearch() {
		return isCaseSensitiveSearch;
	}

	public void setIsCaseSensitiveSearch(String isCaseSensitiveSearch) {
		this.isCaseSensitiveSearch = isCaseSensitiveSearch;
	}
}
