package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

public class EntityInfo{
    private String entityId;
    private String entityName;
    private int entityType;

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public String getEntityName() {
        return entityName;
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public int getEntityType() {
        return entityType;
    }

    public void setEntityType(int entityType) {
        this.entityType = entityType;
    }

    @Override
    public String toString() {
        return "EntityInfo{" +
                "entityId='" + entityId + '\'' +
                ", entityName='" + entityName + '\'' +
                ", entityType=" + entityType +
                '}';
    }
}
