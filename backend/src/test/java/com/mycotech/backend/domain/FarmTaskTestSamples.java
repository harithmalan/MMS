package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class FarmTaskTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static FarmTask getFarmTaskSample1() {
        return new FarmTask().id(1L).title("title1");
    }

    public static FarmTask getFarmTaskSample2() {
        return new FarmTask().id(2L).title("title2");
    }

    public static FarmTask getFarmTaskRandomSampleGenerator() {
        return new FarmTask().id(longCount.incrementAndGet()).title(UUID.randomUUID().toString());
    }
}
