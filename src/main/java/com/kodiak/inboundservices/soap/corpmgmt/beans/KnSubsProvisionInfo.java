/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * Created by IntelliJ IDEA.
 * File name:   KnSubsProvisionInfo.java
 * Subsystem:   POC SOAP Wrapper Module
 * <p/>
 * Name                  Date            Release
 * -----------------    -----------      -------
 * Ravi Shanker .P       Nov 26, 2010     7.0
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
 */
package com.kodiak.inboundservices.soap.corpmgmt.beans;


import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.common.resources.KnGDPRTemplate;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "subsProvisionInfo", propOrder = {"mobileInfo", "networkName", "accountId", "subscriptionType",
        "affiliateId", "payType", "roamingType", "pairingInd", "eMailAddress", "subsClientType", "corporateName"})

public class KnSubsProvisionInfo {

    @XmlElement(required = true, name = "mobileInfo")
    private KnMobileInfo mobileInfo;

    @XmlElement(name = "networkName")
    private String networkName;

    @XmlElement(name = "accountId")
    private String accountId;

    @XmlElement(name = "subscriptionType")
    private String subscriptionType;

    @XmlElement(name = "affiliateId")
    private String affiliateId;

    @XmlElement(name = "payType")
    private String payType;

    @XmlElement(name = "roamingType")
    private KnRoamingTypes roamingType;

    @XmlElement(name = "pairingInd")
    private String pairingInd;

    @XmlElement(name = "eMailAddress")
    private String eMailAddress;

    @XmlElement(name = "subsClientType")
    private String subsClientType;

     @XmlElement(name = "corporateName")
    private String corporateName;
       /**
     * Setter method for KnMobileInfo Object
     *
     * @return KnMobieInfo Object
     */
    public KnMobileInfo getMobileInfo() {
        return mobileInfo;
    }

    /**
     * getter method for KnMobileInfo Object
     *
     * @param mobileInfo KnMobileInfo Object
     */
    public void setMobileInfo(KnMobileInfo mobileInfo) {
        this.mobileInfo = mobileInfo;
    }

    /**
     * getter method for Display Name
     *
     * @return String
     */
    public String getNetworkName() {
        return networkName;
    }

    /**
     * setter method for Display name
     *
     * @param networkName of type String
     */
    public void setNetworkName(String networkName) {
        this.networkName = networkName;
    }

    /**
     * Getter method for Account Id
     *
     * @return String
     */
    public String getAccountId() {
        return accountId;
    }

    /**
     * setter method for Account Id
     *
     * @param accountId of type String
     */
    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    /**
     * getter method for subscription Type
     *
     * @return String
     */
    public String getSubscriptionType() {
        return subscriptionType;
    }

    /**
     * setter method for Subscription Type
     *
     * @param subscriptionType a String
     */
    public void setSubscriptionType(String subscriptionType) {
        this.subscriptionType = subscriptionType;
    }

    /**
     * getter method for Affiliate ID
     *
     * @return String
     */
    public String getAffiliateId() {
        return affiliateId;
    }

    /**
     * setter method for affiliate Id
     *
     * @param affiliateId String
     */
    public void setAffiliateId(String affiliateId) {
        this.affiliateId = affiliateId;
    }

    /**
     * getter method for Pay Type
     *
     * @return String
     */
    public String getPayType() {
        return payType;
    }

    /**
     * setter method for Pay Type
     *
     * @param payType String
     */
    public void setPayType(String payType) {
        this.payType = payType;
    }

    /**
     * getter method for roaming Type
     *
     * @return String
     */
    public KnRoamingTypes getRoamingType() {
        return roamingType;
    }

    /**
     * setter method for Roaming Type
     *
     * @param roamingType String
     */
    public void setRoamingType(KnRoamingTypes roamingType) {
        this.roamingType = roamingType;
    }

     /**
     * getter method for Pairing Indicator
     *
     * @return String
     */
    public String getPairingInd() {
        return pairingInd;
    }

     /**
     * setter method for Pairing Indicator
     *
     * @param pairingInd  String
     */
    public void setPairingInd(String pairingInd) {
        this.pairingInd = pairingInd;
    }

     /**
     * getter method for Email
     *
     * @return String
     */
    public String getEMailAddress() {
        return eMailAddress;
    }

     /**
     * setter method for Email
     *
     * @param eMailAddress  String
     */
    public void setEMailAddress(String eMailAddress) {
        this.eMailAddress = eMailAddress;
    }

     /**
     * getter method for Subscriber Client Type
     *
     * @return String
     */
    public String getSubsClientType() {
        return subsClientType;
    }

     /**
     * setter method for Subscriber Client Type
     *
     * @param subsClientType  String
     */
    public void setSubsClientType(String subsClientType) {
        this.subsClientType = subsClientType;
    }


    public String getCorporateName() {
        return corporateName;
    }

    public void setCorporateName(String corporateName) {
        this.corporateName = corporateName;
    }

    public String toString() {
        StringBuffer strBuffer = new StringBuffer();

        strBuffer.append(" MobileInfo - ").append(mobileInfo)
                .append(", Display_Name - ").append(KnGDPRTemplate.name(networkName))
                .append(", Account_ID - ").append(accountId)
                .append(", Subscription_Type - ").append(subscriptionType)
                .append(", Affiliate_ID").append(affiliateId)
                .append(", Pay_Type - ").append(payType)
                .append(", Roaming_Type - ").append(roamingType)
                .append(", Pairing_Indicator - ").append(pairingInd)
                .append(", eMail_Address - ").append(KnGDPRTemplate.email(eMailAddress))
                .append(", Subscriber_Client_Type - ").append(subsClientType)
                .append(", Ccorporate_Name - ").append(corporateName);

        return strBuffer.toString();
    }
}
