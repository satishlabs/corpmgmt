/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnCampGroupList;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnInContextIdInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStringArray;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GroupCampingRequest", propOrder = { "corpId", "inContextIdInfo", "subscriberMdn", "addedScanGroupList",
		"modifiedScanGroupList", "removedScanGroupList", "mode"})
public class KnGroupCampingRequest {
	
	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;
	
	@XmlElement(name = "inContextIdInfo", required = false, namespace = "")
	private KnInContextIdInfo inContextIdInfo;
	
	@XmlElement(name = "subscriberMdn", required = true, namespace = "")
	private String subscriberMdn;
	
	@XmlElement(name = "addedScanGroupList", required = false, namespace = "")
	private KnCampGroupList addedScanGroupList;
	
	@XmlElement(name = "modifiedScanGroupList", required = false, namespace = "")
	private KnCampGroupList modifiedScanGroupList;
	
	@XmlElement(name = "removedGroupIds", required = false, namespace = "")
	private KnStringArray removedScanGroupList;
	
	@XmlElement(name = "mode", required = false, namespace = "")
	private String mode;
	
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

	public String getSubscriberMdn() {
		return subscriberMdn;
	}

	public void setSubscriberMdn(String subscriberMdn) {
		this.subscriberMdn = subscriberMdn;
	}

	public KnCampGroupList getAddedScanGroupList() {
		return addedScanGroupList;
	}

	public void setAddedScanGroupList(KnCampGroupList addedScanGroupList) {
		this.addedScanGroupList = addedScanGroupList;
	}

	public KnCampGroupList getModifiedScanGroupList() {
		return modifiedScanGroupList;
	}

	public void setModifiedScanGroupList(KnCampGroupList modifiedScanGroupList) {
		this.modifiedScanGroupList = modifiedScanGroupList;
	}

	public KnStringArray getRemovedScanGroupList() {
		return removedScanGroupList;
	}

	public void setRemovedScanGroupList(KnStringArray removedScanGroupList) {
		this.removedScanGroupList = removedScanGroupList;
	}


	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}
}
