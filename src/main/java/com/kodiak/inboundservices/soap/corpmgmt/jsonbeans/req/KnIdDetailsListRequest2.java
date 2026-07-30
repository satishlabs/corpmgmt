/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req;

import java.io.Serializable;
import java.util.List;

public class KnIdDetailsListRequest2 implements Serializable {
    private static final long serialVersionUID = 987654321098765430L;

    private List<KnIdDetailsRequest2> idDetails;

    public List<KnIdDetailsRequest2> getIdDetails() {
        return idDetails;
    }


    public KnIdDetailsListRequest2 setIdDetails(List<KnIdDetailsRequest2> idDetails) {
        this.idDetails = idDetails;
        return this;
    }

    @Override
    public String toString() {
        return "KnIdDetailsListRequest2{" +
                "idDetails=" + idDetails +
                '}';
    }
}
