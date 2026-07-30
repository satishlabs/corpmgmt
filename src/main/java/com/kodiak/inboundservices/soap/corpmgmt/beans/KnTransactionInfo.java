/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnTransactionInfo.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      Dec 28, 2010      7.0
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
package com.kodiak.inboundservices.soap.corpmgmt.beans;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TransactionInfo", propOrder = {"appId", "txnId", "versionId", "masterListVersionId"})
public class KnTransactionInfo {

    @XmlElement(name = "applicationId", required = true,namespace ="")
    private String appId;
    @XmlElement(name = "transactionId", required = true,namespace ="")
    private String txnId;
    @XmlElement(name = "versionId", required = false,namespace ="")
    private String versionId;
    @XmlElement(name = "masterListVersionId", required = false,namespace ="")
    private String masterListVersionId;

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getTxnId() {
        return txnId;
    }

    public void setTxnId(String txnId) {
        this.txnId = txnId;
    }

    public String getVersionId() {
        return versionId;
    }

    public void setVersionId(String versionId) {
        this.versionId = versionId;
    }

    public String getMasterListVersionId() {
        return masterListVersionId;
    }

    public void setMasterListVersionId(String masterListVersionId) {
        this.masterListVersionId = masterListVersionId;
    }

	@Override
	public String toString() {
		return "KnTransactionInfo [appId=" + appId + ", txnId=" + txnId + ", versionId=" + versionId
				+ ", masterListVersionId=" + masterListVersionId + "]";
	}
}
