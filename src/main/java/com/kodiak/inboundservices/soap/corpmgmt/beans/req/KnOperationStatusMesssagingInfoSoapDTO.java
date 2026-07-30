/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.beans.req;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OperationStatusMesssagingInfoSoapDTO", propOrder = { "msgId", "msgOrderId", "msgType", "msgShortText",
		"msg" })
public class KnOperationStatusMesssagingInfoSoapDTO {

	@XmlElement(name = "msgId", required = true)
	private String msgId;
	@XmlElement(name = "msgOrderId", required = true)
	private String msgOrderId;
	@XmlElement(name = "msgType", required = true)
	private String msgType;
	@XmlElement(name = "msgShortText", required = true)
	private String msgShortText;
	@XmlElement(name = "msg", required = true)
	private String msg;
	
	public KnOperationStatusMesssagingInfoSoapDTO() {}

	public String getMsgId() {
		return msgId;
	}

	public void setMsgId(String msgId) {
		this.msgId = msgId;
	}

	public String getMsgOrderId() {
		return msgOrderId;
	}

	public void setMsgOrderId(String msgOrderId) {
		this.msgOrderId = msgOrderId;
	}

	public String getMsgType() {
		return msgType;
	}

	public void setMsgType(String msgType) {
		this.msgType = msgType;
	}

	public String getMsgShortText() {
		return msgShortText;
	}

	public void setMsgShortText(String msgShortText) {
		this.msgShortText = msgShortText;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	@Override
	public String toString() {
		return "KnOperationStatusMesssagingInfoSoapDTO [msgId=" + msgId + ", msgOrderId=" + msgOrderId + ", msgType="
				+ msgType + ", msgShortText=" + msgShortText + ", msg=" + msg + "]";
	}

}
