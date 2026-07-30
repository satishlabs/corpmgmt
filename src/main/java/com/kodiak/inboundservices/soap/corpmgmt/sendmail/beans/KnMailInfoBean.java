/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnMailInfoBean.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      5/19/12      7.2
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
package com.kodiak.inboundservices.soap.corpmgmt.sendmail.beans;

import java.util.Collection;

/**
 * This is the parent bean for constructing the mail response xml.
 * It contains all the nested mail data w.r.t. the mail response.
 */
public class KnMailInfoBean {

    private KnHeader header;
    private KnAccount account;
    private KnEmail email;
    private Collection<KnCampaignParamValue> campaignParamValues;
    private String campaignName;
    private KnMarketInfo marketInfo;
    private String system;
    private String schemaLocation;

    public KnHeader getHeader() {
        return header;
    }

    public void setHeader(KnHeader header) {
        this.header = header;
    }

    public KnAccount getAccount() {
        return account;
    }

    public void setAccount(KnAccount account) {
        this.account = account;
    }

    public Collection<KnCampaignParamValue> getCampaignParamValues() {
        return campaignParamValues;
    }

    public void setCampaignParamValues(Collection<KnCampaignParamValue> campaignParamValues) {
        this.campaignParamValues = campaignParamValues;
    }

    public String getCampaignName() {
        return campaignName;
    }

    public void setCampaignName(String campaignName) {
        this.campaignName = campaignName;
    }

    public KnMarketInfo getMarketInfo() {
        return marketInfo;
    }

    public void setMarketInfo(KnMarketInfo marketInfo) {
        this.marketInfo = marketInfo;
    }

    public String getSystem() {
        return system;
    }

    public void setSystem(String system) {
        this.system = system;
    }

    public KnEmail getEmail() {
        return email;
    }

    public void setEmail(KnEmail email) {
        this.email = email;
    }

    public String getSchemaLocation() {
        return schemaLocation;
    }

    public void setSchemaLocation(String schemaLocation) {
        this.schemaLocation = schemaLocation;
    }
}