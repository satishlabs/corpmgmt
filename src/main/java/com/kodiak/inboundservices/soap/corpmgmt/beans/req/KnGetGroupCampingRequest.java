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

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SubscriberScanListRequest", propOrder = { "corpId", "subscriberMdn"})
public class KnGetGroupCampingRequest {

	@XmlElement(name = "corpId", required = true, namespace = "")
	private String corpId;

	@XmlElement(name = "subscriberMdn", required = true, namespace = "")
	private String subscriberMdn;

	public String getCorpId() {
		return corpId;
	}

	public void setCorpId(String corpId) {
		this.corpId = corpId;
	}

	public String getSubscriberMdn() {
		return subscriberMdn;
	}

	public void setSubscriberMdn(String subscriberMdn) {
		this.subscriberMdn = subscriberMdn;
	}
}
