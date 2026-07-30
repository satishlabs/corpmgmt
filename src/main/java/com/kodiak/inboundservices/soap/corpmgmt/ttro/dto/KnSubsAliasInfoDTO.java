/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.common.dto.IIdentifier;
import com.kodiak.common.resources.KnGDPRTemplate;

import java.util.Objects;

public class KnSubsAliasInfoDTO implements IIdentifier {


    private static final long serialVersionUID = 7526471105622678000L;

    private String mdn;

    private String aliasId;

    private String aliasIdIssuer;

    private Integer aliasIdType;

    public String getAliasId() {
        return aliasId;
    }

    public void setAliasId(String aliasId) {
        this.aliasId = aliasId;
    }

    public String getAliasIdIssuer() {
        return aliasIdIssuer;
    }

    public void setAliasIdIssuer(String aliasIdIssuer) {
        this.aliasIdIssuer = aliasIdIssuer;
    }

    public Integer getAliasIdType() {
        return aliasIdType;
    }

    public void setAliasIdType(Integer aliasIdType) {
        this.aliasIdType = aliasIdType;
    }

    public String getMdn() {  return mdn;  }

    public void setMdn(String mdn) { this.mdn = mdn; }

    @Override
    public String toString() {
        return "KnSubsAliasInfoDTO{" +
                "mdn='" + KnGDPRTemplate.mdn(mdn) + '\'' +
                "aliasId='" + aliasId + '\'' +
                ", aliasIdIssuer='" + aliasIdIssuer + '\'' +
                ", aliasIdType='" + aliasIdType + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        KnSubsAliasInfoDTO that = (KnSubsAliasInfoDTO) o;
        return aliasId.equals(that.aliasId) && aliasIdIssuer.equals(that.aliasIdIssuer) && aliasIdType.equals(that.aliasIdType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(aliasId, aliasIdIssuer, aliasIdType);
    }

    @Override
    public String getObjectId() {
        return null;
    }
}
