/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnHeader.java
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


public class KnHeader {

    private String txnId;
    private String provCarrier;
    private String timestamp;
    private KnSender sender;
    private String routingCarrier;
    private KnNotification notificationUrl;
    private KnTransactionCode transactionCode;


    public String getTxnId() {
        return txnId;
    }

    public void setTxnId(String txnId) {
        this.txnId = txnId;
    }

    public String getProvCarrier() {
        return provCarrier;
    }

    public void setProvCarrier(String provCarrier) {
        this.provCarrier = provCarrier;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public KnSender getSender() {
        return sender;
    }

    public void setSender(KnSender sender) {
        this.sender = sender;
    }

    public KnTransactionCode getTransactionCode() {
        return transactionCode;
    }

    public void setTransactionCode(KnTransactionCode transactionCode) {
        this.transactionCode = transactionCode;
    }

    public String getRoutingCarrier() {
        return routingCarrier;
    }

    public void setRoutingCarrier(String routingCarrier) {
        this.routingCarrier = routingCarrier;
    }

    public KnNotification getNotificationUrl() {
        return notificationUrl;
    }

    public void setNotificationUrl(KnNotification notificationUrl) {
        this.notificationUrl = notificationUrl;
    }

    @Override
    public String toString() {

        StringBuffer sb = new StringBuffer(300);
        sb.append("Sender - ").append(sender)
                .append(", TransactionCode - ").append(transactionCode)
                .append(", txnId - ").append(txnId)
                .append(", provCarrier - ").append(provCarrier)
                .append(", timestamp - ").append(timestamp)
                .append(", routingCarrier - ").append(routingCarrier)
                .append(", notificationUrl - ").append(notificationUrl);
        return sb.toString();
    }
}
