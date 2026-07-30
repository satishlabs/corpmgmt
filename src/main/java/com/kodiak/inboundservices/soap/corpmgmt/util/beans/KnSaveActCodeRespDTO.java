/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util.beans;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;

public class KnSaveActCodeRespDTO extends KnStatusInfo{

    private int pamAccId;

    public int getPamAccId() {
        return pamAccId;
    }

    public void setPamAccId(int pamAccId) {
        this.pamAccId = pamAccId;
    }

     public String toString() {
        StringBuilder sb = new StringBuilder(30);
        sb.append(super.toString())
                .append(", pamAccId - ").append(pamAccId);
        return sb.toString();

    }
}
