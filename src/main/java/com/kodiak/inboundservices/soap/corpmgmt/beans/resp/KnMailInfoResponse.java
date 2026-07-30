/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.microservices.platform.mailclient.beans.KnMailInfo;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MailInfoResponse", propOrder = {"firstName", "lastName", "mailInfo"})
public class KnMailInfoResponse extends KnStatusInfo {

    @XmlElement(name = "firstName", required = false)
    private String firstName;
    @XmlElement(name = "lastName", required = false)
    private String lastName;
    @XmlElement(name = "mailInfo", required = false)
    private KnMailInfo mailInfo;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public KnMailInfo getMailInfo() {
        return mailInfo;
    }

    public void setMailInfo(KnMailInfo mailInfo) {
        this.mailInfo = mailInfo;
    }
}
