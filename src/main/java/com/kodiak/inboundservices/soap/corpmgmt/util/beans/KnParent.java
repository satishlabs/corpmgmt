/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnParent {
    private Integer parentEntityType;
    private String parentEntityId;
    private String parentEntityName;

    @Override
    public String toString() {
        return "KnParent{" +
                "parentEntityType=" + parentEntityType +
                ", parentEntityId='" + parentEntityId + '\'' +
                ", parentEntityName='" + parentEntityName + '\'' +
                '}';
    }
}
