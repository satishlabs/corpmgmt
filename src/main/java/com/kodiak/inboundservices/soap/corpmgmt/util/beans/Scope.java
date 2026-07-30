package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

public class Scope {
    private String scopeType;
    private String scopeValue;

    public String getScopeType() {
        return scopeType;
    }

    public void setScopeType(String scopeType) {
        this.scopeType = scopeType;
    }

    public String getScopeValue() {
        return scopeValue;
    }

    public void setScopeValue(String scopeValue) {
        this.scopeValue = scopeValue;
    }

    @Override
    public String toString() {
        return "Scope{" +
                "scopeType='" + scopeType + '\'' +
                ", scopeValue='" + scopeValue + '\'' +
                '}';
    }
}
