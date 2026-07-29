package com.mycotech.backend.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class DemandRecordTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static DemandRecord getDemandRecordSample1() {
        return new DemandRecord().id(1L);
    }

    public static DemandRecord getDemandRecordSample2() {
        return new DemandRecord().id(2L);
    }

    public static DemandRecord getDemandRecordRandomSampleGenerator() {
        return new DemandRecord().id(longCount.incrementAndGet());
    }
}
