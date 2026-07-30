/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.common.resources.KnGDPRTemplate;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class KnMdnDetailsPersistDTO {

    private String mdn;
    private Collection<String> mdnList;
    private Collection<KnCorpSubscriberDTO> externalMdnList;
    private int contactCount;
    private String entityId;
    private String operationType;
    private String profile;
    private Collection<KnCorpSubscriberDTO> addedMdnDTO;
    private List<String> nniSubscrList;
    private boolean grpMdnPresent;
    private List<String> groupMdnList;
    private boolean onlyAddedGroupMember;
    private List<String> tpMdnList;
    private Map<String,Integer> mdnClientTypeMap;

    public Map<String, Integer> getMdnClientTypeMap() {
        return mdnClientTypeMap;
    }

    public void setMdnClientTypeMap(Map<String, Integer> mdnClientTypeMap) {
        this.mdnClientTypeMap = mdnClientTypeMap;
    }

    public List<String> getTpMdnList() {
        return tpMdnList;
    }


    public void setTpMdnList(List<String> tpMdnList) {
        this.tpMdnList = tpMdnList;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getOperationType() {
        return operationType;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getObjectId() {
        return null;
    }

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public Collection<String> getMdnList() {
        return mdnList;
    }

    public void setMdnList(Collection<String> mdnList) {
        this.mdnList = mdnList;
    }

    public Collection<KnCorpSubscriberDTO> getExternalMdnList() {
        return externalMdnList;
    }

    public void setExternalMdnList(Collection<KnCorpSubscriberDTO> externalMdnList) {
        this.externalMdnList = externalMdnList;
    }

    public int getContactCount() {
        return contactCount;
    }

    public void setContactCount(int contactCount) {
        this.contactCount = contactCount;
    }

    public Collection<KnCorpSubscriberDTO> getAddedMdnDTO() {
        return addedMdnDTO;
    }

    public void setAddedMdnDTO(Collection<KnCorpSubscriberDTO> addedMdnDTO) {
        this.addedMdnDTO = addedMdnDTO;
    }

    public List<String> getNniSubscrList() {
        return nniSubscrList;
    }

    public void setNniSubscrList(List<String> nniSubscrList) {
        this.nniSubscrList = nniSubscrList;
    }

    public boolean isGrpMdnPresent() {
        return grpMdnPresent;
    }

    public void setGrpMdnPresent(boolean grpMdnPresent) {
        this.grpMdnPresent = grpMdnPresent;
    }

    public List<String> getGroupMdnList() {
        return groupMdnList;
    }

    public void setGroupMdnList(List<String> groupMdnList) {
        this.groupMdnList = groupMdnList;
    }

    public boolean isOnlyAddedGroupMember() {
        return onlyAddedGroupMember;
    }

    public void setOnlyAddedGroupMember(boolean onlyAddedGroupMember) {
        this.onlyAddedGroupMember = onlyAddedGroupMember;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(200);
        sb.append("groupMdnList - ").append(KnGDPRTemplate.mdnList(groupMdnList));
        //  .append(", persistenceDTO - ").append(persistenceDTO)
        // .append(", Mdn - ").append(KnGDPRTemplate.mdn(mdn))
        //.append(", MdnList - ").append(KnGDPRTemplate.mdnList(mdnList))
        // .append(", ExternalMdnList - ").append(externalMdnList)
        //.append(", ContactCount - ").append(contactCount)
        //.append(", entityId - ").append(entityId)
        // .append(", operationType - ").append(operationType)
        // .append(", profile - ").append(profile)
        //.append(", addedMdnDTO - ").append(addedMdnDTO);
        return sb.toString();
    }

}
