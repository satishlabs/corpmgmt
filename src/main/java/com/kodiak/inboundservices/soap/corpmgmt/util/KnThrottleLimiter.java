/***************************************************************************************************
 * Copyright Motorola Solutions, Inc. and/or Kodiak Networks, Inc.                                 *
 * All Rights Reserved                                                                             *
 * Motorola Solutions Confidential Restricted                                                      *
 **************************************************************************************************/
package com.kodiak.inboundservices.soap.corpmgmt.util;


import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * @author venkata sudhakar
 * Utilti class to provide throtling support for API
 */
public class KnThrottleLimiter {
    private static final com.kodiak.microservices.platform.logger.KnLogger knLogger =
            com.kodiak.microservices.platform.logger.KnLogger.getLogger(KnThrottleLimiter.class);

    private Semaphore semaphore;
    private int maxPermits;
    private long timeInSec;
    private ScheduledExecutorService scheduler;
    private int usedPermits;

    public static KnThrottleLimiter create(int maxPermits, long timeInSec) {
        KnThrottleLimiter limiter = new KnThrottleLimiter(maxPermits, timeInSec);
        limiter.autoReleasePermit();
        return limiter;
    }

    private KnThrottleLimiter(int maxPermits, long timeInSec) {
        knLogger.info("KnThrottleLimiter:Constructor","Intilizing throtling limiter"," maxPermits - ",maxPermits," timeInSec - ",timeInSec);
        this.semaphore = new Semaphore(maxPermits);
        this.maxPermits = maxPermits;
        this.timeInSec = timeInSec;
        this.usedPermits = KnCorpServiceConstants.INTIAL_USED_PERMITS_CNT;
    }

    public boolean tryAcquire() {
        usedPermits++;
        return semaphore.tryAcquire();
    }

    public void stop() {
        scheduler.shutdown();
    }

    //to automatically release the permits in semaphore
    public void autoReleasePermit() {
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleWithFixedDelay(() -> {
                    int avilablePermits = maxPermits - usedPermits;
                    semaphore.release(usedPermits);
                    knLogger.debug("KnThrottleLimiter:autoReleasePermit","maxPermits - ",maxPermits,"" +
                            " avilablePermits - ",avilablePermits,"usedPermits - ",usedPermits);
                    usedPermits = KnCorpServiceConstants.INTIAL_USED_PERMITS_CNT;
                }
                , 1, timeInSec, TimeUnit.SECONDS
        );


    }
}
