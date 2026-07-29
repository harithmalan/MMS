package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class DeliveryStopTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static DeliveryStop getDeliveryStopSample1() {
        return new DeliveryStop().id(1L).stopOrder(1).proofImageUrl("proofImageUrl1");
    }

    public static DeliveryStop getDeliveryStopSample2() {
        return new DeliveryStop().id(2L).stopOrder(2).proofImageUrl("proofImageUrl2");
    }

    public static DeliveryStop getDeliveryStopRandomSampleGenerator() {
        return new DeliveryStop()
            .id(longCount.incrementAndGet())
            .stopOrder(intCount.incrementAndGet())
            .proofImageUrl(UUID.randomUUID().toString());
    }
}
