/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.resp;

import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import com.kodiak.inboundservices.soap.corpmgmt.beans.KnStatusInfo;
import com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.req.KnCreateCorpOSMInfo;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetCorpOSMListResponse")
public class KnGetCorpOSMListResponse extends KnStatusInfo {

	@XmlElement(name = "code", required = true)
	private String code;
	@XmlElement(name = "message", required = true)
	private String message;
	@XmlElement(name = "isSublistExists", required = true)
	private String isSublistExists;
	@XmlElement(name = "OSMListInfo", required = true)
	private List<KnCreateCorpOSMInfo> OSMListInfo;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getIsSublistExists() {
		return isSublistExists;
	}

	public void setIsSublistExists(String isSublistExists) {
		this.isSublistExists = isSublistExists;
	}

	public List<KnCreateCorpOSMInfo> getOSMListInfo() {
		return OSMListInfo;
	}

	public void setOSMListInfo(List<KnCreateCorpOSMInfo> oSMListInfo) {
		OSMListInfo = oSMListInfo;
	}

	@Override
	public String toString() {
		return "KnJsonGetCorpOSMListResponse [code=" + code + ", message=" + message + ", isSublistExists="
				+ isSublistExists + ", OSMListInfo=" + OSMListInfo + "]";
	}

}
