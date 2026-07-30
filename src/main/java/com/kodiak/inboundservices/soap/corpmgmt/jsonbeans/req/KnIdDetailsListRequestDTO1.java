/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import java.io.Serializable;
import java.util.List;

public class KnIdDetailsListRequestDTO1 implements Serializable {
    private static final long serialVersionUID = 1234567890123456789L;
    private List<KnIdDetailsRequestDTO1> idDetails;

    public List<KnIdDetailsRequestDTO1> getIdDetails() {
        return idDetails;
    }

    public void setIdDetails(List<KnIdDetailsRequestDTO1> idDetails) {
        this.idDetails = idDetails;
    }

    @Override
    public String toString() {
        return "KnIdDetailsListRequestDTO{" +
                "idDetails=" + idDetails +
                '}';
    }
}
