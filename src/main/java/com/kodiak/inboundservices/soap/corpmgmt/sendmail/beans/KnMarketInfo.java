/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnMarketInfo.java
 * Subsystem:  PoC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Upananda Singha      5/22/12      7.2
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


public class KnMarketInfo {

    private String billingMarket;
    private String billingSubMarket;
    private String localMarket;

    public String getBillingMarket() {
        return billingMarket;
    }

    public void setBillingMarket(String billingMarket) {
        this.billingMarket = billingMarket;
    }

    public String getBillingSubMarket() {
        return billingSubMarket;
    }

    public void setBillingSubMarket(String billingSubMarket) {
        this.billingSubMarket = billingSubMarket;
    }

    public String getLocalMarket() {
        return localMarket;
    }

    public void setLocalMarket(String localMarket) {
        this.localMarket = localMarket;
    }

     @Override
    public String toString() {

        StringBuffer sb = new StringBuffer(100);
        sb.append("billingMarket - ").append(billingMarket)
                .append(", billingSubMarket - ").append(billingSubMarket)
                .append(", localMarket - ").append(localMarket);
        return sb.toString();
    }
}
