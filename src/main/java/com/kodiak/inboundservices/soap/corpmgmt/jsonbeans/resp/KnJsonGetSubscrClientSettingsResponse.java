/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.kodiak.common.commdto.common.KnJsonClientSettings;
import com.kodiak.common.resources.KnGDPRTemplate;
import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonAuthInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;
import io.swagger.v3.oas.annotations.media.Schema;


public class KnJsonGetSubscrClientSettingsResponse  extends KnStatusInfo {
    @JsonProperty(value ="authInfo", required = true)
    @Schema(description = "Authorization Header", required = true)
    private KnJsonAuthInfo authInfo;

    @JsonProperty(value ="transactionInfo", required = true)
    @Schema(description = "Transaction info for API", required = true)
    private KnJsonTransactionInfo transactionInfo;

    @JsonProperty(value = "mdn")
    @Schema(description = "Format: Numeric; \n" +
            "mdn of the Subscriber. MDN is numeric and can have a prefix ‘+’",required = true)
    private String mdn;

    @JsonProperty(value = "clientSettings")
    @Schema(description = "Format: String; \n" +
            "clientSettings . value is String and can have ‘1’ or '2' or '3' )")
    private KnJsonClientSettings clientSettings;

    private String recordingStatus;

    public void KnJsonClientSettings(String recordingStatus){ this.recordingStatus=recordingStatus; }

    public String getRecordingStatus() { return recordingStatus; }

    public void setRecordingStatus(String recordingStatus) { this.recordingStatus = recordingStatus; }

    public String getMdn() { return mdn; }

    public void setMdn(String mdn) { this.mdn = mdn; }

    public KnJsonClientSettings getClientSettings() { return clientSettings; }

    @Override
    public KnJsonAuthInfo getAuthInfo() {
        return authInfo;
    }

    @Override
    public void setAuthInfo(KnJsonAuthInfo authInfo) {
        this.authInfo = authInfo;
    }

    @Override
    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    @Override
    public void setTransactionInfo(KnJsonTransactionInfo transactionInfo) {
        this.transactionInfo = transactionInfo;
    }

    @Override
    public void setSubscrClientSettings(KnJsonClientSettings clientSettings) { this.clientSettings = clientSettings; }

    @Override
    public String toString() {
        return "KnJsonGetClientSettingsRequest{" +
                ", mdn=" + KnGDPRTemplate.mdn(mdn) +
                ", clientSettings='" + clientSettings +
                ", authInfo='" + authInfo +
                ", transactionalInfo='" + transactionInfo+
                '}';
    }
}
