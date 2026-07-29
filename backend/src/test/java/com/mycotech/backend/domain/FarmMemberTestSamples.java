package com.mycotech.backend.domain;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class FarmMemberTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static FarmMember getFarmMemberSample1() {
        return new FarmMember().id(1L);
    }

    public static FarmMember getFarmMemberSample2() {
        return new FarmMember().id(2L);
    }

    public static FarmMember getFarmMemberRandomSampleGenerator() {
        return new FarmMember().id(longCount.incrementAndGet());
    }
}
