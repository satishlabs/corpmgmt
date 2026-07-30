/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.jsonbeans.resp;

public class KnOSMInfo {

	private String msgId;
	private String msgOrderId;
	private String msgType;
	private String msgShortText;
	private String msg;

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
		return "KnOSMInfo [msgId=" + msgId + ", msgOrderId=" + msgOrderId + ", msgType=" + msgType + ", msgShortText="
				+ msgShortText + ", msg=" + msg + "]";
	}

}
