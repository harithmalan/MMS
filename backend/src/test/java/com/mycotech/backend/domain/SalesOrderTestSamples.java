package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class SalesOrderTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static SalesOrder getSalesOrderSample1() {
        return new SalesOrder().id(1L).orderNumber("orderNumber1").channel("channel1");
    }

    public static SalesOrder getSalesOrderSample2() {
        return new SalesOrder().id(2L).orderNumber("orderNumber2").channel("channel2");
    }

    public static SalesOrder getSalesOrderRandomSampleGenerator() {
        return new SalesOrder()
            .id(longCount.incrementAndGet())
            .orderNumber(UUID.randomUUID().toString())
            .channel(UUID.randomUUID().toString());
    }
}
