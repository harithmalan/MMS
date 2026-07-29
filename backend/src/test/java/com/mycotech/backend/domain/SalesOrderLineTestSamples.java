package com.mycotech.backend.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class SalesOrderLineTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static SalesOrderLine getSalesOrderLineSample1() {
        return new SalesOrderLine().id(1L);
    }

    public static SalesOrderLine getSalesOrderLineSample2() {
        return new SalesOrderLine().id(2L);
    }

    public static SalesOrderLine getSalesOrderLineRandomSampleGenerator() {
        return new SalesOrderLine().id(longCount.incrementAndGet());
    }
}
