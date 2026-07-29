package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class GrowingRoomTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static GrowingRoom getGrowingRoomSample1() {
        return new GrowingRoom().id(1L).name("name1").code("code1").rackCount(1);
    }

    public static GrowingRoom getGrowingRoomSample2() {
        return new GrowingRoom().id(2L).name("name2").code("code2").rackCount(2);
    }

    public static GrowingRoom getGrowingRoomRandomSampleGenerator() {
        return new GrowingRoom()
            .id(longCount.incrementAndGet())
            .name(UUID.randomUUID().toString())
            .code(UUID.randomUUID().toString())
            .rackCount(intCount.incrementAndGet());
    }
}
