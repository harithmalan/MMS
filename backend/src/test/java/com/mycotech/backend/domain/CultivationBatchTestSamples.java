package com.mycotech.backend.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class CultivationBatchTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static CultivationBatch getCultivationBatchSample1() {
        return new CultivationBatch().id(1L).code("code1").batchNumber("batchNumber1");
    }

    public static CultivationBatch getCultivationBatchSample2() {
        return new CultivationBatch().id(2L).code("code2").batchNumber("batchNumber2");
    }

    public static CultivationBatch getCultivationBatchRandomSampleGenerator() {
        return new CultivationBatch()
            .id(longCount.incrementAndGet())
            .code(UUID.randomUUID().toString())
            .batchNumber(UUID.randomUUID().toString());
    }
}
