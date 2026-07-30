package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

public class GetEntityReq {
    private String corpId;
    private int eType;
    private Scope scope;

    public String getCorpId() {
        return corpId;
    }

    public void setCorpId(String corpId) {
        this.corpId = corpId;
    }

    public int geteType() {
        return eType;
    }

    public void seteType(int eType) {
        this.eType = eType;
    }

    public Scope getScope() {
        return scope;
    }

    public void setScope(Scope scope) {
        this.scope = scope;
    }

    @Override
    public String toString() {
        return "GetEntityReq{" +
                "corpId='" + corpId + '\'' +
                ", eType=" + eType + '\'' +
                ", scope=" + scope +
                '}';
    }
}
