/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.common.resources.KnGDPRTemplate;


public class KnDocChangeListDTO {

    private String mdn;
    private String docUri;
    private String newEtag;
    private String previousEtag;
    private String exists;

    public KnDocChangeListDTO(){

    }

    public KnDocChangeListDTO(String mdn, String docUri, String newEtag, String previousEtag, String exists) {
        this.mdn = mdn;
        this.docUri = docUri;
        this.newEtag = newEtag;
        this.previousEtag = previousEtag;
        this.exists = exists;
    }

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getDocUri() {
        return docUri;
    }

    public void setDocUri(String docUri) {
        this.docUri = docUri;
    }

    public String getNewEtag() {
        return newEtag;
    }

    public void setNewEtag(String newEtag) {
        this.newEtag = newEtag;
    }

    public String getPreviousEtag() {
        return previousEtag;
    }

    public void setPreviousEtag(String previousEtag) {
        this.previousEtag = previousEtag;
    }

    public String getExists() {
        return exists;
    }

    public void setExists(String exists) {
        this.exists = exists;
    }

    @Override
    public String toString() {
        return "KnDocChangeList{" +
                "mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                ", docUri='" + docUri + '\'' +
                ", newEtag='" + newEtag + '\'' +
                ", previousEtag='" + previousEtag + '\'' +
                ", exists='" + exists + '\'' +
                '}';
    }
}
