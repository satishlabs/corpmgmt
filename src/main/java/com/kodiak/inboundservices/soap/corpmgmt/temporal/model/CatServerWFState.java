/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 ***************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.temporal.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CatServerWFState {
    private final String transactionId;
    private final String extCorpId;
    private final CatServerRequestDTO orgDataUploadReqDTO;
    private final String source = "CorpService";
    private String wfStatus; // "SUCCESS", "PARTIAL_SUCCESS", "FAILED", "NO_MDNS_TO_PROCESS"
    private int catUploadSize;
    private List<String> successMdnsUploadList = new ArrayList<>();
    private List<CatServerRequestDTO> failedCatUploadReqList = new ArrayList<>();
}
