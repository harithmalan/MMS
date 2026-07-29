package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class FarmTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Farm getFarmSample1() {
        return new Farm().id(1L).name("name1").code("code1").location("location1").timezone("timezone1");
    }

    public static Farm getFarmSample2() {
        return new Farm().id(2L).name("name2").code("code2").location("location2").timezone("timezone2");
    }

    public static Farm getFarmRandomSampleGenerator() {
        return new Farm()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .code(UUID.randomUUID().toString())
            .location(UUID.randomUUID().toString())
            .timezone(UUID.randomUUID().toString());
    }
}
