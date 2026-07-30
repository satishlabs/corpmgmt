/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.ttro.dto;

import com.kodiak.inboundservices.soap.corpmgmt.api.KnCorpManagementServiceRestWS;
import com.kodiak.microservices.platform.logger.KnLogger;

public class KnSubscriberDetailDTO {

    private static final KnLogger knLogger = KnLogger.getLogger(KnCorpManagementServiceRestWS.class);

        private String subscriberId;
        private String subscriberName;

        public String getSubscriberId() {
            return subscriberId;
        }

        public void setSubscriberId(String subscriberId) {
            this.subscriberId = subscriberId;
        }

        public String getSubscriberName() {
            return subscriberName;
        }

        public void setSubscriberName(String subscriberName) {
            this.subscriberName = subscriberName;
        }
    }