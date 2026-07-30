/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnLicenseSubsList.java
 * Subsystem:  PoC
 * <p/>
 * Name                     Date         Release
 * -------------------- ------------ -------------------------------------
 * Shaik Mahaaboob Basha     Sep 30, 2014      7.10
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
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans;



import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.Arrays;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "licenseSubsList", propOrder = {"licenSubsProfile"})
public class KnLicenseSubsList {

    @XmlElement(name = "licenSubsProfile", required = false)
    private KnLicenSubsProfile[] licenSubsProfile;


    public KnLicenSubsProfile[] getLicenSubsProfile() {
        return licenSubsProfile;
    }

    public void setLicenSubsProfile(KnLicenSubsProfile[] licenSubsProfile) {
        if(licenSubsProfile !=null) {
            this.licenSubsProfile = Arrays.copyOf(licenSubsProfile, licenSubsProfile.length);
        }
    }


}