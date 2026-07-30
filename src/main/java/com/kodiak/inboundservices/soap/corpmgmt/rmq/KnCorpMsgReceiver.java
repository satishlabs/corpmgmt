/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.rmq;

import com.kodiak.microservices.platform.logger.KnLogger;
import com.kodiak.microservices.platform.rabbitmq.consumer.KnMessageReceiverIntf;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageProperties;
import com.kodiak.microservices.platform.rabbitmq.resources.KnMessageConstants.MESSAGE_CONTENT;
import java.util.concurrent.atomic.AtomicBoolean;

public class KnCorpMsgReceiver implements KnMessageReceiverIntf 
{

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpMsgReceiver.class);

	public static String cTag;

	public static AtomicBoolean syncCAll = new AtomicBoolean(Boolean.TRUE);

	@Override
	public void receive(Object messageobj, long deliveryTag, KnMessageProperties msgProperties) {
		//Code goes here...
		knLogger.info("Message recieved from XDM :", messageobj,deliveryTag);
	}

	@Override
	public void receive(String messageobj, long deliveryTag, KnMessageProperties msgProperties) {

	}

	@Override
	public void receive(byte[] messageobj, long deliveryTag, KnMessageProperties msgProperties) {

	}

	@Override
	public void connectionLost(String message) {

	}

	@Override
	public void connectionRecovered(String message) {

	}

	@Override
	public void consumerFailed(String consumerTag) {

	}

	@Override
	public void consumerCreated(String consumerTag) {
		cTag = consumerTag;
	}

	@Override
	public boolean consmuerPausedOnDemand() {
		return false;
	}

	@Override
	public void channelClosed() {

	}

	@Override
	public boolean autoAck() {
		return true;
	}

	@Override
	public MESSAGE_CONTENT getMessageType() {
		return MESSAGE_CONTENT.OBJECT;
	}

	@Override
	public void receiveSyncRequest(Object messageobj, long deliveryTag, KnMessageProperties properties) {
		
	}
}
