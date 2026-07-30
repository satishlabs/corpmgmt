/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p>
 * File name:  KnJsonMailInfo.java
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
import io.swagger.v3.oas.annotations.media.Schema;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class KnJsonMailInfo {
    @JsonProperty(value = "to")
    @Schema(description = "Format: Multiple E-mails; \n" +
            "The to field of the Mail. This may be a list of comma separated email ids")
    private String to;
    @JsonProperty(value = "cc")
    @Schema(description = "Format: Multiple E-mails; \n" +
            "The cc field of the Mail. This may be a list of comma separated email ids")
    private String cc;
    @JsonProperty(value = "bcc")
    @Schema(description = "Format: Multiple E-mails; \n" +
            "The bcc field of the Mail. This may be a list of comma separated email ids")
    private String bcc;
    @JsonProperty(value = "from")
    @Schema(description = "Format: E-mail; \n" +
            "The from field of the Mail")
    private String from;
    @JsonProperty(value = "subject")
    @Schema(description = "The Subject of the Mail")
    private String subject;
    @JsonProperty(value = "body")
    @Schema(description = "The body of the Mail along with HTML formatting")
    private String body;

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getCc() {
        return cc;
    }

    public void setCc(String cc) {
        this.cc = cc;
    }

    public String getBcc() {
        return bcc;
    }

    public void setBcc(String bcc) {
        this.bcc = bcc;
    }
}
