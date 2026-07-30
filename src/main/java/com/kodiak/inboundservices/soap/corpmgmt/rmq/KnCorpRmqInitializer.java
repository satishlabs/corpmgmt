/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.rmq;


import com.kodiak.microservices.platform.common.spring.ApplicationContextProvider;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import com.kodiak.common.resources.KnGeneralUtil;
import com.kodiak.microservices.platform.common.serviceimpl.KnRabbitmqService;
import com.kodiak.microservices.platform.rabbitmq.consumer.KnMessageReceiverIntf;

@Component
public class KnCorpRmqInitializer {

	@Autowired
	private ApplicationContextProvider applicationContext;

	@Autowired
	private KnRabbitmqService service;
	@PostConstruct
    private void initializeRmq(){
		ApplicationContext context = applicationContext.getApplicationContext();
		KnGeneralUtil.setService(service);
		KnMessageReceiverIntf corpConsumer  = new KnCorpMsgReceiver();
		service.init(corpConsumer);
	}
	
}
