package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.KnJsonTransactionInfo;

import java.util.List;

public class DeleteEntityReq {

    KnJsonTransactionInfo transactionInfo;
//    AgencyInfo agencyInfo;
    private String entityId;

    public KnJsonTransactionInfo getTransactionInfo() {
        return transactionInfo;
    }

    public void setTransactionInfo(KnJsonTransactionInfo transactionInfo) {
        this.transactionInfo = transactionInfo;
    }

//    public AgencyInfo getAgencyInfo() {
//        return agencyInfo;
//    }
//
//    public void setAgencyInfo(AgencyInfo agencyInfo) {
//        this.agencyInfo = agencyInfo;
//    }

    public String getEntityId() {
        return entityId;
    }
    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }
    @Override
    public String toString() {
        return "DeleteEntityReq{" +
                "transactionInfo=" + transactionInfo +
//                ", agencyInfo=" + agencyInfo +
                ", entityId=" + entityId +
                '}';
    }
}
