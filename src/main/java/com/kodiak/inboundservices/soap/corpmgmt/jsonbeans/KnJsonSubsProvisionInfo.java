/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonSubsProvisionInfo.java
 * Subsystem:  PoC
 * <p>
 * Name                         Date                     Release
 * --------------------     ----------------        ------------------
 * Saurabh Kumar             Oct 05, 2017                8.3+
 * <p>
 * <p>
 * KODIAK, 9th Floor, 'MFar Manyata Tech Park'
 * Greenheart Phase IV, Nagawara
 * Bangalore - 560 045
 * www.kodiakptt.com
 * All Rights Reserved.
 * <p>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */

package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.kodiak.common.resources.KnGDPRTemplate;
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonSubsProvisionInfo {

    @JsonProperty(value = "mobileInfo", required = true)
    @Schema(description = "mobileInfo", required = true)
    private KnJsonMobileInfo mobileInfo;

    @JsonProperty(value = "networkName")
    @Schema(description = "Display name for the user")
    private String networkName;

    @JsonProperty(value = "accountId")
    @Schema(description = "Value to uniquely identify the account")
    private String accountId;

    @JsonProperty(value = "subscriptionType", required = true)
    @Schema(description = "Format: Numeric; \n" +
            "Subscription type\n" +
            "0=Public\n" +
            "1=Corporate\n" +
            "2=CorporateAndPublic\n", required = true)
    private String subscriptionType;

    @JsonProperty(value = "affiliateId")
    @Schema(description = "Format: Alpha-Numeric; \n" +
            "Indicates the entity sending the request")
    private String affiliateId;

    @JsonProperty(value = "payType", defaultValue = "0")
    @Schema(description = "Format: Numeric; \n" +
            "Following pay types are supported \n" +
            "0 – Postpaid\n" +
            "1 – Prepaid\n")
    private String payType;

    @JsonProperty(value = "roamingType")
    @Schema(description = "Format: Numeric; \n" +
            "Pre-configured system values for roaming profiles should be used with this parameter.  \n" +
            "List of Pre-configured values are out of scope for this document\n")
    private KnJsonRoamingTypes roamingType;

    @JsonProperty(value = "pairingInd",defaultValue = "false")
    @Schema(description = "Format: Boolean; \n" +
            "When this indicator is set to true the server will pair all the contacts having the same accountId. " +
            "This parameter cannot be used in modify subscriber api")
    private String pairingInd;

    @JsonProperty("eMailAddress")
    @Schema(description = "Format: Alpha-Numeric; \n" +
            "Email Address of the Subscriber.\n" +
            "\n" +
            "Email string SHALL comply with following regular expression " +
            "([\\.a-zA-Z0-9_\\-+])+@([a-zA-Z0-9_\\-+])+(([a-zA-Z0-9_\\-+])*\\.([a-zA-Z0-9_\\-+])+)+ \n")
    private String eMailAddress;

    @JsonProperty(value = "subsClientType")
    @Schema(description = "Format: Numeric; \n" +
            "Client Type of the Subscriber.\n" +
            "Supported Types are:\n" +
            "1 – Handset client\n" +
            "2 – Desktop client\n" +
            "3 – Dispatcher client\n" +
            "4 – PoC donor radio\n" +
            "5 – Wi-Fi Only client\n" +
            "6 – 3rd Party PoC Client\n" +
            "7 – SU MDN\n" +
            "8 - SG MDN\n" +
            "10 – Cross Carrier\n" +
            "11 – PDV\n" +
            "12– 3rd Party Dispatcher Client\n" +
            "13 – Mobile API Client\n" +
            "14 - PTT Radio Handset Client \n" +
            "15-  PTT Radio Cross Carrier Client \n" +
            "16-  PTT Radio Wifi Only Client. \n" +
            "17- LMR Patch Client\n")
    private String subsClientType;

    @JsonProperty(value = "corporateName")
    @Schema(description = "Format: Alpha-Numeric; \n" +
             "Corporate Name:\n" )
    private String corporateName;

    @JsonProperty(value = "extGatewayId")
    @Schema(description = "Format: Alpha-Numeric; \n" +
            "extGatewayId:\n" +
            "Applicable for corporate and Corporate&Public Subscribers\n")
    private String extGatewayId;
       /**
     * Setter method for KnMobileInfo Object
     *
     * @return KnMobieInfo Object
     */
    public KnJsonMobileInfo getMobileInfo() {
        return mobileInfo;
    }

    /**
     * getter method for KnMobileInfo Object
     *
     * @param mobileInfo KnMobileInfo Object
     */
    public void setMobileInfo(KnJsonMobileInfo mobileInfo) {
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
    public KnJsonRoamingTypes getRoamingType() {
        return roamingType;
    }

    /**
     * setter method for Roaming Type
     *
     * @param roamingType String
     */
    public void setRoamingType(KnJsonRoamingTypes roamingType) {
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
     @JsonProperty("eMailAddress")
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

    public String getExtGatewayId() {
        return extGatewayId;
    }

    public void setExtGatewayId(String extGatewayId) {
        this.extGatewayId = extGatewayId;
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
                .append(", Ccorporate_Name - ").append(corporateName)
                .append(", Ext_Gateway_Id - ").append(extGatewayId);

        return strBuffer.toString();
    }
}
