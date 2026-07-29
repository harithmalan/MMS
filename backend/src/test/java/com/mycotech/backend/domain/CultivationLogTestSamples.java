package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class CultivationLogTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static CultivationLog getCultivationLogSample1() {
        return new CultivationLog()
            .id(1L)
            .title("title1")
            .temperatureNote("temperatureNote1")
            .humidityNote("humidityNote1")
            .imageUrl("imageUrl1");
    }

    public static CultivationLog getCultivationLogSample2() {
        return new CultivationLog()
            .id(2L)
            .title("title2")
            .temperatureNote("temperatureNote2")
            .humidityNote("humidityNote2")
            .imageUrl("imageUrl2");
    }

    public static CultivationLog getCultivationLogRandomSampleGenerator() {
        return new CultivationLog()
            .id(longCount.incrementAndGet())
            .title(UUID.randomUUID().toString())
            .temperatureNote(UUID.randomUUID().toString())
            .humidityNote(UUID.randomUUID().toString())
            .imageUrl(UUID.randomUUID().toString());
    }
}
