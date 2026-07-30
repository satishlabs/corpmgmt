/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.common.resources.KnGDPRTemplate;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class KnCorpMdnListPersistDTO {

    private String mdn;
    private int corpId;
    private Collection<String> addedMdnList;
    private Collection<String> removedMdnList;
    private Collection<KnCorpSubscriberDTO> addedExternalMdnList;
    private Collection<String> removedExternalMdnList;
    private Set<String> completeMdns;

    private String entityId;
    private String operationType;
    private String profile;

    public KnCorpMdnListPersistDTO() {
        completeMdns = new HashSet<String>();
    }

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
        completeMdns.add(mdn);
    }


    public int getCorpId() {
        return corpId;
    }

    public void setCorpId(int corpId) {
        this.corpId = corpId;
    }

    public Collection<String> getAddedMdnList() {
        return addedMdnList;
    }

    public void setAddedMdnList(Collection<String> addedMdnList) {
        this.addedMdnList = addedMdnList;
        completeMdns.addAll(addedMdnList);
    }

    public Collection<String> getRemovedMdnList() {
        return removedMdnList;
    }

    public void setRemovedMdnList(Collection<String> removedMdnList) {
        this.removedMdnList = removedMdnList;
        completeMdns.addAll(removedMdnList);
    }

    public Collection<String> getMdnList() {
        return completeMdns;
    }

    public Collection<KnCorpSubscriberDTO> getAddedExternalMdnList() {
        return addedExternalMdnList;
    }

    public void setAddedExternalMdnList(Collection<KnCorpSubscriberDTO> addedExternalMdnList) {
        this.addedExternalMdnList = addedExternalMdnList;
    }

    public Collection<String> getRemovedExternalMdnList() {
        return removedExternalMdnList;
    }

    public void setRemovedExternalMdnList(Collection<String> removedExternalMdnList) {
        this.removedExternalMdnList = removedExternalMdnList;
    }

    public Set<String> getCompleteMdns() {
        return completeMdns;
    }

    public void setCompleteMdns(Set<String> completeMdns) {
        this.completeMdns = completeMdns;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getObjectId() {
        return mdn;
    }
    @Override
    public String toString() {
        StringBuffer sb = new StringBuffer(500);
        sb.append(", EntityId - ").append(entityId)
                .append(", OpetrationType - ").append(operationType)
                .append(", Profile - ").append(profile)
                .append(", MDN - ").append(KnGDPRTemplate.mdn(mdn))
                .append(", CorpId - ").append(corpId)
                .append(", AddedMdnList - ").append(KnGDPRTemplate.mdnList(addedMdnList))
                .append(", RemovedMdnList - ").append(KnGDPRTemplate.mdnList(removedMdnList))
                .append(", AddedExtMdnList - ").append(addedExternalMdnList)
                .append(", RemovedExtMdnList - ").append(KnGDPRTemplate.mdnList(removedExternalMdnList));
        return sb.toString();
    }

}
