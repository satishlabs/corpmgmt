/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
/**
 * ************************************************************************
 * <p/>
 * File name:  KnCorpDelegationException.java
 * Subsystem:  POC
 * <p/>
 * Name                 Date         Release
 * -------------------- ------------ -------------------------------------
 * Namita.P.Nair        07-01-2011      7.0
 * <p/>
 * <p/>
 * #401, 4th Floor, 'Prestige Sigma'
 * No.3, Vittal Mallya Road
 * Bangalore - 560 001
 * www.kodiaknetworks.com
 * All Rights Reserved.
 * <p/>
 * This software is the confidential and proprietary information of Kodiak
 * Networks, Inc. You shall not disclose such confidential information and
 * shall use it only in accordance with the terms of the license agreement
 * you entered into with Kodiak Networks.
 * ************************************************************************
 */
package com.kodiak.inboundservices.soap.corpmgmt.delegator;

import com.kodiak.common.exception.KnException;


public class KnCorpDelegationException extends KnException {

    /**
	 * 
	 */
	private static final long serialVersionUID = 7088536291199765798L;

	public KnCorpDelegationException(String errorCode) {
        super(errorCode, "");
    }

    public KnCorpDelegationException(String errorCode, String errorMessage) {
        super(errorCode, errorMessage);
    }

    public KnCorpDelegationException(String errorCode, STATUS_CODE statusCode, String errorMessage) {
        super(errorCode, statusCode, errorMessage);
    }

    public KnCorpDelegationException(String errorCode, String errorMessage, Exception root) {
        super(errorCode, errorMessage, root);
    }

    public KnCorpDelegationException(String errorCode, STATUS_CODE statusCode, String errorMessage, Exception root) {
        super(errorCode, statusCode, errorMessage, root);
    }
}
