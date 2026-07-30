/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.common.resources.KnGDPRTemplate;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.Map;

public class KnIPCorpActivationDTO {
    private String mdn;
    private String activationCode;
    private String lang;
    private Collection<String> mdnList;

    private String operationType;
    private int clientType;
    private String performer;
    private String entityId;

    private Map<String, Object> customParamMap;

    private Timestamp activationTimestamp;
    private Timestamp expiryTimestamp;
    private String tempPwd;

    public String getMdn() {
        return mdn;
    }

    public void setMdn(String mdn) {
        this.mdn = mdn;
    }

    public String getActivationCode() {
        return activationCode;
    }

    public void setActivationCode(String activationCode) {
        this.activationCode = activationCode;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public int getClientType() {
        return clientType;
    }

    public void setClientType(int clientType) {
        this.clientType = clientType;
    }

    public String getPerformer() {
        return performer;
    }

    public void setPerformer(String performer) {
        this.performer = performer;
    }

    public String getObjectId() {
        return null;  //To change body of implemented methods use File | Settings | File Templates.
    }

    public String getProfile() {
        return null;  //To change body of implemented methods use File | Settings | File Templates.
    }

    public void setProfile(String profile) {
        //To change body of implemented methods use File | Settings | File Templates.
    }

    public String getEntityId() {
        return this.entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;

    }

    public Map<String, Object> getCustomParamMap() {
        return customParamMap;
    }

    public void setCustomParamMap(Map<String, Object> customParamMap) {
        this.customParamMap = customParamMap;
    }

    public Timestamp getActivationTimestamp() {
        return activationTimestamp;
    }

    public void setActivationTimestamp(Timestamp activationTimestamp) {
        this.activationTimestamp = activationTimestamp;
    }

    public Collection<String> getMdnList() {
        return mdnList;
    }

    public void setMdnList(Collection<String> mdnList) {
        this.mdnList = mdnList;
    }

    public Timestamp getExpiryTimestamp() {
        return expiryTimestamp;
    }

    public void setExpiryTimestamp(Timestamp expiryTimestamp) {
        this.expiryTimestamp = expiryTimestamp;
    }

    public String getTempPwd() {
        return tempPwd;
    }

    public void setTempPwd(String tempPwd) {
        this.tempPwd = tempPwd;
    }

    public String toString() {
        StringBuffer sb = new StringBuffer(200);
        sb.append("mdn - ").append(KnGDPRTemplate.mdn(mdn))
                .append("activationCode - ").append(activationCode)
                .append("lang - ").append(lang)
                .append("customParamMap - ").append(customParamMap)
                .append("activationTimestamp - ").append(activationTimestamp)
                .append("expiryTimestamp - ").append(expiryTimestamp)
                .append("tempPwd - ").append(tempPwd);
        return sb.toString();
    }
}
